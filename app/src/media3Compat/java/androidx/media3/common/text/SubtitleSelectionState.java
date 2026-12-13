package androidx.media3.common.text;

import androidx.annotation.Nullable;
import androidx.media3.common.TrackSelectionOverride;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class SubtitleSelectionState {

    public static final SubtitleSelectionState EMPTY =
            new SubtitleSelectionState(null, null, null, Collections.emptyList(), false);

    @Nullable public final TrackSelectionOverride primarySelection;
    @Nullable public final TrackSelectionOverride requestedSecondarySelection;
    @Nullable public final TrackSelectionOverride activeSecondarySelection;
    public final List<TrackSelectionOverride> secondaryCandidates;
    public final boolean secondaryPromotedToPrimary;

    public SubtitleSelectionState(
            @Nullable TrackSelectionOverride primarySelection,
            @Nullable TrackSelectionOverride requestedSecondarySelection,
            @Nullable TrackSelectionOverride activeSecondarySelection,
            @Nullable List<TrackSelectionOverride> secondaryCandidates,
            boolean secondaryPromotedToPrimary) {
        this.primarySelection = primarySelection;
        this.requestedSecondarySelection = requestedSecondarySelection;
        this.activeSecondarySelection = activeSecondarySelection;
        this.secondaryCandidates = secondaryCandidates == null
                ? Collections.emptyList()
                : List.copyOf(secondaryCandidates);
        this.secondaryPromotedToPrimary = secondaryPromotedToPrimary;
    }

    public boolean isPrimary(@Nullable TrackSelectionOverride selection) {
        return selection != null && selection.equals(primarySelection);
    }

    public boolean isActiveSecondary(@Nullable TrackSelectionOverride selection) {
        return selection != null && selection.equals(activeSecondarySelection);
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof SubtitleSelectionState that)) return false;
        return secondaryPromotedToPrimary == that.secondaryPromotedToPrimary
                && Objects.equals(primarySelection, that.primarySelection)
                && Objects.equals(requestedSecondarySelection, that.requestedSecondarySelection)
                && Objects.equals(activeSecondarySelection, that.activeSecondarySelection)
                && secondaryCandidates.equals(that.secondaryCandidates);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                primarySelection,
                requestedSecondarySelection,
                activeSecondarySelection,
                secondaryCandidates,
                secondaryPromotedToPrimary);
    }
}
