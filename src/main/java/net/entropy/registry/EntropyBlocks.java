package net.entropy.registry;

import java.util.function.Function;
import net.entropy.Entropy;
import net.entropy.blocks.CastIronCrateBlock;
import net.entropy.blocks.RatMaidPlushieBlock;
import net.entropy.blocks.AquariumGlassBlock;
import net.entropy.blocks.BranchBlock;
import net.entropy.blocks.BrazierBlock;
import net.entropy.blocks.ChocolateBlock;
import net.entropy.blocks.EquivalenceDetectorBlock;
import net.entropy.blocks.GiantAcornBlock;
import net.entropy.blocks.IronScaffoldingBlock;
import net.entropy.blocks.LayerBlock;
import net.entropy.blocks.SoulBrazierBlock;
import net.entropy.blocks.SteelBarBlock;
import net.entropy.blocks.StickshiftBlock;
import net.entropy.blocks.machine.ElectrodeBlock;
import net.entropy.blocks.machine.GravitatorBlock;
import net.entropy.blocks.mug.MugBlock;
import net.entropy.blocks.mug.HoneyMugBlock;
import net.entropy.blocks.mug.LavaMugBlock;
import net.entropy.blocks.mug.MilkMugBlock;
import net.entropy.blocks.mug.PotionMugBlock;
import net.entropy.blocks.mug.PowderSnowMugBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.entropy.blocks.AttachedLumenStemBlock;
import net.entropy.blocks.EntropyCandleBlock;
import net.entropy.blocks.EntropyFireBlock;
import net.entropy.blocks.BookStackBlock;
import net.entropy.blocks.CushionBlock;
import net.entropy.blocks.LumenBlock;
import net.entropy.blocks.LumenLightBlock;
import net.entropy.blocks.LumenStemBlock;
import net.entropy.blocks.LumenStemPlantBlock;
import net.entropy.blocks.MothSourceBlock;
import net.entropy.blocks.PeeledLumenBlock;
import net.entropy.sounds.EntropySounds;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import java.util.EnumMap;
import java.util.Map;
import net.entropy.blocks.CofferBlock;
import net.entropy.blocks.EntropySkullTypes;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.gameevent.GameEvent;
import net.entropy.blocks.InkBlock;

public class EntropyBlocks {

    public static final Block AMETHYST_BRICKS = registerBlock("amethyst_bricks",
            Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(4.0F, 6.0F)
                    .sound(SoundType.AMETHYST));

    public static final Block AMETHYST_BRICK_STAIRS = registerBlock("amethyst_brick_stairs",
            properties -> new StairBlock(AMETHYST_BRICKS.defaultBlockState(), properties) {},
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(4.0F, 6.0F)
                    .sound(SoundType.AMETHYST));

    public static final Block AMETHYST_BRICK_SLAB = registerBlock("amethyst_brick_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(4.0F, 6.0F)
                    .sound(SoundType.AMETHYST));

    public static final Block AMETHYST_BRICK_WALL = registerBlock("amethyst_brick_wall",
            WallBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(4.0F, 6.0F)
                    .sound(SoundType.AMETHYST));

    public static final Block AMETHYST_PILLAR = registerBlock("amethyst_pillar",
            RotatedPillarBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(4.0F, 6.0F)
                    .sound(SoundType.AMETHYST)
                    .pushReaction(PushReaction.NORMAL));

    public static final Block CHISELED_AMETHYST = registerBlock("chiseled_amethyst",
            Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(4.0F, 6.0F)
                    .sound(SoundType.AMETHYST));

    public static final Block CAST_IRON_SHEET = registerBlock("cast_iron_sheet",
            Block::new,
            castIron());

    public static final Block CAST_IRON_SHEET_STAIRS = registerBlock("cast_iron_sheet_stairs",
            properties -> new StairBlock(CAST_IRON_SHEET.defaultBlockState(), properties) {},
            castIron());

    public static final Block CAST_IRON_SHEET_SLAB = registerBlock("cast_iron_sheet_slab",
            SlabBlock::new,
            castIron());

    public static final Block CAST_IRON_SHEET_WALL = registerBlock("cast_iron_sheet_wall",
            WallBlock::new,
            castIron());

    public static final Block CAST_IRON_HULL = registerBlock("cast_iron_hull",
            RotatedPillarBlock::new,
            castIron());

    public static final Block CAST_IRON_SUPPORT_BEAM = registerBlock("cast_iron_support_beam",
            Block::new,
            castIron().noOcclusion());

    public static final Block CAST_IRON_CRATE = registerBlock("cast_iron_crate",
            CastIronCrateBlock::new,
            castIron());

    public static final Block CAST_IRON_GRATE = registerBlock("cast_iron_grate",
            properties -> new TrapDoorBlock(BlockSetType.COPPER, properties) {},
            castIron().noOcclusion());

    public static final Block CAST_IRON_GRATE_STAIRS = registerBlock("cast_iron_grate_stairs",
            properties -> new StairBlock(CAST_IRON_SHEET.defaultBlockState(), properties) {},
            castIron().noOcclusion());

    public static final Block CAST_IRON_DOOR = registerBlock("cast_iron_door",
            properties -> new DoorBlock(BlockSetType.COPPER, properties) {},
            castIron().noOcclusion().pushReaction(PushReaction.DESTROY));

    public static final Block CAST_IRON_PORTHOLE_DOOR = registerBlock("cast_iron_porthole_door",
            properties -> new DoorBlock(BlockSetType.COPPER, properties) {},
            castIron().noOcclusion().pushReaction(PushReaction.DESTROY));

    public static final Block CAST_IRON_LANTERN = registerBlock("cast_iron_lantern",
            LanternBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .forceSolidOn()
                    .requiresCorrectToolForDrops()
                    .strength(3.5F)
                    .sound(SoundType.COPPER)
                    .lightLevel(state -> 15)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY));

    public static final Block VERDIGRIS_HULL = registerBlock("verdigris_hull",
            Block::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WARPED_STEM)
                    .requiresCorrectToolForDrops()
                    .strength(4.0F, 6.0F)
                    .sound(SoundType.COPPER));

    public static final Block RAT_MAID_PLUSHIE = registerBlock("rat_maid_plushie",
            RatMaidPlushieBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(0.8F)
                    .sound(SoundType.WOOL)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY));

    public static final Block ELYSIUM_BLOCK = registerBlock("elysium_block", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).requiresCorrectToolForDrops()
                    .strength(28.0F, 1200.0F).sound(EntropySounds.ELYSIUM));

    public static final Block DIM_SELFLIT_REDSTONE_LAMP = registerBlock("dim_selflit_redstone_lamp", Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_LAMP).lightLevel(s -> 5));
    public static final Block SELFLIT_REDSTONE_LAMP = registerBlock("selflit_redstone_lamp", Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_LAMP).lightLevel(s -> 13));
    public static final Block BRILLIANT_SELFLIT_REDSTONE_LAMP = registerBlock("brilliant_selflit_redstone_lamp", Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_LAMP).lightLevel(s -> 15));

    public static final Block GRAVITATOR = registerBlock("gravitator", p -> new GravitatorBlock(p, false), machineProperties());
    public static final Block REPULSOR = registerBlock("repulsor", p -> new GravitatorBlock(p, true), machineProperties());
    public static final Block ELECTRODE = registerBlock("electrode", ElectrodeBlock::new, machineProperties());

    public static final Block MOSS_LAYER = registerBlock("moss_layer",
            LayerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).sound(SoundType.MOSS_CARPET).noCollision().instabreak().replaceable().pushReaction(PushReaction.DESTROY));

    public static final Block SNOW_LAYER = registerBlock("snow_layer",
            LayerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).sound(SoundType.POWDER_SNOW).noCollision().instabreak().replaceable().pushReaction(PushReaction.DESTROY));

    public static final Block STICKSHIFT = registerBlock("stickshift",
            StickshiftBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.LEVER));

    public static final Block GIANT_ACORN_BLOCK = registerBlock("giant_acorn_block",
            GiantAcornBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD));

    public static final Block IRON_SCAFFOLDING = registerBlock("iron_scaffolding",
            IronScaffoldingBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F).noCollision().sound(SoundType.LANTERN).noOcclusion().dynamicShape());

    public static final Block STEEL_BAR = registerBlock("steel_bar",
            SteelBarBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS));

    public static final Block BRAZIER = registerBlock("brazier",
            BrazierBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN).lightLevel(BrazierBlock::getLuminance));

    public static final Block SOUL_BRAZIER = registerBlock("soul_brazier",
            SoulBrazierBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN).lightLevel(SoulBrazierBlock::getSoulLuminance));

    public static final Block CHOCOLATE_EGG = registerBlock("chocolate_egg",
            p -> new ChocolateBlock(p, 3, 9),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.2F, 3.0F).noOcclusion().sound(SoundType.CANDLE));

    public static final Block CHISELED_CHOCOLATE_EGG = registerBlock("chiseled_chocolate_egg",
            p -> new ChocolateBlock(p, 4, 8),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.2F, 3.0F).noOcclusion().sound(SoundType.CANDLE));

    public static final Block CHOCOLATE_FROG = registerBlock("chocolate_frog",
            p -> new ChocolateBlock(p, 4, 5),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.2F, 3.0F).noOcclusion().sound(SoundType.CANDLE));

    public static final Block CHOCOLATE_RAT = registerBlock("chocolate_rat",
            p -> new ChocolateBlock(p, 4, 6),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.2F, 3.0F).noOcclusion().sound(SoundType.CANDLE));

    public static final Block CHOCOLATE_RAVEN = registerBlock("chocolate_raven",
            p -> new ChocolateBlock(p, 3, 5),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.2F, 3.0F).noOcclusion().sound(SoundType.CANDLE));

    public static final Block CHOCOLATE_SQUIRREL = registerBlock("chocolate_squirrel",
            p -> new ChocolateBlock(p, 4, 10),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.2F, 3.0F).noOcclusion().sound(SoundType.CANDLE));

    public static final Block CHOCOLATE_CREWMATE = registerBlock("chocolate_crewmate",
            p -> new ChocolateBlock(p, 3, 8),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.2F, 3.0F).noOcclusion().sound(SoundType.CANDLE));

    public static final Block POLISHED_CALCITE = registerBlock("polished_calcite",
            Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE));

    public static final Block POLISHED_CALCITE_STAIRS = registerBlock("polished_calcite_stairs",
            p -> new StairBlock(POLISHED_CALCITE.defaultBlockState(), p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE));

    public static final Block POLISHED_CALCITE_SLAB = registerBlock("polished_calcite_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE));

    public static final Block POLISHED_CALCITE_WALL = registerBlock("polished_calcite_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE));

    public static final Block CALCITE_BRICKS = registerBlock("calcite_bricks",
            Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE));

    public static final Block CALCITE_BRICK_STAIRS = registerBlock("calcite_brick_stairs",
            p -> new StairBlock(CALCITE_BRICKS.defaultBlockState(), p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE));

    public static final Block CALCITE_BRICK_SLAB = registerBlock("calcite_brick_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE));

    public static final Block CALCITE_BRICK_WALL = registerBlock("calcite_brick_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.CALCITE));

    public static final Block POLISHED_TUFF = registerBlock("polished_tuff",
            Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.TUFF));

    public static final Block POLISHED_TUFF_STAIRS = registerBlock("polished_tuff_stairs",
            p -> new StairBlock(POLISHED_TUFF.defaultBlockState(), p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.TUFF));

    public static final Block POLISHED_TUFF_SLAB = registerBlock("polished_tuff_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.TUFF));

    public static final Block POLISHED_TUFF_WALL = registerBlock("polished_tuff_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.TUFF));

    public static final Block TUFF_BRICKS = registerBlock("tuff_bricks",
            Block::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.TUFF));

    public static final Block TUFF_BRICK_STAIRS = registerBlock("tuff_brick_stairs",
            p -> new StairBlock(TUFF_BRICKS.defaultBlockState(), p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.TUFF));

    public static final Block TUFF_BRICK_SLAB = registerBlock("tuff_brick_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.TUFF));

    public static final Block TUFF_BRICK_WALL = registerBlock("tuff_brick_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.TUFF));

    public static final Block SMOOTH_BASALT_STAIRS = registerBlock("smooth_basalt_stairs",
            p -> new StairBlock(Blocks.SMOOTH_BASALT.defaultBlockState(), p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_BASALT));

    public static final Block SMOOTH_BASALT_SLAB = registerBlock("smooth_basalt_slab",
            SlabBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_BASALT));

    public static final Block SMOOTH_BASALT_WALL = registerBlock("smooth_basalt_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_BASALT));

    public static final Block SMOOTH_SANDSTONE_WALL = registerBlock("smooth_sandstone_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_SANDSTONE));

    public static final Block SMOOTH_RED_SANDSTONE_WALL = registerBlock("smooth_red_sandstone_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_RED_SANDSTONE));

    public static final Block POLISHED_ANDESITE_WALL = registerBlock("polished_andesite_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_ANDESITE));

    public static final Block POLISHED_DIORITE_WALL = registerBlock("polished_diorite_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_DIORITE));

    public static final Block POLISHED_GRANITE_WALL = registerBlock("polished_granite_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_GRANITE));

    public static final Block QUARTZ_WALL = registerBlock("quartz_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.QUARTZ_BLOCK));

    public static final Block SMOOTH_QUARTZ_WALL = registerBlock("smooth_quartz_wall",
            WallBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.SMOOTH_QUARTZ));

    public static final Block MUG = registerBlock("mug",
            MugBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).noOcclusion().sound(SoundType.WOOD).strength(0.5F));

    public static final Block LAVA_MUG = registerBlock("lava_mug",
            LavaMugBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).noOcclusion().sound(SoundType.WOOD).strength(0.5F).lightLevel(LavaMugBlock::getLight));

    public static final Block MILK_MUG = registerBlock("milk_mug",
            MilkMugBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).noOcclusion().sound(SoundType.WOOD).strength(0.5F));

    public static final Block POTION_MUG = registerBlock("potion_mug",
            p -> new PotionMugBlock(p, false),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).noOcclusion().sound(SoundType.WOOD).strength(0.5F));

    public static final Block PILK_MUG = registerBlock("pilk_mug",
            p -> new PotionMugBlock(p, true),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).noOcclusion().sound(SoundType.WOOD).strength(0.5F));

    public static final Block POWDER_SNOW_MUG = registerBlock("powder_snow_mug",
            PowderSnowMugBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).noOcclusion().sound(SoundType.WOOD).strength(0.5F));

    public static final Block HONEY_MUG = registerBlock("honey_mug",
            HoneyMugBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).noOcclusion().sound(SoundType.WOOD).strength(0.5F));

    public static final Block STRIPPED_OAK_BRANCH = registerBlock("stripped_oak_branch",
            p -> new BranchBlock(p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG)
                    .mapColor(MapColor.WOOD)
                    .strength(1.5F));

    public static final Block STRIPPED_SPRUCE_BRANCH = registerBlock("stripped_spruce_branch",
            p -> new BranchBlock(p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_SPRUCE_LOG)
                    .mapColor(MapColor.PODZOL)
                    .strength(1.5F));

    public static final Block STRIPPED_BIRCH_BRANCH = registerBlock("stripped_birch_branch",
            p -> new BranchBlock(p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_BIRCH_LOG)
                    .mapColor(MapColor.SAND)
                    .strength(1.5F));

    public static final Block STRIPPED_JUNGLE_BRANCH = registerBlock("stripped_jungle_branch",
            p -> new BranchBlock(p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_JUNGLE_LOG)
                    .mapColor(MapColor.DIRT)
                    .strength(1.5F));

    public static final Block STRIPPED_ACACIA_BRANCH = registerBlock("stripped_acacia_branch",
            p -> new BranchBlock(p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_ACACIA_LOG)
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(1.5F));

    public static final Block STRIPPED_DARK_OAK_BRANCH = registerBlock("stripped_dark_oak_branch",
            p -> new BranchBlock(p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_DARK_OAK_LOG)
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(1.5F));

    public static final Block STRIPPED_CRIMSON_BRANCH = registerBlock("stripped_crimson_branch",
            p -> new BranchBlock(p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_CRIMSON_STEM)
                    .mapColor(MapColor.CRIMSON_STEM)
                    .strength(1.5F));

    public static final Block STRIPPED_WARPED_BRANCH = registerBlock("stripped_warped_branch",
            p -> new BranchBlock(p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_WARPED_STEM)
                    .mapColor(MapColor.WARPED_STEM)
                    .strength(1.5F));

    public static final Block STRIPPED_MANGROVE_BRANCH = registerBlock("stripped_mangrove_branch",
            p -> new BranchBlock(p),
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_MANGROVE_LOG)
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.5F));

    public static final Block OAK_BRANCH = registerBlock("oak_branch",
            p -> new BranchBlock(p, () -> STRIPPED_OAK_BRANCH),
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .mapColor(MapColor.PODZOL)
                    .strength(1.5F));

    public static final Block SPRUCE_BRANCH = registerBlock("spruce_branch",
            p -> new BranchBlock(p, () -> STRIPPED_SPRUCE_BRANCH),
            BlockBehaviour.Properties.ofFullCopy(Blocks.SPRUCE_LOG)
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(1.5F));

    public static final Block BIRCH_BRANCH = registerBlock("birch_branch",
            p -> new BranchBlock(p, () -> STRIPPED_BIRCH_BRANCH),
            BlockBehaviour.Properties.ofFullCopy(Blocks.BIRCH_LOG)
                    .mapColor(MapColor.SAND)
                    .strength(1.5F));

    public static final Block JUNGLE_BRANCH = registerBlock("jungle_branch",
            p -> new BranchBlock(p, () -> STRIPPED_JUNGLE_BRANCH),
            BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LOG)
                    .mapColor(MapColor.PODZOL)
                    .strength(1.5F));

    public static final Block ACACIA_BRANCH = registerBlock("acacia_branch",
            p -> new BranchBlock(p, () -> STRIPPED_ACACIA_BRANCH),
            BlockBehaviour.Properties.ofFullCopy(Blocks.ACACIA_LOG)
                    .mapColor(MapColor.STONE)
                    .strength(1.5F));

    public static final Block DARK_OAK_BRANCH = registerBlock("dark_oak_branch",
            p -> new BranchBlock(p, () -> STRIPPED_DARK_OAK_BRANCH),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_LOG)
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(1.5F));

    public static final Block CRIMSON_BRANCH = registerBlock("crimson_branch",
            p -> new BranchBlock(p, () -> STRIPPED_CRIMSON_BRANCH),
            BlockBehaviour.Properties.ofFullCopy(Blocks.CRIMSON_STEM)
                    .mapColor(MapColor.CRIMSON_STEM)
                    .strength(1.5F));

    public static final Block WARPED_BRANCH = registerBlock("warped_branch",
            p -> new BranchBlock(p, () -> STRIPPED_WARPED_BRANCH),
            BlockBehaviour.Properties.ofFullCopy(Blocks.WARPED_STEM)
                    .mapColor(MapColor.WARPED_STEM)
                    .strength(1.5F));

    public static final Block MANGROVE_BRANCH = registerBlock("mangrove_branch",
            p -> new BranchBlock(p, () -> STRIPPED_MANGROVE_BRANCH),
            BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_LOG)
                    .mapColor(MapColor.PODZOL)
                    .strength(1.5F));

    public static final Block AQUARIUM_GLASS = registerBlock("aquarium_glass",
            AquariumGlassBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS));

    public static final Block EQUIVALENCE_DETECTOR = registerBlock("equivalence_detector",
            EquivalenceDetectorBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));

    public static final Block WARDING_CANDLE = candle("warding_candle", Blocks.CANDLE);
    public static final Block CURSED_CANDLE = candle("cursed_candle", WARDING_CANDLE);
    public static final Map<DyeColor, Block> COLORED_WARDING_CANDLES = new EnumMap<>(DyeColor.class);
    public static final Map<DyeColor, Block> COLORED_CURSED_CANDLES = new EnumMap<>(DyeColor.class);

    public static final Map<DyeColor, Block> CUSHIONS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor color : DyeColor.values()) {
            Block vanillaCandle = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(color.getName() + "_candle"));
            Block warding = candle(color.getName() + "_warding_candle", vanillaCandle);
            COLORED_WARDING_CANDLES.put(color, warding);
            COLORED_CURSED_CANDLES.put(color, candle(color.getName() + "_cursed_candle", warding));
            CUSHIONS.put(color, registerBlock(color.getName() + "_cushion", CushionBlock::new,
                    BlockBehaviour.Properties.of()
                            .mapColor(color)
                            .noOcclusion()
                            .strength(0.2F)
                            .sound(EntropySounds.CUSHION)));
        }
    }

    public static final Block LARD_BLOCK = registerBlock("lard_block", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.4F).sound(SoundType.HONEY_BLOCK));
    public static final Block ROTTEN_LARD_BLOCK = registerBlock("rotten_lard_block", Block::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.4F).sound(SoundType.HONEY_BLOCK));

    public static final Block WARDING_FIRE = registerBlock("warding_fire", props -> new EntropyFireBlock(props, true),
            fireProperties(MapColor.COLOR_LIGHT_BLUE));
    public static final Block CURSED_FIRE = registerBlock("cursed_fire", props -> new EntropyFireBlock(props, false),
            fireProperties(MapColor.COLOR_PURPLE));

    public static final Block LUMEN = registerBlock("lumen", LumenBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).noOcclusion().strength(1.0F)
                    .sound(EntropySounds.LUMEN).lightLevel(state -> 8));
    public static final Block PEELED_LUMEN = registerBlock("peeled_lumen", PeeledLumenBlock::new,
            BlockBehaviour.Properties.ofFullCopy(LUMEN));
    public static final Block LUMEN_STEM_PLANT = registerBlock("lumen_stem_plant", LumenStemPlantBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).noOcclusion().noCollision()
                    .instabreak().sound(SoundType.CAVE_VINES));
    public static final Block LUMEN_STEM = registerBlock("lumen_stem", LumenStemBlock::new,
            BlockBehaviour.Properties.ofFullCopy(LUMEN_STEM_PLANT).randomTicks());
    public static final Block ATTACHED_LUMEN_STEM = registerBlock("attached_lumen_stem", AttachedLumenStemBlock::new,
            BlockBehaviour.Properties.ofFullCopy(LUMEN_STEM_PLANT));
    public static final Block LUMEN_LIGHT = registerBlock("lumen_light", LumenLightBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.LIGHT).lightLevel(state -> 15).noLootTable());

    public static final Block DROWNED_HEAD = skull("drowned_head", EntropySkullTypes.DROWNED);
    public static final Block DROWNED_WALL_HEAD = wallSkull("drowned_wall_head", EntropySkullTypes.DROWNED, DROWNED_HEAD);
    public static final Block HUSK_HEAD = skull("husk_head", EntropySkullTypes.HUSK);
    public static final Block HUSK_WALL_HEAD = wallSkull("husk_wall_head", EntropySkullTypes.HUSK, HUSK_HEAD);
    public static final Block STRAY_SKULL = skull("stray_skull", EntropySkullTypes.STRAY);
    public static final Block STRAY_WALL_SKULL = wallSkull("stray_wall_skull", EntropySkullTypes.STRAY, STRAY_SKULL);
    public static final Block ZOMBIFIED_PIGLIN_HEAD = skull("zombified_piglin_head", EntropySkullTypes.ZOMBIFIED_PIGLIN);
    public static final Block ZOMBIFIED_PIGLIN_WALL_HEAD = wallSkull("zombified_piglin_wall_head", EntropySkullTypes.ZOMBIFIED_PIGLIN, ZOMBIFIED_PIGLIN_HEAD);
    public static final Block ZOMBIE_VILLAGER_HEAD = skull("zombie_villager_head", EntropySkullTypes.ZOMBIE_VILLAGER);
    public static final Block ZOMBIE_VILLAGER_WALL_HEAD = wallSkull("zombie_villager_wall_head", EntropySkullTypes.ZOMBIE_VILLAGER, ZOMBIE_VILLAGER_HEAD);
    public static final Block WARDEN_HEAD = skull("warden_head", EntropySkullTypes.WARDEN);
    public static final Block WARDEN_WALL_HEAD = wallSkull("warden_wall_head", EntropySkullTypes.WARDEN_WALL, WARDEN_HEAD);
    public static final Block BLOT_HEAD = skull("blot_head", EntropySkullTypes.BLOT);
    public static final Block BLOT_WALL_HEAD = wallSkull("blot_wall_head", EntropySkullTypes.BLOT, BLOT_HEAD);
    public static final Block HOGLIN_WALL_HEAD = registerBlock("hoglin_wall_head",
            props -> new WallSkullBlock(EntropySkullTypes.HOGLIN, props), skullProperties());
    public static final Block ZOGLIN_WALL_HEAD = registerBlock("zoglin_wall_head",
            props -> new WallSkullBlock(EntropySkullTypes.ZOGLIN, props), skullProperties());

    public static final Block INK = registerBlock("ink", InkBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).randomTicks().strength(0.5F)
                    .sound(SoundType.HONEY_BLOCK).dynamicShape().noOcclusion());

    public static final Block COFFER = registerBlock("coffer", CofferBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).noOcclusion().strength(3.5F, 1200.0F)
                    .sound(EntropySounds.COFFER));

    public static final Block MOTH_SOURCE = registerBlock("moth_source", MothSourceBlock::new,
            BlockBehaviour.Properties.of().strength(-1.0F, 3600000.8F).noLootTable().noOcclusion()
                    .sound(EntropySounds.MOTH_SOURCE));
    public static final Block BOOK_STACK = registerBlock("book_stack", BookStackBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).noOcclusion().strength(0.1F)
                    .sound(EntropySounds.BOOK_STACK));

    private static BlockBehaviour.Properties skullProperties() {
        return BlockBehaviour.Properties.of().strength(1.0F).pushReaction(PushReaction.DESTROY);
    }

    private static Block skull(String name, EntropySkullTypes type) {
        return registerBlock(name, props -> new SkullBlock(type, props), skullProperties());
    }

    private static Block wallSkull(String name, EntropySkullTypes type, Block standing) {
        return registerBlock(name, props -> new WallSkullBlock(type, props),
                skullProperties().overrideLootTable(standing.getLootTable()));
    }

    private static void addSkullBlockEntitySupport() {
        var accessor = (net.entropy.mixin.BlockEntityTypeAccessor) (Object) BlockEntityType.SKULL;
        java.util.Set<Block> valid = new java.util.HashSet<>(accessor.entropy$getValidBlocks());
        for (Block block : new Block[]{DROWNED_HEAD, DROWNED_WALL_HEAD, HUSK_HEAD, HUSK_WALL_HEAD, STRAY_SKULL, STRAY_WALL_SKULL,
                ZOMBIFIED_PIGLIN_HEAD, ZOMBIFIED_PIGLIN_WALL_HEAD, ZOMBIE_VILLAGER_HEAD, ZOMBIE_VILLAGER_WALL_HEAD,
                WARDEN_HEAD, WARDEN_WALL_HEAD, BLOT_HEAD, BLOT_WALL_HEAD, HOGLIN_WALL_HEAD, ZOGLIN_WALL_HEAD}) {
            valid.add(block);
        }
        accessor.entropy$setValidBlocks(valid);
    }

    private static BlockBehaviour.Properties fireProperties(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).noCollision().instabreak().replaceable()
                .lightLevel(state -> 15).sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY);
    }

    private static Block candle(String name, Block copyFrom) {
        return registerBlock(name, EntropyCandleBlock::new,
                BlockBehaviour.Properties.ofFullCopy(copyFrom).lightLevel(EntropyCandleBlock::getLuminance));
    }

    private static BlockBehaviour.Properties castIron() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GRAY)
                .requiresCorrectToolForDrops()
                .strength(4.0F, 6.0F)
                .sound(SoundType.COPPER);
    }

    private static Block registerBlock(String name, Function<BlockBehaviour.Properties, Block> factory,
                                       BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK,
                Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name));
        return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }
    private static BlockBehaviour.Properties machineProperties() {
        return BlockBehaviour.Properties.ofFullCopy(ELYSIUM_BLOCK).sound(EntropySounds.ELYSIUM);
    }

    private static void registerBlockEvents() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            var stack = player.getItemInHand(hand);
            boolean flint = stack.is(Items.FLINT_AND_STEEL);
            if (!flint && !stack.is(Items.FIRE_CHARGE)) return InteractionResult.PASS;
            var pos = hit.getBlockPos();
            var state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof EntropyCandleBlock)
                    || state.getValue(AbstractCandleBlock.LIT) || state.getValue(BlockStateProperties.WATERLOGGED)) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide()) {
                level.playSound(null, pos, flint ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS,
                        1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
                level.setBlock(pos, state.setValue(AbstractCandleBlock.LIT, true), Block.UPDATE_ALL_IMMEDIATE);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                if (flint) stack.hurtAndBreak(1, player, hand); else if (!player.getAbilities().instabuild) stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        });
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (player.isShiftKeyDown() && player.getItemInHand(hand).is(Items.BOOK)) {
                InteractionResult result = BookStackBlock.placeBookStack(player, level, hand, hit);
                if (result != InteractionResult.PASS) return result;
            }
            return InteractionResult.PASS;
        });
    }

    public static void initialize() {
        registerBlockEvents();
        addSkullBlockEntitySupport();
    }
}