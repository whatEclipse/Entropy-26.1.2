package net.entropy.items;

import net.entropy.registry.EntropyBlocks;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;

/** Places a moth source block and hands the empty glass bottle back. */
public class MothBottleItem extends BlockItem {
    public MothBottleItem(Properties properties) {
        super(EntropyBlocks.MOTH_SOURCE, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        Player player = context.getPlayer();
        InteractionResult result = super.place(context);
        if (result.consumesAction() && player != null && !player.getAbilities().instabuild) {
            ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
            if (!player.getInventory().add(bottle)) {
                player.drop(bottle, false);
            }
        }
        return result;
    }
}
