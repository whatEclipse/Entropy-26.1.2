package net.entropy.sounds;

import net.entropy.Entropy;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.Vec3;

public class EntropySounds {

    public static final Map<SoundEvent, Identifier> SOUND_EVENTS = new LinkedHashMap<>();

    public static final SoundEvent ITEM_SCYTHE_HIT = create("item.scythe.hit");
    public static final SoundEvent ITEM_SCYTHE_SPEWING = create("item.scythe.spewing");
    public static final SoundEvent ENTITY_BLOOD_SCYTHE_HIT = create("entity.blood_scythe.hit");
    public static final SoundEvent RAT_MAID_PLUSHIE_HONK = create("block.rat_maid_plushie.honk");
    public static final SoundEvent STICKSHIFT_BAD_TO_THE_BONE = create("block.stickshift.bad_to_the_bone");

    public static final SoundEvent ITEM_SPECTRECLES_INSERT_LENS = create("item.spectrecles.insert_lens");
    public static final SoundEvent ITEM_SPECTRECLES_REMOVE_LENS = create("item.spectrecles.remove_lens");
    public static final SoundEvent ITEM_SPECTRECLES_STOP_USING = create("item.spectrecles.stop_using");
    public static final SoundEvent ITEM_SPECTRECLES_SWAP_LENS = create("item.spectrecles.swap_lens");
    public static final SoundEvent ITEM_SPECTRECLES_USE = create("item.spectrecles.use");

    public record SoundData(String subtitle, String[] files) {}
    public static final Map<SoundEvent, SoundData> BLOCK_SOUND_DATA = new LinkedHashMap<>();

    public static final SoundType CUSHION = blockSoundType("cushion", 3, false);
    public static final SoundEvent CUSHION_SEAT = createBlockSound("block.cushion.seat", "entropy.subtitles.block.cushion.seat",
            "block/cushion/seat1", "block/cushion/seat2", "block/cushion/seat3");
    public static final SoundType LUMEN = blockSoundType("lumen", 3, false);
    public static final SoundEvent LUMEN_SHEAR = createBlockSound("block.lumen.shear", "entropy.subtitles.block.lumen.shear",
            "block/lumen/shear1", "block/lumen/shear2");
    public static final SoundType BOOK_STACK = blockSoundType("book_stack", 2, true);
    public static final SoundType MOTH_SOURCE = blockSoundType("moth_source", 3, true);
    public static final SoundEvent MOTH_BOTTLE_FILL = createBlockSound("item.moth_bottle.fill", "entropy.subtitles.item.moth_bottle.fill",
            "block/moth_source/place1", "block/moth_source/place2", "block/moth_source/place3");
    public static final SoundEvent MOTH_BOTTLE_EMPTY = createBlockSound("item.moth_bottle.empty", "entropy.subtitles.item.moth_bottle.empty",
            "block/moth_source/place1", "block/moth_source/place2", "block/moth_source/place3");

    public static final SoundEvent ENTITY_BLOT_IDLE = createBlockSound("entity.blot.idle", "entropy.subtitles.entity.blot.idle", "entity/blot/idle1", "entity/blot/idle2", "entity/blot/idle3", "entity/blot/idle4");
    public static final SoundEvent ENTITY_BLOT_HURT = createBlockSound("entity.blot.hurt", "entropy.subtitles.entity.blot.hurt", "entity/blot/hurt1", "entity/blot/hurt2", "entity/blot/hurt3", "entity/blot/hurt4");
    public static final SoundEvent ENTITY_BLOT_DEATH = createBlockSound("entity.blot.death", "entropy.subtitles.entity.blot.death", "entity/blot/death1", "entity/blot/death2");
    public static final SoundEvent ENTITY_BLOT_CAST_SPELL = createBlockSound("entity.blot.cast_spell", "entropy.subtitles.entity.blot.cast_spell", "entity/blot/cast_spell");
    public static final SoundEvent ENTITY_BLOT_PICKUP = createBlockSound("entity.blot.pickup", "entropy.subtitles.entity.blot.pickup", "entity/blot/pickup");
    public static final SoundEvent ENTITY_BLOT_PREPARE_THROW = createBlockSound("entity.blot.prepare_throw", "entropy.subtitles.entity.blot.prepare_throw", "entity/blot/prepare_throw");
    public static final SoundEvent ENTITY_BLOT_INFLATE = createBlockSound("entity.blot.inflate", "entropy.subtitles.entity.blot.inflate", "entity/blot/inflate1", "entity/blot/inflate2");
    public static final SoundEvent ENTITY_BLOT_BURST = createBlockSound("entity.blot.burst", "entropy.subtitles.entity.blot.burst", "entity/blot/burst");
    public static final SoundEvent ENTITY_BLOT_CONVERT = createBlockSound("entity.blot.convert", "entropy.subtitles.entity.blot.convert", "entity/blot/convert1", "entity/blot/convert2");
    public static final SoundEvent BLOCK_SKULL_SUMMON = createBlockSound("block.skulls.skull_summon", "entropy.subtitles.block.skulls.skull_summon", "block/skulls/skull_summon1", "block/skulls/skull_summon2");

    public static final SoundType COFFER = blockSoundType("coffer", 3, false);
    public static final SoundEvent COFFER_OPEN = createBlockSound("block.coffer.open", "entropy.subtitles.block.coffer.open", "block/coffer/open");
    public static final SoundEvent COFFER_CLOSE = createBlockSound("block.coffer.close", "entropy.subtitles.block.coffer.close", "block/coffer/close");

    public static final SoundEvent ELECTRODE_ZAP = createBlockSound("block.electrode.zap", "entropy.subtitles.block.electrode.zap",
            "block/electrode/zap_1", "block/electrode/zap_2", "block/electrode/zap_3", "block/electrode/zap_4");
    private static final String[] ELYSIUM_PLACE_FILES = {"block/elysium/place_1", "block/elysium/place_2", "block/elysium/place_3", "block/elysium/place_4"};
    private static final String[] ELYSIUM_STEP_FILES = {"block/elysium/step_1", "block/elysium/step_2", "block/elysium/step_3",
            "block/elysium/step_4", "block/elysium/step_5", "block/elysium/step_6"};
    public static final SoundType ELYSIUM = new SoundType(1.0F, 1.0F,
            createBlockSound("block.elysium.break", "subtitles.block.generic.break", ELYSIUM_PLACE_FILES),
            createBlockSound("block.elysium.step", "subtitles.block.generic.footsteps", ELYSIUM_STEP_FILES),
            createBlockSound("block.elysium.place", "subtitles.block.generic.place", ELYSIUM_PLACE_FILES),
            createBlockSound("block.elysium.hit", "subtitles.block.generic.hit", ELYSIUM_STEP_FILES),
            createBlockSound("block.elysium.fall", "entropy.subtitles.block.elysium.fall", ELYSIUM_STEP_FILES));
    public static final SoundEvent CHEIROSIPHON_LOOP = createBlockSound("item.cheirosiphon.loop", "entropy.subtitles.item.cheirosiphon.loop",
            "item/cheirosiphon/loop");
    public static final SoundEvent CHEIROSIPHON_BLAST = createBlockSound("item.cheirosiphon.blast", "entropy.subtitles.item.cheirosiphon.blast",
            "item/cheirosiphon/blast_1", "item/cheirosiphon/blast_2", "item/cheirosiphon/blast_3", "item/cheirosiphon/blast_4");
    public static final SoundEvent CHEIROSIPHON_GHASTLY_BLAST = createBlockSound("item.cheirosiphon.ghastly_blast", "entropy.subtitles.item.cheirosiphon.ghastly_blast",
            "item/cheirosiphon/ghastly_blast_1", "item/cheirosiphon/ghastly_blast_2", "item/cheirosiphon/ghastly_blast_3");
    public static final SoundEvent GHASTLY_FIREBALL_PARRY = createBlockSound("entity.ghastly_fireball.parry", "entropy.subtitles.entity.ghastly_fireball.parry",
            "entity/ghastly_fireball/parry_1", "entity/ghastly_fireball/parry_2");

    public static final Holder.Reference<SoundEvent> DELIRIO = registerJukeBoxSong("delirio");
    public static final Holder.Reference<SoundEvent> I_WILL_NEVER_BE_ON_YOUR_SIDE_AGAIN = registerJukeBoxSong("i_will_never_be_on_your_side_again");
    public static final Holder.Reference<SoundEvent> PERFECT_FUNERAL = registerJukeBoxSong("perfect_funeral");

    public static Holder.Reference<SoundEvent> registerJukeBoxSong(String name){
        Identifier identifier = Identifier.fromNamespaceAndPath(Entropy.MOD_ID, name);
        return Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, identifier, SoundEvent.createVariableRangeEvent(identifier));
    }

    public static void zapSound(ServerLevel level, Vec3 at, float pitch) {
        level.playSound(null, at.x, at.y, at.z, EntropySounds.ELECTRODE_ZAP, SoundSource.BLOCKS, 1.0F, pitch);
    }

    private static SoundType blockSoundType(String name, int breakCount, boolean breakOnly) {
        String[] breakFiles = blockFiles(name, "break", breakCount);
        String[] stepFiles = breakOnly ? breakFiles : blockFiles(name, "step", 3);
        return new SoundType(1.0F, 1.0F,
                createBlockSound("block." + name + ".break", "subtitles.block.generic.break", breakFiles),
                createBlockSound("block." + name + ".step", "subtitles.block.generic.footsteps", stepFiles),
                createBlockSound("block." + name + ".place", "subtitles.block.generic.place", breakFiles),
                createBlockSound("block." + name + ".hit", "subtitles.block.generic.hit", stepFiles),
                createBlockSound("block." + name + ".fall", null, stepFiles));
    }

    private static String[] blockFiles(String name, String kind, int count) {
        String[] out = new String[count];
        for (int i = 0; i < count; i++) out[i] = "block/" + name + "/" + kind + (i + 1);
        return out;
    }

    private static SoundEvent createBlockSound(String path, String subtitle, String... files) {
        SoundEvent event = create(path);
        BLOCK_SOUND_DATA.put(event, new SoundData(subtitle, files));
        return event;
    }

    private static SoundEvent create(String path) {
        Identifier id = Identifier.fromNamespaceAndPath(Entropy.MOD_ID, path);

        SoundEvent soundEvent = SoundEvent.createVariableRangeEvent(id);
        SOUND_EVENTS.put(soundEvent, id);
        return soundEvent;
    }

    public static void initialize() {
        SOUND_EVENTS.forEach((soundEvent, id) -> Registry.register(BuiltInRegistries.SOUND_EVENT, id, soundEvent));
    }
}
