package androidx.media3.exoplayer.audio;

import androidx.annotation.Nullable;
import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.common.audio.PlaybackPcmCapture;
import androidx.media3.exoplayer.ExoPlayer;

import java.nio.ByteBuffer;

public final class CapturingAudioProcessor implements AudioProcessor, PlaybackPcmCapture {

    @Nullable private final AudioProcessor delegate;
    @Nullable private volatile ExoPlayer player;
    private volatile AudioFormat configuredInputFormat = AudioFormat.NOT_SET;
    private boolean delegateActive;

    public CapturingAudioProcessor(@Nullable AudioProcessor delegate) {
        this.delegate = delegate;
    }

    public void bindToPlayer(@Nullable ExoPlayer player) {
        this.player = player;
    }

    @Override
    public Status getStatus() {
        ExoPlayer bound = player;
        if (bound != null && bound.isTunnelingEnabled()) {
            return Status.TUNNELING;
        }
        if (AudioFormat.NOT_SET.equals(configuredInputFormat)) {
            return Status.PENDING;
        }
        return Status.UNSUPPORTED_OUTPUT;
    }

    @Override
    public boolean setSink(@Nullable Sink sink) {
        return false;
    }

    @Override
    public void drain(@Nullable Runnable onDrained) {
        if (onDrained != null) {
            onDrained.run();
        }
    }

    @Override
    public long getDurationAfterProcessorApplied(long durationUs) {
        return delegate != null ? delegate.getDurationAfterProcessorApplied(durationUs) : durationUs;
    }

    @Override
    public AudioFormat configure(AudioFormat inputAudioFormat) throws UnhandledAudioFormatException {
        configuredInputFormat = inputAudioFormat;
        if (delegate == null) {
            delegateActive = false;
            return AudioFormat.NOT_SET;
        }
        AudioFormat outputFormat = delegate.configure(inputAudioFormat);
        delegateActive = delegate.isActive();
        return delegateActive ? outputFormat : AudioFormat.NOT_SET;
    }

    @Override
    public boolean isActive() {
        return delegate != null && delegateActive;
    }

    @Override
    public void queueInput(ByteBuffer inputBuffer) {
        if (delegate != null && delegateActive) {
            delegate.queueInput(inputBuffer);
        }
    }

    @Override
    public void queueEndOfStream() {
        if (delegate != null && delegateActive) {
            delegate.queueEndOfStream();
        }
    }

    @Override
    public ByteBuffer getOutput() {
        if (delegate != null && delegateActive) {
            return delegate.getOutput();
        }
        return EMPTY_BUFFER;
    }

    @Override
    public boolean isEnded() {
        return delegate == null || !delegateActive || delegate.isEnded();
    }

    @Override
    public void flush() {
        if (delegate != null) {
            delegate.flush();
            delegateActive = delegate.isActive();
        } else {
            delegateActive = false;
        }
    }

    @Override
    public void flush(StreamMetadata streamMetadata) {
        if (delegate != null) {
            delegate.flush(streamMetadata);
            delegateActive = delegate.isActive();
        } else {
            delegateActive = false;
        }
    }

    @Override
    public void reset() {
        if (delegate != null) {
            delegate.reset();
        }
        delegateActive = false;
        configuredInputFormat = AudioFormat.NOT_SET;
    }
}
