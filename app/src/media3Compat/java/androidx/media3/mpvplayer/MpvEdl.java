package androidx.media3.mpvplayer;

import android.net.Uri;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MpvEdl {

    private MpvEdl() {
    }

    public static final class Builder {

        private final List<Segment> segments = new ArrayList<>();

        public Builder() {
        }

        public Builder addSegment(Uri uri, long durationMs) {
            segments.add(new Segment(uri, durationMs));
            return this;
        }

        public Uri build() {
            StringBuilder sb = new StringBuilder("edl://");
            for (int i = 0; i < segments.size(); i++) {
                if (i > 0) sb.append(';');
                Segment segment = segments.get(i);
                String text = segment.uri.toString();
                int byteLength = text.getBytes(StandardCharsets.UTF_8).length;
                sb.append('%').append(byteLength).append('%').append(text);
                if (segment.durationMs > 0) {
                    sb.append(",length=").append(String.format(Locale.US, "%.3f", segment.durationMs / 1000.0));
                }
            }
            return Uri.parse(sb.toString());
        }

        private record Segment(Uri uri, long durationMs) {
        }
    }
}
