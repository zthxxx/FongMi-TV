package androidx.media3.exoplayer.text;

import android.net.Uri;

import androidx.annotation.Nullable;
import androidx.media3.common.C;

import java.util.Objects;

public final class SubtitleTrackInfo {

    public enum LiveOutput {
        NONE,
        TEXT,
        BITMAP
    }

    public static final SubtitleTrackInfo NONE =
            new SubtitleTrackInfo(null, C.INDEX_UNSET, null, LiveOutput.NONE);

    @Nullable public final Uri externalUri;
    public final int matroskaTrackNumber;
    @Nullable public final String embeddedMimeType;
    public final LiveOutput liveOutput;

    public SubtitleTrackInfo(
            @Nullable Uri externalUri,
            int matroskaTrackNumber,
            @Nullable String embeddedMimeType,
            LiveOutput liveOutput) {
        this.externalUri = externalUri;
        this.matroskaTrackNumber = matroskaTrackNumber;
        this.embeddedMimeType = embeddedMimeType;
        this.liveOutput = liveOutput == null ? LiveOutput.NONE : liveOutput;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof SubtitleTrackInfo other)) return false;
        return matroskaTrackNumber == other.matroskaTrackNumber
                && Objects.equals(externalUri, other.externalUri)
                && Objects.equals(embeddedMimeType, other.embeddedMimeType)
                && liveOutput == other.liveOutput;
    }

    @Override
    public int hashCode() {
        return Objects.hash(externalUri, matroskaTrackNumber, embeddedMimeType, liveOutput);
    }
}
