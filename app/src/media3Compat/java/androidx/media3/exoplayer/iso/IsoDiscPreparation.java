package androidx.media3.exoplayer.iso;

import android.net.Uri;

import androidx.annotation.Nullable;
import androidx.media3.common.MediaItem;

import java.util.Locale;

public final class IsoDiscPreparation {

    private IsoDiscPreparation() {
    }

    public static boolean isIso(@Nullable MediaItem mediaItem) {
        if (mediaItem == null || mediaItem.localConfiguration == null) {
            return false;
        }
        String mimeType = mediaItem.localConfiguration.mimeType;
        if (mimeType != null && mimeType.toLowerCase(Locale.ROOT).contains("iso9660")) {
            return true;
        }
        return isIso(mediaItem.localConfiguration.uri);
    }

    public static boolean isIso(@Nullable Uri uri) {
        if (uri == null) {
            return false;
        }
        String scheme = uri.getScheme();
        if ("iso".equalsIgnoreCase(scheme) || "bdmv".equalsIgnoreCase(scheme)) {
            return true;
        }
        String path = uri.getPath();
        return path != null && path.toLowerCase(Locale.ROOT).endsWith(".iso");
    }
}
