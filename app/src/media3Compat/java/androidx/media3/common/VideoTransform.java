package androidx.media3.common;

import androidx.annotation.Nullable;

public final class VideoTransform {

    public static final float MAX_SCALE = 10.0f;
    public static final VideoTransform DEFAULT = new VideoTransform(1.0f, 1.0f, 0.0f, 0.0f);

    public final float scaleX;
    public final float scaleY;
    public final float panX;
    public final float panY;

    public VideoTransform(float scaleX, float scaleY, float panX, float panY) {
        this.scaleX = sanitizeScale(scaleX);
        this.scaleY = sanitizeScale(scaleY);
        this.panX = sanitizePan(panX);
        this.panY = sanitizePan(panY);
    }

    private static float sanitizeScale(float value) {
        if (!Float.isFinite(value) || value <= 0.0f) return 1.0f;
        return Math.min(value, MAX_SCALE);
    }

    private static float sanitizePan(float value) {
        if (!Float.isFinite(value) || value == 0.0f) return 0.0f;
        return value;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof VideoTransform that)) return false;
        return Float.compare(that.scaleX, scaleX) == 0
                && Float.compare(that.scaleY, scaleY) == 0
                && Float.compare(that.panX, panX) == 0
                && Float.compare(that.panY, panY) == 0;
    }

    @Override
    public int hashCode() {
        int result = Float.hashCode(scaleX);
        result = 31 * result + Float.hashCode(scaleY);
        result = 31 * result + Float.hashCode(panX);
        result = 31 * result + Float.hashCode(panY);
        return result;
    }

    @Override
    public String toString() {
        return "VideoTransform{scaleX=" + scaleX
                + ", scaleY=" + scaleY
                + ", panX=" + panX
                + ", panY=" + panY + '}';
    }
}
