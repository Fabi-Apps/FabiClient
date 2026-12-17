/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

import java.util.Random;
import net.millida.core.sound.GameSounds;

public final class WeatherSounds {
    static final float SHELTER = 0.45f;
    static final long FIRST_DELAY_MS = 600L;
    private static final WeatherSounds CLIENT = new WeatherSounds();
    private final Random random = new Random();
    private int season;
    private long nextMain;
    private long nextExtra;

    public static WeatherSounds client() {
        return CLIENT;
    }

    public synchronized void tick(int wanted, boolean sheltered, long now) {
        float room;
        if (wanted != this.season) {
            this.season = wanted;
            this.nextMain = now + 600L;
            this.nextExtra = now + 2400L;
        }
        if (this.season != 1 && this.season != 2 && this.season != 3) {
            return;
        }
        float f = room = sheltered ? 0.45f : 1.0f;
        if (now >= this.nextMain) {
            this.nextMain = now + this.main(room, now);
        }
        if (now >= this.nextExtra) {
            this.nextExtra = now + this.extra(room, now);
        }
    }

    private long main(float room, long now) {
        if (this.season == 1) {
            GameSounds.play("weather.blizzard", 0.75f * room, 0.7f + this.random.nextFloat() * 0.2f, now);
            return 4200L + (long)this.random.nextInt(2600);
        }
        if (this.season == 2) {
            GameSounds.play("weather.halloween", 0.5f * room, 0.8f + this.random.nextFloat() * 0.2f, now);
            return 12000L + (long)this.random.nextInt(12000);
        }
        GameSounds.play("weather.autumn", 0.55f * room, 0.9f + this.random.nextFloat() * 0.2f, now);
        return 5000L + (long)this.random.nextInt(4000);
    }

    private long extra(float room, long now) {
        if (this.season == 1) {
            GameSounds.play("weather.blizzard", 0.45f * room, 0.55f + this.random.nextFloat() * 0.1f, now);
            return 9000L + (long)this.random.nextInt(6000);
        }
        if (this.season == 2) {
            GameSounds.play("weather.bats", 0.22f * room, 0.9f + this.random.nextFloat() * 0.3f, now);
            return 6000L + (long)this.random.nextInt(8000);
        }
        GameSounds.play("weather.leaves", 0.2f * room, 1.0f + this.random.nextFloat() * 0.3f, now);
        return 3000L + (long)this.random.nextInt(4000);
    }
}

