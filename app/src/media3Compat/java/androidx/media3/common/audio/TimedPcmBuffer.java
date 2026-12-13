package androidx.media3.common.audio;

import androidx.annotation.Nullable;
import androidx.media3.common.C;

import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.function.LongConsumer;

public final class TimedPcmBuffer {

    private static final int MAX_BUFFERED_BYTES = 4 * 1024 * 1024;

    public record Chunk(byte[] pcm, long startUs, long endUs) {
    }

    @Nullable public final Object token;

    private final ArrayDeque<Chunk> queue = new ArrayDeque<>();
    private int bufferedBytes;
    private boolean overflowed;
    @Nullable private LongConsumer inputListener;

    public TimedPcmBuffer(@Nullable Object token) {
        this.token = token;
    }

    public synchronized void setInputListener(@Nullable LongConsumer listener) {
        this.inputListener = listener;
    }

    public synchronized void clearInputListener(@Nullable LongConsumer listener) {
        if (this.inputListener == listener) {
            this.inputListener = null;
        }
    }

    public synchronized boolean hasOverflowed() {
        return overflowed;
    }

    @Nullable
    public synchronized Chunk peek() {
        return queue.peekFirst();
    }

    @Nullable
    public synchronized Chunk remove() {
        Chunk removed = queue.pollFirst();
        if (removed != null) {
            bufferedBytes = Math.max(0, bufferedBytes - removed.pcm.length);
        }
        return removed;
    }

    public synchronized void clear() {
        queue.clear();
        bufferedBytes = 0;
        overflowed = false;
    }

    public void offer(
            ByteBuffer buffer,
            long frameOffset,
            AudioProcessor.AudioFormat format,
            long baseTimeUs) {
        if (buffer == null || format == null || format.bytesPerFrame <= 0 || format.sampleRate <= 0) {
            return;
        }
        ByteBuffer duplicate = buffer.duplicate();
        int remaining = duplicate.remaining();
        int alignedBytes = remaining - (remaining % format.bytesPerFrame);
        if (alignedBytes <= 0) {
            return;
        }
        byte[] pcm = new byte[alignedBytes];
        duplicate.get(pcm);
        long frames = alignedBytes / format.bytesPerFrame;
        long startUs = baseTimeUs + (frameOffset * C.MICROS_PER_SECOND) / format.sampleRate;
        long endUs = baseTimeUs + ((frameOffset + frames) * C.MICROS_PER_SECOND) / format.sampleRate;
        offer(pcm, startUs, endUs);
    }

    public void offer(byte[] pcm, long startUs, long endUs) {
        if (pcm == null || pcm.length == 0) {
            return;
        }
        LongConsumer listener;
        long firstEndUs;
        synchronized (this) {
            if (overflowed || bufferedBytes + pcm.length > MAX_BUFFERED_BYTES) {
                overflowed = true;
                listener = inputListener;
                Chunk head = queue.peekFirst();
                firstEndUs = head != null ? head.endUs : endUs;
            } else {
                queue.addLast(new Chunk(pcm, startUs, endUs));
                bufferedBytes += pcm.length;
                listener = inputListener;
                firstEndUs = queue.peekFirst().endUs;
            }
        }
        if (listener != null) {
            listener.accept(firstEndUs);
        }
    }
}
