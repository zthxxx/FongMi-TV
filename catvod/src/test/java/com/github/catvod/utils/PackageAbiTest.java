package com.github.catvod.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class PackageAbiTest {

    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    @Test
    public void resolvesSingleAndUniversalArmApks() throws IOException {
        File arm64 = createFakeApk("arm64.apk", "lib/arm64-v8a/libffmpeg.so");
        File arm32 = createFakeApk("arm32.apk", "lib/armeabi-v7a/libffmpeg.so");
        File universal = createFakeApk("universal.apk", "lib/arm64-v8a/libffmpeg.so", "lib/armeabi-v7a/libffmpeg.so");
        File empty = createFakeApk("empty.apk", "classes.dex");

        assertEquals("arm64-v8a", PackageAbi.get(arm64, () -> false));
        assertEquals("armeabi-v7a", PackageAbi.get(arm32, () -> true));
        assertEquals("arm64-v8a", PackageAbi.get(universal, () -> true));
        assertEquals("armeabi-v7a", PackageAbi.get(universal, () -> false));
        assertThrows(IllegalStateException.class, () -> PackageAbi.get(empty, () -> true));
    }

    private File createFakeApk(String name, String... entries) throws IOException {
        File apk = temp.newFile(name);
        try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(apk))) {
            for (String entry : entries) {
                out.putNextEntry(new ZipEntry(entry));
                out.write(1);
                out.closeEntry();
            }
        }
        return apk;
    }
}
