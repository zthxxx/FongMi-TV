package androidx.media3.common.audio;

public final class AudioChannelMode {

    public static final int AUTO = 0;
    public static final int STEREO = 1;
    public static final int MONO = 2;
    public static final int REVERSE = 3;

    private AudioChannelMode() {
    }

    public static int clamp(int mode) {
        return Math.max(AUTO, Math.min(REVERSE, mode));
    }

    public static boolean isAuto(int mode) {
        return clamp(mode) == AUTO;
    }

    public static boolean isAvailable(int channelCount) {
        return channelCount >= 2;
    }

    public static boolean isAvailable(int mode, int channelCount) {
        if (channelCount < 2) return false;
        int clamped = clamp(mode);
        return clamped != STEREO || channelCount > 2;
    }

    public static int resolve(int mode, int channelCount) {
        int clamped = clamp(mode);
        return isAvailable(clamped, channelCount) ? clamped : AUTO;
    }

    public static boolean canBalance(int mode) {
        return clamp(mode) != MONO;
    }
}
