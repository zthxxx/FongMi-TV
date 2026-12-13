package androidx.media3.common.text;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class SubtitleContent {

    public enum State {
        LOADING,
        COMPLETE,
        PARTIAL,
        TRUNCATED,
        ERROR,
        UNSUPPORTED
    }

    public static final SubtitleContent LOADING = new SubtitleContent(Collections.emptyList(), State.LOADING);
    public static final SubtitleContent UNSUPPORTED = new SubtitleContent(Collections.emptyList(), State.UNSUPPORTED);
    public static final SubtitleContent ERROR = new SubtitleContent(Collections.emptyList(), State.ERROR);
    public static final SubtitleContent EMPTY = new SubtitleContent(Collections.emptyList(), State.COMPLETE);

    public final List<Entry> entries;
    public final State state;

    public SubtitleContent(List<Entry> entries, State state) {
        this.entries = entries == null ? Collections.emptyList() : List.copyOf(entries);
        this.state = Objects.requireNonNull(state);
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof SubtitleContent that)) return false;
        return state == that.state && entries.equals(that.entries);
    }

    @Override
    public int hashCode() {
        return Objects.hash(entries, state);
    }

    public static final class Entry {

        public final long startTimeUs;
        public final long endTimeUs;
        public final String text;
        public final boolean image;

        public Entry(long startTimeUs, long endTimeUs, @Nullable String text, boolean image) {
            this.startTimeUs = startTimeUs;
            this.endTimeUs = endTimeUs;
            this.text = text == null ? "" : text;
            this.image = image;
        }

        @Override
        public boolean equals(@Nullable Object o) {
            if (this == o) return true;
            if (!(o instanceof Entry that)) return false;
            return startTimeUs == that.startTimeUs
                    && endTimeUs == that.endTimeUs
                    && image == that.image
                    && text.equals(that.text);
        }

        @Override
        public int hashCode() {
            return Objects.hash(startTimeUs, endTimeUs, text, image);
        }
    }
}
