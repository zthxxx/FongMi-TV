package androidx.media3.mpvplayer;

import androidx.annotation.Nullable;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class MpvConfigFileInspector {

    private static final String MPV_CONF = "mpv.conf";
    private static final String SUB_FONTS_DIR = "sub-fonts-dir";

    @Nullable private final File configDirectory;

    public MpvConfigFileInspector(@Nullable File configDirectory) {
        this.configDirectory = configDirectory;
    }

    @Nullable
    public File readSubtitleFontsDirectory() {
        if (configDirectory == null) return null;
        File configFile = new File(configDirectory, MPV_CONF);
        if (!configFile.isFile() || !configFile.canRead()) return null;
        String resolved = null;
        boolean inDefaultSection = true;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(configFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = stripComment(line).trim();
                if (trimmed.isEmpty()) continue;
                if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                    String section = trimmed.substring(1, trimmed.length() - 1).trim();
                    inDefaultSection = section.isEmpty() || "default".equalsIgnoreCase(section);
                    continue;
                }
                if (!inDefaultSection) continue;
                int eq = trimmed.indexOf('=');
                if (eq <= 0) continue;
                String key = trimmed.substring(0, eq).trim();
                if (key.startsWith("--")) key = key.substring(2);
                if (!SUB_FONTS_DIR.equals(key)) continue;
                String value = unquote(trimmed.substring(eq + 1).trim());
                resolved = value.isEmpty() ? null : value;
            }
        } catch (IOException | SecurityException ignored) {
            return null;
        }
        if (resolved == null) return null;
        File dir = new File(resolved);
        return dir.isAbsolute() ? dir : new File(configDirectory, resolved);
    }

    private static String stripComment(String line) {
        boolean inSingle = false;
        boolean inDouble = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\'' && !inDouble) inSingle = !inSingle;
            else if (c == '"' && !inSingle) inDouble = !inDouble;
            else if (c == '#' && !inSingle && !inDouble) return line.substring(0, i);
        }
        return line;
    }

    private static String unquote(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }
}
