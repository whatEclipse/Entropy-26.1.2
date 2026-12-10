package net.entropy.datagen;

import net.entropy.Entropy;
import net.entropy.sounds.EntropySounds;
import net.fabricmc.fabric.api.client.datagen.v1.builder.SoundTypeBuilder;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricSoundsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

import java.util.concurrent.CompletableFuture;

public class EntropySoundsProvider extends FabricSoundsProvider {
    public EntropySoundsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
        super(output, completableFuture);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Entropy.MOD_ID, path);
    }

    @Override
    protected void configure(HolderLookup.Provider registryLookup, SoundExporter exporter) {
        exporter.add(EntropySounds.DELIRIO, SoundTypeBuilder.of(EntropySounds.DELIRIO.value())
                .subtitle("entropy.subtitle.delirio_playing")
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("delirio")).stream(true)));

        exporter.add(EntropySounds.PERFECT_FUNERAL, SoundTypeBuilder.of(EntropySounds.PERFECT_FUNERAL.value())
                .subtitle("entropy.subtitle.perfect_funeral_playing")
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("perfect_funeral")).stream(true)));

        exporter.add(EntropySounds.I_WILL_NEVER_BE_ON_YOUR_SIDE_AGAIN, SoundTypeBuilder.of(EntropySounds.I_WILL_NEVER_BE_ON_YOUR_SIDE_AGAIN.value())
                .subtitle("entropy.subtitle.i_will_never_be_on_your_side_again_playing")
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("i_will_never_be_on_your_side_again")).stream(true)));

        exporter.add(EntropySounds.ITEM_SCYTHE_HIT, SoundTypeBuilder.of(EntropySounds.ITEM_SCYTHE_HIT)
                .subtitle("entropy.subtitles.item.scythe.hit")
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("item/scythe_hit"))));

        exporter.add(EntropySounds.ITEM_SCYTHE_SPEWING, SoundTypeBuilder.of(EntropySounds.ITEM_SCYTHE_SPEWING)
                .subtitle("entropy.subtitles.item.scythe.spewing")
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("item/scythe_spewing_1")))
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("item/scythe_spewing_2"))));

        exporter.add(EntropySounds.ENTITY_BLOOD_SCYTHE_HIT, SoundTypeBuilder.of(EntropySounds.ENTITY_BLOOD_SCYTHE_HIT)
                .subtitle("entropy.subtitles.entity.blood_scythe.hit")
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("entity/blood_scythe_hit"))));

        exporter.add(EntropySounds.ITEM_SPECTRECLES_INSERT_LENS, SoundTypeBuilder.of(EntropySounds.ITEM_SPECTRECLES_INSERT_LENS)
                .subtitle("entropy.subtitles.item.spectrecles.insert_lens")
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("item/spectrecles/insert_lens1")))
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("item/spectrecles/insert_lens2"))));
        exporter.add(EntropySounds.ITEM_SPECTRECLES_REMOVE_LENS, SoundTypeBuilder.of(EntropySounds.ITEM_SPECTRECLES_REMOVE_LENS)
                .subtitle("entropy.subtitles.item.spectrecles.remove_lens")
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("item/spectrecles/remove_lens"))));
        exporter.add(EntropySounds.ITEM_SPECTRECLES_STOP_USING, SoundTypeBuilder.of(EntropySounds.ITEM_SPECTRECLES_STOP_USING)
                .subtitle("entropy.subtitles.item.spectrecles.stop_using")
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("item/spectrecles/stop_using"))));
        exporter.add(EntropySounds.ITEM_SPECTRECLES_SWAP_LENS, SoundTypeBuilder.of(EntropySounds.ITEM_SPECTRECLES_SWAP_LENS)
                .subtitle("entropy.subtitles.item.spectrecles.swap_lens")
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("item/spectrecles/swap_lens1")))
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("item/spectrecles/swap_lens2")))
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("item/spectrecles/swap_lens3"))));
        exporter.add(EntropySounds.ITEM_SPECTRECLES_USE, SoundTypeBuilder.of(EntropySounds.ITEM_SPECTRECLES_USE)
                .subtitle("entropy.subtitles.item.spectrecles.use")
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("item/spectrecles/use1")))
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("item/spectrecles/use2"))));

        exporter.add(EntropySounds.RAT_MAID_PLUSHIE_HONK, SoundTypeBuilder.of(EntropySounds.RAT_MAID_PLUSHIE_HONK)
                .subtitle("subtitles.entropy.block.rat_maid_plushie.honk")
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("rat_maid_plushie_honk"))));

        exporter.add(EntropySounds.STICKSHIFT_BAD_TO_THE_BONE, SoundTypeBuilder.of(EntropySounds.STICKSHIFT_BAD_TO_THE_BONE)
                .subtitle("entropy.subtitles.block.stickshift.bad_to_the_bone")
                .sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id("block/stickshift/bad_to_the_bone"))));

        EntropySounds.BLOCK_SOUND_DATA.forEach((event, data) -> {
            SoundTypeBuilder builder = SoundTypeBuilder.of(event);
            if (data.subtitle() != null) builder.subtitle(data.subtitle());
            for (String file : data.files()) {
                builder.sound(SoundTypeBuilder.RegistrationBuilder.ofFile(id(file)));
            }
            exporter.add(event, builder);
        });
    }

    @Override
    public String getName() {
        return "Entropy Sounds";
    }
}