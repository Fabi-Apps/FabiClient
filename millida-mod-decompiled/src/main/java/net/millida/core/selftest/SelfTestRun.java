/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.selftest;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.millida.core.MillidaCore;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.EquippedCosmetic;
import net.millida.core.json.Json;
import net.millida.core.selftest.SelfTest;
import net.millida.core.selftest.SelfTestDriver;
import net.millida.core.selftest.VisualPlan;
import net.millida.core.telemetry.ModTelemetry;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class SelfTestRun {
    static final String DEFAULT_SCENES = "gear=RGB_FLAME_HALO,VR_HEADSET,DRAGON_BACKPACK,AERBUNNY:pink,BABY_CHICKEN_CAPE;wings=HOLOGRAPHIC_WINGS:blue,AURORA_BOREALIS,WARDEN_WANDERER_HEAD:blue;body=DINO_ONESIE:green,SOUL_FLAME_AURA;emote=67";
    static final long TITLE_TIMEOUT = 240000L;
    static final long CATALOG_GRACE = 60000L;
    static final long ASSET_TIMEOUT = 25000L;
    static final long SETTLE = 1500L;
    static final long WORLD_TIMEOUT = 180000L;
    static final long WORLD_SETTLE = 8000L;
    static final long SHOT_TIMEOUT = 15000L;
    static final long TOTAL_TIMEOUT = 900000L;
    private final MillidaCore core;
    private final SelfTestDriver driver;
    private final Map<String, Object> version;
    private final List<Scene> scenes;
    private final String world;
    private final VisualPlan visuals;
    private final long totalTimeout;
    private final List<Step> steps = new ArrayList<Step>();
    private final List<Map<String, Object>> stepLog = new ArrayList<Map<String, Object>>();
    private final List<Map<String, Object>> shots = new ArrayList<Map<String, Object>>();
    private final List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
    private final List<String> problems = new ArrayList<String>();
    private final long startedAt;
    private int index;
    private long stepStartedAt;
    private boolean finished;
    private volatile Map<String, Object> pendingShot;
    private String pendingNote;

    public SelfTestRun(MillidaCore core, SelfTestDriver driver, Map<String, Object> version) {
        this(core, driver, version, SelfTestRun.visualsFromEnv(), System.currentTimeMillis());
    }

    private SelfTestRun(MillidaCore core, SelfTestDriver driver, Map<String, Object> version, VisualPlan visuals, long now) {
        this(core, driver, version, visuals != null ? new ArrayList() : SelfTestRun.scenesFrom(SelfTestRun.env("MILLIDA_SELFTEST_SCENES", DEFAULT_SCENES)), SelfTestRun.env("MILLIDA_SELFTEST_WORLD", "selftest"), now, visuals);
    }

    SelfTestRun(MillidaCore core, SelfTestDriver driver, Map<String, Object> version, List<Scene> scenes, String world, long now) {
        this(core, driver, version, scenes, world, now, null);
    }

    SelfTestRun(MillidaCore core, SelfTestDriver driver, Map<String, Object> version, List<Scene> scenes, String world, long now, VisualPlan visuals) {
        this.visuals = visuals;
        this.totalTimeout = visuals == null ? 900000L : Math.max(900000L, visuals.budget());
        this.core = core;
        this.driver = driver;
        this.version = version;
        this.scenes = scenes;
        this.world = world;
        this.startedAt = now;
        this.stepStartedAt = now;
        this.plan();
        SelfTest.log("\u0441\u0430\u043c\u043e\u043f\u0440\u043e\u0432\u0435\u0440\u043a\u0430: " + (visuals == null ? scenes.size() + " \u0441\u0446\u0435\u043d" : visuals.scenarios.size() + " \u0432\u0438\u0437\u0443\u0430\u043b\u043e\u0432") + ", \u043c\u0438\u0440 " + (visuals == null ? world : visuals.world) + ", \u0432\u0435\u0440\u0441\u0438\u044f " + version);
    }

    private static VisualPlan visualsFromEnv() {
        String path = SelfTestRun.env("MILLIDA_SELFTEST_VISUALS", null);
        if (path == null) {
            return null;
        }
        try {
            return VisualPlan.load(new File(path), SelfTestRun.env("MILLIDA_SELFTEST_ONLY", null));
        }
        catch (IllegalArgumentException e) {
            SelfTest.log("\u0441\u0446\u0435\u043d\u0430\u0440\u0438\u0438 \u0432\u0438\u0437\u0443\u0430\u043b\u043e\u0432 \u043d\u0435 \u0437\u0430\u0433\u0440\u0443\u0437\u0438\u043b\u0438\u0441\u044c: " + e.getMessage());
            return VisualPlan.failed(e.getMessage());
        }
    }

    private static String env(String name, String fallback) {
        String value = System.getProperty(name.toLowerCase(Locale.ROOT).replace('_', '.'));
        if (value == null || value.trim().isEmpty()) {
            value = System.getenv(name);
        }
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    static List<Scene> scenesFrom(String spec) {
        ArrayList<Scene> out = new ArrayList<Scene>();
        for (String part : spec.split(";")) {
            int eq = part.indexOf(61);
            if (eq <= 0) continue;
            Scene scene = new Scene(part.substring(0, eq).trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", ""));
            for (String raw : part.substring(eq + 1).split(",")) {
                String[] stringArray;
                String piece = raw.trim();
                if (piece.isEmpty()) continue;
                int colon = piece.indexOf(58);
                List<String[]> list = scene.pieces;
                if (colon < 0) {
                    String[] stringArray2 = new String[2];
                    stringArray2[0] = piece;
                    stringArray = stringArray2;
                    stringArray2[1] = null;
                } else {
                    String[] stringArray3 = new String[2];
                    stringArray3[0] = piece.substring(0, colon);
                    stringArray = stringArray3;
                    stringArray3[1] = piece.substring(colon + 1);
                }
                list.add(stringArray);
            }
            if (scene.name.isEmpty() || scene.pieces.isEmpty()) continue;
            out.add(scene);
        }
        return out;
    }

    private void plan() {
        String unsupported;
        this.steps.add(new Step("title", 240000L){
            private long readyAt;

            @Override
            boolean poll(long now, long since) {
                if (!SelfTestRun.this.driver.titleReady()) {
                    return false;
                }
                if (this.readyAt == 0L) {
                    this.readyAt = now;
                    SelfTest.log("\u0433\u043b\u0430\u0432\u043d\u043e\u0435 \u043c\u0435\u043d\u044e \u0433\u043e\u0442\u043e\u0432\u043e");
                }
                return SelfTestRun.this.missingItems().isEmpty() || now - this.readyAt > 60000L;
            }

            @Override
            boolean continueAfterTimeout() {
                return false;
            }
        });
        this.steps.add(new Step("catalog", 1000L){

            @Override
            boolean poll(long now, long since) {
                List<String> missing = SelfTestRun.this.missingItems();
                if (!missing.isEmpty()) {
                    SelfTestRun.this.problems.add("\u043d\u0435\u0442 \u0432 \u043a\u0430\u0442\u0430\u043b\u043e\u0433\u0435: " + missing);
                }
                SelfTest.log("\u043a\u0430\u0442\u0430\u043b\u043e\u0433: " + SelfTestRun.this.count() + " \u0432\u0435\u0449\u0435\u0439, \u043d\u0435\u0442 " + missing);
                return true;
            }
        });
        if (this.visuals != null) {
            this.visuals.plan(this.core, this.driver, this.steps, this.shots, this.problems);
            this.steps.add(new Step("report", 5000L){

                @Override
                boolean poll(long now, long since) {
                    SelfTestRun.this.writeReport(now);
                    return true;
                }
            });
            return;
        }
        for (Scene scene : this.scenes) {
            this.scenePlan("title", scene, false);
        }
        String string = unsupported = this.world == null || this.world.equalsIgnoreCase("none") ? "\u043c\u0438\u0440 \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d" : this.driver.worldUnsupported();
        if (unsupported != null) {
            this.steps.add(this.note("world-skipped", "\u043c\u0438\u0440 \u043d\u0435 \u043e\u0442\u043a\u0440\u044b\u0442: " + unsupported));
        } else {
            this.steps.add(new Step("world-open", 180000L){
                private boolean asked;
                private long inAt;

                @Override
                boolean poll(long now, long since) {
                    if (!this.asked) {
                        this.asked = true;
                        SelfTestRun.this.driver.openWorld(SelfTestRun.this.world);
                        return false;
                    }
                    if (!SelfTestRun.this.driver.inWorld()) {
                        return false;
                    }
                    if (this.inAt == 0L) {
                        this.inAt = now;
                        SelfTestRun.this.driver.camera(0);
                    }
                    return now - this.inAt > 8000L;
                }

                @Override
                boolean continueAfterTimeout() {
                    SelfTestRun.this.problems.add("\u043c\u0438\u0440 \u043d\u0435 \u043e\u0442\u043a\u0440\u044b\u043b\u0441\u044f \u0437\u0430 180 \u0441, \u044d\u043a\u0440\u0430\u043d: " + SelfTestRun.this.screen());
                    SelfTestRun.this.skipWorld();
                    return true;
                }
            });
            for (Scene scene : this.scenes) {
                this.scenePlan("world", scene, true);
            }
            this.steps.add(new Step("camera-reset", 2000L){

                @Override
                boolean poll(long now, long since) {
                    SelfTestRun.this.driver.camera(0);
                    return true;
                }
            });
        }
        this.steps.add(new Step("report", 5000L){

            @Override
            boolean poll(long now, long since) {
                SelfTestRun.this.writeReport(now);
                return true;
            }
        });
        this.steps.add(new Step("telemetry", 10000L){

            @Override
            boolean poll(long now, long since) {
                SelfTest.runBeforeQuit();
                return true;
            }
        });
    }

    private String screen() {
        try {
            return this.driver.screenName();
        }
        catch (LinkageError | RuntimeException e) {
            return "?";
        }
    }

    private void skipWorld() {
        for (int i = this.index + 1; i < this.steps.size(); ++i) {
            if (!this.steps.get((int)i).name.equals("camera-reset")) continue;
            this.index = i - 1;
            return;
        }
    }

    private Step note(String name, final String text) {
        return new Step(name, 1000L){

            @Override
            boolean poll(long now, long since) {
                SelfTest.log(text);
                SelfTestRun.this.stepNote(text);
                return true;
            }
        };
    }

    private void scenePlan(final String phase, final Scene scene, final boolean inWorld) {
        final String tag = phase + "_" + scene.name;
        final String emote = SelfTestRun.emoteOf(scene);
        this.steps.add(new Step(tag + ":open", 10000L){
            private boolean asked;

            @Override
            boolean poll(long now, long since) {
                if (!this.asked) {
                    this.asked = true;
                    SelfTestRun.this.driver.openWardrobe();
                    return false;
                }
                return SelfTestRun.this.driver.wardrobeOpen();
            }
        });
        this.steps.add(new Step(tag + ":equip", 2000L){

            @Override
            boolean poll(long now, long since) {
                SelfTestRun.this.equip(scene, inWorld);
                return true;
            }
        });
        this.steps.add(new Step(tag + ":load", 26500L){
            private long loadedAt;
            private boolean played;

            @Override
            boolean poll(long now, long since) {
                if (emote != null && !this.played) {
                    this.played = true;
                    SelfTestRun.this.driver.playEmote(emote);
                }
                if (this.loadedAt == 0L && SelfTestRun.this.settled(scene)) {
                    this.loadedAt = now;
                }
                return this.loadedAt != 0L && now - this.loadedAt > 1500L;
            }

            @Override
            boolean continueAfterTimeout() {
                SelfTestRun.this.problems.add(tag + ": \u043c\u043e\u0434\u0435\u043b\u0438 \u043d\u0435 \u0437\u0430\u0433\u0440\u0443\u0437\u0438\u043b\u0438\u0441\u044c \u0437\u0430 " + 25L + " \u0441");
                return true;
            }
        });
        this.steps.add(this.shot(phase, scene.name, "wardrobe", tag + "_wardrobe.png", false));
        this.steps.add(this.shot(phase, scene.name, "bare", tag + "_bare.png", true));
        Step items = new Step(tag + ":items", 1000L){

            @Override
            boolean poll(long now, long since) {
                SelfTestRun.this.recordItems(phase, scene);
                return true;
            }
        };
        if (!inWorld) {
            this.steps.add(items);
        }
        if (emote != null && !inWorld) {
            this.steps.add(this.stopEmote(tag + ":stop-emote"));
        }
        this.steps.add(new Step(tag + ":close", 5000L){
            private boolean asked;

            @Override
            boolean poll(long now, long since) {
                if (!this.asked) {
                    this.asked = true;
                    SelfTestRun.this.driver.closeScreen();
                    return false;
                }
                return !SelfTestRun.this.driver.wardrobeOpen() && now - SelfTestRun.this.stepStartedAt > 300L;
            }
        });
        if (!inWorld) {
            return;
        }
        if (emote != null) {
            this.steps.add(new Step(tag + ":replay", 2000L){

                @Override
                boolean poll(long now, long since) {
                    SelfTestRun.this.driver.playEmote(emote);
                    return true;
                }
            });
        }
        this.steps.add(this.camera(tag + ":back", 1));
        this.steps.add(this.shot(phase, scene.name, "back", tag + "_back.png", false));
        this.steps.add(this.camera(tag + ":front", 2));
        this.steps.add(this.shot(phase, scene.name, "front", tag + "_front.png", false));
        this.steps.add(this.camera(tag + ":first", 0));
        this.steps.add(items);
        if (emote != null) {
            this.steps.add(this.stopEmote(tag + ":stop-emote"));
        }
    }

    private Step stopEmote(String name) {
        return new Step(name, 1000L){

            @Override
            boolean poll(long now, long since) {
                SelfTestRun.this.driver.stopEmote();
                return true;
            }
        };
    }

    private Step camera(String name, final int mode) {
        return new Step(name, 3000L){
            private boolean asked;

            @Override
            boolean poll(long now, long since) {
                if (!this.asked) {
                    this.asked = true;
                    SelfTestRun.this.driver.camera(mode);
                }
                return since > 1200L;
            }
        };
    }

    private Step shot(final String phase, final String scene, final String kind, final String file, final boolean bare) {
        return new Step(phase + "_" + scene + ":shot-" + kind, 15000L){
            private boolean hidden;
            private long hiddenAt;
            private Map<String, Object> record;

            @Override
            boolean poll(long now, long since) {
                if (bare && !this.hidden) {
                    this.hidden = true;
                    this.hiddenAt = now;
                    SelfTest.hideFigure(true);
                    return false;
                }
                if (bare && now - this.hiddenAt < 400L) {
                    return false;
                }
                if (this.record == null) {
                    this.record = new LinkedHashMap<String, Object>();
                    this.record.put("file", file);
                    this.record.put("phase", phase);
                    this.record.put("scene", scene);
                    this.record.put("kind", kind);
                    int[] rect = SelfTest.stage();
                    this.record.put("stage", rect == null ? null : SelfTestRun.toList(rect));
                    this.record.put("previews", SelfTest.previewsSnapshot());
                    this.record.put("glowHits", SelfTest.hits("glow"));
                    this.record.put("figureHits", SelfTest.hits("figure"));
                    final Map<String, Object> mine = this.record;
                    SelfTestRun.this.pendingShot = mine;
                    SelfTestRun.this.shots.add(mine);
                    try {
                        SelfTestRun.this.driver.screenshot(new File(SelfTest.dir(), file), new SelfTestDriver.Shot(){

                            @Override
                            public void done(boolean ok, String error, int width, int height) {
                                mine.put("ok", ok);
                                mine.put("width", width);
                                mine.put("height", height);
                                if (error != null) {
                                    mine.put("error", error);
                                }
                                mine.put("done", true);
                            }
                        });
                    }
                    catch (LinkageError | RuntimeException e) {
                        mine.put("ok", false);
                        mine.put("error", SelfTestRun.head(e));
                        mine.put("done", true);
                    }
                    return false;
                }
                if (this.record.get("done") == null) {
                    return false;
                }
                if (bare) {
                    SelfTest.hideFigure(false);
                }
                SelfTest.log("\u0441\u043d\u0438\u043c\u043e\u043a " + file + ": " + (Boolean.TRUE.equals(this.record.get("ok")) ? "\u043e\u043a" : this.record.get("error")));
                return true;
            }

            @Override
            boolean continueAfterTimeout() {
                SelfTest.hideFigure(false);
                if (this.record != null && this.record.get("done") == null) {
                    this.record.put("ok", false);
                    this.record.put("error", "\u0441\u043d\u0438\u043c\u043e\u043a \u043d\u0435 \u043f\u0440\u0438\u0448\u0451\u043b \u0437\u0430 15 \u0441");
                }
                return true;
            }
        };
    }

    private static String emoteOf(Scene scene) {
        return scene.name.equals("emote") && !scene.pieces.isEmpty() ? scene.pieces.get(0)[0] : null;
    }

    private int count() {
        int n = 0;
        for (Scene scene : this.scenes) {
            n += scene.pieces.size();
        }
        return n;
    }

    List<String> missingItems() {
        ArrayList<String> missing = new ArrayList<String>();
        for (Scene scene : this.scenes) {
            for (String[] piece : scene.pieces) {
                if (this.core.catalog().byId(piece[0]) != null) continue;
                missing.add(piece[0]);
            }
        }
        return missing;
    }

    private void equip(Scene scene, boolean inWorld) {
        UUID owner = this.driver.owner();
        if (owner == null) {
            if (inWorld) {
                this.problems.add(scene.name + ": \u043d\u0435\u043a\u043e\u043c\u0443 \u043d\u0430\u0434\u0435\u0442\u044c - \u0432 \u043c\u0438\u0440\u0435 \u043d\u0435\u0442 \u0438\u0433\u0440\u043e\u043a\u0430");
            } else {
                this.stepNote("\u0432 \u043c\u0435\u043d\u044e \u044d\u0442\u043e\u0439 \u0432\u0435\u0440\u0441\u0438\u0438 \u0444\u0438\u0433\u0443\u0440\u044b \u043d\u0435\u0442");
            }
            return;
        }
        ArrayList<EquippedCosmetic> worn = new ArrayList<EquippedCosmetic>();
        for (String[] piece : scene.pieces) {
            CosmeticItem item = this.core.catalog().byId(piece[0]);
            if (item == null || item.slot() == CosmeticSlot.EMOTE) continue;
            worn.add(new EquippedCosmetic(item.id(), item.slot(), -1, 0L, piece[1], null));
        }
        this.core.cosmetics().accept(owner, new CosmeticSet(worn));
        this.core.cosmetics().hold(owner, 900000L);
        SelfTest.log("\u043d\u0430\u0434\u0435\u0442\u043e \u043d\u0430 " + owner + ": " + scene.name + " " + worn.size() + " \u0432\u0435\u0449\u0435\u0439");
    }

    private boolean settled(Scene scene) {
        if (this.driver.owner() == null) {
            return true;
        }
        for (String[] piece : scene.pieces) {
            String state;
            if (this.core.catalog().byId(piece[0]) == null || "ready".equals(state = this.driver.assetState(piece[0])) || "failed".equals(state)) continue;
            return false;
        }
        return true;
    }

    private void recordItems(String phase, Scene scene) {
        for (String[] piece : scene.pieces) {
            CosmeticItem item = this.core.catalog().byId(piece[0]);
            LinkedHashMap<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("phase", phase);
            row.put("scene", scene.name);
            row.put("id", piece[0]);
            row.put("variant", piece[1]);
            row.put("slot", item == null ? null : item.slot().name());
            row.put("model", item == null ? null : item.modelId());
            row.put("state", item == null ? "missing" : (this.driver.owner() == null ? "no-figure" : this.driver.assetState(piece[0])));
            row.put("drawn", ModTelemetry.get().wasWorn(piece[0]));
            row.put("failed", ModTelemetry.get().hasFailed(piece[0]));
            this.items.add(row);
        }
    }

    public boolean finished() {
        return this.finished;
    }

    public void tick(long now) {
        boolean done;
        int tail;
        if (this.finished) {
            return;
        }
        int n = tail = this.visuals == null ? 2 : 1;
        if (now - this.startedAt > this.totalTimeout && this.index < this.steps.size() - tail) {
            this.problems.add("\u0441\u0430\u043c\u043e\u043f\u0440\u043e\u0432\u0435\u0440\u043a\u0430 \u043d\u0435 \u0443\u043b\u043e\u0436\u0438\u043b\u0430\u0441\u044c \u0432 " + this.totalTimeout / 60000L + " \u043c\u0438\u043d, \u0448\u0430\u0433 " + this.steps.get((int)this.index).name);
            this.index = this.steps.size() - tail;
            this.stepStartedAt = now;
        }
        if (this.index >= this.steps.size()) {
            this.finish();
            return;
        }
        Step step = this.steps.get(this.index);
        long since = now - this.stepStartedAt;
        String error = null;
        try {
            done = step.poll(now, since);
        }
        catch (LinkageError | RuntimeException e) {
            done = true;
            error = SelfTestRun.head(e);
            this.problems.add(step.name + ": " + error);
            SelfTest.log("\u0448\u0430\u0433 " + step.name + " \u0443\u043f\u0430\u043b: " + SelfTestRun.stackOf(e));
        }
        boolean timedOut = false;
        if (!done && since > step.timeout) {
            timedOut = true;
            SelfTest.log("\u0448\u0430\u0433 " + step.name + " \u043d\u0435 \u0443\u043b\u043e\u0436\u0438\u043b\u0441\u044f \u0432 " + step.timeout + " \u043c\u0441");
            if (!step.continueAfterTimeout()) {
                this.problems.add(step.name + ": \u043d\u0435 \u0443\u043b\u043e\u0436\u0438\u043b\u0441\u044f \u0432 " + step.timeout / 1000L + " \u0441, \u044d\u043a\u0440\u0430\u043d: " + this.screen());
                this.record(step, since, false, "timeout");
                this.index = Math.max(this.index, this.steps.size() - (this.visuals == null ? 2 : 1));
                this.stepStartedAt = now;
                return;
            }
            done = true;
        }
        if (!done) {
            return;
        }
        this.record(step, since, error == null && !timedOut, error != null ? error : (timedOut ? "timeout" : null));
        ++this.index;
        this.stepStartedAt = now;
        if (this.index >= this.steps.size()) {
            this.finish();
        }
    }

    private void stepNote(String text) {
        this.pendingNote = text;
    }

    private void record(Step step, long ms, boolean ok, String note) {
        LinkedHashMap<String, Object> row = new LinkedHashMap<String, Object>();
        row.put("step", step.name);
        row.put("ok", ok);
        row.put("ms", ms);
        if (note != null || this.pendingNote != null) {
            row.put("note", note != null ? note : this.pendingNote);
        }
        this.pendingNote = null;
        this.stepLog.add(row);
    }

    private void finish() {
        if (this.finished) {
            return;
        }
        this.finished = true;
        SelfTest.log("\u0441\u0430\u043c\u043e\u043f\u0440\u043e\u0432\u0435\u0440\u043a\u0430 \u0437\u0430\u043a\u043e\u043d\u0447\u0435\u043d\u0430, \u0432\u044b\u0445\u043e\u0434");
        try {
            this.driver.quit();
        }
        catch (LinkageError | RuntimeException e) {
            SelfTest.log("\u0432\u044b\u0445\u043e\u0434 \u043d\u0435 \u0443\u0434\u0430\u043b\u0441\u044f: " + SelfTestRun.stackOf(e));
        }
    }

    /*
     * WARNING - void declaration
     */
    void writeReport(long now) {
        Object var7_12;
        LinkedHashMap<String, Object> report = new LinkedHashMap<String, Object>();
        boolean shotsOk = !this.shots.isEmpty();
        for (Map<String, Object> map : this.shots) {
            shotsOk &= Boolean.TRUE.equals(map.get("ok"));
        }
        boolean itemsOk = true;
        for (Map<String, Object> map : this.items) {
            Object state = map.get("state");
            itemsOk &= ("ready".equals(state) || "no-figure".equals(state)) && !Boolean.TRUE.equals(map.get("failed"));
        }
        int n = ModTelemetry.get().errorsIn("render") + ModTelemetry.get().errorsIn("model") + ModTelemetry.get().errorsIn("figure") + ModTelemetry.get().errorsIn("wardrobe");
        report.put("ok", this.problems.isEmpty() && shotsOk && itemsOk && n == 0);
        report.put("version", this.version);
        try {
            var7_12 = this.driver.environment();
        }
        catch (LinkageError | RuntimeException e) {
            LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
            linkedHashMap.put("error", SelfTestRun.head(e));
            var7_12 = linkedHashMap;
        }
        report.put("environment", var7_12);
        report.put("durationSec", (now - this.startedAt) / 1000L);
        report.put("problems", this.problems);
        report.put("steps", this.stepLog);
        report.put("shots", this.shots);
        report.put("items", this.items);
        report.put("probes", SelfTest.hitsSnapshot());
        report.put("previews", SelfTest.previewsSnapshot());
        StringBuilder out = new StringBuilder(8192);
        SelfTestRun.json(out, report, 0);
        String body = out.toString();
        LinkedHashMap<String, Object> session = new LinkedHashMap<String, Object>();
        session.put("v", 1);
        String telemetry = ModTelemetry.get().toJson(session, now);
        body = body.substring(0, body.length() - 3) + ",\n  \"telemetry\": " + telemetry + "\n}\n";
        SelfTest.write("report.json", body);
        SelfTest.log("\u043e\u0442\u0447\u0451\u0442 \u0437\u0430\u043f\u0438\u0441\u0430\u043d: ok=" + report.get("ok") + ", \u043f\u0440\u043e\u0431\u043b\u0435\u043c " + this.problems.size());
    }

    static void json(StringBuilder out, Object value, int depth) {
        if (value == null) {
            out.append("null");
        } else if (value instanceof Boolean) {
            out.append(value.toString());
        } else if (value instanceof Float || value instanceof Double) {
            double d = ((Number)value).doubleValue();
            out.append(Double.isNaN(d) || Double.isInfinite(d) ? "null" : String.format(Locale.ROOT, "%.4f", d));
        } else if (value instanceof Number) {
            out.append(((Number)value).longValue());
        } else if (value instanceof Map) {
            out.append("{");
            boolean first = true;
            for (Object entryObj : ((Map)value).entrySet()) {
            Map.Entry entry = (Map.Entry)entryObj;
                out.append(first ? "\n" : ",\n");
                first = false;
                SelfTestRun.indent(out, depth + 1);
                out.append('\"').append(Json.escape(String.valueOf(entry.getKey()))).append("\": ");
                SelfTestRun.json(out, entry.getValue(), depth + 1);
            }
            if (!first) {
                out.append('\n');
                SelfTestRun.indent(out, depth);
            }
            out.append('}');
        } else if (value instanceof Collection) {
            out.append('[');
            boolean first = true;
            for (Object item : (Collection)value) {
                out.append(first ? "" : ", ");
                first = false;
                SelfTestRun.json(out, item, depth + 1);
            }
            out.append(']');
        } else {
            out.append('\"').append(Json.escape(value.toString())).append('\"');
        }
        if (depth == 0) {
            out.append('\n');
        }
    }

    private static void indent(StringBuilder out, int depth) {
        for (int i = 0; i < depth; ++i) {
            out.append("  ");
        }
    }

    private static List<Integer> toList(int[] values) {
        ArrayList<Integer> out = new ArrayList<Integer>();
        for (int value : values) {
            out.add(value);
        }
        return out;
    }

    static String head(Throwable e) {
        String message = e.getMessage();
        return e.getClass().getName() + (message == null ? "" : ": " + message);
    }

    static String stackOf(Throwable e) {
        StringWriter text = new StringWriter();
        e.printStackTrace(new PrintWriter(text));
        String all = text.toString();
        return all.length() > 4000 ? all.substring(0, 4000) : all;
    }

    static final class Scene {
        final String name;
        final List<String[]> pieces = new ArrayList<String[]>();

        Scene(String name) {
            this.name = name;
        }
    }

    static abstract class Step {
        final String name;
        final long timeout;

        Step(String name, long timeout) {
            this.name = name;
            this.timeout = timeout;
        }

        abstract boolean poll(long var1, long var3);

        boolean continueAfterTimeout() {
            return true;
        }
    }
}

