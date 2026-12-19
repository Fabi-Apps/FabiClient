package net.millida.mod.hud;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.play.PlayTweaks;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.mod.Millida;
import net.millida.mod.compat.Compat;
import net.minecraft.class_1132;
import net.minecraft.class_310;

public final class HudSocial {
    static final String PREFIX = "\u00a7a[FabiClient]\u00a7r ";
    private static class_1132 seenServer;
    private static volatile boolean commandsHooked;
    private static boolean guardOffered;

    private HudSocial() {
    }

    public static void tick(class_310 client) {
        class_1132 local;
        if (!Millida.started()) {
            return;
        }
        HudChatTabs.tick(client);
        if (commandsHooked && !guardOffered) {
            guardOffered = true;
            HudHooks.provide("command_safe");
        }
        if ((local = client.method_1576()) != seenServer) {
            seenServer = local;
            WaypointHooks.world(HudVersion.levelName(local));
        }
    }

    public static boolean outgoing(String line) {
        return HudSocial.guarded(line);
    }

    public static boolean guarded(String line) {
        String notice = PlayTweaks.commandNotice(line, System.currentTimeMillis());
        if (notice == null) {
            return false;
        }
        HudSocial.print(class_310.method_1551(), "\u00a7a[FabiClient]\u00a7r \u00a7e" + notice);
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
                    return "hashCode".equals(method.getName()) ? Integer.valueOf(System.identityHashCode(proxy)) : "FabiClientChatListener";
                }
            });
            Class.forName("net.fabricmc.fabric.api.event.Event").getMethod("register", Object.class).invoke(event, listener);
            HudSocial.registerFabricCommands(events);
        }
        catch (LinkageError | ReflectiveOperationException absent) {
            // chat interception not available on this version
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
                return "hashCode".equals(method.getName()) ? Integer.valueOf(System.identityHashCode(proxy)) : "FabiClientCommandGuard";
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
