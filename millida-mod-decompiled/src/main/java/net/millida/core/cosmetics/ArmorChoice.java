/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import net.millida.core.cosmetics.ArmorPart;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;

public final class ArmorChoice {
    public static final String OFF = "off";
    public static final String ALL = "all";
    public static final String HELMET = "head";
    public static final String OWN_OPTION = "own";
    public static final String OTHERS_OPTION = "others";
    public static final String FIGHT_OPTION = "inFight";
    private static final Set<ArmorPart> EVERYTHING = Collections.unmodifiableSet(EnumSet.allOf(ArmorPart.class));
    private static final Set<ArmorPart> HEAD_ONLY = Collections.unmodifiableSet(EnumSet.of(ArmorPart.HEAD));

    private ArmorChoice() {
    }

    public static Set<ArmorPart> hidden(UUID id, long now) {
        if (id == null || !HudHooks.active("hide_armor")) {
            return Collections.emptySet();
        }
        ModuleState state = HudHooks.state("hide_armor");
        if (state == null) {
            return Collections.emptySet();
        }
        CosmeticVisibility visibility = CosmeticVisibility.get();
        boolean own = id.equals(visibility.self());
        boolean fighting = !own && visibility.fightingWith(id, now);
        return ArmorChoice.parts(state.text(own ? OWN_OPTION : OTHERS_OPTION), own, fighting, state.bool(FIGHT_OPTION));
    }

    public static Set<ArmorPart> parts(String mode, boolean own, boolean fighting, boolean showInFight) {
        if (!own && fighting && showInFight) {
            return Collections.emptySet();
        }
        if (ALL.equals(mode)) {
            return EVERYTHING;
        }
        if (HELMET.equals(mode)) {
            return HEAD_ONLY;
        }
        return Collections.emptySet();
    }
}

