package net.entropy.items;

import net.entropy.registry.EntropyDataComponents;
import net.entropy.sounds.EntropySounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class SpectreclesItem extends Item {
    public SpectreclesItem(Properties properties) {
        super(properties);
    }

    public static SpectreclesLenses data(ItemStack stack) {
        return stack.getOrDefault(EntropyDataComponents.SPECTRECLES_LENSES, SpectreclesLenses.EMPTY);
    }

    public static List<ItemStack> getLenses(ItemStack stack) {
        return data(stack).lenses();
    }

    public static int getSelectedSlot(ItemStack stack) {
        List<ItemStack> lenses = getLenses(stack);
        if (lenses.isEmpty()) return 0;
        return Math.max(0, Math.min(data(stack).selected(), lenses.size() - 1));
    }

    private static void set(ItemStack stack, List<ItemStack> lenses, int selected) {
        if (lenses.isEmpty()) {
            stack.remove(EntropyDataComponents.SPECTRECLES_LENSES);
            stack.remove(DataComponents.CUSTOM_MODEL_DATA);
        } else {
            int sel = Math.max(0, Math.min(selected, lenses.size() - 1));
            stack.set(EntropyDataComponents.SPECTRECLES_LENSES, new SpectreclesLenses(List.copyOf(lenses), sel));
            // the item definition reads the overlay tint from custom_model_data.colors[0]
            int color = lenses.get(sel).getItem() instanceof LensItem lens ? lens.getColor() : -1;
            stack.set(DataComponents.CUSTOM_MODEL_DATA,
                    new CustomModelData(List.of(), List.of(), List.of(), List.of(color)));
        }
    }

    public static Optional<ItemStack> getActiveLens(ItemStack stack) {
        if (!(stack.getItem() instanceof SpectreclesItem)) return Optional.empty();
        List<ItemStack> lenses = getLenses(stack);
        int sel = getSelectedSlot(stack);
        if (lenses.isEmpty() || sel >= lenses.size()) return Optional.empty();
        return Optional.of(lenses.get(sel));
    }

    public static boolean isActiveLens(ItemStack spectrecles, Item lens) {
        return getActiveLens(spectrecles).map(s -> s.is(lens)).orElse(false);
    }

    public static boolean addLens(ItemStack spectrecles, ItemStack lens) {
        if (!(lens.getItem() instanceof LensItem)) return false;
        List<ItemStack> lenses = new ArrayList<>(getLenses(spectrecles));
        if (lenses.size() >= LensItem.getTotalLenses()) return false;
        int oldSelected = getSelectedSlot(spectrecles);
        lenses.add(0, lens.copyWithCount(1));
        lens.setCount(0);
        set(spectrecles, lenses, lenses.size() == 1 ? 0 : oldSelected + 1);
        return true;
    }

    public static Optional<ItemStack> removeLens(ItemStack spectrecles) {
        List<ItemStack> lenses = new ArrayList<>(getLenses(spectrecles));
        if (lenses.isEmpty()) return Optional.empty();
        int sel = getSelectedSlot(spectrecles);
        ItemStack removed = lenses.remove(0);
        set(spectrecles, lenses, sel - 1);
        return Optional.of(removed);
    }

    public static boolean cycle(ServerPlayer player, ItemStack stack) {
        List<ItemStack> lenses = getLenses(stack);
        if (lenses.size() < 2) return false;
        set(stack, new ArrayList<>(lenses), (getSelectedSlot(stack) + 1) % lenses.size());
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                EntropySounds.ITEM_SPECTRECLES_SWAP_LENS, SoundSource.PLAYERS, 0.8F, 1.0F);
        return true;
    }

    public static ItemStack getBasicSpectreclesStack(Item spectreclesItem) {
        ItemStack stack = new ItemStack(spectreclesItem);
        addLens(stack, new ItemStack(net.entropy.registry.EntropyItems.LENS));
        return stack;
    }

    public static ItemStack getAllLensesStack(Item spectreclesItem) {
        ItemStack stack = new ItemStack(spectreclesItem);
        for (Item lens : LensItem.LENSES) addLens(stack, new ItemStack(lens));
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 12000;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.SPYGLASS;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.playSound(EntropySounds.ITEM_SPECTRECLES_USE, 1.0F, 1.0F);
        player.awardStat(Stats.ITEM_USED.get(this));
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        entity.playSound(EntropySounds.ITEM_SPECTRECLES_STOP_USING, 1.0F, 1.0F);
        return false;
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(new SpectreclesTooltipData(getLenses(stack), getSelectedSlot(stack)));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> builder, TooltipFlag flag) {
        getActiveLens(stack).ifPresent(lens -> {
            builder.accept(lens.getHoverName().copy().withStyle(ChatFormatting.GRAY));
            lens.getItem().appendHoverText(lens, context, display, builder, flag);
        });
        super.appendHoverText(stack, context, display, builder, flag);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack self, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) return false;
        ItemStack other = slot.getItem();
        if (other.isEmpty()) {
            Optional<ItemStack> removed = removeLens(self);
            if (removed.isEmpty()) return false;
            playSound(player, EntropySounds.ITEM_SPECTRECLES_REMOVE_LENS);
            ItemStack lens = removed.get();
            ItemStack leftover = slot.safeInsert(lens);
            if (!leftover.isEmpty()) player.drop(leftover, false);
            return true;
        }
        if (other.getItem() instanceof LensItem && getLenses(self).size() < LensItem.getTotalLenses()) {
            ItemStack taken = slot.safeTake(1, 1, player);
            if (taken.isEmpty()) return false;
            addLens(self, taken);
            playSound(player, EntropySounds.ITEM_SPECTRECLES_INSERT_LENS);
            return true;
        }
        return false;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack self, ItemStack other, Slot slot, ClickAction action,
                                            Player player, SlotAccess access) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        if (other.isEmpty()) {
            Optional<ItemStack> removed = removeLens(self);
            if (removed.isEmpty()) return false;
            playSound(player, EntropySounds.ITEM_SPECTRECLES_REMOVE_LENS);
            access.set(removed.get());
            return true;
        }
        if (other.getItem() instanceof LensItem && addLens(self, other)) {
            playSound(player, EntropySounds.ITEM_SPECTRECLES_INSERT_LENS);
            return true;
        }
        return false;
    }

    private static void playSound(Player player, SoundEvent sound) {
        player.playSound(sound, 0.8F, 1.0F);
    }

    @Override
    public void onDestroyed(ItemEntity entity) {
        ItemUtils.onContainerDestroyed(entity, getLenses(entity.getItem()).stream());
    }
}
