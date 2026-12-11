package net.entropy.armor;

import net.entropy.Entropy;
import net.entropy.registry.EntropyTags;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.EnumMap;

public class EntropyArmorMaterials {
    public static final ArmorMaterial ELYSIUM_MATERIAL = new ArmorMaterial(
            33,
            Util.make(new EnumMap<>(ArmorType.class), m -> {
                m.put(ArmorType.BOOTS, 3);
                m.put(ArmorType.LEGGINGS, 6);
                m.put(ArmorType.CHESTPLATE, 8);
                m.put(ArmorType.HELMET, 3);
            }),
            5,
            SoundEvents.ARMOR_EQUIP_IRON,
            2.0F,
            0.0F,
            EntropyTags.REPAIRS_ELYSIUM_ARMOR,
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "entropy")));
}
