package androidx.media3.common;

import androidx.annotation.Nullable;
import androidx.media3.common.util.Consumer;

public interface DiscMenuController {

    enum OpenResult {
        OPENED,
        UNAVAILABLE,
        RUNTIME_MISSING,
        TIMED_OUT,
        CANCELLED
    }

    default boolean isNavigationPlayback() {
        return false;
    }

    default boolean isActive() {
        return false;
    }

    default boolean supportsPointer() {
        return false;
    }

    default boolean open(String action, @Nullable Consumer<OpenResult> callback) {
        return false;
    }

    default boolean sendAction(String action) {
        return false;
    }

    default boolean dispatchPointerEvent(float x, float y, int action) {
        return false;
    }
}
