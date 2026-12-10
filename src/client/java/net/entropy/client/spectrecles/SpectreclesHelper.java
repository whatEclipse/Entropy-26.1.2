package net.entropy.client.spectrecles;

import net.entropy.items.SpectreclesItem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class SpectreclesHelper {
    private SpectreclesHelper() {}

    public static boolean isFirstPerson() {
        return Minecraft.getInstance().options.getCameraType().isFirstPerson();
    }

    public static boolean isUsingSpectrecles(LivingEntity entity) {
        return entity != null && entity.isUsingItem() && entity.getUseItem().getItem() instanceof SpectreclesItem;
    }

    public static boolean isUsingLens(LivingEntity entity, Item lens) {
        if (!isUsingSpectrecles(entity)) return false;
        ItemStack stack = entity.getUseItem();
        return SpectreclesItem.isActiveLens(stack, lens);
    }

    public static boolean isPlayerUsingSpectrecles() {
        return isUsingSpectrecles(Minecraft.getInstance().player);
    }

    public static boolean isPlayerUsingLens(Item lens) {
        return isFirstPerson() && isUsingLens(Minecraft.getInstance().player, lens);
    }

    public static Item activeLensItem() {
        var player = Minecraft.getInstance().player;
        if (!isUsingSpectrecles(player)) return null;
        return SpectreclesItem.getActiveLens(player.getUseItem()).map(ItemStack::getItem).orElse(null);
    }
}
