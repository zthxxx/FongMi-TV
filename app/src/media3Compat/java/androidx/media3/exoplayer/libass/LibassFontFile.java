package androidx.media3.exoplayer.libass;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class LibassFontFile {

    private static final int TAG_TTCF = 0x74746366;
    private static final int TAG_NAME = 0x6E616D65;
    private static final int MAX_COLLECTION_FACES = 64;

    private LibassFontFile() {}

    public static final class Face {

        public final int index;
        public final String familyName;
        @Nullable public final String styleName;
        public final boolean inCollection;

        public Face(int index, String familyName, @Nullable String styleName, boolean inCollection) {
            this.index = index;
            this.familyName = familyName;
            this.styleName = styleName;
            this.inCollection = inCollection;
        }
    }

    @Nullable
    public static String getFamilyName(@Nullable File file) throws IOException {
        List<Face> faces = listFaces(file);
        return faces.isEmpty() ? null : faces.get(0).familyName;
    }

    public static List<Face> listFaces(@Nullable File file) throws IOException {
        if (file == null || !file.isFile() || !file.canRead()) {
            throw new IOException("Font file is not readable");
        }
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            long fileLength = raf.length();
            if (fileLength < 12) {
                throw new IOException("Font file is too short");
            }
            int tag = raf.readInt();
            if (tag == TAG_TTCF) {
                raf.readInt(); // major/minor version
                int numFonts = raf.readInt();
                if (numFonts <= 0 || numFonts > MAX_COLLECTION_FACES) {
                    throw new IOException("Invalid font collection face count: " + numFonts);
                }
                long[] offsets = new long[numFonts];
                for (int i = 0; i < numFonts; i++) {
                    offsets[i] = raf.readInt() & 0xFFFFFFFFL;
                }
                List<Face> faces = new ArrayList<>(numFonts);
                boolean inCollection = numFonts > 1;
                for (int i = 0; i < numFonts; i++) {
                    Face face = readFace(raf, fileLength, offsets[i], i, inCollection, file);
                    if (face != null) faces.add(face);
                }
                if (!faces.isEmpty()) return Collections.unmodifiableList(faces);
            } else {
                Face face = readFace(raf, fileLength, 0L, 0, false, file);
                if (face != null) return List.of(face);
            }
        }
        String fallback = fallbackFamilyName(file);
        return fallback.isEmpty() ? List.of() : List.of(new Face(0, fallback, null, false));
    }

    @Nullable
    private static Face readFace(
            RandomAccessFile raf,
            long fileLength,
            long sfntOffset,
            int faceIndex,
            boolean inCollection,
            File file) throws IOException {
        if (sfntOffset < 0 || sfntOffset + 12 > fileLength) return null;
        raf.seek(sfntOffset + 4);
        int numTables = raf.readUnsignedShort();
        raf.skipBytes(6); // searchRange, entrySelector, rangeShift
        long nameOffset = -1;
        long nameLength = 0;
        for (int i = 0; i < numTables; i++) {
            if (raf.getFilePointer() + 16 > fileLength) break;
            int tableTag = raf.readInt();
            raf.readInt(); // checkSum
            long offset = raf.readInt() & 0xFFFFFFFFL;
            long length = raf.readInt() & 0xFFFFFFFFL;
            if (tableTag == TAG_NAME) {
                nameOffset = offset;
                nameLength = length;
                break;
            }
        }
        if (nameOffset < 0 || nameOffset + 6 > fileLength || nameOffset + nameLength > fileLength) {
            String fallback = fallbackFamilyName(file);
            return fallback.isEmpty() ? null : new Face(faceIndex, fallback, null, inCollection);
        }
        raf.seek(nameOffset);
        raf.readUnsignedShort(); // format
        int count = raf.readUnsignedShort();
        int stringOffset = raf.readUnsignedShort();
        long storageBase = nameOffset + stringOffset;

        String preferredFamily = null;
        String family = null;
        String preferredStyle = null;
        String style = null;
        int preferredFamilyScore = -1;
        int familyScore = -1;
        int preferredStyleScore = -1;
        int styleScore = -1;

        for (int i = 0; i < count; i++) {
            if (raf.getFilePointer() + 12 > fileLength) break;
            int platformId = raf.readUnsignedShort();
            int encodingId = raf.readUnsignedShort();
            int languageId = raf.readUnsignedShort();
            int nameId = raf.readUnsignedShort();
            int strLen = raf.readUnsignedShort();
            int strOff = raf.readUnsignedShort();

            if (nameId != 1 && nameId != 2 && nameId != 16 && nameId != 17) continue;
            if (strLen <= 0 || strLen > 4096) continue;
            long pos = storageBase + strOff;
            if (pos < 0 || pos + strLen > fileLength) continue;

            int score = scoreRecord(platformId, encodingId, languageId);
            if (score < 0) continue;

            long saved = raf.getFilePointer();
            raf.seek(pos);
            byte[] bytes = new byte[strLen];
            raf.readFully(bytes);
            raf.seek(saved);

            String decoded = decodeName(bytes, platformId).trim();
            if (decoded.isEmpty()) continue;

            if (nameId == 16 && score > preferredFamilyScore) {
                preferredFamily = decoded;
                preferredFamilyScore = score;
            } else if (nameId == 1 && score > familyScore) {
                family = decoded;
                familyScore = score;
            } else if (nameId == 17 && score > preferredStyleScore) {
                preferredStyle = decoded;
                preferredStyleScore = score;
            } else if (nameId == 2 && score > styleScore) {
                style = decoded;
                styleScore = score;
            }
        }

        String resolvedFamily = preferredFamily != null ? preferredFamily : family;
        if (resolvedFamily == null || resolvedFamily.isEmpty()) {
            resolvedFamily = fallbackFamilyName(file);
        }
        if (resolvedFamily.isEmpty()) return null;
        String resolvedStyle = preferredStyle != null ? preferredStyle : style;
        return new Face(faceIndex, resolvedFamily, resolvedStyle, inCollection);
    }

    private static int scoreRecord(int platformId, int encodingId, int languageId) {
        if (platformId == 3 && (encodingId == 1 || encodingId == 10)) {
            return languageId == 0x0409 ? 100 : 80;
        }
        if (platformId == 0) {
            return 70;
        }
        if (platformId == 1 && encodingId == 0) {
            return languageId == 0 ? 50 : 40;
        }
        return -1;
    }

    private static String decodeName(byte[] bytes, int platformId) {
        if (platformId == 3 || platformId == 0) {
            return new String(bytes, StandardCharsets.UTF_16BE);
        }
        return new String(bytes, StandardCharsets.ISO_8859_1);
    }

    private static String fallbackFamilyName(File file) {
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        return (dot > 0 ? name.substring(0, dot) : name).trim();
    }
}
