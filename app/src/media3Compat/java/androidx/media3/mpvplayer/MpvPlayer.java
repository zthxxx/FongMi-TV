package androidx.media3.mpvplayer;

import android.content.Context;
import android.net.Uri;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.media3.common.C;
import androidx.media3.common.DiscMenuController;
import androidx.media3.common.DolbyVisionOutputPolicy;
import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;
import androidx.media3.common.SimpleBasePlayer;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.common.audio.AudioEffectParameters;
import androidx.media3.common.audio.PlaybackPcmCapture;
import androidx.media3.common.text.CueGroup;
import androidx.media3.common.text.SubtitleContent;
import androidx.media3.common.text.SubtitleOffsets;
import androidx.media3.common.text.SubtitleSelectionState;
import androidx.media3.common.util.Consumer;
import androidx.media3.common.util.NullableType;
import androidx.media3.common.util.Util;
import androidx.media3.datasource.DataSource;
import androidx.media3.exoplayer.text.SubtitleTrackInfo;
import androidx.media3.mpvplayer.video.MpvVideoEqualizer;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

import java.io.File;
import java.util.List;

public class MpvPlayer extends SimpleBasePlayer implements DiscMenuController {

    public static final int VIDEO_EFFECTS_UNAVAILABLE = 0;
    public static final int VIDEO_EFFECTS_SUPPORTED = 1;
    public static final int VIDEO_EFFECTS_UNSUPPORTED_DIRECT_DOLBY_VISION_OUTPUT = 2;

    public static final int AUDIO_EFFECTS_UNAVAILABLE = 0;
    public static final int AUDIO_EFFECTS_SUPPORTED = 1;
    public static final int AUDIO_EFFECTS_UNSUPPORTED_PASSTHROUGH = 2;

    public enum VideoOutputOption {
        GPU_NEXT,
        VULKAN
    }

    public static final class AudioPassthroughChange {

        public final boolean enabled;
        public final ListenableFuture<Void> result;

        public AudioPassthroughChange(boolean enabled, ListenableFuture<Void> result) {
            this.enabled = enabled;
            this.result = result;
        }
    }

    @FunctionalInterface
    public interface AudioFilterListener {
        void onAudioFilterApplied(boolean success);
    }

    @FunctionalInterface
    public interface LogListener {
        void onLogMessage(String prefix, int level, String text);
    }

    @FunctionalInterface
    public interface StartupScriptListener {
        void onStartupScriptLoaded(File file, boolean success);
    }

    @FunctionalInterface
    public interface ScriptLoadListener {
        void onScriptLoaded(boolean success, long clientId);
    }

    public static final class Builder {

        @Nullable private final Context context;
        private MpvDecoderMode videoDecoderMode = MpvDecoderMode.AUTO;
        @Nullable private MpvPlayerConfig config;

        public Builder(@Nullable Context context) {
            this.context = context != null ? context.getApplicationContext() : null;
        }

        public Builder setVideoDecoderMode(@Nullable MpvDecoderMode mode) {
            this.videoDecoderMode = mode != null ? mode : MpvDecoderMode.AUTO;
            return this;
        }

        public Builder setConfig(@Nullable MpvPlayerConfig config) {
            this.config = config;
            return this;
        }

        public MpvPlayer build() {
            Looper looper = context != null ? context.getMainLooper() : Util.getCurrentOrMainLooper();
            return new MpvPlayer(looper, videoDecoderMode, config);
        }
    }

    private final State state = new State.Builder().build();
    private final PlaybackPcmCapture playbackPcmCapture = new PlaybackPcmCapture() {
        @Override
        public Status getStatus() {
            return Status.NATIVE_CAPTURE_UNAVAILABLE;
        }
    };

    private MpvDecoderMode videoDecoderMode;
    private SubtitleOffsets subtitleOffsets = SubtitleOffsets.ZERO;

    protected MpvPlayer(Looper applicationLooper, MpvDecoderMode videoDecoderMode, @Nullable MpvPlayerConfig config) {
        super(applicationLooper);
        this.videoDecoderMode = videoDecoderMode != null ? videoDecoderMode : MpvDecoderMode.AUTO;
    }

    public static boolean isAvailable() {
        return MpvLibrary.isAvailable();
    }

    public static boolean supportsDrm(@Nullable MediaItem mediaItem) {
        return false;
    }

    @Override
    protected State getState() {
        return state;
    }

    // DiscMenuController

    @Override
    public boolean isNavigationPlayback() {
        return false;
    }

    @Override
    public boolean isActive() {
        return false;
    }

    @Override
    public boolean sendAction(String action) {
        return false;
    }

    @Override
    public boolean open(String action, @Nullable Consumer<OpenResult> callback) {
        return false;
    }

    @Override
    public boolean supportsPointer() {
        return false;
    }

    // Logging

    public void setVerboseLoggingEnabled(boolean enabled) {
    }

    public void setLogListener(int minLevel, @Nullable LogListener listener) {
    }

    // Scripts

    public void setStartupScripts(@Nullable List<File> scripts, @Nullable StartupScriptListener listener) {
    }

    public boolean loadScript(@Nullable String path, @Nullable ScriptLoadListener listener) {
        return false;
    }

    public void unloadScript(long clientId) {
    }

    @Nullable
    public String getScriptData(@Nullable String key) {
        return null;
    }

    @Nullable
    public String getInputBindings() {
        return null;
    }

    public boolean runScriptBinding(@Nullable String binding) {
        return false;
    }

    // Decoder mode

    public MpvDecoderMode getVideoDecoderMode() {
        return videoDecoderMode;
    }

    public void setVideoDecoderMode(@Nullable MpvDecoderMode mode) {
        this.videoDecoderMode = mode != null ? mode : MpvDecoderMode.AUTO;
    }

    // Motion interpolation

    public void addMotionInterpolationListener(@Nullable Runnable listener) {
    }

    public void removeMotionInterpolationListener(@Nullable Runnable listener) {
    }

    public boolean isMotionInterpolationSupported() {
        return false;
    }

    public boolean isMotionInterpolationUpdatePending() {
        return false;
    }

    public boolean canSetMotionInterpolationFps() {
        return false;
    }

    public int getMotionInterpolationFps() {
        return 0;
    }

    public float getMotionInterpolationEffectiveTargetFps() {
        return 0.0f;
    }

    public ListenableFuture<Void> setMotionInterpolationFps(int fps) {
        return Futures.immediateCancelledFuture();
    }

    // Dolby Vision & Video output

    public ListenableFuture<Boolean> setDolbyVisionOutputPolicy(@DolbyVisionOutputPolicy.Mode int policy) {
        return Futures.immediateFuture(false);
    }

    @Nullable
    public Integer getPendingDolbyVisionOutputPolicy() {
        return null;
    }

    public boolean canSetVideoOutput() {
        return false;
    }

    public boolean canSetVideoOutputOption() {
        return false;
    }

    @Nullable
    public Boolean getPendingVideoOutput(@Nullable VideoOutputOption option) {
        return null;
    }

    public ListenableFuture<Void> setVideoOutput(@Nullable VideoOutputOption option, boolean enabled) {
        return Futures.immediateCancelledFuture();
    }

    // Video effects

    public int getVideoEffectsSupport() {
        return VIDEO_EFFECTS_UNAVAILABLE;
    }

    public boolean isVideoSharpnessSupported() {
        return false;
    }

    public void setVideoEqualizer(@Nullable MpvVideoEqualizer equalizer) {
    }

    // Audio output, effects, passthrough, PCM capture

    public void setAudioOutputListener(@Nullable Runnable listener) {
    }

    public void setAudioFilterListener(@Nullable AudioFilterListener listener) {
    }

    public int getAudioEffectsSupport() {
        return AUDIO_EFFECTS_UNAVAILABLE;
    }

    public int getAudioChannelCount() {
        return Format.NO_VALUE;
    }

    public boolean setAudioEffectParameters(@Nullable AudioEffectParameters parameters) {
        return false;
    }

    public ListenableFuture<Void> setAudioPassthroughEnabled(boolean enabled) {
        return Futures.immediateCancelledFuture();
    }

    @Nullable
    public AudioPassthroughChange getPendingAudioPassthroughChange() {
        return null;
    }

    public PlaybackPcmCapture getPlaybackPcmCapture() {
        return playbackPcmCapture;
    }

    public boolean isExternalAudioTrack(@Nullable TrackSelectionOverride track) {
        return false;
    }

    // Subtitles

    public void setSubtitleContentLoader(@Nullable MpvSubtitleContentLoader loader) {
    }

    public void setSubtitleOptions(@Nullable MpvSubtitleOptions options) {
    }

    public void setSubtitleOutputVisibility(boolean primaryVisible, boolean secondaryVisible) {
    }

    public SubtitleSelectionState getSubtitleSelectionState() {
        return SubtitleSelectionState.EMPTY;
    }

    public SubtitleContent getSubtitleContentForSelection(@Nullable TrackSelectionOverride selection) {
        return SubtitleContent.UNSUPPORTED;
    }

    public SubtitleOffsets getSubtitleOffsets() {
        return subtitleOffsets;
    }

    public void setSubtitleOffsets(@Nullable SubtitleOffsets offsets) {
        this.subtitleOffsets = offsets != null ? offsets : SubtitleOffsets.ZERO;
    }

    public void setSubtitleContentEnabled(boolean enabled) {
    }

    public boolean canRetrySubtitleContent(@Nullable Format format) {
        return false;
    }

    public void retrySubtitleContent(@Nullable Format format) {
    }

    public void resetSecondaryTextTrackSelection() {
    }

    public void setSecondaryTextTrackAutoSelectionEnabled(boolean enabled) {
    }

    public void setSecondaryTextTrackSelectionOverride(@Nullable TrackSelectionOverride selection) {
    }

    @Nullable
    public SubtitleTrackInfo getSubtitleTrackInfo(@Nullable TrackSelectionOverride selection) {
        return null;
    }

    public SubtitleTrackInfo.LiveOutput getSubtitleLiveOutput(@Nullable TrackSelectionOverride selection) {
        return SubtitleTrackInfo.LiveOutput.NONE;
    }

    public Runnable observeSubtitleText(@Nullable TrackSelectionOverride selection, @Nullable Consumer<String> listener) {
        return () -> {};
    }

    public Runnable observeBitmapSubtitleOutput(@Nullable TrackSelectionOverride selection, @Nullable Consumer<CueGroup> listener) {
        return () -> {};
    }

    @Nullable
    public Uri getExternalSubtitleUri(@Nullable TrackSelectionOverride selection) {
        return null;
    }

    public boolean canAddSubtitle() {
        return false;
    }

    public boolean addSubtitleUnselected(@Nullable MediaItem.SubtitleConfiguration subtitle, @Nullable Consumer<@NullableType TrackSelectionOverride> onCompleted) {
        return false;
    }

    public boolean addSubtitle(@Nullable MediaItem.SubtitleConfiguration subtitle, @Nullable Consumer<@NullableType TrackSelectionOverride> onCompleted) {
        return false;
    }

    // End trim & Disc

    public void setEndTrimDurationMs(long endingMs) {
    }

    public boolean isEndTrimManaged() {
        return false;
    }

    public long getUntrimmedDurationMs() {
        return C.TIME_UNSET;
    }

    public void setDiscDataSourceFactory(@Nullable DataSource.Factory dataSourceFactory) {
    }
}
