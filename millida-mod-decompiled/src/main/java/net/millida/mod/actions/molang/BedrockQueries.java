/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1308
 *  net.minecraft.class_1309
 *  net.minecraft.class_1321
 *  net.minecraft.class_1429
 *  net.minecraft.class_1472
 *  net.minecraft.class_1492
 *  net.minecraft.class_1496
 *  net.minecraft.class_1657
 *  net.minecraft.class_1959
 *  net.minecraft.class_2338
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3486
 *  net.minecraft.class_3532
 *  net.minecraft.class_4050
 *  net.minecraft.class_4184
 *  net.minecraft.class_5321
 *  net.minecraft.class_5354
 *  net.minecraft.class_6880
 *  net.minecraft.class_6908
 *  net.minecraft.class_7923
 *  net.minecraft.class_7924
 *  net.minecraft.class_8836
 *  net.minecraft.class_9817
 *  software.bernie.geckolib.util.ClientUtil
 */
package net.millida.mod.actions.molang;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.millida.mod.actions.bedrock.BedrockRules;
import net.millida.mod.actions.bedrock.BedrockWalk;
import net.millida.mod.actions.compat.Client;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.compat.Mc;
import net.millida.mod.actions.equipment.EquipmentQueries;
import net.millida.mod.actions.mixin.client.EntityAccessor;
import net.millida.mod.actions.mob.player.ExpressionSkins;
import net.millida.mod.actions.molang.BedrockProperties;
import net.millida.mod.actions.molang.BlockTagQueries;
import net.millida.mod.actions.molang.EngineQueries;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangQueries;
import net.millida.mod.actions.molang.Node;
import net.millida.mod.actions.molang.Nodes;
import net.millida.mod.actions.molang.PackSettings;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1321;
import net.minecraft.class_1429;
import net.minecraft.class_1472;
import net.minecraft.class_1492;
import net.minecraft.class_1496;
import net.minecraft.class_1657;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3486;
import net.minecraft.class_3532;
import net.minecraft.class_4050;
import net.minecraft.class_4184;
import net.minecraft.class_5321;
import net.minecraft.class_5354;
import net.minecraft.class_6880;
import net.minecraft.class_6908;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_8836;
import net.minecraft.class_9817;
import software.bernie.geckolib.util.ClientUtil;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class BedrockQueries {
    public static String graphicsMode = "fancy";
    private static final boolean BEDROCK_IN_WATER = !"false".equalsIgnoreCase(System.getProperty("ans.bedrockInWater", "true"));
    private static final boolean CAMERA_FROM_POSITION = !"false".equalsIgnoreCase(System.getProperty("ans.cameraFromPosition", "true"));
    private static final boolean FP_TARGET_YAW_JAVA = "java".equalsIgnoreCase(System.getProperty("ans.fpTargetYaw"));
    private static final Map<String, String> BIOMES = new HashMap<String, String>();
    private static final Map<String, Predicate<class_6880<class_1959>>> BIOME_TAGS = new HashMap<String, Predicate<class_6880<class_1959>>>();

    private BedrockQueries() {
    }

    public static void install() {
        BedrockQueries.time();
        BedrockQueries.controller();
        BedrockQueries.movement();
        BedrockQueries.rotation();
        BedrockQueries.state();
        BedrockQueries.life();
        BedrockQueries.names();
        BedrockQueries.world();
        BedrockQueries.items();
        BedrockQueries.context();
        BedrockQueries.helpers();
        EngineQueries.install();
    }

    private static double lifeTime(MolangContext c) {
        return c.actor == null ? 0.0 : (double)((float)c.actor.field_6012 + c.partialTick) / 20.0;
    }

    public static double bedrockPositionOffset(class_1297 e) {
        return e instanceof class_1657 ? 1.62 : 0.0;
    }

    private static class_243 cameraOrigin(class_1297 e, float partialTick, boolean rotation) {
        class_243 p = e.method_30950(partialTick);
        if (CAMERA_FROM_POSITION) {
            return p.method_1031(0.0, BedrockQueries.bedrockPositionOffset(e), 0.0);
        }
        return rotation ? p.method_1031(0.0, (double)e.method_5751(), 0.0) : p;
    }

    private static double axis(class_243 v, double axis) {
        int a = (int)axis;
        return a == 0 ? v.field_1352 : (a == 1 ? v.field_1351 : v.field_1350);
    }

    private static double arg(Node[] a, int i, MolangContext c) {
        return i < a.length ? a[i].eval(c) : 0.0;
    }

    private static class_243 cameraPos() {
        class_4184 camera = Client.camera(class_310.method_1551());
        return camera.method_71156();
    }

    private static double horizontalSpeed(class_1297 e) {
        double dx = e.method_23317() - e.field_6014;
        double dz = e.method_23321() - e.field_5969;
        return Math.sqrt(dx * dx + dz * dz);
    }

    private static double bodyYaw(class_1309 e, float pt) {
        return class_3532.method_17821((float)pt, (float)e.field_6220, (float)e.field_6283);
    }

    private static double headYawRelative(class_1309 e, float pt) {
        return class_3532.method_15393((float)(class_3532.method_17821((float)pt, (float)e.field_6259, (float)e.field_6241) - class_3532.method_17821((float)pt, (float)e.field_6220, (float)e.field_6283)));
    }

    private static boolean firstPersonHeadFrame(MolangContext c) {
        return !FP_TARGET_YAW_JAVA && (c.firstPerson || c.attachable != null && c.attachable.firstPerson()) && !c.entity.method_5765();
    }

    private static void time() {
        MolangQueries.simple("anim_time", c -> c.animTime);
        MolangQueries.simple("delta_time", c -> c.deltaTime);
        MolangQueries.simple("life_time", BedrockQueries::lifeTime);
        MolangQueries.simple("frame_alpha", c -> c.partialTick);
        MolangQueries.simple("time_stamp", c -> c.actor == null ? 0.0 : (double)c.actor.method_73183().method_75260());
        MolangQueries.simple("day", c -> c.actor == null ? 0.0 : (double)c.actor.method_73183().method_75260() / 24000.0);
        MolangQueries.simple("time_of_day", c -> c.actor == null ? 0.0 : ((double)(Mc.dayTime(c.actor.method_73183()) % 24000L) / 24000.0 + 0.25) % 1.0);
        MolangQueries.simple("moon_phase", var0 -> ClientUtil.getClientMoonPhase().method_75261());
    }

    private static void controller() {
        MolangQueries.simple("state_time", c -> c.controller == null ? 0.0 : c.controller.stateTime());
        MolangQueries.simple("any_animation_finished", c -> c.controller != null && c.controller.anyAnimationFinished() ? 1.0 : 0.0);
        MolangQueries.simple("all_animations_finished", c -> c.controller != null && c.controller.allAnimationsFinished() ? 1.0 : 0.0);
    }

    private static void movement() {
        MolangQueries.simple("modified_move_speed", c -> c.entity == null ? 0.0 : (double)BedrockWalk.of(c.entity).method_48570(c.partialTick));
        MolangQueries.simple("modified_distance_moved", c -> c.entity == null ? 0.0 : (double)BedrockWalk.of(c.entity).method_48572(c.partialTick));
        MolangQueries.simple("walk_distance", c -> c.entity == null ? 0.0 : (double)BedrockWalk.of(c.entity).method_48572(c.partialTick));
        MolangQueries.actor("ground_speed", e -> BedrockQueries.horizontalSpeed(e) * 20.0);
        MolangQueries.actor("vertical_speed", e -> (e.method_23318() - e.field_6036) * 20.0);
        MolangQueries.actor("yaw_speed", e -> class_3532.method_15393((float)(e.method_36454() - e.field_5982)));
        MolangQueries.actorFlag("is_moving", e -> BedrockQueries.horizontalSpeed(e) > 0.0025 || Math.abs(e.method_23318() - e.field_6036) > 0.0025);
        MolangQueries.actorFlag("is_on_ground", class_1297::method_24828);
        MolangQueries.actorFlag("is_in_water", e -> e.method_5799() && (!BEDROCK_IN_WATER || e.method_5861(class_3486.field_15517) >= 0.4));
        MolangQueries.actorFlag("is_in_water_or_rain", class_1297::method_5721);
        MolangQueries.actorFlag("is_in_contact_with_water", class_1297::method_5721);
        MolangQueries.actorFlag("is_in_lava", class_1297::method_5771);
        MolangQueries.flag("is_swimming", e -> e.method_5681() || e.method_20232());
        MolangQueries.flag("is_sneaking", class_1297::method_18276);
        MolangQueries.flag("is_sprinting", class_1297::method_5624);
        MolangQueries.actorFlag("is_riding", class_1297::method_5765);
        MolangQueries.actorFlag("has_rider", class_1297::method_5782);
        MolangQueries.actorFlag("has_player_rider", e -> e.method_5703(p -> p instanceof class_1657));
        MolangQueries.flag("is_gliding", class_1309::method_6128);
        MolangQueries.flag("is_wall_climbing", class_1309::method_6101);
        MolangQueries.flag("is_jumping", e -> !e.method_24828() && e.method_23318() - e.field_6036 > 0.01 && !e.method_5799());
        MolangQueries.flag("is_crawling", e -> e.method_18376() == class_4050.field_18079 && !e.method_5799());
        MolangQueries.register("position", a -> c -> c.actor == null ? 0.0 : BedrockQueries.axis(c.actor.method_30950(c.partialTick).method_1031(0.0, BedrockQueries.bedrockPositionOffset(c.actor), 0.0), BedrockQueries.arg(a, 0, c)));
        MolangQueries.register("position_delta", a -> c -> c.actor == null ? 0.0 : BedrockQueries.axis(new class_243(c.actor.method_23317() - c.actor.field_6014, c.actor.method_23318() - c.actor.field_6036, c.actor.method_23321() - c.actor.field_5969), BedrockQueries.arg(a, 0, c)));
        MolangQueries.register("movement_direction", a -> c -> {
            if (c.actor == null) {
                return 0.0;
            }
            class_243 d = new class_243(c.actor.method_23317() - c.actor.field_6014, c.actor.method_23318() - c.actor.field_6036, c.actor.method_23321() - c.actor.field_5969);
            return d.method_1027() < 1.0E-8 ? 0.0 : BedrockQueries.axis(d.method_1029(), BedrockQueries.arg(a, 0, c));
        });
        MolangQueries.simple("ride_body_y_rotation", c -> {
            double d;
            class_1297 patt0$temp;
            if (c.entity != null && (patt0$temp = c.entity.method_5854()) instanceof class_1309) {
                class_1309 v = (class_1309)patt0$temp;
                d = BedrockQueries.bodyYaw(v, c.partialTick);
            } else {
                d = 0.0;
            }
            return d;
        });
    }

    private static void rotation() {
        MolangQueries.simple("body_y_rotation", c -> c.entity != null ? BedrockQueries.bodyYaw(c.entity, c.partialTick) : (c.actor == null ? 0.0 : (double)c.actor.method_61415(c.partialTick)));
        MolangQueries.simple("body_x_rotation", var0 -> 0.0);
        MolangQueries.simple("target_x_rotation", c -> c.actor == null ? 0.0 : (double)c.actor.method_61414(c.partialTick));
        MolangQueries.simple("target_y_rotation", c -> c.entity != null ? (BedrockQueries.firstPersonHeadFrame(c) ? 0.0 : BedrockQueries.headYawRelative(c.entity, c.partialTick)) : (c.actor == null ? 0.0 : (double)c.actor.method_61415(c.partialTick)));
        MolangQueries.register("head_x_rotation", var0 -> c -> c.actor == null ? 0.0 : (double)c.actor.method_61414(c.partialTick));
        MolangQueries.register("head_y_rotation", var0 -> c -> c.entity != null ? (BedrockRules.absoluteHeadYaw() ? (double)class_3532.method_15393((float)class_3532.method_17821((float)c.partialTick, (float)c.entity.field_6259, (float)c.entity.field_6241)) : BedrockQueries.headYawRelative(c.entity, c.partialTick)) : (c.actor == null ? 0.0 : (double)c.actor.method_61415(c.partialTick)));
        MolangQueries.simple("distance_from_camera", c -> c.actor == null ? 0.0 : BedrockQueries.cameraPos().method_1022(BedrockQueries.cameraOrigin(c.actor, c.partialTick, false)));
        MolangQueries.register("camera_rotation", a -> c -> {
            class_4184 camera = Client.camera(class_310.method_1551());
            return BedrockQueries.arg(a, 0, c) == 0.0 ? (double)camera.method_19329() : (double)camera.method_19330();
        });
        MolangQueries.register("rotation_to_camera", a -> c -> {
            if (c.actor == null) {
                return 0.0;
            }
            class_243 d = BedrockQueries.cameraPos().method_1020(BedrockQueries.cameraOrigin(c.actor, c.partialTick, true));
            return BedrockQueries.arg(a, 0, c) == 0.0 ? -Math.toDegrees(Math.atan2(d.field_1351, Math.sqrt(d.field_1352 * d.field_1352 + d.field_1350 * d.field_1350))) : Math.toDegrees(Math.atan2(-d.field_1352, d.field_1350));
        });
    }

    private static void state() {
        MolangQueries.flag("is_baby", class_1309::method_6109);
        MolangQueries.flag("is_sleeping", class_1309::method_6113);
        MolangQueries.actorFlag("is_on_fire", class_1297::method_5809);
        MolangQueries.actorFlag("is_invisible", class_1297::method_5767);
        MolangQueries.flag("is_saddled", e -> {
            class_1308 m;
            return e instanceof class_1308 && (m = (class_1308)e).method_66672();
        });
        MolangQueries.actorFlag("is_leashed", e -> {
            class_9817 l;
            return e instanceof class_9817 && (l = (class_9817)e).method_60953();
        });
        MolangQueries.flag("is_tamed", e -> {
            class_1496 h;
            class_1321 t;
            return e instanceof class_1321 && (t = (class_1321)e).method_6181() || e instanceof class_1496 && (h = (class_1496)e).method_6727();
        });
        MolangQueries.flag("is_sitting", e -> {
            class_1321 t;
            return e instanceof class_1321 && (t = (class_1321)e).method_6172() || e.method_18376() == class_4050.field_40118;
        });
        MolangQueries.flag("is_angry", e -> {
            class_5354 n;
            return e instanceof class_5354 && (n = (class_5354)e).method_29511();
        });
        MolangQueries.flag("is_in_love", e -> {
            class_1429 a;
            return e instanceof class_1429 && (a = (class_1429)e).method_6479();
        });
        MolangQueries.flag("is_chested", e -> {
            class_1492 h;
            return e instanceof class_1492 && (h = (class_1492)e).method_6703();
        });
        MolangQueries.flag("is_sheared", e -> {
            class_1472 s;
            return e instanceof class_1472 && (s = (class_1472)e).method_6629();
        });
        MolangQueries.flag("is_grazing", e -> {
            class_1496 h;
            class_1472 s;
            return e instanceof class_1472 && (s = (class_1472)e).method_6628(0.0f) > 0.0f || e instanceof class_1496 && (h = (class_1496)e).method_6724();
        });
        MolangQueries.flag("is_eating", e -> {
            class_1496 h;
            return e instanceof class_1496 && (h = (class_1496)e).method_6724();
        });
        MolangQueries.flag("is_using_item", class_1309::method_6115);
        MolangQueries.flag("blocking", class_1309::method_6039);
        MolangQueries.actorFlag("is_silent", class_1297::method_5701);
        MolangQueries.actorFlag("has_gravity", e -> !e.method_5740());
        MolangQueries.flag("is_breathing", e -> e.method_5669() >= e.method_5748());
        MolangQueries.flag("is_local_player", e -> e == class_310.method_1551().field_1724);
        MolangQueries.flag("is_spectator", e -> {
            class_1657 p;
            return e instanceof class_1657 && (p = (class_1657)e).method_7325();
        });
        MolangQueries.flag("is_aggressive", e -> {
            class_1308 m;
            return e instanceof class_1308 && (m = (class_1308)e).method_6510();
        });
        MolangQueries.flag("has_target", e -> {
            class_1308 m;
            return e instanceof class_1308 && (m = (class_1308)e).method_6510();
        });
        MolangQueries.living("scale", class_1309::method_55693);
        MolangQueries.living("model_scale", class_1309::method_55693);
        MolangQueries.living("equipment_count", e -> {
            int n = 0;
            for (class_1304 s : class_1304.values()) {
                if (!s.method_46643() || e.method_6118(s).method_7960()) continue;
                ++n;
            }
            return n;
        });
        MolangQueries.flag("has_head_gear", e -> !e.method_6118(class_1304.field_6169).method_7960());
        MolangQueries.simple("variant", var0 -> 0.0);
        MolangQueries.simple("mark_variant", var0 -> 0.0);
        MolangQueries.simple("skin_id", var0 -> 0.0);
    }

    private static void life() {
        MolangQueries.actorFlag("is_alive", e -> {
            class_1309 l;
            return e.method_5805() && (!(e instanceof class_1309) || !(l = (class_1309)e).method_29504());
        });
        MolangQueries.living("health", class_1309::method_6032);
        MolangQueries.living("max_health", class_1309::method_6063);
        MolangQueries.simple("hurt_time", c -> {
            int n;
            if (c.entity != null) {
                n = c.entity.field_6235;
            } else {
                class_1297 patt0$temp = c.actor;
                if (patt0$temp instanceof class_8836) {
                    class_8836 v = (class_8836)patt0$temp;
                    n = v.method_54295();
                } else {
                    n = 0;
                }
            }
            int t = n;
            return t <= 0 ? 0.0 : (double)Math.max(0.0f, (float)t - c.partialTick);
        });
        MolangQueries.simple("death_ticks", c -> c.entity != null && c.entity.field_6213 > 0 ? (double)((float)c.entity.field_6213 + c.partialTick) : 0.0);
        MolangQueries.living("invulnerable_ticks", e -> ((EntityAccessor)e).actions$invulnerableTime());
        MolangQueries.actor("hurt_direction", e -> {
            double d;
            if (e instanceof class_8836) {
                class_8836 v = (class_8836)e;
                d = v.method_54296();
            } else {
                d = 0.0;
            }
            return d;
        });
        MolangQueries.simple("attack_time", c -> c.entity == null ? 0.0 : (double)Gfx.swingProgress(c.entity, c.partialTick));
    }

    private static void names() {
        MolangQueries.register("is_name_any", a -> {
            String[] constant = MolangQueries.constantStrings(a, 0);
            Set<String> set = constant == null ? null : Set.of(BedrockQueries.dedupe(constant));
            return c -> {
                if (c.actor != null && c.actor.method_16914()) {
                    String name = c.actor.method_5797().getString();
                    if (set != null) {
                        return set.contains(name) ? 1.0 : 0.0;
                    }
                    for (String s : MolangQueries.strings(a, 0, c)) {
                        if (!s.equals(name)) continue;
                        return 1.0;
                    }
                    return 0.0;
                }
                return 0.0;
            };
        });
        MolangQueries.registerString("get_name", var0 -> new MolangQueries.Bound(){

            @Override
            public double eval(MolangContext c) {
                return 0.0;
            }

            @Override
            public Object value(MolangContext c) {
                return c.actor != null && c.actor.method_16914() ? c.actor.method_5797().getString() : "";
            }
        });
        MolangQueries.registerString("property", a -> new MolangQueries.Bound(){

            @Override
            public double eval(MolangContext c) {
                double d;
                Object v = this.get(c);
                if (v instanceof Number) {
                    Number n = (Number)v;
                    d = n.doubleValue();
                } else {
                    Boolean b;
                    d = v instanceof Boolean ? (double)((b = (Boolean)v) != false ? 1 : 0) : 0.0;
                }
                return d;
            }

            @Override
            public Object value(MolangContext c) {
                Object object;
                Object v = this.get(c);
                if (v instanceof String || v instanceof Double) {
                    object = v;
                } else if (v instanceof Number) {
                    Number n = (Number)v;
                    object = n.doubleValue();
                } else {
                    Boolean b;
                    object = v instanceof Boolean ? ((b = (Boolean)v).booleanValue() ? 1.0 : 0.0) : 0.0;
                }
                return object;
            }

            private Object get(MolangContext c) {
                return a.length == 0 ? null : BedrockProperties.get((class_1297)c.entity, MolangQueries.string(a[0], c));
            }
        });
        MolangQueries.register("has_property", a -> c -> a.length > 0 && BedrockProperties.get((class_1297)c.entity, MolangQueries.string(a[0], c)) != null ? 1.0 : 0.0);
    }

    private static String[] dedupe(String[] a) {
        return new HashSet<String>(Arrays.asList(a)).toArray(new String[0]);
    }

    private static class_6880<class_1959> biome(MolangContext c) {
        if (c.actor == null) {
            return null;
        }
        class_1297 e = c.actor;
        return c.cached("ans:biome", () -> e.method_73183().method_23753(class_2338.method_49637((double)e.method_23317(), (double)(e.method_23318() + 0.1), (double)e.method_23321())));
    }

    private static String javaBiome(String bedrock) {
        Object id = bedrock.contains(":") ? bedrock : "minecraft:" + bedrock;
        return BIOMES.getOrDefault(id, (String)id);
    }

    private static boolean typeMatches(class_1297 vehicle, String bedrockId) {
        String id = bedrockId.contains(":") ? bedrockId : "minecraft:" + bedrockId;
        class_2960 key = class_7923.field_41177.method_10221((class_1299<?>)((Object)vehicle.method_5864()));
        String path = key.method_12832();
        return switch (id) {
            case "minecraft:boat" -> {
                if ((path.endsWith("_boat") || path.endsWith("_raft")) && !path.contains("chest")) {
                    yield true;
                }
                yield false;
            }
            case "minecraft:chest_boat" -> {
                if (path.endsWith("_chest_boat") || path.endsWith("_chest_raft")) {
                    yield true;
                }
                yield false;
            }
            default -> key.toString().equals(id);
        };
    }

    private static void world() {
        MolangQueries.register("entity_biome_has_any_identifier", a -> {
            String[] constant = MolangQueries.constantStrings(a, 0);
            HashSet<String> set = new HashSet<String>();
            if (constant != null) {
                for (String s : constant) {
                    set.add(BedrockQueries.javaBiome(s));
                }
            }
            return c -> {
                class_6880<class_1959> b = BedrockQueries.biome(c);
                if (b == null) {
                    return 0.0;
                }
                String id = b.method_40230().map(k -> k.method_29177().toString()).orElse("");
                if (constant != null) {
                    return set.contains(id) ? 1.0 : 0.0;
                }
                for (String sx : MolangQueries.strings(a, 0, c)) {
                    if (!BedrockQueries.javaBiome(sx).equals(id)) continue;
                    return 1.0;
                }
                return 0.0;
            };
        });
        MolangQueries.register("entity_biome_has_any_tags", a -> c -> {
            class_6880<class_1959> b = BedrockQueries.biome(c);
            if (b == null) {
                return 0.0;
            }
            for (String s : MolangQueries.strings(a, 0, c)) {
                Predicate<class_6880<class_1959>> p = BIOME_TAGS.get(s.toLowerCase(Locale.ROOT).replace("minecraft:", ""));
                if (p == null || !p.test(b)) continue;
                return 1.0;
            }
            return 0.0;
        });
        MolangQueries.register("is_riding_any_entity_of_type", a -> c -> {
            if (c.actor != null && c.actor.method_5854() != null) {
                for (String s : MolangQueries.strings(a, 0, c)) {
                    if (!BedrockQueries.typeMatches(c.actor.method_5854(), s)) continue;
                    return 1.0;
                }
                return 0.0;
            }
            return 0.0;
        });
        MolangQueries.register("has_any_leashed_entity_of_type", var0 -> var0x -> 0.0);
        BlockTagQueries.install();
        MolangQueries.register("is_pack_setting_selected", a -> c -> a.length >= 2 && PackSettings.selected(MolangQueries.string(a[0], c), MolangQueries.string(a[1], c)) ? 1.0 : 0.0);
        MolangQueries.register("is_pack_setting_enabled", a -> c -> {
            if (a.length < 1) {
                return 0.0;
            }
            String id = MolangQueries.string(a[0], c);
            return PackSettings.enabled(id) && ExpressionSkins.allows(c.actor, id) ? 1.0 : 0.0;
        });
        MolangQueries.register("graphics_mode_is_any", a -> c -> {
            for (String s : MolangQueries.strings(a, 0, c)) {
                if (!s.equalsIgnoreCase(graphicsMode)) continue;
                return 1.0;
            }
            return 0.0;
        });
        MolangQueries.simple("actor_count", var0 -> ClientUtil.getVisibleEntityCount());
    }

    private static void items() {
        EquipmentQueries.install();
    }

    private static void context() {
        MolangQueries.simple("is_in_ui", var0 -> 0.0);
        MolangQueries.simple("is_attached", var0 -> 0.0);
        MolangQueries.simple("is_attached_to_entity", var0 -> 0.0);
        MolangQueries.simple("is_emoting", var0 -> 0.0);
        MolangQueries.simple("is_persona_or_premium_skin", var0 -> 0.0);
        MolangQueries.simple("is_first_person", var0 -> 0.0);
        MolangQueries.simple("is_on_screen", var0 -> 1.0);
        MolangQueries.simple("is_ghost", var0 -> 0.0);
        MolangQueries.register("is_owner_identifier_any", var0 -> var0x -> 0.0);
    }

    private static void helpers() {
        MolangQueries.register("in_range", a -> c -> {
            double x = BedrockQueries.arg(a, 0, c);
            return x >= BedrockQueries.arg(a, 1, c) && x <= BedrockQueries.arg(a, 2, c) ? 1.0 : 0.0;
        });
        MolangQueries.register("any", a -> c -> {
            if (a.length == 0) {
                return 0.0;
            }
            Object x = a[0].value(c);
            for (int i = 1; i < a.length; ++i) {
                if (!Nodes.equal(x, a[i].value(c))) continue;
                return 1.0;
            }
            return 0.0;
        });
        MolangQueries.register("all", a -> c -> {
            if (a.length < 2) {
                return 0.0;
            }
            Object x = a[0].value(c);
            for (int i = 1; i < a.length; ++i) {
                if (Nodes.equal(x, a[i].value(c))) continue;
                return 0.0;
            }
            return 1.0;
        });
        MolangQueries.register("approx_eq", a -> c -> {
            if (a.length < 2) {
                return 1.0;
            }
            double x = BedrockQueries.arg(a, 0, c);
            for (int i = 1; i < a.length; ++i) {
                if (!(Math.abs(a[i].eval(c) - x) > 1.0E-7)) continue;
                return 0.0;
            }
            return 1.0;
        });
    }

    static {
        BIOMES.put("minecraft:cold_beach", "minecraft:snowy_beach");
        BIOMES.put("minecraft:cold_taiga", "minecraft:snowy_taiga");
        BIOMES.put("minecraft:cold_taiga_hills", "minecraft:snowy_taiga");
        BIOMES.put("minecraft:cold_taiga_mutated", "minecraft:snowy_taiga");
        BIOMES.put("minecraft:ice_plains", "minecraft:snowy_plains");
        BIOMES.put("minecraft:ice_mountains", "minecraft:snowy_plains");
        BIOMES.put("minecraft:ice_plains_spikes", "minecraft:ice_spikes");
        BIOMES.put("minecraft:legacy_frozen_ocean", "minecraft:frozen_ocean");
        BIOMES.put("minecraft:extreme_hills", "minecraft:windswept_hills");
        BIOMES.put("minecraft:extreme_hills_plus_trees", "minecraft:windswept_forest");
        BIOMES.put("minecraft:mesa", "minecraft:badlands");
        BIOMES.put("minecraft:mesa_plateau_stone", "minecraft:wooded_badlands");
        BIOMES.put("minecraft:roofed_forest", "minecraft:dark_forest");
        BIOMES.put("minecraft:mega_taiga", "minecraft:old_growth_pine_taiga");
        BIOMES.put("minecraft:redwood_taiga_mutated", "minecraft:old_growth_spruce_taiga");
        BIOMES.put("minecraft:birch_forest_mutated", "minecraft:old_growth_birch_forest");
        BIOMES.put("minecraft:savanna_mutated", "minecraft:windswept_savanna");
        BIOMES.put("minecraft:sunflower_plains", "minecraft:sunflower_plains");
        BIOMES.put("minecraft:hell", "minecraft:nether_wastes");
        BIOMES.put("minecraft:the_end", "minecraft:the_end");
        BIOMES.put("minecraft:mushroom_island", "minecraft:mushroom_fields");
        BIOMES.put("minecraft:stone_beach", "minecraft:stony_shore");
        BIOMES.put("minecraft:jungle_edge", "minecraft:sparse_jungle");
        BIOMES.put("minecraft:bamboo_jungle", "minecraft:bamboo_jungle");
        BIOME_TAGS.put("jungle", b -> b.method_40220(class_6908.field_36516));
        BIOME_TAGS.put("mesa", b -> b.method_40220(class_6908.field_36513));
        BIOME_TAGS.put("nether", b -> b.method_40220(class_6908.field_36518));
        BIOME_TAGS.put("savanna", b -> b.method_40220(class_6908.field_37392));
        BIOME_TAGS.put("taiga", b -> b.method_40220(class_6908.field_36515));
        BIOME_TAGS.put("ocean", b -> b.method_40220(class_6908.field_36509));
        BIOME_TAGS.put("forest", b -> b.method_40220(class_6908.field_36517));
        BIOME_TAGS.put("mountain", b -> b.method_40220(class_6908.field_36512));
        BIOME_TAGS.put("desert", b -> b.method_40225(class_5321.method_29179((class_5321)class_7924.field_41236, (class_2960)class_2960.method_60656((String)"desert"))));
        BIOME_TAGS.put("deep_dark", b -> b.method_40225(class_5321.method_29179((class_5321)class_7924.field_41236, (class_2960)class_2960.method_60656((String)"deep_dark"))));
    }
}

