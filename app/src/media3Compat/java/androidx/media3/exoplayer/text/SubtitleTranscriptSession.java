package androidx.media3.exoplayer.text;

import androidx.annotation.Nullable;
import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.mpvplayer.MpvSubtitleContentLoader;

import java.util.Map;
import java.util.WeakHashMap;

public final class SubtitleTranscriptSession implements AutoCloseable {

    private final Map<MediaItem, SubtitleTranscript> transcripts = new WeakHashMap<>();
    @Nullable private MpvSubtitleContentLoader loader;
    @Nullable private Player player;
    @Nullable private MediaItem preloadMediaItem;
    @Nullable private SubtitleTranscript activeTranscript;
    private boolean contentEnabled;

    public SubtitleTranscriptSession() {}

    public void setLoader(@Nullable MpvSubtitleContentLoader loader) {
        this.loader = loader;
    }

    @Nullable
    public MpvSubtitleContentLoader getLoader() {
        return loader;
    }

    public void setPlayer(@Nullable Player player) {
        this.player = player;
    }

    public void setPreloadMediaItem(@Nullable MediaItem mediaItem) {
        this.preloadMediaItem = mediaItem;
    }

    public MediaSource bindToSource(MediaSource source, @Nullable SubtitleTranscript transcript) {
        if (transcript != null) {
            synchronized (transcripts) {
                MediaItem item = transcript.getMediaItem();
                if (item != null) {
                    transcripts.put(item, transcript);
                }
                activeTranscript = transcript;
            }
        }
        return source;
    }

    @Nullable
    public MediaItem.SubtitleConfiguration getExternalSubtitle(@Nullable Format format) {
        if (format == null) return null;
        MediaItem currentItem = player != null ? player.getCurrentMediaItem() : null;
        SubtitleTranscript transcript = findTranscript(currentItem);
        if (transcript != null) {
            MediaItem.SubtitleConfiguration match = transcript.getExternalSubtitle(format);
            if (match != null) return match;
        }
        if (currentItem != null && currentItem.localConfiguration != null && format.id != null) {
            for (MediaItem.SubtitleConfiguration config : currentItem.localConfiguration.subtitleConfigurations) {
                if (format.id.equals(config.id)
                        || (config.uri != null && format.id.equals(config.uri.toString()))) {
                    return config;
                }
            }
        }
        return null;
    }

    public void setContentEnabled(boolean enabled) {
        this.contentEnabled = enabled;
    }

    public boolean isContentEnabled() {
        return contentEnabled;
    }

    public boolean canRetryContent(@Nullable Format format) {
        return false;
    }

    public void retryContent(@Nullable Format format) {}

    @Override
    public void close() {
        synchronized (transcripts) {
            transcripts.clear();
            activeTranscript = null;
        }
        preloadMediaItem = null;
        player = null;
        loader = null;
    }

    @Nullable
    private SubtitleTranscript findTranscript(@Nullable MediaItem item) {
        synchronized (transcripts) {
            if (item != null) {
                SubtitleTranscript byItem = transcripts.get(item);
                if (byItem != null) return byItem;
            }
            if (preloadMediaItem != null) {
                SubtitleTranscript byPreload = transcripts.get(preloadMediaItem);
                if (byPreload != null) return byPreload;
            }
            return activeTranscript;
        }
    }
}
