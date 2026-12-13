package androidx.media3.common;

import androidx.annotation.Nullable;

import java.util.Objects;

public final class MediaChapter {

    public final int index;
    public final String label;
    public final long timeUs;
    public final boolean selected;

    public MediaChapter(int index, @Nullable String label, long timeUs, boolean selected) {
        this.index = index;
        this.label = label == null ? "" : label;
        this.timeUs = timeUs;
        this.selected = selected;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof MediaChapter that)) return false;
        return index == that.index
                && timeUs == that.timeUs
                && selected == that.selected
                && label.equals(that.label);
    }

    @Override
    public int hashCode() {
        return Objects.hash(index, label, timeUs, selected);
    }

    @Override
    public String toString() {
        return "MediaChapter{index=" + index
                + ", label='" + label + '\''
                + ", timeUs=" + timeUs
                + ", selected=" + selected + '}';
    }
}
