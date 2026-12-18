/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_1297
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3883
 *  net.minecraft.class_3887
 *  net.minecraft.class_4587
 *  net.minecraft.class_4608
 *  net.minecraft.class_591
 *  net.minecraft.class_630
 */
package net.millida.mod.cosmetics;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.millida.core.animation.AnimationClip;
import net.millida.core.animation.EmoteController;
import net.millida.core.animation.IdleClips;
import net.millida.core.cosmetics.CosmeticCover;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.cosmetics.EquippedCosmetic;
import net.millida.core.cosmetics.live.LiveCosmetics;
import net.millida.core.cosmetics.live.SaluteAura;
import net.millida.core.hud.visual.hand.WeaponSkins;
import net.millida.core.model.CosmeticSide;
import net.millida.core.model.PartMatrix;
import net.millida.core.model.PlayerAnchor;
import net.millida.core.particle.CosmeticParticles;
import net.millida.core.particle.EmitterSpace;
import net.millida.core.particle.ParticleSystem;
import net.millida.core.selftest.SelfTest;
import net.millida.core.skin.ArmWidth;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.core.voice.VoiceMarker;
import net.millida.mod.Millida;
import net.millida.mod.compat.Compat;
import net.millida.mod.cosmetics.CosmeticAssets;
import net.millida.mod.cosmetics.CosmeticMotion;
import net.millida.mod.emote.Emotes;
import net.millida.mod.hud.HudBaby;
import net.millida.mod.hud.HudBodyView;
import net.millida.mod.hud.HudSkinLayers;
import net.millida.mod.render.CosmeticModel;
import net.minecraft.class_10055;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1297;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3883;
import net.minecraft.class_3887;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class CosmeticRenderLayer
extends class_3887<class_10055, class_591> {
    private final CosmeticAssets assets;
    private final CosmeticMotion motion;
    public static final int FULL_LIGHT = 0xF000F0;
    private final float[] cloth = new float[3];
    private final EmitterSpace space = new EmitterSpace();
    private final VoiceMarker voiceMarker = new VoiceMarker();
    private final Map<String, class_2960> voiceIcons = new HashMap<String, class_2960>();
    private static final int BROKEN_LIMIT = 3;
    private final Map<String, Integer> broken = new HashMap<String, Integer>();
    private final double[] saluteFeet = new double[3];

    public CosmeticRenderLayer(class_3883<class_10055, class_591> context, CosmeticAssets assets, CosmeticMotion motion) {
        super(context);
        this.assets = assets;
        this.motion = motion;
    }

    public void submit(class_4587 matrices, class_11659 queue, int light, class_10055 state, float limbAngle, float limbDistance) {
        if (!Millida.started() || state.field_53333) {
            return;
        }
        UUID player = CosmeticRenderLayer.playerId(state);
        if (player == null) {
            return;
        }
        this.renderVoiceMarker(matrices, queue, player);
        HudSkinLayers.submit((class_591)this.method_17165(), state, matrices, queue, light);
        if (!Millida.settings().cosmeticsEnabled()) {
            return;
        }
        if (!Millida.settings().ownCosmeticsVisible() && CosmeticRenderLayer.isSelf(player)) {
            return;
        }
        if (CosmeticVisibility.get().hidden(player)) {
            return;
        }
        try {
            this.renderEmote(matrices, queue, light, player);
        }
        catch (RuntimeException broken) {
            ModTelemetry.error("render", broken);
        }
        CosmeticSet equipped = Millida.core().cosmetics().peek(player);
        if (equipped == null) {
            return;
        }
        List<EquippedCosmetic> active = equipped.activeAt(System.currentTimeMillis());
        if (active.isEmpty()) {
            return;
        }
        float seconds = this.motion.seconds(player);
        float step = this.motion.delta(player, seconds);
        Compat.clothLag(state, this.cloth);
        for (EquippedCosmetic worn : active) {
            if (SaluteAura.is(worn.itemId())) {
                this.saluteAt(matrices, player);
                continue;
            }
            if (this.skipBroken(worn.itemId()) || WeaponSkins.valid(worn.itemId()) || HudBodyView.hides(state, worn.slot())) continue;
            try {
                this.renderPiece(matrices, queue, light, state, worn, equipped, player, seconds, step);
                ModTelemetry.worn(worn.itemId());
            }
            catch (RuntimeException broken) {
                this.noteBroken(worn.itemId(), broken);
            }
        }
    }

    private boolean skipBroken(String itemId) {
        Integer times = itemId == null ? null : this.broken.get(itemId);
        return times != null && times >= 3;
    }

    private void noteBroken(String itemId, RuntimeException error) {
        ModTelemetry.error("render", error);
        ModTelemetry.failed(itemId);
        if (itemId != null) {
            Integer times = this.broken.get(itemId);
            int now = times == null ? 1 : times + 1;
            this.broken.put(itemId, now);
            if (now == 3) {
                Millida.platform().logger().warn("Cosmetic " + itemId + " is off for this session: " + String.valueOf(error));
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void renderEmote(class_4587 matrices, class_11659 queue, int light, UUID player) {
        if (!Millida.settings().animationsEnabled()) {
            return;
        }
        EmoteController.Playing emote = Emotes.controller().current(player);
        if (emote == null || emote.itemId() == null) {
            return;
        }
        CosmeticItem item = Millida.core().catalog().byId(emote.itemId());
        if (item == null) {
            return;
        }
        long now = System.currentTimeMillis();
        float seconds = emote.timeAt(now);
        String variant = CosmeticCover.variantOf(Millida.core().cosmetics().peek(player), item.id());
        CosmeticAssets.Asset asset = this.assets.asset(item);
        class_2960 texture = this.assets.texture(item, variant);
        if (asset == null || texture == null) {
            return;
        }
        ModTelemetry.worn(item.id());
        CosmeticModel model = asset.model(ArmWidth.slim(Millida.core().skins(), player));
        model.resetPose();
        model.textureFrame(CosmeticMotion.textureFrame(seconds), Millida.core().frames(item, variant, model.pose().mesh()));
        model.textureWidthShare(Millida.core().textureWidthShare(item, variant, model.pose().mesh()));
        matrices.method_22903();
        try {
            if (model.followsPlayer()) {
                this.attach(model, false);
            }
            model.applyAnimation(emote.clipAt(now), seconds);
            CosmeticModel.Baked baked = model.bake();
            queue.method_73483(matrices, class_12249.method_76000((class_2960)texture), (pose, consumer) -> baked.draw(pose, consumer, light, class_4608.field_21444));
            class_2960 glow = this.assets.emissive(item, variant);
            if (glow != null) {
                SelfTest.hit("glow");
                queue.method_73483(matrices, class_12249.method_76000((class_2960)glow), (pose, consumer) -> baked.draw(pose, consumer, 0xF000F0, class_4608.field_21444));
            }
            this.renderParticles(matrices, queue, asset, item, model, variant, emote.clipAt(now), seconds, emote.step(now), player);
        }
        finally {
            matrices.method_22909();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void renderPiece(class_4587 matrices, class_11659 queue, int light, class_10055 state, EquippedCosmetic worn, CosmeticSet equipped, UUID player, float seconds, float step) {
        if (worn.slot() != null && !worn.slot().rendersOnBody()) {
            return;
        }
        CosmeticItem item = Millida.core().catalog().byId(worn.itemId());
        if (item == null) {
            return;
        }
        CosmeticAssets.Asset asset = this.assets.asset(item);
        class_2960 texture = this.assets.texture(item, worn.variant());
        if (asset == null || texture == null) {
            return;
        }
        CosmeticModel model = asset.model(ArmWidth.slim(Millida.core().skins(), player));
        model.resetPose();
        for (String bone : CosmeticCover.hiddenBones(Millida.core().catalog(), equipped, item.id())) {
            model.hide(bone);
        }
        model.keepSide(CosmeticSide.chosen(model.pose().mesh().sides(), worn.side(), item.side()));
        model.textureFrame(CosmeticMotion.textureFrame(seconds), Millida.core().frames(item, worn.variant(), model.pose().mesh()));
        model.textureWidthShare(Millida.core().textureWidthShare(item, worn.variant(), model.pose().mesh()));
        matrices.method_22903();
        try {
            boolean follows = model.followsPlayer();
            if (follows) {
                this.attach(model, HudBaby.marked(state));
            } else {
                this.anchorOf(worn.slot()).method_22703(matrices);
            }
            if (Millida.settings().animationsEnabled()) {
                AnimationClip clip = IdleClips.bones(asset.animations(), CosmeticRenderLayer.idleClip(asset, item.animationId()));
                model.applyAnimation(clip, seconds);
                if (!follows) {
                    float[] sway = this.motion.sway(worn.slot(), this.cloth[0], this.cloth[1], this.cloth[2]);
                    model.addRootRotation(sway[0], sway[1], sway[2]);
                }
            } else {
                model.keepLevel(CosmeticRenderLayer.idleClip(asset, item.animationId()));
            }
            LiveCosmetics.pose(model.pose(), worn.slot(), item.id(), asset.animations(), player, this.cloth, seconds);
            CosmeticModel.Baked baked = model.bake();
            queue.method_73483(matrices, class_12249.method_76000((class_2960)texture), (pose, consumer) -> baked.draw(pose, consumer, light, class_4608.field_21444));
            class_2960 glow = this.assets.emissive(item, worn.variant());
            if (glow != null) {
                SelfTest.hit("glow");
                queue.method_73483(matrices, class_12249.method_76000((class_2960)glow), (pose, consumer) -> baked.draw(pose, consumer, 0xF000F0, class_4608.field_21444));
            }
            AnimationClip idle = CosmeticRenderLayer.idleClip(asset, item.animationId());
            this.renderParticles(matrices, queue, asset, item, model, worn.variant(), IdleClips.events(asset.animations(), idle, seconds), IdleClips.eventsTime(asset.animations(), idle, seconds), step, player);
        }
        finally {
            matrices.method_22909();
        }
    }

    private void attach(CosmeticModel model, boolean baby) {
        class_591 parent = (class_591)this.method_17165();
        model.anchor(PlayerAnchor.HEAD, CosmeticRenderLayer.anchorMatrix(parent.field_3398, baby));
        model.anchor(PlayerAnchor.BODY, CosmeticRenderLayer.anchorMatrix(parent.field_3391, baby));
        model.anchor(PlayerAnchor.LEFT_ARM, CosmeticRenderLayer.anchorMatrix(parent.field_27433, baby));
        model.anchor(PlayerAnchor.RIGHT_ARM, CosmeticRenderLayer.anchorMatrix(parent.field_3401, baby));
        model.anchor(PlayerAnchor.LEFT_LEG, CosmeticRenderLayer.anchorMatrix(parent.field_3397, baby));
        model.anchor(PlayerAnchor.RIGHT_LEG, CosmeticRenderLayer.anchorMatrix(parent.field_3392, baby));
        float[] sway = this.motion.sway(CosmeticSlot.CAPE, this.cloth[0], this.cloth[1], this.cloth[2]);
        model.anchor(PlayerAnchor.CAPE, PartMatrix.cape(CosmeticRenderLayer.anchorMatrix(parent.field_3391, baby), sway[0], sway[1], sway[2]));
    }

    private static float[] anchorMatrix(class_630 part, boolean baby) {
        if (!baby) {
            return Compat.partMatrix(part);
        }
        return PartMatrix.of(part.field_3657, part.field_3656, part.field_3655, part.field_3654, part.field_3675, part.field_3674, part.field_37938, part.field_37939, part.field_37940);
    }

    private void renderParticles(class_4587 matrices, class_11659 queue, CosmeticAssets.Asset asset, CosmeticItem item, CosmeticModel model, String variant, AnimationClip clip, float clipTime, float step, UUID player) {
        CosmeticParticles particles = this.motion.particles(player, item.id(), asset.particles());
        if (particles == null) {
            return;
        }
        Compat.worldSpace(matrices, this.space);
        particles.update(clip, clipTime, step, model.pose(), this.space);
        if (particles.idle()) {
            return;
        }
        class_2960 texture = this.assets.texture(item, variant);
        if (texture == null) {
            return;
        }
        class_4587 world = new class_4587();
        if (this.space.screen()) {
            world.method_22905(1.0f, -1.0f, 1.0f);
        }
        for (ParticleSystem system : particles.systems()) {
            system.bake(this.space);
            if (system.quadCount() == 0) continue;
            if (SelfTest.active()) {
                SelfTest.hit("particles:" + item.id());
            }
            queue.method_73483(world, class_12249.method_76000((class_2960)texture), (pose, consumer) -> Compat.drawParticles(system.vertices(), system.quadCount(), pose, consumer, 0xF000F0));
        }
    }

    static AnimationClip idleClip(CosmeticAssets.Asset asset, String declared) {
        AnimationClip named;
        if (declared != null && (named = asset.animations().get(declared)) != null) {
            return named;
        }
        Iterator<AnimationClip> iterator = asset.animations().values().iterator();
        if (iterator.hasNext()) {
            AnimationClip clip = iterator.next();
            return clip;
        }
        return null;
    }

    private class_630 anchorOf(CosmeticSlot slot) {
        class_591 model = (class_591)this.method_17165();
        return switch (slot) {
            case CosmeticSlot.HAT, CosmeticSlot.HEAD, CosmeticSlot.FACE, CosmeticSlot.EARS -> model.field_3398;
            case CosmeticSlot.HAND, CosmeticSlot.ARMS -> model.field_3401;
            case CosmeticSlot.FEET, CosmeticSlot.SHOES -> model.field_3392;
            default -> model.field_3391;
        };
    }

    static UUID playerId(class_10055 state) {
        class_310 client = class_310.method_1551();
        if (client.field_1687 == null) {
            return Millida.started() ? Millida.wardrobe().owner() : null;
        }
        class_1297 entity = client.field_1687.method_8469(state.field_53528);
        return entity == null ? null : entity.method_5667();
    }

    static boolean isSelf(UUID player) {
        class_310 client = class_310.method_1551();
        return client.field_1724 != null && client.field_1724.method_5667().equals(player);
    }

    private void renderVoiceMarker(class_4587 matrices, class_11659 queue, UUID player) {
        String icon = VoiceMarker.icon(player);
        if (icon == null || CosmeticRenderLayer.isSelf(player)) {
            return;
        }
        try {
            Compat.worldSpace(matrices, this.space);
            if (this.space.screen()) {
                return;
            }
            float[] quad = (float[])this.voiceMarker.bake(this.space).clone();
            queue.method_73483(new class_4587(), class_12249.method_76000((class_2960)this.voiceIcon(icon)), (pose, consumer) -> Compat.drawParticles(quad, 1, pose, consumer, 0xF000F0));
        }
        catch (RuntimeException broken) {
            ModTelemetry.error("render", broken);
        }
    }

    private class_2960 voiceIcon(String path) {
        class_2960 known = this.voiceIcons.get(path);
        if (known == null) {
            known = Compat.id("millida", path);
            this.voiceIcons.put(path, known);
        }
        return known;
    }

    private void saluteAt(class_4587 matrices, UUID player) {
        try {
            Compat.worldSpace(matrices, this.space);
            if (this.space.screen()) {
                return;
            }
            this.space.toWorld(0.0f, 0.0f, 0.0f, this.saluteFeet);
            SaluteAura.tick(player, this.saluteFeet[0], this.saluteFeet[1] - 1.501, this.saluteFeet[2], CosmeticRenderLayer.isSelf(player));
        }
        catch (RuntimeException broken) {
            ModTelemetry.error("render", broken);
        }
    }
    @Override
    public void method_4199(class_4587 pose, class_11659 queue, int light, class_10055 state, float f, float g) {
    }

}

