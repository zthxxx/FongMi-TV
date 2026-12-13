package androidx.media3.ui.danmaku;

import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.Objects;

public final class Danmaku {

    public static final int TYPE_SCROLL = 1;
    public static final int TYPE_BOTTOM = 4;
    public static final int TYPE_TOP = 5;
    public static final int TYPE_REVERSE = 6;
    public static final int TYPE_POSITIONED = 7;
    public static final int TYPE_SPECIAL = 8;

    public final String text;
    public final long timeMs;
    public final int type;
    public final int color;
    public final float textSize;
    @Nullable public final int[] colors;

    public Danmaku(String text, long timeMs, int type, int color, float textSize) {
        this(text, timeMs, type, color, textSize, null);
    }

    public Danmaku(
            String text,
            long timeMs,
            int type,
            int color,
            float textSize,
            @Nullable int[] colors) {
        this.text = text == null ? "" : text;
        this.timeMs = timeMs;
        this.type = type;
        this.color = color;
        this.textSize = textSize;
        this.colors = colors == null ? null : colors.clone();
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Danmaku other)) return false;
        return timeMs == other.timeMs
                && type == other.type
                && color == other.color
                && Float.compare(textSize, other.textSize) == 0
                && Objects.equals(text, other.text)
                && Arrays.equals(colors, other.colors);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(text, timeMs, type, color, textSize);
        return 31 * result + Arrays.hashCode(colors);
    }
}
