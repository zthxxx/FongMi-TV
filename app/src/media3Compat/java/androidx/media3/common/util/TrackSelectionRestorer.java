package androidx.media3.common.util;

import androidx.annotation.Nullable;
import androidx.media3.common.C;
import androidx.media3.common.Player;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.common.TrackSelectionParameters;
import androidx.media3.common.Tracks;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

public final class TrackSelectionRestorer {

    public static final class Selection {

        public final @C.TrackType int trackType;
        public final boolean secondary;
        public final boolean selected;
        public final Function<Tracks, @NullableType TrackSelectionOverride> resolver;

        public Selection(
                @C.TrackType int trackType,
                boolean secondary,
                boolean selected,
                Function<Tracks, @NullableType TrackSelectionOverride> resolver) {
            this.trackType = trackType;
            this.secondary = secondary;
            this.selected = selected;
            this.resolver = Objects.requireNonNull(resolver);
        }
    }

    private final List<Selection> pending = new ArrayList<>();

    public void clear() {
        pending.clear();
    }

    public void cancel(@C.TrackType int trackType, boolean secondary) {
        pending.removeIf(item -> item.trackType == trackType && item.secondary == secondary);
    }

    public void restore(
            @Nullable Player player,
            @Nullable List<Selection> selections,
            @Nullable Consumer<TrackSelectionOverride> secondarySubtitleRestorer) {
        pending.clear();
        if (selections == null || selections.isEmpty()) return;
        pending.addAll(selections);
        if (player == null) return;
        applyPending(player, player.getCurrentTracks(), secondarySubtitleRestorer);
    }

    public void onTracksChanged(
            @Nullable Player player,
            @Nullable Tracks tracks,
            @Nullable Consumer<TrackSelectionOverride> secondarySubtitleRestorer) {
        if (player == null || tracks == null || pending.isEmpty()) return;
        applyPending(player, tracks, secondarySubtitleRestorer);
    }

    private void applyPending(
            Player player,
            Tracks tracks,
            @Nullable Consumer<TrackSelectionOverride> secondarySubtitleRestorer) {
        if (pending.isEmpty()) return;

        List<TrackSelectionOverride> primaryOverrides = null;
        boolean hasTracks = tracks != null && !tracks.isEmpty();

        Iterator<Selection> iterator = pending.iterator();
        while (iterator.hasNext()) {
            Selection selection = iterator.next();
            if (selection.secondary) {
                if (!selection.selected) {
                    if (secondarySubtitleRestorer != null) {
                        secondarySubtitleRestorer.accept(null);
                    }
                    iterator.remove();
                } else if (hasTracks) {
                    TrackSelectionOverride override = selection.resolver.apply(tracks);
                    if (override != null) {
                        if (secondarySubtitleRestorer != null) {
                            secondarySubtitleRestorer.accept(override);
                        }
                        iterator.remove();
                    }
                }
            } else if (hasTracks) {
                TrackSelectionOverride override = selection.resolver.apply(tracks);
                if (override != null) {
                    if (primaryOverrides == null) {
                        primaryOverrides = new ArrayList<>();
                    }
                    primaryOverrides.add(override);
                    iterator.remove();
                }
            }
        }

        if (primaryOverrides != null
                && !primaryOverrides.isEmpty()
                && player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)) {
            TrackSelectionParameters current = player.getTrackSelectionParameters();
            TrackSelectionParameters.Builder builder = current.buildUpon();
            for (TrackSelectionOverride override : primaryOverrides) {
                builder.setOverrideForType(override);
                if (!override.trackIndices.isEmpty()) {
                    builder.setTrackTypeDisabled(override.getType(), false);
                }
            }
            TrackSelectionParameters updated = builder.build();
            if (!updated.equals(current)) {
                player.setTrackSelectionParameters(updated);
            }
        }
    }
}
