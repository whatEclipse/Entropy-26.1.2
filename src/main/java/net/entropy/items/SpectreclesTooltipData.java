package net.entropy.items;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record SpectreclesTooltipData(List<ItemStack> lenses, int selectedSlot) implements TooltipComponent {
}
