package com.panda.commonground.mapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biomes;
import org.junit.jupiter.api.Test;

/** The presets in the jar, against this Minecraft's own biomes. Most of their mods can't be installed to try them. */
class ShippedPresetsTest {
    private static Map<String, JsonObject> shipped() throws Exception {
        Path folder = Path.of(ShippedPresetsTest.class.getResource("/data/commonground/commonground/preset/terralith.json").toURI()).getParent();
        Map<String, JsonObject> out = new TreeMap<>();
        try (var files = Files.list(folder)) {
            for (Path file : files.toList()) {
                try (Reader reader = Files.newBufferedReader(file)) {
                    out.put(file.getFileName().toString(), JsonParser.parseReader(reader).getAsJsonObject());
                }
            }
        }
        return out;
    }

    private static Set<String> vanilla() throws Exception {
        Set<String> out = new HashSet<>();
        for (var field : Biomes.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.get(null) instanceof ResourceKey<?> key) out.add(key.identifier().toString());
        }
        return out;
    }

    @Test
    void everyTargetIsAVanillaBiome() throws Exception {
        Set<String> vanilla = vanilla();
        assertTrue(vanilla.contains("minecraft:plains") && vanilla.size() > 60, "vanilla " + vanilla);
        List<String> wrong = new ArrayList<>();
        for (var file : shipped().entrySet()) {
            List<String> errors = new ArrayList<>();
            Presets.mappings(file.getKey(), file.getValue(), errors).forEach((source, targets) -> targets.stream()
                    .filter(t -> !vanilla.contains(t)).forEach(t -> wrong.add(file.getKey() + ": " + source + " = " + t)));
            wrong.addAll(errors);
        }
        assertEquals(List.of(), wrong);
    }

    @Test
    void everySourceIsOneModsOwnBiomeAndInOnePreset() throws Exception {
        List<String> wrong = new ArrayList<>();
        Map<String, String> owner = new HashMap<>();
        for (var file : shipped().entrySet()) {
            String mod = file.getValue().get("mod").getAsString();
            for (String source : file.getValue().getAsJsonObject("mappings").keySet()) {
                Identifier id = Identifier.tryParse(source);
                if (id == null || !id.getNamespace().equals(mod) || mod.equals("minecraft")) wrong.add(file.getKey() + ": " + source);
                String other = owner.put(source, file.getKey());
                if (other != null) wrong.add(source + " in " + other + " and " + file.getKey());
            }
        }
        assertEquals(List.of(), wrong);
        assertTrue(owner.size() > 700, "biomes " + owner.size());
    }
}
