/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.actions.molang;

import net.millida.mod.actions.molang.Molang;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.Node;
import net.millida.mod.actions.molang.Nodes;

public final class MolangExpr {
    private final String source;
    private final Node root;

    MolangExpr(String source, Node root) {
        this.source = source;
        this.root = root;
    }

    public static MolangExpr constant(double v) {
        return new MolangExpr(Double.toString(v), new Nodes.Const(v));
    }

    public double eval(MolangContext c) {
        try {
            c.resetLoops();
            return this.root.eval(c);
        }
        catch (RuntimeException var3) {
            Molang.warn("Molang runtime error in \"" + this.source + "\": " + String.valueOf(var3));
            return 0.0;
        }
    }

    public Object value(MolangContext c) {
        try {
            c.resetLoops();
            return this.root.value(c);
        }
        catch (RuntimeException var3) {
            Molang.warn("Molang runtime error in \"" + this.source + "\": " + String.valueOf(var3));
            return 0.0;
        }
    }

    public void exec(MolangContext c) {
        try {
            c.resetLoops();
            this.root.exec(c);
        }
        catch (RuntimeException var3) {
            Molang.warn("Molang runtime error in \"" + this.source + "\": " + String.valueOf(var3));
        }
    }

    public boolean test(MolangContext c) {
        return Nodes.truthy(this.eval(c));
    }

    public boolean isConstant() {
        return this.root.isConstant();
    }

    public double constantValue() {
        return this.root.isConstant() ? this.root.eval(MolangContext.current()) : 0.0;
    }

    public String source() {
        return this.source;
    }

    public String toString() {
        return this.source;
    }
}

