package androidx.media3.exoplayer.trackselection;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.common.Tracks;
import androidx.media3.common.util.NullableType;

import com.google.common.base.Function;

public final class PreloadAudioTrackSelection {

    @Nullable private MediaItem mediaItem;
    @Nullable private Function<Tracks, @NullableType TrackSelectionOverride> audioPreference;

    public PreloadAudioTrackSelection() {
    }

    public DecodeTrackSelector createTrackSelector(Context context) {
        return new DecodeTrackSelector(context);
    }

    public void set(
            @Nullable MediaItem mediaItem,
            @Nullable Function<Tracks, @NullableType TrackSelectionOverride> audioPreference) {
        this.mediaItem = mediaItem;
        this.audioPreference = audioPreference;
    }

    public void update(
            @Nullable MediaItem mediaItem,
            @Nullable Function<Tracks, @NullableType TrackSelectionOverride> audioPreference) {
        if (this.mediaItem != null && this.mediaItem.equals(mediaItem)) {
            this.audioPreference = audioPreference;
        }
    }

    public void clear() {
        this.mediaItem = null;
        this.audioPreference = null;
    }

    public void onTrackParametersRestored(@Nullable Player player) {
        if (player == null || audioPreference == null) {
            return;
        }
        MediaItem current = player.getCurrentMediaItem();
        if (mediaItem != null && mediaItem.equals(current)) {
            TrackSelectionOverride override = audioPreference.apply(player.getCurrentTracks());
            if (override != null) {
                player.setTrackSelectionParameters(
                        player.getTrackSelectionParameters()
                                .buildUpon()
                                .setOverrideForType(override)
                                .build());
            }
            clear();
        }
    }
}
