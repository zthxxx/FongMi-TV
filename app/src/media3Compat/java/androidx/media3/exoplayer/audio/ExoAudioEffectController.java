package androidx.media3.exoplayer.audio;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.media3.common.Player;
import androidx.media3.common.audio.AudioEffectParameters;
import androidx.media3.common.audio.AudioProcessor;
import androidx.media3.common.audio.BaseAudioProcessor;

import java.nio.ByteBuffer;

public final class ExoAudioEffectController {

    private final AudioProcessor processor = new PassthroughAudioProcessor();
    @Nullable private volatile AudioEffectParameters currentParameters;

    public ExoAudioEffectController(@Nullable Context context) {
    }

    public AudioProcessor getProcessor() {
        return processor;
    }

    public boolean apply(@Nullable Player player, @Nullable AudioEffectParameters parameters) {
        this.currentParameters = parameters;
        return true;
    }

    public void release() {
        this.currentParameters = null;
    }

    private static final class PassthroughAudioProcessor extends BaseAudioProcessor {

        @Override
        protected AudioFormat onConfigure(AudioFormat inputAudioFormat) {
            // Keep inactive so DefaultAudioSink bypasses with zero copy for all channel layouts (including 7.1 PCM).
            return AudioFormat.NOT_SET;
        }

        @Override
        public void queueInput(ByteBuffer inputBuffer) {
            int remaining = inputBuffer.remaining();
            if (remaining == 0) {
                return;
            }
            ByteBuffer output = replaceOutputBuffer(remaining);
            output.put(inputBuffer);
            output.flip();
        }
    }
}
