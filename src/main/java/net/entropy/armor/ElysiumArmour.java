package net.entropy.armor;

import net.entropy.registry.EntropyParticles;
import net.entropy.registry.*;
import net.entropy.sounds.EntropySounds;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.tags.DamageTypeTags;

public final class ElysiumArmour {
    public static final int MAX_CHARGE = 10;
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private ElysiumArmour() {}

    public static int getCharge(LivingEntity entity) {
        return entity.getAttachedOrElse(EntropyAttachments.ARMOUR_CHARGE, 0);
    }

    public static void setCharge(LivingEntity entity, int charge) {
        int clamped = Math.max(0, charge);
        if (clamped != getCharge(entity)) {
            entity.setAttached(EntropyAttachments.ARMOUR_CHARGE, clamped);
        }
    }

    public static boolean hasElysiumArmour(LivingEntity entity) {
        for (EquipmentSlot slot : SLOTS) {
            if (!entity.getItemBySlot(slot).is(EntropyTags.ELYSIUM_ARMOUR_TAG)) {
                return false;
            }
        }
        return true;
    }

    public static boolean hasMaxCharge(LivingEntity entity) {
        return getCharge(entity) >= MAX_CHARGE;
    }

    public static int vulnerabilityLevel(LivingEntity entity) {
        int charge = getCharge(entity);
        if (charge <= 0) return 0;
        if (charge <= 3) return 1;
        if (charge <= 6) return 2;
        if (charge <= 9) return 3;
        return 4;
    }

    public static void addCharge(LivingEntity entity, float damageAmount) {
        if (entity.getRandom().nextFloat() * 5.0F < damageAmount) {
            setCharge(entity, getCharge(entity) + 1);
        }
    }

    public static boolean shouldDischargeAfterTakingDamage(LivingEntity entity) {
        return hasMaxCharge(entity) && hasElysiumArmour(entity) && entity.getRandom().nextBoolean();
    }

    public static boolean shouldDischargeWhenAttacking(LivingEntity entity) {
        return hasElysiumArmour(entity) && entity.getRandom().nextInt(4) + 1 <= vulnerabilityLevel(entity);
    }

    public static void dischargeHurt(LivingEntity wearer, Entity target) {
        if (!(wearer.level() instanceof ServerLevel level)) return;
        float damage = getCharge(wearer) * 0.75F;
        float nonPiercing = damage * 0.65F;
        float piercing = damage - nonPiercing;
        target.hurtServer(level, EntropyDamageTypes.source(level, EntropyDamageTypes.ELYSIUM_ARMOUR_ZAP, wearer), nonPiercing);
        target.hurtServer(level, EntropyDamageTypes.source(level, EntropyDamageTypes.ELYSIUM_ARMOUR_ZAP_PIERCING, wearer), piercing);
        sendZap(wearer, target.position().add(0.0, target.getBbHeight() / 2.0F, 0.0));
        setCharge(wearer, 0);
    }

    public static void dischargeVuln(LivingEntity wearer, LivingEntity target) {
        int amplifier = vulnerabilityLevel(wearer) - 1;
        if (amplifier < 0) return;
        int length = Math.min(getCharge(wearer), 5) * 20;
        target.addEffect(new MobEffectInstance(EntropyEffects.VULNERABILITY, length, amplifier));
        sendZap(wearer, target.position().add(0.0, target.getBbHeight() / 2.0F, 0.0));
        setCharge(wearer, 0);
    }

    public static void dischargeRandomly(LivingEntity wearer) {
        var random = wearer.getRandom();
        Vec3 target = wearer.position().add((random.nextDouble() - 5.0)*10, (random.nextDouble() - 5.0)*10, (random.nextDouble() - 5.0)*10);
        AABB box = new AABB(target.subtract(0.5, 0.5, 0.5), target.add(0.5, 0.5, 0.5));
        var hit = wearer.level().getEntities(wearer, box).stream().findAny();
        if (hit.isPresent()) {
            dischargeHurt(wearer, hit.get());
        } else {
            sendZap(wearer, target);
        }
        setCharge(wearer, 0);
    }

    public static void sendZap(LivingEntity wearer, Vec3 target) {
        if (wearer.level() instanceof ServerLevel level) {
            EntropyParticles.arc(level, wearer.position().add(0.0, wearer.getBbHeight() * 0.5, 0.0), target);
            EntropySounds.zapSound(level, wearer.position(), 1.0F);
        }
    }

    public static boolean isAffectedByVulnerability(DamageSource source) {
        return !source.is(DamageTypes.MAGIC)
                && !source.is(DamageTypeTags.IS_FIRE)
                && !source.is(DamageTypeTags.IS_FREEZING)
                && !source.is(DamageTypes.WITHER);
    }

    private static boolean isTrident(DamageSource source) {
        Entity direct = source.getDirectEntity();
        return direct != null && (direct.getType() == EntityType.TRIDENT || direct.getType() == EntropyEntities.THROWN_ATLAN_TRIDENT);
    }

    public static void init() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (!level.isClientSide() && entity instanceof LivingEntity living && shouldDischargeWhenAttacking(player)) {
                dischargeVuln(player, living);
            }
            return InteractionResult.PASS;
        });

        ServerLivingEntityEvents.AFTER_DAMAGE.register((victim, source, baseDamage, damageTaken, blocked) -> {
            if (!hasElysiumArmour(victim)) return;
            if (isTrident(source)) {
                if (hasMaxCharge(victim)) {
                    dischargeRandomly(victim);
                } else {
                    setCharge(victim, getCharge(victim) - 1);
                }
            } else {
                addCharge(victim, damageTaken);
                if (source.getEntity() != null && shouldDischargeAfterTakingDamage(victim)) {
                    dischargeHurt(victim, source.getEntity());
                }
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 10 != 0) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                int charge = getCharge(player);
                if (charge <= 0 || !hasElysiumArmour(player)) continue;
                ServerLevel level = (ServerLevel) player.level();
                int sparks = (int) (charge * player.getRandom().nextFloat());
                for (int i = 0; i < Math.min(sparks, 8); i++) {
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            player.getRandomX(0.5), player.getY() + player.getBbHeight() * player.getRandom().nextDouble() * 0.8,
                            player.getRandomZ(0.5), 1, 0.0, 0.0, 0.0, 0.0);
                }
            }
        });
    }
}
