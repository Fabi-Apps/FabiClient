/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1132
 *  net.minecraft.class_310
 *  net.minecraft.class_634
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.millida.core.chat.ChatSource;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.play.PlayTweaks;
import net.millida.core.irc.IrcMessage;
import net.millida.core.irc.IrcService;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.mod.Millida;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudChatTabs;
import net.millida.mod.hud.HudVersion;
import net.millida.mod.hud.IrcHooked;
import net.minecraft.class_1132;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_746;

public final class HudSocial {
    static final String PREFIX = "\u00a7a[Millida]\u00a7r ";
    private static boolean sinkSet;
    private static class_1132 seenServer;
    private static volatile String pendingHook;
    private static volatile boolean commandsHooked;
    private static boolean guardOffered;

    private HudSocial() {
    }

    public static void tick(final class_310 client) {
        class_1132 local;
        String hook;
        if (!Millida.started()) {
            return;
        }
        if (!sinkSet) {
            sinkSet = true;
            Millida.core().irc().sink(new IrcService.Sink(){

                @Override
                public void message(IrcMessage message) {
                    HudChatTabs.print(client, ChatSource.MILLIDA, "\u00a7a[Millida]\u00a7r \u00a7f" + message.nick + "\u00a77: \u00a7f" + message.text);
                }

                @Override
                public void notice(String text, boolean error) {
                    HudChatTabs.print(client, ChatSource.MILLIDA, HudSocial.PREFIX + (error ? "\u00a7c" : "\u00a77") + text);
                }
            });
        }
        HudSocial.probeMixins(client);
        HudChatTabs.tick(client);
        if (commandsHooked && !guardOffered) {
            guardOffered = true;
            HudHooks.provide("command_safe");
        }
        if ((hook = pendingHook) != null) {
            Millida.core().irc().hooked(hook);
        }
        if ((local = client.method_1576()) != seenServer) {
            seenServer = local;
            WaypointHooks.world(HudVersion.levelName(local));
        }
    }

    public static void hooked(String path) {
        if (pendingHook == null) {
            pendingHook = path;
        }
        if (path.startsWith("forge:")) {
            commandsHooked = true;
        }
    }

    static void probeMixins(class_310 client) {
        class_746 player = client.field_1724;
        class_634 connection = client.method_1562();
        if (connection instanceof IrcHooked || player instanceof IrcHooked && HudSocial.before119(Millida.platform().gameVersion())) {
            commandsHooked = true;
        }
        if (pendingHook != null) {
            return;
        }
        if (connection instanceof IrcHooked) {
            HudSocial.hooked("mixin:ClientPacketListener.sendChat");
        } else if (player instanceof IrcHooked && HudSocial.before119(Millida.platform().gameVersion())) {
            HudSocial.hooked("mixin:LocalPlayer.chat");
        }
    }

    static boolean before119(String version) {
        if (version == null) {
            return false;
        }
        String[] parts = version.split("[.-]");
        try {
            return parts.length >= 2 && Integer.parseInt(parts[0]) == 1 && Integer.parseInt(parts[1]) < 19;
        }
        catch (NumberFormatException unknown) {
            return false;
        }
    }

    public static boolean outgoing(String line) {
        return HudSocial.guarded(line) || Millida.started() && Millida.core().irc().outgoing(line);
    }

    public static boolean guarded(String line) {
        String notice = PlayTweaks.commandNotice(line, System.currentTimeMillis());
        if (notice == null) {
            return false;
        }
        HudSocial.print(class_310.method_1551(), "\u00a7a[Millida]\u00a7r \u00a7e" + notice);
        return true;
    }

    public static void registerFabricChat() {
        try {
            Class<?> events = Class.forName("net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents");
            Class<?> allowChat = Class.forName("net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents$AllowChat");
            Object event = events.getField("ALLOW_CHAT").get(null);
            Object listener = Proxy.newProxyInstance(allowChat.getClassLoader(), new Class[]{allowChat}, new InvocationHandler(){

                @Override
                public Object invoke(Object proxy, Method method, Object[] args) {
                    if ("allowSendChatMessage".equals(method.getName()) && args != null && args.length == 1) {
                        return !HudSocial.outgoing((String)args[0]);
                    }
                    if ("equals".equals(method.getName())) {
                        return proxy == args[0];
                    }
                    return "hashCode".equals(method.getName()) ? Integer.valueOf(System.identityHashCode(proxy)) : "MillidaChatListener";
                }
            });
            Class.forName("net.fabricmc.fabric.api.event.Event").getMethod("register", Object.class).invoke(event, listener);
            HudSocial.hooked("fabric:ClientSendMessageEvents.ALLOW_CHAT");
            HudSocial.registerFabricCommands(events);
        }
        catch (LinkageError | ReflectiveOperationException absent) {
            System.err.println("Millida chat: /irc is not available on this Fabric version (" + absent.getClass().getSimpleName() + ")");
        }
    }

    private static void registerFabricCommands(Class<?> events) throws ReflectiveOperationException {
        Class<?> allowCommand = Class.forName("net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents$AllowCommand");
        Object event = events.getField("ALLOW_COMMAND").get(null);
        Object listener = Proxy.newProxyInstance(allowCommand.getClassLoader(), new Class[]{allowCommand}, new InvocationHandler(){

            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                if ("allowSendCommandMessage".equals(method.getName()) && args != null && args.length == 1) {
                    return !HudSocial.guarded("/" + String.valueOf(args[0]));
                }
                if ("equals".equals(method.getName())) {
                    return proxy == args[0];
                }
                return "hashCode".equals(method.getName()) ? Integer.valueOf(System.identityHashCode(proxy)) : "MillidaCommandGuard";
            }
        });
        Class.forName("net.fabricmc.fabric.api.event.Event").getMethod("register", Object.class).invoke(event, listener);
        commandsHooked = true;
    }

    public static void quickMark(class_310 client) {
        if (client.field_1724 == null || !Millida.started()) {
            return;
        }
        Waypoint mark = WaypointHooks.quick();
        HudVersion.message(client, Compat.text((String)(mark == null ? "\u041c\u0435\u0442\u043a\u0443 \u0437\u0434\u0435\u0441\u044c \u043f\u043e\u0441\u0442\u0430\u0432\u0438\u0442\u044c \u043d\u0435\u043b\u044c\u0437\u044f" : "\u041c\u0435\u0442\u043a\u0430 \u00ab" + mark.name + "\u00bb \u043f\u043e\u0441\u0442\u0430\u0432\u043b\u0435\u043d\u0430")), true);
    }

    static void print(class_310 client, String line) {
        HudVersion.message(client, Compat.text(line), false);
    }
}

