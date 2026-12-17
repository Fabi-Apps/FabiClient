/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 */
package net.millida.mod.actions.molang;

import java.util.function.Function;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.Node;
import net.minecraft.class_1297;
import net.minecraft.class_1309;

public final class MolangActorRef {
    private final MolangContext context;
    private final class_1297 entity;
    private final float partialTick;

    public MolangActorRef(MolangContext context, class_1297 entity, float partialTick) {
        this.context = context;
        this.entity = entity;
        this.partialTick = partialTick;
    }

    public class_1297 entity() {
        return this.entity;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    <T> T in(Function<MolangContext, T> body) {
        T var12;
        boolean set;
        MolangContext c = this.context;
        class_1297 savedActor = c.actor;
        class_1309 savedEntity = c.entity;
        float savedPartial = c.partialTick;
        boolean bl = set = savedActor == null;
        if (set) {
            class_1309 l;
            c.actor = this.entity;
            class_1297 class_12972 = this.entity;
            c.entity = class_12972 instanceof class_1309 ? (l = (class_1309)class_12972) : null;
            c.partialTick = this.partialTick;
        }
        try {
            var12 = body.apply(c);
        }
        finally {
            if (set) {
                c.actor = savedActor;
                c.entity = savedEntity;
                c.partialTick = savedPartial;
            }
        }
        return var12;
    }

    double eval(Node node) {
        return this.in(node::eval);
    }

    Object value(Node node) {
        return this.in(node::value);
    }

    Object valueOrNull(Node node) {
        return this.in(node::valueOrNull);
    }

    public String toString() {
        return "ref(" + String.valueOf(this.entity) + ")";
    }
}

