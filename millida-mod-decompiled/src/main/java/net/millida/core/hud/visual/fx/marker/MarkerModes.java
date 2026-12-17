/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import java.util.HashMap;
import java.util.Map;
import net.millida.core.hud.visual.fx.marker.BlackHole;
import net.millida.core.hud.visual.fx.marker.Bloom;
import net.millida.core.hud.visual.fx.marker.Cards;
import net.millida.core.hud.visual.fx.marker.Chain;
import net.millida.core.hud.visual.fx.marker.ChainRing;
import net.millida.core.hud.visual.fx.marker.Constellation;
import net.millida.core.hud.visual.fx.marker.Crystals;
import net.millida.core.hud.visual.fx.marker.Garland;
import net.millida.core.hud.visual.fx.marker.GhostTrail;
import net.millida.core.hud.visual.fx.marker.Icons;
import net.millida.core.hud.visual.fx.marker.Jello;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.Pentagram;
import net.millida.core.hud.visual.fx.marker.Sakura;
import net.millida.core.hud.visual.fx.marker.Souls;
import net.millida.core.hud.visual.fx.marker.Spiral;
import net.millida.core.hud.visual.fx.marker.Swords;
import net.millida.core.hud.visual.fx.marker.Texture;
import net.millida.core.hud.visual.fx.marker.Triangle;
import net.millida.core.hud.visual.fx.marker.Vortex;

public final class MarkerModes {
    public static final String CRYSTALS = "crystals";
    public static final String CHAIN = "chain";
    public static final String CHAIN_RING = "chainRing";
    public static final String PENTAGRAM = "pentagram";
    public static final String SAKURA = "sakura";
    public static final String CONSTELLATION = "constellation";
    public static final String SWORDS = "swords";
    public static final String SOULS = "souls";
    public static final String VORTEX = "vortex";
    public static final String GARLAND = "garland";
    public static final String BLACK_HOLE = "blackHole";
    public static final String SPIRAL = "spiral";
    public static final String GHOST_TRAIL = "ghostTrail";
    public static final String TRIANGLE = "triangle";
    public static final String SKULL = "skull";
    public static final String CARDS = "cards";
    public static final String PIGS = "pigs";
    public static final String CAT = "cat";
    public static final String BLOOM = "bloom";
    public static final String JELLO = "jello";
    public static final String TEXTURE = "texture";
    public static final String TEXTURE_FALLBACK = "star";
    private final Map<String, MarkerMode> modes = new HashMap<String, MarkerMode>();

    public MarkerModes() {
        this.modes.put(CRYSTALS, new Crystals());
        this.modes.put(CHAIN, new Chain());
        this.modes.put(CHAIN_RING, new ChainRing());
        this.modes.put(PENTAGRAM, new Pentagram());
        this.modes.put(SAKURA, new Sakura());
        this.modes.put(CONSTELLATION, new Constellation());
        this.modes.put(SWORDS, new Swords());
        this.modes.put(SOULS, new Souls());
        this.modes.put(VORTEX, new Vortex());
        this.modes.put(GARLAND, new Garland());
        this.modes.put(BLACK_HOLE, new BlackHole());
        this.modes.put(SPIRAL, new Spiral());
        this.modes.put(GHOST_TRAIL, new GhostTrail());
        this.modes.put(TRIANGLE, new Triangle());
        this.modes.put(SKULL, new Icons(SKULL));
        this.modes.put(CARDS, new Cards());
        this.modes.put(PIGS, new Icons(PIGS));
        this.modes.put(CAT, new Icons(CAT));
        this.modes.put(BLOOM, new Bloom());
        this.modes.put(JELLO, new Jello());
        this.modes.put(TEXTURE, new Texture());
    }

    public MarkerMode find(String style) {
        return style == null ? null : this.modes.get(style);
    }

    public static String[] all() {
        return new String[]{CRYSTALS, CHAIN, CHAIN_RING, PENTAGRAM, SAKURA, CONSTELLATION, SWORDS, SOULS, VORTEX, GARLAND, BLACK_HOLE, SPIRAL, GHOST_TRAIL, TRIANGLE, SKULL, CARDS, PIGS, CAT, BLOOM, JELLO, TEXTURE};
    }

    public static String[] textures() {
        return Texture.choices();
    }

    public static String[] plus() {
        return new String[]{CHAIN, CHAIN_RING, PENTAGRAM, SAKURA, CONSTELLATION, SWORDS, VORTEX, GARLAND, BLACK_HOLE, GHOST_TRAIL, TRIANGLE, SKULL, CARDS, PIGS, CAT, BLOOM, JELLO, TEXTURE};
    }
}

