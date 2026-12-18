/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10472
 *  net.minecraft.class_10473$class_10474
 *  net.minecraft.class_10483
 *  net.minecraft.class_10483$class_10547
 *  net.minecraft.class_11566
 *  net.minecraft.class_12116
 *  net.minecraft.class_1297
 *  net.minecraft.class_1303
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1316
 *  net.minecraft.class_1528
 *  net.minecraft.class_1657
 *  net.minecraft.class_1669
 *  net.minecraft.class_1764
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1937
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 *  net.minecraft.class_7689
 *  net.minecraft.class_7923
 *  net.minecraft.class_8836
 *  net.minecraft.class_906
 *  net.minecraft.class_9278
 *  net.minecraft.class_9282
 *  net.minecraft.class_9334
 */
package net.millida.mod.actions.molang;

import java.util.EnumMap;
import java.util.Map;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangQueries;
import net.millida.mod.actions.molang.MolangStruct;
import net.minecraft.class_10472;
import net.minecraft.class_10473;
import net.minecraft.class_10483;
import net.minecraft.class_11566;
import net.minecraft.class_12116;
import net.minecraft.class_1297;
import net.minecraft.class_1303;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1316;
import net.minecraft.class_1528;
import net.minecraft.class_1657;
import net.minecraft.class_1669;
import net.minecraft.class_1764;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_7689;
import net.minecraft.class_7923;
import net.minecraft.class_8836;
import net.minecraft.class_906;
import net.minecraft.class_9278;
import net.minecraft.class_9282;
import net.minecraft.class_9334;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class EngineQueries {
    private EngineQueries() {
    }

    public static void install() {
        EngineQueries.bones();
        EngineQueries.items();
        EngineQueries.vehicles();
        EngineQueries.objects();
    }

    private static void bones() {
        MolangQueries.registerString("bone_orientation_trs", a -> new MolangQueries.Bound(){

            @Override
            public double eval(MolangContext c) {
                return 0.0;
            }

            @Override
            public Object value(MolangContext c) {
                double[] dArray;
                double[] v;
                Object object;
                if (a.length > 0 && (object = c.owner) instanceof MolangContext.BoneSource) {
                    MolangContext.BoneSource src = (MolangContext.BoneSource)object;
                    v = src.boneOrientationTrs(MolangQueries.string(a[0], c));
                } else {
                    v = null;
                }
                if (v != null) {
                    dArray = v;
                } else {
                    double[] dArray2 = new double[9];
                    dArray2[0] = 0.0;
                    dArray2[1] = 0.0;
                    dArray2[2] = 0.0;
                    dArray2[3] = 0.0;
                    dArray2[4] = 0.0;
                    dArray2[5] = 0.0;
                    dArray2[6] = 1.0;
                    dArray2[7] = 1.0;
                    dArray = dArray2;
                    dArray2[8] = 1.0;
                }
                return MolangStruct.trs(dArray);
            }
        });
        MolangQueries.registerString("bone_origin", a -> new MolangQueries.Bound(){

            @Override
            public double eval(MolangContext c) {
                return 0.0;
            }

            @Override
            public Object value(MolangContext c) {
                double[] v;
                Object object;
                if (a.length > 0 && (object = c.owner) instanceof MolangContext.BoneSource) {
                    MolangContext.BoneSource src = (MolangContext.BoneSource)object;
                    v = src.boneOrigin(MolangQueries.string(a[0], c));
                } else {
                    v = null;
                }
                if (v == null) {
                    v = new double[3];
                }
                return new MolangStruct().put("x", v[0]).put("y", v[1]).put("z", v[2]);
            }
        });
    }

    private static class_1799 mainHand(MolangContext c) {
        return c.entity == null ? class_1799.field_8037 : c.entity.method_6047();
    }

    private static void items() {
        MolangQueries.simple("item_is_charged", c -> {
            class_1799 s = EngineQueries.mainHand(c);
            return s.method_31574(class_1802.field_8399) && class_1764.method_7781((class_1799)s) ? 1.0 : 0.0;
        });
        MolangQueries.simple("get_animation_frame", c -> {
            class_1799 s;
            class_1309 e = c.entity;
            if (e == null) {
                return 0.0;
            }
            class_1799 class_17992 = s = c.attachable != null ? e.method_6118(EngineQueries.attachableSlot(c.attachable.itemSlot())) : e.method_6047();
            if (s.method_31574(class_1802.field_8557) || s.method_31574(class_1802.field_8251) || s.method_31574(class_1802.field_38747)) {
                return ItemFrames.frame(s, e);
            }
            if (s.method_31574(class_1802.field_8378)) {
                return EngineQueries.fishingRodCast(s, e) ? 1.0 : 0.0;
            }
            if (!s.method_31574(class_1802.field_8399)) {
                return 0.0;
            }
            if (!class_1764.method_7781((class_1799)s)) {
                if (e.method_6115() && e.method_6030() == s) {
                    float pull = e.method_75120(c.partialTick) / (float)Math.max(1, class_1764.method_7775((class_1799)s, (class_1309)e));
                    return pull < 0.58f ? 1.0 : (pull < 1.0f ? 2.0 : 3.0);
                }
                return 0.0;
            }
            class_9278 p = (class_9278)s.method_58694(class_9334.field_49649);
            return p != null && p.method_57438(class_1802.field_8639) ? 5.0 : 4.0;
        });
        MolangQueries.register("armor_texture_slot", a -> c -> c.entity != null && a.length != 0 ? (double)EngineQueries.armorTextureIndex(c.entity.method_6118(EngineQueries.armorSlot((int)a[0].eval(c)))) : 0.0);
        MolangQueries.register("armor_color_slot", a -> c -> {
            if (c.entity != null && a.length >= 2) {
                class_1799 s = c.entity.method_6118(EngineQueries.armorSlot((int)a[0].eval(c)));
                int argb = s.method_7960() ? -1 : class_9282.method_57470((class_1799)s, (int)(EngineQueries.dyeable(s) ? -6265536 : -1));
                int ch = (int)a[1].eval(c);
                int v = ch == 0 ? argb >> 16 & 0xFF : (ch == 1 ? argb >> 8 & 0xFF : (ch == 2 ? argb & 0xFF : 255));
                return (double)v / 255.0;
            }
            return 0.0;
        });
    }

    private static class_1304 attachableSlot(String slot) {
        return switch (slot) {
            case "off_hand" -> class_1304.field_6171;
            case "head" -> class_1304.field_6169;
            case "chest", "torso" -> class_1304.field_6174;
            case "legs" -> class_1304.field_6172;
            case "feet" -> class_1304.field_6166;
            default -> class_1304.field_6173;
        };
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private static boolean fishingRodCast(class_1799 s, class_1309 e) {
        if (!(e instanceof class_1657)) return false;
        class_1657 p = (class_1657)e;
        if (p.field_7513 == null) return false;
        if (e.method_61420(class_906.method_65567((class_1657)p)) != s) return false;
        return true;
    }

    public static class_1304 armorSlot(int n) {
        return switch (n) {
            case 0 -> class_1304.field_6169;
            case 1 -> class_1304.field_6174;
            case 2 -> class_1304.field_6172;
            case 3 -> class_1304.field_6166;
            default -> class_1304.field_48824;
        };
    }

    private static boolean dyeable(class_1799 s) {
        return class_7923.field_41178.method_10221((class_1792)((Object)s.method_7909())).method_12832().startsWith("leather_");
    }

    public static int armorTextureIndex(class_1799 s) {
        if (s.method_7960()) {
            return 0;
        }
        String path = class_7923.field_41178.method_10221((class_1792)((Object)s.method_7909())).method_12832();
        if (path.endsWith("nautilus_armor")) {
            if (path.startsWith("copper")) {
                return 1;
            }
            if (path.startsWith("iron")) {
                return 2;
            }
            if (path.startsWith("golden")) {
                return 3;
            }
            if (path.startsWith("diamond")) {
                return 4;
            }
            return path.startsWith("netherite") ? 5 : 0;
        }
        if (path.startsWith("leather")) {
            return 1;
        }
        if (path.startsWith("iron") || path.startsWith("chainmail")) {
            return 2;
        }
        if (path.startsWith("golden")) {
            return 3;
        }
        if (path.startsWith("diamond")) {
            return 4;
        }
        if (path.startsWith("copper")) {
            return 5;
        }
        return path.startsWith("netherite") ? 6 : 0;
    }

    private static void vehicles() {
        MolangQueries.actor("structural_integrity", e -> {
            double d;
            if (e instanceof class_8836) {
                class_8836 v = (class_8836)e;
                d = 40.0f - v.method_54294();
            } else {
                d = 0.0;
            }
            return d;
        });
        MolangQueries.flag("has_dash_cooldown", e -> {
            class_12116 n;
            class_7689 camel;
            class_1316 j;
            return e instanceof class_1316 && (j = (class_1316)e).method_45327() > 0 || e instanceof class_7689 && (camel = (class_7689)e).method_45361() || e instanceof class_12116 && (n = (class_12116)e).method_75158();
        });
        MolangQueries.flag("is_shield_powered", e -> {
            class_1528 w;
            return e instanceof class_1528 && (w = (class_1528)e).method_6872();
        });
    }

    private static void objects() {
        MolangQueries.actor("texture_frame_index", e -> {
            double d;
            if (e instanceof class_1303) {
                class_1303 orb = (class_1303)e;
                d = orb.method_5920();
            } else {
                d = 0.0;
            }
            return d;
        });
        MolangQueries.simple("life_span", c -> {
            class_1297 patt0$temp = c.actor;
            if (patt0$temp instanceof class_1669) {
                class_1669 fangs = (class_1669)patt0$temp;
                float p = fangs.method_7472(c.partialTick);
                return p <= 0.0f ? 0.0 : (double)(20.0f * (1.0f - p) + 2.0f + ((float)c.actor.field_6012 + c.partialTick));
            }
            return 0.0;
        });
    }

    private static final class ItemFrames {
        private static class_10483 daytime;
        private static class_10483 random;
        private static final Map<class_10473.class_10474, class_10472> COMPASS;

        private ItemFrames() {
        }

        static int frame(class_1799 s, class_1309 e) {
            class_638 level = class_310.method_1551().field_1687;
            if (level == null) {
                return 0;
            }
            try {
                if (s.method_31574(class_1802.field_8557)) {
                    boolean overworld;
                    boolean bl = overworld = level.method_27983() == class_1937.field_25179;
                    if (daytime == null) {
                        daytime = new class_10483(true, class_10483.class_10547.field_55558);
                    }
                    if (random == null) {
                        random = new class_10483(true, class_10483.class_10547.field_55557);
                    }
                    float v = (overworld ? daytime : random).method_65644(s, level, (class_11566)e, e.method_5628());
                    return Math.floorMod(Math.round(v * 64.0f), 64);
                }
                class_10473.class_10474 target = s.method_31574(class_1802.field_38747) ? class_10473.class_10474.field_55392 : (s.method_57826(class_9334.field_49614) ? class_10473.class_10474.field_55390 : class_10473.class_10474.field_55391);
                float v = COMPASS.computeIfAbsent(target, t -> new class_10472(true, t)).method_65644(s, level, (class_11566)e, e.method_5628());
                return Math.floorMod(Math.round(v * 32.0f), 32);
            }
            catch (RuntimeException var5) {
                return 0;
            }
        }

        static {
            COMPASS = new EnumMap<class_10473.class_10474, class_10472>(class_10473.class_10474.class);
        }
    }
}

