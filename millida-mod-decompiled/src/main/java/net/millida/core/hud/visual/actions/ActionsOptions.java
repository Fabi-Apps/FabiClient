/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.actions;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.ModuleState;

public final class ActionsOptions {
    public static final String TEXTURES = "textures";
    public static final String MORPH = "morph";
    public static final String ARMOR = "armor";
    public static final String GLINT_LOOK = "glintLook";
    public static final String GLINT_COLOR = "glintColor";
    public static final String TOTEM = "totem";
    public static final String BIOME_VARIANTS = "biomeVariants";
    public static final String AXOLOTL_BUCKET = "axolotlBucket";
    public static final String EXPRESSIONS = "expressions";
    public static final String TOOLS_3D = "tools3d";
    public static final String ARROWS_3D = "arrows3d";
    public static final String COSTUMES = "costumes";
    public static final String HOTBAR_SOUNDS = "hotbarSounds";
    public static final String RAIN = "rain";
    public static final String CLASSIC_CHICK = "classicChick";
    public static final String HANDS = "hands";
    public static final String EXPERIENCE_SETTING = "experience";
    private static final String[][] CHOICES = new String[][]{{"morph", "oreville_ans:pntihm"}, {"armor", "oreville_ans:cvmbbr"}, {"glintLook", "oreville_ans:stghmf"}, {"glintColor", "oreville_ans:iocufj"}, {"totem", "oreville_ans:eijyts"}, {"biomeVariants", "oreville_ans:fxwjdy"}, {"axolotlBucket", "oreville_ans:jyuhzq"}};
    private static final String[][] TOGGLES = new String[][]{{"expressions", "oreville_ans:wzqdjp"}, {"tools3d", "oreville_ans:jlfjfs"}, {"arrows3d", "oreville_ans:ksgtzn"}, {"costumes", "oreville_ans:ltqtrn"}, {"hotbarSounds", "oreville_ans:unewfl"}, {"rain", "oreville_ans:rtnckq"}, {"classicChick", "oreville_ans:iafdwt"}};
    static final String MOVES_SETTING = "oreville_ans:fyumxp";
    static final Object[][] MOVES = new Object[][]{{"moveElytraRoll", "hfjbef", "\u0411\u043e\u0447\u043a\u0430 \u043d\u0430 \u044d\u043b\u0438\u0442\u0440\u0430\u0445 (\u043f\u0440\u0438\u0441\u0435\u0441\u0442\u044c \u0432 \u043f\u043e\u043b\u0451\u0442\u0435)", Boolean.TRUE}, {"moveRoll", "nvlagq", "\u041a\u0443\u0432\u044b\u0440\u043e\u043a \u043f\u0440\u0438 \u043f\u0440\u0438\u0437\u0435\u043c\u043b\u0435\u043d\u0438\u0438 \u043d\u0430 \u0431\u0435\u0433\u0443", Boolean.FALSE}, {"moveHeroLanding", "flpxjs", "\u041f\u0440\u0438\u0437\u0435\u043c\u043b\u0435\u043d\u0438\u0435 \u0433\u0435\u0440\u043e\u044f (\u0441 \u043c\u0435\u0441\u0442\u0430)", Boolean.TRUE}, {"moveDive", "rhxywv", "\u041f\u0440\u044b\u0436\u043e\u043a \u0432 \u0432\u043e\u0434\u0443 \u043b\u0430\u0441\u0442\u043e\u0447\u043a\u043e\u0439 \u0438 \u0431\u043e\u043c\u0431\u043e\u0447\u043a\u043e\u0439", Boolean.TRUE}, {"moveSpeedRun", "eysaic", "\u0411\u044b\u0441\u0442\u0440\u044b\u0439 \u0431\u0435\u0433 \u043f\u043e\u0434 \u0437\u0435\u043b\u044c\u0435\u043c \u0441\u043a\u043e\u0440\u043e\u0441\u0442\u0438", Boolean.TRUE}, {"moveFlip", "yzjxra", "\u0421\u0430\u043b\u044c\u0442\u043e (\u043f\u0440\u0438\u0441\u0435\u0441\u0442\u044c \u0432 \u043f\u0430\u0434\u0435\u043d\u0438\u0438)", Boolean.TRUE}, {"moveSit", "eeuspn", "\u0421\u0435\u0441\u0442\u044c (5 \u0441\u0435\u043a\u0443\u043d\u0434 \u043f\u0440\u0438\u0441\u0435\u0432, \u0432\u0437\u0433\u043b\u044f\u0434 \u0432\u043d\u0438\u0437)", Boolean.TRUE}, {"moveBucketClutch", "taekbc", "\u0421\u043f\u0430\u0441\u0435\u043d\u0438\u0435 \u0432\u0435\u0434\u0440\u043e\u043c \u0432\u043e\u0434\u044b", Boolean.TRUE}, {"moveBalance", "rwbslw", "\u0420\u0430\u0432\u043d\u043e\u0432\u0435\u0441\u0438\u0435 \u043d\u0430 \u0437\u0430\u0431\u043e\u0440\u0430\u0445 \u0438 \u0440\u0435\u0448\u0451\u0442\u043a\u0430\u0445", Boolean.TRUE}, {"moveClimb", "jwgzkw", "\u041b\u0430\u0437\u0430\u043d\u0438\u0435 \u043f\u043e \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0435", Boolean.TRUE}};
    public static final String[] HAND_SLIDERS = new String[]{"handX", "handY", "handZ", "handScaleX", "handScaleY", "handScaleZ", "handPitch", "handYaw", "handRoll"};

    private ActionsOptions() {
    }

    public static int moveCount() {
        return MOVES.length;
    }

    public static String moveId(int index) {
        return (String)MOVES[index][0];
    }

    public static String moveLabel(int index) {
        return (String)MOVES[index][2];
    }

    public static boolean moveDefault(int index) {
        return (Boolean)MOVES[index][3];
    }

    public static Map<String, String> packValues(ModuleState state) {
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        out.put(EXPERIENCE_SETTING, state.text(TEXTURES));
        for (String[] choice : CHOICES) {
            out.put(choice[1], state.text(choice[0]));
        }
        for (String[] toggle : TOGGLES) {
            out.put(toggle[1], state.bool(toggle[0]) ? "true" : "false");
        }
        ArrayList<String> moves = new ArrayList<String>();
        for (Object[] move : MOVES) {
            if (!state.bool((String)move[0])) continue;
            moves.add((String)move[1]);
        }
        out.put(MOVES_SETTING, moves.isEmpty() ? "none" : ActionsOptions.join(moves));
        return out;
    }

    public static float[] handValues(ModuleState state) {
        if (!state.bool(HANDS)) {
            return null;
        }
        float[] out = new float[HAND_SLIDERS.length];
        for (int i = 0; i < out.length; ++i) {
            int raw = state.integer(HAND_SLIDERS[i]);
            out[i] = i >= 3 && i < 6 ? (float)raw / 100.0f : (float)raw;
        }
        return out;
    }

    private static String join(List<String> parts) {
        StringBuilder out = new StringBuilder();
        for (String part : parts) {
            if (out.length() > 0) {
                out.append(',');
            }
            out.append(part);
        }
        return out.toString();
    }
}

