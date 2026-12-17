/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.actions.tune;

import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.molang.MolangScope;
import net.millida.mod.actions.molang.MolangVars;

public final class HeldArmor {
    private static final String VAR = System.getProperty("ans.heldArmorVar", "apeeop");
    private static int id = -1;

    private HeldArmor() {
    }

    public static boolean active(EntityRuntime var0) {
        MolangScope var1;
        if (var0 == null) {
            return false;
        }
        if (id < 0) {
            id = MolangVars.id(VAR);
        }
        return (var1 = var0.variables()).isDefined(id) && var1.getNum(id) != 0.0;
    }
}

