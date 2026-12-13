package androidx.media3.datasource;

import androidx.annotation.Nullable;
import androidx.media3.datasource.cache.Cache;
import androidx.media3.datasource.cache.CacheDataSource;

public final class ProgressiveIsoCache {

    private ProgressiveIsoCache() {
    }

    public static CacheDataSource.Factory withDiskCache(
            CacheDataSource.Factory factory,
            @Nullable Cache cache) {
        return factory;
    }
}
