package net.entropy.entity.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import net.entropy.Entropy;
import net.entropy.registry.EntropyItems;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;

public class ElysiumArmourRenderer implements ArmorRenderer {

    private static final Identifier MAIN_TEXTURE = Identifier.fromNamespaceAndPath(
            Entropy.MOD_ID, "textures/entity/equipment/humanoid/elysium.png");
    private static final Identifier LEGGINGS_TEXTURE = Identifier.fromNamespaceAndPath(
            Entropy.MOD_ID, "textures/entity/equipment/humanoid_leggings/elysium.png");

    private final EnumMap<EquipmentSlot, ElysiumArmourModel> models = new EnumMap<>(EquipmentSlot.class);

    public static void init() {
        ModelLayerRegistry.registerModelLayer(ElysiumArmourModel.LAYER, ElysiumArmourModel::createLayer);
        ArmorRenderer.register(new ElysiumArmourRenderer(),
                EntropyItems.ELYSIUM_HELMET, EntropyItems.ELYSIUM_CHESTPLATE,
                EntropyItems.ELYSIUM_LEGGINGS, EntropyItems.ELYSIUM_BOOTS);
    }

    @Override
    public void render(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack, HumanoidRenderState state,
                       EquipmentSlot slot, int light, HumanoidModel<HumanoidRenderState> contextModel) {
        ElysiumArmourModel model = this.models.computeIfAbsent(slot, s -> {
            ElysiumArmourModel created = new ElysiumArmourModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(ElysiumArmourModel.LAYER));
            created.showOnly(s);
            return created;
        });

        Identifier texture = slot == EquipmentSlot.LEGS ? LEGGINGS_TEXTURE : MAIN_TEXTURE;

        model.setParent(state, contextModel);
        collector.submitModel(model, state, poseStack, RenderTypes.armorCutoutNoCull(texture), light,
                OverlayTexture.NO_OVERLAY, state.outlineColor, null);
    }
}