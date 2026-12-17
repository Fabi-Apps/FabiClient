/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.Version
 *  org.lwjgl.system.JNI
 */
package net.millida.mod.fg;

import java.lang.reflect.Method;
import org.lwjgl.Version;
import org.lwjgl.system.JNI;

final class NativeCall {
    private static final boolean FUNCTION_FIRST = Version.getVersion().startsWith("3.2.") || Version.getVersion().startsWith("3.1.");

    private NativeCall() {
    }

    static long pointer(long function, long a, long b, long c) {
        Object[] objectArray;
        if (FUNCTION_FIRST) {
            Object[] objectArray2 = new Object[4];
            objectArray2[0] = function;
            objectArray2[1] = a;
            objectArray2[2] = b;
            objectArray = objectArray2;
            objectArray2[3] = c;
        } else {
            Object[] objectArray3 = new Object[4];
            objectArray3[0] = a;
            objectArray3[1] = b;
            objectArray3[2] = c;
            objectArray = objectArray3;
            objectArray3[3] = function;
        }
        Object[] args = objectArray;
        return (Long)NativeCall.invoke(NativeCall.find("callPPPP", 4), args);
    }

    static int integer(long function) {
        return (Integer)NativeCall.invoke(NativeCall.find("callI", 1), new Object[]{function});
    }

    static int integer(long function, int value) {
        Object[] objectArray;
        if (FUNCTION_FIRST) {
            Object[] objectArray2 = new Object[2];
            objectArray2[0] = function;
            objectArray = objectArray2;
            objectArray2[1] = value;
        } else {
            Object[] objectArray3 = new Object[2];
            objectArray3[0] = value;
            objectArray = objectArray3;
            objectArray3[1] = function;
        }
        Object[] args = objectArray;
        return (Integer)NativeCall.invoke(NativeCall.find("callI", 2), args);
    }

    private static Method find(String name, int arity) {
        for (Method method : JNI.class.getMethods()) {
            if (!method.getName().equals(name) || method.getParameterCount() != arity) continue;
            return method;
        }
        throw new IllegalStateException("LWJGL has no JNI." + name + " with " + arity + " arguments");
    }

    private static Object invoke(Method method, Object[] args) {
        try {
            return method.invoke(null, args);
        }
        catch (ReflectiveOperationException e) {
            throw new IllegalStateException("native call " + method.getName() + " failed", e);
        }
    }
}

