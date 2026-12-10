package net.entropy.util;

import net.entropy.registry.EntropyBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;

import java.util.List;

public final class MansionProcessors {
    private static java.lang.reflect.Field placeSettingsField;
    private static boolean reflectionFailed;
    private static RuleProcessor torchToCandle;

    private MansionProcessors() {}

    public static synchronized RuleProcessor torchToCandle() {
        if (torchToCandle == null) {
            torchToCandle = new RuleProcessor(List.of(new ProcessorRule(
                    new BlockMatchTest(Blocks.TORCH), AlwaysTrueTest.INSTANCE,
                    EntropyBlocks.WARDING_CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true))));
        }
        return torchToCandle;
    }

   public static synchronized void addTo(Object piece) {
        if (reflectionFailed || !(piece instanceof net.minecraft.world.level.levelgen.structure.TemplateStructurePiece)) return;
        try {
            if (placeSettingsField == null) {
                placeSettingsField = net.minecraft.world.level.levelgen.structure.TemplateStructurePiece.class.getDeclaredField("placeSettings");
                placeSettingsField.setAccessible(true);
            }
            var settings = (net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings) placeSettingsField.get(piece);
            if (settings != null) settings.addProcessor(torchToCandle());
        } catch (ReflectiveOperationException | RuntimeException e) {
            reflectionFailed = true;
            net.entropy.Entropy.LOGGER.warn("Could not add the warding candle processor to the woodland mansion: {}", e.toString());
        }
    }
}
