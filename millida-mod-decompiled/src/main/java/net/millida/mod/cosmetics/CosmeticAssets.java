/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 */
package net.millida.mod.cosmetics;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.MillidaCore;
import net.millida.core.animation.AnimationClip;
import net.millida.core.animation.EmoteSkeleton;
import net.millida.core.cosmetics.AssetRetry;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.model.BlockbenchModel;
import net.millida.core.model.CosmeticAssetCodec;
import net.millida.core.model.GeometryModel;
import net.millida.core.particle.ParticleEffect;
import net.millida.core.skin.SkinTexture;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.mod.Millida;
import net.millida.mod.render.CosmeticModel;
import net.millida.mod.skin.TextureBridge;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;

public final class CosmeticAssets {
    private final MillidaCore core;
    private final TextureBridge textures;
    private final Map<String, Asset> assets = new ConcurrentHashMap<String, Asset>();
    private final Map<String, State> states = new ConcurrentHashMap<String, State>();
    private final Map<String, String> pendingJson = new ConcurrentHashMap<String, String>();
    private final AssetRetry retry = new AssetRetry();

    public CosmeticAssets(MillidaCore core, TextureBridge textures) {
        this.core = core;
        this.textures = textures;
    }

    public String stateOf(CosmeticItem item) {
        if (item == null || item.modelId() == null) {
            return "missing";
        }
        String modelId = item.modelId();
        if (this.assets.containsKey(modelId)) {
            return "ready";
        }
        State state = this.states.get(modelId);
        if (state == State.FAILED) {
            return "failed";
        }
        this.asset(item);
        return this.assets.containsKey(modelId) ? "ready" : (this.states.get(modelId) == State.FAILED ? "failed" : "loading");
    }

    public void clear() {
        this.assets.clear();
        this.states.clear();
        this.pendingJson.clear();
        this.retry.clear();
    }

    public boolean ready(CosmeticItem item, String variant) {
        return item != null && item.modelId() != null && this.assets.containsKey(item.modelId()) && this.texture(item, variant) != null;
    }

    public class_2960 texture(CosmeticItem item) {
        return this.texture(item, null);
    }

    public class_2960 texture(CosmeticItem item, String variant) {
        if (variant != null && !variant.trim().isEmpty() && item.textureUrl(null) == null) {
            return class_2960.method_60655((String)"millida", (String)("textures/cosmetics/" + CosmeticAssets.assetName(item.modelId()) + "_" + variant.trim().toLowerCase(Locale.ROOT) + ".png"));
        }
        String url = item.textureUrl(variant);
        if (url != null && !url.trim().isEmpty()) {
            return this.textures.lookup(SkinTexture.remote(url));
        }
        class_2960 embedded = this.textures.embedded(CosmeticAssets.embeddedKey(item.modelId()));
        if (embedded != null) {
            return embedded;
        }
        return class_2960.method_60655((String)"millida", (String)("textures/cosmetics/" + CosmeticAssets.assetName(item.modelId()) + ".png"));
    }

    public class_2960 emissive(CosmeticItem item, String variant) {
        String url = item.emissiveUrl(variant);
        if (url == null || url.trim().isEmpty()) {
            return null;
        }
        return this.textures.lookup(SkinTexture.remote(url));
    }

    public Asset asset(CosmeticItem item) {
        String modelId = item.modelId();
        Asset ready = this.assets.get(modelId);
        if (ready != null) {
            return ready;
        }
        String json = this.pendingJson.remove(modelId);
        if (json != null) {
            return this.assemble(modelId, json);
        }
        if (this.states.get(modelId) == State.FAILED && this.retry.due(modelId, System.currentTimeMillis())) {
            this.states.remove(modelId, (Object)State.FAILED);
        }
        if (this.states.putIfAbsent(modelId, State.LOADING) == null) {
            Optional<String> local = CosmeticAssets.bundled(modelId);
            if (local.isPresent()) {
                this.pendingJson.put(modelId, local.get());
            } else {
                this.core.submit(() -> this.download(modelId));
            }
        }
        return null;
    }

    private void download(String modelId) {
        String body;
        String string = body = this.core.settings().cosmeticsEnabled() ? this.core.assetJson(modelId) : null;
        if (body == null) {
            this.fail(modelId);
            return;
        }
        this.pendingJson.put(modelId, body);
    }

    private Asset assemble(String modelId, String json) {
        try {
            BlockbenchModel parsed = CosmeticAssetCodec.parse(json, modelId, CosmeticAssets.shippedParticles(modelId));
            if (parsed == null) {
                this.fail(modelId);
                return null;
            }
            Asset asset = new Asset(parsed, Millida.core().catalog().extraInflate(modelId));
            if (parsed.hasTexture()) {
                this.textures.embed(CosmeticAssets.embeddedKey(modelId), parsed.texture());
            }
            this.assets.put(modelId, asset);
            this.states.remove(modelId);
            this.retry.succeeded(modelId);
            return asset;
        }
        catch (RuntimeException e) {
            this.fail(modelId);
            Millida.platform().logger().warn("Cosmetic model " + modelId + " rejected: " + String.valueOf(e));
            ModTelemetry.error("model", e);
            ModTelemetry.failed(modelId);
            return null;
        }
    }

    private void fail(String modelId) {
        this.retry.failed(modelId, System.currentTimeMillis());
        this.states.put(modelId, State.FAILED);
    }

    public static String embeddedKey(String modelId) {
        return "model/" + CosmeticAssets.assetName(modelId);
    }

    public static String assetName(String modelId) {
        return modelId == null ? "" : modelId.replace("geometry.", "");
    }

    static Optional<String> bundled(String modelId) {
        if (!modelId.matches("[A-Za-z0-9_.:-]{1,64}")) {
            return Optional.empty();
        }
        String name = CosmeticAssets.assetName(modelId);
        Optional<String> saved = CosmeticAssets.read("cosmetics/" + name + ".bbmodel");
        if (!saved.isPresent()) {
            saved = CosmeticAssets.read("cosmetics/" + name + ".json");
        }
        if (!saved.isPresent() && !name.startsWith("bundled_")) {
            saved = CosmeticAssets.read("cosmetics/bundled_" + name + ".json");
        }
        return saved;
    }

    static Optional<String> read(String path) {
        Optional<String> optional;
        block9: {
            class_2960 id = class_2960.method_60655((String)"millida", (String)path);
            Optional resource = class_310.method_1551().method_1478().method_14486(id);
            if (resource.isEmpty()) {
                return Optional.empty();
            }
            InputStream stream = ((class_3298)resource.get()).method_14482();
            try {
                optional = Optional.of(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
                if (stream == null) break block9;
            }
            catch (Throwable throwable) {
                try {
                    if (stream != null) {
                        try {
                            stream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (Exception e) {
                    return Optional.empty();
                }
            }
            stream.close();
        }
        return optional;
    }

    static String shippedParticles(String modelId) {
        if (modelId == null || !modelId.matches("[A-Za-z0-9_.:-]{1,64}")) {
            return null;
        }
        return CosmeticAssets.read("particles/" + CosmeticAssets.assetName(modelId) + ".json").orElse(null);
    }

    private static enum State {
        LOADING,
        FAILED;

    }

    public static final class Asset {
        private final CosmeticModel wide;
        private final CosmeticModel slimModel;
        private final Map<String, AnimationClip> animations;
        private final boolean ownTexture;
        private final GeometryModel source;
        private final Map<String, ParticleEffect> particles;
        private EmoteSkeleton skeleton;

        Asset(BlockbenchModel parsed, float extraInflate) {
            this.source = parsed.geometry();
            this.wide = CosmeticModel.of(parsed.geometry(), extraInflate);
            this.slimModel = parsed.hasSlimGeometry() ? CosmeticModel.of(parsed.geometry(true), extraInflate) : this.wide;
            this.animations = parsed.animations();
            this.particles = parsed.particles();
            this.ownTexture = parsed.hasTexture();
        }

        public boolean ownTexture() {
            return this.ownTexture;
        }

        public CosmeticModel model() {
            return this.wide;
        }

        public CosmeticModel model(boolean slim) {
            return slim ? this.slimModel : this.wide;
        }

        public Map<String, AnimationClip> animations() {
            return this.animations;
        }

        public Map<String, ParticleEffect> particles() {
            return this.particles;
        }

        public synchronized EmoteSkeleton skeleton() {
            if (this.skeleton == null) {
                this.skeleton = new EmoteSkeleton(this.source);
            }
            return this.skeleton;
        }
    }
}

