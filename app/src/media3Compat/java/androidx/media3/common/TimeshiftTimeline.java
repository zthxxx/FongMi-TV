package androidx.media3.common;

import androidx.annotation.Nullable;
import androidx.media3.common.SimpleBasePlayer.MediaItemData;
import androidx.media3.common.SimpleBasePlayer.State;
import androidx.media3.common.util.Clock;
import androidx.media3.common.util.Util;

import java.util.List;
import java.util.Objects;

public final class TimeshiftTimeline {

    private static final Object WINDOW_UID = new Object();

    private final Clock clock;
    @Nullable private MediaItem mediaItem;
    private long windowStartMs = C.TIME_UNSET;
    private long windowEndMs = C.TIME_UNSET;
    private long replayStartTimeMs = C.TIME_UNSET;
    private boolean awaitingResolvedSource;

    public TimeshiftTimeline(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    public void start(MediaItem mediaItem) {
        this.mediaItem = mediaItem;
        this.windowStartMs = C.TIME_UNSET;
        this.windowEndMs = C.TIME_UNSET;
        this.replayStartTimeMs = C.TIME_UNSET;
        this.awaitingResolvedSource = false;
    }

    public void clear() {
        this.mediaItem = null;
        this.windowStartMs = C.TIME_UNSET;
        this.windowEndMs = C.TIME_UNSET;
        this.replayStartTimeMs = C.TIME_UNSET;
        this.awaitingResolvedSource = false;
    }

    public boolean isReplaying() {
        return replayStartTimeMs != C.TIME_UNSET;
    }

    public void onSourceRestart() {
        this.awaitingResolvedSource = false;
    }

    public void updateWindow(long startMs, long endMs) {
        this.windowStartMs = startMs;
        this.windowEndMs = Math.max(startMs, endMs);
    }

    public long getDurationMs() {
        if (windowStartMs == C.TIME_UNSET || windowEndMs == C.TIME_UNSET) {
            return 0;
        }
        return Math.max(0, windowEndMs - windowStartMs);
    }

    public long getSeekTimeMs(long positionMs) {
        if (windowStartMs == C.TIME_UNSET || windowEndMs == C.TIME_UNSET) {
            return clock.currentTimeMillis();
        }
        long clamped = Math.max(0, Math.min(getDurationMs(), positionMs));
        return windowStartMs + clamped;
    }

    public void onSourceResolved(long timeMs) {
        this.replayStartTimeMs = timeMs;
        this.awaitingResolvedSource = true;
    }

    public long getPositionMs(@Nullable Player player) {
        if (windowStartMs == C.TIME_UNSET || windowEndMs == C.TIME_UNSET) {
            return 0;
        }
        long durationMs = getDurationMs();
        if (replayStartTimeMs == C.TIME_UNSET) {
            return durationMs;
        }
        long streamPositionMs = 0;
        if (player != null) {
            long currentPos = player.getCurrentPosition();
            if (awaitingResolvedSource && player.getPlaybackState() == Player.STATE_READY) {
                awaitingResolvedSource = false;
            }
            if (!awaitingResolvedSource && currentPos != C.TIME_UNSET && currentPos > 0) {
                streamPositionMs = currentPos;
            }
        }
        long absoluteTimeMs = replayStartTimeMs + streamPositionMs;
        return Math.max(0, Math.min(durationMs, absoluteTimeMs - windowStartMs));
    }

    public State projectState(@Nullable Player player, State state) {
        if (mediaItem == null || windowStartMs == C.TIME_UNSET || windowEndMs == C.TIME_UNSET) {
            return state;
        }
        long durationMs = getDurationMs();
        long positionMs = getPositionMs(player);
        MediaItemData itemData = new MediaItemData.Builder(WINDOW_UID)
                .setMediaItem(mediaItem)
                .setMediaMetadata(state.currentMetadata)
                .setTracks(state.currentTracks)
                .setLiveConfiguration(new MediaItem.LiveConfiguration.Builder().build())
                .setWindowStartTimeMs(windowStartMs)
                .setIsSeekable(true)
                .setIsDynamic(true)
                .setDurationUs(Util.msToUs(durationMs))
                .setDefaultPositionUs(Util.msToUs(durationMs))
                .build();
        Player.Commands commands = state.availableCommands.buildUpon()
                .addAll(
                        Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM,
                        Player.COMMAND_SEEK_BACK,
                        Player.COMMAND_SEEK_FORWARD)
                .build();
        return state.buildUpon()
                .setAvailableCommands(commands)
                .setPlaylist(List.of(itemData))
                .setCurrentMediaItemIndex(0)
                .setCurrentAd(C.INDEX_UNSET, C.INDEX_UNSET)
                .setContentPositionMs(positionMs)
                .build();
    }
}
