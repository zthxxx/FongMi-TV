package androidx.media3.common.util;

import androidx.annotation.Nullable;
import androidx.media3.common.C;
import androidx.media3.common.Format;
import androidx.media3.common.Player;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.common.TrackSelectionParameters;
import androidx.media3.common.Tracks;

import java.util.ArrayList;
import java.util.List;

public final class TrackSelectionUtil {

    private TrackSelectionUtil() {
    }

    public static boolean setTrackTypeDisabled(
            @Nullable Player player,
            @C.TrackType int trackType,
            boolean disabled) {
        if (player == null || !player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)) {
            return false;
        }
        TrackSelectionParameters.Builder builder = player.getTrackSelectionParameters()
                .buildUpon()
                .setTrackTypeDisabled(trackType, disabled);
        if (disabled) {
            builder.clearOverridesOfType(trackType);
        }
        player.setTrackSelectionParameters(builder.build());
        return true;
    }

    public static boolean resetTrackSelection(
            @Nullable Player player,
            @C.TrackType int trackType) {
        if (player == null || !player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)) {
            return false;
        }
        TrackSelectionParameters updated = player.getTrackSelectionParameters()
                .buildUpon()
                .clearOverridesOfType(trackType)
                .setTrackTypeDisabled(trackType, false)
                .build();
        player.setTrackSelectionParameters(updated);
        return true;
    }

    public static boolean selectTrack(
            @Nullable Player player,
            @C.TrackType int trackType,
            @Nullable String trackId) {
        if (player == null
                || trackId == null
                || trackId.isEmpty()
                || !player.isCommandAvailable(Player.COMMAND_GET_TRACKS)
                || !player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)) {
            return false;
        }
        List<TrackEntry> entries = collectTracks(player.getCurrentTracks(), trackType);
        TrackEntry target = resolveTrack(entries, trackId);
        if (target == null) return false;
        applyEntry(player, trackType, target);
        return true;
    }

    public static boolean cycleTrack(
            @Nullable Player player,
            @C.TrackType int trackType,
            boolean forward,
            boolean includeDisabled) {
        if (player == null
                || !player.isCommandAvailable(Player.COMMAND_GET_TRACKS)
                || !player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)) {
            return false;
        }
        List<TrackEntry> entries = collectTracks(player.getCurrentTracks(), trackType);
        if (entries.isEmpty()) return false;

        int ringSize = includeDisabled ? entries.size() + 1 : entries.size();
        int currentIndex = findSelectedIndex(entries);
        boolean disabled = player.getTrackSelectionParameters().disabledTrackTypes.contains(trackType);
        if (currentIndex < 0 && includeDisabled && disabled) {
            currentIndex = entries.size();
        }

        int nextIndex;
        if (currentIndex < 0) {
            nextIndex = forward ? 0 : ringSize - 1;
        } else {
            nextIndex = (currentIndex + (forward ? 1 : ringSize - 1)) % ringSize;
        }

        if (includeDisabled && nextIndex == entries.size()) {
            return setTrackTypeDisabled(player, trackType, true);
        }
        applyEntry(player, trackType, entries.get(nextIndex));
        return true;
    }

    public static boolean cycleTrack(
            @Nullable Player player,
            @C.TrackType int trackType,
            @Nullable List<String> trackIds,
            boolean forward,
            boolean includeDisabled) {
        if (player == null
                || trackIds == null
                || trackIds.isEmpty()
                || !player.isCommandAvailable(Player.COMMAND_GET_TRACKS)
                || !player.isCommandAvailable(Player.COMMAND_SET_TRACK_SELECTION_PARAMETERS)) {
            return false;
        }
        List<TrackEntry> allEntries = collectTracks(player.getCurrentTracks(), trackType);
        if (allEntries.isEmpty()) return false;

        List<TrackEntry> resolved = new ArrayList<>();
        for (String id : trackIds) {
            TrackEntry entry = resolveTrack(allEntries, id);
            if (entry != null && !resolved.contains(entry)) {
                resolved.add(entry);
            }
        }
        if (resolved.isEmpty()) return false;

        int ringSize = includeDisabled ? resolved.size() + 1 : resolved.size();
        int currentIndex = findSelectedIndex(resolved);
        boolean disabled = player.getTrackSelectionParameters().disabledTrackTypes.contains(trackType);
        if (currentIndex < 0 && includeDisabled && disabled) {
            currentIndex = resolved.size();
        }

        int nextIndex;
        if (currentIndex < 0) {
            nextIndex = forward ? 0 : ringSize - 1;
        } else {
            nextIndex = (currentIndex + (forward ? 1 : ringSize - 1)) % ringSize;
        }

        if (includeDisabled && nextIndex == resolved.size()) {
            return setTrackTypeDisabled(player, trackType, true);
        }
        applyEntry(player, trackType, resolved.get(nextIndex));
        return true;
    }

    private static List<TrackEntry> collectTracks(Tracks tracks, @C.TrackType int trackType) {
        List<TrackEntry> entries = new ArrayList<>();
        for (Tracks.Group group : tracks.getGroups()) {
            if (group.getType() != trackType) continue;
            for (int i = 0; i < group.length; i++) {
                entries.add(new TrackEntry(group, i));
            }
        }
        return entries;
    }

    @Nullable
    private static TrackEntry resolveTrack(List<TrackEntry> entries, @Nullable String trackId) {
        if (trackId == null || trackId.isEmpty()) return null;
        for (TrackEntry entry : entries) {
            Format format = entry.group.getTrackFormat(entry.trackIndex);
            if (trackId.equals(format.id)) {
                return entry;
            }
        }
        try {
            int oneBasedIndex = Integer.parseInt(trackId);
            if (oneBasedIndex >= 1 && oneBasedIndex <= entries.size()) {
                return entries.get(oneBasedIndex - 1);
            }
        } catch (NumberFormatException ignored) {
            // Non-numeric track ID that didn't match Format.id
        }
        return null;
    }

    private static int findSelectedIndex(List<TrackEntry> entries) {
        for (int i = 0; i < entries.size(); i++) {
            TrackEntry entry = entries.get(i);
            if (entry.group.isTrackSelected(entry.trackIndex)) {
                return i;
            }
        }
        return -1;
    }

    private static void applyEntry(Player player, @C.TrackType int trackType, TrackEntry entry) {
        TrackSelectionOverride override =
                new TrackSelectionOverride(entry.group.getMediaTrackGroup(), entry.trackIndex);
        TrackSelectionParameters updated = player.getTrackSelectionParameters()
                .buildUpon()
                .setOverrideForType(override)
                .setTrackTypeDisabled(trackType, false)
                .build();
        player.setTrackSelectionParameters(updated);
    }

    private record TrackEntry(Tracks.Group group, int trackIndex) {
    }
}
