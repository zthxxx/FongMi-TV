package androidx.media3.exoplayer.iso;

import android.content.Context;
import android.os.CancellationSignal;

import androidx.annotation.Nullable;

import java.io.IOException;

public final class BdjRuntime {

    public static final class Status {
        public final boolean installed;
        public final boolean restartRequired;

        public Status(boolean installed, boolean restartRequired) {
            this.installed = installed;
            this.restartRequired = restartRequired;
        }
    }

    private BdjRuntime() {
    }

    public static Status getStatus(@Nullable Context context) {
        return new Status(false, false);
    }

    public static void prepare(@Nullable Context context, @Nullable CancellationSignal signal) throws IOException {
        if (signal != null) {
            signal.throwIfCanceled();
        }
        throw new IOException("BD-J runtime is not supported in this open-source Media3 build");
    }
}
