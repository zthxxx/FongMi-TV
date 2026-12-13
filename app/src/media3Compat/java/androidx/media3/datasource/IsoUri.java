package androidx.media3.datasource;

import android.net.Uri;

import androidx.annotation.Nullable;
import androidx.media3.common.C;

import java.util.Locale;

public final class IsoUri {

    private static final String EDITION_FRAGMENT_PREFIX = "iso-edition=";

    private IsoUri() {
    }

    public static boolean isIso(@Nullable Uri uri) {
        if (uri == null) return false;
        String scheme = uri.getScheme();
        if ("iso".equalsIgnoreCase(scheme)) {
            return true;
        }
        String path = uri.getPath();
        return path != null && path.toLowerCase(Locale.ROOT).endsWith(".iso");
    }

    @Nullable
    public static Uri withEditionIndex(@Nullable Uri uri, int editionIndex) {
        if (uri == null || editionIndex < 0 || !isIso(uri)) {
            return uri;
        }
        return uri.buildUpon().encodedFragment(EDITION_FRAGMENT_PREFIX + editionIndex).build();
    }

    public static int getEditionIndex(@Nullable Uri uri) {
        if (uri == null || !isIso(uri)) {
            return C.INDEX_UNSET;
        }
        String fragment = uri.getFragment();
        if (fragment == null || !fragment.startsWith(EDITION_FRAGMENT_PREFIX)) {
            return C.INDEX_UNSET;
        }
        try {
            int value = Integer.parseInt(fragment.substring(EDITION_FRAGMENT_PREFIX.length()));
            return value >= 0 ? value : C.INDEX_UNSET;
        } catch (NumberFormatException e) {
            return C.INDEX_UNSET;
        }
    }
}
