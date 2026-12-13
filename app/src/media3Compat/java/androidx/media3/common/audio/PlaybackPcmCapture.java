package androidx.media3.common.audio;

import androidx.annotation.Nullable;

import java.nio.ByteBuffer;

public interface PlaybackPcmCapture {

    enum Status {
        AVAILABLE,
        PENDING,
        PASSTHROUGH,
        TUNNELING,
        NATIVE_CAPTURE_UNAVAILABLE,
        UNSUPPORTED_OUTPUT
    }

    interface Sink {

        void onStreamStarted(
                Object periodUid,
                Object generation,
                AudioProcessor.AudioFormat format,
                long baseTimeUs);

        void onPcm(
                ByteBuffer buffer,
                long frameOffset,
                AudioProcessor.AudioFormat format,
                long baseTimeUs);

        void onStreamEnded();
    }

    Status getStatus();

    default boolean setSink(@Nullable Sink sink) {
        return false;
    }

    default void drain(Runnable onDrained) {
        if (onDrained != null) {
            onDrained.run();
        }
    }
}
