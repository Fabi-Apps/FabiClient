/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_3675
 *  net.minecraft.class_3675$class_306
 *  net.minecraft.class_3675$class_307
 *  net.minecraft.class_437
 */
package net.millida.mod.ui;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.millida.core.duo.DuoHooks;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.view.HudInterface;
import net.millida.core.voice.VoiceHooks;
import net.millida.core.voice.VoiceKey;
import net.millida.core.zoom.Zoom;
import net.millida.mod.Millida;
import net.millida.mod.combat.CombatGlue;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudGame;
import net.millida.mod.hud.HudSocial;
import net.millida.mod.hud.HudVersion;
import net.millida.mod.ui.HudScreen;
import net.millida.mod.voice.VoiceInput;
import net.millida.mod.voice.VoiceMutePlayer;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_437;

public final class WardrobeKey {
    private static class_304 opener;
    private static class_304 wheel;
    private static class_304 duo;
    private static class_304 duoNo;
    private static class_304 hideCosmetics;
    private static class_304 zoom;
    private static class_304 hudMenu;
    private static class_304 waypoint;
    private static class_304 voiceTalk;
    private static class_304 voiceWhisper;
    private static class_304 voiceMute;
    private static class_304 voiceDeafen;
    private static class_304 voiceMenu;
    private static class_304 voiceMutePlayer;
    private static final VoiceKey MUTE_PRESS;
    private static final VoiceKey DEAFEN_PRESS;
    private static final VoiceKey MENU_PRESS;
    private static final VoiceKey MUTE_PLAYER_PRESS;

    private WardrobeKey() {
    }

    public static void register() {
        opener = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.wardrobe", 77));
        wheel = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.emotes", 71));
        duo = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.duo_accept", 89));
        duoNo = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.duo_decline", 78));
        hideCosmetics = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.hide_cosmetics", 79));
        zoom = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.zoom", 67));
        hudMenu = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.hud", 344));
        HudHooks.menuKey(() -> WardrobeKey.boundKey(hudMenu));
        HudHooks.chatOpener(() -> class_304.method_1420((class_3675.class_306)class_3675.method_15981((String)class_310.method_1551().field_1690.field_1890.method_1428())));
        waypoint = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.waypoint", 66));
        if (VoiceHooks.available()) {
            voiceTalk = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.voice_talk", 86));
            voiceWhisper = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.voice_whisper", 90));
            voiceMute = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.voice_mute", 75));
            voiceDeafen = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.voice_deafen", 72));
            voiceMenu = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.voice_settings", 74));
            voiceMutePlayer = KeyBindingHelper.registerKeyBinding((class_304)Compat.keyMapping("key.millida.voice_mute_player", 85));
        }
        HudSocial.registerFabricChat();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (opener.method_1436()) {
                if (client.field_1755 != null || !Millida.started()) continue;
                client.method_1507((class_437)HudScreen.cosmetics());
            }
            while (wheel.method_1436()) {
                if (client.field_1755 != null || !Millida.started()) continue;
                WardrobeKey.openWheel(client);
            }
            while (duo.method_1436()) {
                if (!Millida.started()) continue;
                DuoHooks.acceptPressed();
            }
            while (duoNo.method_1436()) {
                if (!Millida.started()) continue;
                DuoHooks.declinePressed();
            }
            while (hideCosmetics.method_1436()) {
                if (!Millida.started() || client.field_1724 == null) continue;
                client.field_1724.method_7353(Compat.text(CombatGlue.toggle()), true);
            }
            Zoom.client().input(zoom.method_1434(), client.field_1755 != null || client.field_1724 == null);
            HudGame.tick(client);
            while (hudMenu.method_1436()) {
                if (client.field_1755 != null || !HudHooks.started()) continue;
                client.method_1507((class_437)new HudScreen(false));
            }
            if (client.field_1755 == null && client.field_1724 != null && client.field_1687 != null && Millida.started() && HudInterface.takeGuide()) {
                client.method_1507((class_437)HudScreen.guide());
            }
            while (waypoint.method_1436()) {
                if (client.field_1755 != null) continue;
                HudSocial.quickMark(client);
            }
            if (voiceTalk != null) {
                int press;
                boolean svcPaused = VoiceHooks.simpleVoiceChatPaused();
                boolean inputBlocked = client.field_1755 != null || !client.method_1569();
                VoiceInput.held(client.field_1755 != null, WardrobeKey.voiceHeld(client, voiceTalk, svcPaused), WardrobeKey.voiceHeld(client, voiceWhisper, svcPaused));
                for (press = WardrobeKey.voicePresses(client, voiceMute, MUTE_PRESS, svcPaused, inputBlocked); press > 0; --press) {
                    VoiceHooks.toggleMute();
                }
                for (press = WardrobeKey.voicePresses(client, voiceDeafen, DEAFEN_PRESS, svcPaused, inputBlocked); press > 0; --press) {
                    VoiceHooks.toggleDeafen();
                }
                for (press = WardrobeKey.voicePresses(client, voiceMenu, MENU_PRESS, svcPaused, inputBlocked); press > 0; --press) {
                    if (client.field_1755 != null || !Millida.started()) continue;
                    client.method_1507((class_437)HudScreen.voice());
                }
                for (press = WardrobeKey.voicePresses(client, voiceMutePlayer, MUTE_PLAYER_PRESS, svcPaused, inputBlocked); press > 0; --press) {
                    if (client.field_1755 != null || client.field_1724 == null || !VoiceMutePlayer.ready()) continue;
                    client.field_1724.method_7353(Compat.text(VoiceMutePlayer.toggleAimed()), true);
                }
            }
        });
    }

    private static void openWheel(class_310 client) {
        try {
            Class<?> screen = Class.forName("net.millida.mod.ui.EmoteWheelScreen");
            client.method_1507((class_437)screen.getDeclaredConstructor(new Class[0]).newInstance(new Object[0]));
        }
        catch (ReflectiveOperationException absent) {
            Millida.platform().logger().debug("\u041a\u043e\u043b\u0435\u0441\u0430 \u044d\u043c\u043e\u0446\u0438\u0439 \u043d\u0430 \u044d\u0442\u043e\u0439 \u0432\u0435\u0440\u0441\u0438\u0438 \u043d\u0435\u0442");
        }
        catch (LinkageError absent) {
            Millida.platform().logger().debug("\u041a\u043e\u043b\u0435\u0441\u0430 \u044d\u043c\u043e\u0446\u0438\u0439 \u043d\u0430 \u044d\u0442\u043e\u0439 \u0432\u0435\u0440\u0441\u0438\u0438 \u043d\u0435\u0442");
        }
    }

    private static boolean voiceHeld(class_310 client, class_304 mapping, boolean svcPaused) {
        class_3675.class_306 key = class_3675.method_15981((String)mapping.method_1428());
        boolean polled = VoiceKey.polled(svcPaused, key.method_1442().name(), key.method_1444());
        return VoiceKey.held(mapping.method_1434(), polled, polled && HudVersion.keyDown(client, key.method_1444()));
    }

    private static int voicePresses(class_310 client, class_304 mapping, VoiceKey press, boolean svcPaused, boolean blocked) {
        boolean polled;
        int clicks = 0;
        while (mapping.method_1436()) {
            ++clicks;
        }
        class_3675.class_306 key = class_3675.method_15981((String)mapping.method_1428());
        return press.presses(clicks, polled, (polled = VoiceKey.polled(svcPaused, key.method_1442().name(), key.method_1444())) && HudVersion.keyDown(client, key.method_1444()), blocked);
    }

    private static int boundKey(class_304 mapping) {
        class_3675.class_306 key = class_3675.method_15981((String)mapping.method_1428());
        return key.method_1442() == class_3675.class_307.field_1668 ? key.method_1444() : -1;
    }

    static {
        MUTE_PRESS = new VoiceKey();
        DEAFEN_PRESS = new VoiceKey();
        MENU_PRESS = new VoiceKey();
        MUTE_PLAYER_PRESS = new VoiceKey();
    }
}

