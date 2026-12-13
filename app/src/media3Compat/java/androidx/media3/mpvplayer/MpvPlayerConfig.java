package androidx.media3.mpvplayer;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.media3.common.MediaItem;
import androidx.media3.datasource.DataSource;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class MpvPlayerConfig {

    @Nullable public final DataSource.Factory dataSourceFactory;
    @Nullable public final File defaultSubtitleFontsDirectory;
    @Nullable public final File defaultOsdFontsDirectory;
    public final List<File> configDirectories;
    @Nullable public final Predicate<MediaItem.SubtitleConfiguration> secondarySubtitleAutoSelectionExclusion;
    @Nullable public final MpvAndroidOptions androidOptions;
    public final int motionInterpolationFps;
    public final boolean allowMotionInterpolationOutputChange;
    @Nullable public final String proxyUrl;
    @Nullable public final MpvSubtitleOptions subtitleOptions;

    private MpvPlayerConfig(Builder builder) {
        this.dataSourceFactory = builder.dataSourceFactory;
        this.defaultSubtitleFontsDirectory = builder.defaultSubtitleFontsDirectory;
        this.defaultOsdFontsDirectory = builder.defaultOsdFontsDirectory;
        this.configDirectories = List.copyOf(builder.configDirectories);
        this.secondarySubtitleAutoSelectionExclusion = builder.secondarySubtitleAutoSelectionExclusion;
        this.androidOptions = builder.androidOptions;
        this.motionInterpolationFps = builder.motionInterpolationFps;
        this.allowMotionInterpolationOutputChange = builder.allowMotionInterpolationOutputChange;
        this.proxyUrl = builder.proxyUrl;
        this.subtitleOptions = builder.subtitleOptions;
    }

    public static final class Builder {

        @Nullable private DataSource.Factory dataSourceFactory;
        @Nullable private File defaultSubtitleFontsDirectory;
        @Nullable private File defaultOsdFontsDirectory;
        private final List<File> configDirectories = new ArrayList<>();
        @Nullable private Predicate<MediaItem.SubtitleConfiguration> secondarySubtitleAutoSelectionExclusion;
        @Nullable private MpvAndroidOptions androidOptions;
        private int motionInterpolationFps;
        private boolean allowMotionInterpolationOutputChange;
        @Nullable private String proxyUrl;
        @Nullable private MpvSubtitleOptions subtitleOptions;

        public Builder() {
        }

        public Builder setDataSourceFactory(@Nullable DataSource.Factory dataSourceFactory) {
            this.dataSourceFactory = dataSourceFactory;
            return this;
        }

        public Builder setDefaultFontDirectories(@Nullable File subtitleFontsDirectory, @Nullable File osdFontsDirectory) {
            this.defaultSubtitleFontsDirectory = subtitleFontsDirectory;
            this.defaultOsdFontsDirectory = osdFontsDirectory;
            return this;
        }

        public Builder addConfigDirectory(@Nullable File directory) {
            if (directory != null) this.configDirectories.add(directory);
            return this;
        }

        public Builder setSecondarySubtitleAutoSelectionExclusion(@Nullable Predicate<MediaItem.SubtitleConfiguration> exclusion) {
            this.secondarySubtitleAutoSelectionExclusion = exclusion;
            return this;
        }

        public Builder setSubtitleLayoutDefaults(@Nullable List<String> optionNames, double defaultFontSize, int bottomMargin) {
            return this;
        }

        public Builder addAndroidDefaults(@Nullable MpvAndroidOptions options) {
            this.androidOptions = options;
            return this;
        }

        public Builder setMotionInterpolationFps(int fps) {
            this.motionInterpolationFps = fps;
            return this;
        }

        public Builder setAllowMotionInterpolationOutputChange(boolean allow) {
            this.allowMotionInterpolationOutputChange = allow;
            return this;
        }

        public Builder setProxyUrl(@Nullable String proxyUrl) {
            this.proxyUrl = proxyUrl;
            return this;
        }

        public Builder addTlsCaFileFromAsset(@Nullable Context context, @Nullable String assetName, @Nullable File targetFile) {
            return this;
        }

        public Builder addAndroidSubtitleOptions(@Nullable Context context, @Nullable MpvSubtitleOptions options) {
            this.subtitleOptions = options;
            return this;
        }

        public Builder addDiskCacheOptions(@Nullable File cacheDirectory, long cacheSeconds) {
            return this;
        }

        public MpvPlayerConfig build() {
            return new MpvPlayerConfig(this);
        }
    }
}
