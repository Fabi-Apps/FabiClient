/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.totem;

import java.util.Random;
import net.millida.core.hud.visual.TotemSkin;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.totem.ShieldDome;
import net.millida.core.hud.visual.fx.totem.SkinBurst;
import net.millida.core.hud.visual.fx.totem.TotemChains;
import net.millida.core.hud.visual.fx.totem.TotemJoker;
import net.millida.core.hud.visual.fx.totem.TotemPhoenix;
import net.millida.core.hud.visual.fx.totem.TotemSoul;
import net.millida.core.hud.visual.fx.totem.TotemSpot;
import net.millida.core.hud.visual.fx.totem.TotemWings;
import net.millida.core.sound.EffectSounds;

public final class TotemScenes {
    public static final String CLASSIC = "classic";
    public static final String SKIN = "skin";
    public static final String DOME = "dome";
    public static final String WINGS = "wings";
    public static final String PHOENIX = "phoenix";
    public static final String SOUL = "soul";
    public static final String CHAINS = "chains";
    public static final String JOKER = "joker";
    private final TotemSpot spot = new TotemSpot();
    private final SkinBurst skin = new SkinBurst();
    private final ShieldDome dome = new ShieldDome();
    private final TotemWings wings = new TotemWings();
    private final TotemPhoenix phoenix = new TotemPhoenix();
    private final TotemSoul soul = new TotemSoul();
    private final TotemChains chains = new TotemChains();
    private final TotemJoker joker = new TotemJoker();
    private boolean thirdPerson = true;

    public static String[] choices() {
        return new String[]{CLASSIC, "\u0412\u0441\u043f\u044b\u0448\u043a\u0430", SKIN, "\u0412\u0437\u0440\u044b\u0432 \u0432 \u0446\u0432\u0435\u0442 \u0441\u043a\u0438\u043d\u0430", DOME, "\u0429\u0438\u0442-\u043a\u0443\u043f\u043e\u043b", WINGS, "\u041a\u0440\u044b\u043b\u044c\u044f", PHOENIX, "\u0424\u0435\u043d\u0438\u043a\u0441", SOUL, "\u0414\u0443\u0448\u0430", CHAINS, "\u041e\u043a\u043e\u0432\u044b", JOKER, "\u0414\u0436\u043e\u043a\u0435\u0440"};
    }

    public static String[] plus() {
        return new String[]{SKIN, DOME, WINGS, PHOENIX, SOUL, CHAINS, JOKER};
    }

    public static boolean ownColors(String style) {
        return PHOENIX.equals(style) || SOUL.equals(style) || CHAINS.equals(style) || JOKER.equals(style);
    }

    public static boolean ownParticles(String style) {
        return PHOENIX.equals(style) || SOUL.equals(style);
    }

    public void view(boolean seenFromOutside) {
        this.thirdPerson = seenFromOutside;
    }

    public static String[] sounds() {
        return new String[]{"none", "\u0411\u0435\u0437 \u0437\u0432\u0443\u043a\u0430", "bell", "\u041a\u043e\u043b\u043e\u043a\u043e\u043b", "chime", "\u041f\u0435\u0440\u0435\u0437\u0432\u043e\u043d", "boom", "\u0412\u0437\u0440\u044b\u0432", "coin", "\u041c\u043e\u043d\u0435\u0442\u043a\u0430", "pop", "\u0425\u043b\u043e\u043f\u043e\u043a", "laser", "\u041b\u0430\u0437\u0435\u0440"};
    }

    public static String[] plusSounds() {
        return new String[]{"bell", "chime", "boom", "coin", "pop", "laser"};
    }

    public static void sound(String choice, float volume) {
        if (EffectSounds.killEvent(choice) != null) {
            EffectSounds.kill(choice, volume);
        } else if (EffectSounds.hitEvent(choice) != null) {
            EffectSounds.hit(choice, volume);
        }
    }

    public boolean play(FxPool pool, int limit, FxLook look, double x, double y, double z, float height, float bodyYaw, Random random, long now) {
        if (look.is(SKIN)) {
            int[] sprite = TotemSkin.recentSprite();
            if (sprite == null) {
                return false;
            }
            this.skin.play(pool, limit, look, this.spot.set(x, y, z, height, bodyYaw, look.size, now), sprite, random);
            return true;
        }
        if (look.is(DOME)) {
            this.dome.play(pool, limit, look, this.spot.set(x, y, z, height, bodyYaw, look.size, now));
            return true;
        }
        if (look.is(WINGS)) {
            this.wings.play(pool, limit, look, this.spot.set(x, y, z, height, bodyYaw, look.size, now));
            return true;
        }
        if (look.is(PHOENIX)) {
            this.phoenix.play(pool, limit, look, this.spot.set(x, y, z, height, bodyYaw, look.size, now), this.thirdPerson, random);
            return true;
        }
        if (look.is(SOUL)) {
            this.soul.play(pool, limit, look, this.spot.set(x, y, z, height, bodyYaw, look.size, now), this.thirdPerson, random);
            return true;
        }
        if (look.is(CHAINS)) {
            this.chains.play(pool, limit, look, this.spot.set(x, y, z, height, bodyYaw, look.size, now), random);
            return true;
        }
        if (look.is(JOKER)) {
            this.joker.play(pool, limit, look, this.spot.set(x, y, z, height, bodyYaw, look.size, now), random);
            return true;
        }
        return false;
    }
}

