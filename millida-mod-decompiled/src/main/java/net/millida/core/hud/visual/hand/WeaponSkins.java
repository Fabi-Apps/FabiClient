/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.hand;

import java.util.List;
import java.util.regex.Pattern;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.EquippedCosmetic;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.BodyGlowLook;

public final class WeaponSkins {
    public static final String NONE = "none";
    public static final String KATANA = "weapon_katana";
    public static final String SAKURA_KATANA = "weapon_sakura_katana";
    public static final String KARAMBIT = "weapon_karambit";
    public static final String NEON_SWORD = "weapon_neon_sword";
    public static final String BALISONG = "weapon_balisong";
    public static final String BAYONET = "weapon_bayonet";
    public static final String PREFIX = "weapon_";
    public static final String THEIRS = "theirs";
    public static final String MINE = "mine";
    public static final String OFF = "off";
    public static final String FRIENDS_OPTION = "friendsModel";
    public static final String OTHERS_OPTION = "othersModel";
    static final Pattern ID = Pattern.compile("weapon_[a-z0-9_]{1,40}");

    private WeaponSkins() {
    }

    public static String[] models() {
        return new String[]{NONE, "\u0421\u0432\u043e\u0439 \u043c\u0435\u0447", KATANA, "\u041a\u0430\u0442\u0430\u043d\u0430", SAKURA_KATANA, "\u0421\u0430\u043a\u0443\u0440\u0430-\u043a\u0430\u0442\u0430\u043d\u0430", KARAMBIT, "\u041a\u0435\u0440\u0430\u043c\u0431\u0438\u0442", NEON_SWORD, "\u041d\u0435\u043e\u043d\u043e\u0432\u044b\u0439 \u043c\u0435\u0447", BALISONG, "\u041d\u043e\u0436-\u0431\u0430\u0431\u043e\u0447\u043a\u0430", BAYONET, "\u0428\u0442\u044b\u043a-\u043d\u043e\u0436"};
    }

    public static String[] groupModels() {
        return new String[]{THEIRS, "\u0418\u0445 \u043e\u0431\u043b\u0438\u043a", MINE, "\u041a\u0430\u043a \u0443 \u0441\u0435\u0431\u044f", OFF, "\u0412\u044b\u043a\u043b", KATANA, "\u041a\u0430\u0442\u0430\u043d\u0430", SAKURA_KATANA, "\u0421\u0430\u043a\u0443\u0440\u0430-\u043a\u0430\u0442\u0430\u043d\u0430", KARAMBIT, "\u041a\u0435\u0440\u0430\u043c\u0431\u0438\u0442", NEON_SWORD, "\u041d\u0435\u043e\u043d\u043e\u0432\u044b\u0439 \u043c\u0435\u0447", BALISONG, "\u041d\u043e\u0436-\u0431\u0430\u0431\u043e\u0447\u043a\u0430", BAYONET, "\u0428\u0442\u044b\u043a-\u043d\u043e\u0436"};
    }

    public static boolean valid(String id) {
        return id != null && ID.matcher(id).matches();
    }

    public static String model(boolean self, String equipped) {
        return WeaponSkins.model(self, null, equipped);
    }

    public static String model(boolean self, String nick, String equipped) {
        ModuleState state;
        ModuleState moduleState = state = HudHooks.active("weapon_models") ? HudHooks.state("weapon_models") : null;
        if (state == null) {
            return null;
        }
        if (self) {
            String chosen = state.text("model");
            if (WeaponSkins.valid(chosen)) {
                return chosen;
            }
            return WeaponSkins.valid(equipped) ? equipped : null;
        }
        String chosen = state.text(BodyGlowLook.friend(nick) ? FRIENDS_OPTION : OTHERS_OPTION);
        if (OFF.equals(chosen)) {
            return null;
        }
        if (MINE.equals(chosen)) {
            String mine = state.text("model");
            return WeaponSkins.valid(mine) ? mine : null;
        }
        if (WeaponSkins.valid(chosen)) {
            return chosen;
        }
        return WeaponSkins.valid(equipped) ? equipped : null;
    }

    public static String equipped(List<EquippedCosmetic> worn) {
        if (worn == null) {
            return null;
        }
        for (EquippedCosmetic piece : worn) {
            if (piece.slot() != CosmeticSlot.HAND || !WeaponSkins.valid(piece.itemId())) continue;
            return piece.itemId();
        }
        return null;
    }

    public static boolean glowing(String model) {
        return model != null && model.contains("neon");
    }
}

