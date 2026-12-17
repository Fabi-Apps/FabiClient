/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1268
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_1664
 *  net.minecraft.class_1796
 *  net.minecraft.class_1799
 *  net.minecraft.class_1839
 *  net.minecraft.class_2350
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3532
 *  net.minecraft.class_742
 *  net.minecraft.class_746
 */
package net.millida.mod.actions.mob.player;

import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.compat.Client;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.equipment.EquipmentQueries;
import net.millida.mod.actions.mixin.client.CooldownInstanceAccessor;
import net.millida.mod.actions.mixin.client.ItemCooldownsAccessor;
import net.millida.mod.actions.mob.player.PlayerRenderer;
import net.millida.mod.actions.molang.EngineVariables;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangQueries;
import net.millida.mod.actions.molang.Node;
import net.millida.mod.actions.render.UiRender;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1664;
import net.minecraft.class_1796;
import net.minecraft.class_1799;
import net.minecraft.class_1839;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_742;
import net.minecraft.class_746;

public final class PlayerQueries {
    static final boolean SLEEP_ROTATION = !"false".equalsIgnoreCase(System.getProperty("ans.bedrockSleepRotation", "true"));
    private static boolean reflectionFailed;

    private PlayerQueries() {
    }

    static float sleepRotation(class_2350 bed) {
        return switch (bed) {
            case class_2350.field_11035 -> 90.0f;
            case class_2350.field_11043 -> 270.0f;
            case class_2350.field_11034 -> 180.0f;
            default -> 0.0f;
        };
    }

    public static void install() {
        PlayerQueries.generic();
        PlayerQueries.perType();
        PlayerQueries.engineVariables();
    }

    private static void generic() {
        MolangQueries.register("has_cape", var0 -> c -> {
            class_742 p;
            class_1297 patt0$temp = c.actor;
            return patt0$temp instanceof class_742 && PlayerQueries.hasCape(p = (class_742)patt0$temp) ? 1 : 0;
        });
        MolangQueries.register("cooldown_time", a -> c -> PlayerQueries.cooldown(c, a, true));
        MolangQueries.register("cooldown_time_remaining", a -> c -> PlayerQueries.cooldown(c, a, false));
        MolangQueries.register("camera_distance_range_lerp", a -> c -> {
            if (c.actor != null && a.length >= 2) {
                double from = a[0].eval(c);
                double to = a[1].eval(c);
                if (to == from) {
                    return 0.0;
                }
                class_243 cam = Client.camera(class_310.method_1551()).method_71156();
                double d = cam.method_1022(c.actor.method_30950(c.partialTick));
                return Math.clamp((d - from) / (to - from), 0.0, 1.0);
            }
            return 0.0;
        });
        MolangQueries.register("get_root_locator_offset", var0 -> var0x -> 0.0);
    }

    static boolean hasCape(class_742 p) {
        boolean cape = p.method_52814().comp_1627() != null || !PlayerRenderer.TEST_CAPES.isEmpty() && PlayerRenderer.TEST_CAPES.containsKey(p.method_7334().name());
        return cape && p.method_74091(class_1664.field_7559);
    }

    private static void perType() {
        MolangQueries.registerFactoryFor(EntityTypes.PLAYER, "head_y_rotation", var0 -> c -> c.entity == null ? 0.0 : (double)class_3532.method_15393((float)class_3532.method_17821((float)c.partialTick, (float)c.entity.field_6259, (float)c.entity.field_6241)));
        MolangQueries.registerFactoryFor(EntityTypes.PLAYER, "ride_body_y_rotation", var0 -> c -> {
            double d;
            class_1297 v;
            class_1297 class_12972 = v = c.actor == null ? null : c.actor.method_5854();
            if (v == null) {
                d = 0.0;
            } else {
                float f;
                if (v instanceof class_1309) {
                    class_1309 l = (class_1309)v;
                    f = class_3532.method_17821((float)c.partialTick, (float)l.field_6220, (float)l.field_6283);
                } else {
                    f = v.method_61415(c.partialTick);
                }
                d = f;
            }
            return d;
        });
        MolangQueries.registerFactoryFor(EntityTypes.PLAYER, "is_swimming", var0 -> c -> c.entity == null || !c.entity.method_5681() && (!c.entity.method_20232() || !c.entity.method_5799()) ? 0.0 : 1.0);
        MolangQueries.registerFactoryFor(EntityTypes.PLAYER, "is_jumping", var0 -> c -> {
            class_1309 e = c.entity;
            if (e == null) {
                return 0.0;
            }
            if (e instanceof class_746) {
                class_746 local = (class_746)e;
                return local.field_3913.field_54155.comp_3163() ? 1.0 : 0.0;
            }
            return !e.method_24828() && e.method_23318() - e.field_6036 > 0.01 && !e.method_5799() ? 1.0 : 0.0;
        });
        MolangQueries.registerFactoryFor(EntityTypes.PLAYER, "main_hand_item_use_duration", var0 -> c -> c.entity != null && c.entity.method_6115() && c.entity.method_6058() == class_1268.field_5808 ? (double)c.entity.method_75120(c.partialTick) / 20.0 : 0.0);
        MolangQueries.registerFactoryFor(EntityTypes.PLAYER, "sleep_rotation", var0 -> c -> c.entity != null && c.entity.method_18401() != null ? (double)(SLEEP_ROTATION ? PlayerQueries.sleepRotation(c.entity.method_18401()) : c.entity.method_18401().method_10144()) : 0.0);
        MolangQueries.registerFactoryFor(EntityTypes.PLAYER, "walk_distance", var0 -> c -> {
            double d;
            class_1297 patt0$temp = c.actor;
            if (patt0$temp instanceof class_742) {
                class_742 p = (class_742)patt0$temp;
                d = p.method_74192().method_74206(c.partialTick);
            } else {
                d = 0.0;
            }
            return d;
        });
        MolangQueries.registerFactoryFor(EntityTypes.PLAYER, "is_in_ui", var0 -> c -> UiRender.active() ? 1.0 : 0.0);
    }

    private static void engineVariables() {
        EngineVariables.registerForPartial(EntityTypes.PLAYER, "is_holding_right", (p, var1) -> p.method_6047().method_7960() ? 0.0 : 1.0);
        EngineVariables.registerForPartial(EntityTypes.PLAYER, "is_holding_left", (p, var1) -> p.method_6079().method_7960() ? 0.0 : 1.0);
        EngineVariables.registerForPartial(EntityTypes.PLAYER, "player_x_rotation", (p, pt) -> p.method_61414(pt));
        EngineVariables.registerForPartial(EntityTypes.PLAYER, "gliding_speed_value", (p, var1) -> PlayerQueries.glidingSpeed((class_1309)p));
        EngineVariables.registerForPartial(EntityTypes.PLAYER, "is_holding_spyglass", (p, var1) -> p.method_31550() ? 1.0 : 0.0);
        EngineVariables.registerForPartial(EntityTypes.PLAYER, "is_tooting_goat_horn", (p, var1) -> PlayerQueries.using(p, class_1839.field_39058) ? 1.0 : 0.0);
        EngineVariables.registerForPartial(EntityTypes.PLAYER, "is_using_brush", (p, var1) -> PlayerQueries.using(p, class_1839.field_42717) ? 1.0 : 0.0);
        for (String zero : new String[]{"is_first_person", "is_paperdoll", "map_face_icon", "bob_animation", "short_arm_offset_left", "short_arm_offset_right"}) {
            EngineVariables.registerForPartial(EntityTypes.PLAYER, zero, (var0, var1) -> 0.0);
        }
    }

    private static boolean using(class_1657 p, class_1839 anim) {
        return p.method_6115() && p.method_6030().method_7976() == anim;
    }

    static float glidingSpeed(class_1309 e) {
        float speed = 1.0f;
        if (e.method_6128()) {
            speed = (float)e.method_18798().method_1027() / 0.2f;
            speed = speed * speed * speed;
        }
        return Math.max(1.0f, speed);
    }

    private static double cooldown(MolangContext c, Node[] a, boolean total) {
        String slotName;
        class_1304 slot;
        Object object;
        class_1309 class_13092 = c.entity;
        if (!(class_13092 instanceof class_1657)) {
            return 0.0;
        }
        class_1657 player = (class_1657)class_13092;
        class_1799 stack = a.length > 0 && (object = a[0].value(c)) instanceof String ? ((slot = EquipmentQueries.slot(slotName = (String)object)) == null ? class_1799.field_8037 : player.method_6118(slot)) : player.method_6047();
        if (stack.method_7960()) {
            return 0.0;
        }
        class_1796 cooldowns = player.method_7357();
        if (!cooldowns.method_7904(stack)) {
            return 0.0;
        }
        int[] se = PlayerQueries.instance(cooldowns, cooldowns.method_62836(stack));
        if (se == null) {
            return total ? 1.0 : (double)cooldowns.method_7905(stack, c.partialTick);
        }
        int now = PlayerQueries.tickCount(cooldowns);
        return total ? (double)(se[1] - se[0]) / 20.0 : (double)Math.max(0.0f, (float)se[1] - ((float)now + c.partialTick)) / 20.0;
    }

    private static int[] instance(class_1796 cooldowns, class_2960 group) {
        if (reflectionFailed) {
            return null;
        }
        try {
            int[] nArray;
            Object i = ((ItemCooldownsAccessor)cooldowns).actions$cooldowns().get(group);
            if (i == null) {
                nArray = null;
            } else {
                int[] nArray2 = new int[2];
                nArray2[0] = ((CooldownInstanceAccessor)i).actions$startTime();
                nArray = nArray2;
                nArray2[1] = ((CooldownInstanceAccessor)i).actions$endTime();
            }
            return nArray;
        }
        catch (LinkageError | RuntimeException var3) {
            reflectionFailed = true;
            ActionsCommon.LOGGER.warn("[ans] item cooldown internals unavailable ({}); q.cooldown_time reads 1 s", (Object)var3.toString());
            return null;
        }
    }

    private static int tickCount(class_1796 cooldowns) {
        return reflectionFailed ? 0 : ((ItemCooldownsAccessor)cooldowns).actions$tickCount();
    }
}

