package net.entropy.client.blot;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

public class BlotRenderState extends LivingEntityRenderState {
    public boolean beheaded;
    public boolean tame;
    public float flyingPitch;

    // references to the entity's animation states (read on the render thread, like the original model did)
    public AnimationState idleState = new AnimationState();
    public AnimationState hostileState = new AnimationState();
    public AnimationState holdingState = new AnimationState();
    public AnimationState heldState = new AnimationState();
    public AnimationState throwingState = new AnimationState();
    public AnimationState castSpellState = new AnimationState();
    public AnimationState flyingState = new AnimationState();
    public AnimationState spawnState = new AnimationState();
    public AnimationState attackState = new AnimationState();
    public AnimationState deathState = new AnimationState();
}
