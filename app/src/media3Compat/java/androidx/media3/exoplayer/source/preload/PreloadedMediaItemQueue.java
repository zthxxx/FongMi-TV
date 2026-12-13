package androidx.media3.exoplayer.source.preload;

import androidx.annotation.Nullable;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.EndTrimMediaSource;
import androidx.media3.exoplayer.source.MediaSource;

public final class PreloadedMediaItemQueue {

    private final ExoPlayer player;
    @Nullable private MediaItem expectedItem;
    @Nullable private MediaItem queuedItem;
    @Nullable private EndTrimMediaSource queuedSource;

    public PreloadedMediaItemQueue(ExoPlayer player) {
        this.player = player;
    }

    public void expect(@Nullable MediaItem mediaItem) {
        clear();
        expectedItem = mediaItem;
    }

    public boolean isExpected(@Nullable MediaItem mediaItem) {
        return expectedItem != null && expectedItem.equals(mediaItem);
    }

    public void enqueue(MediaItem mediaItem, MediaSource mediaSource, long startPositionMs, long endTrimDurationMs) {
        if (!isExpected(mediaItem)) {
            return;
        }
        removeTrailingItems();
        EndTrimMediaSource wrapped = new EndTrimMediaSource(mediaSource, startPositionMs, endTrimDurationMs);
        player.addMediaSource(wrapped);
        queuedItem = mediaItem;
        queuedSource = wrapped;
    }

    public void setEndTrimDurationMs(long endTrimDurationMs) {
        if (queuedSource != null) {
            queuedSource.setEndTrimDurationMs(endTrimDurationMs);
        }
    }

    public boolean setDefaultPositionMs(long positionMs) {
        if (queuedSource == null) {
            return false;
        }
        queuedSource.setDefaultPositionMs(positionMs);
        return true;
    }

    public boolean seekToNext() {
        if (queuedItem == null || queuedSource == null) {
            return false;
        }
        int nextIndex = player.getCurrentMediaItemIndex() + 1;
        if (nextIndex >= player.getMediaItemCount()) {
            return false;
        }
        player.seekToDefaultPosition(nextIndex);
        return true;
    }

    @Nullable
    public EndTrimMediaSource consume(@Nullable MediaItem mediaItem) {
        if (queuedItem == null || queuedSource == null || !queuedItem.equals(mediaItem)) {
            return null;
        }
        EndTrimMediaSource consumed = queuedSource;
        expectedItem = null;
        queuedItem = null;
        queuedSource = null;
        return consumed;
    }

    public void clear() {
        if (queuedSource != null) {
            removeTrailingItems();
        }
        expectedItem = null;
        queuedItem = null;
        queuedSource = null;
    }

    private void removeTrailingItems() {
        if (player.getPlaybackState() == Player.STATE_IDLE) {
            return;
        }
        int currentIndex = player.getCurrentMediaItemIndex();
        int count = player.getMediaItemCount();
        int fromIndex = currentIndex + 1;
        if (fromIndex > 0 && count > fromIndex) {
            player.removeMediaItems(fromIndex, count);
        }
    }
}
