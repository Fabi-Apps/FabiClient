/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12079$class_12081
 *  net.minecraft.class_2960
 *  net.minecraft.class_742
 *  net.minecraft.class_7920
 *  net.minecraft.class_8685
 */
package net.millida.mod.actions.mob.player;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.mod.actions.bedrock.ResourceOverrides;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.mob.AnimatedMob;
import net.minecraft.class_12079;
import net.minecraft.class_2960;
import net.minecraft.class_742;
import net.minecraft.class_7920;
import net.minecraft.class_8685;

public final class PlayerRendering {
    public static boolean enabled = !"false".equalsIgnoreCase(System.getProperty("ans.player", "true"));
    static final class_2960 WIDE_GEOMETRY = AnimatedMob.geoId("player");
    static final class_2960 SLIM_GEOMETRY = AnimatedMob.geoId("player_slim");
    static final class_2960 CAPE_GEOMETRY = AnimatedMob.geoId("player_cape");
    static final Map<String, class_12079.class_12081> TEST_SKINS = new ConcurrentHashMap<String, class_12079.class_12081>();

    private PlayerRendering() {
    }

    public static boolean replaces(class_742 player) {
        return enabled;
    }

    public static class_12079.class_12081 skinBody(class_742 p) {
        class_12079.class_12081 test = TEST_SKINS.isEmpty() ? null : TEST_SKINS.get(p.method_7334().name());
        return test != null ? test : p.method_52814().comp_1626();
    }

    public static void install() {
        ResourceOverrides.texture(EntityTypes.PLAYER, (entity, key) -> {
            class_2960 class_29602;
            if (key.equals("default") && entity instanceof class_742) {
                class_742 p = (class_742)entity;
                class_29602 = PlayerRendering.skinBody(p).comp_3627();
            } else {
                class_29602 = null;
            }
            return class_29602;
        });
        ResourceOverrides.geometry(EntityTypes.PLAYER, (entity, key) -> {
            class_742 p;
            return key.equals("default") && entity instanceof class_742 && (p = (class_742)entity).method_52814().comp_1629() == class_7920.field_41122 ? SLIM_GEOMETRY : null;
        });
    }

    static class_2960 geometry(class_8685 skin) {
        return skin.comp_1629() == class_7920.field_41122 ? SLIM_GEOMETRY : WIDE_GEOMETRY;
    }
}

