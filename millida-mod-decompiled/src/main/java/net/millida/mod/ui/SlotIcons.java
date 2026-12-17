/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.ui;

import net.millida.core.cosmetics.CosmeticSlot;

final class SlotIcons {
    private SlotIcons() {
    }

    static String of(CosmeticSlot slot) {
        switch (slot) {
            case CAPE: {
                return "cape";
            }
            case HAT: {
                return "hat";
            }
            case HEAD: {
                return "crown";
            }
            case FACE: {
                return "glasses";
            }
            case EARS: {
                return "ear";
            }
            case BACK: {
                return "backpack";
            }
            case WINGS: {
                return "wings";
            }
            case SHOULDER: 
            case SHOULDERS: 
            case ARMS: 
            case HAND: {
                return "hand";
            }
            case WAIST: 
            case PANTS: 
            case SKIRT: {
                return "pants";
            }
            case TOP: {
                return "shirt";
            }
            case SHOES: 
            case FEET: {
                return "shoes";
            }
            case FULL_BODY: {
                return "body";
            }
            case ACCESSORY: {
                return "gem";
            }
            case ICON: {
                return "star";
            }
            case EFFECT: {
                return "zap";
            }
            case AURA: {
                return "sparkle";
            }
            case EMOTE: {
                return "smile";
            }
            case PET: {
                return "paw";
            }
            case SPRAY: {
                return "sticker";
            }
        }
        return "box";
    }
}

