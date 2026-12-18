/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 */
package net.millida.mod.actions.molang;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import net.millida.mod.actions.molang.Molang;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.Node;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class MolangQueries {
    private static final Map<String, Factory> FACTORIES = new ConcurrentHashMap<String, Factory>();
    private static final Set<String> STRING_QUERIES = ConcurrentHashMap.newKeySet();
    private static final Map<String, Map<class_1299<?>, Factory>> PER_TYPE = new ConcurrentHashMap();

    private MolangQueries() {
    }

    public static void register(String name, Factory factory) {
        FACTORIES.put(name, factory);
    }

    public static void registerString(String name, Factory factory) {
        STRING_QUERIES.add(name);
        FACTORIES.put(name, factory);
    }

    public static void simple(String name, ToDoubleFunction<MolangContext> fn) {
        Bound bound = fn::applyAsDouble;
        MolangQueries.register(name, var1x -> bound);
    }

    public static void living(String name, ToDoubleFunction<class_1309> fn) {
        MolangQueries.simple(name, c -> c.entity == null ? 0.0 : fn.applyAsDouble(c.entity));
    }

    public static void flag(String name, Predicate<class_1309> fn) {
        MolangQueries.simple(name, c -> c.entity != null && fn.test(c.entity) ? 1.0 : 0.0);
    }

    public static void actor(String name, ToDoubleFunction<class_1297> fn) {
        MolangQueries.simple(name, c -> c.actor == null ? 0.0 : fn.applyAsDouble(c.actor));
    }

    public static void actorFlag(String name, Predicate<class_1297> fn) {
        MolangQueries.simple(name, c -> c.actor != null && fn.test(c.actor) ? 1.0 : 0.0);
    }

    public static <E extends class_1297> void registerFor(class_1299<E> type, String name, ToDoubleFunction<E> fn) {
        PER_TYPE.computeIfAbsent(name, var0x -> new ConcurrentHashMap<class_1299<?>, Factory>()).put(type, var1x -> c -> c.actor == null ? 0.0 : fn.applyAsDouble((E)c.actor));
    }

    public static <E extends class_1297> void registerFactoryFor(class_1299<E> type, String name, Factory factory) {
        PER_TYPE.computeIfAbsent(name, var0x -> new ConcurrentHashMap<class_1299<?>, Factory>()).put(type, factory);
    }

    public static boolean isStringQuery(String name) {
        return STRING_QUERIES.contains(name);
    }

    public static boolean exists(String name) {
        return FACTORIES.containsKey(name) || PER_TYPE.containsKey(name);
    }

    public static Set<String> names() {
        TreeSet<String> all = new TreeSet<String>(FACTORIES.keySet());
        all.addAll(PER_TYPE.keySet());
        return Collections.unmodifiableSet(all);
    }

    static Bound bind(String name, Node[] args) {
        Bound fallback;
        Factory global = FACTORIES.get(name);
        Map<class_1299<?>, Factory> perType = PER_TYPE.get(name);
        if (global == null && perType == null) {
            Molang.warn("unsupported query 'query." + name + "' (reads 0)");
            return null;
        }
        Bound bound = fallback = global != null ? global.bind(args) : null;
        if (perType == null) {
            return fallback;
        }
        final ConcurrentHashMap bound2 = new ConcurrentHashMap();
        for (Map.Entry<class_1299<?>, Factory> e : perType.entrySet()) {
            bound2.put(e.getKey(), e.getValue().bind(args));
        }
        return new Bound(){

            private Bound pick(MolangContext c) {
                Bound b = c.actor == null ? null : (Bound)bound2.get(c.actor.method_5864());
                return b != null ? b : fallback;
            }

            @Override
            public double eval(MolangContext c) {
                Bound b = this.pick(c);
                return b == null ? 0.0 : b.eval(c);
            }

            @Override
            public Object value(MolangContext c) {
                Bound b = this.pick(c);
                return b == null ? Double.valueOf(0.0) : b.value(c);
            }
        };
    }

    public static String[] constantStrings(Node[] args, int from) {
        String[] out = new String[Math.max(0, args.length - from)];
        for (int i = from; i < args.length; ++i) {
            if (!args[i].isConstant() || !args[i].stringy()) {
                return null;
            }
            out[i - from] = (String)args[i].value(MolangContext.current());
        }
        return out;
    }

    public static String string(Node arg, MolangContext c) {
        String s;
        Object object = arg.value(c);
        return object instanceof String ? (s = (String)object) : "";
    }

    public static String[] strings(Node[] args, int from, MolangContext c) {
        String[] out = new String[Math.max(0, args.length - from)];
        for (int i = from; i < args.length; ++i) {
            out[i - from] = MolangQueries.string(args[i], c);
        }
        return out;
    }

    public static interface Bound {
        public double eval(MolangContext var1);

        default public Object value(MolangContext c) {
            return this.eval(c);
        }
    }

    @FunctionalInterface
    public static interface Factory {
        public Bound bind(Node[] var1);
    }
}

