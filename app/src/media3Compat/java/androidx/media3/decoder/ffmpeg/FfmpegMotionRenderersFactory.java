package androidx.media3.decoder.ffmpeg;

import android.content.Context;
import android.os.Handler;

import androidx.annotation.Nullable;
import androidx.media3.common.DolbyVisionOutputPolicy;
import androidx.media3.exoplayer.DecoderManager;
import androidx.media3.exoplayer.DecoderMode;
import androidx.media3.exoplayer.Renderer;
import androidx.media3.exoplayer.audio.AudioRendererEventListener;
import androidx.media3.exoplayer.audio.AudioSink;
import androidx.media3.exoplayer.mediacodec.MediaCodecInfo;
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector;
import androidx.media3.exoplayer.video.VideoRendererEventListener;

import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.NextRenderersFactory;

import java.util.ArrayList;
import java.util.List;

// Extends NextRenderersFactory (io.github.anilbeesetti:nextlib-media3ext:1.11.1-0.19.0) so Media3
// gets FFmpeg audio/video software fallback plus native libass/PGS/VobSub/DVB subtitle rendering.
public class FfmpegMotionRenderersFactory extends NextRenderersFactory {

    @Nullable private DecoderManager decoderManager;
    private boolean surfaceControlFrameRetentionEnabled;
    private boolean audioPassthroughEnabled = true;
    private @DolbyVisionOutputPolicy.Mode int dolbyVisionOutputPolicy = DolbyVisionOutputPolicy.AUTO;
    private boolean runtimeUpdatesEnabled;

    public FfmpegMotionRenderersFactory(Context context) {
        super(context);
    }

    public FfmpegMotionRenderersFactory(Context context, int targetFps, int maxHeight, boolean enabled) {
        super(context);
    }

    public FfmpegMotionRenderersFactory setDecoderManager(@Nullable DecoderManager decoderManager) {
        this.decoderManager = decoderManager;
        return this;
    }

    public FfmpegMotionRenderersFactory setEnableSurfaceControlFrameRetention(boolean enabled) {
        this.surfaceControlFrameRetentionEnabled = enabled;
        return this;
    }

    public FfmpegMotionRenderersFactory setAudioPassthroughEnabled(boolean enabled) {
        this.audioPassthroughEnabled = enabled;
        return this;
    }

    public FfmpegMotionRenderersFactory setDolbyVisionOutputPolicy(@DolbyVisionOutputPolicy.Mode int policy) {
        this.dolbyVisionOutputPolicy = policy;
        return this;
    }

    public FfmpegMotionRenderersFactory setEnableRuntimeUpdates(boolean enabled) {
        this.runtimeUpdatesEnabled = enabled;
        return this;
    }

    protected boolean isAudioPassthroughEnabled() {
        return audioPassthroughEnabled;
    }

    protected @DolbyVisionOutputPolicy.Mode int getDolbyVisionOutputPolicy() {
        return dolbyVisionOutputPolicy;
    }

    @Override
    protected void buildVideoRenderers(
            Context context,
            @ExtensionRendererMode int extensionRendererMode,
            MediaCodecSelector mediaCodecSelector,
            boolean enableDecoderFallback,
            Handler eventHandler,
            VideoRendererEventListener eventListener,
            long allowedVideoJoiningTimeMs,
            ArrayList<Renderer> out) {
        DecoderMode mode = decoderManager != null ? decoderManager.getVideoMode() : DecoderMode.AUTO;
        @ExtensionRendererMode int resolvedMode = resolveExtensionRendererMode(extensionRendererMode, mode);
        MediaCodecSelector resolvedSelector = resolveCodecSelector(mediaCodecSelector, mode);
        super.buildVideoRenderers(
                context,
                resolvedMode,
                resolvedSelector,
                enableDecoderFallback,
                eventHandler,
                eventListener,
                allowedVideoJoiningTimeMs,
                out);
    }

    @Override
    protected void buildAudioRenderers(
            Context context,
            @ExtensionRendererMode int extensionRendererMode,
            MediaCodecSelector mediaCodecSelector,
            boolean enableDecoderFallback,
            AudioSink audioSink,
            Handler eventHandler,
            AudioRendererEventListener eventListener,
            ArrayList<Renderer> out) {
        DecoderMode mode = decoderManager != null ? decoderManager.getAudioMode() : DecoderMode.AUTO;
        @ExtensionRendererMode int resolvedMode = resolveExtensionRendererMode(extensionRendererMode, mode);
        MediaCodecSelector resolvedSelector = resolveCodecSelector(mediaCodecSelector, mode);
        super.buildAudioRenderers(
                context,
                resolvedMode,
                resolvedSelector,
                enableDecoderFallback,
                audioSink,
                eventHandler,
                eventListener,
                out);
    }

    private static @ExtensionRendererMode int resolveExtensionRendererMode(
            @ExtensionRendererMode int baseMode, DecoderMode decoderMode) {
        return switch (decoderMode) {
            case FFMPEG -> EXTENSION_RENDERER_MODE_PREFER;
            case AUTO, HARDWARE, SOFTWARE -> baseMode;
        };
    }

    private static MediaCodecSelector resolveCodecSelector(MediaCodecSelector base, DecoderMode decoderMode) {
        return switch (decoderMode) {
            case SOFTWARE -> MediaCodecSelector.PREFER_SOFTWARE;
            case HARDWARE -> (mimeType, requiresSecureDecoder, requiresTunnelingDecoder) -> {
                List<MediaCodecInfo> infos = base.getDecoderInfos(
                        mimeType, requiresSecureDecoder, requiresTunnelingDecoder);
                List<MediaCodecInfo> hardware = new ArrayList<>();
                for (MediaCodecInfo info : infos) {
                    if (!info.softwareOnly) {
                        hardware.add(info);
                    }
                }
                return hardware.isEmpty() ? infos : hardware;
            };
            case AUTO, FFMPEG -> base;
        };
    }
}
