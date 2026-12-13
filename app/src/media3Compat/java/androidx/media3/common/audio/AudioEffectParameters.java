package androidx.media3.common.audio;

import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.Objects;

public final class AudioEffectParameters {

    public static final AudioEffectParameters DEFAULT = new Builder().build();

    public final int[] equalizerFrequenciesHz;
    public final short[] equalizerLevelsMillibels;
    public final float stability;
    public final int boostMillibels;
    public final int preampMillibels;
    public final int centerGainMillibels;
    public final float balance;
    public final int channelMode;
    public final boolean loudnessEnabled;

    private AudioEffectParameters(Builder builder) {
        this.equalizerFrequenciesHz = builder.equalizerFrequenciesHz.clone();
        this.equalizerLevelsMillibels = builder.equalizerLevelsMillibels.clone();
        this.stability = builder.stability;
        this.boostMillibels = builder.boostMillibels;
        this.preampMillibels = builder.preampMillibels;
        this.centerGainMillibels = builder.centerGainMillibels;
        this.balance = builder.balance;
        this.channelMode = builder.channelMode;
        this.loudnessEnabled = builder.loudnessEnabled;
    }

    public static boolean isCenterGainAvailable(int channelCount) {
        return channelCount == 6 || channelCount == 8;
    }

    public boolean isDefault() {
        return equals(DEFAULT);
    }

    public int[] getEqualizerFrequenciesHz() {
        return equalizerFrequenciesHz.clone();
    }

    public short[] getEqualizerLevelsMillibels() {
        return equalizerLevelsMillibels.clone();
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof AudioEffectParameters that)) return false;
        return Float.compare(that.stability, stability) == 0
                && boostMillibels == that.boostMillibels
                && preampMillibels == that.preampMillibels
                && centerGainMillibels == that.centerGainMillibels
                && Float.compare(that.balance, balance) == 0
                && channelMode == that.channelMode
                && loudnessEnabled == that.loudnessEnabled
                && Arrays.equals(equalizerFrequenciesHz, that.equalizerFrequenciesHz)
                && Arrays.equals(equalizerLevelsMillibels, that.equalizerLevelsMillibels);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(
                stability,
                boostMillibels,
                preampMillibels,
                centerGainMillibels,
                balance,
                channelMode,
                loudnessEnabled);
        result = 31 * result + Arrays.hashCode(equalizerFrequenciesHz);
        result = 31 * result + Arrays.hashCode(equalizerLevelsMillibels);
        return result;
    }

    public static final class Builder {

        private int[] equalizerFrequenciesHz = new int[0];
        private short[] equalizerLevelsMillibels = new short[0];
        private float stability = 0.0f;
        private int boostMillibels = 0;
        private int preampMillibels = 0;
        private int centerGainMillibels = 0;
        private float balance = 0.0f;
        private int channelMode = AudioChannelMode.AUTO;
        private boolean loudnessEnabled = false;

        public Builder setEqualizerBands(@Nullable int[] frequenciesHz, @Nullable short[] levelsMillibels) {
            if (frequenciesHz == null || levelsMillibels == null || frequenciesHz.length == 0 || levelsMillibels.length == 0) {
                this.equalizerFrequenciesHz = new int[0];
                this.equalizerLevelsMillibels = new short[0];
            } else {
                int count = Math.min(frequenciesHz.length, levelsMillibels.length);
                this.equalizerFrequenciesHz = Arrays.copyOf(frequenciesHz, count);
                this.equalizerLevelsMillibels = Arrays.copyOf(levelsMillibels, count);
            }
            return this;
        }

        public Builder setStability(float stability) {
            this.stability = Float.isFinite(stability) ? Math.max(0.0f, Math.min(1.0f, stability)) : 0.0f;
            return this;
        }

        public Builder setBoostMillibels(int boostMillibels) {
            this.boostMillibels = boostMillibels;
            return this;
        }

        public Builder setPreampMillibels(int preampMillibels) {
            this.preampMillibels = preampMillibels;
            return this;
        }

        public Builder setCenterGainMillibels(int centerGainMillibels) {
            this.centerGainMillibels = centerGainMillibels;
            return this;
        }

        public Builder setBalance(float balance) {
            this.balance = Float.isFinite(balance) ? Math.max(-1.0f, Math.min(1.0f, balance)) : 0.0f;
            return this;
        }

        public Builder setChannelMode(int channelMode) {
            this.channelMode = AudioChannelMode.clamp(channelMode);
            return this;
        }

        public Builder setLoudnessEnabled(boolean loudnessEnabled) {
            this.loudnessEnabled = loudnessEnabled;
            return this;
        }

        public AudioEffectParameters build() {
            return new AudioEffectParameters(this);
        }
    }
}
