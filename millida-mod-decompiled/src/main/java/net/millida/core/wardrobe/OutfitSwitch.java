/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.wardrobe;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.millida.core.MillidaCore;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.cosmetics.EquippedCosmetic;
import net.millida.core.cosmetics.Wardrobe;
import net.millida.core.hud.HudHooks;
import net.millida.core.platform.ModLogger;
import net.millida.core.wardrobe.AccountWardrobe;
import net.millida.core.wardrobe.AccountWardrobeService;
import net.millida.core.wardrobe.Outfits;

public final class OutfitSwitch {
    public static final long COOLDOWN_MILLIS = 1500L;
    private static volatile Wardrobe wardrobe;
    private static volatile MillidaCore core;
    private static long lastSwitch;

    private OutfitSwitch() {
    }

    public static void install(Wardrobe value, MillidaCore owner) {
        wardrobe = value;
        core = owner;
    }

    public static synchronized Result step(int direction, long now) {
        List<Outfits.Outfit> looks;
        Wardrobe dresser = wardrobe;
        MillidaCore source = core;
        UUID self = CosmeticVisibility.get().self();
        if (dresser == null || source == null || self == null) {
            return Result.NOT_READY;
        }
        if (now - lastSwitch < 1500L) {
            return Result.TOO_FAST;
        }
        if (!self.equals(dresser.owner())) {
            dresser.bind(self);
        }
        if ((looks = source.outfits().of(self)).isEmpty()) {
            return Result.NO_OUTFITS;
        }
        int next = OutfitSwitch.pick(looks, OutfitSwitch.current(looks, source, self), direction);
        Outfits.Outfit look = looks.get(next);
        if (dresser.wearOnly(look.pieces) < 0) {
            return Result.NOT_READY;
        }
        lastSwitch = now;
        OutfitSwitch.wearCape(source, look.cape);
        return Result.WORN;
    }

    public static synchronized Result wear(int index, long now) {
        Wardrobe dresser = wardrobe;
        MillidaCore source = core;
        UUID self = CosmeticVisibility.get().self();
        if (dresser == null || source == null || self == null) {
            return Result.NOT_READY;
        }
        if (now - lastSwitch < 1500L) {
            return Result.TOO_FAST;
        }
        if (!self.equals(dresser.owner())) {
            dresser.bind(self);
        }
        List<Outfits.Outfit> looks = source.outfits().of(self);
        if (index < 0 || index >= looks.size()) {
            return Result.NO_OUTFITS;
        }
        Outfits.Outfit look = looks.get(index);
        if (dresser.wearOnly(look.pieces) < 0) {
            return Result.NOT_READY;
        }
        lastSwitch = now;
        OutfitSwitch.wearCape(source, look.cape);
        return Result.WORN;
    }

    static int pick(List<Outfits.Outfit> looks, int current, int direction) {
        int size = looks.size();
        if (current < 0) {
            return direction < 0 ? size - 1 : 0;
        }
        int step = direction < 0 ? -1 : 1;
        return ((current + step) % size + size) % size;
    }

    private static int current(List<Outfits.Outfit> looks, MillidaCore source, UUID self) {
        AccountWardrobe.Cape active;
        CosmeticSet set = source.cosmetics().peek(self);
        ArrayList<Outfits.Piece> worn = new ArrayList<Outfits.Piece>();
        if (set != null) {
            for (EquippedCosmetic item : set.activeAt(System.currentTimeMillis())) {
                worn.add(new Outfits.Piece(item.itemId(), item.slot(), item.variant()));
            }
        }
        String cape = (active = source.account().activeCape()) == null ? "none" : active.key;
        for (int i = 0; i < looks.size(); ++i) {
            if (!Outfits.same(looks.get(i), cape, worn)) continue;
            return i;
        }
        return -1;
    }

    private static void wearCape(MillidaCore source, final String key) {
        String now;
        AccountWardrobe.Cape active = source.account().activeCape();
        String string = now = active == null ? "none" : active.key;
        if (key == null || key.equals(now)) {
            return;
        }
        AccountWardrobeService.Done report = new AccountWardrobeService.Done(){

            @Override
            public void done(boolean ok) {
                ModLogger logger = HudHooks.logger();
                if (!ok && logger != null) {
                    logger.warn("FabiClient: the outfit key could not change the cape to " + key);
                }
            }
        };
        if ("none".equals(key)) {
            source.account().takeOffCape(report);
            return;
        }
        for (AccountWardrobe.Cape cape : source.account().capes()) {
            if (!cape.key.equals(key) || cape.locked) continue;
            source.account().wearCape(cape, report);
            return;
        }
    }

    static {
        lastSwitch = -4611686018427387904L;
    }

    public static enum Result {
        WORN,
        NO_OUTFITS,
        NOT_READY,
        TOO_FAST;

    }
}

