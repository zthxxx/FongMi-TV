package androidx.media3.common.audio;

import androidx.annotation.Nullable;

import java.nio.ByteBuffer;

public final class BufferedPlaybackPcmCapture implements AudioPcmSource {

    @Nullable private final PlaybackPcmCapture capture;
    private final Object lock = new Object();
    @Nullable private Object activeToken;
    @Nullable private volatile Stream currentStream;

    private final PlaybackPcmCapture.Sink sink = new PlaybackPcmCapture.Sink() {
        @Override
        public void onStreamStarted(
                Object periodUid,
                Object generation,
                AudioProcessor.AudioFormat format,
                long baseTimeUs) {
            synchronized (lock) {
                if (activeToken == null) return;
                TimedPcmBuffer buffer = new TimedPcmBuffer(activeToken);
                currentStream = new Stream(periodUid, generation, format, buffer);
            }
        }

        @Override
        public void onPcm(
                ByteBuffer buffer,
                long frameOffset,
                AudioProcessor.AudioFormat format,
                long baseTimeUs) {
            Stream stream = currentStream;
            if (stream != null) {
                stream.queue().offer(buffer, frameOffset, format, baseTimeUs);
            }
        }

        @Override
        public void onStreamEnded() {
            synchronized (lock) {
                currentStream = null;
            }
        }
    };

    public BufferedPlaybackPcmCapture(@Nullable PlaybackPcmCapture capture) {
        this.capture = capture;
    }

    @Override
    public boolean capture(@Nullable Object token) {
        synchronized (lock) {
            if (token == null) {
                activeToken = null;
                currentStream = null;
                if (capture != null) {
                    capture.setSink(null);
                }
                return true;
            }
            if (capture == null) {
                return false;
            }
            activeToken = token;
            currentStream = null;
            if (!capture.setSink(sink)) {
                activeToken = null;
                return false;
            }
            return true;
        }
    }

    @Override
    public void drain(Runnable onDrained) {
        if (capture != null) {
            capture.drain(onDrained);
        } else if (onDrained != null) {
            onDrained.run();
        }
    }

    @Override
    @Nullable
    public Stream stream() {
        return currentStream;
    }
}
