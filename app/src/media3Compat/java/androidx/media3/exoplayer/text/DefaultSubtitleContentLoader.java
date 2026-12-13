package androidx.media3.exoplayer.text;

import android.net.Uri;
import android.text.TextUtils;

import androidx.annotation.Nullable;
import androidx.media3.common.C;
import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;
import androidx.media3.common.text.Cue;
import androidx.media3.common.text.SubtitleContent;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DataSpec;
import androidx.media3.extractor.text.DefaultSubtitleParserFactory;
import androidx.media3.extractor.text.SubtitleParser;
import androidx.media3.mpvplayer.MpvSubtitleContentLoader;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.BooleanSupplier;

public final class DefaultSubtitleContentLoader implements MpvSubtitleContentLoader {

    private static final int BUFFER_SIZE = 16 * 1024;
    private static final int MAX_FILE_BYTES = 16 * 1024 * 1024;

    private final DataSource.Factory dataSourceFactory;
    @Nullable private final BooleanSupplier isCancelled;
    private final DefaultSubtitleParserFactory parserFactory = new DefaultSubtitleParserFactory();

    public DefaultSubtitleContentLoader(DataSource.Factory dataSourceFactory) {
        this(dataSourceFactory, null);
    }

    public DefaultSubtitleContentLoader(
            DataSource.Factory dataSourceFactory, @Nullable BooleanSupplier isCancelled) {
        this.dataSourceFactory = dataSourceFactory;
        this.isCancelled = isCancelled;
    }

    public byte[] readFile(Uri uri) throws IOException {
        checkCancelled();
        DataSource dataSource = dataSourceFactory.createDataSource();
        try {
            dataSource.open(new DataSpec(uri));
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[BUFFER_SIZE];
            int total = 0;
            int read;
            while ((read = dataSource.read(buffer, 0, buffer.length)) != C.RESULT_END_OF_INPUT) {
                checkCancelled();
                if (read <= 0) continue;
                total += read;
                if (total > MAX_FILE_BYTES) {
                    throw new IOException("Subtitle file exceeds maximum size");
                }
                output.write(buffer, 0, read);
            }
            return output.toByteArray();
        } finally {
            try {
                dataSource.close();
            } catch (IOException ignored) {
            }
        }
    }

    @Override
    public SubtitleContent load(MediaItem item, Uri uri, Format format) throws IOException {
        checkCancelled();
        if (format == null || !parserFactory.supportsFormat(format)) {
            return SubtitleContent.UNSUPPORTED;
        }
        byte[] data = readFile(uri);
        checkCancelled();
        SubtitleParser parser = parserFactory.create(format);
        List<SubtitleContent.Entry> entries = new ArrayList<>();
        parser.parse(
                data,
                SubtitleParser.OutputOptions.allCues(),
                cuesWithTiming -> {
                    if (isCancelled()) return;
                    StringJoiner text = new StringJoiner("\n");
                    boolean hasImage = false;
                    for (Cue cue : cuesWithTiming.cues) {
                        if (cue.bitmap != null) {
                            hasImage = true;
                        } else if (!TextUtils.isEmpty(cue.text)) {
                            text.add(cue.text.toString());
                        }
                    }
                    long startUs = cuesWithTiming.startTimeUs;
                    long endUs = cuesWithTiming.endTimeUs;
                    if (text.length() > 0) {
                        entries.add(new SubtitleContent.Entry(startUs, endUs, text.toString(), false));
                    } else if (hasImage) {
                        entries.add(new SubtitleContent.Entry(startUs, endUs, "", true));
                    }
                });
        checkCancelled();
        return new SubtitleContent(entries, SubtitleContent.State.COMPLETE);
    }

    private boolean isCancelled() {
        return (isCancelled != null && isCancelled.getAsBoolean())
                || Thread.currentThread().isInterrupted();
    }

    private void checkCancelled() throws InterruptedIOException {
        if (isCancelled()) {
            throw new InterruptedIOException("Subtitle content load cancelled");
        }
    }
}
