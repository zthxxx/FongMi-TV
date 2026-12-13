package androidx.media3.exoplayer.source;

import android.os.Handler;

import androidx.annotation.Nullable;
import androidx.media3.common.C;
import androidx.media3.common.Timeline;
import androidx.media3.common.util.Util;
import androidx.media3.exoplayer.upstream.Allocator;

import java.util.ArrayList;
import java.util.List;

public final class EndTrimMediaSource extends WrappingMediaSource {

    private final List<ClippingMediaPeriod> activePeriods = new ArrayList<>();
    @Nullable private Handler sourceHandler;
    @Nullable private Timeline childTimeline;
    private volatile long endTrimDurationMs;
    private volatile long defaultPositionMs;
    private volatile long originalDurationMs = C.TIME_UNSET;
    private volatile boolean endTrimActive;
    private long currentClipEndUs = C.TIME_END_OF_SOURCE;

    public EndTrimMediaSource(MediaSource mediaSource, long endTrimDurationMs) {
        this(mediaSource, C.TIME_UNSET, endTrimDurationMs);
    }

    public EndTrimMediaSource(MediaSource mediaSource, long defaultPositionMs, long endTrimDurationMs) {
        super(mediaSource);
        this.defaultPositionMs = defaultPositionMs > 0 ? defaultPositionMs : C.TIME_UNSET;
        this.endTrimDurationMs = Math.max(0L, endTrimDurationMs);
    }

    public void setEndTrimDurationMs(long endTrimDurationMs) {
        long clamped = Math.max(0L, endTrimDurationMs);
        if (this.endTrimDurationMs == clamped) {
            return;
        }
        this.endTrimDurationMs = clamped;
        scheduleTimelineUpdate();
    }

    public void setDefaultPositionMs(long defaultPositionMs) {
        long normalized = defaultPositionMs > 0 ? defaultPositionMs : C.TIME_UNSET;
        if (this.defaultPositionMs == normalized) {
            return;
        }
        this.defaultPositionMs = normalized;
        scheduleTimelineUpdate();
    }

    public boolean isEndTrimActive() {
        return endTrimActive;
    }

    public long getOriginalDurationMs() {
        return originalDurationMs;
    }

    @Override
    protected void prepareSourceInternal() {
        sourceHandler = Util.createHandlerForCurrentLooper();
        super.prepareSourceInternal();
    }

    @Override
    protected void onChildSourceInfoRefreshed(Timeline newTimeline) {
        childTimeline = newTimeline;
        applyTimelineUpdate();
    }

    @Override
    public MediaPeriod createPeriod(MediaPeriodId id, Allocator allocator, long startPositionUs) {
        MediaPeriod childPeriod = super.createPeriod(id, allocator, startPositionUs);
        ClippingMediaPeriod clippingPeriod = new ClippingMediaPeriod(
                childPeriod,
                /* enableInitialDiscontinuity= */ false,
                /* startUs= */ 0L,
                currentClipEndUs);
        activePeriods.add(clippingPeriod);
        return clippingPeriod;
    }

    @Override
    public void releasePeriod(MediaPeriod mediaPeriod) {
        if (mediaPeriod instanceof ClippingMediaPeriod clippingPeriod) {
            activePeriods.remove(clippingPeriod);
            super.releasePeriod(clippingPeriod.mediaPeriod);
        } else {
            super.releasePeriod(mediaPeriod);
        }
    }

    @Override
    protected void releaseSourceInternal() {
        activePeriods.clear();
        childTimeline = null;
        sourceHandler = null;
        currentClipEndUs = C.TIME_END_OF_SOURCE;
        endTrimActive = false;
        super.releaseSourceInternal();
    }

    private void scheduleTimelineUpdate() {
        Handler handler = sourceHandler;
        if (handler != null) {
            Util.postOrRun(handler, this::applyTimelineUpdate);
        }
    }

    private void applyTimelineUpdate() {
        Timeline timeline = childTimeline;
        if (timeline == null) {
            return;
        }
        if (timeline.isEmpty() || timeline.getWindowCount() != 1 || timeline.getPeriodCount() != 1) {
            originalDurationMs = C.TIME_UNSET;
            endTrimActive = false;
            currentClipEndUs = C.TIME_END_OF_SOURCE;
            updateActivePeriods();
            refreshSourceInfo(timeline);
            return;
        }

        Timeline.Window window = timeline.getWindow(0, new Timeline.Window());
        long windowDurationUs = window.durationUs;
        originalDurationMs = windowDurationUs == C.TIME_UNSET ? C.TIME_UNSET : Util.usToMs(windowDurationUs);

        long trimUs = Util.msToUs(endTrimDurationMs);
        boolean canTrim = !window.isDynamic
                && !window.isPlaceholder
                && windowDurationUs != C.TIME_UNSET
                && trimUs > 0
                && trimUs < windowDurationUs;

        long trimmedDurationUs = canTrim ? windowDurationUs - trimUs : windowDurationUs;
        endTrimActive = canTrim;
        currentClipEndUs = canTrim ? trimmedDurationUs : C.TIME_END_OF_SOURCE;
        updateActivePeriods();

        long overrideDefaultPosUs = C.TIME_UNSET;
        long configuredDefaultPosMs = defaultPositionMs;
        if (configuredDefaultPosMs != C.TIME_UNSET && !window.isDynamic && !window.isPlaceholder) {
            long requestedUs = Util.msToUs(configuredDefaultPosMs);
            overrideDefaultPosUs = trimmedDurationUs != C.TIME_UNSET
                    ? Math.min(requestedUs, trimmedDurationUs)
                    : requestedUs;
        }

        if (!canTrim && overrideDefaultPosUs == C.TIME_UNSET) {
            refreshSourceInfo(timeline);
        } else {
            refreshSourceInfo(new EndTrimTimeline(timeline, canTrim ? trimmedDurationUs : C.TIME_UNSET, overrideDefaultPosUs));
        }
    }

    private void updateActivePeriods() {
        for (ClippingMediaPeriod period : activePeriods) {
            period.updateClipping(0L, currentClipEndUs);
        }
    }

    private static final class EndTrimTimeline extends ForwardingTimeline {

        private final long trimmedDurationUs;
        private final long defaultPositionUs;

        EndTrimTimeline(Timeline timeline, long trimmedDurationUs, long defaultPositionUs) {
            super(timeline);
            this.trimmedDurationUs = trimmedDurationUs;
            this.defaultPositionUs = defaultPositionUs;
        }

        @Override
        public Window getWindow(int windowIndex, Window window, long defaultPositionProjectionUs) {
            super.getWindow(windowIndex, window, defaultPositionProjectionUs);
            if (trimmedDurationUs != C.TIME_UNSET) {
                window.durationUs = trimmedDurationUs;
                if (window.defaultPositionUs > trimmedDurationUs) {
                    window.defaultPositionUs = trimmedDurationUs;
                }
            }
            if (defaultPositionUs != C.TIME_UNSET) {
                window.defaultPositionUs = defaultPositionUs;
            }
            return window;
        }

        @Override
        public Period getPeriod(int periodIndex, Period period, boolean setIds) {
            super.getPeriod(periodIndex, period, setIds);
            if (trimmedDurationUs != C.TIME_UNSET) {
                period.durationUs = trimmedDurationUs;
            }
            return period;
        }
    }
}
