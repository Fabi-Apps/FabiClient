/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1074
 *  net.minecraft.class_1293
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1541
 *  net.minecraft.class_1657
 *  net.minecraft.class_1735
 *  net.minecraft.class_1799
 *  net.minecraft.class_1839
 *  net.minecraft.class_2350
 *  net.minecraft.class_239
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_337
 *  net.minecraft.class_368
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_3966
 *  net.minecraft.class_634
 *  net.minecraft.class_640
 *  net.minecraft.class_642
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.UUID;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.hud.Clipboard;
import net.millida.core.hud.GameOverlays;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.WorldLook;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudAcoustics;
import net.millida.mod.hud.HudAssist;
import net.millida.mod.hud.HudFontPack;
import net.millida.mod.hud.HudFootsteps;
import net.millida.mod.hud.HudFreeLook;
import net.millida.mod.hud.HudGamma;
import net.millida.mod.hud.HudItems;
import net.millida.mod.hud.HudKeyOwners;
import net.millida.mod.hud.HudLayerCaps;
import net.millida.mod.hud.HudLeaveGuard;
import net.millida.mod.hud.HudLights;
import net.millida.mod.hud.HudSocial;
import net.millida.mod.hud.HudVersion;
import net.millida.mod.hud.HudVisuals;
import net.millida.mod.hud.HudWorld;
import net.minecraft.class_1074;
import net.minecraft.class_1293;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1541;
import net.minecraft.class_1657;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_1839;
import net.minecraft.class_2350;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_337;
import net.minecraft.class_368;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_3966;
import net.minecraft.class_634;
import net.minecraft.class_640;
import net.minecraft.class_642;
import net.minecraft.class_746;

public final class HudGame {
    private static final class_1304[] ARMOR = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
    private static boolean holdingSprint;
    private static boolean holdingSneak;
    private static boolean offered;
    private static boolean gammaOffered;
    private static final int STORAGE_FIRST_SLOT = 9;
    private static final double TNT_RANGE = 32.0;

    private HudGame() {
    }

    public static void tick(final class_310 client) {
        class_239 far;
        class_640 info;
        float chosenRain;
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return;
        }
        HudVisuals.tick(client);
        HudLights.tick(client);
        HudSocial.tick(client);
        HudAcoustics.tick(client);
        HudFootsteps.tick(client);
        HudFontPack.tick(client);
        if (!offered) {
            HudHooks.provide(HudVersion.capabilities());
            HudHooks.provide(HudLayerCaps.capabilities());
            HudHooks.provide("inventory_hud", "target_hud", "item_cooldowns", "tnt_timer");
            HudHooks.provide(HudAssist.capabilities());
            if (HudLeaveGuard.works()) {
                HudHooks.provide("leave_guard");
            }
            HudKeyOwners.offer(client);
            HudHooks.provide("saturation.food", "target_hud.gear");
            HudHooks.provide("damage_direction", "damage_numbers", "kill_feed");
            HudHooks.keys("glfw", new Hud.KeyInput(){

                @Override
                public boolean down(int code) {
                    return HudVersion.keyDown(client, code);
                }

                @Override
                public String name(int code) {
                    return KeyBinding.glfwName(code);
                }
            });
            Clipboard.use(new Clipboard.Access(){

                @Override
                public String get() {
                    return client.field_1774.method_1460();
                }

                @Override
                public void set(String text) {
                    client.field_1774.method_1455(text);
                }
            });
            offered = true;
        }
        if (!gammaOffered && HudGamma.known()) {
            HudHooks.provide("fullbright");
            gammaOffered = true;
        }
        HudSnapshot game = hud.game();
        game.clear();
        class_746 player = client.field_1724;
        game.screenOpen = HudVersion.screenOpen(client);
        game.hideGui = HudVersion.hideGui(client);
        HudAssist.screens(client, hud);
        HudFreeLook.tick(client);
        if (player == null || client.field_1687 == null) {
            hud.toggles(0, 0, true);
            HudGame.release(client);
            hud.tick(System.currentTimeMillis());
            return;
        }
        game.inWorld = true;
        long dayTime = WorldLook.dayTime();
        if (dayTime >= 0L) {
            HudWorld.dayTime(client.field_1687, dayTime);
        }
        if ((chosenRain = WorldLook.rain()) >= 0.0f) {
            client.field_1687.method_8519(chosenRain);
            client.field_1687.method_8496(WorldLook.thunder());
        }
        if (WorldLook.strikeDue()) {
            HudWorld.strike(client.field_1687, player);
        }
        game.x = player.method_23317();
        game.y = player.method_23318();
        game.z = player.method_23321();
        game.yaw = player.method_5705(1.0f);
        game.pitch = player.method_5695(1.0f);
        game.sprinting = player.method_5624();
        game.sneaking = player.method_5715();
        game.sleeping = player.method_6113();
        game.gliding = player.method_6128();
        game.canBeHurt = !player.method_68878() && !player.method_7325();
        game.health = player.method_6032();
        game.maxHealth = player.method_6063();
        game.absorption = player.method_6067();
        game.hurtTime = player.field_6235;
        game.food = player.method_7344().method_7586();
        game.saturation = player.method_7344().method_7589();
        game.attackStrength = player.method_7261(0.0f);
        game.hurtDir = HudItems.hurtDir(player);
        HudGame.use(player, game);
        HudGame.attacker(client, game);
        game.dayTime = HudVersion.dayTime(client);
        game.debugScreen = HudVersion.debugScreen(client);
        game.thirdPerson = HudVersion.thirdPerson(client);
        class_642 server = client.method_1558();
        game.server = server == null ? null : server.field_3761;
        game.dimension = Compat.dimension(client.field_1687);
        game.bossBars = GameOverlays.mapSize(GameOverlays.holder(client, class_337.class));
        game.toastBottom = GameOverlays.toastBottom(GameOverlays.accepting(client, class_368.class));
        class_634 connection = client.method_1562();
        class_640 class_6402 = info = connection == null ? null : connection.method_2871(player.method_5667());
        if (info != null) {
            game.ping = info.method_2959();
        }
        for (int i = 0; i < ARMOR.length; ++i) {
            game.armor[i] = HudGame.item(player.method_6118(ARMOR[i]));
        }
        game.mainHand = HudGame.item(player.method_6118(class_1304.field_6173));
        game.offHand = HudGame.item(player.method_6118(class_1304.field_6171));
        game.heldFood = HudItems.food(player.method_6118(class_1304.field_6173));
        if (game.heldFood == null) {
            game.heldFood = HudItems.food(player.method_6118(class_1304.field_6171));
        }
        for (class_1293 effect : player.method_6026()) {
            game.effects.add(new HudSnapshot.Effect(class_1074.method_4662((String)effect.method_5586(), (Object[])new Object[0]), effect.method_5586(), effect.method_5578(), effect.method_5584(), false));
        }
        HudGame.iconEffects(player, game);
        HashSet<String> cooling = new HashSet<String>();
        for (int i = 0; i < player.field_7498.field_7761.size(); ++i) {
            float fraction;
            int hotbar;
            class_1799 stack = ((class_1735)player.field_7498.field_7761.get(i)).method_7677();
            if (stack.method_7960()) continue;
            String id = stack.method_7909().method_7876();
            game.count(id, stack.method_7947());
            HudSnapshot.Item copied = HudGame.item(stack);
            game.kind(copied);
            int storage = i - 9;
            if (storage >= 0 && storage < game.storage.length) {
                game.storage[storage] = copied;
            }
            if ((hotbar = i - 36) >= 0 && hotbar < game.hotbar.length) {
                game.hotbar[hotbar] = HudGame.item(stack);
            }
            if (!cooling.add(id) || !((fraction = HudItems.cooldown(player, stack)) > 0.0f)) continue;
            game.cooldowns.add(new HudSnapshot.Cooldown(stack, id, stack.method_7964().getString(), fraction));
        }
        HudGame.tnt(client, player, game);
        class_239 hit = client.field_1765;
        if (hit instanceof class_3966) {
            class_1297 target = ((class_3966)hit).method_17782();
            game.aimDistance = player.method_5836(1.0f).method_1022(hit.method_17784());
            if (target instanceof class_1309) {
                game.aimHurtTime = ((class_1309)target).field_6235;
                game.aimEntity = target;
                game.aimPlayer = target instanceof class_1657;
            }
        } else if (hit != null && hit.method_17783() == class_239.class_240.field_1332) {
            game.surfaceDistance = player.method_5836(1.0f).method_1022(hit.method_17784());
            class_243 surface = hit.method_17784();
            if (hit instanceof class_3965) {
                class_2350 face = ((class_3965)hit).method_17780();
                game.surface(surface.field_1352, surface.field_1351, surface.field_1350, face.method_10148(), face.method_10164(), face.method_10165());
            }
        }
        if ((HudHooks.active("ping_marks") || HudHooks.active("shoulder_camera")) && (far = player.method_5745(256.0, 1.0f, false)) != null && far.method_17783() == class_239.class_240.field_1332) {
            class_243 at = far.method_17784();
            game.far(at.field_1352, at.field_1351, at.field_1350, player.method_5836(1.0f).method_1022(at));
        }
        HudAssist.world(client, player, game, hud);
        HudGame.keys(client, game);
        HudGame.toggles(client, hud);
        hud.pollKeys(HudVersion.screenOpen(client));
        long now = System.currentTimeMillis();
        hud.tick(now);
        HudAssist.afterTick(client, player, hud);
        HudGame.target(client, player, game, hud.tracker().lastHit(now));
        if (game.screenOpen) {
            game.self = HudGame.describe(client, (class_1309)player, true);
        }
    }

    private static void use(class_746 player, HudSnapshot game) {
        if (!player.method_6115()) {
            return;
        }
        class_1839 animation = player.method_6030().method_7976();
        game.useKind = animation instanceof Enum ? ((Enum)animation).name() : String.valueOf(animation);
        game.useTicks = player.method_6048();
        game.useDuration = game.useTicks + player.method_6014();
        game.useItem = HudGame.item(player.method_6030());
    }

    private static HudSnapshot.Target using(class_1309 living, HudSnapshot.Target target) {
        if (!living.method_6115()) {
            return target;
        }
        class_1799 stack = living.method_6030();
        class_1839 animation = stack.method_7976();
        String kind = animation instanceof Enum ? ((Enum)animation).name() : String.valueOf(animation);
        int ticks = living.method_6048();
        return target.using(kind, ticks, ticks + living.method_6014(), HudGame.item(stack));
    }

    private static void attacker(class_310 client, HudSnapshot game) {
        class_1657 attacker;
        UUID id = CosmeticVisibility.get().attacker(System.currentTimeMillis());
        class_1657 class_16572 = attacker = id == null ? null : client.field_1687.method_18470(id);
        if (attacker != null) {
            game.attackerX = attacker.method_23317();
            game.attackerZ = attacker.method_23321();
        }
    }

    private static void iconEffects(class_746 player, HudSnapshot game) {
        ArrayList<class_1293> sorted = new ArrayList<class_1293>();
        for (class_1293 effect : player.method_6026()) {
            if (!effect.method_5592()) continue;
            sorted.add(effect);
        }
        Collections.sort(sorted, Collections.reverseOrder());
        ArrayList<HudSnapshot.Effect> harmful = new ArrayList<HudSnapshot.Effect>();
        for (class_1293 effect : sorted) {
            HudSnapshot.Effect icon = new HudSnapshot.Effect(class_1074.method_4662((String)effect.method_5586(), (Object[])new Object[0]), effect.method_5586(), effect.method_5578(), effect.method_5584(), false);
            if (icon.harmful) {
                harmful.add(icon);
                continue;
            }
            game.iconEffects.add(icon);
        }
        game.iconEffects.addAll(harmful);
    }

    private static void tnt(class_310 client, class_746 player, HudSnapshot game) {
        for (class_1297 entity : client.field_1687.method_18112()) {
            double distance;
            if (!(entity instanceof class_1541) || !((distance = (double)player.method_5739(entity)) <= 32.0)) continue;
            game.tnt.add(new HudSnapshot.Tnt(distance, HudItems.fuse((class_1541)entity)));
        }
    }

    private static void target(class_310 client, class_746 player, HudSnapshot game, Object hit) {
        if (!(hit instanceof class_1309)) {
            return;
        }
        class_1309 living = (class_1309)hit;
        if (!living.method_5805() || client.field_1687.method_8469(living.method_5628()) != living) {
            return;
        }
        class_243 eyes = player.method_5836(1.0f);
        boolean visible = client.field_1687.method_17742(new class_3959(eyes, living.method_5836(1.0f), class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)player)).method_17783() == class_239.class_240.field_1333;
        game.target = HudGame.describe(client, living, visible);
    }

    private static HudSnapshot.Target describe(class_310 client, class_1309 living, boolean visible) {
        class_640 skin = null;
        class_634 connection = client.method_1562();
        if (living instanceof class_1657 && connection != null) {
            skin = connection.method_2871(living.method_5667());
        }
        HudSnapshot.Item[] worn = new HudSnapshot.Item[ARMOR.length];
        for (int i = 0; i < ARMOR.length; ++i) {
            worn[i] = HudGame.item(living.method_6118(ARMOR[i]));
        }
        return HudGame.using(living, new HudSnapshot.Target(living.method_5477().getString(), living.method_6032(), living.method_6063(), living instanceof class_1657, skin, visible, HudGame.item(living.method_6118(class_1304.field_6173)), worn, living.method_5628(), living).at(living.method_23317(), living.method_23318(), living.method_23321(), living.method_17682()));
    }

    private static HudSnapshot.Item item(class_1799 stack) {
        if (stack == null || stack.method_7960()) {
            return null;
        }
        HudSnapshot.Item item = new HudSnapshot.Item(stack, stack.method_7909().method_7876(), stack.method_7964().getString(), stack.method_7947(), stack.method_7963() ? stack.method_7919() : 0, stack.method_7963() ? stack.method_7936() : 0);
        item.rarity = stack.method_7932().name();
        item.enchanted = stack.method_7942();
        return item;
    }

    private static void keys(class_310 client, HudSnapshot game) {
        game.key(HudSnapshot.Key.FORWARD, client.field_1690.field_1894.method_1434());
        game.key(HudSnapshot.Key.BACK, client.field_1690.field_1881.method_1434());
        game.key(HudSnapshot.Key.LEFT, client.field_1690.field_1913.method_1434());
        game.key(HudSnapshot.Key.RIGHT, client.field_1690.field_1849.method_1434());
        game.key(HudSnapshot.Key.JUMP, client.field_1690.field_1903.method_1434());
        game.key(HudSnapshot.Key.SNEAK, client.field_1690.field_1832.method_1434());
        game.key(HudSnapshot.Key.SPRINT, client.field_1690.field_1867.method_1434());
        game.key(HudSnapshot.Key.ATTACK, client.field_1690.field_1886.method_1434());
        game.key(HudSnapshot.Key.USE, client.field_1690.field_1904.method_1434());
    }

    private static void toggles(class_310 client, Hud hud) {
        if (!hud.active("toggle_sprint")) {
            hud.toggles(0, 0, true);
            HudGame.release(client);
            return;
        }
        int sprintPresses = HudGame.drain(client.field_1690.field_1867);
        int sneakPresses = HudGame.drain(client.field_1690.field_1832);
        boolean[] hold = hud.toggles(sprintPresses, sneakPresses, HudVersion.screenOpen(client));
        holdingSprint = HudGame.hold(client.field_1690.field_1867, hold[0], holdingSprint);
        holdingSneak = HudGame.hold(client.field_1690.field_1832, hold[1], holdingSneak);
    }

    private static void release(class_310 client) {
        holdingSprint = HudGame.hold(client.field_1690.field_1867, false, holdingSprint);
        holdingSneak = HudGame.hold(client.field_1690.field_1832, false, holdingSneak);
    }

    private static int drain(class_304 key) {
        int presses = 0;
        while (key.method_1436()) {
            ++presses;
        }
        return presses;
    }

    private static boolean hold(class_304 key, boolean wanted, boolean holding) {
        if (wanted && !key.method_1434()) {
            key.method_23481(true);
        } else if (!wanted && holding) {
            key.method_23481(false);
        }
        return wanted;
    }

    public static void frame(class_310 client) {
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return;
        }
        boolean inGame = client.field_1724 != null && !HudVersion.screenOpen(client);
        int fps = HudVersion.fps(client);
        long now = System.currentTimeMillis();
        hud.gameFps(fps);
        ModTelemetry.fps(fps, inGame, now);
        hud.frame(System.nanoTime(), now, inGame && client.field_1690.field_1886.method_1434(), inGame && client.field_1690.field_1904.method_1434());
    }
}

