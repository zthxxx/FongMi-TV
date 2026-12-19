#!/usr/bin/env bun
/**
 * Release management and local packaging CLI for zthxxx/FongMi-TV.
 *
 * Versioning scheme (SemVer):
 *   <upstreamVersion>-<forkId>.<revision>  (e.g. 5.9.3-zthxxx.1)
 *   versionCode = upstreamCode * 100 + revision  (e.g. 59301)
 *   Git tag     = v<versionName>                 (e.g. v5.9.3-zthxxx.1)
 *
 * Single source of truth: version.properties at repository root.
 *
 * Usage:
 *   bun scripts/release.ts status
 *   bun scripts/release.ts build
 *   bun scripts/release.ts publish [--bump] [--set <X.Y.Z-zthxxx.N>] [--skip-tests] [--dry-run]
 */

import { existsSync, mkdirSync, copyFileSync, readFileSync, writeFileSync } from "node:fs";
import { resolve, join } from "node:path";
import { $ } from "bun";

interface VersionSpec {
  upstreamVersion: string;
  upstreamCode: number;
  forkId: string;
  revision: number;
}

const REPO_ROOT = resolve(import.meta.dir, "..");
const VERSION_FILE = join(REPO_ROOT, "version.properties");
const APK_DIR = join(REPO_ROOT, "app/build/outputs/apk/leanback/release");
const EXPECTED_APKS = [
  "leanback-arm64_v8a.apk",
  "leanback-armeabi_v7a.apk",
  "leanback-universal.apk",
] as const;

function parseVersionProperties(path: string): VersionSpec {
  const raw = readFileSync(path, "utf8");
  const map = new Map<string, string>();
  for (const line of raw.split(/\r?\n/)) {
    const trimmed = line.trim();
    if (!trimmed || trimmed.startsWith("#")) continue;
    const eq = trimmed.indexOf("=");
    if (eq > 0) {
      map.set(trimmed.slice(0, eq).trim(), trimmed.slice(eq + 1).trim());
    }
  }
  const upstreamVersion = map.get("upstreamVersion") ?? "";
  const upstreamCode = Number(map.get("upstreamCode"));
  const forkId = map.get("forkId") ?? "";
  const revision = Number(map.get("revision"));
  if (!/^\d+\.\d+\.\d+$/.test(upstreamVersion) || !Number.isInteger(upstreamCode) || !forkId || !Number.isInteger(revision) || revision < 1 || revision > 99) {
    throw new Error(`Invalid version.properties: ${JSON.stringify({ upstreamVersion, upstreamCode, forkId, revision })}`);
  }
  return { upstreamVersion, upstreamCode, forkId, revision };
}

function writeVersionProperties(path: string, spec: VersionSpec): void {
  const content = [
    "# Single source of truth for fork versioning (SemVer: <upstreamVersion>-<forkId>.<revision>)",
    `upstreamVersion=${spec.upstreamVersion}`,
    `upstreamCode=${spec.upstreamCode}`,
    `forkId=${spec.forkId}`,
    `revision=${spec.revision}`,
    "",
  ].join("\n");
  writeFileSync(path, content, "utf8");
}

function formatVersion(spec: VersionSpec): { versionName: string; versionCode: number; tag: string } {
  const versionName = `${spec.upstreamVersion}-${spec.forkId}.${spec.revision}`;
  const versionCode = spec.upstreamCode * 100 + spec.revision;
  return { versionName, versionCode, tag: `v${versionName}` };
}

function parseSemVerArg(input: string, expectedForkId: string): VersionSpec {
  const normalized = input.startsWith("v") ? input.slice(1) : input;
  const pattern = new RegExp(`^(\\d+)\\.(\\d+)\\.(\\d+)-${expectedForkId}\\.(\\d+)$`);
  const match = normalized.match(pattern);
  if (!match) {
    throw new Error(`Version must match <major>.<minor>.<patch>-${expectedForkId}.<rev>, got: ${input}`);
  }
  const [, major, minor, patch, revStr] = match;
  const revision = Number(revStr);
  if (revision < 1 || revision > 99) {
    throw new Error(`Revision must be in 1..99, got: ${revision}`);
  }
  const upstreamVersion = `${major}.${minor}.${patch}`;
  const upstreamCode = Number(major) * 100 + Number(minor) * 10 + Number(patch);
  return { upstreamVersion, upstreamCode, forkId: expectedForkId, revision };
}

function resolveJavaEnv(): Record<string, string> {
  const env: Record<string, string> = { ...process.env } as Record<string, string>;
  if (env.JAVA_HOME && existsSync(join(env.JAVA_HOME, "bin/java"))) {
    return env;
  }
  const candidates = [
    "/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home",
    "/Applications/Android Studio.app/Contents/jbr/Contents/Home",
  ];
  for (const candidate of candidates) {
    if (existsSync(join(candidate, "bin/java"))) {
      env.JAVA_HOME = candidate;
      env.PATH = `${join(candidate, "bin")}:${env.PATH ?? ""}`;
      return env;
    }
  }
  return env;
}

async function runTests(env: Record<string, string>): Promise<void> {
  console.log("Running unit tests (:catvod:testDebugUnitTest :app:testLeanbackDebugUnitTest)...");
  await $`./gradlew -PappOnly=true :catvod:testDebugUnitTest :app:testLeanbackDebugUnitTest`.cwd(REPO_ROOT).env(env);
}

async function cmdStatus(): Promise<void> {
  const spec = parseVersionProperties(VERSION_FILE);
  const { versionName, versionCode, tag } = formatVersion(spec);
  const branch = (await $`git branch --show-current`.cwd(REPO_ROOT).text()).trim();
  const head = (await $`git rev-parse --short HEAD`.cwd(REPO_ROOT).text()).trim();
  const dirty = (await $`git status --porcelain`.cwd(REPO_ROOT).text()).trim();
  const tagExists = (await $`git tag -l ${tag}`.cwd(REPO_ROOT).text()).trim() === tag;

  console.log(`Branch:       ${branch} (${head})`);
  console.log(`Working tree: ${dirty ? "dirty" : "clean"}`);
  console.log(`Version:      ${versionName} (versionCode=${versionCode})`);
  console.log(`Tag:          ${tag} (${tagExists ? "exists locally" : "not tagged yet"})`);
}

async function cmdBuild(skipTests: boolean): Promise<void> {
  const spec = parseVersionProperties(VERSION_FILE);
  const { versionName, versionCode, tag } = formatVersion(spec);
  const env = resolveJavaEnv();

  if (!skipTests) {
    await runTests(env);
  }

  console.log(`Building signed Leanback release APKs for ${versionName} (${versionCode})...`);
  await $`./gradlew -PappOnly=true :app:assembleLeanbackRelease`.cwd(REPO_ROOT).env(env);

  const outDir = join(REPO_ROOT, "dist", tag);
  mkdirSync(outDir, { recursive: true });
  for (const apk of EXPECTED_APKS) {
    const src = join(APK_DIR, apk);
    if (!existsSync(src)) {
      throw new Error(`Expected APK not found: ${src}`);
    }
    copyFileSync(src, join(outDir, apk));
  }

  const sums = await $`shasum -a 256 ${EXPECTED_APKS[0]} ${EXPECTED_APKS[1]} ${EXPECTED_APKS[2]}`.cwd(outDir).text();
  writeFileSync(join(outDir, "SHA256SUMS.txt"), sums, "utf8");
  console.log(`Artifacts staged in ${outDir}:`);
  console.log(sums.trim());
}

async function cmdPublish(args: string[]): Promise<void> {
  const dryRun = args.includes("--dry-run");
  const bump = args.includes("--bump");
  const skipTests = args.includes("--skip-tests");
  const setIdx = args.indexOf("--set");
  const setVal = setIdx >= 0 ? args[setIdx + 1] : undefined;

  if (bump && setVal) {
    throw new Error("Cannot combine --bump and --set");
  }

  const branch = (await $`git branch --show-current`.cwd(REPO_ROOT).text()).trim();
  if (branch !== "main") {
    throw new Error(`Refusing to publish from branch '${branch}'; switch to 'main' first.`);
  }

  const dirty = (await $`git status --porcelain`.cwd(REPO_ROOT).text()).trim();
  if (dirty) {
    throw new Error("Working tree is dirty. Commit or stash changes before publishing.");
  }

  const current = parseVersionProperties(VERSION_FILE);
  let target = current;
  let versionChanged = false;

  if (bump) {
    if (current.revision >= 99) {
      throw new Error("Revision reached 99; bump upstreamVersion or adjust versionCode formula.");
    }
    target = { ...current, revision: current.revision + 1 };
    versionChanged = true;
  } else if (setVal) {
    target = parseSemVerArg(setVal, current.forkId);
    versionChanged =
      target.upstreamVersion !== current.upstreamVersion ||
      target.upstreamCode !== current.upstreamCode ||
      target.revision !== current.revision;
  }

  const { versionName, versionCode, tag } = formatVersion(target);
  const localTag = (await $`git tag -l ${tag}`.cwd(REPO_ROOT).text()).trim();
  if (localTag === tag) {
    throw new Error(`Tag '${tag}' already exists locally. Use --bump or --set for a new version.`);
  }

  const remoteTag = (await $`git ls-remote --tags origin refs/tags/${tag}`.cwd(REPO_ROOT).text()).trim();
  if (remoteTag) {
    throw new Error(`Tag '${tag}' already exists on origin. Use --bump or --set for a new version.`);
  }

  console.log(`Release plan: ${versionName} (versionCode=${versionCode}, tag=${tag}, dryRun=${dryRun})`);
  if (dryRun) {
    console.log(versionChanged ? `Would update version.properties and commit 'chore(release): ${tag}'` : "Would tag current HEAD without bumping version.properties");
    console.log(`Would run unit tests: ${!skipTests}`);
    console.log(`Would create annotated tag '${tag}' and push main + ${tag} to origin`);
    return;
  }

  if (versionChanged) {
    writeVersionProperties(VERSION_FILE, target);
  }

  if (!skipTests) {
    await runTests(resolveJavaEnv());
  }

  if (versionChanged) {
    await $`git add version.properties`.cwd(REPO_ROOT);
    await $`git commit -m ${`chore(release): ${tag}`}`.cwd(REPO_ROOT);
  }

  await $`git tag -a ${tag} -m ${`Release ${versionName}`}`.cwd(REPO_ROOT);
  // Push branch before tag so GitHub Actions registers any workflow updates before evaluating the tag push.
  await $`git push origin main`.cwd(REPO_ROOT);
  await $`git push origin ${tag}`.cwd(REPO_ROOT);

  console.log(`Pushed main and tag ${tag}. GitHub Actions will build APKs and publish the Release.`);
}

const [command = "status", ...rest] = process.argv.slice(2);

switch (command) {
  case "status":
    await cmdStatus();
    break;
  case "build":
    await cmdBuild(rest.includes("--skip-tests"));
    break;
  case "publish":
    await cmdPublish(rest);
    break;
  default:
    console.error("Usage: bun scripts/release.ts <status|build|publish> [options]");
    process.exit(1);
}
