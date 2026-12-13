package net.entropy.datagen;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class EntropyRawJsonProvider implements DataProvider {
    private final PackOutput output;

    public EntropyRawJsonProvider(FabricPackOutput output) {
        this.output = output;
    }

    private Path path(String namespace, String folder, String name) {
        return output.getOutputFolder(PackOutput.Target.DATA_PACK).resolve(namespace).resolve(folder).resolve(name + ".json");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> futures = new ArrayList<>();
        futures.add(save(cache, path("entropy", "advancement", "contract_killer"), CONTRACT_KILLER));
        futures.add(save(cache, path("enchancement", "enchantment", "beheading"), BEHEADING));
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private static CompletableFuture<?> save(CachedOutput cache, Path path, String json) {
        JsonElement element = JsonParser.parseString(json);
        return DataProvider.saveStable(cache, element, path);
    }

    @Override
    public String getName() {
        return "Entropy Raw JSON";
    }

    private static final String CONTRACT_KILLER = """
                {
                  "parent": "minecraft:adventure/root",
                  "display": {
                    "icon": { "id": "entropy:closed_contract" },
                    "title": { "translate": "advancement.entropy.contract_killer.title" },
                    "description": { "translate": "advancement.entropy.contract_killer.description" },
                    "frame": "challenge",
                    "show_toast": true,
                    "announce_to_chat": true,
                    "hidden": true
                  },
                  "criteria": {
                    "killed_signer": {
                      "trigger": "entropy:contract_signer_kill"
                    }
                  },
                  "requirements": [
                    ["killed_signer"]
                  ]
                }
            """;

    private static final String BEHEADING = """
                {
                  "fabric:load_conditions": [
                    { "condition": "fabric:all_mods_loaded", "values": ["enchancement"] }
                  ],
                  "anvil_cost": 2,
                  "description": {
                    "translate": "enchantment.enchancement.beheading"
                  },
                  "effects": {
                    "enchancement:head_drops": [
                      {
                        "effect": {
                          "type": "minecraft:add",
                          "value": {
                            "type": "minecraft:linear",
                            "base": 0.5,
                            "per_level_above_first": 0.5
                          }
                        },
                        "enchanted": "attacker",
                        "requirements": {
                          "condition": "minecraft:entity_properties",
                          "entity": "attacker",
                          "predicate": {
                            "minecraft:entity_type": "minecraft:player"
                          }
                        }
                      }
                    ],
                    "enchancement:headshot": [
                      {
                        "effect": {
                          "type": "minecraft:add",
                          "value": {
                            "type": "minecraft:linear",
                            "base": 1.5,
                            "per_level_above_first": 1.5
                          }
                        }
                      }
                    ]
                  },
                  "max_cost": {
                    "base": 40,
                    "per_level_above_first": 10
                  },
                  "max_level": 2,
                  "min_cost": {
                    "base": 10,
                    "per_level_above_first": 10
                  },
                  "slots": [
                    "mainhand"
                  ],
                  "supported_items": "#entropy:beheading_items",
                  "weight": 5
                }
            """;
}