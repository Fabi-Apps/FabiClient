package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class UiAudio {
    private static final Identifier CLICK = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, "ui.click");
    private static final Identifier TOGGLE_ON = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, "ui.toggle_on");
    private static final Identifier TOGGLE_OFF = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, "ui.toggle_off");
    private static final Identifier OPEN = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, "ui.open");
    private static final Identifier CLOSE = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, "ui.close");
    private static final Identifier ERROR = Identifier.fromNamespaceAndPath(FabiClientMod.MOD_ID, "ui.error");

    private UiAudio() {}

    public static void click() { play(CLICK, 0.55f, 1.0f); }
    public static void toggle(boolean on) { play(on ? TOGGLE_ON : TOGGLE_OFF, 0.6f, on ? 1.08f : 0.94f); }
    public static void open() { play(OPEN, 0.5f, 1.0f); }
    public static void close() { play(CLOSE, 0.5f, 0.95f); }
    public static void error() { play(ERROR, 0.6f, 0.85f); }

    public static void emoteNote(String soundPath) {
        if (soundPath == null || soundPath.isBlank()) return;
        Identifier id = Identifier.tryParse(soundPath.contains(":") ? soundPath : FabiClientMod.MOD_ID + ":" + soundPath);
        if (id != null) play(id, 0.7f, 1.0f);
    }

    private static void play(Identifier id, float volume, float pitch) {
        if (!FabiClientMod.isSoundsEnabled()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getSoundManager() == null) return;
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(id), pitch, volume));
    }
}
