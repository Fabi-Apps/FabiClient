/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 */
package net.millida.mod.actions.molang;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.ToDoubleFunction;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.molang.MolangScope;
import net.millida.mod.actions.molang.MolangVars;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class EngineVariables {
    private static final List<Var> GLOBAL = new CopyOnWriteArrayList<Var>();
    private static final Map<class_1299<?>, List<Var>> PER_TYPE = new ConcurrentHashMap();

    private EngineVariables() {
    }

    private static int slot(String name) {
        return MolangVars.id(name.replaceFirst("^(variable|v)\\.", "").toLowerCase(Locale.ROOT));
    }

    public static void register(String name, Provider provider) {
        int slot = EngineVariables.slot(name);
        GLOBAL.removeIf(v -> v.slot == slot);
        GLOBAL.add(new Var(slot, (e, pt) -> {
            double d;
            if (e instanceof class_1309) {
                class_1309 l = (class_1309)e;
                d = provider.value(l, pt);
            } else {
                d = 0.0;
            }
            return d;
        }));
    }

    public static <E extends class_1297> void registerFor(class_1299<E> type, String name, ToDoubleFunction<E> fn) {
        int slot = EngineVariables.slot(name);
        List list = PER_TYPE.computeIfAbsent(type, var0x -> new CopyOnWriteArrayList());
        list.removeIf(v -> ((Var)v).slot == slot);
        list.add(new Var(slot, (e, var2x) -> fn.applyAsDouble((E)e)));
    }

    public static void apply(class_1297 entity, float partialTick, MolangScope vars) {
        if (entity instanceof class_1309) {
            class_1309 living = (class_1309)entity;
            EngineVariables.apply(living, partialTick, vars);
        } else {
            List<Var> own = PER_TYPE.get(entity.method_5864());
            if (own != null) {
                for (Var v : own) {
                    vars.set(v.slot, v.provider.value(entity, partialTick));
                }
            }
        }
    }

    public static <E extends class_1297> void registerForPartial(class_1299<E> type, String name, PartialProvider<E> fn) {
        int slot = EngineVariables.slot(name);
        List list = PER_TYPE.computeIfAbsent(type, var0x -> new CopyOnWriteArrayList());
        list.removeIf(v -> ((Var)v).slot == slot);
        list.add(new Var(slot, (e, pt) -> fn.value((E)e, pt)));
    }

    public static void apply(class_1309 entity, float partialTick, MolangScope vars) {
        List<Var> own = PER_TYPE.get(entity.method_5864());
        for (Var v : GLOBAL) {
            if (own != null && EngineVariables.overridden(own, v.slot)) continue;
            vars.set(v.slot, v.provider.value((class_1297)entity, partialTick));
        }
        if (own != null) {
            for (Var vx : own) {
                vars.set(vx.slot, vx.provider.value((class_1297)entity, partialTick));
            }
        }
    }

    private static boolean overridden(List<Var> own, int slot) {
        for (Var v : own) {
            if (v.slot != slot) continue;
            return true;
        }
        return false;
    }

    static {
        EngineVariables.register("attack_time", Gfx::swingProgress);
    }

    private record Var(int slot, AnyProvider provider) {
    }

    @FunctionalInterface
    public static interface Provider {
        public double value(class_1309 var1, float var2);
    }

    private static interface AnyProvider {
        public double value(class_1297 var1, float var2);
    }

    public static interface PartialProvider<E extends class_1297> {
        public double value(E var1, float var2);
    }
}

