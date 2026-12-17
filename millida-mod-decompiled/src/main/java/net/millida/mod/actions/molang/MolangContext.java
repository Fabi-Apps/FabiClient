/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap
 *  it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 */
package net.millida.mod.actions.molang;

import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.millida.mod.actions.molang.AttachableContext;
import net.millida.mod.actions.molang.MolangScope;
import net.minecraft.class_1297;
import net.minecraft.class_1309;

public final class MolangContext {
    public static final int FLOW_NORMAL = 0;
    public static final int FLOW_RETURN = 1;
    public static final int FLOW_BREAK = 2;
    public static final int FLOW_CONTINUE = 3;
    private static final int LOOP_STEPS_PER_EXPRESSION = 4096;
    private int loopSteps;
    private static final ThreadLocal<MolangContext> CURRENT = new ThreadLocal();
    private static final MolangContext EMPTY = new MolangContext(new MolangScope());
    public class_1309 entity;
    public class_1297 actor;
    public final MolangScope vars;
    public final MolangScope temps = new MolangScope();
    public float partialTick;
    public double deltaTime;
    public double animTime;
    public double clock;
    public long frame;
    public ControllerView controller;
    public Map<String, List<String>> arrays;
    public double thisValue;
    public boolean keepTemps;
    public final Object2DoubleOpenHashMap<String> contextVars = new Object2DoubleOpenHashMap();
    public final Map<Object, Object> frameCache = new Object2ObjectOpenHashMap();
    public Object owner;
    public AttachableContext attachable;
    public boolean firstPerson;
    int flow;
    Object returned;

    public MolangContext(MolangScope vars) {
        this.vars = vars;
    }

    public static MolangContext current() {
        MolangContext c = CURRENT.get();
        return c != null ? c : EMPTY;
    }

    public MolangContext enter() {
        MolangContext previous = CURRENT.get();
        CURRENT.set(this);
        return previous;
    }

    public static void restore(MolangContext previous) {
        if (previous == null) {
            CURRENT.remove();
        } else {
            CURRENT.set(previous);
        }
    }

    public <T> T cached(Object key, Supplier<T> supplier) {
        Object v = this.frameCache.get(key);
        if (v == null) {
            v = supplier.get();
            this.frameCache.put(key, v);
        }
        return (T)v;
    }

    public void resetLoops() {
        this.loopSteps = 0;
    }

    public boolean loopStep() {
        return this.loopSteps++ < 4096;
    }

    public static interface ControllerView {
        public double stateTime();

        public boolean anyAnimationFinished();

        public boolean allAnimationsFinished();
    }

    public static interface BoneSource {
        public double[] boneOrientationTrs(String var1);

        public double[] boneOrigin(String var1);
    }
}

