package androidx.media3.mpvplayer;

import androidx.annotation.Nullable;
import androidx.media3.common.DolbyVisionOutputPolicy;

import java.io.File;

public final class MpvAndroidOptions {

    @Nullable public final File shaderCacheDirectory;
    public final boolean audioPassthroughEnabled;
    public final @DolbyVisionOutputPolicy.Mode int dolbyVisionOutputPolicy;
    public final boolean gpuNextEnabled;
    public final boolean vulkanEnabled;

    private MpvAndroidOptions(Builder builder) {
        this.shaderCacheDirectory = builder.shaderCacheDirectory;
        this.audioPassthroughEnabled = builder.audioPassthroughEnabled;
        this.dolbyVisionOutputPolicy = builder.dolbyVisionOutputPolicy;
        this.gpuNextEnabled = builder.gpuNextEnabled;
        this.vulkanEnabled = builder.vulkanEnabled;
    }

    public static final class Builder {

        @Nullable private File shaderCacheDirectory;
        private boolean audioPassthroughEnabled;
        private @DolbyVisionOutputPolicy.Mode int dolbyVisionOutputPolicy = DolbyVisionOutputPolicy.AUTO;
        private boolean gpuNextEnabled;
        private boolean vulkanEnabled;

        public Builder() {
        }

        public Builder setShaderCacheDirectory(@Nullable File shaderCacheDirectory) {
            this.shaderCacheDirectory = shaderCacheDirectory;
            return this;
        }

        public Builder setAudioPassthroughEnabled(boolean enabled) {
            this.audioPassthroughEnabled = enabled;
            return this;
        }

        public Builder setDolbyVisionOutputPolicy(@DolbyVisionOutputPolicy.Mode int policy) {
            this.dolbyVisionOutputPolicy = policy;
            return this;
        }

        public Builder setGpuNextEnabled(boolean enabled) {
            this.gpuNextEnabled = enabled;
            return this;
        }

        public Builder setVulkanEnabled(boolean enabled) {
            this.vulkanEnabled = enabled;
            return this;
        }

        public MpvAndroidOptions build() {
            return new MpvAndroidOptions(this);
        }
    }
}
