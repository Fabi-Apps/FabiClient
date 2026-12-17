/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1764
 *  net.minecraft.class_1799
 *  net.minecraft.class_310
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 */
package net.millida.mod.actions.mixin.tune;

import java.util.Map;
import net.millida.mod.actions.bedrock.BoneTransforms;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.MobPose;
import net.millida.mod.actions.bedrock.ModelLocator;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.particle.RuntimeEffects;
import net.millida.mod.actions.tune.ItemCenter;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1764;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;

@Mixin(value={RuntimeEffects.class}, remap=false)
public abstract class AttachableLocatorMixin {
    @Shadow
    private FrameResult ownFrame;
    @Shadow
    private Map<BakedGeoModel, ? extends Map<String, ? extends Matrix4fc>> anchors;
    @Shadow
    private class_1297 actor;
    @Unique
    private static final boolean ANS_FOLLOW_3P = "true".equals(System.getProperty("ans.locatorFollowItem3p", "false"));
    @Unique
    private static final boolean ANS_XBOW_FLIP = !"false".equals(System.getProperty("ans.crossbowFlip3p", "true"));
    @Unique
    private static final float ANS_XBOW_UP = AttachableLocatorMixin.actions$f("ans.crossbowUp3p", 0.65f);
    @Unique
    private static final boolean ANS_MIRROR_3P = !"false".equals(System.getProperty("ans.locatorMirrorX3p", "true"));
    @Unique
    private static final boolean ANS_MIRROR_X = !"false".equals(System.getProperty("ans.locatorMirrorX", "false"));
    @Unique
    private static final boolean ANS_FOLLOW = !"false".equals(System.getProperty("ans.locatorFollowItem", "true"));

    @Unique
    private static float actions$f(String var0, float var1) {
        try {
            return Float.parseFloat(System.getProperty(var0, Float.toString(var1)));
        }
        catch (NumberFormatException var3) {
            return var1;
        }
    }

    @Shadow
    private static ModelLocator locator(BakedGeoModel var0, String var1) {
        throw new AssertionError();
    }

    @Shadow
    private static void prep(Matrix4f var0, GeoBone var1, MobPose var2) {
        throw new AssertionError();
    }

    @Inject(method={"attachableLocator"}, at={@At(value="HEAD")}, cancellable=true)
    private void actions$handLocator(Matrix4f var1, String var2, CallbackInfo var3) {
        FrameResult var4 = this.ownFrame;
        Map<BakedGeoModel, ? extends Map<String, ? extends Matrix4fc>> var5 = this.anchors;
        if (var4 != null && var5 != null) {
            for (RenderLayer var7 : var4.layers()) {
                BakedGeoModel var8 = BoneTransforms.model(var7.model());
                if (var8 == null || AttachableLocatorMixin.locator(var8, var2) == null) continue;
                return;
            }
            for (RenderLayer var20 : var4.layers()) {
                class_1309 var22;
                class_1297 class_12972;
                boolean var16;
                Map<String, ? extends Matrix4fc> var9;
                BakedGeoModel var21 = BoneTransforms.model(var20.model());
                if (var21 == null || (var9 = var5.get(var21)) == null || var9.isEmpty()) continue;
                Matrix4fc var10 = var9.get("item");
                GeoBone var11 = (GeoBone)((Map)var21.boneLookup().get()).get("item");
                if (var10 == null || var11 == null) continue;
                var1.mul(var10);
                GeoBone var12 = var11.parent();
                class_310 var13 = class_310.method_1551();
                boolean var14 = this.actor != null && this.actor == var13.field_1724 && var13.field_1690.method_31044().method_31034();
                boolean var15 = var14 ? ANS_FOLLOW : ANS_FOLLOW_3P;
                boolean bl = var16 = var14 ? ANS_MIRROR_X : ANS_MIRROR_3P;
                if (var15) {
                    AttachableLocatorMixin.prep(var1, var11, var4.pose());
                    float[] var17 = ItemCenter.of(var21, var11);
                    if (var17 != null) {
                        var1.translate(var17[0], var17[1], var17[2]);
                    } else if (var12 != null) {
                        var1.translate(var12.pivotX() / 16.0f, var12.pivotY() / 16.0f, var12.pivotZ() / 16.0f);
                    } else {
                        var1.translate(0.0f, 1.5f, 0.0f);
                    }
                } else if (var12 != null) {
                    var1.translate(var12.pivotX() / 16.0f, var12.pivotY() / 16.0f, var12.pivotZ() / 16.0f);
                } else {
                    var1.translate(0.0f, 1.5f, 0.0f);
                }
                if (!var14 && !var15 && ANS_XBOW_FLIP && (class_12972 = this.actor) instanceof class_1309 && (var22 = (class_1309)class_12972).method_6047().method_7909() instanceof class_1764 && (!var22.method_6115() || var22.method_6048() >= class_1764.method_7775((class_1799)var22.method_6047(), (class_1309)var22))) {
                    var1.rotateX((float)Math.PI);
                    var1.translateLocal(0.0f, ANS_XBOW_UP, 0.0f);
                }
                if (var16) {
                    var1.scale(-1.0f, 1.0f, 1.0f);
                }
                var3.cancel();
                return;
            }
        }
    }
}

