package net.entropy.blockentities;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import net.entropy.blocks.machine.BeaconPowered;
import net.entropy.blocks.machine.ElectrodeBlock;
import net.entropy.armor.ElysiumArmour;
import net.entropy.registry.EntropyParticles;
import net.entropy.registry.EntropyBlockEntities;
import net.entropy.registry.EntropyBlockExtras;
import net.entropy.registry.EntropyDamageTypes;
import net.entropy.sounds.EntropySounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class ElectrodeBlockEntity extends RandomizableContainerBlockEntity implements BeaconPowered {
    private static final int NUM_SLOTS = 9;

    private NonNullList<ItemStack> stacks = NonNullList.withSize(NUM_SLOTS, ItemStack.EMPTY);
    private final AABB shockAABB;
    private @Nullable UUID ownerUUID;
    private int beaconPower;

    public ElectrodeBlockEntity(BlockPos pos, BlockState state) {
        super(EntropyBlockEntities.ELECTRODE, pos, state);
        this.shockAABB = new AABB(pos).inflate(12.0);
    }

    public void setOwner(UUID uuid) {
        this.ownerUUID = uuid;
        setChanged();
    }

    public boolean canBeUsedBy(Player player) {
        return Objects.equals(player.getUUID(), ownerUUID) || player.canUseGameMasterBlocks();
    }

    @Override
    public int getBeaconPower() {
        return beaconPower;
    }

    @Override
    public void setBeaconPower(int power) {
        this.beaconPower = power;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ElectrodeBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        boolean rodNow = ElectrodeBlock.hasRodInFront(level, pos, state);
        if (rodNow != state.getValue(ElectrodeBlock.HAS_ROD)) {
            state = state.setValue(ElectrodeBlock.HAS_ROD, rodNow);
            level.setBlock(pos, state, 3);
        }
        state = ElysiumMachineBlock.refreshPower(level, pos, state, be);

        int power = state.getValue(ElysiumMachineBlock.ELYSIUM_POWER);
        boolean hasRod = state.getValue(ElectrodeBlock.HAS_ROD);
        int charges = state.getValue(ElectrodeBlock.CHARGES);
        if (power < 1) return;

        if (charges < 4 && level.getGameTime() % (20L * (5 - power)) == 0L) {
            charges++;
            state = state.setValue(ElectrodeBlock.CHARGES, charges);
            level.setBlock(pos, state, 2);
        }

        if (charges > 0 && level.getGameTime() % 10L == 0L) {
            Vec3 centre = Vec3.atCenterOf(pos);
            List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, be.shockAABB, e -> true).stream()
                    .filter(e -> !be.isImmune(e))
                    .filter(e -> e.distanceToSqr(centre) <= (hasRod ? 100 : 36))
                    .filter(e -> level.clip(new ClipContext(e.getEyePosition(), centre, ClipContext.Block.COLLIDER,
                            ClipContext.Fluid.WATER, e)).getBlockPos().equals(pos))
                    .filter(e -> getConductivity(e) >= 0.0)
                    .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(centre) + getConductivity(e)))
                    .limit(hasRod ? 1L : 3L)
                    .toList();
            ServerPlayer owner = be.ownerUUID == null ? null : serverLevel.getServer().getPlayerList().getPlayer(be.ownerUUID);

            for (LivingEntity entity : targets) {
                if (ElysiumArmour.hasElysiumArmour(entity)) {
                    ElysiumArmour.addCharge(entity, hasRod ? 6.0F : 4.0F);
                } else {
                    entity.hurtServer(serverLevel, EntropyDamageTypes.source(level, EntropyDamageTypes.ELECTRODE, owner), hasRod ? 8.0F : 4.0F);
                }
                if (hasRod) {
                    Vec3 knock = centre.subtract(entity.position()).multiply(1.0, 0.0, 1.0).normalize();
                    entity.knockback(1.1, knock.x, knock.z);
                }
                EntropyParticles.arc(serverLevel, centre.add(0.0, hasRod ? 1.0 : 0.5, 0.0), entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0));
            }

            if (!targets.isEmpty()) {
                level.setBlock(pos, state.setValue(ElectrodeBlock.CHARGES, charges - 1), 2);
                EntropySounds.zapSound(serverLevel, centre, 1.0F);
            }
        }
    }

    private boolean isImmune(LivingEntity entity) {
        if (entity.isSpectator() || entity instanceof Player player && player.getAbilities().instabuild) {
            return true;
        }
        if (ElysiumArmour.hasElysiumArmour(entity)) {
            return false;
        }
        String name = entity.getName().getString();
        return Objects.equals(entity.getUUID(), ownerUUID)
                || stacks.stream().anyMatch(s -> !s.isEmpty() && s.getHoverName().getString().equals(name));
    }

    private static double getConductivity(LivingEntity entity) {
        return EntropyBlockExtras.entityConductivity(entity.getType())
                + EntropyBlockExtras.getItemForEntity(entity).map(EntropyBlockExtras::itemConductivity).orElse(0.0)
                + EntropyBlockExtras.armourConductivity(entity);
    }
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (ownerUUID != null) {
            output.store("owner", UUIDUtil.CODEC, ownerUUID);
        }
        if (!this.trySaveLootTable(output)) {
            ContainerHelper.saveAllItems(output, this.stacks);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ownerUUID = input.read("owner", UUIDUtil.CODEC).orElse(null);
        this.stacks = NonNullList.withSize(NUM_SLOTS, ItemStack.EMPTY);
        if (!this.tryLoadLootTable(input)) {
            ContainerHelper.loadAllItems(input, this.stacks);
        }
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return stacks;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.stacks = items;
    }

    @Override
    public int getContainerSize() {
        return NUM_SLOTS;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.entropy.electrode");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ChestMenu(MenuType.GENERIC_9x1, containerId, inventory, this, 1);
    }
}
