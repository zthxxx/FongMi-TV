package androidx.media3.exoplayer.source;

import android.net.Uri;
import android.text.TextUtils;

import androidx.annotation.Nullable;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.Timeline;
import androidx.media3.common.util.Util;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DataSourceUtil;
import androidx.media3.datasource.DataSpec;
import androidx.media3.datasource.TransferListener;
import androidx.media3.exoplayer.drm.DrmSessionManagerProvider;
import androidx.media3.exoplayer.upstream.Allocator;
import androidx.media3.exoplayer.upstream.CmcdConfiguration;
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy;
import androidx.media3.exoplayer.upstream.Loader;
import androidx.media3.exoplayer.util.ReleasableExecutor;
import androidx.media3.extractor.text.SubtitleParser;

import com.google.common.base.Supplier;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ContentTypeResolvingMediaSource extends CompositeMediaSource<Void> {

    private static final int PROBE_MAX_BYTES = 512;
    private static final Set<String> KNOWN_PROGRESSIVE_EXTENSIONS = Set.of(
            ".mkv", ".mp4", ".m4v", ".m4a", ".mov", ".webm", ".ts", ".m2ts",
            ".mts", ".flv", ".avi", ".wmv", ".asf", ".mpg", ".mpeg", ".vob",
            ".rmvb", ".rm", ".3gp", ".ogv", ".ogg", ".mp3", ".aac", ".flac",
            ".wav", ".opus", ".ac3", ".eac3", ".dts", ".mka"
    );

    public static final class Factory implements MediaSource.Factory {

        private final MediaSource.Factory delegate;
        private final DataSource.Factory dataSourceFactory;

        public Factory(MediaSource.Factory delegate, DataSource.Factory dataSourceFactory) {
            this.delegate = delegate;
            this.dataSourceFactory = dataSourceFactory;
        }

        @Override
        public MediaSource.Factory setCmcdConfigurationFactory(CmcdConfiguration.Factory cmcdConfigurationFactory) {
            delegate.setCmcdConfigurationFactory(cmcdConfigurationFactory);
            return this;
        }

        @Override
        public MediaSource.Factory setDrmSessionManagerProvider(DrmSessionManagerProvider drmSessionManagerProvider) {
            delegate.setDrmSessionManagerProvider(drmSessionManagerProvider);
            return this;
        }

        @Override
        public MediaSource.Factory setLoadErrorHandlingPolicy(LoadErrorHandlingPolicy loadErrorHandlingPolicy) {
            delegate.setLoadErrorHandlingPolicy(loadErrorHandlingPolicy);
            return this;
        }

        @Override
        public MediaSource.Factory experimentalParseSubtitlesDuringExtraction(boolean parseSubtitlesDuringExtraction) {
            delegate.experimentalParseSubtitlesDuringExtraction(parseSubtitlesDuringExtraction);
            return this;
        }

        @Override
        public MediaSource.Factory setSubtitleParserFactory(SubtitleParser.Factory subtitleParserFactory) {
            delegate.setSubtitleParserFactory(subtitleParserFactory);
            return this;
        }

        @Override
        public MediaSource.Factory experimentalSetCodecsToParseWithinGopSampleDependencies(int codecsToParse) {
            delegate.experimentalSetCodecsToParseWithinGopSampleDependencies(codecsToParse);
            return this;
        }

        @Override
        public MediaSource.Factory setDownloadExecutor(Supplier<ReleasableExecutor> downloadExecutor) {
            delegate.setDownloadExecutor(downloadExecutor);
            return this;
        }

        @Override
        public @C.ContentType int[] getSupportedTypes() {
            return delegate.getSupportedTypes();
        }

        @Override
        public MediaSource createMediaSource(MediaItem mediaItem) {
            if (!needsContentTypeResolution(mediaItem)) {
                return delegate.createMediaSource(mediaItem);
            }
            return new ContentTypeResolvingMediaSource(mediaItem, delegate, dataSourceFactory);
        }
    }

    private final MediaItem mediaItem;
    private final MediaSource.Factory delegate;
    private final DataSource.Factory dataSourceFactory;
    @Nullable private Loader loader;
    @Nullable private MediaSource childSource;

    private ContentTypeResolvingMediaSource(
            MediaItem mediaItem,
            MediaSource.Factory delegate,
            DataSource.Factory dataSourceFactory) {
        this.mediaItem = mediaItem;
        this.delegate = delegate;
        this.dataSourceFactory = dataSourceFactory;
    }

    @Override
    public MediaItem getMediaItem() {
        return childSource != null ? childSource.getMediaItem() : mediaItem;
    }

    @Override
    protected void prepareSourceInternal(@Nullable TransferListener mediaTransferListener) {
        super.prepareSourceInternal(mediaTransferListener);
        Uri uri = mediaItem.localConfiguration != null ? mediaItem.localConfiguration.uri : null;
        if (uri == null) {
            prepareResolvedChild(null);
            return;
        }
        loader = new Loader("ContentTypeResolvingMediaSource");
        ProbeLoadable loadable = new ProbeLoadable(dataSourceFactory, uri);
        loader.startLoading(loadable, new ProbeCallback(), 0);
    }

    @Override
    public void maybeThrowSourceInfoRefreshError() throws IOException {
        if (childSource != null) {
            super.maybeThrowSourceInfoRefreshError();
        }
    }

    @Override
    protected void onChildSourceInfoRefreshed(Void childSourceId, MediaSource mediaSource, Timeline timeline) {
        refreshSourceInfo(timeline);
    }

    @Override
    public MediaPeriod createPeriod(MediaPeriodId id, Allocator allocator, long startPositionUs) {
        if (childSource == null) {
            throw new IllegalStateException("Child MediaSource is not prepared");
        }
        return childSource.createPeriod(id, allocator, startPositionUs);
    }

    @Override
    public void releasePeriod(MediaPeriod mediaPeriod) {
        if (childSource != null) {
            childSource.releasePeriod(mediaPeriod);
        }
    }

    @Override
    protected void releaseSourceInternal() {
        if (loader != null) {
            loader.release();
            loader = null;
        }
        childSource = null;
        super.releaseSourceInternal();
    }

    private void prepareResolvedChild(@Nullable String resolvedMimeType) {
        if (childSource != null) {
            return;
        }
        MediaItem resolvedItem = resolvedMimeType == null
                ? mediaItem
                : mediaItem.buildUpon().setMimeType(resolvedMimeType).build();
        childSource = delegate.createMediaSource(resolvedItem);
        prepareChildSource(null, childSource);
    }

    private static boolean needsContentTypeResolution(@Nullable MediaItem mediaItem) {
        if (mediaItem == null || mediaItem.localConfiguration == null) {
            return false;
        }
        String mimeType = mediaItem.localConfiguration.mimeType;
        if (!TextUtils.isEmpty(mimeType) && !"application/octet-stream".equalsIgnoreCase(mimeType)) {
            return false;
        }
        Uri uri = mediaItem.localConfiguration.uri;
        String scheme = uri.getScheme();
        if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
            return false;
        }
        if (Util.inferContentType(uri) != C.CONTENT_TYPE_OTHER) {
            return false;
        }
        String path = uri.getPath();
        if (path != null) {
            String lowerPath = path.toLowerCase(Locale.ROOT);
            for (String ext : KNOWN_PROGRESSIVE_EXTENSIONS) {
                if (lowerPath.endsWith(ext)) {
                    return false;
                }
            }
        }
        return true;
    }

    @Nullable
    private static String inferAdaptiveMimeType(
            @Nullable Uri resolvedUri,
            @Nullable Map<String, List<String>> responseHeaders,
            byte[] headerBytes,
            int headerLength) {
        if (resolvedUri != null) {
            @C.ContentType int uriType = Util.inferContentType(resolvedUri);
            if (uriType == C.CONTENT_TYPE_HLS) return MimeTypes.APPLICATION_M3U8;
            if (uriType == C.CONTENT_TYPE_DASH) return MimeTypes.APPLICATION_MPD;
            if (uriType == C.CONTENT_TYPE_SS) return MimeTypes.APPLICATION_SS;
        }
        String contentType = extractContentType(responseHeaders);
        if (contentType != null) {
            String lower = contentType.toLowerCase(Locale.ROOT);
            if (lower.contains("mpegurl") || lower.contains("m3u8")) {
                return MimeTypes.APPLICATION_M3U8;
            }
            if (lower.contains("dash+xml")) {
                return MimeTypes.APPLICATION_MPD;
            }
            if (lower.contains("ms-sstr+xml")) {
                return MimeTypes.APPLICATION_SS;
            }
            if (lower.startsWith("video/") || lower.startsWith("audio/")) {
                return null;
            }
        }
        if (headerLength > 0) {
            String text = new String(headerBytes, 0, headerLength, StandardCharsets.UTF_8).trim();
            if (text.startsWith("#EXTM3U")) {
                return MimeTypes.APPLICATION_M3U8;
            }
            if (text.contains("<MPD")) {
                return MimeTypes.APPLICATION_MPD;
            }
            if (text.contains("<SmoothStreamingMedia")) {
                return MimeTypes.APPLICATION_SS;
            }
        }
        return null;
    }

    @Nullable
    private static String extractContentType(@Nullable Map<String, List<String>> headers) {
        if (headers == null || headers.isEmpty()) {
            return null;
        }
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            if ("Content-Type".equalsIgnoreCase(entry.getKey())
                    && entry.getValue() != null
                    && !entry.getValue().isEmpty()) {
                return entry.getValue().get(0);
            }
        }
        return null;
    }

    private static final class ProbeLoadable implements Loader.Loadable {

        private final DataSource.Factory dataSourceFactory;
        private final Uri uri;
        private volatile boolean canceled;
        @Nullable private volatile String resolvedMimeType;

        ProbeLoadable(DataSource.Factory dataSourceFactory, Uri uri) {
            this.dataSourceFactory = dataSourceFactory;
            this.uri = uri;
        }

        @Override
        public void cancelLoad() {
            canceled = true;
        }

        @Override
        public void load() throws IOException {
            if (canceled) {
                return;
            }
            DataSource dataSource = dataSourceFactory.createDataSource();
            try {
                DataSpec spec = new DataSpec.Builder()
                        .setUri(uri)
                        .setPosition(0)
                        .setLength(PROBE_MAX_BYTES)
                        .setFlags(DataSpec.FLAG_ALLOW_GZIP)
                        .build();
                dataSource.open(spec);
                Uri finalUri = dataSource.getUri();
                Map<String, List<String>> headers = dataSource.getResponseHeaders();
                String contentType = extractContentType(headers);
                if (contentType != null) {
                    String lower = contentType.toLowerCase(Locale.ROOT);
                    if (lower.startsWith("video/") || lower.startsWith("audio/")) {
                        resolvedMimeType = null;
                        return;
                    }
                }
                byte[] buffer = new byte[PROBE_MAX_BYTES];
                int totalRead = 0;
                while (!canceled && totalRead < buffer.length) {
                    int read = dataSource.read(buffer, totalRead, buffer.length - totalRead);
                    if (read == C.RESULT_END_OF_INPUT) {
                        break;
                    }
                    totalRead += read;
                }
                resolvedMimeType = inferAdaptiveMimeType(finalUri, headers, buffer, totalRead);
            } finally {
                DataSourceUtil.closeQuietly(dataSource);
            }
        }
    }

    private final class ProbeCallback implements Loader.Callback<ProbeLoadable> {

        @Override
        public void onLoadCompleted(ProbeLoadable loadable, long elapsedRealtimeMs, long loadDurationMs) {
            prepareResolvedChild(loadable.resolvedMimeType);
        }

        @Override
        public void onLoadCanceled(ProbeLoadable loadable, long elapsedRealtimeMs, long loadDurationMs, boolean released) {
            if (!released) {
                prepareResolvedChild(null);
            }
        }

        @Override
        public Loader.LoadErrorAction onLoadError(
                ProbeLoadable loadable,
                long elapsedRealtimeMs,
                long loadDurationMs,
                IOException error,
                int errorCount) {
            // Fall back to direct delegation so the underlying MediaSource handles retries and errors.
            prepareResolvedChild(null);
            return Loader.DONT_RETRY;
        }
    }
}
