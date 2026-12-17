/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package net.millida.mod.cosmetics;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import net.millida.core.cosmetics.ArmorPart;
import net.millida.core.cosmetics.CosmeticAccess;
import net.millida.core.cosmetics.CosmeticCodec;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.DemoOutfit;
import net.millida.core.cosmetics.EmoteWheelSlots;
import net.millida.mod.Millida;
import net.millida.mod.compat.Compat;
import net.minecraft.class_310;

public final class DemoWardrobe {
    public static final String CROWN_ID = "demo_crown";
    public static final String WINGS_ID = "demo_wings";
    public static final String NEON_ID = "demo_wings_neon";
    public static final String VIOLET_ID = "demo_wings_violet";
    public static final String ANGEL_ID = "demo_wings_angel";
    public static final String DEMON_ID = "millida_wings_demon";
    public static final String BACKPACK_ID = "millida_backpack";
    public static final String BACKPACK_DARK_ID = "millida_backpack_dark";
    public static final String BACKPACK_AMBER_ID = "millida_backpack_amber";
    public static final String BOOMBOX_ID = "millida_boombox";
    public static final String WATER_GLASSES_ID = "millida_water_glasses";
    public static final String PET_ID = "demo_pet_bunny";
    public static final String EMOTE_ID = "demo_emote_dab";
    public static final String BLOSSOM_ID = "demo_effect_blossom";
    public static final String HELMET_HIDING_ID = "demo_crown_no_helmet";
    static final int PET_FRAMES = 32;
    private static UUID applied;
    private static List<CosmeticItem> bundled;

    private DemoWardrobe() {
    }

    private static List<CosmeticItem> bundled() {
        if (bundled != null) {
            return bundled;
        }
        ArrayList<CosmeticItem> out = new ArrayList<CosmeticItem>();
        try {
            String json = Compat.readResource(Compat.id("millida", "demo-catalog.json"));
            if (json != null) {
                out.addAll(CosmeticCodec.parseCatalog(json));
            }
        }
        catch (LinkageError | RuntimeException absent) {
            Millida.platform().logger().debug("\u0412\u0441\u0442\u0440\u043e\u0435\u043d\u043d\u043e\u0433\u043e \u043d\u0430\u0431\u043e\u0440\u0430 \u043a\u043e\u0441\u043c\u0435\u0442\u0438\u043a\u0438 \u043d\u0435\u0442 \u0432 \u0441\u0431\u043e\u0440\u043a\u0435");
        }
        bundled = out;
        return out;
    }

    public static List<CosmeticItem> items() {
        ArrayList<CosmeticItem> out = new ArrayList<CosmeticItem>(DemoWardrobe.demo());
        out.addAll(DemoWardrobe.bundled());
        return out;
    }

    private static List<CosmeticItem> demo() {
        return List.of(new CosmeticItem(CROWN_ID, "\u041a\u043e\u0440\u043e\u043d\u0430", CosmeticSlot.HAT, "geometry.crown", null, "animation.crown.idle", CosmeticAccess.PLUS, false, -1, false), new CosmeticItem(WINGS_ID, "\u041a\u0440\u044b\u043b\u044c\u044f", CosmeticSlot.WINGS, "geometry.wings", null, "animation.wings.idle", CosmeticAccess.FREE, false, -1, false), new CosmeticItem(NEON_ID, "\u041d\u0435\u043e\u043d\u043e\u0432\u044b\u0435 \u043a\u0440\u044b\u043b\u044c\u044f", CosmeticSlot.WINGS, "geometry.wings_neon", null, null, CosmeticAccess.PLUS, false, -1, false), new CosmeticItem(VIOLET_ID, "\u0421\u0438\u0440\u0435\u043d\u0435\u0432\u044b\u0435 \u043a\u0440\u044b\u043b\u044c\u044f", CosmeticSlot.WINGS, "geometry.wings_violet", null, null, CosmeticAccess.PLUS, false, -1, false), new CosmeticItem(ANGEL_ID, "\u041a\u0440\u044b\u043b\u044c\u044f \u0430\u043d\u0433\u0435\u043b\u0430", CosmeticSlot.WINGS, "geometry.wings_angel", null, "animation.angel_wings.idle", CosmeticAccess.FREE, false, -1, false), new CosmeticItem(DEMON_ID, "\u0414\u0435\u043c\u043e\u043d\u0438\u0447\u0435\u0441\u043a\u0438\u0435 \u043a\u0440\u044b\u043b\u044c\u044f", CosmeticSlot.WINGS, "geometry.wings_demon", null, null, CosmeticAccess.FREE, false, -1, false), new CosmeticItem(BACKPACK_ID, "\u0420\u044e\u043a\u0437\u0430\u043a", CosmeticSlot.BACK, "geometry.backpack", null, null, CosmeticAccess.FREE, false, -1, false), new CosmeticItem(BACKPACK_DARK_ID, "\u0422\u0451\u043c\u043d\u044b\u0439 \u0440\u044e\u043a\u0437\u0430\u043a", CosmeticSlot.BACK, "geometry.backpack_dark", null, null, CosmeticAccess.FREE, false, -1, false), new CosmeticItem(BACKPACK_AMBER_ID, "\u042f\u043d\u0442\u0430\u0440\u043d\u044b\u0439 \u0440\u044e\u043a\u0437\u0430\u043a", CosmeticSlot.BACK, "geometry.backpack_amber", null, null, CosmeticAccess.FREE, false, -1, false), new CosmeticItem(BOOMBOX_ID, "\u0411\u0443\u043c\u0431\u043e\u043a\u0441", CosmeticSlot.BACK, "geometry.boombox", null, null, CosmeticAccess.FREE, false, -1, false), new CosmeticItem(WATER_GLASSES_ID, "\u0412\u043e\u0434\u043d\u044b\u0435 \u043e\u0447\u043a\u0438", CosmeticSlot.FACE, "geometry.water_glasses", null, null, CosmeticAccess.FREE, false, -1, false), new CosmeticItem(PET_ID, "\u041a\u0440\u043e\u043b\u0438\u043a", CosmeticSlot.PET, "geometry.pet_bunny", null, null, null, CosmeticAccess.FREE, false, -1, false, null, null, null, null, null, 32), new CosmeticItem(EMOTE_ID, "\u0414\u0430\u0431", CosmeticSlot.EMOTE, "geometry.emote_dab", null, "animation.steve.dab", CosmeticAccess.FREE, false, -1, false), new CosmeticItem(HELMET_HIDING_ID, "\u041a\u043e\u0440\u043e\u043d\u0430 \u0432\u043c\u0435\u0441\u0442\u043e \u0448\u043b\u0435\u043c\u0430", CosmeticSlot.HAT, "geometry.crown", null, null, "animation.crown.idle", CosmeticAccess.FREE, false, -1, true, null, null, null, EnumSet.of(ArmorPart.HEAD), null, 1), new CosmeticItem(BLOSSOM_ID, "\u041b\u0435\u043f\u0435\u0441\u0442\u043a\u0438", CosmeticSlot.EFFECT, "geometry.effect_blossom", null, "animation.cherry_blossom_particles.emitter", CosmeticAccess.FREE, false, -1, false));
    }

    public static void tick() {
        if (!Millida.started()) {
            return;
        }
        if (!DemoOutfit.wanted(Millida.settings().demoCosmetics())) {
            return;
        }
        if (DemoWardrobe.bundled().isEmpty()) {
            return;
        }
        Millida.core().catalog().addMissing(DemoWardrobe.items());
        class_310 client = class_310.method_1551();
        if (client.field_1724 == null) {
            applied = null;
            return;
        }
        UUID self = client.field_1724.method_5667();
        Millida.core().cosmetics().hold(self, 60000L);
        if (self.equals(applied)) {
            return;
        }
        Millida.core().cosmetics().accept(self, DemoOutfit.set());
        List<String> wheel = DemoOutfit.wheel(Millida.settings().emoteWheel(), Millida.core().catalog());
        if (!wheel.equals(EmoteWheelSlots.normalise(Millida.settings().emoteWheel()))) {
            Millida.settings().emoteWheel(wheel);
            Millida.saveSettings();
        }
        applied = self;
        Millida.platform().logger().info("Demo wardrobe applied to " + client.field_1724.method_7334().name());
    }

    public static void reset() {
        applied = null;
    }
}

