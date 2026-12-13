package androidx.media3.mpvplayer.video;

import androidx.annotation.Nullable;

import java.util.Objects;

public final class MpvVideoEqualizer {

    public static final MpvVideoEqualizer DEFAULT = new MpvVideoEqualizer(0.0f, 1.0f, 1.0f, 1.0f, 0.0f, 0.0f);

    public final float brightness;
    public final float contrast;
    public final float saturation;
    public final float gamma;
    public final float hue;
    public final float sharpness;

    private MpvVideoEqualizer(float brightness, float contrast, float saturation, float gamma, float hue, float sharpness) {
        this.brightness = brightness;
        this.contrast = contrast;
        this.saturation = saturation;
        this.gamma = gamma;
        this.hue = hue;
        this.sharpness = sharpness;
    }

    public static MpvVideoEqualizer fromSdrAdjustments(float brightness, float contrast, float saturation, float gamma, float hue, float sharpness) {
        return new MpvVideoEqualizer(brightness, contrast, saturation, gamma, hue, sharpness);
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof MpvVideoEqualizer other)) return false;
        return Float.compare(brightness, other.brightness) == 0
                && Float.compare(contrast, other.contrast) == 0
                && Float.compare(saturation, other.saturation) == 0
                && Float.compare(gamma, other.gamma) == 0
                && Float.compare(hue, other.hue) == 0
                && Float.compare(sharpness, other.sharpness) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(brightness, contrast, saturation, gamma, hue, sharpness);
    }
}
