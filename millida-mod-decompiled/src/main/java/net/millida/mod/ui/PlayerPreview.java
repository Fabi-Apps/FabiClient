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
 *  net.minecraft.class_490
 *  net.minecraft.class_8685
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package net.millida.mod.ui;

import com.mojang.authlib.GameProfile;
import java.util.function.Supplier;
import net.millida.core.hud.HeadFrame;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.core.wardrobe.HeadFollow;
import net.millida.mod.Millida;
import net.millida.mod.compat.Compat;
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
import net.minecraft.class_490;
import net.minecraft.class_8685;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class PlayerPreview {
    private static final float PLAYER_HEIGHT = 1.8f;
    private static final float FIT_HEIGHT = 2.6f;
    private static final float FIT_WIDTH = 2.2f;
    private static final float LOOK = 30.0f;
    private static final HeadFollow HEAD = new HeadFollow();
    private static float ownScale = Float.NaN;
    private static final class_10055 SKIN_STATE = new class_10055();
    private static Supplier<class_8685> lookup;

    private PlayerPreview() {
    }

    public static void head(class_332 graphics, int left, int top, int right, int bottom, class_1309 entity) {
        int size = HeadFrame.pixelsPerBlock(right - left, entity.method_17681());
        float own = entity.method_6109() ? 0.5f : 1.0f;
        class_490.method_2486((class_332)graphics, (int)left, (int)top, (int)right, (int)bottom, (int)size, (float)((entity.method_5751() - entity.method_17682() / 2.0f) / own), (float)((left + right) / 2), (float)((top + bottom) / 2), (class_1309)entity);
    }

    public static void render(class_332 graphics, int left, int top, int right, int bottom, int mouseX, int mouseY, class_1309 entity) {
        PlayerPreview.render(graphics, 1.0f, left, top, right, bottom, mouseX, mouseY, entity);
    }

    public static void render(class_332 graphics, float zoom, int left, int top, int right, int bottom, int mouseX, int mouseY, class_1309 entity) {
        int size = Math.max(16, (int)(Math.min((float)(bottom - top) / 2.6f, (float)(right - left) / 2.2f) * zoom));
        class_490.method_2486((class_332)graphics, (int)left, (int)top, (int)right, (int)bottom, (int)size, (float)0.0625f, (float)mouseX, (float)mouseY, (class_1309)entity);
    }

    public static void renderTurned(class_332 graphics, int left, int top, int right, int bottom, float yaw, float pitch, float zoom, int mouseX, int mouseY, class_1309 entity) {
        class_10017 state = Compat.inventoryState(entity);
        if (state instanceof class_10055) {
            class_10055 avatar = (class_10055)state;
            avatar.field_53446 = 180.0f - yaw;
            avatar.field_53447 = PlayerPreview.headYaw(yaw, PlayerPreview.look(left, right, mouseX, 40.0f));
            avatar.field_53448 = -pitch - PlayerPreview.look(top, bottom, mouseY, 40.0f);
            avatar.field_53450 = 0.0f;
            avatar.field_53451 = 0.0f;
            avatar.field_53329 /= avatar.field_53453;
            avatar.field_53330 /= avatar.field_53453;
            ownScale = avatar.field_53453;
            avatar.field_53453 = 1.0f;
        }
        PlayerPreview.submit(graphics, state, left, top, right, bottom, pitch, zoom);
    }

    public static void renderSkin(class_332 graphics, int left, int top, int right, int bottom, float yaw, float pitch, float zoom, int mouseX, int mouseY) {
        class_310 client = class_310.method_1551();
        class_8685 skin = PlayerPreview.skin(client);
        if (skin == null) {
            return;
        }
        class_10055 state = SKIN_STATE;
        state.field_58171 = class_1299.field_6097;
        state.field_53520 = skin;
        state.field_53328 = (client.field_1687 == null ? 0.0f : (float)(client.field_1687.method_75260() % 24000L)) + client.method_61966().method_60637(false);
        state.field_53329 = 0.6f;
        state.field_53330 = 1.8f;
        state.field_53331 = 1.62f;
        state.field_53453 = 1.0f;
        state.field_53454 = 1.0f;
        state.field_53446 = 180.0f - yaw;
        state.field_53447 = PlayerPreview.headYaw(yaw, PlayerPreview.look(left, right, mouseX, 40.0f));
        state.field_53448 = -pitch - PlayerPreview.look(top, bottom, mouseY, 40.0f);
        state.field_53450 = 0.0f;
        state.field_53451 = 0.0f;
        state.field_53408 = class_1306.field_6183;
        state.field_53409 = class_1268.field_5808;
        state.field_53543 = PlayerPreview.part(client, class_1664.field_7563);
        state.field_53544 = PlayerPreview.part(client, class_1664.field_7564);
        state.field_53545 = PlayerPreview.part(client, class_1664.field_7566);
        state.field_53546 = PlayerPreview.part(client, class_1664.field_7565);
        state.field_53530 = PlayerPreview.part(client, class_1664.field_7568);
        state.field_53531 = PlayerPreview.part(client, class_1664.field_7570);
        state.field_53532 = PlayerPreview.part(client, class_1664.field_7559);
        PlayerPreview.submit(graphics, (class_10017)state, left, top, right, bottom, pitch, zoom);
    }

    private static float headYaw(float bodyTurn, float follow) {
        return HEAD.next(bodyTurn, follow, System.nanoTime());
    }

    private static float look(int from, int to, int mouse, float divisor) {
        float centre = (float)(from + to) / 2.0f;
        float angle = (float)Math.atan((centre - (float)mouse) / divisor) * 20.0f;
        return angle < -30.0f ? -30.0f : (angle > 30.0f ? 30.0f : angle);
    }

    private static void submit(class_332 graphics, class_10017 state, int left, int top, int right, int bottom, float pitch, float zoom) {
        float scale = Math.min((float)(bottom - top) / 2.6f, (float)(right - left) / 2.2f) * zoom;
        ModTelemetry.figure("wardrobe_state", 1.875f * scale / (float)Math.max(1, bottom - top), ownScale);
        ownScale = Float.NaN;
        Quaternionf turn = new Quaternionf().rotateZ((float)Math.PI);
        Quaternionf tilt = new Quaternionf().rotateX(pitch * ((float)Math.PI / 180));
        turn.mul((Quaternionfc)tilt);
        graphics.method_70856(state, scale, new Vector3f(0.0f, 0.9625f, 0.0f), turn, tilt, left, top, right, bottom);
    }

    private static boolean part(class_310 client, class_1664 part) {
        return client.field_1690 == null || client.field_1690.method_32594(part);
    }

    private static class_8685 skin(class_310 client) {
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
}

