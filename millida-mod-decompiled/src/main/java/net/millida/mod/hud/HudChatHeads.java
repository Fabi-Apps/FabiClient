/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.class_11724
 *  net.minecraft.class_11885
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_310
 *  net.minecraft.class_5250
 *  net.minecraft.class_5348$class_5246
 *  net.minecraft.class_634
 *  net.minecraft.class_640
 *  net.minecraft.class_9296
 */
package net.millida.mod.hud;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import net.millida.core.hud.play.ChatHeads;
import net.minecraft.class_11724;
import net.minecraft.class_11885;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_5250;
import net.minecraft.class_5348;
import net.minecraft.class_634;
import net.minecraft.class_640;
import net.minecraft.class_9296;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudChatHeads {
    private static final Set<class_2561> SEEN = Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap()));
    private static GameProfile sender;

    private HudChatHeads() {
    }

    public static void sender(GameProfile profile) {
        sender = profile;
    }

    public static class_2561 seen(class_2561 message) {
        if (message != null) {
            SEEN.add(message);
        }
        return message;
    }

    public static class_2561 decorate(class_2561 message) {
        class_2561 placed;
        GameProfile profile;
        if (message == null || SEEN.contains(message)) {
            return message;
        }
        String mode = ChatHeads.chatMode();
        class_634 connection = class_310.method_1551().method_1562();
        if (mode == null || connection == null) {
            return message;
        }
        String plain = message.getString();
        GameProfile gameProfile = profile = sender != null ? sender : HudChatHeads.byName(connection, plain);
        if (profile == null) {
            return message;
        }
        class_5250 head = class_2561.method_74062((class_11724)new class_11885(class_9296.method_73307((GameProfile)profile), true));
        if ("name".equals(mode) && (placed = HudChatHeads.beforeName(message, ChatHeads.nameAt(plain, profile.name()), (class_2561)head)) != null) {
            return placed;
        }
        return class_2561.method_43473().method_10852((class_2561)head).method_27693(" ").method_10852(message);
    }

    private static GameProfile byName(class_634 connection, String plain) {
        ArrayList<String> names = new ArrayList<String>();
        class_640 info2;
        for (class_640 infoEntry : connection.method_2880()) {
            names.add(infoEntry.method_2966().name());
        }
        String name = ChatHeads.sender(plain, names);
        if (name == null) {
            return null;
        }
        info2 = connection.method_2874(name);
        return info2 == null ? null : info2.method_2966();
    }

    private static class_2561 beforeName(class_2561 message, final int at, final class_2561 head) {
        if (at < 0) {
            return null;
        }
        final class_5250 out = class_2561.method_43473();
        final int[] offset = new int[]{0};
        final boolean[] placed = new boolean[]{false};
        message.method_27658((class_5348.class_5246)new class_5348.class_5246<Object>(){

            public Optional<Object> accept(class_2583 style, String text) {
                int start = offset[0];
                offset[0] = offset[0] + text.length();
                if (!placed[0] && at >= start && at < offset[0]) {
                    out.method_10852((class_2561)class_2561.method_43470((String)text.substring(0, at - start)).method_10862(style));
                    out.method_10852(head).method_27693(" ");
                    out.method_10852((class_2561)class_2561.method_43470((String)text.substring(at - start)).method_10862(style));
                    placed[0] = true;
                } else {
                    out.method_10852((class_2561)class_2561.method_43470((String)text).method_10862(style));
                }
                return Optional.empty();
            }
        }, class_2583.field_24360);
        return placed[0] ? out : null;
    }
}

