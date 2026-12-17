/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.photo;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.millida.core.MillidaCore;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.cosmetics.Wardrobe;
import net.millida.core.duo.DuoEmotes;

public final class PhotoPoses {
    private static volatile Player player;
    private static volatile Wardrobe wardrobe;
    private static volatile MillidaCore core;
    private static CosmeticItem current;
    private static long playedAt;

    private PhotoPoses() {
    }

    public static void install(Player value, Wardrobe dresser, MillidaCore owner) {
        player = value;
        wardrobe = dresser;
        core = owner;
    }

    public static boolean ready() {
        return player != null && wardrobe != null && core != null;
    }

    static List<CosmeticItem> owned() {
        ArrayList<CosmeticItem> out = new ArrayList<CosmeticItem>();
        Wardrobe dresser = wardrobe;
        MillidaCore source = core;
        if (dresser == null || source == null) {
            return out;
        }
        for (CosmeticItem item : source.catalog().inSlot(CosmeticSlot.EMOTE)) {
            if (DuoEmotes.isDuo(item.id()) || dresser.locked(item)) continue;
            out.add(item);
        }
        return out;
    }

    public static synchronized CosmeticItem step(int direction, long now) {
        List<CosmeticItem> poses;
        Player target = player;
        Wardrobe dresser = wardrobe;
        UUID self = CosmeticVisibility.get().self();
        if (target == null || dresser == null || self == null) {
            return null;
        }
        if (!self.equals(dresser.owner())) {
            dresser.bind(self);
        }
        if ((poses = PhotoPoses.owned()).isEmpty()) {
            return null;
        }
        int at = -1;
        for (int i = 0; current != null && i < poses.size(); ++i) {
            if (!poses.get(i).id().equals(current.id())) continue;
            at = i;
            break;
        }
        int next = at < 0 ? (direction >= 0 ? 0 : poses.size() - 1) : ((at + direction) % poses.size() + poses.size()) % poses.size();
        current = poses.get(next);
        playedAt = now;
        target.play(current);
        return current;
    }

    public static synchronized void repeat(long now, long everyMillis) {
        Player target = player;
        if (current == null || target == null || everyMillis <= 0L || now - playedAt < everyMillis) {
            return;
        }
        playedAt = now;
        target.play(current);
    }

    public static synchronized boolean posing() {
        return current != null;
    }

    public static synchronized void clear() {
        if (current == null) {
            return;
        }
        current = null;
        Player target = player;
        if (target != null) {
            target.stop();
        }
    }

    public static interface Player {
        public void play(CosmeticItem var1);

        public void stop();
    }
}

