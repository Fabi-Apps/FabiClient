/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.kill.Angel;
import net.millida.core.hud.visual.fx.kill.Blood;
import net.millida.core.hud.visual.fx.kill.Combo;
import net.millida.core.hud.visual.fx.kill.Flame;
import net.millida.core.hud.visual.fx.kill.Freeze;
import net.millida.core.hud.visual.fx.kill.Galaxy;
import net.millida.core.hud.visual.fx.kill.GlacialVerdict;
import net.millida.core.hud.visual.fx.kill.Glitch;
import net.millida.core.hud.visual.fx.kill.HellfireScythe;
import net.millida.core.hud.visual.fx.kill.KillScene;
import net.millida.core.hud.visual.fx.kill.KillSpot;
import net.millida.core.hud.visual.fx.kill.MillaPillar;
import net.millida.core.hud.visual.fx.kill.PixelDecay;
import net.millida.core.hud.visual.fx.kill.Prison;
import net.millida.core.hud.visual.fx.kill.Ragdolls;
import net.millida.core.hud.visual.fx.kill.Rift;
import net.millida.core.hud.visual.fx.kill.RingFlash;
import net.millida.core.hud.visual.fx.kill.Salute;
import net.millida.core.hud.visual.fx.kill.SharkAttack;
import net.millida.core.hud.visual.fx.kill.Singularity;
import net.millida.core.hud.visual.fx.kill.Snap;
import net.millida.core.hud.visual.fx.kill.SoulCrystal;
import net.millida.core.hud.visual.fx.kill.Spark;
import net.millida.core.hud.visual.fx.kill.Storm;
import net.millida.core.hud.visual.fx.kill.TentacleGrasp;
import net.millida.core.hud.visual.fx.kill.ThunderCloud;
import net.millida.core.hud.visual.fx.kill.Tombstone;
import net.millida.core.hud.visual.fx.kill.Waves;

public final class KillScenes {
    public static final String PIXELS = "pixels";
    public static final String GLITCH = "glitch";
    public static final String TOMBSTONE = "tombstone";
    public static final String SNAP = "snap";
    public static final String ANGEL = "angel";
    public static final String RING_FLASH = "ringFlash";
    public static final String BLOOD = "blood";
    public static final String STORM = "storm";
    public static final String RAGDOLL = "ragdoll";
    public static final String SALUTE = "salute";
    public static final String WAVES = "waves";
    public static final String GALAXY = "galaxy";
    public static final String FREEZE = "freeze";
    public static final String FLAME = "flame";
    public static final String COMBO = "combo";
    public static final String SHARK = "shark";
    public static final String TENTACLES = "tentacles";
    public static final String THUNDER = "thunderCloud";
    public static final String HELLFIRE = "hellfire";
    public static final String GLACIAL = "glacial";
    public static final String SOUL_CRYSTAL = "soulCrystal";
    public static final String SINGULARITY = "singularity";
    public static final String PRISON = "prison";
    public static final String SPARK = "spark";
    public static final String MILLA_PILLAR = "millaPillar";
    public static final String RIFT = "rift";
    private final Map<String, KillScene> scenes = new HashMap<String, KillScene>();
    private final KillSpot spot = new KillSpot();

    public KillScenes() {
        this.scenes.put(PIXELS, new PixelDecay());
        this.scenes.put(GLITCH, new Glitch());
        this.scenes.put(TOMBSTONE, new Tombstone());
        this.scenes.put(SNAP, new Snap());
        this.scenes.put(ANGEL, new Angel());
        this.scenes.put(RING_FLASH, new RingFlash());
        this.scenes.put(BLOOD, new Blood());
        this.scenes.put(STORM, new Storm());
        this.scenes.put(SALUTE, new Salute());
        this.scenes.put(WAVES, new Waves());
        this.scenes.put(GALAXY, new Galaxy());
        this.scenes.put(FREEZE, new Freeze());
        this.scenes.put(FLAME, new Flame());
        this.scenes.put(COMBO, new Combo());
        this.scenes.put(SHARK, new SharkAttack());
        this.scenes.put(TENTACLES, new TentacleGrasp());
        this.scenes.put(THUNDER, new ThunderCloud());
        this.scenes.put(HELLFIRE, new HellfireScythe());
        this.scenes.put(GLACIAL, new GlacialVerdict());
        this.scenes.put(SOUL_CRYSTAL, new SoulCrystal());
        this.scenes.put(SINGULARITY, new Singularity());
        this.scenes.put(PRISON, new Prison());
        this.scenes.put(SPARK, new Spark());
        this.scenes.put(MILLA_PILLAR, new MillaPillar());
        this.scenes.put(RIFT, new Rift());
    }

    public boolean play(FxPool pool, int limit, FxLook look, double x, double y, double z, float height, float viewX, float viewZ, Random random, long now) {
        this.spot.set(x, y, z, height, viewX, viewZ, look.size, now);
        this.spot.entity = look.entity;
        if (look.is(RAGDOLL)) {
            if (!(look.player && Ragdolls.client().available(System.currentTimeMillis()) && Ragdolls.client().start(look.entity, look, this.spot))) {
                this.scenes.get(PIXELS).play(pool, limit, look, this.spot, random);
            }
            return true;
        }
        KillScene scene = this.scenes.get(look.style);
        if (scene == null) {
            return false;
        }
        scene.play(pool, limit, look, this.spot, random);
        return true;
    }

    public static String[] all() {
        return new String[]{PIXELS, GLITCH, TOMBSTONE, SNAP, ANGEL, RING_FLASH, BLOOD, STORM, RAGDOLL, SALUTE, WAVES, GALAXY, FREEZE, FLAME, COMBO, SHARK, TENTACLES, THUNDER, HELLFIRE, GLACIAL, SOUL_CRYSTAL, SINGULARITY, PRISON};
    }

    public static String[] plus() {
        return new String[]{SHARK, TENTACLES, THUNDER, HELLFIRE, GLACIAL, SOUL_CRYSTAL, SINGULARITY, PRISON};
    }
}

