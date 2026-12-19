package com.fongmi.android.tv.utils;

import org.json.JSONArray;
import org.json.JSONObject;

public class Github {

    private static final String REPO = "zthxxx/FongMi-TV";
    private static final String FORK_MARKER = "-zthxxx.";

    public static String getReleases() {
        return "https://api.github.com/repos/" + REPO + "/releases?per_page=100";
    }

    public static JSONObject getUpdate(JSONArray releases, String currentVersion, String filename) {
        return getUpdate(releases, currentVersion, filename, null);
    }

    public static JSONObject getUpdate(JSONArray releases, String currentVersion, String filename, String fallbackFilename) {
        int[] latest = version(currentVersion);
        if (latest == null) throw new IllegalArgumentException("Invalid app version: " + currentVersion);
        JSONObject selected = null;
        for (int i = 0; i < releases.length(); i++) {
            JSONObject release = releases.optJSONObject(i);
            if (release == null || release.optBoolean("draft") || release.optBoolean("prerelease") || getAsset(release, filename, fallbackFilename) == null) continue;
            int[] candidate = version(release.optString("tag_name"));
            if (candidate == null) continue;
            if (isNewer(candidate, latest)) {
                latest = candidate;
                selected = release;
            }
        }
        return selected;
    }

    static boolean isNewer(int[] candidate, int[] current) {
        for (int i = 0; i < current.length; i++) if (candidate[i] != current[i]) return candidate[i] > current[i];
        return false;
    }

    // Parses upstream "X.Y.Z" and fork SemVer "X.Y.Z-zthxxx.N" (optional leading "v") into [major, minor, patch, revision].
    static int[] version(String tag) {
        if (tag == null) return null;
        String normalized = tag.startsWith("v") ? tag.substring(1) : tag;
        String base = normalized;
        int revision = 0;
        int markerIndex = normalized.indexOf(FORK_MARKER);
        if (markerIndex >= 0) {
            base = normalized.substring(0, markerIndex);
            String revPart = normalized.substring(markerIndex + FORK_MARKER.length());
            if (!revPart.matches("[0-9]+")) return null;
            try {
                revision = Integer.parseInt(revPart);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        String[] parts = base.split("\\.", -1);
        if (parts.length != 3) return null;
        int[] version = new int[4];
        try {
            for (int i = 0; i < 3; i++) {
                if (!parts[i].matches("[0-9]+")) return null;
                version[i] = Integer.parseInt(parts[i]);
            }
        } catch (NumberFormatException e) {
            return null;
        }
        version[3] = revision;
        return version;
    }

    public static String getNotes(String body, String flavor) {
        String heading = "leanback".equals(flavor) ? "# 電視版 " : "# 手機版 ";
        StringBuilder notes = new StringBuilder();
        boolean hasSections = false;
        boolean selected = false;
        for (String line : body.split("\\r?\\n")) {
            String text = line.trim();
            if (text.startsWith("# 電視版 ") || text.startsWith("# 手機版 ")) {
                hasSections = true;
                selected = text.startsWith(heading);
            } else if (text.startsWith("# ")) {
                selected = false;
            } else if (selected && !text.isEmpty()) {
                appendNote(notes, text);
            }
        }
        return hasSections ? notes.toString() : body.trim();
    }

    private static void appendNote(StringBuilder notes, String text) {
        if (notes.length() > 0) notes.append('\n');
        if (text.startsWith("* ") || text.startsWith("- ")) text = "• " + text.substring(2);
        notes.append(text);
    }

    public static JSONObject getAsset(JSONObject release, String name) {
        return getAsset(release, name, null);
    }

    public static JSONObject getAsset(JSONObject release, String name, String fallbackName) {
        JSONObject primary = findAsset(release, name);
        if (primary != null || fallbackName == null || fallbackName.isEmpty()) return primary;
        return findAsset(release, fallbackName);
    }

    private static JSONObject findAsset(JSONObject release, String name) {
        JSONArray assets = release.optJSONArray("assets");
        if (assets == null) return null;
        for (int i = 0; i < assets.length(); i++) {
            JSONObject asset = assets.optJSONObject(i);
            if (asset != null && name.equals(asset.optString("name")) && "uploaded".equals(asset.optString("state"))) return asset;
        }
        return null;
    }
}
