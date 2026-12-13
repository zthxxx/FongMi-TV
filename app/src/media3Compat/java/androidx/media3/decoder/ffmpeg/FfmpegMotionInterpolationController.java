package androidx.media3.decoder.ffmpeg;

import androidx.annotation.Nullable;
import androidx.media3.common.Player;

import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

public final class FfmpegMotionInterpolationController {

    public enum FormatSupport {
        UNKNOWN,
        SUPPORTED,
        UNSUPPORTED
    }

    public enum OutputState {
        INACTIVE,
        SWITCHING,
        ACTIVE
    }

    private final Set<Runnable> listeners = new CopyOnWriteArraySet<>();
    private volatile int targetFps;

    public FfmpegMotionInterpolationController(@Nullable Player player) {
    }

    public void addListener(@Nullable Runnable listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeListener(@Nullable Runnable listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public boolean isSupported() {
        return false;
    }

    public boolean isUpdatePending() {
        return false;
    }

    public FormatSupport getFormatSupport() {
        return FormatSupport.UNSUPPORTED;
    }

    public OutputState getOutputState() {
        return OutputState.INACTIVE;
    }

    public int getTargetFps() {
        return targetFps;
    }

    public ListenableFuture<Void> setTargetFps(int fps) {
        if (fps <= 0) {
            targetFps = 0;
            notifyListeners();
            return Futures.immediateFuture(null);
        }
        return Futures.immediateFailedFuture(
                new UnsupportedOperationException("FFmpeg motion interpolation is unavailable in this build"));
    }

    public void release() {
        listeners.clear();
    }

    private void notifyListeners() {
        for (Runnable listener : listeners) {
            listener.run();
        }
    }
}
