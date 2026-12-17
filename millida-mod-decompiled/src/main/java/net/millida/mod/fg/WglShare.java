/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL11C
 *  org.lwjgl.opengl.GL32C
 *  org.lwjgl.system.MemoryStack
 *  org.lwjgl.system.MemoryUtil
 *  org.lwjgl.system.Platform
 */
package net.millida.mod.fg;

import java.lang.reflect.Method;
import java.nio.IntBuffer;
import net.millida.mod.fg.NativeCall;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL32C;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Platform;

public final class WglShare {
    private static final int WGL_CONTEXT_MAJOR_VERSION_ARB = 8337;
    private static final int WGL_CONTEXT_MINOR_VERSION_ARB = 8338;
    private static final int WGL_CONTEXT_FLAGS_ARB = 8340;
    private static final int WGL_CONTEXT_PROFILE_MASK_ARB = 37158;
    private static final int WGL_CONTEXT_DEBUG_BIT_ARB = 1;
    private static final int WGL_CONTEXT_FORWARD_COMPATIBLE_BIT_ARB = 2;
    private static final int GL_CONTEXT_PROFILE_MASK = 37158;
    private static final int GL_CONTEXT_FLAG_FORWARD_COMPATIBLE_BIT = 1;
    private static final int GL_CONTEXT_FLAG_DEBUG_BIT = 2;
    public final long hdc;
    public final long context;
    public final int swapInterval;
    private final long setSwapInterval;

    private WglShare(long hdc, long context, int swapInterval, long setSwapInterval) {
        this.hdc = hdc;
        this.context = context;
        this.swapInterval = swapInterval;
        this.setSwapInterval = setSwapInterval;
    }

    public static boolean isSupportedPlatform() {
        return Platform.get() == Platform.WINDOWS;
    }

    public static WglShare createFromCurrent() {
        if (!WglShare.isSupportedPlatform()) {
            throw new IllegalStateException("\u043d\u0435 Windows");
        }
        long hdc = Win.currentDc();
        long game = Win.currentContext();
        if (hdc != 0L && game != 0L) {
            long context;
            long create = Win.procAddress("wglCreateContextAttribsARB");
            if (create == 0L) {
                throw new IllegalStateException("\u043d\u0435\u0442 wglCreateContextAttribsARB");
            }
            int major = GL11C.glGetInteger((int)33307);
            int minor = GL11C.glGetInteger((int)33308);
            int profile = GL11C.glGetInteger((int)37158);
            int glFlags = GL11C.glGetInteger((int)33310);
            int wglFlags = ((glFlags & 1) != 0 ? 2 : 0) | ((glFlags & 2) != 0 ? 1 : 0);
            try (MemoryStack stack = MemoryStack.stackPush();){
                IntBuffer attribs = stack.mallocInt(9);
                attribs.put(8337).put(major);
                attribs.put(8338).put(minor);
                attribs.put(8340).put(wglFlags);
                attribs.put(37158).put(profile == 0 ? 1 : profile);
                attribs.put(0);
                attribs.flip();
                context = NativeCall.pointer(create, hdc, game, MemoryUtil.memAddress((IntBuffer)attribs));
            }
            if (context == 0L) {
                throw new IllegalStateException("wglCreateContextAttribsARB \u0432\u0435\u0440\u043d\u0443\u043b 0 (GL " + major + "." + minor + ", \u043f\u0440\u043e\u0444\u0438\u043b\u044c " + profile + ")");
            }
            long getInterval = Win.procAddress("wglGetSwapIntervalEXT");
            long setInterval = Win.procAddress("wglSwapIntervalEXT");
            int interval = getInterval != 0L ? NativeCall.integer(getInterval) : -1;
            return new WglShare(hdc, context, interval, setInterval);
        }
        throw new IllegalStateException("\u043d\u0430 \u044d\u0442\u043e\u043c \u043f\u043e\u0442\u043e\u043a\u0435 \u043d\u0435\u0442 \u0442\u0435\u043a\u0443\u0449\u0435\u0433\u043e \u043a\u043e\u043d\u0442\u0435\u043a\u0441\u0442\u0430 WGL");
    }

    public boolean makeCurrent() {
        return Win.makeCurrent(this.hdc, this.context);
    }

    public static void release() {
        Win.makeCurrent(0L, 0L);
    }

    public void applySwapInterval() {
        if (this.setSwapInterval != 0L && this.swapInterval >= 0) {
            NativeCall.integer(this.setSwapInterval, this.swapInterval);
        }
    }

    public boolean swapBuffers() {
        return Win.swapBuffers(this.hdc);
    }

    public void destroy() {
        Win.deleteContext(this.context);
    }

    public static long fence() {
        return GL32C.glFenceSync((int)37143, (int)0);
    }

    private static final class Win {
        private static final Fn GET_CURRENT_DC = Fn.of("org.lwjgl.opengl.WGL", "wglGetCurrentDC", new Class[0]);
        private static final Fn GET_CURRENT_CONTEXT = Fn.of("org.lwjgl.opengl.WGL", "wglGetCurrentContext", new Class[0]);
        private static final Fn GET_PROC_ADDRESS = Fn.of("org.lwjgl.opengl.WGL", "wglGetProcAddress", CharSequence.class);
        private static final Fn MAKE_CURRENT = Fn.of("org.lwjgl.opengl.WGL", "wglMakeCurrent", Long.TYPE, Long.TYPE);
        private static final Fn DELETE_CONTEXT = Fn.of("org.lwjgl.opengl.WGL", "wglDeleteContext", Long.TYPE);
        private static final Fn SWAP_BUFFERS = Fn.of("org.lwjgl.system.windows.GDI32", "SwapBuffers", Long.TYPE);

        private Win() {
        }

        static long currentDc() {
            return (Long)GET_CURRENT_DC.call(new Object[0]);
        }

        static long currentContext() {
            return (Long)GET_CURRENT_CONTEXT.call(new Object[0]);
        }

        static long procAddress(String name) {
            return (Long)GET_PROC_ADDRESS.call(name);
        }

        static boolean makeCurrent(long hdc, long context) {
            return (Boolean)MAKE_CURRENT.call(hdc, context);
        }

        static boolean deleteContext(long context) {
            return (Boolean)DELETE_CONTEXT.call(context);
        }

        static boolean swapBuffers(long hdc) {
            return (Boolean)SWAP_BUFFERS.call(hdc);
        }
    }

    private static final class Fn {
        private final Method method;
        private final boolean errorBuffer;

        private Fn(Method method, boolean errorBuffer) {
            this.method = method;
            this.errorBuffer = errorBuffer;
        }

        static Fn of(String owner, String name, Class<?> ... params) {
            try {
                Class<?> type = Class.forName(owner);
                try {
                    return new Fn(type.getMethod(name, params), false);
                }
                catch (NoSuchMethodException var6) {
                    Class[] withError = new Class[params.length + 1];
                    withError[0] = IntBuffer.class;
                    System.arraycopy(params, 0, withError, 1, params.length);
                    return new Fn(type.getMethod(name, withError), true);
                }
            }
            catch (ReflectiveOperationException var7) {
                throw new IllegalStateException("\u043d\u0435\u0442 " + owner + "." + name, var7);
            }
        }

        Object call(Object ... args) {
            try {
                if (!this.errorBuffer) {
                    return this.method.invoke(null, args);
                }
                Object[] withError = new Object[args.length + 1];
                System.arraycopy(args, 0, withError, 1, args.length);
                return this.method.invoke(null, withError);
            }
            catch (ReflectiveOperationException var3) {
                throw new IllegalStateException(this.method.getName(), var3);
            }
        }
    }
}

