package androidx.media3.mpvplayer;

import androidx.annotation.Nullable;
import androidx.media3.common.DecoderMode;

public enum MpvDecoderMode {
    AUTO,
    HARDWARE,
    SOFTWARE;

    public static MpvDecoderMode fromCommonDecoderMode(@Nullable DecoderMode mode) {
        if (mode == null) return AUTO;
        return switch (mode) {
            case HARDWARE -> HARDWARE;
            case SOFTWARE, FFMPEG -> SOFTWARE;
            default -> AUTO;
        };
    }

    public DecoderMode toCommonDecoderMode() {
        return switch (this) {
            case HARDWARE -> DecoderMode.HARDWARE;
            case SOFTWARE -> DecoderMode.FFMPEG;
            case AUTO -> DecoderMode.AUTO;
        };
    }
}
