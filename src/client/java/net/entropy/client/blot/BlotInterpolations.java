package net.entropy.client.blot;

import net.minecraft.client.animation.AnimationChannel;

public final class BlotInterpolations {
    private static final float HALF_PI = 1.5707964F;

    private interface Fn { float apply(float x); }

    public interface Creator { AnimationChannel.Interpolation configure(float param); }

    private static AnimationChannel.Interpolation easing(Fn fn) {
        return (dest, alpha, keyframes, start, end, scale) -> {
            float t = alpha <= 0.0F ? 0.0F : alpha >= 1.0F ? 1.0F : fn.apply(alpha);
            return AnimationChannel.Interpolations.LINEAR.apply(dest, t, keyframes, start, end, scale);
        };
    }

    private static Fn easeIn(Fn f) { return f; }
    private static Fn easeOut(Fn f) { return x -> 1.0F - f.apply(1.0F - x); }
    private static Fn easeInOut(Fn f) {
        return x -> x < 0.5F ? f.apply(x * 2.0F) * 0.5F : 1.0F - f.apply((1.0F - x) * 2.0F) * 0.5F;
    }

    private static float quadratic(float x) { return x * x; }
    private static float cubic(float x) { return x * x * x; }
    private static float sine(float x) { return 1.0F - (float) Math.cos(x * HALF_PI); }
    private static float circle(float x) { return 1.0F - (float) Math.sqrt(1.0F - x * x); }
    private static float exp(float x) { return (float) Math.pow(2.0, 10.0F * (x - 1.0F)); }
    private static Fn pow(float n) { return x -> (float) Math.pow(x, n); }
    private static Fn step(float n) {
        float steps = Math.max(1.0F, n);
        return x -> (float) (Math.floor(x * steps) / steps);
    }
    private static Fn back(float f) {
        float s = f * 1.70158F;
        return x -> x * x * ((s + 1.0F) * x - s);
    }
    private static Fn elastic(float a) {
        return x -> (float) (1.0 - Math.pow(Math.cos(x * HALF_PI), 3.0) * Math.cos(x * a * Math.PI));
    }
    private static Fn bounce(float a) {
        return x -> {
            double d1 = 7.5625F * x * x;
            double d2 = 30.25F * a * Math.pow(x - 0.54545456F, 2.0) + 1.0 - a;
            double d3 = 121.0F * a * a * Math.pow(x - 0.8181818F, 2.0) + 1.0 - a * a;
            double d4 = 484.0F * a * a * a * Math.pow(x - 0.95454544F, 2.0) + 1.0 - a * a * a;
            return (float) Math.min(Math.min(d1, d2), Math.min(d3, d4));
        };
    }

    public static final AnimationChannel.Interpolation LINEAR = AnimationChannel.Interpolations.LINEAR;
    public static final AnimationChannel.Interpolation SPLINE = AnimationChannel.Interpolations.CATMULLROM;
    public static final Creator STEP = f -> easing(step(f));

    public static final AnimationChannel.Interpolation EASE_IN_SINE = easing(easeIn(BlotInterpolations::sine));
    public static final AnimationChannel.Interpolation EASE_OUT_SINE = easing(easeOut(BlotInterpolations::sine));
    public static final AnimationChannel.Interpolation EASE_IN_OUT_SINE = easing(easeInOut(BlotInterpolations::sine));
    public static final AnimationChannel.Interpolation EASE_IN_QUADRATIC = easing(easeIn(BlotInterpolations::quadratic));
    public static final AnimationChannel.Interpolation EASE_OUT_QUADRATIC = easing(easeOut(BlotInterpolations::quadratic));
    public static final AnimationChannel.Interpolation EASE_IN_OUT_QUADRATIC = easing(easeInOut(BlotInterpolations::quadratic));
    public static final AnimationChannel.Interpolation EASE_IN_CUBIC = easing(easeIn(BlotInterpolations::cubic));
    public static final AnimationChannel.Interpolation EASE_OUT_CUBIC = easing(easeOut(BlotInterpolations::cubic));
    public static final AnimationChannel.Interpolation EASE_IN_OUT_CUBIC = easing(easeInOut(BlotInterpolations::cubic));
    public static final AnimationChannel.Interpolation EASE_IN_QUARTIC = easing(easeIn(pow(4.0F)));
    public static final AnimationChannel.Interpolation EASE_OUT_QUARTIC = easing(easeOut(pow(4.0F)));
    public static final AnimationChannel.Interpolation EASE_IN_OUT_QUARTIC = easing(easeInOut(pow(4.0F)));
    public static final AnimationChannel.Interpolation EASE_IN_QUINTIC = easing(easeIn(pow(5.0F)));
    public static final AnimationChannel.Interpolation EASE_OUT_QUINTIC = easing(easeOut(pow(5.0F)));
    public static final AnimationChannel.Interpolation EASE_IN_OUT_QUINTIC = easing(easeInOut(pow(5.0F)));
    public static final AnimationChannel.Interpolation EASE_IN_EXPO = easing(easeIn(BlotInterpolations::exp));
    public static final AnimationChannel.Interpolation EASE_OUT_EXPO = easing(easeOut(BlotInterpolations::exp));
    public static final AnimationChannel.Interpolation EASE_IN_OUT_EXPO = easing(easeInOut(BlotInterpolations::exp));
    public static final AnimationChannel.Interpolation EASE_IN_CIRCLE = easing(easeIn(BlotInterpolations::circle));
    public static final AnimationChannel.Interpolation EASE_OUT_CIRCLE = easing(easeOut(BlotInterpolations::circle));
    public static final AnimationChannel.Interpolation EASE_IN_OUT_CIRCLE = easing(easeInOut(BlotInterpolations::circle));

    public static final Creator EASE_IN_BACK = f -> easing(back(f));
    public static final Creator EASE_OUT_BACK = f -> easing(back(f));
    public static final Creator EASE_IN_OUT_BACK = f -> easing(back(f));
    public static final Creator EASE_IN_ELASTIC = f -> easing(elastic(f));
    public static final Creator EASE_OUT_ELASTIC = f -> easing(elastic(f));
    public static final Creator EASE_IN_OUT_ELASTIC = f -> easing(elastic(f));
    public static final Creator EASE_IN_BOUNCE = f -> easing(bounce(f));
    public static final Creator EASE_OUT_BOUNCE = f -> easing(bounce(f));
    public static final Creator EASE_IN_OUT_BOUNCE = f -> easing(bounce(f));

    private BlotInterpolations() {}
}