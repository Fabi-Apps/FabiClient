/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.social.graffiti;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleState;
import net.millida.core.social.graffiti.Spray;
import net.millida.core.social.graffiti.SprayArt;
import net.millida.core.social.graffiti.SprayBoard;

public final class SprayActions {
    public static final double REACH = 5.0;
    public static final String ART_OPTION = "art";

    private SprayActions() {
    }

    public static List<SprayArt> wheel() {
        ArrayList<SprayArt> out = new ArrayList<SprayArt>(SprayArt.builtIns());
        for (SprayArt known : SprayBoard.client().known()) {
            if (SprayArt.builtIn(known.id()) != null) continue;
            out.add(known);
        }
        return out;
    }

    public static boolean ready() {
        return HudHooks.active("graffiti");
    }

    public static boolean locked(SprayArt art) {
        return art != null && art.plus() && !HudHooks.plus();
    }

    public static Result spray(String artId, boolean fromMenu) {
        Hud hud;
        if (!SprayActions.ready()) {
            return Result.MODULE_OFF;
        }
        SprayArt art = SprayBoard.client().artOf(artId);
        if (art == null || SprayActions.locked(art)) {
            return Result.LOCKED;
        }
        ModuleState state = HudHooks.state("graffiti");
        if (state != null && SprayArt.builtIn(art.id()) != null) {
            state.set(ART_OPTION, art.id());
        }
        if ((hud = HudHooks.hud()) == null) {
            return Result.NO_SURFACE;
        }
        HudSnapshot game = hud.game();
        if (!game.inWorld || game.screenOpen && !fromMenu || game.surfaceDistance <= 0.0 || game.surfaceDistance > 5.0) {
            return Result.NO_SURFACE;
        }
        long now = System.currentTimeMillis();
        Spray placed = Spray.onFace(CosmeticVisibility.get().self(), art.id(), game.dimension, game.surfaceX, game.surfaceY, game.surfaceZ, game.surfaceNormalX, game.surfaceNormalY, game.surfaceNormalZ, game.yaw, now);
        if (placed == null) {
            placed = Spray.aimed(CosmeticVisibility.get().self(), art.id(), game.dimension, game.x, game.y + 1.62, game.z, game.yaw, game.pitch, game.surfaceDistance, now);
        }
        if (placed == null) {
            return Result.NO_SURFACE;
        }
        return SprayBoard.client().placeOwn(placed, now) ? Result.SPRAYED : Result.TOO_FAST;
    }

    public static enum Result {
        SPRAYED,
        MODULE_OFF,
        LOCKED,
        NO_SURFACE,
        TOO_FAST;

    }
}

