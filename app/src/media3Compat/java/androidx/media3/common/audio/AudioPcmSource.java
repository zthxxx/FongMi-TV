package androidx.media3.common.audio;

import androidx.annotation.Nullable;

public interface AudioPcmSource {

    record Stream(
            Object periodUid,
            Object generation,
            AudioProcessor.AudioFormat format,
            TimedPcmBuffer queue) {
    }

    boolean capture(@Nullable Object token);

    void drain(Runnable onDrained);

    @Nullable
    Stream stream();
}
