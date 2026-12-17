/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.party;

import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.text.SafeText;

public final class PartyLook {
    public static final int NAME_MAX = 24;
    public static final String[] ICONS = new String[]{"shield", "flag", "crown", "zap", "star", "heart", "flame", "gem", "hammer"};
    public static final int[] COLOURS = new int[]{-30148, -10566067, -11563521, -7709450, -2537857, -2055640, -13650520, -1750963};
    public final String name;
    public final String icon;
    public final int colour;
    public final boolean open;

    public PartyLook(String name, String icon, int colour, boolean open) {
        this.name = PartyLook.units(SafeText.clean(name, 24).trim());
        this.icon = PartyLook.knownIcon(icon) ? icon : ICONS[0];
        this.colour = PartyLook.knownColour(colour) ? colour : COLOURS[0];
        this.open = open;
    }

    static PartyLook of(JsonValue party) {
        boolean anyColour;
        if (!party.isObject()) {
            return null;
        }
        String name = party.get("name").asString(null);
        String icon = party.get("icon").asString(null);
        JsonValue rgb = party.get("color");
        JsonValue open = party.get("open");
        int colour = rgb.isNumber() ? 0xFF000000 | rgb.asInt(0) & 0xFFFFFF : 0;
        boolean anyName = name != null && !SafeText.clean(name, 24).trim().isEmpty();
        boolean anyIcon = PartyLook.knownIcon(icon);
        boolean bl = anyColour = rgb.isNumber() && PartyLook.knownColour(colour);
        if (!(anyName || anyIcon || anyColour || open.isBoolean())) {
            return null;
        }
        return new PartyLook(anyName ? name : "", icon, colour, open.asBoolean(false));
    }

    public String body() {
        return "{\"name\":" + (this.name.isEmpty() ? "null" : "\"" + Json.escape(this.name) + "\"") + ",\"icon\":\"" + Json.escape(this.icon) + "\",\"color\":" + (this.colour & 0xFFFFFF) + ",\"open\":" + this.open + "}";
    }

    static String units(String text) {
        if (text.length() <= 24) {
            return text;
        }
        int end = Character.isHighSurrogate(text.charAt(23)) ? 23 : 24;
        return text.substring(0, end).trim();
    }

    static boolean knownIcon(String icon) {
        for (String each : ICONS) {
            if (!each.equals(icon)) continue;
            return true;
        }
        return false;
    }

    static boolean knownColour(int colour) {
        for (int each : COLOURS) {
            if (each != colour) continue;
            return true;
        }
        return false;
    }
}

