/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 */
package net.millida.mod.ui;

import net.millida.core.cosmetics.CosmeticSlot;
import net.minecraft.class_2561;

public final class SlotNames {
    private SlotNames() {
    }

    public static String of(CosmeticSlot slot) {
        String key = "millida.slot." + slot.name();
        String said = class_2561.method_43471((String)key).getString();
        return said.equals(key) ? SlotNames.fallback(slot) : said;
    }

    private static String fallback(CosmeticSlot slot) {
        switch (slot) {
            case CAPE: {
                return "\u041f\u043b\u0430\u0449";
            }
            case HAT: {
                return "\u0428\u043b\u044f\u043f\u0430";
            }
            case HEAD: {
                return "\u0413\u043e\u043b\u043e\u0432\u0430";
            }
            case FACE: {
                return "\u041b\u0438\u0446\u043e";
            }
            case EARS: {
                return "\u0423\u0448\u0438";
            }
            case BACK: {
                return "\u0421\u043f\u0438\u043d\u0430";
            }
            case WINGS: {
                return "\u041a\u0440\u044b\u043b\u044c\u044f";
            }
            case SHOULDER: {
                return "\u041f\u043b\u0435\u0447\u043e";
            }
            case SHOULDERS: {
                return "\u041f\u043b\u0435\u0447\u0438";
            }
            case ARMS: {
                return "\u0420\u0443\u043a\u0438";
            }
            case HAND: {
                return "\u0420\u0443\u043a\u0430";
            }
            case WAIST: {
                return "\u041f\u043e\u044f\u0441";
            }
            case TOP: {
                return "\u0412\u0435\u0440\u0445";
            }
            case PANTS: {
                return "\u0428\u0442\u0430\u043d\u044b";
            }
            case SKIRT: {
                return "\u042e\u0431\u043a\u0430";
            }
            case SHOES: {
                return "\u041e\u0431\u0443\u0432\u044c";
            }
            case FEET: {
                return "\u041d\u043e\u0433\u0438";
            }
            case FULL_BODY: {
                return "\u041a\u043e\u0441\u0442\u044e\u043c";
            }
            case ACCESSORY: {
                return "\u0410\u043a\u0441\u0435\u0441\u0441\u0443\u0430\u0440";
            }
            case ICON: {
                return "\u0417\u043d\u0430\u0447\u043e\u043a";
            }
            case EFFECT: {
                return "\u042d\u0444\u0444\u0435\u043a\u0442";
            }
            case AURA: {
                return "\u0410\u0443\u0440\u0430";
            }
            case EMOTE: {
                return "\u042d\u043c\u043e\u0446\u0438\u044f";
            }
            case PET: {
                return "\u041f\u0438\u0442\u043e\u043c\u0435\u0446";
            }
            case SPRAY: {
                return "\u0421\u043f\u0440\u0435\u0439";
            }
        }
        return slot.key();
    }
}

