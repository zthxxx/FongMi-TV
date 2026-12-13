package androidx.media3.exoplayer.libass;

import android.net.Uri;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.media3.common.C;
import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.Player;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.common.Tracks;
import androidx.media3.common.text.Cue;
import androidx.media3.common.text.CueGroup;
import androidx.media3.common.text.SubtitleContent;
import androidx.media3.common.text.SubtitleSelectionState;
import androidx.media3.common.util.Consumer;
import androidx.media3.exoplayer.text.SecondaryTextOutput;
import androidx.media3.exoplayer.text.SubtitleTrackInfo;
import androidx.media3.exoplayer.text.SubtitleTranscriptSession;
import androidx.media3.exoplayer.trackselection.SecondaryTextTrackSelector;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.Predicate;

public final class LibassSubtitleController implements AutoCloseable {

    private final Player player;
    private final LibassPlaybackSession playbackSession;
    private final SecondaryTextTrackSelector.Factory secondaryTextTrackSelectorFactory;
    private final SecondaryTextOutput secondaryTextOutput;
    @Nullable private final Predicate<Format> autoSelectPredicate;
    private final CopyOnWriteArraySet<Player.Listener> activeListeners = new CopyOnWriteArraySet<>();

    @Nullable private TrackSelectionOverride requestedSecondarySelection;
    private boolean secondaryAutoSelectionEnabled;
    private boolean closed;

    public LibassSubtitleController(
            Player player,
            LibassPlaybackSession playbackSession,
            SecondaryTextTrackSelector.Factory secondaryTextTrackSelectorFactory,
            SecondaryTextOutput secondaryTextOutput,
            @Nullable Predicate<Format> autoSelectPredicate) {
        this.player = player;
        this.playbackSession = playbackSession;
        this.secondaryTextTrackSelectorFactory = secondaryTextTrackSelectorFactory;
        this.secondaryTextOutput = secondaryTextOutput;
        this.autoSelectPredicate = autoSelectPredicate;
    }

    public SubtitleSelectionState getSubtitleSelectionState() {
        if (closed) {
            return SubtitleSelectionState.EMPTY;
        }
        Tracks tracks = player.getCurrentTracks();
        TrackSelectionOverride primarySelection = null;
        List<TrackSelectionOverride> allTextTracks = new ArrayList<>();
        for (Tracks.Group group : tracks.getGroups()) {
            if (group.getType() != C.TRACK_TYPE_TEXT) continue;
            for (int i = 0; i < group.length; i++) {
                TrackSelectionOverride candidate =
                        new TrackSelectionOverride(group.getMediaTrackGroup(), i);
                if (group.isTrackSelected(i) && primarySelection == null) {
                    primarySelection = candidate;
                }
                if (group.isTrackSupported(i)) {
                    allTextTracks.add(candidate);
                }
            }
        }
        if (primarySelection == null && allTextTracks.isEmpty()) {
            return SubtitleSelectionState.EMPTY;
        }
        List<TrackSelectionOverride> secondaryCandidates = new ArrayList<>();
        for (TrackSelectionOverride candidate : allTextTracks) {
            if (!candidate.equals(primarySelection)) {
                secondaryCandidates.add(candidate);
            }
        }
        TrackSelectionOverride validRequested =
                requestedSecondarySelection != null
                                && secondaryCandidates.contains(requestedSecondarySelection)
                        ? requestedSecondarySelection
                        : null;
        return new SubtitleSelectionState(
                primarySelection, validRequested, null, secondaryCandidates, false);
    }

    public void setSecondaryTextTrackSelectionOverride(@Nullable TrackSelectionOverride selection) {
        this.requestedSecondarySelection = selection;
        if (secondaryTextTrackSelectorFactory != null) {
            secondaryTextTrackSelectorFactory.setSecondaryTextTrackSelectionOverride(selection);
        }
    }

    public void setSecondaryTextTrackAutoSelectionEnabled(boolean enabled) {
        this.secondaryAutoSelectionEnabled = enabled;
        if (secondaryTextTrackSelectorFactory != null) {
            secondaryTextTrackSelectorFactory.setSecondaryTextTrackAutoSelectionEnabled(enabled);
        }
    }

    @Nullable
    public SubtitleTrackInfo getSubtitleTrackInfo(
            @Nullable TrackSelectionOverride selection,
            @Nullable SubtitleTranscriptSession transcriptSession) {
        Format format = getFormat(selection);
        if (format == null) return null;
        MediaItem.SubtitleConfiguration external =
                transcriptSession == null ? null : transcriptSession.getExternalSubtitle(format);
        Uri externalUri = external == null ? null : external.uri;
        SubtitleTrackInfo.LiveOutput liveOutput =
                getSubtitleLiveOutput(selection, transcriptSession);
        return new SubtitleTrackInfo(externalUri, C.INDEX_UNSET, null, liveOutput);
    }

    public SubtitleTrackInfo.LiveOutput getSubtitleLiveOutput(
            @Nullable TrackSelectionOverride selection,
            @Nullable SubtitleTranscriptSession transcriptSession) {
        Format format = getFormat(selection);
        if (format == null) return SubtitleTrackInfo.LiveOutput.NONE;
        if (isBitmapSubtitleMimeType(format.sampleMimeType)) {
            return SubtitleTrackInfo.LiveOutput.BITMAP;
        }
        return SubtitleTrackInfo.LiveOutput.TEXT;
    }

    public SubtitleContent getSubtitleContent(
            @Nullable TrackSelectionOverride selection,
            @Nullable SubtitleTranscriptSession transcriptSession) {
        return SubtitleContent.UNSUPPORTED;
    }

    public Runnable observeSubtitleText(
            @Nullable TrackSelectionOverride selection,
            @Nullable SubtitleTranscriptSession transcriptSession,
            Consumer<String> listener) {
        if (closed || selection == null || listener == null) {
            return () -> {};
        }
        Player.Listener playerListener = new Player.Listener() {
            @Override
            public void onCues(@NonNull CueGroup cueGroup) {
                if (getSubtitleSelectionState().isPrimary(selection)) {
                    listener.accept(extractCueText(cueGroup));
                }
            }
        };
        activeListeners.add(playerListener);
        player.addListener(playerListener);
        if (getSubtitleSelectionState().isPrimary(selection)) {
            listener.accept(extractCueText(player.getCurrentCues()));
        }
        return () -> {
            if (activeListeners.remove(playerListener)) {
                player.removeListener(playerListener);
            }
        };
    }

    public Runnable observeBitmapSubtitleOutput(
            @Nullable TrackSelectionOverride selection, Consumer<CueGroup> listener) {
        if (closed || selection == null || listener == null) {
            return () -> {};
        }
        Player.Listener playerListener = new Player.Listener() {
            @Override
            public void onCues(@NonNull CueGroup cueGroup) {
                if (getSubtitleSelectionState().isPrimary(selection)) {
                    listener.accept(cueGroup);
                }
            }
        };
        activeListeners.add(playerListener);
        player.addListener(playerListener);
        if (getSubtitleSelectionState().isPrimary(selection)) {
            listener.accept(player.getCurrentCues());
        }
        return () -> {
            if (activeListeners.remove(playerListener)) {
                player.removeListener(playerListener);
            }
        };
    }

    @Override
    public void close() {
        closed = true;
        for (Player.Listener listener : activeListeners) {
            player.removeListener(listener);
        }
        activeListeners.clear();
        requestedSecondarySelection = null;
    }

    @Nullable
    private static Format getFormat(@Nullable TrackSelectionOverride selection) {
        if (selection == null || selection.trackIndices.isEmpty()) return null;
        int trackIndex = selection.trackIndices.get(0);
        if (trackIndex < 0 || trackIndex >= selection.mediaTrackGroup.length) return null;
        return selection.mediaTrackGroup.getFormat(trackIndex);
    }

    private static boolean isBitmapSubtitleMimeType(@Nullable String mimeType) {
        return MimeTypes.APPLICATION_PGS.equals(mimeType)
                || MimeTypes.APPLICATION_DVBSUBS.equals(mimeType)
                || MimeTypes.APPLICATION_VOBSUB.equals(mimeType);
    }

    private static String extractCueText(@Nullable CueGroup cueGroup) {
        if (cueGroup == null || cueGroup.cues.isEmpty()) return "";
        StringJoiner joiner = new StringJoiner("\n");
        for (Cue cue : cueGroup.cues) {
            if (!TextUtils.isEmpty(cue.text)) {
                joiner.add(cue.text.toString());
            }
        }
        return joiner.toString();
    }
}
