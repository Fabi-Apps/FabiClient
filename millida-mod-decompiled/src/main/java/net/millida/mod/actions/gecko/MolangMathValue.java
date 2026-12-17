/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  software.bernie.geckolib.animation.state.ControllerState
 *  software.bernie.geckolib.loading.math.MathValue
 */
package net.millida.mod.actions.gecko;

import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangExpr;
import software.bernie.geckolib.animation.state.ControllerState;
import software.bernie.geckolib.loading.math.MathValue;

public record MolangMathValue(MolangExpr expr) implements MathValue
{
    public double get(ControllerState controllerState) {
        return this.expr.eval(MolangContext.current());
    }

    public boolean isMutable() {
        return true;
    }

    @Override
    public String toString() {
        return "molang(" + this.expr.source() + ")";
    }
}

