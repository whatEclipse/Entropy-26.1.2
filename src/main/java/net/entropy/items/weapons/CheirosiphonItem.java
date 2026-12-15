package net.entropy.items.weapons;

import net.entropy.blockentities.GravitatorBlockEntity;
import net.entropy.entity.projectile.CheirosiphonFlameEntity;
import net.entropy.entity.projectile.GhastlyFireballEntity;
import net.entropy.network.AirblastPayload;
import net.entropy.attachment.HeatState;
import net.entropy.registry.*;
import net.entropy.sounds.EntropySounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CheirosiphonItem extends Item {
    public static final int MAX_HEAT = 100;
    public static final int MAX_LEAP_CHARGE = 40;
    private static final int MAX_USE_TICKS = 999_999_990;

    public CheirosiphonItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if ((player.isCreative() || hasFireCharge(player)) && !player.isInWater() && !isOverheated(player)) {
            player.startUsingItem(hand);
            if (!level.isClientSide()) {
                startHeating(player);
                consumeFireCharge(player);
            }
            return InteractionResult.CONSUME;
        }
        return InteractionResult.FAIL;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return MAX_USE_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remainingUseDuration) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        int elapsed = MAX_USE_TICKS - remainingUseDuration;
        if (elapsed > 0 && elapsed % 120 == 0 && user instanceof Player player) {
            serverLevel.playSound(null, user.getX(), user.getY(), user.getZ(), EntropySounds.CHEIROSIPHON_LOOP, SoundSource.PLAYERS, 1.0F, 1.0F);
        }

        if (user instanceof Player player && isOverheated(player)) {
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.0F, 1.0F);
            var key = player.getUsedItemHand() == InteractionHand.MAIN_HAND
                    ? EntropyDamageTypes.CHEIROSIPHON_OVERHEAT_MAIN_HAND : EntropyDamageTypes.CHEIROSIPHON_OVERHEAT;
            player.stopUsingItem();
            player.hurtServer(serverLevel, EntropyDamageTypes.source(serverLevel, key), 1.0F);
            player.igniteForSeconds(6.0F);
            return;
        }

        if (remainingUseDuration % 120 == 0 && user instanceof Player player) {
            if (!player.isCreative() && !hasFireCharge(player) || user.isInWater()) {
                serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.0F, 1.0F);
                player.stopUsingItem();
                return;
            }
            consumeFireCharge(player);
        }

        boolean jet = EntropyEnchantments.level(level.registryAccess(), EntropyEnchantments.JET, stack) > 0;
        CheirosiphonFlameEntity flame = new CheirosiphonFlameEntity(EntropyEntities.CHEIROSIPHON_FLAME, level);
        flame.setOwner(user);
        flame.setConcentrated(jet);
        flame.setPos(user.getX(), user.getEyeY() - 0.1 - flame.getBbHeight() / 2.0, user.getZ());
        flame.shoot(user, jet ? 3.0F : 30.0F, jet ? 2.0F : 1.0F);
        serverLevel.addFreshEntity(flame);
    }

    public void airBlast(ServerLevel level, Player user) {
        Vec3 look = user.getLookAngle();
        for (Entity e : level.getEntities(user, user.getBoundingBox().expandTowards(look.scale(4.0)))) {
            if (e instanceof net.minecraft.world.entity.decoration.HangingEntity) continue;
            e.clearFire();
            if (!(e instanceof net.minecraft.world.entity.item.ItemEntity)) {
                e.hurtServer(level, EntropyDamageTypes.source(level, EntropyDamageTypes.CHEIROSIPHON_BLAST, user), 1.0F);
            }
            GravitatorBlockEntity.pushEntity(look.multiply(3.0, 1.5, 3.0), e);
        }
        user.getCooldowns().addCooldown(user.getMainHandItem(), 20);
        blastFx(level, user.getEyePosition().add(look), look);
    }

    public void handleAirblast(ServerLevel level, Player user, int strength) {
        ItemStack held = user.getMainHandItem();
        if (EntropyEnchantments.level(level.registryAccess(), EntropyEnchantments.GHASTLY, held) > 0) {
            fireGhastlyBlast(level, user);
        } else if (EntropyEnchantments.level(level.registryAccess(), EntropyEnchantments.LEAP, held) > 0) {
            leap(level, user, strength);
        } else {
            airBlast(level, user);
        }
    }

    private void fireGhastlyBlast(ServerLevel level, Player user) {
        Vec3 dir = user.getLookAngle().normalize();
        GhastlyFireballEntity ball = new GhastlyFireballEntity(level, user, dir, 1);
        ball.setPos(user.getX() + dir.x, user.getEyeY() + dir.y, user.getZ() + dir.z);
        ball.accelerationPower = 0.2;
        ball.setDeltaMovement(dir.scale(0.2));
        level.addFreshEntity(ball);

        user.getCooldowns().addCooldown(user.getMainHandItem(), 30);
        level.playSound(null, user.getX(), user.getY(), user.getZ(), EntropySounds.CHEIROSIPHON_GHASTLY_BLAST, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private void leap(ServerLevel level, Player user, int strength) {
        int charge = Math.max(0, Math.min(strength, MAX_LEAP_CHARGE));
        if (charge == 0) return;
        Vec3 look = user.getLookAngle();
        Vec3 direction = look.normalize().scale(charge / 30.0);
        GravitatorBlockEntity.pushEntity(direction.multiply(-5.0, -5.0, -5.0), user);
        user.getCooldowns().addCooldown(user.getMainHandItem(), 5);
        blastFx(level, user.getEyePosition().add(look), look);
    }

    private static void blastFx(ServerLevel level, Vec3 spawn, Vec3 look) {
        level.playSound(null, spawn.x, spawn.y, spawn.z, EntropySounds.CHEIROSIPHON_BLAST, SoundSource.PLAYERS, 1.0F, 1.0F);
        for (int i = 1; i <= 3; i++) {
            Vec3 v = look.scale(0.45 * (i / 3.0));
            level.sendParticles(EntropyParticles.MAGNETIC_PULSE, spawn.x, spawn.y, spawn.z, 0, v.x, v.y, v.z, 1.0);
        }
    }

    private static boolean hasFireCharge(Player player) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).is(Items.FIRE_CHARGE)) return true;
        }
        return false;
    }

    private static void consumeFireCharge(Player player) {
        if (player.isCreative()) return;
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(Items.FIRE_CHARGE)) {
                stack.shrink(1);
                return;
            }
        }
    }

    public static boolean isOverheated(Player player) {
        return player.getAttachedOrElse(EntropyAttachments.HEAT, HeatState.IDLE).overheated();
    }

    private static void startHeating(Player player) {
        HeatState state = player.getAttachedOrElse(EntropyAttachments.HEAT, HeatState.IDLE);
        if (!state.active()) {
            player.setAttached(EntropyAttachments.HEAT, new HeatState(true, 0, false));
        }
    }

    private static InteractionHand handHolding(Player player) {
        if (player.getMainHandItem().is(EntropyItems.CHEIROSIPHON)) return InteractionHand.MAIN_HAND;
        if (player.getOffhandItem().is(EntropyItems.CHEIROSIPHON)) return InteractionHand.OFF_HAND;
        return null;
    }

    private static void tickHeat(ServerPlayer player) {
        HeatState state = player.getAttachedOrElse(EntropyAttachments.HEAT, HeatState.IDLE);
        if (!state.active()) return;

        InteractionHand hand = handHolding(player);
        boolean using = hand != null && hand == player.getUsedItemHand() && player.isUsingItem();
        long time = player.level().getGameTime();

        boolean jet = hand != null
                && EntropyEnchantments.level(player.registryAccess(), EntropyEnchantments.JET, player.getItemInHand(hand)) > 0;

        int heat;
        if (using) {
            heat = state.heat() + (hand == InteractionHand.MAIN_HAND ? (jet ? 2 : 1) : (jet ? 3 : 2));
        } else if (hand == InteractionHand.MAIN_HAND) {
            heat = state.heat() - (jet ? (time % 3L == 0L ? 1 : 0) : (int) (time % 2L));
        } else {
            heat = state.heat() - (time % 3L == 0L ? 0 : 1);
        }

        HeatState next;
        if (heat <= 0 && !using) {
            next = HeatState.IDLE;
        } else {
            next = new HeatState(true, heat, state.overheated() || heat >= MAX_HEAT);
        }
        if (!next.equals(state)) {
            player.setAttached(EntropyAttachments.HEAT, next);
        }
    }

    public static void init() {
        PayloadTypeRegistry.serverboundPlay().register(AirblastPayload.TYPE, AirblastPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(AirblastPayload.TYPE, (payload, context) ->
                context.server().execute(() -> {
                    ServerPlayer player = context.player();
                    ItemStack held = player.getMainHandItem();
                    if (held.is(EntropyItems.CHEIROSIPHON)
                            && !player.getCooldowns().isOnCooldown(held)
                            && !isOverheated(player)) {
                        ((CheirosiphonItem) EntropyItems.CHEIROSIPHON).handleAirblast((ServerLevel) player.level(), player, payload.strength());
                    }
                }));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                tickHeat(player);
            }
        });

        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) ->
                player.getMainHandItem().is(EntropyItems.CHEIROSIPHON) ? InteractionResult.FAIL : InteractionResult.PASS);
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) ->
                player.getMainHandItem().is(EntropyItems.CHEIROSIPHON) ? InteractionResult.FAIL : InteractionResult.PASS);
    }
}
