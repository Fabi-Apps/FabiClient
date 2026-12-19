/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.world;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;

@ModuleInfo(id="weather", name="\u041f\u043e\u0433\u043e\u0434\u0430", description="\u0421\u0432\u043e\u0451 \u0432\u0440\u0435\u043c\u044f \u0441\u0443\u0442\u043e\u043a \u0438 \u043f\u043e\u0433\u043e\u0434\u0430 \u0442\u043e\u043b\u044c\u043a\u043e \u0443 \u0432\u0430\u0441: \u0441\u0435\u0440\u0432\u0435\u0440 \u0438 \u0434\u0440\u0443\u0433\u0438\u0435 \u043d\u0435 \u043c\u0435\u043d\u044f\u044e\u0442\u0441\u044f", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="clear_weather")
public final class Weather
extends HudModule {
    public static final String TIME = "time";
    public static final String HOUR = "hour";
    public static final String SKY = "weather";
    public static final String LOOK = "look";
    public static final int DEFAULT_HOUR = 12;
    private static final List<String> PARTS = Collections.unmodifiableList(Arrays.asList("time_changer", "clear_weather"));
    final ModeSetting<Time> time = this.mode("time", "\u0412\u0440\u0435\u043c\u044f \u0441\u0443\u0442\u043e\u043a", Time.class, Time.SERVER);
    final IntSetting hour = this.slider("hour", "\u0427\u0430\u0441", 0, 23, 1, 12, ":00");
    final ModeSetting<Sky> sky = this.mode("weather", "\u041f\u043e\u0433\u043e\u0434\u0430", Sky.class, Sky.CLEAR);
    final ModeSetting<Look> look = this.mode("look", "\u0412\u0438\u0434", Look.class, Look.NORMAL);
    final BoolSetting wet = this.bool("wet", "\u041c\u043e\u043a\u0440\u044b\u0439 \u043c\u0438\u0440", false);
    final IntSetting wetStrength = this.slider("wet_strength", "\u0421\u0438\u043b\u0430 \u043e\u0442\u0440\u0430\u0436\u0435\u043d\u0438\u0439", 10, 100, 10, 60, "%");
    final ChoiceSetting wetFinish = this.choice("wet_finish", "\u041f\u043e\u043a\u0440\u044b\u0442\u0438\u0435", "puddles", "puddles", "\u041b\u0443\u0436\u0438", "gloss", "\u0413\u043b\u044f\u043d\u0435\u0446").plus("gloss");
    final IntSetting wetPuddles = this.slider("wet_puddles", "\u041b\u0443\u0436\u0438", 0, 100, 10, 50, "%");
    final BoolSetting water = this.bool("water_reflections", "\u041e\u0442\u0440\u0430\u0436\u0435\u043d\u0438\u044f \u0432 \u0432\u043e\u0434\u0435", false);
    final IntSetting waterStrength = this.slider("water_strength", "\u0421\u0438\u043b\u0430 \u043e\u0442\u0440\u0430\u0436\u0435\u043d\u0438\u0439 \u0432\u043e\u0434\u044b", 10, 100, 10, 70, "%");

    public Weather() {
        final Callable<Boolean> lookProvided = HudHooks.whenProvided("visual.weather_look");
        this.look.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() throws Exception {
                return (Boolean)lookProvided.call() != false && !Weather.this.sky.is(Sky.CLEAR) && !((Sky)Weather.this.sky.get()).seasonal();
            }
        });
        final Callable<Boolean> wetProvided = HudHooks.whenProvided("visual.wet_world");
        final Callable<Boolean> wetShown = new Callable<Boolean>(){

            @Override
            public Boolean call() throws Exception {
                return (Boolean)wetProvided.call() != false && Weather.this.wet.on();
            }
        };
        this.wet.visibleWhen(wetProvided);
        this.wetStrength.visibleWhen(wetShown);
        this.wetFinish.visibleWhen(wetShown);
        this.wetPuddles.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() throws Exception {
                return (Boolean)wetShown.call() != false && "puddles".equals(Weather.this.wetFinish.get());
            }
        });
        this.water.visibleWhen(wetProvided);
        this.waterStrength.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() throws Exception {
                return (Boolean)wetProvided.call() != false && Weather.this.water.on();
            }
        });
        final Callable<Boolean> timeProvided = HudHooks.whenProvided("time_changer");
        this.time.visibleWhen(timeProvided);
        this.hour.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() throws Exception {
                return (Boolean)timeProvided.call() != false && Weather.this.time.is(Time.OWN);
            }
        });
    }

    @Override
    public List<String> parts() {
        return PARTS;
    }

    public static boolean is(ModuleState state, Time value) {
        return value.stored().equals(state.text(TIME));
    }

    public static boolean is(ModuleState state, Sky value) {
        return value.stored().equals(state.text(SKY));
    }

    public static boolean is(ModuleState state, Look value) {
        return value.stored().equals(state.text(LOOK));
    }

    public static void look(ModuleState state, String stored) {
        for (Look each : Look.values()) {
            if (!each.stored().equals(stored)) continue;
            state.set(LOOK, stored);
            return;
        }
    }

    public static boolean clearSky(ModuleState state) {
        return state.enabled() && Weather.is(state, Sky.CLEAR);
    }

    public static void clearSky(ModuleState state, boolean on) {
        if (on) {
            if (!state.enabled()) {
                state.set(TIME, Time.SERVER.stored());
                state.enabled(true);
            }
            state.set(SKY, Sky.CLEAR.stored());
            return;
        }
        if (Weather.is(state, Sky.CLEAR)) {
            state.set(SKY, Sky.SERVER.stored());
            if (Weather.is(state, Time.SERVER)) {
                state.enabled(false);
            }
        }
    }

    public static enum Time implements Labeled
    {
        SERVER("\u041a\u0430\u043a \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440\u0435"),
        OWN("\u0421\u0432\u043e\u0451");

        private final String label;

        private Time(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }

        public String stored() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public static enum Sky implements Labeled
    {
        SERVER("\u041a\u0430\u043a \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440\u0435"),
        CLEAR("\u042f\u0441\u043d\u043e"),
        RAIN("\u0414\u043e\u0436\u0434\u044c"),
        SNOW("\u0421\u043d\u0435\u0433"),
        THUNDER("\u0413\u0440\u043e\u0437\u0430"),
        BLIZZARD("\u041c\u0435\u0442\u0435\u043b\u044c", true),
        HALLOWEEN("\u0425\u044d\u043b\u043b\u043e\u0443\u0438\u043d", true),
        AUTUMN("\u041e\u0441\u0435\u043d\u044c", true);

        private final String label;
        private final boolean seasonal;

        private Sky(String label) {
            this(label, false);
        }

        private Sky(String label, boolean seasonal) {
            this.label = label;
            this.seasonal = seasonal;
        }

        @Override
        public String label() {
            return this.label;
        }

        @Override
        public boolean plus() {
            return this.seasonal;
        }

        public boolean seasonal() {
            return this.seasonal;
        }

        public boolean falls() {
            return this == RAIN || this == SNOW || this == THUNDER || this == BLIZZARD;
        }

        public boolean snows() {
            return this == SNOW || this == BLIZZARD;
        }

        public String stored() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public static enum Look implements Labeled
    {
        NORMAL("\u041e\u0431\u044b\u0447\u043d\u044b\u0439"),
        MILLIDA("FabiClient");

        private final String label;

        private Look(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }

        public String stored() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}

