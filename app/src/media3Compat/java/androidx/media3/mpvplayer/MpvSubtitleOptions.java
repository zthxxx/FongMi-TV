package androidx.media3.mpvplayer;

import androidx.annotation.Nullable;
import androidx.media3.common.text.SubtitleFontFile;

public final class MpvSubtitleOptions {

    public final double position;
    public final double verticalOffset;
    public final double scale;
    public final double bitmapSubtitleBrightness;
    public final double secondarySubtitlePosition;
    public final double secondaryVerticalOffset;
    public final boolean secondaryAssStyleOverride;
    @Nullable public final String fontFamily;
    @Nullable public final SubtitleFontFile fontFile;

    private MpvSubtitleOptions(Builder builder) {
        this.position = builder.position;
        this.verticalOffset = builder.verticalOffset;
        this.scale = builder.scale;
        this.bitmapSubtitleBrightness = builder.bitmapSubtitleBrightness;
        this.secondarySubtitlePosition = builder.secondarySubtitlePosition;
        this.secondaryVerticalOffset = builder.secondaryVerticalOffset;
        this.secondaryAssStyleOverride = builder.secondaryAssStyleOverride;
        this.fontFamily = builder.fontFamily;
        this.fontFile = builder.fontFile;
    }

    public static final class Builder {

        private double position = 100.0;
        private double verticalOffset;
        private double scale = 1.0;
        private double bitmapSubtitleBrightness = 1.0;
        private double secondarySubtitlePosition = 100.0;
        private double secondaryVerticalOffset;
        private boolean secondaryAssStyleOverride;
        @Nullable private String fontFamily;
        @Nullable private SubtitleFontFile fontFile;

        public Builder() {
        }

        public Builder setPosition(double position) {
            this.position = position;
            return this;
        }

        public Builder setVerticalOffset(double verticalOffset) {
            this.verticalOffset = verticalOffset;
            return this;
        }

        public Builder setScale(double scale) {
            this.scale = scale;
            return this;
        }

        public Builder setBitmapSubtitleBrightness(double brightness) {
            this.bitmapSubtitleBrightness = brightness;
            return this;
        }

        public Builder setSecondarySubtitlePosition(double position) {
            this.secondarySubtitlePosition = position;
            return this;
        }

        public Builder setSecondaryVerticalOffset(double verticalOffset) {
            this.secondaryVerticalOffset = verticalOffset;
            return this;
        }

        public Builder setSecondaryAssStyleOverride(boolean override) {
            this.secondaryAssStyleOverride = override;
            return this;
        }

        public Builder setFontFamily(@Nullable String fontFamily) {
            this.fontFamily = fontFamily;
            return this;
        }

        public Builder setFontFile(@Nullable SubtitleFontFile fontFile) {
            this.fontFile = fontFile;
            return this;
        }

        public Builder setCustomStyle(int foregroundColor, int backgroundColor, int edgeType, int edgeColor, double edgeWidth, double shadowOffset) {
            return this;
        }

        public Builder setSystemCaptionStyle() {
            return this;
        }

        public Builder setDefaultStyle(int foregroundColor, int backgroundColor, int edgeType, int edgeColor, double edgeWidth, double shadowOffset) {
            return this;
        }

        public MpvSubtitleOptions build() {
            return new MpvSubtitleOptions(this);
        }
    }
}
