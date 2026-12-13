package androidx.media3.common;

import androidx.annotation.Nullable;
import androidx.media3.common.text.SubtitleOffsets;
import androidx.media3.common.util.Consumer;

public final class CompatPlaybackSettings {

    public final PlaybackParameters playbackParameters;
    public final int repeatMode;
    public final boolean playWhenReady;
    public final float volume;
    @Nullable public final SubtitleOffsets subtitleOffsets;

    private CompatPlaybackSettings(PlaybackParameters playbackParameters, int repeatMode, boolean playWhenReady, float volume, @Nullable SubtitleOffsets subtitleOffsets) {
        this.playbackParameters = playbackParameters;
        this.repeatMode = repeatMode;
        this.playWhenReady = playWhenReady;
        this.volume = volume;
        this.subtitleOffsets = subtitleOffsets;
    }

    public static CompatPlaybackSettings fromPlayer(Player player, @Nullable SubtitleOffsets offsets) {
        return new CompatPlaybackSettings(
                player.getPlaybackParameters(),
                player.getRepeatMode(),
                player.getPlayWhenReady(),
                player.getVolume(),
                offsets);
    }

    public void applyTo(Player player, @Nullable Consumer<SubtitleOffsets> offsetConsumer) {
        if (player.isCommandAvailable(Player.COMMAND_SET_SPEED_AND_PITCH)) player.setPlaybackParameters(playbackParameters);
        if (player.isCommandAvailable(Player.COMMAND_SET_REPEAT_MODE)) player.setRepeatMode(repeatMode);
        if (player.isCommandAvailable(Player.COMMAND_SET_VOLUME)) player.setVolume(volume);
        if (offsetConsumer != null && subtitleOffsets != null) offsetConsumer.accept(subtitleOffsets);
    }
}
