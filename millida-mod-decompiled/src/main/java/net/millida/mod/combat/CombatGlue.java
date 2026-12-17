/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1074
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_310
 *  net.minecraft.class_746
 */
package net.millida.mod.combat;

import java.util.ArrayList;
import net.millida.core.combat.CombatTracker;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.mod.combat.Swing;
import net.minecraft.class_1074;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class CombatGlue {
    private CombatGlue() {
    }

    public static void tick() {
        class_310 client = class_310.method_1551();
        class_746 self = client.field_1724;
        if (self == null || client.field_1687 == null) {
            return;
        }
        ArrayList<CombatTracker.Body> others = new ArrayList<CombatTracker.Body>();
        for (class_1657 other : client.field_1687.method_18456()) {
            if (other == self) continue;
            others.add(CombatGlue.body(other, Math.sqrt(other.method_5858((class_1297)self))));
        }
        class_1297 aimed = client.field_1692;
        CosmeticVisibility.get().observe(System.currentTimeMillis(), CombatGlue.body((class_1657)self, 0.0), aimed instanceof class_1657 ? aimed.method_5667() : null, others);
    }

    private static CombatTracker.Body body(class_1657 player, double distance) {
        return new CombatTracker.Body(player.method_5667(), distance, Swing.active((class_1309)player), Swing.progress((class_1309)player), player.field_6235);
    }

    public static String toggle() {
        boolean hidden = CosmeticVisibility.get().toggleHidden();
        return hidden ? CombatGlue.t("millida.cosmetics.hidden", "\u041a\u043e\u0441\u043c\u0435\u0442\u0438\u043a\u0430 \u0441\u043a\u0440\u044b\u0442\u0430") : CombatGlue.t("millida.cosmetics.shown", "\u041a\u043e\u0441\u043c\u0435\u0442\u0438\u043a\u0430 \u043f\u043e\u043a\u0430\u0437\u0430\u043d\u0430");
    }

    private static String t(String key, String fallback) {
        String said = class_1074.method_4662((String)key, (Object[])new Object[0]);
        return said.equals(key) ? fallback : said;
    }
}

