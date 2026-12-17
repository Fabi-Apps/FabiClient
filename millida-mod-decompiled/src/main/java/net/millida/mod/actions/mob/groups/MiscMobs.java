/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11677
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1510
 *  net.minecraft.class_1527
 *  net.minecraft.class_1767
 *  net.minecraft.class_2960
 *  net.minecraft.class_4050
 *  net.minecraft.class_5601
 *  net.minecraft.class_5602
 *  net.minecraft.class_7253
 *  net.minecraft.class_9871$class_9872
 */
package net.millida.mod.actions.mob.groups;

import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.equipment.MobEquipment;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.mob.misc.CreakingRenderer;
import net.millida.mod.actions.mob.misc.EnderDragonRenderer;
import net.millida.mod.actions.mob.misc.MiscState;
import net.millida.mod.actions.molang.EngineVariables;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.render.BedrockTextures;
import net.minecraft.class_11677;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1510;
import net.minecraft.class_1527;
import net.minecraft.class_1767;
import net.minecraft.class_2960;
import net.minecraft.class_4050;
import net.minecraft.class_5601;
import net.minecraft.class_5602;
import net.minecraft.class_7253;
import net.minecraft.class_9871;

public final class MiscMobs {
    private MiscMobs() {
    }

    public static void register() {
        AnimatedMob.builder(EntityTypes.BAT).query("is_resting", b -> b.method_6450() ? 1.0 : 0.0).register();
        AnimatedMob.builder(EntityTypes.SLIME).query("variant", s -> s.method_7152()).register();
        AnimatedMob.builder(EntityTypes.SILVERFISH).register();
        AnimatedMob.builder(EntityTypes.ENDERMITE).register();
        AnimatedMob.builder(EntityTypes.PHANTOM).actorScale(p -> 1.0 + 0.15 * (double)p.method_7084()).register();
        BedrockTextures.composite(MiscMobs.vanilla("phantom/phantom_bedrock"), 64, 64, BedrockTextures.part(MiscMobs.vanilla("phantom/phantom"), 0, 0, true), BedrockTextures.part(MiscMobs.vanilla("phantom/phantom_eyes"), 0, 0, false));
        MiscMobs.shulker();
        MiscMobs.breeze();
        MiscMobs.creaking();
        MiscMobs.sniffer();
        MiscMobs.warden();
        MiscMobs.enderDragon();
        MobEquipment.humanoid(EntityTypes.PARCHED, (class_11677<class_5601>)class_5602.field_64214, null);
        AnimatedMob.builder(EntityTypes.PARCHED).register();
    }

    private static void shulker() {
        EngineVariables.registerFor(EntityTypes.SHULKER, "Shulker.PeekAmount", s -> s.method_7116(MolangContext.current().partialTick));
        EngineVariables.registerFor(EntityTypes.SHULKER, "Shulker.FacingDirection", s -> s.method_7119().method_10146());
        AnimatedMob.builder(EntityTypes.SHULKER).query("variant", s -> {
            class_1767 c = s.method_7121();
            return c == null ? 16.0 : (double)(15 - c.method_7789());
        }).query("has_target", s -> MiscState.shulkerRawPeek(s) >= 100 ? 1.0 : 0.0).register();
    }

    private static void breeze() {
        AnimatedMob.builder(EntityTypes.BREEZE).query("is_jump_goal_jumping", b -> b.method_18376() != class_4050.field_47248 && b.method_18376() != class_4050.field_30095 ? 0.0 : 1.0).query("facing_target_to_range_attack", b -> b.method_18376() == class_4050.field_47247 ? 1.0 : 0.0).query("has_target", b -> MiscState.recentlyInCombat((class_1297)b, switch (b.method_18376()) {
            case class_4050.field_47247, class_4050.field_47248, class_4050.field_30095, class_4050.field_47246 -> true;
            default -> false;
        }, 100) ? 1.0 : 0.0).register();
    }

    private static void creaking() {
        AnimatedMob.builder(EntityTypes.CREAKING).property("minecraft:creaking_state", c -> {
            if (c.method_65786()) {
                return "twitching";
            }
            if (c.method_64630()) {
                return c.method_64628() ? "hostile_unobserved" : "hostile_observed";
            }
            return "neutral";
        }).property("minecraft:creaking_swaying_ticks", c -> (double)MiscState.remainingTicks(c.field_54570, (class_1297)c, 8)).renderer(CreakingRenderer::new).register();
        EngineVariables.registerFor(EntityTypes.CREAKING, "attack_time", c -> MiscState.swing(c.field_54568, (class_1297)c));
    }

    private static void sniffer() {
        AnimatedMob.builder(EntityTypes.SNIFFER).query("timer_flag_3", s -> s.field_42650.method_41327() ? 1.0 : 0.0).query("timer_flag_2", s -> s.field_42655.method_41327() ? 1.0 : 0.0).query("is_searching", s -> !s.method_51301() && !s.field_42651.method_41327() && !s.field_42652.method_41327() ? 0.0 : 1.0).query("is_digging", s -> s.field_42654.method_41327() ? 1.0 : 0.0).register();
    }

    private static void warden() {
        AnimatedMob.builder(EntityTypes.WARDEN).query("is_emerging", w -> w.method_18376() == class_4050.field_38099 ? 1.0 : 0.0).query("is_digging", w -> w.method_18376() == class_4050.field_38100 ? 1.0 : 0.0).query("is_roaring", w -> w.method_18376() == class_4050.field_38097 ? 1.0 : 0.0).query("is_sniffing", w -> w.method_18376() == class_4050.field_38098 ? 1.0 : 0.0).query("is_sonic_boom", w -> MiscState.remainingTicks(w.field_38859, (class_1297)w, 60) > 0.0f ? 1.0 : 0.0).query("has_target", w -> w.method_42222() >= class_7253.field_38122.method_42170() ? 1.0 : 0.0).query("heartbeat_phase", w -> w.method_42202(MolangContext.current().partialTick)).query("time_since_last_vibration_detection", w -> {
            float t = w.method_42223(MolangContext.current().partialTick);
            return t > 0.0f ? (double)(1.0f - t) * 0.5 : -1.0;
        }).changeColor((w, pt) -> 0xFFFFFF).register();
        EngineVariables.registerFor(EntityTypes.WARDEN, "attack_time", w -> Math.max((double)Gfx.swingProgress((class_1309)w, MolangContext.current().partialTick), MiscState.swing(w.field_38137, (class_1297)w)));
        class_2960 warden = MiscMobs.vanilla("warden/warden");
        BedrockTextures.composite(MiscMobs.vanilla("warden/warden_tendrils"), 128, 128, BedrockTextures.crop(warden, 52, 32, 32, 16, 52, 32, true), BedrockTextures.crop(warden, 58, 0, 32, 16, 58, 0, true));
    }

    private static class_2960 vanilla(String entityTexture) {
        return class_2960.method_60656((String)("textures/entity/" + entityTexture + ".png"));
    }

    private static void enderDragon() {
        for (int i = 0; i < 10; ++i) {
            int delay = i;
            EngineVariables.registerFor(EntityTypes.ENDER_DRAGON, "historical_frame_" + i + ".pos_y", d -> MiscMobs.history(d, delay).comp_2916());
            EngineVariables.registerFor(EntityTypes.ENDER_DRAGON, "historical_frame_" + i + ".rot_y", d -> MiscMobs.history(d, delay).comp_2917());
        }
        AnimatedMob.builder(EntityTypes.ENDER_DRAGON).query("has_target", d -> {
            class_1527 p = d.method_6831().method_6864().method_6849();
            return p != class_1527.field_7076 && p != class_1527.field_7078 && p != class_1527.field_7072 && p != class_1527.field_7073 ? 0.0 : 1.0;
        }).query("death_ticks", d -> d.field_7031 <= 0 ? 0.0 : (double)((float)d.field_7031 + MolangContext.current().partialTick)).query("body_y_rotation", d -> MiscMobs.history(d, 0).comp_2917()).vanillaDeathRotation(false).renderer(EnderDragonRenderer::new).register();
    }

    private static class_9871.class_9872 history(class_1510 dragon, int delay) {
        return dragon.field_52493.method_61485(delay, MolangContext.current().partialTick);
    }
}

