package androidx.media3.exoplayer.trackselection;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.media3.common.TrackSelectionOverride;

public class SecondaryTextTrackSelector extends DefaultTrackSelector {

    public SecondaryTextTrackSelector(Context context) {
        super(context);
    }

    public static final class Factory implements TrackSelector.Factory {

        private final TrackSelector.Factory delegateFactory;
        @Nullable private volatile TrackSelectionOverride secondarySelectionOverride;
        private volatile boolean secondaryAutoSelectionEnabled;

        public Factory(TrackSelector.Factory delegateFactory) {
            this.delegateFactory = delegateFactory;
        }

        @Override
        public TrackSelector createTrackSelector(Context context) {
            TrackSelector selector = delegateFactory.createTrackSelector(context);
            return selector != null ? selector : new SecondaryTextTrackSelector(context);
        }

        public void setSecondaryTextTrackSelectionOverride(@Nullable TrackSelectionOverride override) {
            this.secondarySelectionOverride = override;
        }

        @Nullable
        public TrackSelectionOverride getSecondaryTextTrackSelectionOverride() {
            return secondarySelectionOverride;
        }

        public void setSecondaryTextTrackAutoSelectionEnabled(boolean enabled) {
            this.secondaryAutoSelectionEnabled = enabled;
        }

        public boolean isSecondaryTextTrackAutoSelectionEnabled() {
            return secondaryAutoSelectionEnabled;
        }
    }
}
