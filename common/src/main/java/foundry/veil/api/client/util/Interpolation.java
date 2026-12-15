package foundry.veil.api.client.util;

import org.joml.*;

import java.lang.Math;

// todo: support cubic interpolation w/ derivatives

/**
 * Interpolates between two scalars, vectors, or quaternions.
 *
 * @see Easing
 * @since 4.6.0
 */
public interface Interpolation {

    /**
     * Applies the easing to the specified input.
     *
     * @param x The input percentage from <code>0</code> to <code>1</code>
     * @return A remapped value from <code>0</code> to <code>1</code> that follows this easing
     */
    float ease(float x);

    default float interpolate(float a, float b, float delta) {
        return Math.fma(b - a, this.ease(delta), a);
    }

    default Vector2f interpolate(Vector2fc a, Vector2fc b, float delta, Vector2f result) {
        return a.lerp(b, delta, result);
    }

    default Vector3f interpolate(Vector3fc a, Vector3fc b, float delta, Vector3f result) {
        return a.lerp(b, delta, result);
    }

    default Vector4f interpolate(Vector4fc a, Vector4fc b, float delta, Vector4f result) {
        return a.lerp(b, delta, result);
    }

    default Quaternionf interpolate(Quaternionfc a, Quaternionfc b, float delta, Quaternionf result) {
        return a.slerp(b, this.ease(delta), result);
    }
}
