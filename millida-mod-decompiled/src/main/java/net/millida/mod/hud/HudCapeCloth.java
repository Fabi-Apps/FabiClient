/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_1297
 *  net.minecraft.class_310
 *  net.minecraft.class_5603
 *  net.minecraft.class_5605
 *  net.minecraft.class_5606
 *  net.minecraft.class_5607
 *  net.minecraft.class_5609
 *  net.minecraft.class_5610
 *  net.minecraft.class_572
 *  net.minecraft.class_591
 *  net.minecraft.class_630
 *  net.minecraft.class_638
 *  net.minecraft.class_9950
 */
package net.millida.mod.hud;

import net.millida.core.animation.cape.CapeMotion;
import net.millida.core.hud.visual.CapeCloth;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudBaby;
import net.minecraft.class_10055;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_5603;
import net.minecraft.class_5605;
import net.minecraft.class_5606;
import net.minecraft.class_5607;
import net.minecraft.class_5609;
import net.minecraft.class_5610;
import net.minecraft.class_572;
import net.minecraft.class_591;
import net.minecraft.class_630;
import net.minecraft.class_638;
import net.minecraft.class_9950;

public final class HudCapeCloth {
    private static final String CAPE = "cape";
    private static final String LINK = "millida_link";
    private static final int SHEET = 64;
    private static final float DEGREES = (float)Math.PI / 180;
    private static Cloth smooth;
    private static Cloth blocky;

    private HudCapeCloth() {
    }

    public static boolean wanted(class_10055 state) {
        return CapeCloth.active() && !HudBaby.marked(state);
    }

    public static class_572<class_10055> model() {
        if (CapeCloth.pieces() == 4) {
            if (blocky == null) {
                blocky = new Cloth(4);
            }
            return blocky;
        }
        if (smooth == null) {
            smooth = new Cloth(16);
        }
        return smooth;
    }

    private static class_630 bake(int pieces) {
        float rows = 16.0f / (float)pieces;
        class_5609 mesh = class_591.method_32028((class_5605)class_5605.field_27715, (boolean)false);
        class_5610 part = mesh.method_32111().method_72895().method_32116("body").method_32117(CAPE, HudCapeCloth.piece(0, rows), class_5603.method_32091((float)0.0f, (float)0.0f, (float)2.0f, (float)0.0f, (float)((float)Math.PI), (float)0.0f));
        for (int index = 1; index < pieces; ++index) {
            part = part.method_32117(LINK, HudCapeCloth.piece(Math.round((float)index * rows), rows), class_5603.method_32090((float)0.0f, (float)rows, (float)0.0f));
        }
        return class_5607.method_32110((class_5609)mesh, (int)64, (int)64).method_32109();
    }

    private static class_5606 piece(int row, float rows) {
        return class_5606.method_32108().method_32101(0, row).method_32099(-5.0f, 0.0f, -1.0f, 10.0f, rows, 1.0f, class_5605.field_27715, 1.0f, 0.5f);
    }

    static final class Cloth
    extends class_9950 {
        private final class_630[] links;
        private final float[] bends;
        private final float[] turns;
        private final float[] lag = new float[3];
        private final CapeMotion motion = new CapeMotion();

        Cloth(int pieces) {
            super(HudCapeCloth.bake(pieces));
            this.links = new class_630[pieces - 1];
            this.bends = new float[pieces];
            this.turns = new float[pieces * 2];
            class_630 part = this.field_3391.method_32086(HudCapeCloth.CAPE);
            for (int index = 0; index < this.links.length; ++index) {
                this.links[index] = part = part.method_32086(HudCapeCloth.LINK);
            }
        }

        public void method_62110(class_10055 state) {
            Compat.clothLag(state, this.lag);
            this.motion.pose(this.lag[0], this.lag[1], state.field_53410, state.field_53412, state.field_53448);
            this.track(state.field_53528, state.field_53458);
            CapeCloth.pose(state.field_53528, this.motion, System.nanoTime(), this.bends.length, this.bends, this.turns);
            state.field_53536 = 0.0f;
            state.field_53537 = CapeCloth.leanFor(this.bends[0]);
            if (CapeCloth.simulated()) {
                state.field_53538 = 0.0f;
            }
            try {
                super.method_62110(state);
            }
            finally {
                state.field_53536 = this.lag[0];
                state.field_53537 = this.lag[1];
                state.field_53538 = this.lag[2];
            }
            for (int index = 0; index < this.links.length; ++index) {
                int piece = index + 1;
                this.links[index].field_3654 = -this.bends[piece] * ((float)Math.PI / 180);
                this.links[index].field_3675 = this.turns[piece * 2] * ((float)Math.PI / 180);
                this.links[index].field_3674 = this.turns[piece * 2 + 1] * ((float)Math.PI / 180);
            }
        }

        private void track(int id, boolean inWater) {
            class_1297 entity;
            class_310 game = class_310.method_1551();
            class_638 level = game.field_1687;
            class_1297 class_12972 = entity = level == null ? null : level.method_8469(id);
            if (entity == null) {
                this.motion.unmoved(inWater);
                return;
            }
            this.motion.moved(entity.field_6012, game.method_61966().method_60637(false), entity.method_23317() - entity.field_6014, entity.method_23318() - entity.field_6036, entity.method_23321() - entity.field_5969, entity.method_36454(), entity.method_5869());
        }
    }
}

