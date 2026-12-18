/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_10186$class_10190
 *  net.minecraft.class_10192
 *  net.minecraft.class_10197
 *  net.minecraft.class_10201
 *  net.minecraft.class_10394
 *  net.minecraft.class_11659
 *  net.minecraft.class_11785
 *  net.minecraft.class_12249
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1799
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3879
 *  net.minecraft.class_4587
 *  net.minecraft.class_4608
 *  net.minecraft.class_5321
 *  net.minecraft.class_5602
 *  net.minecraft.class_630
 *  net.minecraft.class_898
 *  net.minecraft.class_9273
 *  net.minecraft.class_9273$class_4621
 *  net.minecraft.class_9334
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.cache.model.GeoQuad
 *  software.bernie.geckolib.cache.model.GeoVertex
 *  software.bernie.geckolib.cache.model.cuboid.CuboidGeoBone
 *  software.bernie.geckolib.constant.dataticket.DataTicket
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 *  software.bernie.geckolib.renderer.base.GeoRenderer
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 *  software.bernie.geckolib.renderer.layer.GeoRenderLayer
 */
package net.millida.mod.actions.mob.pets;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.ActionsLayers;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.compat.Geo;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.equipment.EquipmentLayer;
import net.millida.mod.actions.render.MobAnimatable;
import net.millida.mod.actions.render.ReplacedMobRenderer;
import net.minecraft.class_10042;
import net.minecraft.class_10186;
import net.minecraft.class_10192;
import net.minecraft.class_10197;
import net.minecraft.class_10201;
import net.minecraft.class_10394;
import net.minecraft.class_11659;
import net.minecraft.class_11785;
import net.minecraft.class_12249;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3879;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_5321;
import net.minecraft.class_5602;
import net.minecraft.class_630;
import net.minecraft.class_898;
import net.minecraft.class_9273;
import net.minecraft.class_9334;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.cache.model.GeoQuad;
import software.bernie.geckolib.cache.model.GeoVertex;
import software.bernie.geckolib.cache.model.cuboid.CuboidGeoBone;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.GeoRenderer;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class WolfArmorLayer<E extends class_1309>
extends GeoRenderLayer<MobAnimatable, E, GeoRenderState> {
    private static final DataTicket<class_1799> ARMOR = DataTicket.create((String)"ans_wolf_armor", class_1799.class);
    private static final String[][] SEGMENTS = new String[][]{{"head", "head"}, {"body", "centroid"}, {"upper_body", "upperbody"}, {"tail", "tailextra"}, {"right_hind_leg", "leg0bottom"}, {"left_hind_leg", "leg1bottom"}, {"right_front_leg", "legabottom"}, {"left_front_leg", "legbbottom"}};
    private static final Map<class_9273.class_4621, class_2960> CRACKS = Map.of(class_9273.class_4621.field_21082, class_2960.method_60656((String)"textures/entity/wolf/wolf_armor_crackiness_low.png"), class_9273.class_4621.field_21083, class_2960.method_60656((String)"textures/entity/wolf/wolf_armor_crackiness_medium.png"), class_9273.class_4621.field_21084, class_2960.method_60656((String)"textures/entity/wolf/wolf_armor_crackiness_high.png"));
    private List<Segment> segments;
    private class_10197 equipment;
    private boolean failed;

    private WolfArmorLayer(GeoRenderer<MobAnimatable, E, GeoRenderState> var1) {
        super(var1);
    }

    public static void install() {
        ActionsLayers.register(renderer -> {
            ReplacedMobRenderer var1;
            if (renderer instanceof ReplacedMobRenderer && ((MobAnimatable)(var1 = (ReplacedMobRenderer)((Object)renderer)).getAnimatable()).mob().type() == EntityTypes.WOLF) {
                var1.withRenderLayer(new WolfArmorLayer(var1));
            }
        });
    }

    public void addRenderData(MobAnimatable var1, E var2, GeoRenderState var3, float var4) {
        class_1799 var5;
        class_1799 class_17992 = var5 = var2 != null && !var2.method_6109() ? var2.method_6118(class_1304.field_48824) : class_1799.field_8037;
        if (WolfArmorLayer.asset(var5).isEmpty()) {
            var5 = class_1799.field_8037;
        }
        if (!var5.method_7960() || var3.hasGeckolibData(ARMOR)) {
            var3.addGeckolibData(ARMOR, (var5.method_7960() ? class_1799.field_8037 : var5.method_7972()));
        }
    }

    private static Optional<class_5321<class_10394>> asset(class_1799 var0) {
        class_10192 var1 = var0.method_7960() ? null : (class_10192)var0.method_58694(class_9334.field_54196);
        return var1 != null && var1.comp_3174() == class_1304.field_48824 ? var1.comp_3176() : Optional.empty();
    }

    public void submitRenderTask(RenderPassInfo<GeoRenderState> var1, class_11659 var2) {
        Optional<class_5321<class_10394>> var5;
        class_1799 var3 = (class_1799)var1.getGeckolibData(ARMOR);
        FrameResult var4 = (FrameResult)var1.getGeckolibData(FrameResult.TICKET);
        if (var3 != null && !var3.method_7960() && var4 != null && this.init() && !(var5 = WolfArmorLayer.asset(var3)).isEmpty()) {
            class_2960 var6 = CRACKS.get(class_9273.field_49211.method_57284(var3));
            class_4587 var7 = var1.poseStack();
            int var8 = var1.packedLight();
            int var9 = ((class_10042)var1.renderState()).field_61821;
            for (Segment var11 : this.segments) {
                GeoBone var12 = this.bone(var4, var11.bone);
                if (var12 == null) continue;
                var7.method_22903();
                var7.method_23760().method_66521(var1.getModelRenderMatrixPose());
                EquipmentLayer.toBone(var7, var12, var4.pose());
                var7.method_22905(-1.0f, -1.0f, 1.0f);
                WolfArmorLayer.fit(var7, var12, var11.box);
                this.equipment.method_64077(class_10186.class_10190.field_54128, var5.get(), (class_3879)var11.model, (Object)((class_10042)var1.renderState()), var3, var7, var2, var8, var9);
                if (var6 != null) {
                    Gfx.submitModel((class_11785)var2, var11.model, (class_10042)var1.renderState(), var7, Gfx.wolfArmorCracks(var6), var8, class_4608.field_21444, var9);
                }
                var7.method_22909();
            }
        }
    }

    private boolean init() {
        if (this.segments != null && this.equipment != null) {
            return true;
        }
        if (this.failed) {
            return false;
        }
        try {
            class_310 var1 = class_310.method_1551();
            class_630 var2 = var1.method_31974().method_32072(class_5602.field_47877);
            ArrayList<Segment> var3 = new ArrayList<Segment>();
            for (String[] var7 : SEGMENTS) {
                if (!var2.method_41919(var7[0])) continue;
                class_630 var8 = var2.method_32086(var7[0]);
                var3.add(new Segment(var7[1], new PartModel(var8), WolfArmorLayer.box(var8)));
            }
            this.equipment = Gfx.equipmentRenderer(WolfArmorLayer.equipmentAssets(var1.method_1561()));
            this.segments = List.copyOf(var3);
            return true;
        }
        catch (ReflectiveOperationException | RuntimeException var9) {
            this.failed = true;
            ActionsCommon.LOGGER.error("[ans] wolf armour layer unavailable (logged once)", (Throwable)var9);
            return false;
        }
    }

    private static class_10201 equipmentAssets(class_898 var0) throws ReflectiveOperationException {
        for (Field var4 : class_898.class.getDeclaredFields()) {
            if (var4.getType() != class_10201.class) continue;
            var4.setAccessible(true);
            return (class_10201)var4.get(var0);
        }
        throw new NoSuchFieldException("EntityRenderDispatcher equipment assets");
    }

    private static float[] box(class_630 var0) {
        PartModel.zero(var0);
        float[] var1 = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -3.4028235E38f, -3.4028235E38f, -3.4028235E38f};
        boolean[] var2 = new boolean[]{false};
        var0.method_35745(new class_4587(), (var2x, var3, var4, var5) -> {
            if (!var2[0]) {
                var2[0] = true;
                for (int var6 = 0; var6 < 8; ++var6) {
                    Vector4f var7 = new Vector4f((var6 & 1) == 0 ? var5.field_3645 : var5.field_3648, (var6 & 2) == 0 ? var5.field_3644 : var5.field_3647, (var6 & 4) == 0 ? var5.field_3643 : var5.field_3646, 16.0f).div(16.0f).mul((Matrix4fc)var2x.method_23761());
                    var1[0] = Math.min(var1[0], var7.x * 16.0f);
                    var1[1] = Math.min(var1[1], var7.y * 16.0f);
                    var1[2] = Math.min(var1[2], var7.z * 16.0f);
                    var1[3] = Math.max(var1[3], var7.x * 16.0f);
                    var1[4] = Math.max(var1[4], var7.y * 16.0f);
                    var1[5] = Math.max(var1[5], var7.z * 16.0f);
                }
            }
        });
        return var1;
    }

    private static void fit(class_4587 var0, GeoBone var1, float[] var2) {
        if (var1 instanceof CuboidGeoBone) {
            CuboidGeoBone var3 = (CuboidGeoBone)var1;
            if (var3.cubes.length != 0) {
                float[] var4 = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -3.4028235E38f, -3.4028235E38f, -3.4028235E38f};
                for (GeoQuad var8 : var3.cubes[0].quads()) {
                    for (GeoVertex var12 : var8.vertices()) {
                        float var13 = -(var12.posX() * 16.0f - var1.pivotX());
                        float var14 = -(var12.posY() * 16.0f - var1.pivotY());
                        float var15 = var12.posZ() * 16.0f - var1.pivotZ();
                        var4[0] = Math.min(var4[0], var13);
                        var4[1] = Math.min(var4[1], var14);
                        var4[2] = Math.min(var4[2], var15);
                        var4[3] = Math.max(var4[3], var13);
                        var4[4] = Math.max(var4[4], var14);
                        var4[5] = Math.max(var4[5], var15);
                    }
                }
                float var16 = (var4[3] - var4[0]) / (var2[3] - var2[0]);
                float var17 = (var4[4] - var4[1]) / (var2[4] - var2[1]);
                float var18 = (var4[5] - var4[2]) / (var2[5] - var2[2]);
                if (var16 > 0.0f && var17 > 0.0f && var18 > 0.0f && Float.isFinite(var16 + var17 + var18)) {
                    var0.method_46416((var4[0] + var4[3]) / 32.0f, (var4[1] + var4[4]) / 32.0f, (var4[2] + var4[5]) / 32.0f);
                    var0.method_22905(var16, var17, var18);
                    var0.method_46416(-(var2[0] + var2[3]) / 32.0f, -(var2[1] + var2[4]) / 32.0f, -(var2[2] + var2[5]) / 32.0f);
                }
            }
        }
    }

    private GeoBone bone(FrameResult var1, String var2) {
        for (RenderLayer var4 : var1.layers()) {
            Optional var6;
            BakedGeoModel var5 = this.getGeoModel().getBakedModel(var4.model());
            if (Geo.missing(var5) || !(var6 = var5.getBone(var2)).isPresent()) continue;
            return (GeoBone)var6.get();
        }
        return null;
    }

    private record Segment(String bone, PartModel model, float[] box) {
    }

    private static final class PartModel
    extends class_3879<Object> {
        PartModel(class_630 var1) {
            super(var1, class_12249::method_75966);
        }

        static void zero(class_630 var0) {
            var0.field_3655 = 0.0f;
            var0.field_3656 = 0.0f;
            var0.field_3657 = 0.0f;
            var0.field_3674 = 0.0f;
            var0.field_3675 = 0.0f;
            var0.field_3654 = 0.0f;
        }

        public void method_2819(Object var1) {
            this.method_63514();
            PartModel.zero(this.field_54014);
            this.field_54014.field_3665 = true;
        }
    }
}

