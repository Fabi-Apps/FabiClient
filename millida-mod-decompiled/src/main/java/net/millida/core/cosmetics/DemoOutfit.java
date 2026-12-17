/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.millida.core.cosmetics.CosmeticCatalog;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.EmoteWheelSlots;
import net.millida.core.cosmetics.EquippedCosmetic;

public final class DemoOutfit {
    public static final String CROWN = "demo_crown";
    public static final String WINGS = "demo_wings_neon";
    public static final String BACKPACK = "millida_backpack";
    public static final String SCARF = "SCARF";
    public static final String PET = "demo_pet_bunny";
    public static final List<String> EMOTES = Collections.unmodifiableList(Arrays.asList("DAB", "BACKFLIP", "CLAP"));
    public static final long HOLD_MILLIS = 60000L;

    private DemoOutfit() {
    }

    public static boolean wanted(boolean demoSetting) {
        return demoSetting;
    }

    public static CosmeticSet set() {
        return new CosmeticSet(Arrays.asList(EquippedCosmetic.permanent(CROWN, CosmeticSlot.HAT, -1), EquippedCosmetic.permanent(WINGS, CosmeticSlot.WINGS, -1), EquippedCosmetic.permanent(BACKPACK, CosmeticSlot.BACK, -1), EquippedCosmetic.permanent(SCARF, CosmeticSlot.ACCESSORY, -1), EquippedCosmetic.permanent(PET, CosmeticSlot.PET, -1)));
    }

    public static List<String> wheel(List<String> codes, CosmeticCatalog catalog) {
        List<String> out = EmoteWheelSlots.normalise(codes);
        for (String emote : EMOTES) {
            if (out.contains(emote) || !out.contains("") || catalog == null || catalog.byId(emote) == null) continue;
            out = EmoteWheelSlots.remember(out, emote);
        }
        return out;
    }
}

