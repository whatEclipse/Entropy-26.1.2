package net.entropy.items;

import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Lens for the spectrecles: has a colour (used by the overlay) and an optional gray description tooltip. */
public class LensItem extends Item {
    public static final List<Item> LENSES = new ArrayList<>();

    private final int color;
    private final boolean description;

    public LensItem(Properties properties, int color, boolean description) {
        super(properties);
        this.color = color;
        this.description = description;
        LENSES.add(this);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> builder, TooltipFlag flag) {
        if (description) {
            builder.accept(Component.translatable(getDescriptionId() + ".description").withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(stack, context, display, builder, flag);
    }

    public int getColor() {
        return color;
    }

    public static int getTotalLenses() {
        return LENSES.size();
    }
}
