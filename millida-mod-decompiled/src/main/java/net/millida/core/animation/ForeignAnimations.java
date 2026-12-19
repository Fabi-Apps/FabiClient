/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import net.millida.core.platform.ModLogger;

public final class ForeignAnimations {
    static final String EMF_API = "traben.entity_model_features.EMFAnimationApi";
    static final String UUID_GETTER = "etf$getUuid";
    private static final Map<Class<?>, Method> GETTERS = new ConcurrentHashMap();

    private ForeignAnimations() {
    }

    public static Outcome yieldToEmotes(Predicate<UUID> emoting, ModLogger logger) {
        Outcome outcome = ForeignAnimations.yieldToEmotes(emoting, ForeignAnimations.apiClass());
        if (outcome == Outcome.FAILED && logger != null) {
            logger.warn("FabiClient: Entity Model Features is installed but refused the emote pause; its animations will cover FabiClient emotes");
        }
        return outcome;
    }

    static Outcome yieldToEmotes(final Predicate<UUID> emoting, Class<?> api) {
        if (api == null || emoting == null) {
            return Outcome.ABSENT;
        }
        Function<Object, Boolean> pause = new Function<Object, Boolean>(){

            @Override
            public Boolean apply(Object entity) {
                UUID id = ForeignAnimations.uuidOf(entity);
                return id != null && emoting.test(id);
            }
        };
        try {
            Method register = api.getMethod("registerPauseCondition", Function.class);
            Object accepted = register.invoke(null, pause);
            return Boolean.FALSE.equals(accepted) ? Outcome.FAILED : Outcome.PAUSING;
        }
        catch (ReflectiveOperationException refused) {
            return Outcome.FAILED;
        }
        catch (LinkageError refused) {
            return Outcome.FAILED;
        }
    }

    static UUID uuidOf(Object entity) {
        if (entity == null) {
            return null;
        }
        Class<?> type = entity.getClass();
        Method getter = GETTERS.get(type);
        try {
            Object id;
            if (getter == null) {
                getter = type.getMethod(UUID_GETTER, new Class[0]);
                GETTERS.put(type, getter);
            }
            return (id = getter.invoke(entity, new Object[0])) instanceof UUID ? (UUID)id : null;
        }
        catch (ReflectiveOperationException unknown) {
            return null;
        }
    }

    private static Class<?> apiClass() {
        ClassLoader context = Thread.currentThread().getContextClassLoader();
        ClassLoader own = ForeignAnimations.class.getClassLoader();
        for (ClassLoader loader : new ClassLoader[]{context, own}) {
            if (loader == null) continue;
            try {
                return Class.forName(EMF_API, false, loader);
            }
            catch (ClassNotFoundException absent) {
            }
            catch (LinkageError absent) {
                // empty catch block
            }
        }
        return null;
    }

    public static enum Outcome {
        ABSENT,
        PAUSING,
        FAILED;

    }
}

