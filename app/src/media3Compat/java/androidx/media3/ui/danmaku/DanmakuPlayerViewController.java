package androidx.media3.ui.danmaku;

import android.net.Uri;

import androidx.annotation.Nullable;
import androidx.media3.ui.PlayerView;

import java.util.Collections;
import java.util.List;

import okhttp3.Call;

public final class DanmakuPlayerViewController implements AutoCloseable {

    @Nullable private PlayerView playerView;
    @Nullable private Call.Factory okHttpClient;
    @Nullable private Uri dataSource;
    private DanmakuConfig config = DanmakuConfig.DEFAULT;
    private boolean enabled = true;

    public DanmakuPlayerViewController() {}

    public void bind(@Nullable PlayerView playerView) {
        this.playerView = playerView;
    }

    public void setOkHttpClient(@Nullable Call.Factory client) {
        this.okHttpClient = client;
    }

    public void setConfig(@Nullable DanmakuConfig config) {
        this.config = config == null ? DanmakuConfig.DEFAULT : config;
    }

    public DanmakuConfig getConfig() {
        return config;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setDataSource(@Nullable Uri uri) {
        this.dataSource = uri;
    }

    public void post(@Nullable Danmaku danmaku) {}

    public void sendNow(@Nullable String text) {}

    public List<Danmaku> getItems() {
        return Collections.emptyList();
    }

    @Override
    public void close() {
        playerView = null;
        dataSource = null;
        okHttpClient = null;
    }
}
