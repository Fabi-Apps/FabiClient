/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.selftest;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.core.MillidaCore;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.EquippedCosmetic;
import net.millida.core.duo.DuoHooks;
import net.millida.core.duo.DuoService;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.view.HubAutomation;
import net.millida.core.hud.view.MilliAutomation;
import net.millida.core.hud.view.PartyPlates;
import net.millida.core.hud.view.PhraseWheel;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.budget.EffectBudget;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.hud.visual.fx.kill.Ragdolls;
import net.millida.core.hud.visual.hand.HandMotion;
import net.millida.core.hud.visual.scan.WorldProbe;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.party.PartyDemo;
import net.millida.core.selftest.BareVisuals;
import net.millida.core.selftest.SelfTest;
import net.millida.core.selftest.SelfTestDriver;
import net.millida.core.selftest.SelfTestRun;
import net.millida.core.selftest.VisualDriver;
import net.millida.core.social.VoicePhrases;
import net.millida.core.social.graffiti.SprayActions;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class VisualPlan {
    static final int WINDOW_WIDTH = 960;
    static final int WINDOW_HEIGHT = 540;
    static final long WORLD_TIMEOUT = 240000L;
    static final long WORLD_SETTLE = 6000L;
    static final long STAGE_SETTLE = 3000L;
    static final long PREPARE_SETTLE = 1200L;
    static final long JUMP_HOLD = 150L;
    static final long TYPE_DELAY = 100L;
    static final long TYPE_EVERY = 60L;
    static final String BIOME = "{biome}";
    static final long SHOT_TIMEOUT = 15000L;
    static final long RESTORE_SETTLE = 300L;
    static final int STAGE_RADIUS = 8;
    static final int STAGE_HEIGHT = 6;
    static final double TARGET_DISTANCE = 3.75;
    static final String MENU_MODULE = "menu:";
    static final String HUB = "hub:";
    static final String MILLI = "milli:";
    static final long HUB_SETTLE = 400L;
    static final float CHEST_PITCH = 5.0f;
    static final int KILL_STRENGTH = 100;
    static final int GRASS_DISTANCE = 2;
    static final int MAX_FRAMES = 8;
    static final int MAX_CLICKS = 20;
    static final double MAX_LIFT = 32.0;
    static final String PHASE_TITLE = "title";
    static final String OBJECTIVE = "millida_vis";
    private static final Pattern PLACE = Pattern.compile("\\{([xyz])([+-]\\d+(?:\\.\\d+)?)?\\}");
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_.-]{1,80}");
    private String biomeBefore;
    final String world;
    final String seed;
    final List<Scenario> scenarios;
    private String error;
    private int[] origin;
    private final Map<String, Object> saved = new LinkedHashMap<String, Object>();
    private Boolean savedEnabled;
    private final List<Runnable> undo = new ArrayList<Runnable>();
    private final Map<String, Boolean> others = new LinkedHashMap<String, Boolean>();
    private String savedTheme;
    private boolean quieted;
    static final String PARTY = "party:";
    static final String PARTY_GROUP = "party";

    VisualPlan(String world, String seed, List<Scenario> scenarios) {
        this.world = world;
        this.seed = seed;
        this.scenarios = scenarios;
    }

    static VisualPlan failed(String error) {
        VisualPlan plan = new VisualPlan("millida-visuals", "20261117", new ArrayList<Scenario>());
        plan.error = error;
        return plan;
    }

    static VisualPlan load(File file, String only) {
        JsonValue root = Json.parse(VisualPlan.read(file));
        if (root.isNull()) {
            throw new IllegalArgumentException("\u0441\u0446\u0435\u043d\u0430\u0440\u0438\u0438 \u043d\u0435 \u0447\u0438\u0442\u0430\u044e\u0442\u0441\u044f \u043a\u0430\u043a json: " + file);
        }
        JsonValue list = root.isArray() ? root : root.get("scenarios");
        String world = root.isObject() ? root.get("world").asString("millida-visuals") : "millida-visuals";
        String seed = root.isObject() ? root.get("seed").asString("20261117") : "20261117";
        ArrayList<String> wanted = new ArrayList<String>();
        if (only != null) {
            for (String part : only.split(",")) {
                if (part.trim().isEmpty()) continue;
                wanted.add(part.trim().toLowerCase(Locale.ROOT));
            }
        }
        ArrayList<Scenario> titles = new ArrayList<Scenario>();
        ArrayList worlds = new ArrayList();
        for (JsonValue raw : list.items()) {
            Scenario scenario = VisualPlan.parse(raw);
            if (scenario == null || !VisualPlan.matches(scenario, wanted)) continue;
            (scenario.title() ? titles : worlds).add(scenario);
        }
        titles.addAll(worlds);
        return new VisualPlan(world, seed, titles);
    }

    private static boolean matches(Scenario scenario, List<String> wanted) {
        if (wanted.isEmpty()) {
            return true;
        }
        String name = scenario.name.toLowerCase(Locale.ROOT);
        for (String one : wanted) {
            if (!name.startsWith(one) && !one.equals(scenario.module) && !one.equals(scenario.group)) continue;
            return true;
        }
        return false;
    }

    static Scenario parse(JsonValue raw) {
        JsonValue also;
        String name = raw.get("name").asString(null);
        if (name == null || !NAME.matcher(name).matches()) {
            return null;
        }
        Scenario scenario = new Scenario();
        scenario.name = name;
        scenario.module = raw.get("module").asString(null);
        scenario.group = raw.get("group").asString(scenario.module == null ? "base" : scenario.module);
        JsonValue options = raw.get("options");
        if (options.isObject()) {
            for (String string : options.keys()) {
                scenario.options.put(string, options.get(string));
            }
        }
        if ((also = raw.get("also")).isObject()) {
            for (String key : also.keys()) {
                scenario.also.put(key, also.get(key));
            }
        }
        VisualPlan.strings(raw.get("setup"), scenario.setup);
        VisualPlan.strings(raw.get("keys"), scenario.keys);
        VisualPlan.strings(raw.get("wear"), scenario.wear);
        VisualPlan.strings(raw.get("teardown"), scenario.teardown);
        scenario.phase = raw.get("phase").asString(scenario.phase);
        scenario.target = raw.get("target").asString(scenario.target);
        scenario.action = raw.get("action").asString(scenario.action);
        scenario.camera = raw.get("camera").asString(scenario.camera);
        scenario.weather = raw.get("weather").asString(scenario.weather);
        scenario.theme = raw.get("theme").asString(null);
        scenario.emote = raw.get("emote").asString(null);
        scenario.fly = raw.get("fly").asBoolean(false);
        scenario.yaw = raw.get("yaw").asFloat(0.0f);
        scenario.pitch = raw.has("pitch") ? Float.valueOf(raw.get("pitch").asFloat(0.0f)) : null;
        scenario.time = raw.get("time").asInt(scenario.time);
        scenario.lift = Math.max(0.0, Math.min(32.0, raw.get("lift").asDouble(0.0)));
        scenario.clicks = Math.max(1, Math.min(20, raw.get("clicks").asInt(scenario.clicks)));
        scenario.clickDelayMs = Math.max(0, raw.get("clickDelayMs").asInt(0));
        scenario.clickEveryMs = Math.max(50, raw.get("clickEveryMs").asInt((int)scenario.clickEveryMs));
        scenario.warmMs = Math.max(0, raw.get("warmMs").asInt((int)scenario.warmMs));
        scenario.width = Math.max(64, Math.min(1920, raw.get("width").asInt(scenario.width)));
        scenario.height = Math.max(36, Math.min(1080, raw.get("height").asInt(scenario.height)));
        scenario.hud = raw.get("hud").asBoolean(true);
        scenario.keepHud = raw.has("hud") && scenario.hud;
        JsonValue jsonValue = raw.get("frames");
        if (jsonValue.isArray()) {
            for (JsonValue frame : jsonValue.items()) {
                if (scenario.frames.size() >= 8 || !frame.isNumber()) continue;
                scenario.frames.add(Long.valueOf(Math.max(0, frame.asInt(0))));
            }
            Collections.sort(scenario.frames);
        }
        if (scenario.frames.isEmpty()) {
            scenario.frames.add(Long.valueOf(Math.max(0, raw.get("waitMs").asInt(600))));
        }
        return scenario;
    }

    private static void strings(JsonValue raw, List<String> out) {
        if (raw.isString()) {
            out.add(raw.asString(""));
        } else if (raw.isArray()) {
            for (JsonValue item : raw.items()) {
                if (!item.isString()) continue;
                out.add(item.asString(""));
            }
        }
    }

    private static String read(File file) {
        FileInputStream in = null;
        try {
            int n;
            in = new FileInputStream(file);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            while ((n = ((InputStream)in).read(buffer)) > 0) {
                out.write(buffer, 0, n);
            }
            String string = new String(out.toByteArray(), "UTF-8");
            return string;
        }
        catch (IOException e) {
            throw new IllegalArgumentException("\u043d\u0435\u0442 \u0444\u0430\u0439\u043b\u0430 \u0441\u0446\u0435\u043d\u0430\u0440\u0438\u0435\u0432 " + file + ": " + e.getMessage(), e);
        }
        finally {
            if (in != null) {
                try {
                    ((InputStream)in).close();
                }
                catch (IOException iOException) {}
            }
        }
    }

    long budget() {
        long each = 0L;
        for (Scenario scenario : this.scenarios) {
            each += 1200L + scenario.warmMs + scenario.lastFrame() + 2000L * (long)scenario.frames.size() + 2000L;
        }
        return 360000L + each;
    }

    void plan(MillidaCore core, final SelfTestDriver driver, List<SelfTestRun.Step> steps, List<Map<String, Object>> shots, List<String> problems) {
        if (this.error != null) {
            problems.add("\u0441\u0446\u0435\u043d\u0430\u0440\u0438\u0438 \u0432\u0438\u0437\u0443\u0430\u043b\u043e\u0432: " + this.error);
            return;
        }
        boolean bare = driver.visuals() == null;
        final VisualDriver game = bare ? new BareVisuals(driver) : driver.visuals();
        steps.add(new SelfTestRun.Step("visuals:window", 3000L){
            private boolean begun;

            @Override
            boolean poll(long now, long since) {
                if (!this.begun) {
                    this.begun = true;
                    game.resize(960, 540);
                    VisualPlan.this.quietOthers();
                }
                return since > 1000L;
            }
        });
        boolean worldOpened = false;
        for (Scenario scenario : this.scenarios) {
            if (bare && !VisualPlan.hub(scenario)) {
                problems.add(scenario.name + ": \u043f\u0440\u043e\u043f\u0443\u0449\u0435\u043d, \u043d\u0430 \u044d\u0442\u043e\u0439 \u0432\u0435\u0440\u0441\u0438\u0438 \u0435\u0441\u0442\u044c \u0442\u043e\u043b\u044c\u043a\u043e \u0441\u0446\u0435\u043d\u0430\u0440\u0438\u0438 \u0445\u0430\u0431\u0430");
                continue;
            }
            if (!scenario.title() && !worldOpened) {
                worldOpened = true;
                this.worldPlan(game, driver, steps, problems, bare);
            }
            this.scenarioPlan(core, game, driver, scenario, steps, shots, problems);
        }
        steps.add(new SelfTestRun.Step("visuals:home", 2000L){

            @Override
            boolean poll(long now, long since) {
                game.releaseKeys();
                if (VisualPlan.this.origin != null) {
                    game.fly(false);
                    game.command("gamemode creative @a");
                    VisualPlan.this.pose(game, 0.0f, 0.0f);
                    game.hideHud(false);
                    driver.camera(0);
                }
                VisualPlan.this.restoreOthers();
                return true;
            }
        });
    }

    private void worldPlan(final VisualDriver game, final SelfTestDriver driver, List<SelfTestRun.Step> steps, final List<String> problems, boolean bare) {
        steps.add(new SelfTestRun.Step("visuals:world", 240000L){
            private boolean requested;
            private long inAt;

            @Override
            boolean poll(long now, long since) {
                if (!this.requested) {
                    this.requested = game.enterWorld(VisualPlan.this.world, VisualPlan.this.seed);
                    return false;
                }
                if (!driver.inWorld()) {
                    return false;
                }
                if (this.inAt == 0L) {
                    this.inAt = now;
                }
                return now - this.inAt > 6000L;
            }

            @Override
            boolean continueAfterTimeout() {
                problems.add("\u043c\u0438\u0440 \u0432\u0438\u0437\u0443\u0430\u043b\u043e\u0432 \u043d\u0435 \u043e\u0442\u043a\u0440\u044b\u043b\u0441\u044f, \u044d\u043a\u0440\u0430\u043d: " + driver.screenName());
                return false;
            }
        });
        if (bare) {
            return;
        }
        steps.add(new SelfTestRun.Step("visuals:stage", 5000L){

            @Override
            boolean poll(long now, long since) {
                if (VisualPlan.this.origin == null) {
                    VisualPlan.access$102(VisualPlan.this, game.blockPosition());
                    VisualPlan.this.stage(game);
                    SelfTest.log("\u0441\u0446\u0435\u043d\u0430 \u0432\u0438\u0437\u0443\u0430\u043b\u043e\u0432 \u0432 " + VisualPlan.this.origin[0] + " " + VisualPlan.this.origin[1] + " " + VisualPlan.this.origin[2]);
                }
                game.tidy();
                return since > 3000L;
            }
        });
    }

    private void quietOthers() {
        Hud hud = HudHooks.hud();
        if (hud == null || this.quieted) {
            return;
        }
        this.quieted = true;
        this.savedTheme = hud.settings().theme();
        for (HudModule module : hud.registry().modules()) {
            ModuleState state = hud.state(module.id());
            if (state == null || !state.enabled()) continue;
            this.others.put(module.id(), Boolean.TRUE);
            state.enabled(false);
        }
        SelfTest.log("\u043d\u0430 \u0432\u0440\u0435\u043c\u044f \u0432\u0438\u0437\u0443\u0430\u043b\u043e\u0432 \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u043e \u043c\u043e\u0434\u0443\u043b\u0435\u0439: " + this.others.size());
    }

    private void restoreOthers() {
        Hud hud = HudHooks.hud();
        if (hud == null || !this.quieted) {
            return;
        }
        for (Map.Entry<String, Boolean> entry : this.others.entrySet()) {
            ModuleState state = hud.state(entry.getKey());
            if (state == null) continue;
            state.enabled(entry.getValue());
        }
        this.others.clear();
        if (this.savedTheme != null) {
            hud.settings().theme(this.savedTheme);
        }
        this.quieted = false;
        hud.save();
    }

    private void stage(VisualDriver game) {
        int x = this.origin[0];
        int y = this.origin[1];
        int z = this.origin[2];
        for (String rule : new String[]{"advance_time", "doDaylightCycle", "advance_weather", "doWeatherCycle", "spawn_mobs", "doMobSpawning", "show_advancement_messages", "announceAdvancements", "mob_drops", "doMobLoot"}) {
            game.command("gamerule " + rule + " false");
        }
        game.command("difficulty easy");
        game.command("weather clear");
        game.command(String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:grass_block", x - 8, y - 1, z - 8, x + 8, y - 1, z + 8));
        game.command(String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:air", x - 8, y, z - 8, x + 8, y + 6, z + 8));
    }

    private void restage(VisualDriver game) {
        int x = this.origin[0];
        int y = this.origin[1];
        int z = this.origin[2];
        game.command(String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:grass_block", x - 8, y - 4, z - 8, x + 8, y - 1, z + 8));
        game.command(String.format(Locale.ROOT, "fill %d %d %d %d %d %d minecraft:air", x - 8, y, z - 8, x + 8, y + 6, z + 8));
    }

    private static String biomeAt(int[] at) {
        String biome;
        WorldProbe probe = VisualEffects.client().probe();
        String string = biome = probe == null || at == null ? null : probe.biome(at[0], at[1], at[2]);
        if (biome == null || biome.isEmpty()) {
            return null;
        }
        return biome.indexOf(58) < 0 ? "minecraft:" + biome : biome;
    }

    String expand(String command) {
        Matcher matcher = PLACE.matcher(command);
        StringBuffer out = new StringBuffer();
        while (matcher.find()) {
            int axis = "x".equals(matcher.group(1)) ? 0 : ("y".equals(matcher.group(1)) ? 1 : 2);
            double value = (double)this.origin[axis] + (matcher.group(2) == null ? 0.0 : Double.parseDouble(matcher.group(2)));
            String text = value == Math.rint(value) ? String.valueOf((long)value) : String.format(Locale.ROOT, "%.2f", value);
            matcher.appendReplacement(out, Matcher.quoteReplacement(text));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    private void pose(VisualDriver game, float yaw, float pitch) {
        game.command(String.format(Locale.ROOT, "tp @a %.1f %d %.1f %.1f %.1f", (double)this.origin[0] + 0.5, this.origin[1], (double)this.origin[2] + 0.5, Float.valueOf(yaw), Float.valueOf(pitch)));
    }

    private static float defaultPitch(Scenario scenario) {
        if ("grass".equals(scenario.target)) {
            return 31.0f;
        }
        if ("spray".equals(scenario.action)) {
            return 50.0f;
        }
        if ("mob".equals(scenario.target) || "dummy".equals(scenario.target)) {
            return 5.0f;
        }
        return 0.0f;
    }

    private void prepare(VisualDriver game, SelfTestDriver driver, Scenario scenario) {
        game.tidy();
        game.clearChat();
        game.releaseKeys();
        game.fly(false);
        game.command("gamemode creative @a");
        game.command("kill @e[type=!player]");
        game.command("clear @a");
        game.command("effect clear @a");
        game.command("scoreboard objectives remove millida_vis");
        this.restage(game);
        game.command("time set " + scenario.time);
        game.command("weather " + ("rain".equals(scenario.weather) || "thunder".equals(scenario.weather) ? scenario.weather : "clear"));
        float pitch = scenario.pitch != null ? scenario.pitch.floatValue() : VisualPlan.defaultPitch(scenario);
        this.pose(game, scenario.yaw, pitch);
        double radians = Math.toRadians(scenario.yaw);
        double tx = (double)this.origin[0] + 0.5 - Math.sin(radians) * 3.75;
        double tz = (double)this.origin[2] + 0.5 + Math.cos(radians) * 3.75;
        float facing = scenario.yaw + 180.0f;
        if ("mob".equals(scenario.target) || "dummy".equals(scenario.target)) {
            int health = "mob".equals(scenario.target) ? 1000 : 1;
            game.command(String.format(Locale.ROOT, "summon minecraft:husk %.2f %d %.2f {NoAI:1b,PersistenceRequired:1b,Silent:1b,Rotation:[%.1ff,0f],attributes:[{id:\"minecraft:max_health\",base:%d}],Health:%df}", tx, this.origin[1], tz, Float.valueOf(facing), Math.max(health, 20), health));
            if ("dummy".equals(scenario.target)) {
                game.command("effect give @a minecraft:strength 30 100 true");
            }
        } else if ("grass".equals(scenario.target)) {
            int gx = (int)Math.floor((double)this.origin[0] + 0.5 - Math.sin(radians) * 2.0);
            int gz = (int)Math.floor((double)this.origin[2] + 0.5 + Math.cos(radians) * 2.0);
            game.command(String.format(Locale.ROOT, "setblock %d %d %d minecraft:short_grass", gx, this.origin[1], gz));
        }
        this.biomeBefore = scenario.teardown.isEmpty() ? null : VisualPlan.biomeAt(this.origin);
        for (String command : scenario.setup) {
            game.command(this.expand(command));
        }
        driver.camera("back".equals(scenario.camera) ? 1 : ("front".equals(scenario.camera) ? 2 : 0));
        if (!scenario.hud) {
            game.hideHud(true);
        } else if (scenario.keepHud) {
            game.hideHud(false);
        }
    }

    private String enable(MillidaCore core, VisualDriver game, SelfTestDriver driver, Scenario scenario) {
        String worn;
        if (!scenario.title()) {
            game.clearParticles();
        }
        EffectBudget.client().reset();
        this.saved.clear();
        this.savedEnabled = null;
        StringBuilder issues = new StringBuilder();
        Hud hud = HudHooks.hud();
        if (scenario.theme != null && hud != null) {
            hud.settings().theme(scenario.theme);
            if (!scenario.theme.equals(hud.settings().theme())) {
                issues.append(" \u043d\u0435\u0442 \u0442\u0435\u043c\u044b ").append(scenario.theme);
            }
        }
        if (!scenario.wear.isEmpty() && (worn = VisualPlan.wear(core, driver, scenario.wear)) != null) {
            issues.append(' ').append(worn);
        }
        if (scenario.module != null) {
            ModuleState state = HudHooks.state(scenario.module);
            if (state == null) {
                return "\u043d\u0435\u0442 \u043c\u043e\u0434\u0443\u043b\u044f " + scenario.module;
            }
            StringBuilder rejected = new StringBuilder();
            for (Map.Entry<String, JsonValue> entry : scenario.options.entrySet()) {
                HudOption option = state.module().option(entry.getKey());
                if (option == null) {
                    rejected.append(' ').append(entry.getKey());
                    continue;
                }
                this.saved.put(entry.getKey(), state.get(entry.getKey()));
                state.set(entry.getKey(), option.read(entry.getValue()));
            }
            this.savedEnabled = state.enabled();
            state.enabled(true);
            if (rejected.length() > 0) {
                issues.append(" \u043d\u0435\u0442 \u043d\u0430\u0441\u0442\u0440\u043e\u0435\u043a:").append((CharSequence)rejected);
            }
        }
        for (Map.Entry<String, JsonValue> entry : scenario.also.entrySet()) {
            this.also(entry.getKey(), entry.getValue());
        }
        if (scenario.fly && !scenario.title()) {
            game.fly(true);
        }
        if (PARTY_GROUP.equals(scenario.group)) {
            VisualPlan.startParty();
        }
        return issues.length() == 0 ? null : issues.toString().trim();
    }

    private void also(String moduleId, JsonValue options) {
        final ModuleState state = HudHooks.state(moduleId);
        if (state == null) {
            return;
        }
        final boolean was = state.enabled();
        final LinkedHashMap<String, Object> kept = new LinkedHashMap<String, Object>();
        for (String key : options.keys()) {
            HudOption option = state.module().option(key);
            if (option == null) continue;
            kept.put(key, state.get(key));
            state.set(key, option.read(options.get(key)));
        }
        state.enabled(true);
        this.undo.add(new Runnable(){

            @Override
            public void run() {
                for (Map.Entry entry : kept.entrySet()) {
                    state.set((String)entry.getKey(), entry.getValue());
                }
                state.enabled(was);
            }
        });
    }

    private static String wear(MillidaCore core, SelfTestDriver driver, List<String> pieces) {
        UUID owner = driver.owner();
        if (owner == null) {
            return "\u043d\u0435\u043a\u043e\u043c\u0443 \u043d\u0430\u0434\u0435\u0442\u044c";
        }
        ArrayList<EquippedCosmetic> worn = new ArrayList<EquippedCosmetic>();
        StringBuilder missing = new StringBuilder();
        for (String raw : pieces) {
            int colon = raw.indexOf(58);
            String id = colon < 0 ? raw : raw.substring(0, colon);
            String variant = colon < 0 ? null : raw.substring(colon + 1);
            CosmeticItem item = core.catalog().byId(id);
            if (item == null) {
                missing.append(' ').append(id);
                continue;
            }
            if (item.slot() == CosmeticSlot.EMOTE) continue;
            worn.add(new EquippedCosmetic(item.id(), item.slot(), -1, 0L, variant, null));
        }
        core.cosmetics().accept(owner, new CosmeticSet(worn));
        core.cosmetics().hold(owner, 900000L);
        return missing.length() == 0 ? null : "\u043d\u0435\u0442 \u0432 \u043a\u0430\u0442\u0430\u043b\u043e\u0433\u0435:" + missing;
    }

    private void restore(MillidaCore core, SelfTestDriver driver, Scenario scenario) {
        ModuleState state;
        if (PARTY_GROUP.equals(scenario.group)) {
            PartyDemo.stop();
            PartyPlates.selfToo(false);
        }
        for (Runnable each : this.undo) {
            each.run();
        }
        this.undo.clear();
        if (scenario.module != null && (state = HudHooks.state(scenario.module)) != null) {
            for (Map.Entry<String, Object> entry : this.saved.entrySet()) {
                state.set(entry.getKey(), entry.getValue());
            }
            if (this.savedEnabled != null) {
                state.enabled(this.savedEnabled);
            }
        }
        this.saved.clear();
        this.savedEnabled = null;
        Hud hud = HudHooks.hud();
        if (scenario.theme != null && hud != null && this.savedTheme != null) {
            hud.settings().theme(this.savedTheme);
        }
        if (!scenario.wear.isEmpty() && driver.owner() != null) {
            core.cosmetics().accept(driver.owner(), new CosmeticSet(new ArrayList<EquippedCosmetic>()));
        }
        if (scenario.emote != null) {
            driver.stopEmote();
        }
    }

    private boolean clicks(Scenario scenario) {
        return "attack".equals(scenario.action) || "break".equals(scenario.action) || "use".equals(scenario.action);
    }

    private static void startParty() {
        double[] at;
        DuoService service = DuoHooks.service();
        DuoService.World world = service == null ? null : service.world();
        double[] dArray = at = world == null || world.self() == null ? null : world.locate(world.self());
        if (at != null) {
            PartyDemo.start(world.name(world.self()), at[0], at[1], at[2]);
            PartyPlates.selfToo(true);
        }
    }

    private static String party(VisualDriver game, String step) {
        if ("pause".equals(step)) {
            game.openPause();
        } else {
            if ("wheel".equals(step)) {
                return "wheel=" + PhraseWheel.shared().show();
            }
            if (step.startsWith("say:")) {
                VoicePhrases.own(Integer.parseInt(step.substring(4)), System.currentTimeMillis());
            }
        }
        return PartyDemo.feed() == null ? "party=none" : "party=demo";
    }

    private String act(final VisualDriver game, SelfTestDriver driver, Scenario scenario) {
        String action = scenario.action;
        if (scenario.emote != null) {
            driver.playEmote(scenario.emote);
        }
        for (String key : scenario.keys) {
            game.hold(key, true);
        }
        if (scenario.lift > 0.0) {
            game.command(String.format(Locale.ROOT, "execute as @a at @s run tp @s ~ ~%.2f ~", scenario.lift));
        }
        if ("jump".equals(action)) {
            game.hold("jump", true);
            return null;
        }
        if (action.startsWith(PARTY)) {
            return VisualPlan.party(game, action.substring(PARTY.length()));
        }
        if (action.startsWith(MILLI)) {
            return MilliAutomation.place(action.substring(MILLI.length()), new Runnable(){

                @Override
                public void run() {
                    game.openMenu();
                }
            });
        }
        if ("menu".equals(action)) {
            game.openMenu();
            return null;
        }
        if (action.startsWith(MENU_MODULE)) {
            game.openModule(action.substring(MENU_MODULE.length()));
            return null;
        }
        if ("inspect".equals(action)) {
            String style = scenario.options.containsKey("inspectStyle") ? scenario.options.get("inspectStyle").asString("turn") : "turn";
            HandMotion.inspect(style);
            return null;
        }
        if ("spray".equals(action)) {
            String art = scenario.options.containsKey("art") ? scenario.options.get("art").asString("millida") : "millida";
            return "spray=" + SprayActions.spray(art, false).name();
        }
        if (action.startsWith("chat:")) {
            game.chat(action.substring(5));
            return null;
        }
        if (action.startsWith("typing:")) {
            game.openChat("");
            return null;
        }
        if (action.startsWith("command:")) {
            game.command(this.expand(action.substring(8)));
            return null;
        }
        if (action.startsWith("fall:") && this.origin != null) {
            double radians = Math.toRadians(scenario.yaw);
            float awayX = (float)(-Math.sin(radians));
            float awayZ = (float)Math.cos(radians);
            boolean started = Ragdolls.client().preview(action.substring(5), (double)this.origin[0] + 0.5 + (double)awayX * 3.75, this.origin[1], (double)this.origin[2] + 0.5 + (double)awayZ * 3.75, 1.8f, awayX, awayZ, FxScene.client().now());
            return "fall=" + started;
        }
        return null;
    }

    private void scenarioPlan(final MillidaCore core, final VisualDriver game, final SelfTestDriver driver, final Scenario scenario, List<SelfTestRun.Step> steps, final List<Map<String, Object>> shots, final List<String> problems) {
        String tag = "visual_" + scenario.name;
        final LinkedHashMap common = new LinkedHashMap();
        if (!scenario.title()) {
            steps.add(new SelfTestRun.Step(tag + ":prepare", 3200L){
                private boolean begun;

                @Override
                boolean poll(long now, long since) {
                    if (!this.begun) {
                        this.begun = true;
                        if (VisualPlan.this.origin == null) {
                            return true;
                        }
                        VisualPlan.this.prepare(game, driver, scenario);
                    }
                    return since > 1200L;
                }
            });
        }
        steps.add(new SelfTestRun.Step(tag + ":enable", scenario.warmMs + 2000L){
            private boolean begun;

            @Override
            boolean poll(long now, long since) {
                if (!this.begun) {
                    this.begun = true;
                    String issue = VisualPlan.this.enable(core, game, driver, scenario);
                    if (issue != null) {
                        problems.add(scenario.name + ": " + issue);
                        common.put("issue", issue);
                    }
                }
                return since > scenario.warmMs;
            }
        });
        steps.add(new SelfTestRun.Step(tag + ":shots", scenario.lastFrame() + 15000L * (long)scenario.frames.size()){
            private boolean begun;
            private int clicked;
            private int typed;
            private int next;
            private Map<String, Object> pending;
            private final HubRun hubRun = VisualPlan.hub(scenario) ? new HubRun(scenario, problems) : null;

            @Override
            boolean poll(long now, long since) {
                if (this.hubRun != null) {
                    this.hubRun.poll(since);
                }
                if (this.begun && scenario.action.startsWith(VisualPlan.MILLI)) {
                    MilliAutomation.step(scenario.action.substring(VisualPlan.MILLI.length()), since);
                }
                if (!this.begun) {
                    this.begun = true;
                    String result = VisualPlan.this.act(game, driver, scenario);
                    if (result != null) {
                        common.put("action", result);
                    }
                    return false;
                }
                if (VisualPlan.this.clicks(scenario) && this.clicked < scenario.clicks && since >= scenario.clickDelayMs + (long)this.clicked * scenario.clickEveryMs) {
                    ++this.clicked;
                    game.click("use".equals(scenario.action) ? "use" : "attack");
                }
                if (scenario.action.startsWith("typing:")) {
                    String text = scenario.action.substring(7);
                    while (this.typed < text.length() && since >= 100L + (long)this.typed * 60L) {
                        game.type(text.charAt(this.typed));
                        ++this.typed;
                    }
                }
                if ("jump".equals(scenario.action) && since > 150L && !scenario.keys.contains("jump")) {
                    game.hold("jump", false);
                }
                if (!(VisualPlan.menu(scenario) || scenario.action.startsWith(VisualPlan.MILLI) || scenario.action.startsWith("typing:") || scenario.title())) {
                    game.tidy();
                }
                if (this.pending != null) {
                    if (this.pending.get("done") == null) {
                        return false;
                    }
                    this.pending = null;
                }
                if (this.next >= scenario.frames.size()) {
                    return true;
                }
                long at = scenario.frames.get(this.next);
                if (since < at) {
                    return false;
                }
                this.pending = VisualPlan.this.shoot(game, scenario, common, at, this.next);
                if (this.hubRun != null) {
                    this.hubRun.record(this.pending);
                }
                if (scenario.action.startsWith(VisualPlan.MILLI)) {
                    this.pending.put("milli", MilliAutomation.state());
                }
                shots.add(this.pending);
                ++this.next;
                return false;
            }

            @Override
            boolean continueAfterTimeout() {
                if (this.pending != null && this.pending.get("done") == null) {
                    this.pending.put("ok", false);
                    this.pending.put("error", "\u0441\u043d\u0438\u043c\u043e\u043a \u043d\u0435 \u043f\u0440\u0438\u0448\u0451\u043b \u0437\u0430 15 \u0441");
                }
                return true;
            }
        });
        steps.add(new SelfTestRun.Step(tag + ":restore", 2000L){
            private boolean begun;

            @Override
            boolean poll(long now, long since) {
                if (!this.begun) {
                    this.begun = true;
                    game.releaseKeys();
                    if (VisualPlan.hub(scenario)) {
                        HubAutomation.reset();
                        HubAutomation.close();
                    }
                    if (scenario.action.startsWith(VisualPlan.MILLI)) {
                        MilliAutomation.reset();
                    }
                    VisualPlan.this.restore(core, driver, scenario);
                    VisualPlan.this.tearDown(game, scenario);
                    if (VisualPlan.leavesScreen(scenario)) {
                        driver.closeScreen();
                    }
                    if (scenario.fly && !scenario.title()) {
                        game.fly(false);
                    }
                    SelfTest.log("\u0432\u0438\u0437\u0443\u0430\u043b " + scenario.name + ": " + scenario.frames.size() + " \u043a\u0430\u0434\u0440.");
                }
                return since > 300L;
            }
        });
    }

    private static boolean leavesScreen(Scenario scenario) {
        return VisualPlan.menu(scenario) || scenario.action.startsWith("typing:");
    }

    static boolean hub(Scenario scenario) {
        return scenario.action.startsWith(HUB);
    }

    private static boolean menu(Scenario scenario) {
        return scenario.action.startsWith("party:pause") || scenario.action.startsWith("party:wheel") || "menu".equals(scenario.action) || scenario.action.startsWith(MENU_MODULE) || scenario.action.startsWith("milli:menu");
    }

    private void tearDown(VisualDriver game, Scenario scenario) {
        for (String command : scenario.teardown) {
            if (!command.contains(BIOME)) {
                game.command(this.expand(command));
                continue;
            }
            if (this.biomeBefore == null) continue;
            game.command(this.expand(command).replace(BIOME, this.biomeBefore));
        }
    }

    private Map<String, Object> shoot(VisualDriver game, Scenario scenario, Map<String, Object> common, long at, int index) {
        final LinkedHashMap<String, Object> record = new LinkedHashMap<String, Object>(common);
        String file = scenario.frames.size() == 1 ? scenario.name + ".png" : scenario.name + ".f" + at + ".png";
        record.put("file", file);
        record.put("phase", "visuals");
        record.put("scene", scenario.name);
        record.put("kind", "visual");
        record.put("group", scenario.group);
        record.put("module", scenario.module);
        record.put("frame", at);
        record.put("frameIndex", index);
        record.put("frames", scenario.frames.size());
        record.put("active", scenario.module == null ? null : Boolean.valueOf(HudHooks.active(scenario.module)));
        record.put("options", VisualPlan.optionsText(scenario));
        record.put("target", scenario.target);
        record.put("actionKind", scenario.action);
        if (VisualPlan.menu(scenario)) {
            record.put("menuOpen", game.menuOpen());
        }
        try {
            game.shot(new File(SelfTest.dir(), file), scenario.width, scenario.height, new SelfTestDriver.Shot(){

                @Override
                public void done(boolean ok, String error, int width, int height) {
                    record.put("ok", ok);
                    record.put("width", width);
                    record.put("height", height);
                    if (error != null) {
                        record.put("error", error);
                    }
                    record.put("done", true);
                }
            });
        }
        catch (RuntimeException e) {
            record.put("ok", false);
            record.put("error", SelfTestRun.head(e));
            record.put("done", true);
        }
        return record;
    }

    private static String optionsText(Scenario scenario) {
        StringBuilder out = new StringBuilder();
        if (scenario.theme != null) {
            out.append("theme=").append(scenario.theme);
        }
        for (Map.Entry<String, JsonValue> entry : scenario.options.entrySet()) {
            if (out.length() > 0) {
                out.append(' ');
            }
            JsonValue value = entry.getValue();
            out.append(entry.getKey()).append('=').append(value.isString() ? value.asString("") : value.toJson());
        }
        return out.toString();
    }

    static /* synthetic */ int[] access$102(VisualPlan x0, int[] x1) {
        x0.origin = x1;
        return x1;
    }

    static final class Scenario {
        String name;
        String group;
        String module;
        final Map<String, JsonValue> options = new LinkedHashMap<String, JsonValue>();
        final Map<String, JsonValue> also = new LinkedHashMap<String, JsonValue>();
        final List<String> setup = new ArrayList<String>();
        final List<String> keys = new ArrayList<String>();
        final List<String> wear = new ArrayList<String>();
        final List<String> teardown = new ArrayList<String>();
        final List<Long> frames = new ArrayList<Long>();
        String phase = "world";
        String target = "none";
        String action = "none";
        String camera = "first";
        String weather = "clear";
        String theme;
        String emote;
        boolean fly;
        float yaw;
        Float pitch;
        int time = 6000;
        int clicks = 1;
        double lift;
        long clickDelayMs;
        long clickEveryMs = 300L;
        long warmMs = 800L;
        int width = 640;
        int height = 360;
        boolean hud = true;
        boolean keepHud;

        Scenario() {
        }

        boolean title() {
            return VisualPlan.PHASE_TITLE.equals(this.phase);
        }

        long lastFrame() {
            return this.frames.get(this.frames.size() - 1);
        }
    }

    static final class HubRun {
        static final String OPEN = "open";
        static final String APP = "app:";
        static final String PIN = "pin:";
        static final String WHEEL = "wheel";
        static final String WEB = "web:";
        static final String CLOSE = "close";
        private final Scenario scenario;
        private final List<String> problems;
        private final String step;
        private boolean opened;
        private boolean applied;
        private boolean closed;
        private boolean failed;

        HubRun(Scenario scenario, List<String> problems) {
            this.scenario = scenario;
            this.problems = problems;
            this.step = scenario.action.substring(VisualPlan.HUB.length());
        }

        private boolean closes() {
            return CLOSE.equals(this.step) || this.step.startsWith(PIN);
        }

        private String app() {
            return this.step.startsWith(APP) ? this.step.substring(APP.length()) : (this.step.startsWith(PIN) ? this.step.substring(PIN.length()) : null);
        }

        void poll(long since) {
            if (this.failed) {
                return;
            }
            if (!this.opened) {
                this.opened = true;
                HubAutomation.reset();
                if (!HubAutomation.available()) {
                    this.fail("\u0445\u0430\u0431\u0430 \u043d\u0435\u0442 \u0432 \u044d\u0442\u043e\u0439 \u0441\u0431\u043e\u0440\u043a\u0435");
                } else if (!HubAutomation.open()) {
                    this.fail("\u0445\u0430\u0431 \u043d\u0435 \u043e\u0442\u043a\u0440\u044b\u043b\u0441\u044f");
                }
                return;
            }
            if (!this.applied && since >= 400L) {
                this.applied = true;
                this.apply();
            }
            if (this.applied && !this.closed && this.closes() && since >= Math.max(this.scenario.clickDelayMs, 800L)) {
                this.closed = true;
                HubAutomation.close();
            }
        }

        private void apply() {
            String app = this.app();
            if (this.step.startsWith(APP)) {
                if (!HubAutomation.show(app)) {
                    this.fail(HubAutomation.known(app) ? "\u043e\u043a\u043d\u043e " + app + " \u043d\u0435 \u043e\u0442\u043a\u0440\u044b\u043b\u043e\u0441\u044c" : "\u043d\u0435\u0442 \u043f\u0440\u0438\u043b\u043e\u0436\u0435\u043d\u0438\u044f " + app);
                }
            } else if (this.step.startsWith(PIN)) {
                if (!HubAutomation.pin(app)) {
                    this.fail("\u043e\u043a\u043d\u043e " + app + " \u043d\u0435 \u0437\u0430\u043a\u0440\u0435\u043f\u0438\u043b\u043e\u0441\u044c");
                }
            } else if (this.step.startsWith(WEB)) {
                if (!HubAutomation.browse(this.step.substring(WEB.length()))) {
                    this.fail("\u0431\u0440\u0430\u0443\u0437\u0435\u0440 \u043d\u0435 \u043e\u0442\u043a\u0440\u044b\u043b \u0430\u0434\u0440\u0435\u0441");
                }
            } else if (WHEEL.equals(this.step)) {
                if (!HubAutomation.wheel()) {
                    this.fail("\u043a\u043e\u043b\u0435\u0441\u043e \u043c\u0435\u0442\u043e\u043a \u043d\u0435 \u043e\u0442\u043a\u0440\u044b\u043b\u043e\u0441\u044c");
                }
            } else if (!OPEN.equals(this.step) && !CLOSE.equals(this.step)) {
                this.fail("\u043d\u0435\u0442 \u0442\u0430\u043a\u043e\u0433\u043e \u0448\u0430\u0433\u0430 \u0445\u0430\u0431\u0430: " + this.step);
            }
        }

        private void fail(String issue) {
            this.failed = true;
            this.problems.add(this.scenario.name + ": " + issue);
        }

        void record(Map<String, Object> shot) {
            shot.put("hub", HubAutomation.state());
            String issue = null;
            if (this.failed) {
                issue = "\u0448\u0430\u0433 \u0445\u0430\u0431\u0430 \u043d\u0435 \u0432\u044b\u043f\u043e\u043b\u043d\u0435\u043d";
            } else if (this.closed && HubAutomation.shown()) {
                issue = "\u0445\u0430\u0431 \u043d\u0435 \u0437\u0430\u043a\u0440\u044b\u043b\u0441\u044f";
            } else if (!this.closed && !HubAutomation.shown()) {
                issue = "\u0445\u0430\u0431 \u0437\u0430\u043a\u0440\u044b\u0442";
            } else if (this.closed && this.step.startsWith(PIN) && !HubAutomation.pinnedOpen(this.app())) {
                issue = "\u0437\u0430\u043a\u0440\u0435\u043f\u043b\u0451\u043d\u043d\u043e\u0435 \u043e\u043a\u043d\u043e \u043f\u0440\u043e\u043f\u0430\u043b\u043e";
            }
            if (issue != null) {
                shot.put("issue", issue);
                this.problems.add(this.scenario.name + " @" + shot.get("frame") + " \u043c\u0441: " + issue);
            }
        }
    }
}

