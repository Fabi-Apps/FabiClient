/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.class_10017
 *  net.minecraft.class_10055
 *  net.minecraft.class_1068
 *  net.minecraft.class_1268
 *  net.minecraft.class_1299
 *  net.minecraft.class_1306
 *  net.minecraft.class_1309
 *  net.minecraft.class_1664
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_339
 *  net.minecraft.class_364
 *  net.minecraft.class_433
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 *  net.minecraft.class_8685
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package net.millida.mod.ui;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.millida.core.ui.MenuLayout;
import net.millida.mod.Millida;
import net.millida.mod.ui.PlayerPreview;
import net.millida.mod.ui.SkinBlink;
import net.minecraft.class_10017;
import net.minecraft.class_10055;
import net.minecraft.class_1068;
import net.minecraft.class_1268;
import net.minecraft.class_1299;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1664;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_364;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_8685;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class MenuPanel {
    private static final int[][] SIZES = new int[][]{{120, 150}, {100, 132}, {84, 104}, {72, 90}};
    public static final int WIDTH = 120;
    public static final int HEIGHT = 150;
    private static final int COLUMN = 104;
    private static final int GAP = 8;
    public static final int BUTTON_HEIGHT = 20;
    private static final float PLAYER_HEIGHT = 1.8f;
    private static final float FIT_HEIGHT = 2.6f;
    private static final float FIT_WIDTH = 2.2f;
    private static final float MAX_YAW = 28.0f;
    private static final float MAX_PITCH = 14.0f;
    private static final class_10055 STATE = new class_10055();
    private static Supplier<class_8685> lookup;
    private static Predicate<class_339> ours;
    private static final int COLUMN_BUTTON = 96;
    private static float lookBody;
    private static float lookHead;
    private static float lookPitch;
    private static long lookClock;
    private static long blinkAt;
    private static final long BLINK_NANOS = 140000000L;

    private MenuPanel() {
    }

    public static void ownWidgets(Predicate<class_339> value) {
        ours = value;
    }

    private static boolean ours(class_339 widget) {
        return ours.test(widget);
    }

    private static List<class_339> buttons(class_437 screen) {
        ArrayList<class_339> out = new ArrayList<class_339>();
        for (class_364 child : screen.method_25396()) {
            if (!(child instanceof class_339)) continue;
            out.add((class_339)child);
        }
        return out;
    }

    private static int[] column(class_437 screen) {
        int right = screen.field_22789 / 2 + 52;
        int topEdge = Integer.MAX_VALUE;
        int bottomEdge = Integer.MIN_VALUE;
        for (class_339 widget : MenuPanel.buttons(screen)) {
            if (!widget.field_22764 || MenuPanel.ours(widget) || widget.method_25368() < 96 || widget.method_25364() < 20) continue;
            right = Math.max(right, widget.method_46426() + widget.method_25368());
            topEdge = Math.min(topEdge, widget.method_46427());
            bottomEdge = Math.max(bottomEdge, widget.method_46427() + widget.method_25364());
        }
        if (topEdge > bottomEdge) {
            topEdge = screen.field_22790 / 2 - 52;
            bottomEdge = screen.field_22790 / 2 + 52;
        }
        return new int[]{right, (topEdge + bottomEdge) / 2};
    }

    private static int[] place(class_437 screen) {
        if (!(screen instanceof class_433) && !(screen instanceof class_442)) {
            return null;
        }
        for (int[] candidate : SIZES) {
            int frame = candidate[0];
            int block = candidate[1] + 8 + 20;
            if (block + 16 > screen.field_22790) continue;
            int y = MenuPanel.middleTop(screen, block);
            int x = MenuPanel.column(screen)[0] + 8;
            for (int pass = 0; pass < 8; ++pass) {
                int pushed = x;
                for (class_339 widget : MenuPanel.buttons(screen)) {
                    boolean clashes = widget.field_22764 && !MenuPanel.ours(widget) && widget.method_46426() + widget.method_25368() > x && widget.method_46426() < x + frame && widget.method_46427() + widget.method_25364() > y && widget.method_46427() < y + block;
                    if (!clashes) continue;
                    pushed = Math.max(pushed, widget.method_46426() + widget.method_25368() + 8);
                }
                if (pushed == x) break;
                x = pushed;
            }
            if (x + frame + 8 > screen.field_22789) continue;
            int[] spread = MenuLayout.spread(x, y, frame, block, screen.field_22789, MenuPanel.taken(screen));
            return new int[]{spread[0], candidate[0], candidate[1], spread[1]};
        }
        return null;
    }

    private static List<int[]> taken(class_437 screen) {
        ArrayList<int[]> taken = new ArrayList<int[]>();
        for (class_339 widget : MenuPanel.buttons(screen)) {
            if (!widget.field_22764 || MenuPanel.ours(widget)) continue;
            taken.add(new int[]{widget.method_46426(), widget.method_46427(), widget.method_25368(), widget.method_25364()});
        }
        return taken;
    }

    private static int middleTop(class_437 screen, int block) {
        int y = MenuPanel.column(screen)[1] - block / 2;
        int lowest = screen.field_22790 - 8 - block;
        return Math.max(8, Math.min(y, lowest));
    }

    public static int width(class_437 screen) {
        int[] at = MenuPanel.place(screen);
        return at == null ? -1 : at[1];
    }

    private static int wings(class_437 screen) {
        int[] at = MenuPanel.place(screen);
        return at == null ? 0 : at[3];
    }

    public static int height(class_437 screen) {
        int[] at = MenuPanel.place(screen);
        return at == null ? -1 : at[2];
    }

    public static int left(class_437 screen) {
        int[] at = MenuPanel.place(screen);
        return at == null ? -1 : at[0];
    }

    public static int top(class_437 screen) {
        int[] at = MenuPanel.place(screen);
        return at == null ? 8 : MenuPanel.middleTop(screen, at[2] + 8 + 20);
    }

    static boolean fits(class_437 screen) {
        return MenuPanel.place(screen) != null;
    }

    static void draw(class_437 screen, class_332 graphics, int mouseX, int mouseY) {
        int x = MenuPanel.left(screen);
        if (x < 0) {
            return;
        }
        class_310 client = class_310.method_1551();
        int y = MenuPanel.top(screen);
        int frameWidth = MenuPanel.width(screen);
        int frameHeight = MenuPanel.height(screen);
        int wings = MenuPanel.wings(screen);
        float zoom = MenuLayout.keepScale(frameWidth, frameHeight, wings);
        int left = x - wings;
        int top = y;
        int right = x + frameWidth + wings;
        int bottom = y + frameHeight;
        if (client.field_1724 != null) {
            PlayerPreview.render(graphics, zoom, left, top, right, bottom, mouseX, mouseY, (class_1309)client.field_1724);
            return;
        }
        class_8685 skin = MenuPanel.skin(client);
        if (skin != null) {
            MenuPanel.figure(graphics, client, skin, zoom, left, top, right, bottom, mouseX, mouseY);
        }
    }

    private static float clamp(float value, float limit) {
        return value < -limit ? -limit : (value > limit ? limit : value);
    }

    private static boolean part(class_310 client, class_1664 part) {
        return client.field_1690 == null || client.field_1690.method_32594(part);
    }

    static class_8685 skin(class_310 client) {
        try {
            class_8685 skin;
            if (client.field_1724 != null) {
                return client.field_1724.method_52814();
            }
            if (lookup == null) {
                lookup = client.method_1582().method_73544(client.method_53462(), false);
            }
            if ((skin = lookup.get()) == null) {
                skin = class_1068.method_52854((GameProfile)client.method_53462());
            }
            return skin == null || !Millida.started() ? skin : Millida.skins().apply(client.method_53462(), skin);
        }
        catch (RuntimeException absent) {
            return null;
        }
    }

    static void spin(class_332 graphics, class_310 client, int left, int top, int right, int bottom, float yaw) {
        class_8685 skin = MenuPanel.skin(client);
        if (skin != null) {
            MenuPanel.figure(graphics, client, skin, 1.0f, left, top, right, bottom, (left + right) / 2, (top + bottom) / 2, yaw);
        }
    }

    static void live(class_332 graphics, class_310 client, int left, int top, int right, int bottom, int mouseX, int mouseY, float turn, boolean motion) {
        class_8685 skin = MenuPanel.skin(client);
        if (skin == null) {
            return;
        }
        long now = System.nanoTime();
        float seconds = (float)(now % 3600000000000L) / 1.0E9f;
        float distance = Math.max(60.0f, (float)(bottom - top) * 1.3f);
        float eyeY = (float)top + (float)(bottom - top) * 0.22f;
        float aimYaw = (float)Math.toDegrees(Math.atan(((float)(left + right) / 2.0f - (float)mouseX) / distance));
        float aimPitch = (float)Math.toDegrees(Math.atan((eyeY - (float)mouseY) / distance));
        aimYaw = MenuPanel.clamp(aimYaw, 60.0f);
        float aimBody = aimYaw * 0.3f;
        float aimHead = MenuPanel.clamp(aimYaw - aimBody, 35.0f);
        aimPitch = MenuPanel.clamp(aimPitch, 20.0f);
        float step = lookClock == 0L ? 1.0f : Math.min(1.0f, (float)(now - lookClock) / 1.0E9f * 9.0f);
        lookClock = now;
        lookBody += (aimBody - lookBody) * step * 0.6f;
        lookHead += (aimHead - lookHead) * step;
        lookPitch += (aimPitch - lookPitch) * step;
        class_8685 shown = skin;
        if (motion) {
            class_8685 closed;
            if (blinkAt == 0L || now > blinkAt + 140000000L) {
                long pause = 2500000000L + (long)(Math.random() * 3.5E9);
                blinkAt = now + (Math.random() < 0.15 ? 260000000L : pause);
            } else if (now >= blinkAt && (closed = SkinBlink.closed(client, skin)) != null) {
                shown = closed;
            }
        }
        float breath = motion ? (float)Math.sin((double)seconds * Math.PI * 2.0 / 3.6) : 0.0f;
        MenuPanel.figure(graphics, client, shown, 1.0f, left, top, right, bottom, lookBody - turn, lookHead, lookPitch, motion ? seconds * 20.0f : 0.0f, breath, 0.0f);
    }

    private static void figure(class_332 graphics, class_310 client, class_8685 skin, float zoom, int left, int top, int right, int bottom, int mouseX, int mouseY) {
        MenuPanel.figure(graphics, client, skin, zoom, left, top, right, bottom, mouseX, mouseY, Float.NaN);
    }

    private static void figure(class_332 graphics, class_310 client, class_8685 skin, float zoom, int left, int top, int right, int bottom, int mouseX, int mouseY, float spinYaw) {
        float centreX = (float)(left + right) / 2.0f;
        float centreY = (float)(top + bottom) / 2.0f;
        float yaw = MenuPanel.clamp((float)Math.atan((centreX - (float)mouseX) / 40.0f) * 20.0f, 28.0f);
        float pitch = MenuPanel.clamp((float)Math.atan((centreY - (float)mouseY) / 40.0f) * 20.0f, 14.0f);
        if (!Float.isNaN(spinYaw)) {
            MenuPanel.figure(graphics, client, skin, zoom, left, top, right, bottom, -spinYaw, 0.0f, 0.0f, client.field_1687 == null ? 0.0f : (float)(client.field_1687.method_75260() % 24000L), 0.0f, 0.0f);
            return;
        }
        MenuPanel.figure(graphics, client, skin, zoom, left, top, right, bottom, yaw, yaw, pitch, client.field_1687 == null ? 0.0f : (float)(client.field_1687.method_75260() % 24000L), 0.0f, pitch);
    }

    private static void figure(class_332 graphics, class_310 client, class_8685 skin, float zoom, int left, int top, int right, int bottom, float body, float head, float pitch, float age, float breath, float camera) {
        class_10055 state = STATE;
        state.field_58171 = class_1299.field_6097;
        state.field_53520 = skin;
        state.field_53328 = age + client.method_61966().method_60637(false);
        state.field_53329 = 0.6f;
        state.field_53330 = 1.8f;
        state.field_53331 = 1.62f;
        state.field_53453 = 1.0f;
        state.field_53454 = 1.0f;
        state.field_53446 = 180.0f + body;
        state.field_53447 = head;
        state.field_53448 = -pitch;
        state.field_53450 = 0.0f;
        state.field_53451 = 0.0f;
        state.field_53408 = class_1306.field_6183;
        state.field_53409 = class_1268.field_5808;
        state.field_53543 = MenuPanel.part(client, class_1664.field_7563);
        state.field_53544 = MenuPanel.part(client, class_1664.field_7564);
        state.field_53545 = MenuPanel.part(client, class_1664.field_7566);
        state.field_53546 = MenuPanel.part(client, class_1664.field_7565);
        state.field_53530 = MenuPanel.part(client, class_1664.field_7568);
        state.field_53531 = MenuPanel.part(client, class_1664.field_7570);
        state.field_53532 = MenuPanel.part(client, class_1664.field_7559);
        float scale = Math.min((float)(bottom - top) / 2.6f, (float)(right - left) / 2.2f) * zoom;
        Quaternionf turn = new Quaternionf().rotateZ((float)Math.PI);
        Quaternionf tilt = new Quaternionf().rotateX(camera * ((float)Math.PI / 180));
        turn.mul((Quaternionfc)tilt);
        graphics.method_70856((class_10017)state, scale, new Vector3f(0.0f, 0.9625f + breath * 0.012f, 0.0f), turn, tilt, left, top, right, bottom);
    }

    static {
        ours = widget -> false;
    }
}

