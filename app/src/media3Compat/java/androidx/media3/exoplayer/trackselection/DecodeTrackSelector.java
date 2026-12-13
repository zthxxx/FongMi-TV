package androidx.media3.exoplayer.trackselection;

import android.content.Context;
import android.util.Pair;

import androidx.annotation.Nullable;
import androidx.media3.common.C;
import androidx.media3.common.TrackSelectionParameters;
import androidx.media3.exoplayer.DecoderMode;
import androidx.media3.exoplayer.ExoPlaybackException;
import androidx.media3.exoplayer.RendererCapabilities;

import java.util.Locale;

public class DecodeTrackSelector extends DefaultTrackSelector {

    private volatile DecoderMode audioMode = DecoderMode.AUTO;
    private volatile DecoderMode videoMode = DecoderMode.AUTO;

    public DecodeTrackSelector(Context context) {
        super(context);
    }

    public DecodeTrackSelector(Context context, ExoTrackSelection.Factory trackSelectionFactory) {
        super(context, trackSelectionFactory);
    }

    public DecodeTrackSelector(Context context, TrackSelectionParameters parameters) {
        super(context, parameters);
    }

    public DecodeTrackSelector(
            Context context,
            TrackSelectionParameters parameters,
            ExoTrackSelection.Factory trackSelectionFactory) {
        super(context, parameters, trackSelectionFactory);
    }

    public void setDecoderModes(DecoderMode audioMode, DecoderMode videoMode) {
        DecoderMode nextAudio = audioMode == null ? DecoderMode.AUTO : audioMode;
        DecoderMode nextVideo = videoMode == null ? DecoderMode.AUTO : videoMode;
        if (this.audioMode == nextAudio && this.videoMode == nextVideo) {
            return;
        }
        this.audioMode = nextAudio;
        this.videoMode = nextVideo;
        invalidate(getParameters());
    }

    @Nullable
    @Override
    protected Pair<ExoTrackSelection.Definition, Integer> selectVideoTrack(
            MappedTrackInfo mappedTrackInfo,
            int[][][] rendererFormatSupports,
            int[] rendererMixedMimeTypeAdaptationSupports,
            Parameters params,
            @Nullable String selectedAudioLanguage) throws ExoPlaybackException {
        DecoderMode mode = videoMode;
        if (mode == DecoderMode.AUTO) {
            return super.selectVideoTrack(
                    mappedTrackInfo,
                    rendererFormatSupports,
                    rendererMixedMimeTypeAdaptationSupports,
                    params,
                    selectedAudioLanguage);
        }
        int[][][] filtered = filterRendererSupports(mappedTrackInfo, rendererFormatSupports, C.TRACK_TYPE_VIDEO, mode);
        return super.selectVideoTrack(
                mappedTrackInfo,
                filtered,
                rendererMixedMimeTypeAdaptationSupports,
                params,
                selectedAudioLanguage);
    }

    @Nullable
    @Override
    protected Pair<ExoTrackSelection.Definition, Integer> selectAudioTrack(
            MappedTrackInfo mappedTrackInfo,
            int[][][] rendererFormatSupports,
            int[] rendererMixedMimeTypeAdaptationSupports,
            Parameters params) throws ExoPlaybackException {
        DecoderMode mode = audioMode;
        if (mode == DecoderMode.AUTO) {
            return super.selectAudioTrack(
                    mappedTrackInfo,
                    rendererFormatSupports,
                    rendererMixedMimeTypeAdaptationSupports,
                    params);
        }
        int[][][] filtered = filterRendererSupports(mappedTrackInfo, rendererFormatSupports, C.TRACK_TYPE_AUDIO, mode);
        return super.selectAudioTrack(
                mappedTrackInfo,
                filtered,
                rendererMixedMimeTypeAdaptationSupports,
                params);
    }

    private static int[][][] filterRendererSupports(
            MappedTrackInfo mappedTrackInfo,
            int[][][] rendererFormatSupports,
            @C.TrackType int trackType,
            DecoderMode mode) {
        boolean hasMatchingSupport = false;
        int rendererCount = mappedTrackInfo.getRendererCount();
        for (int i = 0; i < rendererCount; i++) {
            if (mappedTrackInfo.getRendererType(i) != trackType) {
                continue;
            }
            if (matchesMode(mappedTrackInfo.getRendererName(i), mode) && hasHandledTrack(rendererFormatSupports[i])) {
                hasMatchingSupport = true;
                break;
            }
        }
        if (!hasMatchingSupport) {
            return rendererFormatSupports;
        }
        int[][][] copy = new int[rendererFormatSupports.length][][];
        for (int i = 0; i < rendererFormatSupports.length; i++) {
            if (i < rendererCount
                    && mappedTrackInfo.getRendererType(i) == trackType
                    && !matchesMode(mappedTrackInfo.getRendererName(i), mode)) {
                int[][] groups = rendererFormatSupports[i];
                int[][] masked = new int[groups.length][];
                for (int g = 0; g < groups.length; g++) {
                    masked[g] = new int[groups[g].length];
                }
                copy[i] = masked;
            } else {
                copy[i] = rendererFormatSupports[i];
            }
        }
        return copy;
    }

    private static boolean matchesMode(@Nullable String rendererName, DecoderMode mode) {
        boolean isFfmpeg = rendererName != null && rendererName.toLowerCase(Locale.ROOT).contains("ffmpeg");
        return mode == DecoderMode.FFMPEG ? isFfmpeg : !isFfmpeg;
    }

    private static boolean hasHandledTrack(int[][] groupSupports) {
        for (int[] trackSupports : groupSupports) {
            for (int support : trackSupports) {
                if (RendererCapabilities.getFormatSupport(support) == C.FORMAT_HANDLED) {
                    return true;
                }
            }
        }
        return false;
    }
}
