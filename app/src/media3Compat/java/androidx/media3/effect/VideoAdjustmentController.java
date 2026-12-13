package androidx.media3.effect;

import androidx.annotation.Nullable;
import androidx.media3.common.Effect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class VideoAdjustmentController {

    private static final float EPSILON = 1e-4f;

    private final Consumer<List<Effect>> videoEffectsConsumer;
    @Nullable private VideoAdjustment appliedAdjustment;
    private boolean hasActiveEffects;

    public VideoAdjustmentController(Consumer<List<Effect>> videoEffectsConsumer) {
        this.videoEffectsConsumer = Objects.requireNonNull(videoEffectsConsumer);
    }

    public void setAdjustment(@Nullable VideoAdjustment adjustment, boolean playWhenReady) {
        if (adjustment == null || adjustment.isIdentity()) {
            clear();
            return;
        }
        if (adjustment.equals(appliedAdjustment)) {
            return;
        }
        List<Effect> effects = buildEffects(adjustment);
        appliedAdjustment = adjustment;
        if (effects.isEmpty()) {
            if (hasActiveEffects) {
                hasActiveEffects = false;
                videoEffectsConsumer.accept(Collections.emptyList());
            }
            return;
        }
        hasActiveEffects = true;
        videoEffectsConsumer.accept(effects);
    }

    public void clear() {
        appliedAdjustment = null;
        if (hasActiveEffects) {
            hasActiveEffects = false;
            videoEffectsConsumer.accept(Collections.emptyList());
        }
    }

    private static List<Effect> buildEffects(VideoAdjustment adjustment) {
        List<Effect> effects = new ArrayList<>(4);

        float brightnessDelta = clamp(adjustment.brightness, -1.0f, 1.0f);
        if (Math.abs(brightnessDelta) > EPSILON) {
            effects.add(new Brightness(brightnessDelta));
        }

        float contrastDelta = clamp(adjustment.contrast - 1.0f, -1.0f, 1.0f);
        if (Math.abs(contrastDelta) > EPSILON) {
            effects.add(new Contrast(contrastDelta));
        }

        float hueDelta = adjustment.hue;
        float saturationDelta = clamp((adjustment.saturation - 1.0f) * 100.0f, -100.0f, 100.0f);
        if (Math.abs(hueDelta) > EPSILON || Math.abs(saturationDelta) > EPSILON) {
            effects.add(new HslAdjustment.Builder()
                    .adjustHue(hueDelta)
                    .adjustSaturation(saturationDelta)
                    .build());
        }

        float redScale = Math.max(0.0f, adjustment.redGain);
        float blueScale = Math.max(0.0f, adjustment.blueGain);
        if (Math.abs(redScale - 1.0f) > EPSILON || Math.abs(blueScale - 1.0f) > EPSILON) {
            effects.add(new RgbAdjustment.Builder()
                    .setRedScale(redScale)
                    .setBlueScale(blueScale)
                    .build());
        }

        return effects;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
