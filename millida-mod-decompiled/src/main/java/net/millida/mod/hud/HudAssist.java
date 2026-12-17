/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1735
 *  net.minecraft.class_1799
 *  net.minecraft.class_1935
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_2680
 *  net.minecraft.class_310
 *  net.minecraft.class_3965
 *  net.minecraft.class_3966
 *  net.minecraft.class_418
 *  net.minecraft.class_419
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 *  net.minecraft.class_500
 *  net.minecraft.class_642
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.play.GuiZoom;
import net.millida.core.hud.play.PlayTweaks;
import net.millida.core.hud.visual.pose.BodyView;
import net.millida.core.party.PartyFollow;
import net.millida.mod.hud.HudClientTweaks;
import net.millida.mod.hud.HudConnect;
import net.millida.mod.hud.HudLeaveGuard;
import net.millida.mod.hud.HudMapProbe;
import net.millida.mod.hud.HudScreens;
import net.millida.mod.hud.HudUtilities;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_1935;
import net.minecraft.class_239;
import net.minecraft.class_2680;
import net.minecraft.class_310;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_418;
import net.minecraft.class_419;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_500;
import net.minecraft.class_642;
import net.minecraft.class_746;

public final class HudAssist {
    static final int HOTBAR_FIRST_SLOT = 36;
    static final int HOTBAR = 9;
    static final long SETTLED_MILLIS = 10000L;
    private static long deathSeenAt = -1L;
    private static long droppedAt = -1L;
    private static class_642 lastServer;
    private static int attempts;
    private static long joinedAt;

    private HudAssist() {
    }

    public static String[] capabilities() {
        return new String[]{"waila", "pack_display", "totem_tracker", "auto_respawn", "auto_reconnect", "chunk_borders", "particle_changer", "minimap", "party.follow", "gui_zoom"};
    }

    public static int selectedSlot(class_746 player) {
        class_1799 held = player.method_6118(class_1304.field_6173);
        if (held.method_7960()) {
            return -1;
        }
        for (int i = 0; i < 9; ++i) {
            if (((class_1735)player.field_7498.field_7761.get(36 + i)).method_7677() != held) continue;
            return i;
        }
        return -1;
    }

    public static boolean dropLocked(Object entity) {
        class_310 client = class_310.method_1551();
        return entity == client.field_1724 && client.field_1724 != null && PlayTweaks.slotLocked(HudAssist.selectedSlot(client.field_1724));
    }

    public static boolean nameShown(Object entity, boolean shown) {
        boolean own;
        class_310 client = class_310.method_1551();
        boolean bl = own = entity == client.field_1724;
        if (entity instanceof class_1657 && PlayTweaks.hidesName(own)) {
            return false;
        }
        return shown || own && HudHooks.active("own_nametag") && !BodyView.drawn();
    }

    static boolean playerPack(String id) {
        return id != null && (id.startsWith("file/") || id.equals("server") || id.startsWith("server/") || id.equals("programmer_art") || id.equals("high_contrast"));
    }

    static void world(class_310 client, class_746 player, HudSnapshot game, Hud hud) {
        game.selectedSlot = HudAssist.selectedSlot(player);
        if (hud.active("waila")) {
            game.look = HudAssist.look(client, player);
        }
        if (hud.active("pack_display")) {
            HudScreens.packs(client, game.packs);
        }
        HudMapProbe.tick(client, player);
        class_642 server = client.method_1558();
        if (server != null) {
            lastServer = server;
        }
        long now = System.currentTimeMillis();
        if (joinedAt < 0L) {
            joinedAt = now;
        } else if (now - joinedAt > 10000L) {
            attempts = 0;
        }
    }

    static void afterTick(class_310 client, class_746 player, Hud hud) {
        Object hit = hud.tracker().landedThisTick();
        if (!(hit instanceof class_1297) || !PlayTweaks.particleChanger()) {
            return;
        }
        class_1297 target = (class_1297)hit;
        int bursts = PlayTweaks.particleBursts();
        for (int i = 0; i < bursts; ++i) {
            if (PlayTweaks.sharpnessAlways()) {
                player.method_7304(target);
            }
            if (!PlayTweaks.critsAlways()) continue;
            player.method_7277(target);
        }
    }

    private static HudSnapshot.Look look(class_310 client, class_746 player) {
        class_239 hit = client.field_1765;
        if (hit instanceof class_3966) {
            class_1297 entity = ((class_3966)hit).method_17782();
            if (entity.method_5756((class_1657)player)) {
                return null;
            }
            if (entity instanceof class_1309) {
                class_1309 living = (class_1309)entity;
                return new HudSnapshot.Look(entity.method_5477().getString(), null, true, living.method_6032(), living.method_6063());
            }
            return new HudSnapshot.Look(entity.method_5477().getString(), null, false, 0.0f, 1.0f);
        }
        if (hit instanceof class_3965 && hit.method_17783() == class_239.class_240.field_1332) {
            class_2680 state = client.field_1687.method_8320(((class_3965)hit).method_17777());
            if (state.method_26215()) {
                return null;
            }
            class_1799 stack = new class_1799((class_1935)state.method_26204());
            return new HudSnapshot.Look(state.method_26204().method_9518().getString(), stack.method_7960() ? null : stack, false, 0.0f, 1.0f);
        }
        return null;
    }

    static void screens(class_310 client, Hud hud) {
        HudUtilities.tick(client);
        HudScreens.chunkBorders(client, hud.active("chunk_borders") && client.field_1687 != null);
        class_437 screen = HudScreens.current(client);
        long now = System.currentTimeMillis();
        HudAssist.respawn(client, screen, now);
        HudAssist.reconnect(client, hud, screen, now);
        HudAssist.follow(client);
        HudLeaveGuard.tick(screen);
        int zoom = GuiZoom.client().poll();
        if (zoom != 0) {
            HudClientTweaks.stepGuiScale(client, zoom);
        }
    }

    private static void follow(class_310 client) {
        class_642 server;
        String address = PartyFollow.client().takeConnect();
        if (address == null) {
            return;
        }
        class_500 back = new class_500((class_437)new class_442());
        lastServer = server = HudConnect.server(address, address);
        attempts = 0;
        HudConnect.leave(client, (class_437)back);
        HudConnect.connect(client, (class_437)back, server);
    }

    private static void respawn(class_310 client, class_437 screen, long now) {
        long delay = PlayTweaks.respawnDelayMillis();
        class_746 player = client.field_1724;
        if (delay < 0L || !(screen instanceof class_418) || player == null || client.field_1687 == null || client.field_1687.method_28104().method_152()) {
            deathSeenAt = -1L;
            return;
        }
        if (deathSeenAt < 0L) {
            deathSeenAt = now;
        }
        if (now - deathSeenAt >= delay) {
            deathSeenAt = -1L;
            player.method_7331();
            HudScreens.open(client, null);
        }
    }

    private static void reconnect(class_310 client, Hud hud, class_437 screen, long now) {
        if (client.field_1687 != null) {
            droppedAt = -1L;
            return;
        }
        joinedAt = -1L;
        if (screen instanceof class_442 || screen instanceof class_500) {
            lastServer = null;
            attempts = 0;
        }
        if (!(screen instanceof class_419) || lastServer == null || !hud.active("auto_reconnect") || attempts >= HudHooks.integer("auto_reconnect", "attempts", 3)) {
            droppedAt = -1L;
            return;
        }
        if (droppedAt < 0L) {
            droppedAt = now;
        }
        if (now - droppedAt >= (long)HudHooks.integer("auto_reconnect", "delay", 5) * 1000L) {
            droppedAt = -1L;
            ++attempts;
            HudConnect.connect(client, (class_437)new class_500((class_437)new class_442()), lastServer);
        }
    }

    static {
        joinedAt = -1L;
    }
}

