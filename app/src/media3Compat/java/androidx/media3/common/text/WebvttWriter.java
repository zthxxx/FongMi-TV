package androidx.media3.common.text;

import java.io.Closeable;
import java.io.Flushable;
import java.io.IOException;
import java.io.Writer;
import java.util.Locale;
import java.util.Objects;

public final class WebvttWriter implements Closeable, Flushable {

    private final Writer writer;
    private boolean headerWritten;

    public WebvttWriter(Writer writer) {
        this.writer = Objects.requireNonNull(writer);
    }

    public void writeCue(long startTimeUs, long endTimeUs, String text) throws IOException {
        if (text == null) return;
        String sanitized = sanitizeCueText(text);
        if (sanitized.isEmpty()) return;
        ensureHeader();
        long startMs = Math.max(0L, startTimeUs / 1_000L);
        long endMs = Math.max(startMs + 1L, endTimeUs / 1_000L);
        writer.write(formatTimestamp(startMs));
        writer.write(" --> ");
        writer.write(formatTimestamp(endMs));
        writer.write('\n');
        writer.write(sanitized);
        writer.write("\n\n");
    }

    private void ensureHeader() throws IOException {
        if (!headerWritten) {
            writer.write("WEBVTT\n\n");
            headerWritten = true;
        }
    }

    private static String sanitizeCueText(String text) {
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n').strip();
        if (normalized.isEmpty()) return "";
        String[] lines = normalized.split("\n", -1);
        StringBuilder out = new StringBuilder(normalized.length());
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].replace("-->", "-\u200B->");
            if (line.isBlank()) continue;
            if (out.length() > 0) out.append('\n');
            out.append(line);
        }
        return out.toString();
    }

    private static String formatTimestamp(long timeMs) {
        long hours = timeMs / 3_600_000L;
        long minutes = (timeMs / 60_000L) % 60L;
        long seconds = (timeMs / 1_000L) % 60L;
        long millis = timeMs % 1_000L;
        return String.format(Locale.US, "%02d:%02d:%02d.%03d", hours, minutes, seconds, millis);
    }

    @Override
    public void flush() throws IOException {
        writer.flush();
    }

    @Override
    public void close() throws IOException {
        ensureHeader();
        writer.close();
    }
}
