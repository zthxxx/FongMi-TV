package androidx.media3.exoplayer.text;

import androidx.annotation.Nullable;
import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class SubtitleTranscript {

    private final MediaItem mediaItem;
    private final List<MediaItem.SubtitleConfiguration> externalSubtitles = new ArrayList<>();

    public SubtitleTranscript(MediaItem mediaItem) {
        this.mediaItem = mediaItem;
        if (mediaItem != null && mediaItem.localConfiguration != null) {
            synchronized (externalSubtitles) {
                externalSubtitles.addAll(mediaItem.localConfiguration.subtitleConfigurations);
            }
        }
    }

    public MediaItem getMediaItem() {
        return mediaItem;
    }

    public void registerExternalSubtitle(@Nullable MediaItem.SubtitleConfiguration subtitle) {
        if (subtitle == null) return;
        synchronized (externalSubtitles) {
            for (MediaItem.SubtitleConfiguration existing : externalSubtitles) {
                if (matchesConfig(existing, subtitle)) return;
            }
            externalSubtitles.add(subtitle);
        }
    }

    public void replaceExternalSubtitle(
            @Nullable MediaItem.SubtitleConfiguration oldSubtitle,
            @Nullable MediaItem.SubtitleConfiguration newSubtitle) {
        synchronized (externalSubtitles) {
            if (oldSubtitle != null) {
                externalSubtitles.removeIf(existing -> matchesConfig(existing, oldSubtitle));
            }
            if (newSubtitle != null) {
                externalSubtitles.removeIf(existing -> matchesConfig(existing, newSubtitle));
                externalSubtitles.add(newSubtitle);
            }
        }
    }

    @Nullable
    public MediaItem.SubtitleConfiguration getExternalSubtitle(@Nullable Format format) {
        if (format == null) return null;
        synchronized (externalSubtitles) {
            if (format.id != null) {
                for (MediaItem.SubtitleConfiguration config : externalSubtitles) {
                    if (format.id.equals(config.id)
                            || (config.uri != null && format.id.equals(config.uri.toString()))) {
                        return config;
                    }
                }
            }
            if (format.label != null || format.language != null) {
                for (MediaItem.SubtitleConfiguration config : externalSubtitles) {
                    if (Objects.equals(format.label, config.label)
                            && Objects.equals(format.language, config.language)
                            && Objects.equals(format.sampleMimeType, config.mimeType)) {
                        return config;
                    }
                }
            }
        }
        return null;
    }

    private static boolean matchesConfig(
            MediaItem.SubtitleConfiguration first, MediaItem.SubtitleConfiguration second) {
        if (first.id != null && first.id.equals(second.id)) return true;
        return Objects.equals(first.uri, second.uri);
    }
}
