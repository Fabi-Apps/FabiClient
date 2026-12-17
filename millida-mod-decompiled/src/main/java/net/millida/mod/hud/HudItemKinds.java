/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1935
 */
package net.millida.mod.hud;

import java.util.HashMap;
import java.util.Map;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.party.PartyCodec;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;

public final class HudItemKinds {
    private static final Map<String, class_1799> STACKS = new HashMap<String, class_1799>();
    private static Map<String, class_1792> byKey;

    private HudItemKinds() {
    }

    public static Object stack(String resource) {
        if (resource == null || resource.isEmpty()) {
            return null;
        }
        class_1799 cached = STACKS.get(resource);
        if (cached != null) {
            return cached;
        }
        class_1792 item = HudItemKinds.kinds().get(PartyCodec.gameIdOf(resource));
        if (item == null) {
            return null;
        }
        class_1799 built = new class_1799((class_1935)item);
        STACKS.put(resource, built);
        return built;
    }

    private static Map<String, class_1792> kinds() {
        if (byKey == null) {
            class_1792 item;
            HashMap<String, class_1792> found = new HashMap<String, class_1792>();
            int id = 1;
            while ((item = class_1792.method_7875((int)id)) != null && item != class_1802.field_8162) {
                String key = HudSnapshot.itemId(item.method_7876());
                if (!key.isEmpty() && !found.containsKey(key)) {
                    found.put(key, item);
                }
                ++id;
            }
            byKey = found;
        }
        return byKey;
    }
}

