/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1306
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1839
 *  net.minecraft.class_310
 *  net.minecraft.class_572
 *  net.minecraft.class_630
 */
package net.millida.mod.hud;

import java.util.IdentityHashMap;
import java.util.Map;
import net.millida.core.hud.visual.pose.BodyAct;
import net.millida.core.hud.visual.pose.BodyAnimator;
import net.millida.core.hud.visual.pose.BodyAnims;
import net.millida.mod.combat.Swing;
import net.millida.mod.emote.Emotes;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1839;
import net.minecraft.class_310;
import net.minecraft.class_572;
import net.minecraft.class_630;

public final class HudBodyPose {
    private static final BodyAct ACT = new BodyAct();
    private static final float[] TURN = new float[3];
    private static final Map<Object, Integer> ITEMS = new IdentityHashMap<Object, Integer>();
    private static final Map<Object, Integer> RIDES = new IdentityHashMap<Object, Integer>();

    private HudBodyPose() {
    }

    public static class_1657 player(int entityId) {
        class_310 client = class_310.method_1551();
        if (client.field_1687 == null) {
            return null;
        }
        class_1297 entity = client.field_1687.method_8469(entityId);
        return entity instanceof class_1657 ? (class_1657)entity : null;
    }

    public static void apply(class_572<?> model, class_1657 player, boolean grounded, boolean climbing) {
        if (Emotes.controller().isPlaying(player.method_5667())) {
            return;
        }
        HudBodyPose.read(model, player, grounded, climbing);
        BodyAnimator.Track track = BodyAnims.track(player.method_5628(), ACT, System.currentTimeMillis());
        if (track == null) {
            return;
        }
        HudBodyPose.turn(track, 0, model.field_3398);
        HudBodyPose.turn(track, 1, model.field_3391);
        HudBodyPose.turn(track, 2, model.field_3401);
        HudBodyPose.turn(track, 3, model.field_27433);
        HudBodyPose.turn(track, 4, model.field_3392);
        HudBodyPose.turn(track, 5, model.field_3397);
    }

    static int item(class_1799 stack) {
        if (stack.method_7960()) {
            return 0;
        }
        class_1792 item = stack.method_7909();
        Integer known = ITEMS.get(item);
        if (known == null) {
            known = BodyAct.item(stack.method_7909().method_7876());
            ITEMS.put(item, known);
        }
        return known;
    }

    private static void read(class_572<?> model, class_1657 player, boolean grounded, boolean climbing) {
        BodyAct act = ACT;
        act.clear();
        act.mainRight = player.method_6068() == class_1306.field_6183;
        act.mainItem = HudBodyPose.item(player.method_6047());
        act.offItem = HudBodyPose.item(player.method_6079());
        if (player.method_6115()) {
            class_1839 animation = player.method_6030().method_7976();
            act.use = BodyAct.use(animation instanceof Enum ? ((Enum)animation).name() : String.valueOf(animation));
            act.useMain = player.method_6058() == class_1268.field_5808;
            act.useTicks = player.method_6048();
        }
        act.swinging = Swing.active((class_1309)player);
        act.climbing = climbing;
        act.grounded = grounded;
        act.y = player.method_23318();
        act.fall = (float)(player.field_6036 - player.method_23318());
        class_1297 vehicle = player.method_5854();
        if (vehicle != null) {
            act.ride = HudBodyPose.ride(vehicle);
            double dx = vehicle.method_23317() - vehicle.field_6014;
            double dz = vehicle.method_23321() - vehicle.field_5969;
            act.rideSpeed = (float)Math.sqrt(dx * dx + dz * dz);
            act.rideTurn = HudBodyPose.wrap(vehicle.method_5705(1.0f) - vehicle.method_5705(0.0f));
        }
        act.busy = player.method_6113() || player.method_6128() || player.method_20232();
        act.headPitch = model.field_3398.field_3654;
        act.headYaw = model.field_3398.field_3675;
    }

    private static int ride(class_1297 vehicle) {
        class_1299 type = vehicle.method_5864();
        Integer known = RIDES.get(type);
        if (known == null) {
            known = BodyAct.ride(vehicle.method_5864().method_5882());
            RIDES.put(type, known);
        }
        return known;
    }

    private static float wrap(float degrees) {
        float turn = degrees % 360.0f;
        if (turn >= 180.0f) {
            turn -= 360.0f;
        }
        if (turn < -180.0f) {
            turn += 360.0f;
        }
        return turn;
    }

    private static void turn(BodyAnimator.Track track, int joint, class_630 part) {
        float[] rotation = TURN;
        rotation[0] = part.field_3654;
        rotation[1] = part.field_3675;
        rotation[2] = part.field_3674;
        track.turn(joint, rotation);
        part.field_3654 = rotation[0];
        part.field_3675 = rotation[1];
        part.field_3674 = rotation[2];
    }
}

