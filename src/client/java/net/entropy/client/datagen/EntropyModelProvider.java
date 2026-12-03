package net.entropy.datagen;

import net.entropy.Entropy;
import net.entropy.blocks.AttachedLumenStemBlock;
import net.entropy.registry.EntropyBlocks;
import net.entropy.registry.EntropyItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.ArrayList;
import java.util.List;

import static net.minecraft.client.data.models.BlockModelGenerators.NOP;
import static net.minecraft.client.data.models.BlockModelGenerators.X_ROT_180;
import static net.minecraft.client.data.models.BlockModelGenerators.X_ROT_270;
import static net.minecraft.client.data.models.BlockModelGenerators.X_ROT_90;
import static net.minecraft.client.data.models.BlockModelGenerators.Y_ROT_180;
import static net.minecraft.client.data.models.BlockModelGenerators.Y_ROT_270;
import static net.minecraft.client.data.models.BlockModelGenerators.Y_ROT_90;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.entropy.blocks.EntropySkullTypes;
import com.mojang.math.Transformation;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import net.minecraft.client.renderer.special.SkullSpecialRenderer;
import net.minecraft.world.level.block.SkullBlock;

public class EntropyModelProvider extends FabricModelProvider {
    private static final MultiblockChestResources<Identifier> COFFER_TEXTURES = new MultiblockChestResources<>(
            Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "coffer"),
            Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "coffer_left"),
            Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "coffer_right"));

    public EntropyModelProvider(FabricPackOutput output) {
        super(output);
    }


    private static void simple(BlockModelGenerators g, Block block) {
        g.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block,
                BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(block))));
    }

    private static void facingBlock(BlockModelGenerators g, Block block) {
        g.blockStateOutput.accept(MultiVariantGenerator.dispatch(block,
                        BlockModelGenerators.plainVariant(ModelLocationUtils.getModelLocation(block)))
                .with(PropertyDispatch.modify(BlockStateProperties.FACING)
                        .select(Direction.DOWN, X_ROT_180)
                        .select(Direction.UP, NOP)
                        .select(Direction.NORTH, X_ROT_90)
                        .select(Direction.EAST, X_ROT_90.then(Y_ROT_90))
                        .select(Direction.SOUTH, X_ROT_90.then(Y_ROT_180))
                        .select(Direction.WEST, X_ROT_270.then(Y_ROT_90))));
    }


    private static void head(BlockModelGenerators g, Block standing, Block wall, SkullBlock.Type type, Identifier itemBase, float scale) {
        MultiVariant model = BlockModelGenerators.plainVariant(ModelLocationUtils.decorateBlockModelLocation("skull"));
        g.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(standing, model));
        if (wall != standing) {
            g.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(wall, model));
        }
        Transformation transform = new Transformation(new Vector3f(0.5F, 0.0F, 0.5F),
                new Quaternionf().rotationX((float) Math.PI), new Vector3f(scale, scale, scale), (Quaternionfc) null);
        g.itemModelOutput.accept(standing.asItem(),
                ItemModelUtils.specialModel(itemBase, transform, new SkullSpecialRenderer.Unbaked(type)));
    }


    private static void fire(BlockModelGenerators g, Block block) {
        MultiVariant floor = g.createFloorFireModels(block);
        MultiVariant side = g.createSideFireModels(block);
        g.blockStateOutput.accept(MultiPartGenerator.multiPart(block)
                .with(floor)
                .with(side)
                .with(side.with(Y_ROT_90))
                .with(side.with(Y_ROT_180))
                .with(side.with(Y_ROT_270)));
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators g) {
        g.createTrivialCube(EntropyBlocks.LARD_BLOCK);
        g.createTrivialCube(EntropyBlocks.ROTTEN_LARD_BLOCK);

        simple(g, EntropyBlocks.WARDING_CANDLE);
        simple(g, EntropyBlocks.CURSED_CANDLE);
        EntropyBlocks.COLORED_WARDING_CANDLES.values().forEach(b -> simple(g, b));
        EntropyBlocks.COLORED_CURSED_CANDLES.values().forEach(b -> simple(g, b));
        EntropyBlocks.CUSHIONS.values().forEach(b -> simple(g, b));
        simple(g, EntropyBlocks.LUMEN_STEM);
        simple(g, EntropyBlocks.LUMEN_STEM_PLANT);
        simple(g, EntropyBlocks.LUMEN_LIGHT);
        simple(g, EntropyBlocks.MOTH_SOURCE);

        facingBlock(g, EntropyBlocks.LUMEN);
        facingBlock(g, EntropyBlocks.PEELED_LUMEN);

        Block stem = EntropyBlocks.ATTACHED_LUMEN_STEM;
        Identifier front = ModelLocationUtils.getModelLocation(stem, "_front");
        Identifier back = ModelLocationUtils.getModelLocation(stem, "_back");
        g.blockStateOutput.accept(MultiVariantGenerator.dispatch(stem)
                .with(PropertyDispatch.initial(AttachedLumenStemBlock.PART)
                        .select(AttachedLumenStemBlock.AttachedStemPart.FRONT, BlockModelGenerators.plainVariant(front))
                        .select(AttachedLumenStemBlock.AttachedStemPart.BACK, BlockModelGenerators.plainVariant(back)))
                .with(PropertyDispatch.modify(BlockStateProperties.HORIZONTAL_FACING)
                        .select(Direction.NORTH, Y_ROT_180)
                        .select(Direction.EAST, Y_ROT_270)
                        .select(Direction.SOUTH, NOP)
                        .select(Direction.WEST, Y_ROT_90)));

        g.createChest(EntropyBlocks.COFFER, Blocks.DARK_OAK_PLANKS, COFFER_TEXTURES, false);

        Identifier skullItemBase = ModelLocationUtils.decorateItemModelLocation("template_skull");
        head(g, EntropyBlocks.DROWNED_HEAD, EntropyBlocks.DROWNED_WALL_HEAD, EntropySkullTypes.DROWNED, skullItemBase, 1.0F);
        head(g, EntropyBlocks.HUSK_HEAD, EntropyBlocks.HUSK_WALL_HEAD, EntropySkullTypes.HUSK, skullItemBase, 1.0F);
        head(g, EntropyBlocks.STRAY_SKULL, EntropyBlocks.STRAY_WALL_SKULL, EntropySkullTypes.STRAY, skullItemBase, 1.0F);
        head(g, EntropyBlocks.ZOMBIFIED_PIGLIN_HEAD, EntropyBlocks.ZOMBIFIED_PIGLIN_WALL_HEAD, EntropySkullTypes.ZOMBIFIED_PIGLIN, skullItemBase, 1.0F);
        head(g, EntropyBlocks.ZOMBIE_VILLAGER_HEAD, EntropyBlocks.ZOMBIE_VILLAGER_WALL_HEAD, EntropySkullTypes.ZOMBIE_VILLAGER, skullItemBase, 1.0F);
        head(g, EntropyBlocks.WARDEN_HEAD, EntropyBlocks.WARDEN_WALL_HEAD, EntropySkullTypes.WARDEN, skullItemBase, 0.55F);
        head(g, EntropyBlocks.HOGLIN_WALL_HEAD, EntropyBlocks.HOGLIN_WALL_HEAD, EntropySkullTypes.HOGLIN, skullItemBase, 0.5F);
        head(g, EntropyBlocks.ZOGLIN_WALL_HEAD, EntropyBlocks.ZOGLIN_WALL_HEAD, EntropySkullTypes.ZOGLIN, skullItemBase, 0.5F);


        g.registerSimpleItemModel(EntropyBlocks.LARD_BLOCK, ModelLocationUtils.getModelLocation(EntropyBlocks.LARD_BLOCK));
        g.registerSimpleItemModel(EntropyBlocks.ROTTEN_LARD_BLOCK, ModelLocationUtils.getModelLocation(EntropyBlocks.ROTTEN_LARD_BLOCK));

        fire(g, EntropyBlocks.WARDING_FIRE);
        fire(g, EntropyBlocks.CURSED_FIRE);

    }

    @Override
    public void generateItemModels(ItemModelGenerators generators) {
        List<Item> items = new ArrayList<>();
        items.add(EntropyItems.LARD);
        items.add(EntropyItems.ROTTEN_LARD);
        items.add(EntropyItems.LUMEN_SLICE);
        items.add(EntropyItems.MOTH_BOTTLE);
        items.add(EntropyItems.LUMENADE);
        items.add(EntropyItems.CURSED_YARN);
        items.add(EntropyItems.CURSED_CLEAVER);
        items.add(EntropyItems.LENS);
        items.add(EntropyItems.FOREBODING_LENS);
        items.add(EntropyItems.BEHAVIOURAL_LENS);
        items.add(EntropyItems.TRACKING_LENS);
        items.add(EntropyItems.NOCTURNAL_LENS);
        items.add(EntropyItems.STEGANOGRAPHIC_LENS);
        items.add(EntropyItems.LUMEN);
        items.add(EntropyItems.PEELED_LUMEN);
        items.add(EntropyItems.LUMEN_STEM);
        items.add(EntropyItems.WARDING_CANDLE);
        items.add(EntropyItems.CURSED_CANDLE);
        items.addAll(EntropyItems.COLORED_WARDING_CANDLES.values());
        items.addAll(EntropyItems.COLORED_CURSED_CANDLES.values());
        items.addAll(EntropyItems.CUSHIONS.values());

        for (Item item : items) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            generators.itemModelOutput.accept(item,
                    ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath(Entropy.MOD_ID, "item/" + id.getPath())));
        }
    }

    @Override
    public String getName() {
        return "Entropy Models";
    }
}