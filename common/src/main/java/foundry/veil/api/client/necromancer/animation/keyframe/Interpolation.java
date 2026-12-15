package foundry.veil.api.client.necromancer.animation.keyframe;

import foundry.veil.api.client.util.Easing;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;

/**
 * @deprecated Use {@link foundry.veil.api.client.util.Interpolation} instead
 */
@ApiStatus.ScheduledForRemoval(inVersion = "5.0.0")
@Deprecated
public interface Interpolation extends foundry.veil.api.client.util.Interpolation {

    /**
     * @since 4.5.0
     * @deprecated Use {@link Easing#STEP} instead
     */
    @ApiStatus.ScheduledForRemoval(inVersion = "5.0.0")
    @Deprecated
    foundry.veil.api.client.util.Interpolation STEP = Easing.STEP;
    /**
     * @deprecated Use {@link Easing#LINEAR} instead
     */
    @ApiStatus.ScheduledForRemoval(inVersion = "5.0.0")
    @Deprecated
    foundry.veil.api.client.util.Interpolation LINEAR = Easing.LINEAR;
    /**
     * @since 4.5.0
     * @deprecated Use {@link Easing#EASE_IN_QUAD} instead
     */
    @ApiStatus.ScheduledForRemoval(inVersion = "5.0.0")
    @Deprecated
    foundry.veil.api.client.util.Interpolation EASE_IN = Easing.EASE_IN_QUAD;
    /**
     * @since 4.5.0
     * @deprecated Use {@link Easing#EASE_OUT_QUAD} instead
     */
    @ApiStatus.ScheduledForRemoval(inVersion = "5.0.0")
    @Deprecated
    foundry.veil.api.client.util.Interpolation EASE_OUT = Easing.EASE_OUT_QUAD;
    /**
     * @since 4.5.0
     * @deprecated Use {@link Easing#EASE_IN_OUT_QUAD} instead
     */
    @ApiStatus.ScheduledForRemoval(inVersion = "5.0.0")
    @Deprecated
    foundry.veil.api.client.util.Interpolation EASE_IN_OUT = Easing.EASE_IN_OUT_QUAD;

    /**
     * @deprecated Use {@link Easing#STEP} instead
     */
    @ApiStatus.ScheduledForRemoval(inVersion = "5.0.0")
    @Deprecated
    foundry.veil.api.client.util.Interpolation NEAREST_NEIGHBOR = Easing.STEP;

    @Override
    float interpolate(float a, float b, float delta);

    @Override
    Quaternionf interpolate(Quaternionfc a, Quaternionfc b, float delta, Quaternionf result);

    @ApiStatus.ScheduledForRemoval(inVersion = "5.0.0")
    @Deprecated
    interface FloatInterpolator {
        float interpolate(float a, float b, float t);
    }

    @ApiStatus.ScheduledForRemoval(inVersion = "5.0.0")
    @Deprecated
    interface QuaternionInterpolator {
        void interpolate(Quaternionfc a, Quaternionfc b, float t, Quaternionf result);
    }
}
