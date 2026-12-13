package androidx.media3.common.text;

import androidx.annotation.Nullable;

import java.util.Objects;

public final class SubtitleOffsets {

    public static final SubtitleOffsets ZERO = new SubtitleOffsets(0L, 0L);

    public final long primaryMs;
    public final long secondaryMs;

    public SubtitleOffsets(long primaryMs, long secondaryMs) {
        this.primaryMs = primaryMs;
        this.secondaryMs = secondaryMs;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof SubtitleOffsets that)) return false;
        return primaryMs == that.primaryMs && secondaryMs == that.secondaryMs;
    }

    @Override
    public int hashCode() {
        return Objects.hash(primaryMs, secondaryMs);
    }

    @Override
    public String toString() {
        return "SubtitleOffsets{primaryMs=" + primaryMs + ", secondaryMs=" + secondaryMs + '}';
    }
}
