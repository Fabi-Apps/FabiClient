/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1306
 *  net.minecraft.class_1764
 *  net.minecraft.class_1799
 *  net.minecraft.class_1839
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import java.lang.reflect.Method;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.pose.BodyAct;
import net.millida.core.hud.visual.pose.BodyView;
import net.millida.mod.hud.HudBodyPose;
import net.millida.mod.hud.HudVersion;
import net.minecraft.class_1306;
import net.minecraft.class_1764;
import net.minecraft.class_1799;
import net.minecraft.class_1839;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_746;

public final class HudBodyView {
    private static final BodyView.Input INPUT = new BodyView.Input();
    private static final float[] SHIFT = new float[2];
    private static boolean level;
    private static Object marked;
    private static int hidden;
    private static boolean seen;
    private static boolean handsSeen;
    private static boolean shadersLooked;
    private static Object shaders;
    private static Method shadowPass;

    private HudBodyView() {
    }

    public static void level(boolean inside) {
        level = inside;
    }

    public static boolean admit(boolean detached) {
        boolean shown;
        if (!seen && HudHooks.started()) {
            seen = true;
            HudHooks.provide("visual.body_view");
        }
        class_310 client = class_310.method_1551();
        class_746 player = client.field_1724;
        boolean bl = shown = player != null && BodyView.shown(HudBodyView.read(client, player));
        if (!shown) {
            marked = null;
        }
        return detached || shown;
    }

    public static boolean begin(Object state, int entityId, float bodyYaw, class_4587 pose) {
        if (!level) {
            return false;
        }
        class_310 client = class_310.method_1551();
        class_746 player = client.field_1724;
        if (player == null || player.method_5628() != entityId) {
            return false;
        }
        if (!BodyView.shown(HudBodyView.read(client, player))) {
            marked = null;
            return false;
        }
        marked = state;
        hidden = BodyView.hidden(INPUT);
        BodyView.shift(bodyYaw, INPUT, SHIFT);
        pose.method_22903();
        pose.method_46416(SHIFT[0], 0.0f, SHIFT[1]);
        return true;
    }

    public static void end(class_4587 pose, boolean drawnAlready) {
        pose.method_22909();
        if (drawnAlready) {
            marked = null;
        }
    }

    public static int parts(Object state) {
        return state != null && state == marked ? hidden : 0;
    }

    public static int shell(Object state) {
        return BodyView.shell(HudBodyView.parts(state));
    }

    public static boolean hides(Object state, CosmeticSlot slot) {
        return (HudBodyView.parts(state) & 1) != 0 && BodyView.hidesSlot(slot);
    }

    public static boolean ownArms() {
        if (!handsSeen && HudHooks.started()) {
            handsSeen = true;
            HudHooks.provide("visual.body_arms");
        }
        class_310 client = class_310.method_1551();
        class_746 player = client.field_1724;
        return player != null && BodyView.ownArms(HudBodyView.read(client, player));
    }

    private static BodyView.Input read(class_310 client, class_746 player) {
        BodyView.Input in = INPUT;
        in.clear();
        in.firstPerson = !HudVersion.thirdPerson(client);
        in.ownEyes = client.method_1560() == player;
        in.sleeping = player.method_6113();
        in.gliding = player.method_6128();
        in.prone = player.method_20232();
        in.spectator = player.method_7325();
        in.riding = player.method_5765();
        in.crouching = player.method_18276();
        in.mainRight = player.method_6068() == class_1306.field_6183;
        in.mainEmpty = player.method_6047().method_7960();
        in.offEmpty = player.method_6079().method_7960();
        in.mainMap = HudBodyPose.item(player.method_6047()) == 2;
        in.offMap = HudBodyPose.item(player.method_6079()) == 2;
        in.aiming = HudBodyView.aiming(player);
        in.pitch = player.method_5695(1.0f);
        in.shadowPass = HudBodyView.shadowPass();
        in.handsHooked = handsSeen;
        return in;
    }

    private static boolean aiming(class_746 player) {
        if (player.method_6115()) {
            String name;
            class_1839 animation = player.method_6030().method_7976();
            String string = name = animation instanceof Enum ? ((Enum)animation).name() : String.valueOf(animation);
            if (BodyAct.use(name) == 4) {
                return true;
            }
        }
        return class_1764.method_7781((class_1799)player.method_6047()) || class_1764.method_7781((class_1799)player.method_6079());
    }

    private static boolean shadowPass() {
        if (!shadersLooked) {
            shadersLooked = true;
            try {
                Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                shaders = api.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                shadowPass = api.getMethod("isRenderingShadowPass", new Class[0]);
            }
            catch (ReflectiveOperationException absent) {
                shadowPass = null;
            }
            catch (LinkageError absent) {
                shadowPass = null;
            }
        }
        if (shadowPass == null || shaders == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(shadowPass.invoke(shaders, new Object[0]));
        }
        catch (ReflectiveOperationException broken) {
            shadowPass = null;
            return false;
        }
    }
}

