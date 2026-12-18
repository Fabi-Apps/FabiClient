/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10186$class_10188
 *  net.minecraft.class_10186$class_10189
 *  net.minecraft.class_10186$class_10190
 *  net.minecraft.class_10192
 *  net.minecraft.class_10201
 *  net.minecraft.class_11659
 *  net.minecraft.class_12249
 *  net.minecraft.class_1304
 *  net.minecraft.class_1799
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_4608
 *  net.minecraft.class_5321
 *  net.minecraft.class_5601
 *  net.minecraft.class_5602
 *  net.minecraft.class_5617$class_5618
 *  net.minecraft.class_572
 *  net.minecraft.class_630
 *  net.minecraft.class_746
 *  net.minecraft.class_9282
 *  net.minecraft.class_9334
 */
package net.millida.mod.hud;

import java.util.List;
import java.util.Optional;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.hand.HandMotion;
import net.millida.core.telemetry.ModTelemetry;
import net.minecraft.class_10186;
import net.minecraft.class_10192;
import net.minecraft.class_10201;
import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_5321;
import net.minecraft.class_5601;
import net.minecraft.class_5602;
import net.minecraft.class_5617;
import net.minecraft.class_572;
import net.minecraft.class_630;
import net.minecraft.class_746;
import net.minecraft.class_9282;
import net.minecraft.class_9334;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudArmSleeve {
    private static final class_10186.class_10190 TYPE = class_10186.class_10190.field_54125;
    private final class_572<?> model;
    private final class_10201 assets;

    public HudArmSleeve(class_5617.class_5618 context, boolean slim) {
        this.model = new class_572(context.method_32167((class_5601)(slim ? class_5602.field_61697 : class_5602.field_61701).comp_4543()));
        this.assets = context.method_64071();
    }

    public void submit(class_4587 pose, class_11659 queue, int light, class_630 arm, boolean right) {
        if (!HudHooks.started() || !HandMotion.sleeveWanted()) {
            return;
        }
        try {
            Optional asset;
            class_746 player = class_310.method_1551().field_1724;
            class_1799 stack = player == null ? class_1799.field_8037 : player.method_6118(class_1304.field_6174);
            class_10192 worn = (class_10192)stack.method_58694(class_9334.field_54196);
            Optional optional = asset = worn == null ? Optional.empty() : worn.comp_3176();
            if (asset.isEmpty()) {
                return;
            }
            List<class_10186.class_10189> layers = this.assets.method_64087((class_5321)asset.get()).method_63996(TYPE);
            class_630 sleeve = right ? this.model.field_3401 : this.model.field_27433;
            sleeve.method_32085(arm.method_32084());
            for (class_10186.class_10189 layer : layers) {
                if (HudArmSleeve.color(layer, stack) == 0) continue;
                queue.method_73491(sleeve, pose, class_12249.method_75966((class_2960)layer.method_64007(TYPE)), light, class_4608.field_21444, null);
            }
        }
        catch (RuntimeException broken) {
            ModTelemetry.error("render", broken);
        }
    }

    private static int color(class_10186.class_10189 layer, class_1799 stack) {
        if (layer.comp_3172().isEmpty()) {
            return -1;
        }
        int plain = ((class_10186.class_10188)layer.comp_3172().get()).comp_3170().orElse(0);
        int dye = class_9282.method_57470((class_1799)stack, (int)plain);
        return dye == 0 ? 0 : 0xFF000000 | dye;
    }
}

