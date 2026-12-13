package androidx.media3.exoplayer.libass;

import androidx.annotation.Nullable;
import androidx.media3.common.MediaItem;
import androidx.media3.exoplayer.NoSampleRenderer;
import androidx.media3.exoplayer.Renderer;
import androidx.media3.exoplayer.text.SubtitleTranscript;
import androidx.media3.exoplayer.text.SubtitleTranscriptParserFactory;
import androidx.media3.extractor.ExtractorsFactory;
import androidx.media3.extractor.text.SubtitleParser;

public final class LibassPlaybackSession implements AutoCloseable {

    private final LibassConfiguration configuration;
    @Nullable private MediaItem preloadMediaItem;
    private float bottomPositionFraction;
    private float secondaryBottomPositionFraction;
    private float fontScale = 1.0f;

    public LibassPlaybackSession(LibassConfiguration configuration) {
        this.configuration = configuration;
    }

    public LibassConfiguration getConfiguration() {
        return configuration;
    }

    public boolean isAvailable() {
        return false;
    }

    public void setPreloadMediaItem(@Nullable MediaItem mediaItem) {
        this.preloadMediaItem = mediaItem;
    }

    public void setBottomPositionFraction(float fraction) {
        this.bottomPositionFraction = fraction;
    }

    public void setSecondaryBottomPositionFraction(float fraction) {
        this.secondaryBottomPositionFraction = fraction;
    }

    public void setFontScale(float scale, boolean applyToStyled) {
        this.fontScale = scale;
    }

    public MediaComponents createMediaComponentsForSource(
            ExtractorsFactory extractorsFactory, SubtitleTranscript transcript) {
        return new MediaComponents(
                extractorsFactory, new SubtitleTranscriptParserFactory(transcript), transcript);
    }

    public Renderer createClockRenderer() {
        return new NoSampleRenderer() {
            @Override
            public String getName() {
                return "LibassCompatClockRenderer";
            }

            @Override
            public void render(long positionUs, long elapsedRealtimeUs) {}
        };
    }

    @Override
    public void close() {
        preloadMediaItem = null;
    }

    public static final class MediaComponents {

        public final ExtractorsFactory extractorsFactory;
        public final SubtitleParser.Factory subtitleParserFactory;
        @Nullable private final SubtitleTranscript transcript;

        public MediaComponents(
                ExtractorsFactory extractorsFactory,
                SubtitleParser.Factory subtitleParserFactory,
                @Nullable SubtitleTranscript transcript) {
            this.extractorsFactory = extractorsFactory;
            this.subtitleParserFactory = subtitleParserFactory;
            this.transcript = transcript;
        }

        public void replaceExternalSubtitle(
                @Nullable MediaItem.SubtitleConfiguration oldSubtitle,
                @Nullable MediaItem.SubtitleConfiguration newSubtitle) {
            if (transcript != null) {
                transcript.replaceExternalSubtitle(oldSubtitle, newSubtitle);
            }
        }
    }
}
