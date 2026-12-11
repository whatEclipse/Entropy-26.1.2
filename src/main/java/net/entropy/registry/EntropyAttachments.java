package net.entropy.registry;

import com.mojang.serialization.Codec;
import net.entropy.Entropy;
import net.entropy.attachment.FireType;
import net.entropy.attachment.HeatState;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;

public final class EntropyAttachments {
    public static final AttachmentType<FireType> FIRE_TYPE = AttachmentRegistry.create(
            id("fire_type"), b -> b.initializer(() -> FireType.DEFAULT)
                    .syncWith(net.minecraft.network.codec.ByteBufCodecs.VAR_INT.map(i -> FireType.values()[Math.max(0, Math.min(i, FireType.values().length - 1))], FireType::ordinal),
                            net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate.all()));

    public static final AttachmentType<Integer> BLOT_CONVERSION = AttachmentRegistry.create(
            id("blot_conversion"), b -> b.persistent(Codec.INT).initializer(() -> 0)
                    .syncWith(net.minecraft.network.codec.ByteBufCodecs.VAR_INT, net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate.all()));

    public static final AttachmentType<EntityType<?>> ZOMBIFIED_PIGLIN_ORIGINAL = AttachmentRegistry.create(
            id("zombified_piglin_original"), b -> b.persistent(BuiltInRegistries.ENTITY_TYPE.byNameCodec()));

    public static final AttachmentType<net.entropy.util.SkullIgnition.Data> SKULL_IGNITION = AttachmentRegistry.create(
            id("skull_ignition"), b -> b.persistent(net.entropy.util.SkullIgnition.Data.CODEC));

    public static final AttachmentType<Integer> INKY_TICKS = AttachmentRegistry.create(
            id("inky_ticks"), b -> b.persistent(Codec.INT).initializer(() -> 0)
                    .syncWith(net.minecraft.network.codec.ByteBufCodecs.VAR_INT, net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate.targetOnly()));

    public static final AttachmentType<net.entropy.util.HiddenSignText.Data> HIDDEN_SIGN_TEXT = AttachmentRegistry.create(
            id("hidden_sign_text"), b -> b.persistent(net.entropy.util.HiddenSignText.Data.CODEC)
                    .initializer(() -> net.entropy.util.HiddenSignText.Data.EMPTY)
                    .syncWith(net.entropy.util.HiddenSignText.Data.STREAM_CODEC, net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate.all()));

    public static final AttachmentType<Integer> ARMOUR_CHARGE = AttachmentRegistry.create(
            id("elysium_charge"), b -> b.initializer(() -> 0).syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all()));
    public static final AttachmentType<HeatState> HEAT = AttachmentRegistry.create(
            id("cheirosiphon_heat"), b -> b.initializer(() -> HeatState.IDLE).syncWith(HeatState.STREAM_CODEC, AttachmentSyncPredicate.targetOnly()));


    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath(Entropy.MOD_ID, path); }

    public static void initialize() {}
}
