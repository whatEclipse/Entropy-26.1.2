package net.entropy.client;

import net.entropy.client.blot.BlotHeadEntityRenderer;
import net.entropy.client.blot.BlotModel;
import net.entropy.client.blot.BlotRenderer;
import net.entropy.client.gui.CheirosiphonHud;
import net.entropy.client.gui.ClosedContractScreen;
import net.entropy.client.gui.ContractWitnessScreen;
import net.entropy.client.gui.OpenContractScreen;
import net.entropy.client.spectrecles.SpectreclesClient;
import net.entropy.client.util.CheirosiphonClickHandler;
import net.entropy.datacomponents.ContractSigners;
import net.entropy.entity.CheirosiphonFlameRenderer;
import net.entropy.entity.armor.ElysiumArmourRenderer;
import net.entropy.registry.EntropyDataComponents;
import net.entropy.entity.BloodScytheRenderer;
import net.entropy.registry.EntropyEntities;
import net.entropy.entity.ThrownAtlanTridentRenderer;
import net.entropy.registry.EntropyItems;
import net.entropy.particles.EntropyParticlesClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WritableBookContent;
import net.entropy.registry.EntropyParticles;
import net.entropy.registry.EntropyBlockEntities;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.entropy.client.skull.EntropySkullModels;

import static net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry.registerModelLayer;

public class EntropyClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ElysiumArmourRenderer.init();
		CheirosiphonHud.init();
		CheirosiphonClickHandler.init();
		SpectreclesClient.init();
		EntropyParticlesClient.registerFactories();
		UseItemCallback.EVENT.register((player, world, hand) -> {
			ItemStack stack = player.getItemInHand(hand);

			if (world.isClientSide() && stack.getItem() == EntropyItems.CLOSED_CONTRACT) {
				Minecraft.getInstance().setScreen(new ClosedContractScreen(stack));
				return InteractionResult.SUCCESS;
			}

			if (world.isClientSide() && stack.getItem() == EntropyItems.OPEN_CONTRACT) {
				ContractSigners signers = stack.getOrDefault(EntropyDataComponents.CONTRACT_SIGNERS, ContractSigners.EMPTY);
				String myName = player.getGameProfile().name();

				if (signers.firstSigner().isEmpty()) {
					WritableBookContent content = stack.getOrDefault(DataComponents.WRITABLE_BOOK_CONTENT, WritableBookContent.EMPTY);
					Minecraft.getInstance().setScreen(new OpenContractScreen(player, stack, hand, content));
				} else if (signers.firstSigner().get().equals(myName)) {
					WritableBookContent content = stack.getOrDefault(DataComponents.WRITABLE_BOOK_CONTENT, WritableBookContent.EMPTY);
					Minecraft.getInstance().setScreen(new OpenContractScreen(player, stack, hand, content));
				} else if (signers.secondSigner().isEmpty()) {
					Minecraft.getInstance().setScreen(new ContractWitnessScreen(stack, hand));
				}
				return InteractionResult.SUCCESS;
			}

			return InteractionResult.PASS;
		});
		ParticleProviderRegistry.getInstance().register(EntropyParticles.WARDING_FLAME, FlameParticle.Provider::new);
		ParticleProviderRegistry.getInstance().register(EntropyParticles.CURSED_FLAME, FlameParticle.Provider::new);
		EntityRendererRegistry.register(EntropyEntities.SEAT, NoopRenderer::new);
		CofferRenderer.registerLayers();
		BlockEntityRenderers.register(EntropyBlockEntities.COFFER, CofferRenderer::new);
		EntropySkullModels.register();
		EntityRendererRegistry.register(EntropyEntities.BLOOD_SCYTHE, BloodScytheRenderer::new);
		EntityRendererRegistry.register(EntropyEntities.THROWN_ATLAN_TRIDENT, ThrownAtlanTridentRenderer::new);
		registerModelLayer(BlotRenderer.LAYER, BlotModel::createBodyLayer);
		EntityRendererRegistry.register(EntropyEntities.BLOT, BlotRenderer::new);
		EntityRendererRegistry.register(EntropyEntities.BLOT_HEAD, BlotHeadEntityRenderer::new);
		EntityRendererRegistry.register(EntropyEntities.CHEIROSIPHON_FLAME, CheirosiphonFlameRenderer::new);
		EntityRendererRegistry.register(EntropyEntities.GHASTLY_FIREBALL, context -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(context, 3.0F, true));

	}
}