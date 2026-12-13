package androidx.media3.exoplayer.hls;

import androidx.annotation.Nullable;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.Timeline;
import androidx.media3.datasource.DataSource;
import androidx.media3.exoplayer.source.MediaSource;

import java.util.function.Supplier;

public final class HlsPlaybackTimeline {

    public enum UpdateResult {
        UNCHANGED,
        INVALIDATED,
        UNAVAILABLE
    }

    public HlsPlaybackTimeline(Player player, MediaItem mediaItem) {
    }

    public static boolean canRead(@Nullable Player player, @Nullable MediaItem mediaItem) {
        if (player == null || mediaItem == null || mediaItem.localConfiguration == null) {
            return false;
        }
        return !player.isCurrentMediaItemLive();
    }

    public UpdateResult update(@Nullable Timeline timeline, long horizonUs) {
        if (timeline == null || timeline.isEmpty()) {
            return UpdateResult.UNAVAILABLE;
        }
        return UpdateResult.UNCHANGED;
    }

    public MediaSource.Factory createMediaSourceFactory(
            DataSource.Factory dataSourceFactory,
            Supplier<MediaSource.Factory> fallbackFactorySupplier) {
        return fallbackFactorySupplier.get();
    }
}
