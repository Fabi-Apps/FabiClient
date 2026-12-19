/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.Unpooled
 *  net.minecraft.class_2540
 */
package net.millida.mod.voice;

import io.netty.buffer.Unpooled;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import net.millida.core.voice.VoiceHooks;
import net.millida.core.voice.VoiceLog;
import net.millida.core.voice.VoiceService;
import net.millida.core.voice.session.SvcHandshake;
import net.millida.core.voice.session.SvcPackets;
import net.minecraft.class_2540;

public final class SvcRoute {
    private static final String ROOT = "de.maxhenkel.voicechat.";
    private static final String NET = "de.maxhenkel.voicechat.net.";
    private static final String VOICECHAT = "de.maxhenkel.voicechat.Voicechat";
    private static final String COMPATIBILITY = "de.maxhenkel.voicechat.intercompatibility.CommonCompatibilityManager";
    private static final String CHANNEL = "de.maxhenkel.voicechat.net.Channel";
    private static final String[] SENDERS = new String[]{"de.maxhenkel.voicechat.net.ClientServerNetManager", "de.maxhenkel.voicechat.net.NetManager"};
    private static final String[] LISTENER_OWNERS = new String[]{"de.maxhenkel.voicechat.net.ClientServerChannel", "de.maxhenkel.voicechat.net.Channel"};
    private static boolean listening;

    private SvcRoute() {
    }

    public static boolean fits() {
        try {
            Class.forName(VOICECHAT, false, SvcRoute.loader()).getField("COMPATIBILITY_VERSION");
            Class<?> compatibility = Class.forName(COMPATIBILITY, false, SvcRoute.loader());
            compatibility.getField("INSTANCE");
            compatibility.getMethod("getNetManager", new Class[0]);
            Class.forName(CHANNEL, false, SvcRoute.loader());
            SvcRoute.packet("RequestSecretPacket", false).getMethod("fromBytes", class_2540.class);
            SvcRoute.packet("SecretPacket", false).getMethod("toBytes", class_2540.class);
            return SvcRoute.listenerReachable() && SvcRoute.sender() != null;
        }
        catch (ReflectiveOperationException absent) {
            return false;
        }
        catch (RuntimeException closed) {
            return false;
        }
        catch (LinkageError absent) {
            return false;
        }
    }

    private static boolean listenerReachable() {
        for (String owner : LISTENER_OWNERS) {
            Class<?> type;
            try {
                type = Class.forName(owner, false, SvcRoute.loader());
            }
            catch (ClassNotFoundException absent) {
                continue;
            }
            Field held = SvcRoute.held(type);
            if (held == null || SvcRoute.setter(type) == null) continue;
            held.setAccessible(true);
            return true;
        }
        return false;
    }

    public static int compatibilityVersion() {
        try {
            return Class.forName(VOICECHAT, true, SvcRoute.loader()).getField("COMPATIBILITY_VERSION").getInt(null);
        }
        catch (ReflectiveOperationException unreadable) {
            VoiceLog.once("svc version", unreadable);
            return 0;
        }
        catch (LinkageError unreadable) {
            VoiceLog.once("svc version", unreadable);
            return 0;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void send(String channel, byte[] data) {
        String name = SvcPackets.packetClass(channel);
        if (name == null) {
            return;
        }
        class_2540 buf = new class_2540(Unpooled.wrappedBuffer((byte[])data));
        try {
            SvcRoute.listen();
            Class<?> kind = SvcRoute.packet(name, true);
            Object packet = kind.getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
            kind.getMethod("fromBytes", class_2540.class).invoke(packet, buf);
            Method sender = SvcRoute.sender();
            if (sender != null) {
                sender.invoke(null, packet);
            }
        }
        catch (ReflectiveOperationException unsent) {
            VoiceLog.once("svc send " + channel, unsent);
        }
        catch (RuntimeException unsent) {
            VoiceLog.once("svc send " + channel, unsent);
        }
        catch (LinkageError unsent) {
            VoiceLog.once("svc send " + channel, unsent);
        }
        finally {
            buf.release();
        }
    }

    private static void listen() throws ReflectiveOperationException {
        if (listening) {
            return;
        }
        Class<?> compatibility = Class.forName(COMPATIBILITY, true, SvcRoute.loader());
        Object instance = compatibility.getField("INSTANCE").get(null);
        Object net = compatibility.getMethod("getNetManager", new Class[0]).invoke(instance, new Object[0]);
        Class<?> channelType = Class.forName(CHANNEL, true, SvcRoute.loader());
        for (Field field : net.getClass().getFields()) {
            Object channel;
            if (!channelType.isAssignableFrom(field.getType()) || (channel = field.get(net)) == null) continue;
            SvcRoute.relay(channel);
        }
        listening = true;
    }

    private static void relay(Object channel) throws ReflectiveOperationException {
        Method setter = SvcRoute.setter(channel.getClass());
        Field held = SvcRoute.held(channel.getClass());
        if (setter == null || held == null) {
            return;
        }
        held.setAccessible(true);
        Object current = held.get(channel);
        if (current != null && Proxy.isProxyClass(current.getClass()) && Proxy.getInvocationHandler(current) instanceof Relay) {
            return;
        }
        Class<?> receiver = setter.getParameterTypes()[0];
        setter.invoke(channel, Proxy.newProxyInstance(receiver.getClassLoader(), new Class[]{receiver}, new Relay(current)));
    }

    private static Method setter(Class<?> type) {
        for (Method method : type.getMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (!"setClientListener".equals(method.getName()) || parameters.length != 1 || !parameters[0].isInterface()) continue;
            return method;
        }
        return null;
    }

    private static Field held(Class<?> type) {
        for (Class<?> at = type; at != null; at = at.getSuperclass()) {
            for (Field field : at.getDeclaredFields()) {
                if (!"clientListener".equals(field.getName())) continue;
                return field;
            }
        }
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void deliver(Object packet) {
        VoiceService service = VoiceHooks.service();
        if (packet == null || service == null) {
            return;
        }
        String channel = SvcPackets.channel(packet.getClass().getSimpleName(), SvcHandshake.namespace(service.gameVersion()));
        if (channel == null) {
            return;
        }
        class_2540 buf = new class_2540(Unpooled.buffer());
        try {
            packet.getClass().getMethod("toBytes", class_2540.class).invoke(packet, buf);
            byte[] data = new byte[buf.readableBytes()];
            buf.method_52979(data);
            VoiceHooks.onPluginMessage(channel, data);
        }
        catch (ReflectiveOperationException unreadable) {
            VoiceLog.once("svc receive " + channel, unreadable);
        }
        catch (RuntimeException unreadable) {
            VoiceLog.once("svc receive " + channel, unreadable);
        }
        finally {
            buf.release();
        }
    }

    private static Method sender() {
        for (String owner : SENDERS) {
            Class<?> type;
            try {
                type = Class.forName(owner, false, SvcRoute.loader());
            }
            catch (ClassNotFoundException absent) {
                continue;
            }
            for (Method method : type.getMethods()) {
                if (!"sendToServer".equals(method.getName()) || !Modifier.isStatic(method.getModifiers()) || method.getParameterTypes().length != 1) continue;
                return method;
            }
        }
        return null;
    }

    private static Class<?> packet(String name, boolean initialize) throws ClassNotFoundException {
        return Class.forName(NET + name, initialize, SvcRoute.loader());
    }

    private static ClassLoader loader() {
        return SvcRoute.class.getClassLoader();
    }

    private static final class Relay
    implements InvocationHandler {
        private final Object original;

        Relay(Object original) {
            this.original = original;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
                return Relay.self(proxy, method, args);
            }
            if (VoiceHooks.simpleVoiceChatPaused() && args != null && args.length > 0) {
                SvcRoute.deliver(args[args.length - 1]);
                return null;
            }
            if (this.original == null) {
                return null;
            }
            try {
                return method.invoke(this.original, args);
            }
            catch (InvocationTargetException failure) {
                throw failure.getCause();
            }
        }

        private static Object self(Object proxy, Method method, Object[] args) {
            if ("equals".equals(method.getName())) {
                return proxy == args[0];
            }
            if ("hashCode".equals(method.getName())) {
                return System.identityHashCode(proxy);
            }
            return "FabiClient voice over Simple Voice Chat";
        }
    }
}

