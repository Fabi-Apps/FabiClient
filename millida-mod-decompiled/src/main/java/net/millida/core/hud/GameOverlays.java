/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class GameOverlays {
    public static final int TOAST_WIDTH = 160;
    public static final int TOAST_SLOT = 32;
    public static final int BOSS_ROW = 19;
    public static final int BOSS_WIDTH = 182;
    static final int SEARCH_DEPTH = 3;
    static final int SEARCH_LIMIT = 4096;
    static final long RETRY_MILLIS = 5000L;
    private static final Map<String, Object> CACHE = new HashMap<String, Object>();
    private static final Map<Class<?>, List<Field>> FIELDS = new HashMap();

    private GameOverlays() {
    }

    public static Object holder(Object root, final Class<?> type) {
        if (root == null || type == null) {
            return null;
        }
        return GameOverlays.cached("type:" + type.getName(), root, new Match(){

            @Override
            public boolean matches(Class<?> candidate) {
                return type.isAssignableFrom(candidate);
            }
        });
    }

    public static Object accepting(Object root, final Class<?> parameter) {
        if (root == null || parameter == null) {
            return null;
        }
        return GameOverlays.cached("accepts:" + parameter.getName(), root, new Match(){

            @Override
            public boolean matches(Class<?> candidate) {
                for (Method method : candidate.getDeclaredMethods()) {
                    Class<?>[] types = method.getParameterTypes();
                    if (!Modifier.isPublic(method.getModifiers()) || Modifier.isStatic(method.getModifiers()) || types.length != 1 || types[0] != parameter) continue;
                    return true;
                }
                return false;
            }
        });
    }

    public static int mapSize(Object holder) {
        if (holder == null) {
            return 0;
        }
        try {
            for (Field field : GameOverlays.fields(holder.getClass())) {
                if (!Map.class.isAssignableFrom(field.getType())) continue;
                Object value = field.get(holder);
                return value == null ? 0 : ((Map)value).size();
            }
        }
        catch (Exception unreadable) {
            return 0;
        }
        return 0;
    }

    public static int toastBottom(Object toasts) {
        if (toasts == null) {
            return 0;
        }
        try {
            List<Field> all = GameOverlays.fields(toasts.getClass());
            for (Field field : all) {
                if (field.getType() != BitSet.class) continue;
                Object value = field.get(toasts);
                return value == null ? 0 : ((BitSet)value).length() * 32;
            }
            for (Field field : all) {
                if (!field.getType().isArray() || field.getType().getComponentType().isPrimitive()) continue;
                Object value = field.get(toasts);
                int last = -1;
                for (int i = 0; value != null && i < Array.getLength(value); ++i) {
                    if (Array.get(value, i) == null) continue;
                    last = i;
                }
                return (last + 1) * 32;
            }
            for (Field field : all) {
                if (!List.class.isAssignableFrom(field.getType())) continue;
                Object value = field.get(toasts);
                return value == null ? 0 : ((Collection)value).size() * 32;
            }
        }
        catch (Exception unreadable) {
            return 0;
        }
        return 0;
    }

    public static int bossBottom(int bars, int screenHeight) {
        if (bars <= 0) {
            return 0;
        }
        return Math.min(bars * 19, screenHeight / 3 + 9);
    }

    private static synchronized Object cached(String key, Object root, Match match) {
        Object found;
        String full = key + "@" + System.identityHashCode(root);
        Object known = CACHE.get(full);
        if (known instanceof WeakReference) {
            Object value = ((WeakReference)known).get();
            if (value != null) {
                return value;
            }
        } else if (known instanceof Long && System.currentTimeMillis() < (Long)known) {
            return null;
        }
        CACHE.put(full, (found = GameOverlays.search(root, match)) == null ? Long.valueOf(System.currentTimeMillis() + 5000L) : new WeakReference<Object>(found));
        return found;
    }

    private static Object search(Object root, Match match) {
        ArrayList<Object> level = new ArrayList<Object>();
        level.add(root);
        Set seen = Collections.newSetFromMap(new IdentityHashMap());
        seen.add(root);
        for (int depth = 0; depth < 3 && !level.isEmpty() && seen.size() < 4096; ++depth) {
            ArrayList<Object> next = new ArrayList<Object>();
            for (Object e : level) {
                for (Field field : GameOverlays.fields(e.getClass())) {
                    Object value;
                    Class<?> type = field.getType();
                    if (type.isPrimitive() || type.isArray() || !type.getName().startsWith("net.minecraft")) continue;
                    try {
                        value = field.get(e);
                    }
                    catch (Exception unreadable) {
                        continue;
                    }
                    if (value == null || !seen.add(value)) continue;
                    if (match.matches(value.getClass())) {
                        return value;
                    }
                    next.add(value);
                }
            }
            level = next;
        }
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static List<Field> fields(Class<?> type) {
        Map<Class<?>, List<Field>> map = FIELDS;
        synchronized (map) {
            List<Field> known = FIELDS.get(type);
            if (known == null) {
                known = Collections.unmodifiableList(GameOverlays.readFields(type));
                FIELDS.put(type, known);
            }
            return known;
        }
    }

    private static List<Field> readFields(Class<?> type) {
        ArrayList<Field> out = new ArrayList<Field>();
        for (Class<?> at = type; at != null && at != Object.class; at = at.getSuperclass()) {
            for (Field field : at.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                    out.add(field);
                }
                catch (RuntimeException closed) {
                    // empty catch block
                }
            }
        }
        return out;
    }

    private static interface Match {
        public boolean matches(Class<?> var1);
    }
}

