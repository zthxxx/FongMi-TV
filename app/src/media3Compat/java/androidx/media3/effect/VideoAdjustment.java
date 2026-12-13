package androidx.media3.effect;

import androidx.annotation.Nullable;

import java.util.Objects;

public final class VideoAdjustment {

    public static final VideoAdjustment DEFAULT = new Builder().build();

    public final float saturation;
    public final float contrast;
    public final float brightness;
    public final float gamma;
    public final float hue;
    public final float redGain;
    public final float blueGain;
    public final float sharpness;
    public final float threshold;
    public final float shadowLift;

    private VideoAdjustment(Builder builder) {
        this.saturation = builder.saturation;
        this.contrast = builder.contrast;
        this.brightness = builder.brightness;
        this.gamma = builder.gamma;
        this.hue = builder.hue;
        this.redGain = builder.redGain;
        this.blueGain = builder.blueGain;
        this.sharpness = builder.sharpness;
        this.threshold = builder.threshold;
        this.shadowLift = builder.shadowLift;
    }

    public boolean isIdentity() {
        return Float.compare(saturation, 1.0f) == 0
                && Float.compare(contrast, 1.0f) == 0
                && Float.compare(brightness, 0.0f) == 0
                && Float.compare(gamma, 1.0f) == 0
                && Float.compare(hue, 0.0f) == 0
                && Float.compare(redGain, 1.0f) == 0
                && Float.compare(blueGain, 1.0f) == 0
                && Float.compare(sharpness, 0.0f) == 0
                && Float.compare(shadowLift, 0.0f) == 0;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof VideoAdjustment that)) return false;
        return Float.compare(that.saturation, saturation) == 0
                && Float.compare(that.contrast, contrast) == 0
                && Float.compare(that.brightness, brightness) == 0
                && Float.compare(that.gamma, gamma) == 0
                && Float.compare(that.hue, hue) == 0
                && Float.compare(that.redGain, redGain) == 0
                && Float.compare(that.blueGain, blueGain) == 0
                && Float.compare(that.sharpness, sharpness) == 0
                && Float.compare(that.threshold, threshold) == 0
                && Float.compare(that.shadowLift, shadowLift) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                saturation,
                contrast,
                brightness,
                gamma,
                hue,
                redGain,
                blueGain,
                sharpness,
                threshold,
                shadowLift);
    }

    public static final class Builder {

        private float saturation = 1.0f;
        private float contrast = 1.0f;
        private float brightness = 0.0f;
        private float gamma = 1.0f;
        private float hue = 0.0f;
        private float redGain = 1.0f;
        private float blueGain = 1.0f;
        private float sharpness = 0.0f;
        private float threshold = 0.03f;
        private float shadowLift = 0.0f;

        public Builder setSaturation(float saturation) {
            this.saturation = sanitize(saturation, 1.0f);
            return this;
        }

        public Builder setContrast(float contrast) {
            this.contrast = sanitize(contrast, 1.0f);
            return this;
        }

        public Builder setBrightness(float brightness) {
            this.brightness = sanitize(brightness, 0.0f);
            return this;
        }

        public Builder setGamma(float gamma) {
            this.gamma = sanitize(gamma, 1.0f);
            return this;
        }

        public Builder setHue(float hue) {
            this.hue = sanitize(hue, 0.0f);
            return this;
        }

        public Builder setRedGain(float redGain) {
            this.redGain = sanitize(redGain, 1.0f);
            return this;
        }

        public Builder setBlueGain(float blueGain) {
            this.blueGain = sanitize(blueGain, 1.0f);
            return this;
        }

        public Builder setSharpness(float sharpness) {
            this.sharpness = sanitize(sharpness, 0.0f);
            return this;
        }

        public Builder setThreshold(float threshold) {
            this.threshold = sanitize(threshold, 0.03f);
            return this;
        }

        public Builder setShadowLift(float shadowLift) {
            this.shadowLift = sanitize(shadowLift, 0.0f);
            return this;
        }

        public VideoAdjustment build() {
            return new VideoAdjustment(this);
        }

        private static float sanitize(float value, float fallback) {
            if (!Float.isFinite(value)) return fallback;
            return value == 0.0f ? 0.0f : value;
        }
    }
}
