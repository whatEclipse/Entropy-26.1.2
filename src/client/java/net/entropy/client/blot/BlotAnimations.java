package net.entropy.client.blot;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/** Befoul's blot keyframe animations, converted from the original bytecode. */
public final class BlotAnimations {
    private static final AnimationChannel.Interpolation LINEAR = AnimationChannel.Interpolations.LINEAR;

    public static final AnimationDefinition BLOT_IDLE = AnimationDefinition.Builder.withLength(2.56F)
            .looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(1.28F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(2.56F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(1.28F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(2.56F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("left_ear", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(1.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.5F), BlotInterpolations.EASE_IN_SINE),
                    new Keyframe(2.56F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_BOUNCE.configure(1.0F))))
            .addAnimation("right_ear", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(1.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.5F), BlotInterpolations.EASE_IN_SINE),
                    new Keyframe(2.56F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_BOUNCE.configure(1.0F))))
            .addAnimation("left_eye", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR),
                    new Keyframe(1.04F, KeyframeAnimations.scaleVec(1.0, 0.8, 1.0), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(2.32F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("right_eye", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR),
                    new Keyframe(1.04F, KeyframeAnimations.scaleVec(1.0, 0.8, 1.0), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(2.32F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(1.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.5F), BlotInterpolations.EASE_IN_SINE),
                    new Keyframe(2.56F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(1.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.5F), BlotInterpolations.EASE_IN_SINE),
                    new Keyframe(2.56F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .build();

    public static final AnimationDefinition BLOT_WALKING = AnimationDefinition.Builder.withLength(1.28F)
            .looping()
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.32F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), BlotInterpolations.EASE_OUT_SINE),
                    new Keyframe(0.64F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_QUINTIC),
                    new Keyframe(0.96F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), BlotInterpolations.EASE_OUT_SINE),
                    new Keyframe(1.28F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_QUINTIC)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.5F), LINEAR),
                    new Keyframe(0.32F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.5F), BlotInterpolations.EASE_OUT_SINE),
                    new Keyframe(0.96F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(1.28F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.5F), BlotInterpolations.EASE_IN_SINE)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-22.5F, -10.0F, 0.0F), LINEAR),
                    new Keyframe(0.64F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(1.28F, KeyframeAnimations.degreeVec(-22.5F, -10.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(0.64F, KeyframeAnimations.degreeVec(-22.5F, 10.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(1.28F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.25F, 0.0F), LINEAR),
                    new Keyframe(0.32F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.64F, KeyframeAnimations.posVec(0.0F, 0.25F, 0.0F), LINEAR),
                    new Keyframe(0.96F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(1.28F, KeyframeAnimations.posVec(0.0F, 0.25F, 0.0F), LINEAR)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.32F, KeyframeAnimations.posVec(0.0F, -0.25F, 0.0F), BlotInterpolations.EASE_OUT_SINE),
                    new Keyframe(0.64F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(0.96F, KeyframeAnimations.posVec(0.0F, -0.25F, 0.0F), BlotInterpolations.EASE_OUT_SINE),
                    new Keyframe(1.28F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.24F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.5F), BlotInterpolations.EASE_OUT_SINE),
                    new Keyframe(0.84F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.5F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(1.28F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_SINE)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(22.5F, 0.0F, -10.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(0.52F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(1.28F, KeyframeAnimations.degreeVec(22.5F, 0.0F, -10.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.72F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 10.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(1.28F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .build();

    public static final AnimationDefinition BLOT_HOSTILE = AnimationDefinition.Builder.withLength(0.1F)
            .looping()
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-90.0F, 0.0F, 0.0F), LINEAR)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-90.0F, 0.0F, 0.0F), LINEAR)))
            .build();

    public static final AnimationDefinition BLOT_HOLDING = AnimationDefinition.Builder.withLength(0.1F)
            .looping()
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -1.5F, -0.5F), LINEAR)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(25.0F, 0.0F, 0.0F), LINEAR)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(-0.5F, 1.0F, 0.0F), LINEAR)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-205.0F, 0.0F, -5.0F), LINEAR)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.5F, 1.0F, 0.0F), LINEAR)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-205.0F, 0.0F, 5.0F), LINEAR)))
            .build();

    public static final AnimationDefinition BLOT_HELD = AnimationDefinition.Builder.withLength(1.28F)
            .looping()
            .addAnimation("root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 12.0F), LINEAR)))
            .addAnimation("root", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(90.0F, 0.0F, 0.0F), LINEAR)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-65.0F, 0.0F, 0.0F), LINEAR)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.64F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(1.28F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(0.64F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(1.28F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .build();

    public static final AnimationDefinition BLOT_THROWING = AnimationDefinition.Builder.withLength(0.8F)
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(-0.5F, 1.0F, 0.0F), LINEAR),
                    new Keyframe(0.48F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(1.0F))))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-205.0F, 0.0F, -5.0F), LINEAR),
                    new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(1.0F))))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.5F, 1.0F, 0.0F), LINEAR),
                    new Keyframe(0.48F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(1.0F))))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-205.0F, 0.0F, 5.0F), LINEAR),
                    new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(1.0F))))
            .build();

    public static final AnimationDefinition BLOT_CAST_SPELL = AnimationDefinition.Builder.withLength(0.72F)
            .looping()
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, -135.0F), LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.degreeVec(20.0F, 0.0F, -135.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(0.72F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, -135.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 135.0F), LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.degreeVec(20.0F, 0.0F, 135.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(0.72F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 135.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .build();

    public static final AnimationDefinition BLOT_ATTACK = AnimationDefinition.Builder.withLength(0.44F)
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.04F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.2F, KeyframeAnimations.degreeVec(20.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(1.0F))))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.32F, KeyframeAnimations.degreeVec(-12.5F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_SINE),
                    new Keyframe(0.44F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(2.0F))))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-90.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.04F, KeyframeAnimations.degreeVec(-90.0F, -50.0F, -20.0F), LINEAR),
                    new Keyframe(0.16F, KeyframeAnimations.degreeVec(-90.0F, 40.0F, 0.0F), LINEAR),
                    new Keyframe(0.4F, KeyframeAnimations.degreeVec(-90.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(1.0F))))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-90.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.04F, KeyframeAnimations.degreeVec(-90.0F, 50.0F, 20.0F), LINEAR),
                    new Keyframe(0.16F, KeyframeAnimations.degreeVec(-90.0F, -40.0F, 0.0F), LINEAR),
                    new Keyframe(0.4F, KeyframeAnimations.degreeVec(-90.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(1.0F))))
            .build();

    public static final AnimationDefinition BLOT_DEATH = AnimationDefinition.Builder.withLength(1.4F)
            .addAnimation("root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), LINEAR)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.4F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_SINE)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.scaleVec(1.05, 1.05, 1.05), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.4F, KeyframeAnimations.scaleVec(1.05, 1.05, 1.05), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F))))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.16F, KeyframeAnimations.degreeVec(-7.5F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_SINE)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.scaleVec(1.1, 1.1, 1.1), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.4F, KeyframeAnimations.scaleVec(1.1, 1.1, 1.1), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F))))
            .addAnimation("left_eye", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.scaleVec(1.1, 1.1, 1.1), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.4F, KeyframeAnimations.scaleVec(1.3, 1.3, 1.3), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F))))
            .addAnimation("right_eye", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.scaleVec(1.1, 1.1, 1.1), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.4F, KeyframeAnimations.scaleVec(1.3, 1.3, 1.3), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F))))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.24F, KeyframeAnimations.degreeVec(12.5F, 0.0F, -22.5F), BlotInterpolations.EASE_OUT_CIRCLE)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR),
                    new Keyframe(0.68F, KeyframeAnimations.scaleVec(1.1, 1.1, 1.1), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.4F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F))))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.24F, KeyframeAnimations.degreeVec(12.5F, 0.0F, 22.5F), BlotInterpolations.EASE_OUT_CIRCLE)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.scaleVec(1.1, 1.1, 1.1), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.4F, KeyframeAnimations.scaleVec(1.1, 1.1, 1.1), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F))))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.scaleVec(1.1, 1.1, 1.1), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.4F, KeyframeAnimations.scaleVec(1.1, 1.1, 1.1), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F))))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR),
                    new Keyframe(0.64F, KeyframeAnimations.scaleVec(1.1, 1.1, 1.1), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F)),
                    new Keyframe(1.4F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), BlotInterpolations.EASE_IN_OUT_ELASTIC.configure(3.0F))))
            .build();

    public static final AnimationDefinition BLOT_FLYING = AnimationDefinition.Builder.withLength(0.56F)
            .looping()
            .addAnimation("root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 12.0F), LINEAR)))
            .addAnimation("root", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(90.0F, 0.0F, 0.0F), LINEAR)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-67.5F, 0.0F, 0.0F), LINEAR)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(0.28F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(0.56F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.28F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(0.56F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("left_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.28F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(0.56F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .addAnimation("right_leg", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(0.28F, KeyframeAnimations.degreeVec(-22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE),
                    new Keyframe(0.56F, KeyframeAnimations.degreeVec(22.5F, 0.0F, 0.0F), BlotInterpolations.EASE_IN_OUT_SINE)))
            .build();

    public static final AnimationDefinition BLOT_SPAWN = AnimationDefinition.Builder.withLength(0.68F)
            .addAnimation("root", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -16.0F, 0.0F), LINEAR),
                    new Keyframe(0.52F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_CIRCLE)))
            .addAnimation("body", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.32F, KeyframeAnimations.posVec(0.0F, -2.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(1.0F)),
                    new Keyframe(0.52F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(2.0F))))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.POSITION,
                    new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.4F, KeyframeAnimations.posVec(0.0F, -2.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(1.0F)),
                    new Keyframe(0.6F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(1.0F))))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.degreeVec(-42.5F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR)))
            .addAnimation("head", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR),
                    new Keyframe(0.28F, KeyframeAnimations.scaleVec(1.0, 0.9, 1.0), LINEAR),
                    new Keyframe(0.6F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), BlotInterpolations.EASE_IN_ELASTIC.configure(3.0F))))
            .addAnimation("left_ear", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 45.0F), BlotInterpolations.EASE_OUT_SINE),
                    new Keyframe(0.64F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(2.0F))))
            .addAnimation("right_ear", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -45.0F), BlotInterpolations.EASE_OUT_SINE),
                    new Keyframe(0.64F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), BlotInterpolations.EASE_OUT_BACK.configure(2.0F))))
            .addAnimation("left_eye", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.scaleVec(1.0, 0.6, 1.0), LINEAR),
                    new Keyframe(0.56F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR)))
            .addAnimation("right_eye", new AnimationChannel(AnimationChannel.Targets.SCALE,
                    new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.scaleVec(1.0, 0.6, 1.0), LINEAR),
                    new Keyframe(0.56F, KeyframeAnimations.scaleVec(1.0, 1.0, 1.0), LINEAR)))
            .addAnimation("left_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -12.5F), LINEAR),
                    new Keyframe(0.56F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR)))
            .addAnimation("right_arm", new AnimationChannel(AnimationChannel.Targets.ROTATION,
                    new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR),
                    new Keyframe(0.36F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 12.5F), LINEAR),
                    new Keyframe(0.56F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), LINEAR)))
            .build();
}
