/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.EmoteWheelSlots;
import net.millida.mod.Millida;

public final class EmoteWheel {
    public static final int PLACES = 8;
    private static int waiting = -1;

    private EmoteWheel() {
    }

    public static List<String> codes() {
        return EmoteWheelSlots.normalise(Millida.settings().emoteWheel());
    }

    public static CosmeticItem[] places() {
        List<String> codes = EmoteWheel.codes();
        CosmeticItem[] out = new CosmeticItem[8];
        for (int at = 0; at < 8; ++at) {
            String code = codes.get(at);
            out[at] = code.isEmpty() ? null : Millida.core().catalog().byId(code);
        }
        return out;
    }

    public static List<CosmeticItem> items() {
        ArrayList<CosmeticItem> out = new ArrayList<CosmeticItem>();
        for (CosmeticItem item : EmoteWheel.places()) {
            if (item == null) continue;
            out.add(item);
        }
        return out;
    }

    public static void put(int index, String code) {
        EmoteWheel.save(EmoteWheelSlots.put(Millida.settings().emoteWheel(), index, code));
    }

    public static void clearPlace(int index) {
        EmoteWheel.save(EmoteWheelSlots.clear(Millida.settings().emoteWheel(), index));
    }

    public static void remember(String code) {
        EmoteWheel.save(EmoteWheelSlots.remember(Millida.settings().emoteWheel(), code));
    }

    public static void adoptWorn() {
        String code = Millida.wardrobe().emoteToAdopt();
        if (code != null) {
            EmoteWheel.remember(code);
        }
    }

    public static int placeOf(String code) {
        return EmoteWheelSlots.placeOf(Millida.settings().emoteWheel(), code);
    }

    public static void fillFrom(int index) {
        waiting = index < 0 || index >= 8 ? -1 : index;
    }

    public static int pending() {
        return waiting;
    }

    public static void pendingDone() {
        waiting = -1;
    }

    private static void save(List<String> codes) {
        Millida.settings().emoteWheel(codes);
        Millida.saveSettings();
    }
}

