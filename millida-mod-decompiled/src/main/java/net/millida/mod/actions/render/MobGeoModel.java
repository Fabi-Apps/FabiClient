/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 */
package net.millida.mod.actions.render;

import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.EntityBundle;
import net.millida.mod.actions.bedrock.EntityBundles;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.render.MobAnimatable;
import net.minecraft.class_2960;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;

public final class MobGeoModel
extends GeoModel<MobAnimatable> {
    private final AnimatedMob<?> mob;

    public MobGeoModel(AnimatedMob<?> mob) {
        this.mob = mob;
    }

    public class_2960 getModelResource(GeoRenderState state) {
        FrameResult frame = (FrameResult)state.getGeckolibData(FrameResult.TICKET);
        if (frame != null && !frame.layers().isEmpty()) {
            return frame.layers().getFirst().model();
        }
        EntityBundle bundle = EntityBundles.get(this.mob.id(), this.mob.bundleFile());
        class_2960 geo = bundle == null ? null : bundle.geometry.get("default");
        return geo != null ? geo : AnimatedMob.geoId(this.mob.id());
    }

    public class_2960 getTextureResource(GeoRenderState state) {
        FrameResult frame = (FrameResult)state.getGeckolibData(FrameResult.TICKET);
        if (frame != null && !frame.layers().isEmpty()) {
            return frame.layers().getFirst().texture();
        }
        EntityBundle bundle = EntityBundles.get(this.mob.id(), this.mob.bundleFile());
        class_2960 tex = bundle == null ? null : bundle.textures.get("default");
        return tex != null ? tex : ActionsCommon.id("textures/entity/" + this.mob.id() + "/default.png");
    }

    public class_2960 getAnimationResource(MobAnimatable animatable) {
        EntityBundle bundle = EntityBundles.get(this.mob.id(), this.mob.bundleFile());
        return bundle != null && bundle.animationFile != null ? bundle.animationFile : AnimatedMob.geoId(this.mob.id());
    }
}

