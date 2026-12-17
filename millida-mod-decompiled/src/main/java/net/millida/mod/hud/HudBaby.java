/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10055
 *  net.minecraft.class_11677
 *  net.minecraft.class_1304
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_5605
 *  net.minecraft.class_5607
 *  net.minecraft.class_5609
 *  net.minecraft.class_572
 *  net.minecraft.class_591
 *  net.minecraft.class_7920
 *  net.minecraft.class_9950
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.BabyBody;
import net.minecraft.class_10055;
import net.minecraft.class_11677;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_5605;
import net.minecraft.class_5607;
import net.minecraft.class_5609;
import net.minecraft.class_572;
import net.minecraft.class_591;
import net.minecraft.class_7920;
import net.minecraft.class_9950;

public final class HudBaby {
    private static final int SKIN_SIZE = 64;
    private static final int ARMOR_HEIGHT = 32;
    private static final class_5605 INNER_ARMOR = new class_5605(0.5f);
    private static final class_5605 OUTER_ARMOR = new class_5605(1.0f);
    private static Body wide;
    private static Body slim;
    private static class_9950 cape;
    private static class_11677<class_591> armor;

    private HudBaby() {
    }

    public static void mark(Object entity, class_10055 state) {
        if (!(entity instanceof class_1657)) {
            return;
        }
        class_310 client = class_310.method_1551();
        if (!BabyBody.wanted(entity == client.field_1724)) {
            return;
        }
        state.field_53457 = true;
        state.field_53454 = 0.5f;
        class_243 tag = state.field_53338;
        if (tag != null) {
            state.field_53338 = new class_243(tag.field_1352, tag.field_1351 * (double)BabyBody.heightShare(), tag.field_1350);
        }
    }

    public static boolean marked(Object state) {
        return state instanceof class_10055 && ((class_10055)state).field_53457;
    }

    public static class_591 body(class_10055 state) {
        if (state.field_53520.comp_1629() == class_7920.field_41122) {
            if (slim == null) {
                slim = new Body(true);
            }
            return slim;
        }
        if (wide == null) {
            wide = new Body(false);
        }
        return wide;
    }

    public static class_572<?> armor(class_1304 slot) {
        if (armor == null) {
            armor = class_591.method_72857((class_5605)INNER_ARMOR, (class_5605)OUTER_ARMOR).method_72962(mesh -> new class_591(class_5607.method_32110((class_5609)mesh, (int)64, (int)32).method_62137(class_572.field_52918).method_32109(), false));
        }
        return (class_572)armor.method_72959(slot);
    }

    public static class_9950 cape() {
        if (cape == null) {
            cape = new class_9950(class_9950.method_62108().method_62137(class_572.field_52918).method_32109());
        }
        return cape;
    }

    static final class Body
    extends class_591 {
        static final float CROUCH_HEAD = 4.2f;
        static final float CROUCH_BODY = 3.2f;
        static final float CROUCH_LEGS = 4.0f;

        Body(boolean slim) {
            super(class_5607.method_32110((class_5609)class_591.method_32028((class_5605)class_5605.field_27715, (boolean)slim), (int)64, (int)64).method_62137(class_572.field_52918).method_32109(), slim);
        }

        public void method_62110(class_10055 state) {
            super.method_62110(state);
            if (!state.field_53410) {
                return;
            }
            this.field_3398.field_3656 -= 4.2f - BabyBody.move(4.2f);
            this.field_3391.field_3656 -= 3.2f - BabyBody.move(3.2f);
            this.field_27433.field_3656 -= 3.2f - BabyBody.move(3.2f);
            this.field_3401.field_3656 -= 3.2f - BabyBody.move(3.2f);
            this.field_3397.field_3655 -= 4.0f - BabyBody.move(4.0f);
            this.field_3392.field_3655 -= 4.0f - BabyBody.move(4.0f);
        }
    }
}

