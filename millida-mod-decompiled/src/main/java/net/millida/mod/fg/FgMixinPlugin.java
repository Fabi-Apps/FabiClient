/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.objectweb.asm.tree.ClassNode
 *  org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin
 *  org.spongepowered.asm.mixin.extensibility.IMixinInfo
 */
package net.millida.mod.fg;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import net.millida.mod.compat.VersionGate;
import net.millida.mod.fg.Fg;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class FgMixinPlugin
implements IMixinConfigPlugin {
    private static final String RESOLUTION_SCALER_ID = "resolutionscaler";
    private static final String RESOLUTION_SCALER_CONFIG = "resolutionscaler.mixins.json";
    private static Boolean clash;

    public void onLoad(String mixinPackage) {
    }

    public String getRefMapperConfig() {
        return null;
    }

    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!VersionGate.apply(mixinClassName)) {
            return false;
        }
        String simple = mixinClassName.substring(mixinClassName.lastIndexOf(46) + 1);
        if (simple.endsWith("Accessor")) {
            return true;
        }
        if (!FgMixinPlugin.resolutionScalerLoaded()) {
            return true;
        }
        Fg.LOGGER.warn("FabiClient FG: Resolution Scaler is loaded, frame generation hooks are off ({} not applied)", (Object)simple);
        return false;
    }

    static synchronized boolean resolutionScalerLoaded() {
        if (clash == null) {
            clash = FgMixinPlugin.fabricSays(RESOLUTION_SCALER_ID) || FgMixinPlugin.class.getClassLoader().getResource(RESOLUTION_SCALER_CONFIG) != null;
        }
        return clash;
    }

    private static boolean fabricSays(String modId) {
        try {
            Class<?> loader = Class.forName("net.fabricmc.loader.api.FabricLoader", false, FgMixinPlugin.class.getClassLoader());
            Object instance = loader.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            Method isLoaded = loader.getMethod("isModLoaded", String.class);
            return Boolean.TRUE.equals(isLoaded.invoke(instance, modId));
        }
        catch (LinkageError | ReflectiveOperationException | RuntimeException absent) {
            return false;
        }
    }

    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    public List<String> getMixins() {
        return null;
    }

    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}

