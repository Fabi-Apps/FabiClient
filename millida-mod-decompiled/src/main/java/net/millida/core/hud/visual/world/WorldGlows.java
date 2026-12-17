/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.world;

import java.util.List;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.VisualFrame;
import net.millida.core.hud.visual.fx.FxAmbient;
import net.millida.core.hud.visual.fx.FxGlows;
import net.millida.core.hud.visual.fx.FxPotions;

public final class WorldGlows {
    public static final String TINT_SOURCE = "source";
    public static final String BEAM_RARITY = "rarity";
    public static final String BEAM_OWN = "own";
    public static final String TIER_UNCOMMON = "uncommon";
    public static final String TIER_RARE = "rare";
    public static final String TIER_EPIC = "epic";

    private WorldGlows() {
    }

    public static void read(FxAmbient ambient, VisualFrame frame) {
        WorldGlows.lights(ambient.glows.lights);
        WorldGlows.beams(ambient.glows.beams);
        WorldGlows.crystals(ambient.glows.crystals);
        WorldGlows.potions(ambient.potions, frame);
    }

    static void lights(FxGlows.Lights lights) {
        ModuleState state = WorldGlows.state("dynamic_light");
        String tint = state == null ? "off" : state.text("tint");
        lights.on = TINT_SOURCE.equals(tint);
        if (lights.on) {
            lights.blocks = state.bool("tintBlocks");
            lights.strength = (float)state.integer("tintStrength") / 100.0f;
        }
    }

    static void beams(FxGlows.Beams beams) {
        ModuleState state = WorldGlows.state("item_physics");
        boolean bl = beams.on = state != null && state.bool("beam");
        if (!beams.on) {
            return;
        }
        beams.flash = state.bool("flash");
        beams.minTier = WorldGlows.tier(state.text("beamTier"));
        beams.ownColor = BEAM_OWN.equals(state.text("beamColor"));
        beams.look.set("", state.text("colorMode"), state.integer("color"), state.integer("color2"));
        beams.look.glow = (float)state.integer("glow") / 100.0f;
    }

    static int tier(String stored) {
        if (TIER_UNCOMMON.equals(stored)) {
            return 1;
        }
        return TIER_EPIC.equals(stored) ? 3 : 2;
    }

    static void crystals(FxGlows.Crystals crystals) {
        ModuleState state = WorldGlows.state("end_crystals");
        boolean bl = crystals.on = state != null;
        if (state == null) {
            return;
        }
        crystals.frame = state.bool("frame");
        crystals.look.set("", state.text("colorMode"), state.integer("color"), state.integer("color2"));
        crystals.look.glow = (float)state.integer("glow") / 100.0f;
    }

    static void potions(FxPotions potions, VisualFrame frame) {
        HudSnapshot game;
        ModuleState state = WorldGlows.state("effect_particles");
        potions.on = state != null;
        potions.clear();
        if (state == null) {
            return;
        }
        potions.shown = frame.thirdPerson || state.bool("firstPerson");
        potions.fromEyes = !frame.thirdPerson;
        potions.density = state.integer("density");
        potions.size = 0.5f + (float)state.integer("size") * 0.1f;
        potions.glow = (float)state.integer("glow") / 100.0f;
        Hud hud = HudHooks.hud();
        HudSnapshot hudSnapshot = game = hud == null ? null : hud.game();
        if (game == null) {
            return;
        }
        List<HudSnapshot.Effect> effects = game.effects();
        for (int i = 0; i < effects.size(); ++i) {
            HudSnapshot.Effect effect = effects.get(i);
            potions.add(effect.id, effect.amplifier);
        }
    }

    public static boolean replacesOwnSwirls() {
        return WorldGlows.state("effect_particles") != null;
    }

    public static boolean hideCrystalModel() {
        ModuleState state = WorldGlows.state("end_crystals");
        return state != null && state.bool("simple");
    }

    private static ModuleState state(String id) {
        return HudHooks.active(id) ? HudHooks.state(id) : null;
    }
}

