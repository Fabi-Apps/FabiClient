/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11462
 *  net.minecraft.class_11462$class_11463
 *  net.minecraft.class_1297
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1463$class_7990
 *  net.minecraft.class_1472
 *  net.minecraft.class_1767
 *  net.minecraft.class_1799
 *  net.minecraft.class_2960
 *  net.minecraft.class_7923
 */
package net.millida.mod.actions.mob.groups;

import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.molang.EngineVariables;
import net.millida.mod.actions.render.BedrockTextures;
import net.minecraft.class_11462;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1463;
import net.minecraft.class_1472;
import net.minecraft.class_1767;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_7923;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class CritterMobs {
    private CritterMobs() {
    }

    public static void register() {
        CritterMobs.sheep();
        AnimatedMob.builder(EntityTypes.CHICKEN).register();
        CritterMobs.rabbit();
        CritterMobs.goat();
        CritterMobs.llama();
    }

    private static void rabbit() {
        AnimatedMob.builder(EntityTypes.RABBIT).query("variant", r -> switch (r.method_47855()) {
            case class_1463.class_7990.field_41561 -> 0.0;
            case class_1463.class_7990.field_41562, class_1463.class_7990.field_41567 -> 1.0;
            case class_1463.class_7990.field_41563 -> 2.0;
            case class_1463.class_7990.field_41564 -> 3.0;
            case class_1463.class_7990.field_41565 -> 4.0;
            case class_1463.class_7990.field_41566 -> 5.0;
            default -> throw new MatchException(null, null);
        }).actorScale(r -> r.method_6109() ? 0.4 : 0.55).register();
    }

    private static void goat() {
        EngineVariables.registerFor(EntityTypes.GOAT, "goat_has_left_horn", g -> g.method_43538() ? 1.0 : 0.0);
        EngineVariables.registerFor(EntityTypes.GOAT, "goat_has_right_horn", g -> g.method_43539() ? 1.0 : 0.0);
        EngineVariables.registerFor(EntityTypes.GOAT, "should_bow_head", g -> g.method_36283() > 0.0f ? 1.0 : 0.0);
        AnimatedMob.builder(EntityTypes.GOAT).register();
    }

    private static void llama() {
        EngineVariables.registerFor(EntityTypes.LLAMA, "DecorTextureIndex", CritterMobs::carpetIndex);
        AnimatedMob.builder(EntityTypes.LLAMA).query("variant", l -> l.method_6809().ordinal()).register();
    }

    private static double carpetIndex(class_1309 entity) {
        class_1799 body = entity.method_6118(class_1304.field_48824);
        if (body.method_7960()) {
            return 0.0;
        }
        String path = class_7923.field_41178.method_10221((class_1792)((Object)body.method_7909())).method_12832();
        if (!path.endsWith("_carpet")) {
            return 0.0;
        }
        class_1767 color = class_1767.method_7793((String)path.substring(0, path.length() - "_carpet".length()), null);
        return color == null ? 0 : color.method_7789() + 1;
    }

    private static void sheep() {
        AnimatedMob.builder(EntityTypes.SHEEP).query("is_grazing", s -> !(s.method_6628(0.0f) > 0.0f) && !(s.method_6628(1.0f) > 0.0f) ? 0.0 : 1.0).changeColor(CritterMobs::woolColor).register();
        BedrockTextures.composite(CritterMobs.vanilla("sheep/sheep"), 64, 64, BedrockTextures.part(CritterMobs.vanilla("sheep/sheep"), 0, 0, false), BedrockTextures.part(CritterMobs.vanilla("sheep/sheep_wool_undercoat"), 0, 0, true), BedrockTextures.part(CritterMobs.vanilla("sheep/sheep_wool"), 0, 32, true));
        BedrockTextures.composite(CritterMobs.vanilla("sheep/sheep_baby"), 32, 32, BedrockTextures.crop(CritterMobs.vanilla("sheep/sheep_baby"), 0, 0, 32, 32, 0, 0, false), BedrockTextures.crop(CritterMobs.vanilla("sheep/sheep_wool_baby"), 0, 0, 32, 32, 0, 0, true));
    }

    private static int woolColor(class_1472 sheep, float partialTick) {
        return CritterMobs.hasName((class_1297)sheep, "jeb_") ? class_11462.method_71790((class_11462.class_11463)class_11462.class_11463.field_60687, (float)((float)sheep.field_6012 + partialTick)) : class_11462.class_11463.field_60687.method_71793(sheep.method_6633());
    }

    private static boolean hasName(class_1297 entity, String name) {
        return entity.method_5797() != null && name.equals(entity.method_5797().getString());
    }

    private static class_2960 vanilla(String entityTexture) {
        return class_2960.method_60656((String)("textures/entity/" + entityTexture + ".png"));
    }
}

