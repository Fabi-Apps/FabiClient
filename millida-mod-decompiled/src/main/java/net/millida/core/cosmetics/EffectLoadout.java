/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.millida.core.MillidaCore;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.cosmetics.EquippedCosmetic;
import net.millida.core.hud.HudHooks;

public final class EffectLoadout {
    private static final List<String> KILL = Arrays.asList("lightning", "burst", "confetti", "shards", "pillar", "ringFlash", "frag", "glitch", "soul", "snap", "blood", "pixels", "tombstone", "storm", "ragdoll", "angel", "salute", "waves", "galaxy", "freeze", "flame", "combo", "spark", "millaPillar", "rift");
    private static final List<String> AURA = Arrays.asList("spiral", "rings", "orbit", "hearts", "star", "tornado", "halo", "hat", "tentacles", "wings", "ghostHat");
    private static final List<String> STREAK = Arrays.asList("pixel", "flame", "gold", "legend");
    private static final List<String> TRAIL = Arrays.asList("fire", "ice", "toxic", "void", "rainbow");
    private static final List<String> JUMP = Arrays.asList("runes", "runesFlame", "runesFrost", "runesToxic", "runesVoid");
    private static final List<String> WAKE = Arrays.asList("fireTail");
    private static volatile MillidaCore core;

    private EffectLoadout() {
    }

    public static void install(MillidaCore owner) {
        core = owner;
    }

    private static List<String> sold(Kind kind) {
        switch (kind.ordinal()) {
            case 0: {
                return KILL;
            }
            case 1: {
                return AURA;
            }
            case 2: {
                return STREAK;
            }
            case 4: {
                return JUMP;
            }
            case 5: {
                return WAKE;
            }
        }
        return TRAIL;
    }

    public static String styleOf(Kind kind, EquippedCosmetic worn, long now) {
        if (worn == null || worn.slot() != kind.slot || !worn.activeAt(now)) {
            return null;
        }
        String id = worn.itemId();
        if (!id.regionMatches(true, 0, kind.prefix, 0, kind.prefix.length())) {
            return null;
        }
        String name = id.substring(kind.prefix.length());
        for (String style : EffectLoadout.sold(kind)) {
            if (!style.equalsIgnoreCase(name)) continue;
            return style;
        }
        return null;
    }

    public static String resolve(Kind kind, String saved, EquippedCosmetic worn, boolean plus, long now) {
        String bought = EffectLoadout.styleOf(kind, worn, now);
        if (bought != null) {
            return bought;
        }
        if (!plus) {
            return null;
        }
        return saved == null || saved.isEmpty() ? kind.fallback() : saved;
    }

    public static String worn(Kind kind) {
        return EffectLoadout.wornStyle(kind);
    }

    private static String wornStyle(Kind kind) {
        MillidaCore source = core;
        EquippedCosmetic worn = null;
        UUID self = CosmeticVisibility.get().self();
        if (source != null && self != null) {
            CosmeticSet set = source.cosmetics().peek(self);
            worn = set == null ? null : set.at(kind.slot);
        }
        return EffectLoadout.styleOf(kind, worn, System.currentTimeMillis());
    }

    public static String style(Kind kind, String saved) {
        MillidaCore source = core;
        EquippedCosmetic worn = null;
        UUID self = CosmeticVisibility.get().self();
        if (source != null && self != null) {
            CosmeticSet set = source.cosmetics().peek(self);
            worn = set == null ? null : set.at(kind.slot);
        }
        return EffectLoadout.resolve(kind, saved, worn, HudHooks.realPlus(), System.currentTimeMillis());
    }

    public static enum Kind {
        KILL_EFFECT(CosmeticSlot.KILL_FX, "FX_KILL_", "lightning"),
        AURA(CosmeticSlot.AURA_FX, "FX_AURA_", "spiral"),
        STREAK_BANNER(CosmeticSlot.STREAK_FX, "FX_STREAK_", "classic"),
        SWING_TRAIL(CosmeticSlot.TRAIL_FX, "FX_TRAIL_", "rarity"),
        JUMP_CIRCLE(CosmeticSlot.JUMP_FX, "FX_JUMP_", "runes"),
        WAKE_TRAIL(CosmeticSlot.WAKE_FX, "FX_WAKE_", "fireTail");

        final CosmeticSlot slot;
        final String prefix;
        final String fallback;

        private Kind(CosmeticSlot slot, String prefix, String fallback) {
            this.slot = slot;
            this.prefix = prefix;
            this.fallback = fallback;
        }

        public CosmeticSlot slot() {
            return this.slot;
        }

        public String fallback() {
            return this.fallback;
        }
    }
}

