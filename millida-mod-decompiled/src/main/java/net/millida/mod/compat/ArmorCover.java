/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10055
 *  net.minecraft.class_1297
 *  net.minecraft.class_310
 */
package net.millida.mod.compat;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import net.millida.core.cosmetics.ArmorHiding;
import net.millida.core.cosmetics.ArmorPart;
import net.millida.core.cosmetics.CosmeticCover;
import net.millida.mod.Millida;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_1297;
import net.minecraft.class_310;

public final class ArmorCover {
    private ArmorCover() {
    }

    public static Set<ArmorPart> hiddenOn(class_10017 state) {
        if (!(state instanceof class_10055) || !Millida.started()) {
            return Collections.emptySet();
        }
        UUID id = ArmorCover.playerId((class_10055)state);
        if (id == null) {
            return Collections.emptySet();
        }
        return ArmorHiding.resolve(id, CosmeticCover.hiddenArmor(Millida.core().catalog(), Millida.core().cosmetics().peek(id)));
    }

    private static UUID playerId(class_10055 state) {
        class_310 client = class_310.method_1551();
        if (client.field_1687 == null) {
            return Millida.wardrobe().owner();
        }
        class_1297 entity = client.field_1687.method_8469(state.field_53528);
        return entity == null ? null : entity.method_5667();
    }
}

