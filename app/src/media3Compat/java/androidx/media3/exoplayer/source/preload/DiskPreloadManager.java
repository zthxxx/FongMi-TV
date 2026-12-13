package androidx.media3.exoplayer.source.preload;

import androidx.annotation.Nullable;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.PriorityTaskManager;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.cache.Cache;
import androidx.media3.exoplayer.RenderersFactory;

public final class DiskPreloadManager {

    public static final class Builder {

        private final Cache cache;
        private final DataSource.Factory upstreamDataSourceFactory;
        private final RenderersFactory renderersFactory;
        @Nullable private PriorityTaskManager priorityTaskManager;

        public Builder(
                Cache cache,
                DataSource.Factory upstreamDataSourceFactory,
                RenderersFactory renderersFactory) {
            this.cache = cache;
            this.upstreamDataSourceFactory = upstreamDataSourceFactory;
            this.renderersFactory = renderersFactory;
        }

        public Builder setPriorityTaskManager(@Nullable PriorityTaskManager priorityTaskManager) {
            this.priorityTaskManager = priorityTaskManager;
            return this;
        }

        public DiskPreloadManager build() {
            return new DiskPreloadManager(cache, upstreamDataSourceFactory, renderersFactory, priorityTaskManager);
        }
    }

    public static final class Options {

        public static final class Builder {

            private long durationMs;
            private int maxThreads = 1;

            public Builder setDurationMs(long durationMs) {
                this.durationMs = Math.max(0L, durationMs);
                return this;
            }

            public Builder setMaxThreads(int maxThreads) {
                this.maxThreads = Math.max(1, maxThreads);
                return this;
            }

            public Options build() {
                return new Options(durationMs, maxThreads);
            }
        }

        private final long durationMs;
        private final int maxThreads;

        private Options(long durationMs, int maxThreads) {
            this.durationMs = durationMs;
            this.maxThreads = maxThreads;
        }

        public static Builder builder() {
            return new Builder();
        }

        public long getDurationMs() {
            return durationMs;
        }

        public int getMaxThreads() {
            return maxThreads;
        }
    }

    private DiskPreloadManager(
            Cache cache,
            DataSource.Factory upstreamDataSourceFactory,
            RenderersFactory renderersFactory,
            @Nullable PriorityTaskManager priorityTaskManager) {
    }

    public void start(@Nullable Player player, @Nullable MediaItem mediaItem, @Nullable Options options) {
        // Optional disk-cache background prefetch; ExoPlayer streams directly via DefaultLoadControl.
    }

    public void stop() {
    }

    public void release() {
    }
}
