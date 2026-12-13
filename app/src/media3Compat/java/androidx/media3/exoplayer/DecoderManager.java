package androidx.media3.exoplayer;

import androidx.annotation.Nullable;
import androidx.media3.exoplayer.trackselection.DecodeTrackSelector;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

public final class DecoderManager {

    private final Set<DecodeTrackSelector> trackSelectors = new CopyOnWriteArraySet<>();
    private volatile DecoderMode audioMode;
    private volatile DecoderMode videoMode;
    @Nullable private ExoPlayer player;

    public DecoderManager() {
        this(DecoderMode.AUTO, DecoderMode.AUTO);
    }

    public DecoderManager(@Nullable DecoderMode audioMode, @Nullable DecoderMode videoMode) {
        this.audioMode = audioMode == null ? DecoderMode.AUTO : audioMode;
        this.videoMode = videoMode == null ? DecoderMode.AUTO : videoMode;
    }

    public DecoderMode getAudioMode() {
        return audioMode;
    }

    public DecoderMode getVideoMode() {
        return videoMode;
    }

    public void attach(@Nullable ExoPlayer player) {
        this.player = player;
    }

    public void detach() {
        this.player = null;
        trackSelectors.clear();
    }

    public void registerTrackSelector(@Nullable DecodeTrackSelector trackSelector) {
        if (trackSelector == null) {
            return;
        }
        trackSelectors.add(trackSelector);
        trackSelector.setDecoderModes(audioMode, videoMode);
    }

    public void selectAudioDecoder(@Nullable DecoderMode mode) {
        DecoderMode next = mode == null ? DecoderMode.AUTO : mode;
        if (this.audioMode == next) {
            return;
        }
        this.audioMode = next;
        updateTrackSelectors();
    }

    public void selectVideoDecoder(@Nullable DecoderMode mode) {
        DecoderMode next = mode == null ? DecoderMode.AUTO : mode;
        if (this.videoMode == next) {
            return;
        }
        this.videoMode = next;
        updateTrackSelectors();
    }

    private void updateTrackSelectors() {
        DecoderMode currentAudio = audioMode;
        DecoderMode currentVideo = videoMode;
        for (DecodeTrackSelector selector : trackSelectors) {
            selector.setDecoderModes(currentAudio, currentVideo);
        }
    }
}
