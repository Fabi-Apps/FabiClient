/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonParser
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 */
package net.millida.mod.actions.bedrock;

import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.AnimationLookup;
import net.millida.mod.actions.bedrock.EntityBundle;
import net.millida.mod.actions.molang.PackSettings;
import net.millida.mod.actions.settings.Experience;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;

public final class EntityBundles {
    private static final Map<class_2960, Optional<EntityBundle>> CACHE = new HashMap<class_2960, Optional<EntityBundle>>();
    private static int seenGeneration = -1;

    private EntityBundles() {
    }

    public static synchronized EntityBundle get(String mobId, class_2960 file) {
        int generation = AnimationLookup.generation();
        if (generation != seenGeneration) {
            seenGeneration = generation;
            CACHE.clear();
            PackSettings.invalidate();
        }
        class_2960 resolved = Experience.resolve(file);
        return CACHE.computeIfAbsent(resolved, f -> Optional.ofNullable(EntityBundles.load(mobId, f))).orElse(null);
    }

    private static EntityBundle load(String mobId, class_2960 file) {
        Optional resource = class_310.method_1551().method_1478().method_14486(file);
        if (resource.isEmpty()) {
            ActionsCommon.LOGGER.error("[ans] Entity bundle {} not found: run the converter (actions-and-stuff/work/converter) for '{}'", (Object)file, (Object)mobId);
            return null;
        }
        try {
            EntityBundle var5;
            try (BufferedReader reader = ((class_3298)resource.get()).method_43039();){
                EntityBundle bundle = EntityBundle.parse(mobId, JsonParser.parseReader((Reader)reader).getAsJsonObject(), file.toString());
                ActionsCommon.LOGGER.info("[ans] Loaded {}: {} animations, {} controllers, {} render controllers", new Object[]{file, bundle.animations.size(), bundle.controllers.size(), bundle.renderControllers.size()});
                var5 = bundle;
            }
            return var5;
        }
        catch (Exception var8) {
            ActionsCommon.LOGGER.error("[ans] Could not read entity bundle {}", (Object)file, (Object)var8);
            return null;
        }
    }
}

