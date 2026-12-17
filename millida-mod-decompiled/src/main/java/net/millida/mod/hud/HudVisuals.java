/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_3966
 *  net.minecraft.class_4608
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.WorldLook;
import net.millida.core.hud.visual.FeatureLook;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.VisualFrame;
import net.millida.core.hud.visual.world.WaterDepth;
import net.millida.core.rewind.ClipRecorder;
import net.millida.core.sound.AmbientSounds;
import net.millida.mod.combat.Swing;
import net.millida.mod.hud.HudFxFeed;
import net.millida.mod.hud.HudOverlayPaint;
import net.millida.mod.hud.HudVersion;
import net.millida.mod.hud.HudVisualCaps;
import net.millida.mod.hud.HudWorld;
import net.millida.mod.hud.HudWorldProbe;
import net.millida.mod.mixin.HudGroundAccessor;
import net.millida.mod.mixin.HudOverlayAccessor;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_4608;
import net.minecraft.class_638;
import net.minecraft.class_746;

public final class HudVisuals {
    private static final VisualFrame FRAME = new VisualFrame();
    private static final int OVERLAY_SIZE = 16;
    private static final int HURT_ROWS = 8;
    private static boolean offered;
    private static boolean soundsOffered;
    private static boolean killcamOffered;
    private static int painted;
    private static boolean handSeen;
    private static boolean freeLookSeen;
    private static boolean timeSeen;
    private static boolean aspectSeen;
    private static boolean atmosphereSeen;

    private HudVisuals() {
    }

    public static void tick(class_310 client) {
        int watched;
        if (!HudHooks.started()) {
            return;
        }
        if (!offered) {
            HudHooks.provide("visual.particles", "visual.combat", "visual.item_physics", "hit_color", "block_outline");
            HudHooks.provide(HudVisualCaps.capabilities());
            VisualEffects.client().surroundings(new HudWorldProbe());
            HudHooks.provide("visual.world");
            HudHooks.provide("visual.block_events", "visual.crystal_model");
            if (WaterDepth.vanillaMesher()) {
                HudHooks.provide("visual.water_depth");
            }
            if (WaterDepth.vanillaMesher()) {
                HudHooks.provide("visual.chunk_fade");
            }
            offered = true;
        }
        if (!soundsOffered && AmbientSounds.available()) {
            HudHooks.provide("visual.ambient_sounds");
            soundsOffered = true;
        }
        if (!killcamOffered && ClipRecorder.available()) {
            HudHooks.provide("visual.killcam");
            killcamOffered = true;
        }
        HudVisuals.hurtColor(client);
        VisualEffects effects = VisualEffects.client();
        VisualFrame frame = FRAME;
        frame.clear();
        long now = System.currentTimeMillis();
        class_746 player = client.field_1724;
        class_638 level = client.field_1687;
        if (player == null || level == null) {
            effects.prepare(frame, now);
            effects.tick(frame, now);
            return;
        }
        frame.inWorld = true;
        frame.thirdPerson = HudVersion.thirdPerson(client);
        frame.paused = client.method_1493();
        frame.x = player.method_23317();
        frame.y = player.method_23318();
        frame.z = player.method_23321();
        frame.height = player.method_17682();
        frame.bodyYaw = player.field_6283;
        frame.motionY = player.method_18798().field_1351;
        frame.fallDistance = player.field_6017;
        frame.jumpKey = client.field_1690.field_1903.method_1434();
        frame.inFluid = player.method_5799() || player.method_5771();
        frame.onGround = ((HudGroundAccessor)player).millida$onGround();
        frame.sprinting = player.method_5624();
        frame.swimming = player.method_5681() || player.method_6128() || player.method_5765();
        frame.dayTime = HudVersion.dayTime(client);
        frame.raining = level.method_8419();
        frame.rainLevel = level.method_8430(1.0f);
        frame.thunderLevel = level.method_8478(1.0f);
        if (WorldLook.millidaLook()) {
            frame.falls = HudWorld.falls(level, player);
        }
        frame.swingStarted = Swing.active((class_1309)player) && Swing.progress((class_1309)player) == 0;
        class_239 hit = client.field_1765;
        if (hit instanceof class_3966) {
            frame.aimedId = ((class_3966)hit).method_17782().method_5628();
        }
        if ((watched = effects.prepare(frame, now)) != -1) {
            HudVisuals.describe(level, player, level.method_8469(watched), frame.target);
        }
        effects.tick(frame, now);
        HudFxFeed.tick(level, player, now);
    }

    private static void hurtColor(class_310 client) {
        int wanted = FeatureLook.hurtColor();
        if (wanted == painted) {
            return;
        }
        class_4608 overlay = client.field_1773.method_22975();
        class_1043 texture = ((HudOverlayAccessor)overlay).millida$texture();
        class_1011 image = texture.method_4525();
        if (image == null) {
            return;
        }
        for (int y = 0; y < 8; ++y) {
            for (int x = 0; x < 16; ++x) {
                HudOverlayPaint.pixel(image, x, y, wanted);
            }
        }
        texture.method_4524();
        painted = wanted;
    }

    private static void describe(class_638 level, class_746 player, class_1297 entity, VisualFrame.Target target) {
        if (entity == null || entity.method_5756((class_1657)player)) {
            return;
        }
        target.present = true;
        target.x = entity.method_23317();
        target.y = entity.method_23318();
        target.z = entity.method_23321();
        target.width = entity.method_17681();
        target.height = entity.method_17682();
        target.player = entity instanceof class_1657;
        if (entity instanceof class_1309) {
            class_1309 living = (class_1309)entity;
            target.hurtTime = living.field_6235;
            target.dead = living.method_6032() <= 0.0f || !living.method_5805();
            target.blocking = living.method_6039();
        } else {
            boolean bl = target.dead = !entity.method_5805();
        }
        if (VisualEffects.sightWanted() && !target.dead) {
            target.inSight = HudVisuals.sight(level, player, entity);
        }
    }

    private static boolean sight(class_638 level, class_746 player, class_1297 entity) {
        class_243 middle;
        class_243 eyes = player.method_5836(1.0f);
        class_3965 result = level.method_17742(new class_3959(eyes, middle = new class_243(entity.method_23317(), entity.method_23318() + (double)entity.method_17682() * 0.5, entity.method_23321()), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)player));
        return result.method_17783() == class_239.class_240.field_1333;
    }

    public static void handSeen() {
        if (!handSeen && HudHooks.started()) {
            handSeen = true;
            HudHooks.provide("visual.hand", "low_shield", "old_animations", "visual.eating");
        }
    }

    public static void freeLookSeen() {
        if (!freeLookSeen && HudHooks.started()) {
            freeLookSeen = true;
            HudHooks.provide("freelook");
        }
    }

    public static void timeSeen() {
        if (!timeSeen && HudHooks.started()) {
            timeSeen = true;
            HudHooks.provide("time_changer");
        }
    }

    public static void aspectSeen() {
        if (!aspectSeen && HudHooks.started()) {
            aspectSeen = true;
            HudHooks.provide("visual.aspect");
        }
    }

    public static void atmosphereSeen() {
        if (!atmosphereSeen && HudHooks.started()) {
            atmosphereSeen = true;
            HudHooks.provide("visual.atmosphere");
        }
    }

    public static float stretch() {
        class_310 client = class_310.method_1551();
        return VisualEffects.aspectStretch(client.method_22683().method_4489(), client.method_22683().method_4506());
    }

    static {
        painted = -1291911168;
    }
}

