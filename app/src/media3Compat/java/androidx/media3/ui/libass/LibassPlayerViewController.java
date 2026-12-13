package androidx.media3.ui.libass;

import android.view.View;

import androidx.annotation.Nullable;
import androidx.media3.common.Player;
import androidx.media3.common.text.SubtitleFontFile;
import androidx.media3.common.util.Consumer;
import androidx.media3.exoplayer.libass.LibassPlaybackSession;
import androidx.media3.exoplayer.libass.LibassSubtitleController;
import androidx.media3.ui.CaptionStyleCompat;
import androidx.media3.ui.PlayerView;
import androidx.media3.ui.SubtitleView;

public final class LibassPlayerViewController implements AutoCloseable {

    private final Player player;
    private final LibassPlaybackSession playbackSession;
    private final LibassSubtitleController subtitleController;

    @Nullable private PlayerView playerView;
    @Nullable private CaptionStyleCompat styleOverride;
    @Nullable private String fontFamily;
    @Nullable private SubtitleFontFile fontFile;
    @Nullable private Consumer<SubtitleView> secondarySubtitleViewConfigurator;
    private boolean primaryVisible = true;
    private boolean secondaryVisible = true;

    public LibassPlayerViewController(
            Player player,
            LibassPlaybackSession playbackSession,
            LibassSubtitleController subtitleController) {
        this.player = player;
        this.playbackSession = playbackSession;
        this.subtitleController = subtitleController;
    }

    public void bind(@Nullable PlayerView playerView) {
        this.playerView = playerView;
        applyVisibility();
    }

    public void setStyleOverride(
            @Nullable CaptionStyleCompat style,
            @Nullable String fontFamily,
            @Nullable SubtitleFontFile fontFile) {
        this.styleOverride = style;
        this.fontFamily = fontFamily;
        this.fontFile = fontFile;
    }

    public void setSecondarySubtitleViewConfigurator(@Nullable Consumer<SubtitleView> configurator) {
        this.secondarySubtitleViewConfigurator = configurator;
    }

    public void setSubtitleOutputVisibility(boolean primaryVisible, boolean secondaryVisible) {
        this.primaryVisible = primaryVisible;
        this.secondaryVisible = secondaryVisible;
        applyVisibility();
    }

    @Override
    public void close() {
        playerView = null;
        styleOverride = null;
        fontFamily = null;
        fontFile = null;
        secondarySubtitleViewConfigurator = null;
    }

    private void applyVisibility() {
        PlayerView current = playerView;
        if (current == null) return;
        SubtitleView subtitleView = current.getSubtitleView();
        if (subtitleView != null) {
            subtitleView.setVisibility(primaryVisible ? View.VISIBLE : View.GONE);
        }
    }
}
