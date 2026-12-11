package net.entropy.registry;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class EntropyBlockExtras {
    private static final EquipmentSlot[] ARMOUR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private static final Map<Block, Integer> LAMP_POWER = new HashMap<>();
    private static final Map<Item, Double> ITEM_MAGNETISM = new HashMap<>();
    private static final Map<Item, Double> ITEM_CONDUCTIVITY = new HashMap<>();

    static {
        ITEM_MAGNETISM.put(Items.IRON_HELMET, 0.25);
        ITEM_MAGNETISM.put(Items.IRON_CHESTPLATE, 0.25);
        ITEM_MAGNETISM.put(Items.IRON_LEGGINGS, 0.25);
        ITEM_MAGNETISM.put(Items.IRON_BOOTS, 0.25);
        ITEM_MAGNETISM.put(Items.IRON_INGOT, 0.25);
        ITEM_MAGNETISM.put(Items.ANVIL, 2.0);
        ITEM_MAGNETISM.put(Items.CHIPPED_ANVIL, 2.0);
        ITEM_MAGNETISM.put(Items.DAMAGED_ANVIL, 2.0);

        ITEM_CONDUCTIVITY.put(Items.IRON_HELMET, 0.25);
        ITEM_CONDUCTIVITY.put(Items.IRON_CHESTPLATE, 0.25);
        ITEM_CONDUCTIVITY.put(Items.IRON_LEGGINGS, 0.25);
        ITEM_CONDUCTIVITY.put(Items.IRON_BOOTS, 0.5);
        ITEM_CONDUCTIVITY.put(Items.LEATHER_HELMET, -0.75);
        ITEM_CONDUCTIVITY.put(Items.LEATHER_CHESTPLATE, -0.75);
        ITEM_CONDUCTIVITY.put(Items.LEATHER_LEGGINGS, -0.75);
        ITEM_CONDUCTIVITY.put(Items.LEATHER_BOOTS, -1.0);
    }

    public static void initialize() {
        Block[] branches = {
                EntropyBlocks.OAK_BRANCH, EntropyBlocks.SPRUCE_BRANCH, EntropyBlocks.BIRCH_BRANCH, EntropyBlocks.JUNGLE_BRANCH,
                EntropyBlocks.ACACIA_BRANCH, EntropyBlocks.DARK_OAK_BRANCH, EntropyBlocks.MANGROVE_BRANCH,
                EntropyBlocks.STRIPPED_OAK_BRANCH, EntropyBlocks.STRIPPED_SPRUCE_BRANCH, EntropyBlocks.STRIPPED_BIRCH_BRANCH,
                EntropyBlocks.STRIPPED_JUNGLE_BRANCH, EntropyBlocks.STRIPPED_ACACIA_BRANCH,
                EntropyBlocks.STRIPPED_DARK_OAK_BRANCH, EntropyBlocks.STRIPPED_MANGROVE_BRANCH};
        for (Block b : branches) {
            FlammableBlockRegistry.getDefaultInstance().add(b, 10, 5);
        }
        FlammableBlockRegistry.getDefaultInstance().add(EntropyBlocks.GIANT_ACORN_BLOCK, 5, 20);

        registerLamps(EntropyBlocks.SELFLIT_REDSTONE_LAMP, EntropyBlocks.DIM_SELFLIT_REDSTONE_LAMP, EntropyBlocks.BRILLIANT_SELFLIT_REDSTONE_LAMP);
    }

    public static void registerLamps(Block selflit, Block dim, Block brilliant) {
        LAMP_POWER.put(Blocks.REDSTONE_LAMP, 2);
        LAMP_POWER.put(selflit, 2);
        LAMP_POWER.put(dim, 1);
        LAMP_POWER.put(brilliant, 3);
    }

    public static int lampPower(Block block) {
        return LAMP_POWER.getOrDefault(block, 0);
    }

    public static double entityMagnetism(EntityType<?> type) {
        if (type == EntityType.IRON_GOLEM) return 5.0;
        if (type == EntityType.COPPER_GOLEM) return 10.0;
        if (type == EntityType.TNT) return 3.0;
        if (type == EntityType.MINECART || type == EntityType.CHEST_MINECART || type == EntityType.FURNACE_MINECART
                || type == EntityType.HOPPER_MINECART || type == EntityType.TNT_MINECART
                || type == EntityType.SPAWNER_MINECART || type == EntityType.COMMAND_BLOCK_MINECART) return 3.0;
        if (type == EntityType.TRIDENT) return 0.0;
        return 1.0;
    }

    public static double entityConductivity(EntityType<?> type) {
        return type == EntityType.PLAYER ? 3.0 : 0.0;
    }

    public static double itemMagnetism(Item item) {
        return ITEM_MAGNETISM.getOrDefault(item, 0.0);
    }

    public static double itemConductivity(Item item) {
        return ITEM_CONDUCTIVITY.getOrDefault(item, 0.0);
    }

    public static double armourMagnetism(LivingEntity entity) {
        double total = 0.0;
        for (EquipmentSlot slot : ARMOUR_SLOTS) total += itemMagnetism(entity.getItemBySlot(slot).getItem());
        return total;
    }

    public static double armourConductivity(LivingEntity entity) {
        double total = 0.0;
        for (EquipmentSlot slot : ARMOUR_SLOTS) total += itemConductivity(entity.getItemBySlot(slot).getItem());
        return total;
    }

    public static Optional<Item> getItemForEntity(Entity entity) {
        if (entity instanceof ItemEntity itemEntity) {
            return Optional.of(itemEntity.getItem().getItem());
        }
        if (entity instanceof FallingBlockEntity falling) {
            return Optional.of(falling.getBlockState().getBlock().asItem());
        }
        ItemStack pick = entity.getPickResult();
        return pick == null || pick.isEmpty() ? Optional.empty() : Optional.of(pick.getItem());
    }

    public static Vec3 randomOrthogonal(Direction dir, RandomSource random) {
        return new Vec3(
                dir.getStepX() == 0 ? random.nextDouble() - 0.5 : 0.0,
                dir.getStepY() == 0 ? random.nextDouble() - 0.5 : 0.0,
                dir.getStepZ() == 0 ? random.nextDouble() - 0.5 : 0.0);
    }
}