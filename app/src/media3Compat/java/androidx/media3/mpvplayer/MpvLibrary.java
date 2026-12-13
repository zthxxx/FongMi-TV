package androidx.media3.mpvplayer;

import androidx.annotation.Nullable;

public final class MpvLibrary {

    @FunctionalInterface
    public interface LibraryLoader {
        boolean load();
    }

    @Nullable private static volatile LibraryLoader libraryLoader;

    private MpvLibrary() {
    }

    public static void setLibraryLoader(@Nullable LibraryLoader loader) {
        libraryLoader = loader;
    }

    public static boolean isAvailable() {
        return false;
    }
}
