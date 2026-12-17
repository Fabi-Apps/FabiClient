/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 */
package net.millida.mod.hud;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.millida.core.hud.ChatStamp;
import net.millida.mod.compat.Compat;
import net.minecraft.class_2561;

public final class HudChat {
    private static final Set<class_2561> STAMPED = Collections.newSetFromMap(Collections.synchronizedMap(new WeakHashMap()));

    private HudChat() {
    }

    public static class_2561 stamp(class_2561 message) {
        if (message == null || STAMPED.contains(message)) {
            return message;
        }
        String prefix = ChatStamp.prefix(System.currentTimeMillis());
        if (prefix == null) {
            return message;
        }
        class_2561 stamped = Compat.prefixed(prefix, message);
        STAMPED.add(stamped);
        return stamped;
    }
}

