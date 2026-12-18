/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.inventory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.inventory.ItemRank;
import net.millida.core.hud.inventory.SlotView;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class InventorySorter {
    private static final int GUARD_PER_SLOT = 12;

    private InventorySorter() {
    }

    public static int[] plan(SlotView view, int[] region) {
        int n = region.length;
        if (n < 2 || view.handCount() > 0) {
            return null;
        }
        String[] kind = new String[n];
        int[] count = new int[n];
        int[] limit = new int[n];
        for (int i = 0; i < n; ++i) {
            if (!view.takes(region[i])) {
                return null;
            }
            kind[i] = view.empty(region[i]) ? "" : view.kind(region[i]);
            count[i] = view.empty(region[i]) ? 0 : view.count(region[i]);
            limit[i] = view.empty(region[i]) ? 0 : Math.max(1, view.limit(region[i]));
            for (int j = 0; j < n; ++j) {
                if (view.empty(region[i]) || view.accepts(region[j], region[i])) continue;
                return null;
            }
        }
        String[] want = new String[n];
        int[] wantCount = new int[n];
        InventorySorter.target(view, region, kind, count, limit, want, wantCount);
        ArrayList<Integer> clicks = new ArrayList<Integer>();
        if (!InventorySorter.replay(kind, count, limit, want, wantCount, clicks)) {
            return null;
        }
        int[] out = new int[clicks.size()];
        for (int i = 0; i < out.length; ++i) {
            out[i] = region[(Integer)clicks.get(i)];
        }
        return out.length == 0 ? null : out;
    }

    static void target(SlotView view, int[] region, String[] kind, int[] count, int[] limit, String[] want, int[] wantCount) {
        LinkedHashMap<String, int[]> totals = new LinkedHashMap<String, int[]>();
        LinkedHashMap<String, String> keys = new LinkedHashMap<String, String>();
        for (int i = 0; i < region.length; ++i) {
            if (kind[i].isEmpty()) continue;
            int[] total = (int[])totals.get(kind[i]);
            if (total == null) {
                total = new int[2];
                totals.put(kind[i], total);
                keys.put(kind[i], ItemRank.key(view.id(region[i]), view.traits(region[i]), view.label(region[i]), kind[i]));
            }
            total[0] = total[0] + count[i];
            total[1] = Math.max(total[1], limit[i]);
        }
        ArrayList order = new ArrayList(totals.keySet());
        final LinkedHashMap<String, String> sortKeys = keys;
        Collections.sort(order, new Comparator<String>(){

            @Override
            public int compare(String a, String b) {
                return ((String)sortKeys.get(a)).compareTo((String)sortKeys.get(b));
            }
        });
        Arrays.fill(want, "");
        Arrays.fill(wantCount, 0);
        int at = 0;
        for (Object eachIter : order) {
            String each = (String)eachIter;
            int put;
            int[] total = (int[])totals.get(each);
            for (int left = total[0]; left > 0 && at < want.length; left -= put, ++at) {
                put = Math.min(left, total[1]);
                want[at] = each;
                wantCount[at] = put;
            }
        }
    }

    private static boolean replay(String[] kind, int[] count, int[] limit, String[] want, int[] wantCount, List<Integer> clicks) {
        int n = kind.length;
        LinkedHashMap<String, Integer> caps = new LinkedHashMap<String, Integer>();
        for (int i = 0; i < n; ++i) {
            if (kind[i].isEmpty()) continue;
            Integer seen = (Integer)caps.get(kind[i]);
            caps.put(kind[i], seen == null ? limit[i] : Math.max(seen, limit[i]));
        }
        Hand hand = new Hand();
        int guard = n * 12;
        for (int p = 0; p < n; ++p) {
            if (kind[p].equals(want[p]) && count[p] == wantCount[p]) continue;
            if (want[p].isEmpty()) {
                if (kind[p].isEmpty()) continue;
                return false;
            }
            while (!kind[p].equals(want[p]) || count[p] != wantCount[p]) {
                if (--guard < 0) {
                    return false;
                }
                int have = kind[p].equals(want[p]) ? count[p] : 0;
                int s = InventorySorter.source(kind, count, want[p], wantCount[p] - have, p);
                if (s < 0) {
                    return false;
                }
                InventorySorter.click(kind, count, hand, s, clicks, caps);
                InventorySorter.click(kind, count, hand, p, clicks, caps);
                if (!hand.kind.isEmpty()) {
                    InventorySorter.click(kind, count, hand, s, clicks, caps);
                }
                if (hand.kind.isEmpty()) continue;
                return false;
            }
        }
        return hand.kind.isEmpty() && InventorySorter.matches(kind, count, want, wantCount);
    }

    private static boolean matches(String[] kind, int[] count, String[] want, int[] wantCount) {
        for (int i = 0; i < kind.length; ++i) {
            if (kind[i].equals(want[i]) && count[i] == wantCount[i]) continue;
            return false;
        }
        return true;
    }

    private static int source(String[] kind, int[] count, String wanted, int need, int p) {
        int best = -1;
        for (int s = p + 1; s < kind.length; ++s) {
            if (!kind[s].equals(wanted) || best >= 0 && !InventorySorter.better(count[s], count[best], need)) continue;
            best = s;
        }
        return best;
    }

    private static boolean better(int candidate, int held, int need) {
        boolean heldFits;
        boolean candidateFits = candidate <= need;
        boolean bl = heldFits = held <= need;
        if (candidateFits != heldFits) {
            return candidateFits;
        }
        return candidateFits ? candidate > held : candidate < held;
    }

    private static void click(String[] kind, int[] count, Hand hand, int slot, List<Integer> clicks, Map<String, Integer> caps) {
        clicks.add(slot);
        if (hand.kind.isEmpty()) {
            if (!kind[slot].isEmpty()) {
                hand.kind = kind[slot];
                hand.count = count[slot];
                kind[slot] = "";
                count[slot] = 0;
            }
            return;
        }
        if (kind[slot].isEmpty()) {
            kind[slot] = hand.kind;
            count[slot] = hand.count;
            hand.kind = "";
            hand.count = 0;
            return;
        }
        if (kind[slot].equals(hand.kind)) {
            int room = caps.get(hand.kind) - count[slot];
            int moved = Math.max(0, Math.min(room, hand.count));
            int n = slot;
            count[n] = count[n] + moved;
            hand.count -= moved;
            if (hand.count == 0) {
                hand.kind = "";
            }
            return;
        }
        String swapKind = kind[slot];
        int swapCount = count[slot];
        kind[slot] = hand.kind;
        count[slot] = hand.count;
        hand.kind = swapKind;
        hand.count = swapCount;
    }

    private static final class Hand {
        String kind = "";
        int count;

        private Hand() {
        }
    }
}

