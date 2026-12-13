package androidx.media3.transformer;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.media3.common.MediaItem;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.exoplayer.audio.TeeAudioProcessor;
import androidx.media3.exoplayer.source.MediaSource;

import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;

public final class AudioClipReader implements AutoCloseable {

    private volatile boolean closed;

    public AudioClipReader(
            Context context,
            MediaSource.Factory mediaSourceFactory,
            int targetSampleRate,
            int targetBitrate,
            @Nullable TrackSelectionOverride audioTrack) {
    }

    public static boolean supports(@Nullable MediaItem item) {
        return false;
    }

    public void export(
            MediaItem item,
            long startPositionMs,
            long endPositionMs,
            Consumer<File> onComplete,
            Consumer<Exception> onError) {
        if (!closed && onError != null) {
            onError.accept(new IOException("Audio clip export is unavailable in open Media3 compat layer"));
        }
    }

    public void readPcm(
            MediaItem item,
            long startPositionMs,
            long endPositionMs,
            TeeAudioProcessor.AudioBufferSink sink,
            Runnable onComplete,
            Consumer<Exception> onError) {
        if (!closed && onError != null) {
            onError.accept(new IOException("Audio PCM clip reading is unavailable in open Media3 compat layer"));
        }
    }

    @Override
    public void close() {
        closed = true;
    }
}
