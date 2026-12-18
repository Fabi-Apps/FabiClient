/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10034
 *  net.minecraft.class_10042
 *  net.minecraft.class_10186$class_10190
 *  net.minecraft.class_10192
 *  net.minecraft.class_10197
 *  net.minecraft.class_10442
 *  net.minecraft.class_10444
 *  net.minecraft.class_11659
 *  net.minecraft.class_11677
 *  net.minecraft.class_12249
 *  net.minecraft.class_1304
 *  net.minecraft.class_1306
 *  net.minecraft.class_1309
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_3879
 *  net.minecraft.class_4587
 *  net.minecraft.class_4608
 *  net.minecraft.class_5321
 *  net.minecraft.class_5599
 *  net.minecraft.class_5617$class_5618
 *  net.minecraft.class_572
 *  net.minecraft.class_630
 *  net.minecraft.class_7833
 *  net.minecraft.class_811
 *  net.minecraft.class_9334
 *  net.minecraft.class_970
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  software.bernie.geckolib.animatable.GeoAnimatable
 *  software.bernie.geckolib.animatable.GeoItem
 *  software.bernie.geckolib.animatable.client.GeoRenderProvider
 *  software.bernie.geckolib.animation.state.BoneSnapshot
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.cache.model.GeoQuad
 *  software.bernie.geckolib.cache.model.GeoVertex
 *  software.bernie.geckolib.cache.model.cuboid.CuboidGeoBone
 *  software.bernie.geckolib.constant.dataticket.DataTicket
 *  software.bernie.geckolib.renderer.GeoArmorRenderer
 *  software.bernie.geckolib.renderer.GeoArmorRenderer$ArmorSegment
 *  software.bernie.geckolib.renderer.GeoArmorRenderer$RenderData
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 *  software.bernie.geckolib.renderer.base.GeoRenderer
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 *  software.bernie.geckolib.renderer.base.RenderPassInfo$BoneUpdater
 *  software.bernie.geckolib.renderer.layer.GeoRenderLayer
 *  software.bernie.geckolib.service.GeckoLibClient
 *  software.bernie.geckolib.util.RenderStateUtil
 *  software.bernie.geckolib.util.RenderUtil
 */
package net.millida.mod.actions.equipment;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.attachable.AttachableRenderer;
import net.millida.mod.actions.attachable.Attachables;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.MobPose;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.compat.Geo;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.compat.Mc;
import net.millida.mod.actions.equipment.MobEquipment;
import net.millida.mod.actions.render.MobAnimatable;
import net.minecraft.class_10017;
import net.minecraft.class_10034;
import net.minecraft.class_10042;
import net.minecraft.class_10186;
import net.minecraft.class_10192;
import net.minecraft.class_10197;
import net.minecraft.class_10442;
import net.minecraft.class_10444;
import net.minecraft.class_11659;
import net.minecraft.class_11677;
import net.minecraft.class_12249;
import net.minecraft.class_1304;
import net.minecraft.class_1306;
import net.minecraft.class_1309;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_3879;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_5321;
import net.minecraft.class_5599;
import net.minecraft.class_5617;
import net.minecraft.class_572;
import net.minecraft.class_630;
import net.minecraft.class_7833;
import net.minecraft.class_811;
import net.minecraft.class_9334;
import net.minecraft.class_970;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.cache.model.GeoQuad;
import software.bernie.geckolib.cache.model.GeoVertex;
import software.bernie.geckolib.cache.model.cuboid.CuboidGeoBone;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.GeoRenderer;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.service.GeckoLibClient;
import software.bernie.geckolib.util.RenderStateUtil;
import software.bernie.geckolib.util.RenderUtil;

public final class EquipmentLayer<E extends class_1309>
extends GeoRenderLayer<MobAnimatable, E, class_10042> {
    public static final DataTicket<Data> DATA = DataTicket.create((String)"ans_equipment", Data.class);
    private static final class_1304[] ARMOR_SLOTS = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
    private static final float ITEM_Y = 0.1875f;
    private static final float ITEM_Z = -0.1875f;
    private static final Data NONE = new Data(null, null, null, new class_1799[0], false, 0, null);
    private final MobEquipment config;
    private final class_10442 itemModels;
    private final class_10197 equipmentRenderer;
    private final Map<class_1304, List<Segment>> armor;
    private final Map<class_1304, List<Segment>> babyArmor;
    private static final Set<class_1792> GEO_FAILED = ConcurrentHashMap.newKeySet();

    private static float[] firstBox(class_630 part) {
        float[] out = new float[6];
        boolean[] found = new boolean[]{false};
        part.method_35745(new class_4587(), (var2x, var3, var4, cube) -> {
            if (!found[0]) {
                found[0] = true;
                out[0] = Math.min(cube.field_3645, cube.field_3648);
                out[1] = Math.min(cube.field_3644, cube.field_3647);
                out[2] = Math.min(cube.field_3643, cube.field_3646);
                out[3] = Math.max(cube.field_3645, cube.field_3648);
                out[4] = Math.max(cube.field_3644, cube.field_3647);
                out[5] = Math.max(cube.field_3643, cube.field_3646);
            }
        });
        return out;
    }

    public EquipmentLayer(GeoRenderer<MobAnimatable, E, class_10042> renderer, class_5617.class_5618 context, MobEquipment config) {
        super(renderer);
        this.config = config;
        this.itemModels = context.method_65566();
        this.equipmentRenderer = context.method_64072();
        this.armor = config.armor == null ? null : this.segments((class_11677<class_572<class_10034>>)class_11677.method_72961(config.armor, (class_5599)context.method_32170(), class_572::new));
        this.babyArmor = config.babyArmor == null ? null : this.segments((class_11677<class_572<class_10034>>)class_11677.method_72961(config.babyArmor, (class_5599)context.method_32170(), class_572::new));
    }

    public class_10197 equipmentRenderer() {
        return this.equipmentRenderer;
    }

    private Map<class_1304, List<Segment>> segments(class_11677<class_572<class_10034>> set) {
        MobEquipment c = this.config;
        EnumMap<class_1304, List<Segment>> out = new EnumMap<class_1304, List<Segment>>(class_1304.class);
        class_572 head = (class_572)set.comp_4542();
        class_572 chest = (class_572)set.comp_4543();
        class_572 legs = (class_572)set.comp_4544();
        class_572 feet = (class_572)set.comp_4545();
        out.put(class_1304.field_6169, List.of(new Segment(c.headBone, head.field_3398)));
        out.put(class_1304.field_6174, List.of(new Segment(c.bodyBone, chest.field_3391), new Segment(c.rightArmBone, chest.field_3401), new Segment(c.leftArmBone, chest.field_27433)));
        out.put(class_1304.field_6172, List.of(new Segment(c.bodyBone, legs.field_3391), new Segment(c.rightLegBone, legs.field_3392), new Segment(c.leftLegBone, legs.field_3397)));
        out.put(class_1304.field_6166, List.of(new Segment(c.rightLegBone, feet.field_3392), new Segment(c.leftLegBone, feet.field_3397)));
        return out;
    }

    public void addRenderData(MobAnimatable animatable, E entity, class_10042 renderState, float partialTick) {
        if (entity != null) {
            boolean any;
            EnumSet<class_1304> attached = this.attachables(entity, renderState, partialTick);
            boolean leftHanded = !this.config.mainHandRight && entity.method_6068() == class_1306.field_6182;
            class_1799 main = attached.contains(class_1304.field_6173) ? class_1799.field_8037 : entity.method_6047();
            class_1799 off = attached.contains(class_1304.field_6171) ? class_1799.field_8037 : entity.method_6079();
            class_10444 right = this.item((class_1309)entity, leftHanded ? off : main, class_811.field_4320);
            class_10444 left = this.item((class_1309)entity, leftHanded ? main : off, class_811.field_4323);
            class_1799[] worn = new class_1799[ARMOR_SLOTS.length];
            GeoArmor[] geo = null;
            class_10444 head = null;
            boolean bl = any = right != null || left != null;
            if (this.armor != null || this.config.headItems) {
                for (int i = 0; i < ARMOR_SLOTS.length; ++i) {
                    class_1799 s = attached.contains(ARMOR_SLOTS[i]) ? class_1799.field_8037 : entity.method_6118(ARMOR_SLOTS[i]);
                    worn[i] = class_1799.field_8037;
                    if (s.method_7960()) continue;
                    if (class_970.method_64081((class_1799)s, (class_1304)ARMOR_SLOTS[i])) {
                        if (this.armor == null) continue;
                        GeoArmor g = EquipmentLayer.geoArmor(entity, s, ARMOR_SLOTS[i], renderState, partialTick);
                        if (g != null) {
                            if (geo == null) {
                                geo = new GeoArmor[ARMOR_SLOTS.length];
                            }
                            geo[i] = g;
                        } else {
                            worn[i] = s;
                        }
                        any = true;
                        continue;
                    }
                    if (ARMOR_SLOTS[i] != class_1304.field_6169 || !this.config.headItems) continue;
                    head = this.item((class_1309)entity, s, class_811.field_4316);
                    any |= head != null;
                }
            }
            if (any) {
                renderState.addGeckolibData(DATA, (Object)new Data(right, left, head, worn, entity.method_6109(), renderState.field_61821, geo));
            } else if (renderState.hasGeckolibData(DATA)) {
                renderState.addGeckolibData(DATA, (Object)NONE);
            }
        }
    }

    private static GeoArmor geoArmor(class_1309 entity, class_1799 stack, class_1304 slot, class_10042 base, float partialTick) {
        GeoRenderProvider provider = GeoRenderProvider.of((class_1799)stack);
        if (provider != GeoRenderProvider.DEFAULT && !GEO_FAILED.contains(stack.method_7909())) {
            try {
                GeoArmorRenderer renderer = provider.getGeoArmorRenderer(stack, slot);
                if (renderer == null) {
                    return null;
                }
                class_10034 state = RenderStateUtil.makeMinimalArmorRenderingClone((class_10034)new class_10034(), (class_10017)base);
                class_572 baseModel = (class_572)((class_11677)GeckoLibClient.HUMANOID_ARMOR_MODEL.get()).method_72959(slot);
                renderer.fillRenderState((GeoAnimatable)((GeoItem)stack.method_7909()), (Object)new GeoArmorRenderer.RenderData(stack, slot, entity, baseModel), (GeoRenderState)state, partialTick);
                return new GeoArmor(renderer, state);
            }
            catch (RuntimeException var9) {
                if (GEO_FAILED.add(stack.method_7909())) {
                    ActionsCommon.LOGGER.error("[ans] GeckoLib armour of {} failed; drawing the equipment model", (Object)stack, (Object)var9);
                }
                return null;
            }
        }
        return null;
    }

    private EnumSet<class_1304> attachables(E entity, class_10042 renderState, float partialTick) {
        EnumSet<class_1304> covered = EnumSet.noneOf(class_1304.class);
        FrameResult holder = (FrameResult)renderState.getGeckolibData(FrameResult.TICKET);
        ArrayList<Attachables.Frame> frames = new ArrayList<Attachables.Frame>();
        if (holder != null && Attachables.ENABLED) {
            for (class_1304 slot : Attachables.slots(entity)) {
                Attachables.Frame f;
                class_1799 stack = entity.method_6118(slot);
                if (stack.method_7960()) continue;
                try {
                    f = Attachables.tick(entity, slot, stack, partialTick, (GeoRenderState)renderState, false);
                }
                catch (RuntimeException var14) {
                    ActionsCommon.LOGGER.error("[ans] attachable of {} in {} failed; Java's model is drawn", new Object[]{stack, slot, var14});
                    f = null;
                }
                if (f == null) continue;
                AttachableRenderer.resolveRelative(f, holder);
                Attachables.debugAnchors(entity, f, holder);
                frames.add(f);
                covered.add(slot);
            }
        }
        if (!frames.isEmpty() || renderState.hasGeckolibData(Attachables.FrameList.TICKET)) {
            renderState.addGeckolibData(Attachables.FrameList.TICKET, (Object)new Attachables.FrameList(List.copyOf(frames)));
        }
        return covered;
    }

    private class_10444 item(class_1309 entity, class_1799 stack, class_811 context) {
        if (stack.method_7960()) {
            return null;
        }
        class_10444 state = new class_10444();
        this.itemModels.method_65597(state, stack, context, entity);
        return state.method_65606() ? null : state;
    }

    public void submitRenderTask(RenderPassInfo<class_10042> info, class_11659 collector) {
        Data data = (Data)info.getGeckolibData(DATA);
        FrameResult frame = (FrameResult)info.getGeckolibData(FrameResult.TICKET);
        Attachables.FrameList attached = (Attachables.FrameList)info.getGeckolibData(Attachables.FrameList.TICKET);
        if (attached != null && frame != null && !attached.frames().isEmpty()) {
            class_4587 aps = info.poseStack();
            aps.method_22903();
            aps.method_23760().method_66521(info.getModelRenderMatrixPose());
            AttachableRenderer.submit(this.getGeoModel(), info, collector, frame, attached.frames());
            aps.method_22909();
        }
        if (data != null && frame != null) {
            GeoBone bone;
            Map<class_1304, List<Segment>> segments;
            float eq;
            int light = info.packedLight();
            class_4587 ps = info.poseStack();
            float f = eq = data.baby && frame.scaleY() > 0.0f ? 1.0f / frame.scaleY() : 1.0f;
            if (data.right != null) {
                this.heldItem(info, collector, frame, this.config.rightItemBone, data.right, light, data.outline, eq);
            }
            if (data.left != null) {
                this.heldItem(info, collector, frame, this.config.leftItemBone, data.left, light, data.outline, eq);
            }
            Map<class_1304, List<Segment>> map = segments = data.baby && this.babyArmor != null ? this.babyArmor : this.armor;
            if (segments != null) {
                class_10186.class_10190 babyType = data.baby && this.babyArmor != null ? Mc.babyArmor() : null;
                for (int i = 0; i < data.armor.length; ++i) {
                    Optional asset;
                    class_1799 stack = data.armor[i];
                    if (stack == null || stack.method_7960()) continue;
                    class_10192 equippable = (class_10192)stack.method_58694(class_9334.field_54196);
                    Optional optional = asset = equippable == null ? Optional.empty() : equippable.comp_3176();
                    if (asset.isEmpty()) continue;
                    class_1304 slot = ARMOR_SLOTS[i];
                    class_10186.class_10190 type = babyType != null ? babyType : (slot == class_1304.field_6172 ? class_10186.class_10190.field_54126 : class_10186.class_10190.field_54125);
                    for (Segment seg : segments.get(slot)) {
                        GeoBone bone2 = this.bone(frame, seg.bone);
                        if (bone2 == null) continue;
                        ps.method_22903();
                        ps.method_23760().method_66521(info.getModelRenderMatrixPose());
                        EquipmentLayer.toBone(ps, bone2, frame.pose());
                        ps.method_22905(-1.0f, -1.0f, 1.0f);
                        if (data.baby) {
                            EquipmentLayer.fit(ps, bone2, seg.box);
                        }
                        this.equipmentRenderer.method_64077(type, (class_5321)asset.get(), (class_3879)seg.model, (Object)((class_10042)info.renderState()), stack, ps, collector, light, data.outline);
                        ps.method_22909();
                    }
                }
                if (data.geo != null) {
                    for (int ix = 0; ix < data.geo.length; ++ix) {
                        if (data.geo[ix] == null) continue;
                        this.geoArmor(info, collector, frame, data.geo[ix], ARMOR_SLOTS[ix], segments.get(ARMOR_SLOTS[ix]), data, light);
                    }
                }
            }
            if (data.head != null && (bone = this.bone(frame, this.config.headBone)) != null) {
                ps.method_22903();
                ps.method_23760().method_66521(info.getModelRenderMatrixPose());
                EquipmentLayer.toBone(ps, bone, frame.pose());
                ps.method_22905(-eq, -eq, eq);
                ps.method_46416(0.0f, -0.25f, 0.0f);
                Gfx.rotate(ps, (Quaternionfc)class_7833.field_40716.rotationDegrees(180.0f));
                ps.method_22905(0.625f, -0.625f, -0.625f);
                data.head.method_65604(ps, collector, light, class_4608.field_21444, data.outline);
                ps.method_22909();
            }
        }
    }

    private void geoArmor(RenderPassInfo<class_10042> info, class_11659 collector, FrameResult frame, GeoArmor g, class_1304 slot, List<Segment> vanillaSegments, Data data, int light) {
        GeoArmorRenderer<?, ?> renderer = g.renderer();
        class_10034 state = g.state();
        state.field_61820 = light;
        state.field_61821 = data.outline;
        List parts = renderer.getSegmentsForSlot(state, slot);
        for (GeoArmorRenderer.ArmorSegment part : parts) {
            String boneName;
            GeoBone bone;
            if ((bone = this.bone(frame, boneName = (switch (part) {
                case GeoArmorRenderer.ArmorSegment.HEAD -> this.config.headBone;
                case GeoArmorRenderer.ArmorSegment.CHEST -> this.config.bodyBone;
                case GeoArmorRenderer.ArmorSegment.LEFT_ARM -> this.config.leftArmBone;
                case GeoArmorRenderer.ArmorSegment.RIGHT_ARM -> this.config.rightArmBone;
                case GeoArmorRenderer.ArmorSegment.LEFT_LEG, GeoArmorRenderer.ArmorSegment.LEFT_FOOT -> this.config.leftLegBone;
                case GeoArmorRenderer.ArmorSegment.RIGHT_LEG, GeoArmorRenderer.ArmorSegment.RIGHT_FOOT -> this.config.rightLegBone;
                default -> throw new MatchException(null, null);
            }))) == null) continue;
            class_4587 ps = info.poseStack();
            ps.method_22903();
            ps.method_23760().method_66521(info.getModelRenderMatrixPose());
            EquipmentLayer.toBone(ps, bone, frame.pose());
            ps.method_22905(-1.0f, -1.0f, 1.0f);
            if (data.baby && vanillaSegments != null) {
                for (Segment seg : vanillaSegments) {
                    if (!seg.bone.equals(boneName)) continue;
                    EquipmentLayer.fit(ps, bone, seg.box);
                    break;
                }
            }
            RenderPassInfo.BoneUpdater place = (pass, snapshots) -> {
                for (GeoArmorRenderer.ArmorSegment p : parts) {
                    snapshots.get(renderer.getBoneNameForSegment(state, p)).ifPresent(s -> {
                        if (p != part) {
                            s.skipRender(true).skipChildrenRender(true);
                        } else {
                            Vector3f t = (Vector3f)p.modelPartMatcher.apply(new Vector3f());
                            s.setRotX(0.0f).setRotY(0.0f).setRotZ(0.0f).setTranslateX(t.x).setTranslateY(t.y).setTranslateZ(t.z);
                        }
                    });
                }
            };
            Mc.renderPass(renderer, state, ps, collector, info.cameraState(), place);
            ps.method_22909();
        }
    }

    private void heldItem(RenderPassInfo<class_10042> info, class_11659 collector, FrameResult frame, String boneName, class_10444 item, int light, int outline, float eq) {
        GeoBone bone = this.bone(frame, boneName);
        if (bone != null) {
            class_4587 ps = info.poseStack();
            ps.method_22903();
            ps.method_23760().method_66521(info.getModelRenderMatrixPose());
            EquipmentLayer.toBone(ps, bone, frame.pose());
            if (eq != 1.0f) {
                ps.method_22905(eq, eq, eq);
            }
            Gfx.rotate(ps, (Quaternionfc)class_7833.field_40714.rotationDegrees(-90.0f));
            ps.method_46416(0.0f, 0.1875f, -0.1875f);
            if (this.config.itemScale != 1.0f) {
                ps.method_22905(this.config.itemScale, this.config.itemScale, this.config.itemScale);
            }
            item.method_65604(ps, collector, light, class_4608.field_21444, outline);
            ps.method_22909();
        }
    }

    private static void fit(class_4587 ps, GeoBone bone, float[] box) {
        if (bone instanceof CuboidGeoBone) {
            CuboidGeoBone c = (CuboidGeoBone)bone;
            if (c.cubes.length != 0) {
                float[] b = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -3.4028235E38f, -3.4028235E38f, -3.4028235E38f};
                for (GeoQuad q : c.cubes[0].quads()) {
                    for (GeoVertex v : q.vertices()) {
                        float x = -(v.posX() * 16.0f - bone.pivotX());
                        float y = -(v.posY() * 16.0f - bone.pivotY());
                        float z = v.posZ() * 16.0f - bone.pivotZ();
                        b[0] = Math.min(b[0], x);
                        b[1] = Math.min(b[1], y);
                        b[2] = Math.min(b[2], z);
                        b[3] = Math.max(b[3], x);
                        b[4] = Math.max(b[4], y);
                        b[5] = Math.max(b[5], z);
                    }
                }
                float sx = (b[3] - b[0]) / (box[3] - box[0]);
                float sy = (b[4] - b[1]) / (box[4] - box[1]);
                float sz = (b[5] - b[2]) / (box[5] - box[2]);
                if (sx > 0.0f && sy > 0.0f && sz > 0.0f && Float.isFinite(sx + sy + sz)) {
                    ps.method_46416((b[0] + b[3]) / 32.0f, (b[1] + b[4]) / 32.0f, (b[2] + b[5]) / 32.0f);
                    ps.method_22905(sx, sy, sz);
                    ps.method_46416(-(box[0] + box[3]) / 32.0f, -(box[1] + box[4]) / 32.0f, -(box[2] + box[5]) / 32.0f);
                }
            }
        }
    }

    private GeoBone bone(FrameResult frame, String name) {
        for (RenderLayer layer : frame.layers()) {
            Optional bone;
            BakedGeoModel model = this.getGeoModel().getBakedModel(layer.model());
            if (Geo.missing(model) || !(bone = model.getBone(name)).isPresent()) continue;
            return (GeoBone)bone.get();
        }
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void toBone(class_4587 ps, GeoBone bone, MobPose pose) {
        ArrayList<BoneSnapshot> applied = new ArrayList<BoneSnapshot>();
        try {
            for (GeoBone b = bone; b != null; b = b.parent()) {
                BoneSnapshot s = BoneSnapshot.create((GeoBone)b);
                float[] v = pose.get(b.name());
                if (v != null) {
                    s.setRotation(EquipmentLayer.finite(v[0], 0.0f), EquipmentLayer.finite(v[1], 0.0f), EquipmentLayer.finite(v[2], 0.0f));
                    s.setTranslation(EquipmentLayer.finite(v[3], 0.0f), EquipmentLayer.finite(v[4], 0.0f), EquipmentLayer.finite(v[5], 0.0f));
                    s.setScale(EquipmentLayer.finite(v[6], 1.0f), EquipmentLayer.finite(v[7], 1.0f), EquipmentLayer.finite(v[8], 1.0f));
                }
                s.apply();
                applied.add(s);
            }
            RenderUtil.transformToBone((class_4587)ps, (GeoBone)bone);
        }
        finally {
            for (BoneSnapshot s : applied) {
                s.cleanup();
            }
        }
    }

    private static float finite(float f, float fallback) {
        return Float.isFinite(f) ? f : fallback;
    }

    private record Segment(String bone, PartModel model, float[] box) {
        Segment(String bone, class_630 part) {
            this(bone, new PartModel(part), EquipmentLayer.firstBox(part));
        }
    }

    public record GeoArmor(GeoArmorRenderer<?, ?> renderer, class_10034 state) {
    }

    public record Data(class_10444 right, class_10444 left, class_10444 head, class_1799[] armor, boolean baby, int outline, GeoArmor[] geo) {
    }

    private static final class PartModel
    extends class_3879<Object> {
        PartModel(class_630 part) {
            super(part, class_12249::method_75966);
        }

        public void method_2819(Object state) {
            this.method_63514();
            this.field_54014.field_3655 = 0.0f;
            this.field_54014.field_3656 = 0.0f;
            this.field_54014.field_3657 = 0.0f;
            this.field_54014.field_3674 = 0.0f;
            this.field_54014.field_3675 = 0.0f;
            this.field_54014.field_3654 = 0.0f;
            this.field_54014.field_3665 = true;
        }
    }
}

