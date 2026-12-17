/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import java.util.Locale;
import net.millida.core.hud.setting.Labeled;

public enum SceneStyle implements Labeled
{
    CAVE("\u041f\u0435\u0449\u0435\u0440\u0430"),
    MOUNTAINS("\u0413\u043e\u0440\u044b"),
    OCEAN("\u041f\u043e\u0434 \u0432\u043e\u0434\u043e\u0439"),
    SAKURA("\u0421\u0430\u043a\u0443\u0440\u0430"),
    NETHER("\u041d\u0435\u0437\u0435\u0440"),
    WINTER("\u0417\u0438\u043c\u0430"),
    NIGHT_FOREST("\u041d\u043e\u0447\u043d\u043e\u0439 \u043b\u0435\u0441"),
    END("\u042d\u043d\u0434"),
    NEW_YEAR("\u041d\u043e\u0432\u044b\u0439 \u0433\u043e\u0434"),
    HALLOWEEN("\u0425\u044d\u043b\u043b\u043e\u0443\u0438\u043d"),
    AUTUMN("\u041e\u0441\u0435\u043d\u044c"),
    SPRING("\u0412\u0435\u0441\u043d\u0430"),
    WORLD("\u041c\u043e\u0439 \u043c\u0438\u0440"),
    WAVES("\u0412\u043e\u043b\u043d\u044b", true),
    SNOWFALL("\u0421\u043d\u0435\u0433\u043e\u043f\u0430\u0434", true){

        @Override
        public boolean plus() {
            return true;
        }
    }
    ,
    DUST("\u041f\u044b\u043b\u044c", true){

        @Override
        public boolean plus() {
            return true;
        }
    };

    private final String label;
    private final boolean flat;

    private SceneStyle(String label) {
        this(label, false);
    }

    private SceneStyle(String label, boolean flat) {
        this.label = label;
        this.flat = flat;
    }

    public boolean flat() {
        return this.flat;
    }

    @Override
    public String label() {
        return this.label;
    }

    public static SceneStyle of(String stored) {
        for (SceneStyle each : SceneStyle.values()) {
            if (!each.name().toLowerCase(Locale.ROOT).equals(stored)) continue;
            return each;
        }
        return CAVE;
    }
}

