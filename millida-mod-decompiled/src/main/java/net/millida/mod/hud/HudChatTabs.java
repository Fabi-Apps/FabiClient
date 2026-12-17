/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_338
 *  net.minecraft.class_342
 */
package net.millida.mod.hud;

import net.millida.core.MillidaCore;
import net.millida.core.chat.ChatSource;
import net.millida.core.chat.ChatTabsGlue;
import net.millida.core.hud.HudCanvas;
import net.millida.mod.Millida;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.ChatShownLines;
import net.millida.mod.hud.HudKillChat;
import net.millida.mod.hud.HudScreens;
import net.millida.mod.hud.HudVersion;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_338;
import net.minecraft.class_342;

public final class HudChatTabs {
    public static final int KEY_OTHER = 0;
    public static final int KEY_ENTER = 1;
    public static final int KEY_ESCAPE = 2;
    public static final int KEY_UP = 3;
    public static final int KEY_DOWN = 4;
    private static final ChatTabsGlue GLUE = ChatTabsGlue.client();
    private static volatile class_338 chat;
    private static volatile class_310 client;
    private static final ChatTabsGlue.Game GAME;

    private HudChatTabs() {
    }

    public static void attach(class_338 component) {
        chat = component;
    }

    public static void rescale() {
        class_338 target = chat;
        if (target != null) {
            target.method_1817();
        }
    }

    public static void tick(class_310 game) {
        client = game;
        boolean hooked = chat != null && (HudChatTabs.supported(Millida.platform().gameVersion()) || GLUE.hooksSeen());
        GLUE.tick(GAME, hooked, System.currentTimeMillis());
    }

    static boolean supported(String version) {
        if (version == null) {
            return false;
        }
        String[] parts = version.split("[.-]");
        try {
            int major = Integer.parseInt(parts[0]);
            int minor = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            int patch = parts.length > 2 ? Integer.parseInt(parts[2]) : 0;
            return major > 1 || minor > 20 || minor == 20 && patch >= 5;
        }
        catch (NumberFormatException unknown) {
            return false;
        }
    }

    public static void print(class_310 game, ChatSource source, String line) {
        client = game;
        GLUE.print(GAME, source, line);
    }

    public static int arrive(class_2561 message) {
        HudKillChat.arrive(message);
        return GLUE.arrive(message == null ? null : message.getString());
    }

    public static boolean hidden(Object message, class_2561 content) {
        return GLUE.hidden(message, content == null ? null : content.getString());
    }

    public static void stored(Object message, class_2561 content) {
        GLUE.stored(message, content == null ? null : content.getString());
    }

    public static void frame(class_310 game, class_342 input) {
        client = game;
        GLUE.frame(GAME, input == null ? null : new Line(input));
    }

    public static boolean key(class_310 game, class_342 input, int key) {
        client = game;
        return GLUE.key(GAME, input == null ? null : new Line(input), key);
    }

    public static int shownLines() {
        class_338 target = chat;
        return target instanceof ChatShownLines ? ((ChatShownLines)target).millida$shownLines() : -1;
    }

    public static void render(HudCanvas canvas, float chatTop, float chatWidth, int mouseX, int mouseY) {
        GLUE.render(canvas, chatTop, chatWidth, mouseX, mouseY);
    }

    public static boolean press(double x, double y, int button) {
        return GLUE.press(x, y, button);
    }

    public static void closed() {
        GLUE.closed();
    }

    static {
        GAME = new ChatTabsGlue.Game(){

            @Override
            public void print(String line) {
                class_310 game = client;
                if (game != null) {
                    HudVersion.message(game, Compat.text(line), false);
                }
            }

            @Override
            public void hint(String line) {
                class_310 game = client;
                if (game != null) {
                    HudVersion.message(game, Compat.text(line), true);
                }
            }

            @Override
            public void refresh() {
                HudChatTabs.rescale();
            }

            @Override
            public void remember(String typed) {
                class_338 target = chat;
                if (target != null) {
                    target.method_1803(typed);
                }
            }

            @Override
            public void closeChat() {
                class_310 game = client;
                if (game != null) {
                    HudScreens.open(game, null);
                }
            }

            @Override
            public MillidaCore core() {
                return Millida.started() ? Millida.core() : null;
            }
        };
    }

    private static final class Line
    implements ChatTabsGlue.Input {
        private final class_342 box;

        Line(class_342 box) {
            this.box = box;
        }

        @Override
        public String value() {
            return this.box.method_1882();
        }

        @Override
        public void value(String text) {
            this.box.method_1852(text);
        }

        @Override
        public void suggestion(String text) {
            this.box.method_1887(text);
        }
    }
}

