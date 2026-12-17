/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_315
 *  net.minecraft.class_3675
 *  net.minecraft.class_3675$class_306
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.play.MacroScript;
import net.millida.mod.hud.HudVersion;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_3675;
import net.minecraft.class_746;

final class HudMacroKeys {
    private static final double TURN_SCALE = 0.15;
    private static final float FULL_TURN = 360.0f;
    private static final float HALF_TURN = 180.0f;
    private static class_304 holding;
    private static boolean pressedByMacro;

    private HudMacroKeys() {
    }

    static void press(class_310 client, MacroScript.Step step) {
        class_746 player = client.field_1724;
        if (player == null) {
            return;
        }
        class_315 options = client.field_1690;
        switch (step.action) {
            case DROP: {
                HudMacroKeys.click(options.field_1869);
                break;
            }
            case DROP_ALL: {
                if (player.method_7325()) break;
                HudVersion.dropStack(client, player);
                break;
            }
            case SLOT: {
                if (step.slot < 0 || step.slot >= options.field_1852.length) break;
                HudMacroKeys.click(options.field_1852[step.slot]);
                break;
            }
            case USE: {
                HudMacroKeys.click(options.field_1904);
                break;
            }
            case ATTACK: {
                HudMacroKeys.click(options.field_1886);
                break;
            }
            case LOOK: {
                HudMacroKeys.look(player, step.yaw, step.pitch);
                break;
            }
        }
    }

    static void hold(class_310 client, MacroScript.Action action) {
        class_304 wanted;
        class_304 class_3042 = wanted = action == null ? null : HudMacroKeys.mapping(client.field_1690, action);
        if (holding != null && holding != wanted) {
            HudMacroKeys.release(client);
        }
        if (wanted == null) {
            return;
        }
        if (holding == null) {
            holding = wanted;
            boolean bl = pressedByMacro = !wanted.method_1434();
        }
        if (!wanted.method_1434()) {
            wanted.method_23481(true);
        }
    }

    private static void release(class_310 client) {
        class_304 key = holding;
        holding = null;
        if (!pressedByMacro) {
            return;
        }
        pressedByMacro = false;
        boolean physical = HudMacroKeys.physicallyDown(client, key);
        key.method_23481(physical);
        if (!physical && key.method_1434()) {
            key.method_23481(true);
        }
    }

    private static class_304 mapping(class_315 options, MacroScript.Action action) {
        switch (action) {
            case JUMP: {
                return options.field_1903;
            }
            case SNEAK: {
                return options.field_1832;
            }
            case FORWARD: {
                return options.field_1894;
            }
            case BACK: {
                return options.field_1881;
            }
            case LEFT: {
                return options.field_1913;
            }
            case RIGHT: {
                return options.field_1849;
            }
        }
        return null;
    }

    private static void click(class_304 mapping) {
        class_304.method_1420((class_3675.class_306)class_3675.method_15981((String)mapping.method_1428()));
    }

    private static boolean physicallyDown(class_310 client, class_304 mapping) {
        class_3675.class_306 key = class_3675.method_15981((String)mapping.method_1428());
        String type = key.method_1442().name();
        return ("KEYSYM".equals(type) || "KEYBOARD".equals(type)) && HudVersion.keyDown(client, key.method_1444());
    }

    private static void look(class_746 player, float yaw, float pitch) {
        float yawTurn = HudMacroKeys.wrap(yaw - player.method_5705(1.0f));
        float pitchTurn = pitch - player.method_5695(1.0f);
        player.method_5872((double)yawTurn / 0.15, (double)pitchTurn / 0.15);
    }

    private static float wrap(float degrees) {
        float turned = degrees % 360.0f;
        if (turned >= 180.0f) {
            turned -= 360.0f;
        } else if (turned < -180.0f) {
            turned += 360.0f;
        }
        return turned;
    }
}

