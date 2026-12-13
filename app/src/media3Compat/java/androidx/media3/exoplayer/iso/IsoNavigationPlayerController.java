package androidx.media3.exoplayer.iso;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.media3.common.DiscMenuController;
import androidx.media3.common.Player;
import androidx.media3.common.util.Consumer;
import androidx.media3.datasource.DataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.MediaSource;

public final class IsoNavigationPlayerController implements DiscMenuController, AutoCloseable {

    private final ExoPlayer player;

    public IsoNavigationPlayerController(ExoPlayer player) {
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    public MediaSource prepareMediaSource(
            @Nullable Context context,
            MediaSource mediaSource,
            @Nullable DataSource.Factory dataSourceFactory) {
        return mediaSource;
    }

    public boolean isStarted() {
        return false;
    }

    @Override
    public boolean isNavigationPlayback() {
        return false;
    }

    @Override
    public boolean isActive() {
        return false;
    }

    @Override
    public boolean supportsPointer() {
        return false;
    }

    @Override
    public boolean open(String action, @Nullable Consumer<OpenResult> callback) {
        if (callback != null) {
            callback.accept(OpenResult.UNAVAILABLE);
        }
        return false;
    }

    @Override
    public boolean sendAction(String action) {
        return false;
    }

    @Override
    public void close() {
    }
}
