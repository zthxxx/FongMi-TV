package androidx.media3.common;

import androidx.annotation.IntDef;
import androidx.annotation.Nullable;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Objects;

public final class DiscMenuState {

    public static final int AVAILABILITY_UNAVAILABLE = 0;
    public static final int AVAILABILITY_AVAILABLE = 1;

    public static final int PHASE_IDLE = 0;
    public static final int PHASE_OPENING = 1;
    public static final int PHASE_ACTIVE = 2;

    @Documented
    @Retention(RetentionPolicy.SOURCE)
    @Target(ElementType.TYPE_USE)
    @IntDef({AVAILABILITY_UNAVAILABLE, AVAILABILITY_AVAILABLE})
    public @interface Availability {}

    @Documented
    @Retention(RetentionPolicy.SOURCE)
    @Target(ElementType.TYPE_USE)
    @IntDef({PHASE_IDLE, PHASE_OPENING, PHASE_ACTIVE})
    public @interface Phase {}

    public static final DiscMenuState EMPTY =
            new DiscMenuState(AVAILABILITY_UNAVAILABLE, PHASE_IDLE, false);

    public final @Availability int availability;
    public final @Phase int phase;
    public final boolean navigationPlaybackOngoing;

    public DiscMenuState(
            @Availability int availability,
            @Phase int phase,
            boolean navigationPlaybackOngoing) {
        this.availability = availability;
        this.phase = phase;
        this.navigationPlaybackOngoing = navigationPlaybackOngoing;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof DiscMenuState that)) return false;
        return availability == that.availability
                && phase == that.phase
                && navigationPlaybackOngoing == that.navigationPlaybackOngoing;
    }

    @Override
    public int hashCode() {
        return Objects.hash(availability, phase, navigationPlaybackOngoing);
    }

    @Override
    public String toString() {
        return "DiscMenuState{availability=" + availability
                + ", phase=" + phase
                + ", navigationPlaybackOngoing=" + navigationPlaybackOngoing + '}';
    }
}
