package androidx.media3.exoplayer.text;

import androidx.annotation.Nullable;
import androidx.media3.common.Format;
import androidx.media3.extractor.text.DefaultSubtitleParserFactory;
import androidx.media3.extractor.text.SubtitleParser;

public final class SubtitleTranscriptParserFactory implements SubtitleParser.Factory {

    private final DefaultSubtitleParserFactory delegate = new DefaultSubtitleParserFactory();
    @Nullable private final SubtitleTranscript transcript;

    public SubtitleTranscriptParserFactory(@Nullable SubtitleTranscript transcript) {
        this.transcript = transcript;
    }

    @Nullable
    public SubtitleTranscript getTranscript() {
        return transcript;
    }

    @Override
    public boolean supportsFormat(Format format) {
        return delegate.supportsFormat(format);
    }

    @Override
    public int getCueReplacementBehavior(Format format) {
        return delegate.getCueReplacementBehavior(format);
    }

    @Override
    public SubtitleParser create(Format format) {
        return delegate.create(format);
    }
}
