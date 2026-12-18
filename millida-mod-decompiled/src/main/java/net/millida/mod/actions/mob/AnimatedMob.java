/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_2960
 *  net.minecraft.class_5135
 *  net.minecraft.class_5617
 *  net.minecraft.class_5617$class_5618
 *  net.minecraft.class_7923
 *  net.minecraft.class_897
 */
package net.millida.mod.actions.mob;

import java.util.List;
import java.util.function.Function;
import java.util.function.ToDoubleBiFunction;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntBiFunction;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.ActorScales;
import net.millida.mod.actions.bedrock.ChangeColors;
import net.millida.mod.actions.mob.AnimatedMobs;
import net.millida.mod.actions.molang.BedrockProperties;
import net.millida.mod.actions.molang.MolangQueries;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_2960;
import net.minecraft.class_5135;
import net.minecraft.class_5617;
import net.minecraft.class_7923;
import net.minecraft.class_897;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class AnimatedMob<E extends class_1297> {
    private final class_1299<E> type;
    private final String id;
    private final class_2960 bundleFile;
    private final float shadowRadius;
    private final boolean vanillaDeathRotation;
    private final List<String> effectsOnly;
    private final RendererFactory<E> renderer;
    private final Function<E, class_2960> bundleSelector;
    private final ToDoubleBiFunction<E, Float> yaw;
    private final Boolean livingOverride;
    private volatile Boolean living;
    private final float deathRotation;

    private AnimatedMob(Builder<E> b) {
        this.type = b.type;
        this.id = b.id;
        this.bundleFile = b.bundleFile != null ? b.bundleFile : ActionsCommon.id("entity/" + b.id + ".json");
        this.shadowRadius = b.shadowRadius;
        this.vanillaDeathRotation = b.vanillaDeathRotation;
        this.deathRotation = b.deathRotation;
        this.bundleSelector = b.bundleSelector;
        this.yaw = b.yaw;
        this.livingOverride = b.living;
        this.renderer = b.renderer;
        this.effectsOnly = b.effectsOnly;
    }

    public boolean effectsOnly() {
        return this.effectsOnly != null;
    }

    public List<String> hiddenBones() {
        return this.effectsOnly == null ? List.of() : this.effectsOnly;
    }

    public RendererFactory<E> renderer() {
        return this.renderer;
    }

    public boolean living() {
        Boolean known = this.living;
        if (known == null) {
            this.living = known = Boolean.valueOf(this.livingOverride != null ? this.livingOverride : class_5135.method_26875(this.type));
        }
        return known;
    }

    public class_2960 bundleFor(class_1297 entity) {
        class_2960 id;
        if (this.bundleSelector != null && (id = this.bundleSelector.apply((E)entity)) != null) {
            return id;
        }
        return this.bundleFile;
    }

    public float yaw(class_1297 entity, float partialTick) {
        return this.yaw == null ? 0.0f : (float)this.yaw.applyAsDouble((E)entity, Float.valueOf(partialTick));
    }

    public float deathRotation() {
        return this.deathRotation;
    }

    public static <E extends class_1297> Builder<E> builder(class_1299<E> type) {
        return new Builder<E>(type, class_7923.field_41177.method_10221(type).method_12832());
    }

    public static <E extends class_1297> Builder<E> builder(class_1299<E> type, String id) {
        return new Builder<E>(type, id);
    }

    public static class_2960 geoId(String name) {
        return ActionsCommon.id("entity/" + name);
    }

    public class_1299<E> type() {
        return this.type;
    }

    public String id() {
        return this.id;
    }

    public class_2960 bundleFile() {
        return this.bundleFile;
    }

    public float shadowRadius() {
        return this.shadowRadius;
    }

    public boolean vanillaDeathRotation() {
        return this.vanillaDeathRotation;
    }

    public String toString() {
        return "AnimatedMob[" + this.id + "]";
    }

    public static final class Builder<E extends class_1297> {
        private final class_1299<E> type;
        private final String id;
        private class_2960 bundleFile;
        private float shadowRadius = Float.NaN;
        private boolean vanillaDeathRotation = true;
        private Function<E, class_2960> bundleSelector;
        private ToDoubleBiFunction<E, Float> yaw;
        private Boolean living;
        private RendererFactory<E> renderer;
        private List<String> effectsOnly;
        private float deathRotation = Float.NaN;

        private Builder(class_1299<E> type, String id) {
            this.type = type;
            this.id = id;
        }

        public Builder<E> bundle(class_2960 file) {
            this.bundleFile = file;
            return this;
        }

        public Builder<E> bundleFor(Function<E, class_2960> selector) {
            this.bundleSelector = selector;
            return this;
        }

        public Builder<E> yaw(ToDoubleBiFunction<E, Float> yaw) {
            this.yaw = yaw;
            return this;
        }

        public Builder<E> living(boolean living) {
            this.living = living;
            return this;
        }

        public Builder<E> renderer(RendererFactory<E> factory) {
            this.renderer = factory;
            return this;
        }

        public Builder<E> shadow(float radius) {
            this.shadowRadius = radius;
            return this;
        }

        public Builder<E> effectsOnly(String ... hiddenBones) {
            this.effectsOnly = List.of(hiddenBones);
            return this;
        }

        public Builder<E> vanillaDeathRotation(boolean enabled) {
            this.vanillaDeathRotation = enabled;
            return this;
        }

        public Builder<E> deathRotation(float degrees) {
            this.deathRotation = degrees;
            return this;
        }

        public Builder<E> query(String bedrockName, ToDoubleFunction<E> fn) {
            MolangQueries.registerFor(this.type, bedrockName.replaceFirst("^(query|q)\\.", ""), fn);
            return this;
        }

        public Builder<E> property(String bedrockName, Function<E, Object> provider) {
            BedrockProperties.register(this.type, bedrockName, provider);
            return this;
        }

        public Builder<E> changeColor(ToIntBiFunction<E, Float> provider) {
            ChangeColors.register(this.type, provider);
            return this;
        }

        public Builder<E> actorScale(ToDoubleFunction<E> scale) {
            ActorScales.register(this.type, scale);
            return this;
        }

        public AnimatedMob<E> build() {
            return new AnimatedMob(this);
        }

        public AnimatedMob<E> register() {
            return AnimatedMobs.register(this.build());
        }
    }

    @FunctionalInterface
    public static interface RendererFactory<E extends class_1297> {
        public class_897<E, ?> create(class_5617.class_5618 var1, AnimatedMob<E> var2, class_5617<E> var3);
    }
}

