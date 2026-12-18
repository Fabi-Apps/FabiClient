/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_10275
 *  net.minecraft.class_10442
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_4608
 *  net.minecraft.class_5617
 *  net.minecraft.class_5617$class_5618
 *  software.bernie.geckolib.animatable.GeoAnimatable
 */
package net.millida.mod.actions.mob.misc;

import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.render.MobAnimatable;
import net.millida.mod.actions.render.ReplacedMobRenderer;
import net.minecraft.class_10042;
import net.minecraft.class_10275;
import net.minecraft.class_10442;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_4608;
import net.minecraft.class_5617;
import software.bernie.geckolib.animatable.GeoAnimatable;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class CreakingRenderer
extends ReplacedMobRenderer<class_10275> {
    public CreakingRenderer(class_5617.class_5618 context, AnimatedMob<class_10275> mob, class_5617<class_10275> vanilla) {
        super(context, mob, vanilla);
    }

    protected void extractLivingEntityRenderState(class_1309 entity, class_10042 state, float partialTick, class_10442 items) {
        class_10275 c;
        super.extractLivingEntityRenderState(entity, state, partialTick, items);
        if (entity instanceof class_10275 && (c = (class_10275)entity).method_65786()) {
            state.field_53449 = 0.0f;
            state.field_53460 = false;
        }
    }

    public int getPackedOverlay(MobAnimatable animatable, class_10275 entity, float u, float partialTick) {
        return entity.method_65786() ? class_4608.method_23625((int)class_4608.method_23210((float)u), (int)class_4608.method_23212((boolean)false)) : super.getPackedOverlay((MobAnimatable)((GeoAnimatable)animatable), (class_10275)((class_1297)entity), u, partialTick);
    }
}

