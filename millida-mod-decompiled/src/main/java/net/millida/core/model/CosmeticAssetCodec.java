/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.Collections;
import java.util.Map;
import net.millida.core.animation.AnimationClip;
import net.millida.core.animation.AnimationCodec;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.model.BlockbenchCodec;
import net.millida.core.model.BlockbenchModel;
import net.millida.core.model.GeometryCodec;
import net.millida.core.model.GeometryModel;
import net.millida.core.particle.ParticleCodec;
import net.millida.core.particle.ParticleEffect;

public final class CosmeticAssetCodec {
    private CosmeticAssetCodec() {
    }

    public static BlockbenchModel parse(String json, String identifier) {
        return CosmeticAssetCodec.parse(json, identifier, null);
    }

    public static BlockbenchModel parse(String json, String identifier, String shippedParticles) {
        Map<String, ParticleEffect> particles;
        GeometryModel geometry;
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        if (BlockbenchCodec.looksLikeBbmodel(json)) {
            return BlockbenchCodec.parse(json, identifier);
        }
        JsonValue root = Json.parse(json);
        String geometryJson = json;
        String slimJson = null;
        String animationJson = null;
        if (root.isObject()) {
            if (root.has("geometry")) {
                geometryJson = root.get("geometry").toJson();
                if (root.has("geometrySlim")) {
                    slimJson = root.get("geometrySlim").toJson();
                }
                if (root.has("animations")) {
                    animationJson = "{\"animations\":" + root.get("animations").toJson() + "}";
                }
            } else if (root.has("animations")) {
                animationJson = json;
            }
        }
        if ((geometry = GeometryCodec.parseSingle(geometryJson)) == null) {
            return null;
        }
        GeometryModel slim = slimJson == null ? null : GeometryCodec.parseSingle(slimJson);
        Map<String, AnimationClip> clips = animationJson == null ? Collections.emptyMap() : AnimationCodec.parse(animationJson);
        Map<String, ParticleEffect> map = particles = root.isObject() ? ParticleCodec.parseAll(root.get("particles")) : Collections.emptyMap();
        if (particles.isEmpty() && shippedParticles != null && !shippedParticles.trim().isEmpty()) {
            particles = ParticleCodec.parseAll(Json.parse(shippedParticles));
        }
        return new BlockbenchModel(geometry, slim, clips, particles, null);
    }
}

