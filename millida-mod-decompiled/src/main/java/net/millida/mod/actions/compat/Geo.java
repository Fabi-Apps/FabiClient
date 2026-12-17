/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.class_2960
 *  software.bernie.geckolib.cache.GeckoLibResources
 *  software.bernie.geckolib.cache.animation.Animation
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.loading.json.raw.Model
 *  software.bernie.geckolib.loading.object.BakedAnimations
 *  software.bernie.geckolib.loading.object.BakedModelFactory
 *  software.bernie.geckolib.loading.object.GeometryTree
 */
package net.millida.mod.actions.compat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.millida.mod.actions.bedrock.ModelLocator;
import net.minecraft.class_2960;
import software.bernie.geckolib.cache.GeckoLibResources;
import software.bernie.geckolib.cache.animation.Animation;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.loading.json.raw.Model;
import software.bernie.geckolib.loading.object.BakedAnimations;
import software.bernie.geckolib.loading.object.BakedModelFactory;
import software.bernie.geckolib.loading.object.GeometryTree;

public final class Geo {
    public static final BakedGeoModel MISSING = new BakedGeoModel(new GeoBone[0], null);
    private static final Map<BakedGeoModel, Map<String, ModelLocator>> LOCATORS = Collections.synchronizedMap(new WeakHashMap());

    private Geo() {
    }

    public static boolean missing(BakedGeoModel model) {
        return model == null || model == MISSING || model.topLevelBones().length == 0;
    }

    public static Animation animation(class_2960 file, String name) {
        BakedAnimations animations = (BakedAnimations)GeckoLibResources.getBakedAnimations().cache().get(file);
        return animations == null ? null : animations.getAnimation(name);
    }

    public static BakedGeoModel bake(JsonObject geometry, class_2960 id) {
        Model model = (Model)GeckoLibResources.GSON.fromJson((JsonElement)geometry, Model.class);
        BakedGeoModel baked = BakedModelFactory.getForNamespace((String)id.method_12836()).constructGeoModel(GeometryTree.fromModel((Model)model));
        Geo.capture(baked, geometry);
        return baked;
    }

    public static Map<String, ModelLocator> locators(BakedGeoModel model) {
        Map<String, ModelLocator> found = LOCATORS.get(model);
        return found == null ? Map.of() : found;
    }

    public static void capture(BakedGeoModel model, JsonObject json) {
        if (model == null || json == null) {
            return;
        }
        JsonElement geometries = json.get("minecraft:geometry");
        if (geometries == null || !geometries.isJsonArray() || geometries.getAsJsonArray().isEmpty()) {
            return;
        }
        JsonElement bones = geometries.getAsJsonArray().get(0).getAsJsonObject().get("bones");
        if (bones == null || !bones.isJsonArray()) {
            return;
        }
        LinkedHashMap<String, ModelLocator> out = new LinkedHashMap<String, ModelLocator>();
        float rad = (float)Math.PI / 180;
        for (JsonElement b : bones.getAsJsonArray()) {
            JsonObject bone = b.getAsJsonObject();
            JsonElement locators = bone.get("locators");
            if (locators == null || !locators.isJsonObject() || !bone.has("name")) continue;
            GeoBone parent = model.getBone(bone.get("name").getAsString()).orElse(null);
            for (Map.Entry e : locators.getAsJsonObject().entrySet()) {
                float[] offset = new float[3];
                float[] rotation = new float[3];
                if (((JsonElement)e.getValue()).isJsonArray()) {
                    Geo.read(((JsonElement)e.getValue()).getAsJsonArray(), offset);
                } else if (((JsonElement)e.getValue()).isJsonObject()) {
                    JsonObject l = ((JsonElement)e.getValue()).getAsJsonObject();
                    if (l.has("offset")) {
                        Geo.read(l.getAsJsonArray("offset"), offset);
                    }
                    if (l.has("rotation")) {
                        Geo.read(l.getAsJsonArray("rotation"), rotation);
                    }
                }
                out.put((String)e.getKey(), new ModelLocator(parent, (String)e.getKey(), -offset[0], offset[1], offset[2], -rotation[0] * rad, -rotation[1] * rad, rotation[2] * rad));
            }
        }
        if (!out.isEmpty()) {
            LOCATORS.put(model, out);
        }
    }

    private static void read(JsonArray values, float[] into) {
        for (int i = 0; i < 3 && i < values.size(); ++i) {
            into[i] = values.get(i).getAsFloat();
        }
    }
}

