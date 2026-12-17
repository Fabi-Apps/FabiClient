/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.duo.DuoEmotes;

public final class EmoteWheelSlots {
    public static final int PLACES = 8;

    private EmoteWheelSlots() {
    }

    public static List<String> normalise(List<String> codes) {
        ArrayList<String> out = new ArrayList<String>(codes == null ? new ArrayList() : codes);
        for (int at = 0; at < out.size(); ++at) {
            if (out.get(at) != null && !DuoEmotes.isDuo((String)out.get(at))) continue;
            out.set(at, "");
        }
        while (out.size() < 8) {
            out.add("");
        }
        while (out.size() > 8) {
            out.remove(out.size() - 1);
        }
        return out;
    }

    public static List<String> put(List<String> codes, int index, String code) {
        List<String> out = EmoteWheelSlots.normalise(codes);
        if (index < 0 || index >= 8 || !EmoteWheelSlots.fits(code)) {
            return out;
        }
        for (int at = 0; at < 8; ++at) {
            if (!code.equals(out.get(at))) continue;
            out.set(at, "");
        }
        out.set(index, code);
        return out;
    }

    public static List<String> clear(List<String> codes, int index) {
        List<String> out = EmoteWheelSlots.normalise(codes);
        if (index >= 0 && index < 8) {
            out.set(index, "");
        }
        return out;
    }

    public static List<String> remember(List<String> codes, String code) {
        int at;
        List<String> out = EmoteWheelSlots.normalise(codes);
        if (!EmoteWheelSlots.fits(code) || out.contains(code)) {
            return out;
        }
        for (at = 0; at < 8; ++at) {
            if (!out.get(at).isEmpty()) continue;
            out.set(at, code);
            return out;
        }
        for (at = 1; at < 8; ++at) {
            out.set(at - 1, out.get(at));
        }
        out.set(7, code);
        return out;
    }

    public static boolean fits(String code) {
        return code != null && !code.trim().isEmpty() && !DuoEmotes.isDuo(code);
    }

    public static int placeOf(List<String> codes, String code) {
        if (code == null) {
            return 0;
        }
        int at = EmoteWheelSlots.normalise(codes).indexOf(code);
        return at < 0 ? 0 : at + 1;
    }
}

