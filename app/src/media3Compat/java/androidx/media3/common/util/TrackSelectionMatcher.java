package androidx.media3.common.util;

import androidx.annotation.Nullable;
import androidx.media3.common.C;
import androidx.media3.common.Format;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.common.Tracks;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

public final class TrackSelectionMatcher {

    private TrackSelectionMatcher() {
    }

    @Nullable
    public static TrackSelectionOverride find(
            @Nullable Tracks tracks,
            @C.TrackType int trackType,
            int ordinal,
            @Nullable String label,
            @Nullable String language,
            @Nullable String mimeType,
            @Nullable Predicate<Format> exactMatcher) {
        if (tracks == null || tracks.isEmpty()) return null;

        List<Candidate> candidates = new ArrayList<>();
        int currentOrdinal = 0;
        for (Tracks.Group group : tracks.getGroups()) {
            if (group.getType() != trackType) continue;
            for (int i = 0; i < group.length; i++) {
                candidates.add(new Candidate(
                        group,
                        i,
                        currentOrdinal++,
                        group.getTrackFormat(i),
                        group.isTrackSupported(i)));
            }
        }
        if (candidates.isEmpty()) return null;

        // Pass 1: exact format signature match (preferring matching ordinal and supported track).
        if (exactMatcher != null) {
            Candidate exactBest = null;
            for (Candidate candidate : candidates) {
                if (!exactMatcher.test(candidate.format)) continue;
                if (exactBest == null || isBetterExactMatch(candidate, exactBest, ordinal)) {
                    exactBest = candidate;
                }
            }
            if (exactBest != null) {
                return exactBest.toOverride();
            }
        }

        // Pass 2: metadata match (label / language / mimeType + ordinal tie-breaker).
        String normLabel = normalize(label);
        String normLanguage = normalizeLanguage(language);
        String normMimeType = normalize(mimeType);
        boolean hasIdentityMetadata = normLabel != null || normLanguage != null;

        if (hasIdentityMetadata || normMimeType != null) {
            Candidate best = null;
            int bestScore = 0;
            for (Candidate candidate : candidates) {
                int score = scoreMetadata(candidate, ordinal, normLabel, normLanguage, normMimeType, hasIdentityMetadata);
                if (score <= 0) continue;
                if (best == null
                        || score > bestScore
                        || (score == bestScore && isBetterTieBreak(candidate, best, ordinal))) {
                    best = candidate;
                    bestScore = score;
                }
            }
            if (best != null) {
                return best.toOverride();
            }
        }

        // Pass 3: ordinal-only fallback when no metadata was stored.
        if (!hasIdentityMetadata && normMimeType == null && ordinal >= 0 && ordinal < candidates.size()) {
            return candidates.get(ordinal).toOverride();
        }
        return null;
    }

    private static boolean isBetterExactMatch(Candidate candidate, Candidate current, int targetOrdinal) {
        if (targetOrdinal >= 0) {
            int candDist = Math.abs(candidate.ordinal - targetOrdinal);
            int currDist = Math.abs(current.ordinal - targetOrdinal);
            if (candDist != currDist) return candDist < currDist;
        }
        if (candidate.supported != current.supported) return candidate.supported;
        return candidate.ordinal < current.ordinal;
    }

    private static boolean isBetterTieBreak(Candidate candidate, Candidate current, int targetOrdinal) {
        if (candidate.supported != current.supported) return candidate.supported;
        if (targetOrdinal >= 0) {
            int candDist = Math.abs(candidate.ordinal - targetOrdinal);
            int currDist = Math.abs(current.ordinal - targetOrdinal);
            if (candDist != currDist) return candDist < currDist;
        }
        return candidate.ordinal < current.ordinal;
    }

    private static int scoreMetadata(
            Candidate candidate,
            int targetOrdinal,
            @Nullable String targetLabel,
            @Nullable String targetLanguage,
            @Nullable String targetMimeType,
            boolean hasIdentityMetadata) {
        int score = 0;
        boolean matchedIdentity = false;
        boolean matchedMime = false;

        String candLabel = normalize(candidate.format.label);
        String candLanguage = normalizeLanguage(candidate.format.language);
        String candMimeType = normalize(candidate.format.sampleMimeType);

        if (targetLabel != null) {
            if (targetLabel.equals(candLabel)) {
                score += 6;
                matchedIdentity = true;
            } else if (candLabel != null) {
                score -= 2;
            }
        }

        if (targetLanguage != null) {
            if (targetLanguage.equals(candLanguage)) {
                score += 4;
                matchedIdentity = true;
            } else if (candLanguage != null && primarySubtag(targetLanguage).equals(primarySubtag(candLanguage))) {
                score += 2;
                matchedIdentity = true;
            } else if (candLanguage != null) {
                score -= 2;
            }
        }

        if (targetMimeType != null && targetMimeType.equals(candMimeType)) {
            score += 2;
            matchedMime = true;
        }

        boolean ordinalMatched = targetOrdinal >= 0 && candidate.ordinal == targetOrdinal;
        if (ordinalMatched) {
            score += 1;
        }

        if (hasIdentityMetadata) {
            return matchedIdentity ? score : 0;
        }
        return (matchedMime && ordinalMatched) ? score : 0;
    }

    @Nullable
    private static String normalize(@Nullable String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed.toLowerCase(Locale.ROOT);
    }

    @Nullable
    private static String normalizeLanguage(@Nullable String value) {
        String norm = normalize(value);
        if (norm == null || "und".equals(norm)) return null;
        return norm.replace('_', '-');
    }

    private static String primarySubtag(String language) {
        int dash = language.indexOf('-');
        return dash > 0 ? language.substring(0, dash) : language;
    }

    private record Candidate(
            Tracks.Group group,
            int trackIndex,
            int ordinal,
            Format format,
            boolean supported) {

        TrackSelectionOverride toOverride() {
            return new TrackSelectionOverride(group.getMediaTrackGroup(), trackIndex);
        }
    }
}
