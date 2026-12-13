package androidx.media3.common.audio;

import androidx.media3.common.C;
import androidx.media3.common.util.Util;

import java.io.ByteArrayOutputStream;

public final class Pcm16MonoConverter {

    private static final byte[] EMPTY = new byte[0];

    private final int inputSampleRate;
    private final int targetSampleRate;
    private final int channelCount;
    private final int encoding;
    private final int bytesPerFrame;
    private final double step;

    private boolean hasPreviousSample;
    private float previousSample;
    private double sourcePosition;

    public Pcm16MonoConverter(AudioProcessor.AudioFormat inputFormat, int targetSampleRate) {
        this.inputSampleRate = inputFormat.sampleRate;
        this.targetSampleRate = targetSampleRate;
        this.channelCount = Math.max(1, inputFormat.channelCount);
        this.encoding = inputFormat.encoding;
        int computedFrameSize = inputFormat.bytesPerFrame;
        if (computedFrameSize <= 0) {
            computedFrameSize = Util.getPcmFrameSize(this.encoding, this.channelCount);
        }
        this.bytesPerFrame = computedFrameSize;
        this.step = targetSampleRate > 0 ? (double) inputSampleRate / targetSampleRate : 1.0;
    }

    public byte[] encode(byte[] pcm) {
        if (pcm == null || pcm.length == 0 || bytesPerFrame <= 0 || inputSampleRate <= 0 || targetSampleRate <= 0) {
            return EMPTY;
        }
        int frameCount = pcm.length / bytesPerFrame;
        if (frameCount <= 0) {
            return EMPTY;
        }
        if (inputSampleRate == targetSampleRate && channelCount == 1 && encoding == C.ENCODING_PCM_16BIT) {
            int validBytes = frameCount * bytesPerFrame;
            if (validBytes == pcm.length) {
                return pcm.clone();
            }
            byte[] copy = new byte[validBytes];
            System.arraycopy(pcm, 0, copy, 0, validBytes);
            return copy;
        }

        float[] mono = decodeToMonoFloat(pcm, frameCount);
        if (inputSampleRate == targetSampleRate) {
            byte[] out = new byte[frameCount * 2];
            for (int i = 0; i < frameCount; i++) {
                writePcm16(out, i * 2, mono[i]);
            }
            return out;
        }

        int estimatedSamples = (int) Math.ceil((frameCount + 1) / step) + 2;
        ByteArrayOutputStream out = new ByteArrayOutputStream(Math.max(16, estimatedSamples * 2));
        while (hasPreviousSample && sourcePosition < 0.0) {
            double frac = sourcePosition + 1.0;
            float sample = (float) (previousSample * (1.0 - frac) + mono[0] * frac);
            writePcm16(out, sample);
            sourcePosition += step;
        }
        while (sourcePosition < frameCount - 1) {
            int idx = (int) sourcePosition;
            double frac = sourcePosition - idx;
            float sample = (float) (mono[idx] * (1.0 - frac) + mono[idx + 1] * frac);
            writePcm16(out, sample);
            sourcePosition += step;
        }
        previousSample = mono[frameCount - 1];
        hasPreviousSample = true;
        sourcePosition -= frameCount;
        return out.toByteArray();
    }

    public byte[] finish() {
        if (!hasPreviousSample || inputSampleRate == targetSampleRate || targetSampleRate <= 0) {
            reset();
            return EMPTY;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(16);
        while (sourcePosition < 0.0) {
            writePcm16(out, previousSample);
            sourcePosition += step;
        }
        reset();
        return out.toByteArray();
    }

    private void reset() {
        hasPreviousSample = false;
        previousSample = 0.0f;
        sourcePosition = 0.0;
    }

    private float[] decodeToMonoFloat(byte[] pcm, int frameCount) {
        float[] mono = new float[frameCount];
        int bytesPerSample = bytesPerFrame / channelCount;
        int offset = 0;
        for (int frame = 0; frame < frameCount; frame++) {
            float sum = 0.0f;
            for (int ch = 0; ch < channelCount; ch++) {
                sum += readSample(pcm, offset, encoding);
                offset += bytesPerSample;
            }
            mono[frame] = sum / channelCount;
        }
        return mono;
    }

    private static float readSample(byte[] pcm, int offset, int encoding) {
        return switch (encoding) {
            case C.ENCODING_PCM_8BIT -> ((pcm[offset] & 0xFF) - 128) / 128.0f;
            case C.ENCODING_PCM_16BIT -> {
                short s = (short) ((pcm[offset] & 0xFF) | (pcm[offset + 1] << 8));
                yield s / 32768.0f;
            }
            case C.ENCODING_PCM_24BIT -> {
                int v = (pcm[offset] & 0xFF)
                        | ((pcm[offset + 1] & 0xFF) << 8)
                        | (pcm[offset + 2] << 16);
                yield v / 8388608.0f;
            }
            case C.ENCODING_PCM_32BIT -> {
                int v = (pcm[offset] & 0xFF)
                        | ((pcm[offset + 1] & 0xFF) << 8)
                        | ((pcm[offset + 2] & 0xFF) << 16)
                        | (pcm[offset + 3] << 24);
                yield (float) (v / 2147483648.0);
            }
            case C.ENCODING_PCM_FLOAT -> {
                int bits = (pcm[offset] & 0xFF)
                        | ((pcm[offset + 1] & 0xFF) << 8)
                        | ((pcm[offset + 2] & 0xFF) << 16)
                        | ((pcm[offset + 3] & 0xFF) << 24);
                yield Float.intBitsToFloat(bits);
            }
            default -> 0.0f;
        };
    }

    private static short floatToPcm16(float sample) {
        float clamped = Math.max(-1.0f, Math.min(1.0f, sample));
        int scaled = Math.round(clamped * 32767.0f);
        return (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, scaled));
    }

    private static void writePcm16(byte[] out, int offset, float sample) {
        short s = floatToPcm16(sample);
        out[offset] = (byte) (s & 0xFF);
        out[offset + 1] = (byte) ((s >> 8) & 0xFF);
    }

    private static void writePcm16(ByteArrayOutputStream out, float sample) {
        short s = floatToPcm16(sample);
        out.write(s & 0xFF);
        out.write((s >> 8) & 0xFF);
    }
}
