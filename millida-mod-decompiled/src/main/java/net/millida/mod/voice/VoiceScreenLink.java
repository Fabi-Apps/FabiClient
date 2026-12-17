/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_3675
 *  net.minecraft.class_3675$class_307
 */
package net.millida.mod.voice;

import java.util.List;
import net.millida.core.voice.MicCheck;
import net.millida.core.voice.VoiceHooks;
import net.millida.core.voice.VoicePeers;
import net.millida.mod.voice.VoiceGlue;
import net.millida.mod.voice.VoiceText;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;

final class VoiceScreenLink
implements VoiceHooks.Screen {
    VoiceScreenLink() {
    }

    @Override
    public List<? extends VoicePeers.Peer> nearby() {
        return VoiceGlue.nearby();
    }

    @Override
    public String keyName(String id, String fallback) {
        return VoiceText.keyName(id, fallback);
    }

    @Override
    public boolean rebind(String id, int code) {
        class_310 client = class_310.method_1551();
        for (class_304 key : client.field_1690.field_1839) {
            if (!id.equals(key.method_1431())) continue;
            key.method_1422(code <= 0 ? class_3675.field_16237 : VoiceScreenLink.keyboardType().method_1447(code));
            class_304.method_1426();
            client.field_1690.method_1640();
            return true;
        }
        return false;
    }

    private static class_3675.class_307 keyboardType() {
        try {
            return class_3675.class_307.valueOf((String)"KEYSYM");
        }
        catch (IllegalArgumentException renamed) {
            return class_3675.class_307.valueOf((String)"KEYBOARD");
        }
    }

    @Override
    public String reason() {
        return VoiceText.reason();
    }

    @Override
    public String fix() {
        return VoiceText.fix();
    }

    @Override
    public String micSilentHint() {
        return VoiceText.micSilentHint();
    }

    @Override
    public String checkVerdict(MicCheck.Verdict verdict) {
        return VoiceText.checkVerdict(verdict);
    }
}

