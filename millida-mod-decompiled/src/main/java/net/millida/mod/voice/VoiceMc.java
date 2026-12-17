/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_2588
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_320
 *  net.minecraft.class_638
 */
package net.millida.mod.voice;

import net.millida.mod.voice.VoiceChat;
import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_320;
import net.minecraft.class_638;

public final class VoiceMc {
    private VoiceMc() {
    }

    static String dimension(class_638 level) {
        return level.method_27983().method_29177().toString();
    }

    static boolean joinSession(class_310 client, String serverId) throws Exception {
        class_320 user = client.method_1548();
        String token = user.method_1674();
        if (token == null || token.isEmpty()) {
            return false;
        }
        client.method_73361().comp_837().joinServer(user.method_44717(), token, serverId);
        return true;
    }

    static String incompatibleVersion(class_2561 message) {
        if (!(message.method_10851() instanceof class_2588)) {
            return null;
        }
        class_2588 translated = (class_2588)message.method_10851();
        Object[] args = translated.method_11023();
        if (!"message.voicechat.incompatible_version".equals(translated.method_11022()) || args.length == 0) {
            return null;
        }
        return VoiceChat.argument(args[0]);
    }

    static String keyName(class_304 key) {
        return key.method_16007().getString();
    }
}

