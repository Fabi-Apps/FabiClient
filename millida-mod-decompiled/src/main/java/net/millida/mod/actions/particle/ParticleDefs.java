/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 */
package net.millida.mod.actions.particle;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.Reader;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.AnimationLookup;
import net.millida.mod.actions.particle.ParticleDef;
import net.millida.mod.actions.settings.Experience;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;

public final class ParticleDefs {
    private static final Map<String, Optional<ParticleDef>> CACHE = new HashMap<String, Optional<ParticleDef>>();
    private static int seenGeneration = -1;
    private static String seenExperience = "";

    private ParticleDefs() {
    }

    public static synchronized ParticleDef get(String identifier) {
        int generation = AnimationLookup.generation();
        String experience = Experience.current();
        if (generation != seenGeneration || !experience.equals(seenExperience)) {
            seenGeneration = generation;
            seenExperience = experience;
            CACHE.clear();
        }
        return CACHE.computeIfAbsent(identifier.toLowerCase(Locale.ROOT), ParticleDefs::load).orElse(null);
    }

    private static Optional<ParticleDef> load(String identifier) {
        String name;
        int colon = identifier.indexOf(58);
        String ns = colon < 0 ? "minecraft" : identifier.substring(0, colon);
        class_2960 file = class_2960.method_12829((String)("ans:particle/" + ns + "/" + (name = colon < 0 ? identifier : identifier.substring(colon + 1)) + ".json"));
        if (file == null) {
            return Optional.empty();
        }
        file = Experience.resolve(file);
        Optional resource = class_310.method_1551().method_1478().method_14486(file);
        if (resource.isEmpty()) {
            ActionsCommon.LOGGER.warn("[ans] particle effect {} is not defined by the pack ({} missing); not emitted", (Object)identifier, (Object)file);
            return Optional.empty();
        }
        try {
            Optional<ParticleDef> var9;
            try (BufferedReader reader = ((class_3298)resource.get()).method_43039();){
                JsonObject root = JsonParser.parseReader((Reader)reader).getAsJsonObject();
                ParticleDef def = new ParticleDef(identifier, root);
                if (!def.unsupported().isEmpty()) {
                    ActionsCommon.LOGGER.warn("[ans] particle effect {}: unsupported components ignored: {}", (Object)identifier, def.unsupported());
                }
                var9 = Optional.of(def);
            }
            return var9;
        }
        catch (Exception var12) {
            ActionsCommon.LOGGER.error("[ans] could not read particle effect {}", (Object)file, (Object)var12);
            return Optional.empty();
        }
    }
}

