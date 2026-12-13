package androidx.media3.common.util;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class AndroidFontConfig {

    private static final String[] SYSTEM_FONT_DIRS = {
            "/system/fonts",
            "/system/product/fonts",
            "/product/fonts",
            "/vendor/fonts"
    };

    private AndroidFontConfig() {
    }

    public static File writeForNative(
            File outputFile,
            @Nullable File cacheDirectory,
            @Nullable List<File> fontDirectories) throws IOException {
        Objects.requireNonNull(outputFile);
        File parent = outputFile.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("Unable to create fontconfig directory: " + parent);
        }
        if (cacheDirectory != null && !cacheDirectory.exists()) {
            cacheDirectory.mkdirs();
        }

        Set<String> directories = new LinkedHashSet<>();
        if (fontDirectories != null) {
            for (File dir : fontDirectories) {
                if (dir != null) {
                    directories.add(dir.getAbsolutePath());
                }
            }
        }
        for (String sysDir : SYSTEM_FONT_DIRS) {
            if (new File(sysDir).isDirectory()) {
                directories.add(sysDir);
            }
        }
        if (directories.isEmpty()) {
            directories.add("/system/fonts");
        }

        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\"?>\n");
        xml.append("<!DOCTYPE fontconfig SYSTEM \"fonts.dtd\">\n");
        xml.append("<fontconfig>\n");
        for (String dir : directories) {
            xml.append("  <dir>").append(escapeXml(dir)).append("</dir>\n");
        }
        if (cacheDirectory != null) {
            xml.append("  <cachedir>").append(escapeXml(cacheDirectory.getAbsolutePath())).append("</cachedir>\n");
        }
        xml.append("</fontconfig>\n");

        byte[] content = xml.toString().getBytes(StandardCharsets.UTF_8);
        if (outputFile.isFile() && outputFile.length() == content.length) {
            byte[] existing = readAllBytes(outputFile, content.length);
            if (existing != null && Arrays.equals(existing, content)) {
                return outputFile;
            }
        }
        try (FileOutputStream out = new FileOutputStream(outputFile)) {
            out.write(content);
        }
        return outputFile;
    }

    @Nullable
    private static byte[] readAllBytes(File file, int expectedLength) {
        byte[] buffer = new byte[expectedLength];
        try (FileInputStream in = new FileInputStream(file)) {
            int offset = 0;
            while (offset < expectedLength) {
                int read = in.read(buffer, offset, expectedLength - offset);
                if (read < 0) return null;
                offset += read;
            }
            return in.read() == -1 ? buffer : null;
        } catch (IOException e) {
            return null;
        }
    }

    private static String escapeXml(String value) {
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '&' -> out.append("&amp;");
                case '<' -> out.append("&lt;");
                case '>' -> out.append("&gt;");
                case '"' -> out.append("&quot;");
                case '\'' -> out.append("&apos;");
                default -> out.append(c);
            }
        }
        return out.toString();
    }
}
