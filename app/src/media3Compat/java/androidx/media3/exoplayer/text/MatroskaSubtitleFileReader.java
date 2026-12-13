package androidx.media3.exoplayer.text;

import android.net.Uri;

import androidx.media3.common.text.Cue;
import androidx.media3.common.text.SubtitleContent;

import java.io.IOException;
import java.util.List;

public final class MatroskaSubtitleFileReader {

    public interface BitmapPresentationConsumer {
        void accept(List<Cue> cues, long startUs, long endUs) throws IOException;
    }

    private MatroskaSubtitleFileReader() {}

    public static byte[] readAss(Uri uri, int trackNumber) throws IOException {
        throw new IOException("Embedded Matroska ASS extraction is not supported");
    }

    public static SubtitleContent readText(Uri uri, int trackNumber, String mimeType)
            throws IOException {
        throw new IOException("Embedded Matroska text extraction is not supported");
    }

    public static void readDvb(Uri uri, int trackNumber, BitmapPresentationConsumer consumer)
            throws IOException {
        throw new IOException("Embedded Matroska DVB subtitle extraction is not supported");
    }

    public static void readPgs(Uri uri, int trackNumber, BitmapPresentationConsumer consumer)
            throws IOException {
        throw new IOException("Embedded Matroska PGS subtitle extraction is not supported");
    }
}
