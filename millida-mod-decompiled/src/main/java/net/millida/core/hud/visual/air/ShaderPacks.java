/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.air;

import java.lang.reflect.Method;
import net.millida.core.hud.HudHooks;

public final class ShaderPacks {
    static final long RECHECK_MS = 1000L;
    static final String IRIS = "net.irisshaders.iris.api.v0.IrisApi";
    static final String OPTIFINE = "net.optifine.Config";
    private static final ShaderPacks CLIENT = new ShaderPacks(new Reflective());
    private final Probe probe;
    private long checkedAt = Long.MIN_VALUE;
    private boolean active;

    ShaderPacks(Probe probe) {
        this.probe = probe;
    }

    public static ShaderPacks client() {
        return CLIENT;
    }

    public synchronized boolean active(long now) {
        if (this.checkedAt != Long.MIN_VALUE && now >= this.checkedAt && now - this.checkedAt < 1000L) {
            return this.active;
        }
        this.checkedAt = now;
        this.active = this.probe.active();
        return this.active;
    }

    public static interface Probe {
        public boolean active();
    }

    static final class Reflective
    implements Probe {
        private boolean looked;
        private boolean failed;
        private Object iris;
        private Method irisInUse;
        private Method optifineShaders;

        Reflective() {
        }

        @Override
        public boolean active() {
            if (this.failed) {
                return true;
            }
            this.look();
            try {
                if (this.irisInUse != null && Boolean.TRUE.equals(this.irisInUse.invoke(this.iris, new Object[0]))) {
                    return true;
                }
                return this.optifineShaders != null && Boolean.TRUE.equals(this.optifineShaders.invoke(null, new Object[0]));
            }
            catch (ReflectiveOperationException | RuntimeException broken) {
                this.failed = true;
                Reflective.warn("the shader pack loader did not say whether a pack is active, sky effects stay off: " + broken);
                return true;
            }
        }

        private void look() {
            if (this.looked) {
                return;
            }
            this.looked = true;
            try {
                Class<?> api = Class.forName(ShaderPacks.IRIS);
                this.iris = api.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                this.irisInUse = api.getMethod("isShaderPackInUse", new Class[0]);
            }
            catch (LinkageError | ReflectiveOperationException | RuntimeException absent) {
                this.irisInUse = null;
            }
            try {
                this.optifineShaders = Class.forName(ShaderPacks.OPTIFINE).getMethod("isShaders", new Class[0]);
            }
            catch (LinkageError | ReflectiveOperationException | RuntimeException absent) {
                this.optifineShaders = null;
            }
        }

        private static void warn(String message) {
            if (HudHooks.started()) {
                HudHooks.logger().warn(message);
            }
        }
    }
}

