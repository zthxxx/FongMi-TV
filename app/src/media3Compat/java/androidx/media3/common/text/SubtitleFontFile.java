package androidx.media3.common.text;

import androidx.annotation.Nullable;

import java.io.File;
import java.util.Objects;

public final class SubtitleFontFile {

    public final File file;
    public final int faceIndex;

    public SubtitleFontFile(File file) {
        this(file, 0);
    }

    public SubtitleFontFile(File file, int faceIndex) {
        this.file = Objects.requireNonNull(file);
        this.faceIndex = Math.max(0, faceIndex);
    }

    public File getFile() {
        return file;
    }

    public int getFaceIndex() {
        return faceIndex;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof SubtitleFontFile that)) return false;
        return faceIndex == that.faceIndex && file.equals(that.file);
    }

    @Override
    public int hashCode() {
        return Objects.hash(file, faceIndex);
    }

    @Override
    public String toString() {
        return "SubtitleFontFile{file=" + file + ", faceIndex=" + faceIndex + '}';
    }
}
