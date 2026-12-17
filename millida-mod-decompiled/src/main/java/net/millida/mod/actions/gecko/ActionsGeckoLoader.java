/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  software.bernie.geckolib.loading.math.MathValue
 *  software.bernie.geckolib.loading.math.value.Constant
 */
package net.millida.mod.actions.gecko;

import net.millida.mod.actions.gecko.MolangMathValue;
import net.millida.mod.actions.molang.Molang;
import net.millida.mod.actions.molang.MolangExpr;
import software.bernie.geckolib.loading.math.MathValue;
import software.bernie.geckolib.loading.math.value.Constant;

public final class ActionsGeckoLoader {
    private static final ThreadLocal<Boolean> PACK_FILE = ThreadLocal.withInitial(() -> Boolean.FALSE);

    private ActionsGeckoLoader() {
    }

    public static void install() {
    }

    public static void begin(boolean packFile) {
        PACK_FILE.set(packFile);
    }

    public static void end() {
        PACK_FILE.set(Boolean.FALSE);
    }

    public static boolean active() {
        return PACK_FILE.get();
    }

    public static MathValue compile(String expression) {
        if (expression.isBlank()) {
            return new Constant(0.0);
        }
        MolangExpr expr = Molang.compile(expression);
        return expr.isConstant() ? new Constant(expr.constantValue()) : new MolangMathValue(expr);
    }
}

