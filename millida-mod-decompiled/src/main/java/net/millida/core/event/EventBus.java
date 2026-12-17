/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.event;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import net.millida.core.event.Subscribe;

public final class EventBus {
    private final Map<Class<?>, List<Handler>> handlers = new HashMap();
    private final Gate gate;
    private final Failure failure;

    public EventBus(Gate gate, Failure failure) {
        this.gate = gate;
        this.failure = failure;
    }

    public synchronized void register(Object listener) {
        for (Class<?> type = listener.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                if (!method.isAnnotationPresent(Subscribe.class) || method.getParameterTypes().length != 1) continue;
                method.setAccessible(true);
                Class<?> event = method.getParameterTypes()[0];
                List<Handler> list = this.handlers.get(event);
                if (list == null) {
                    list = new CopyOnWriteArrayList<Handler>();
                    this.handlers.put(event, list);
                }
                list.add(new Handler(listener, method));
            }
        }
    }

    private synchronized List<Handler> handlersOf(Class<?> event) {
        List<Handler> list = this.handlers.get(event);
        return list == null ? Collections.emptyList() : list;
    }

    public boolean listened(Class<?> event) {
        return !this.handlersOf(event).isEmpty();
    }

    public <E> E post(E event) {
        for (Handler handler : this.handlersOf(event.getClass())) {
            if (this.gate != null && !this.gate.open(handler.listener)) continue;
            try {
                handler.method.invoke(handler.listener, event);
            }
            catch (Throwable error) {
                if (this.failure == null) continue;
                this.failure.failed(handler.listener, event, error);
            }
        }
        return event;
    }

    synchronized List<Object> listeners() {
        ArrayList<Object> out = new ArrayList<Object>();
        for (List<Handler> list : this.handlers.values()) {
            for (Handler handler : list) {
                out.add(handler.listener);
            }
        }
        return out;
    }

    public static interface Gate {
        public boolean open(Object var1);
    }

    public static interface Failure {
        public void failed(Object var1, Object var2, Throwable var3);
    }

    private static final class Handler {
        final Object listener;
        final Method method;

        Handler(Object listener, Method method) {
            this.listener = listener;
            this.method = method;
        }
    }
}

