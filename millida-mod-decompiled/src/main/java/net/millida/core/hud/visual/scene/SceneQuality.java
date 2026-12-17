/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import java.util.Locale;
import net.millida.core.hud.setting.Labeled;

public enum SceneQuality implements Labeled
{
    LOW("\u041d\u0438\u0437\u043a\u043e\u0435", 30, 0.75f),
    MEDIUM("\u0421\u0440\u0435\u0434\u043d\u0435\u0435", 60, 1.0f),
    HIGH("\u0412\u044b\u0441\u043e\u043a\u043e\u0435", 60, 1.75f);

    private final String label;
    final int movingFps;
    final float scale;
    static final float MAX_PIXELS = 8294400.0f;

    private SceneQuality(String label, int movingFps, float scale) {
        this.label = label;
        this.movingFps = movingFps;
        this.scale = scale;
    }

    float scaleFor(int windowWidth, int windowHeight) {
        if (windowWidth <= 0 || windowHeight <= 0) {
            return this.scale;
        }
        float fit = (float)Math.sqrt(8294400.0f / ((float)windowWidth * (float)windowHeight));
        return Math.max(Math.min(this.scale, 1.0f), Math.min(this.scale, fit));
    }

    @Override
    public String label() {
        return this.label;
    }

    public static SceneQuality of(String stored) {
        for (SceneQuality each : SceneQuality.values()) {
            if (!each.name().toLowerCase(Locale.ROOT).equals(stored)) continue;
            return each;
        }
        return MEDIUM;
    }
}

