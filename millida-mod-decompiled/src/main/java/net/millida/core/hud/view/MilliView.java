/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import net.millida.core.combat.CombatPrefs;
import net.millida.core.friends.ChatDraft;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.SdlKeys;
import net.millida.core.hud.gfx.FlameSprite;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.i18n.Lang;
import net.millida.core.milli.MilliApi;
import net.millida.core.milli.MilliApply;
import net.millida.core.milli.MilliChange;
import net.millida.core.milli.MilliGame;
import net.millida.core.milli.MilliHooks;
import net.millida.core.milli.MilliPeek;
import net.millida.core.milli.MilliPose;
import net.millida.core.milli.MilliRig;
import net.millida.core.sound.UiSounds;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class MilliView {
    static final float GRAVITY = 2600.0f;
    static final float FEET = 0.947f;
    static final float RISE_FULL = 1.0f;
    static final float RISE_EYES = 0.42f;
    static final float RISE_SPROUT = 0.26f;
    static final float SIZE = 84.0f;
    static final float MAX_SCALE = 1.25f;
    static final int CHIPS = 6;
    static final int MAX_ROWS = 8;
    static final int MAX_LOG = 12;
    static final long THINK_MAX_MILLIS = 60000L;
    static final long REACT_MILLIS = 6000L;
    static final long DOZE_MILLIS = 90000L;
    private static final int KEY_ENTER_GLFW = 257;
    private static final int KEY_PAD_ENTER_GLFW = 335;
    private static final int KEY_ENTER_LWJGL = 28;
    private static final int KEY_PAD_ENTER_LWJGL = 156;
    private static MilliView shared;
    private static boolean peekedThisLaunch;
    private final Random random = new Random();
    private final Hits hits = new Hits();
    private final ChatDraft draft = new ChatDraft(500);
    private final List<Object[]> timers = new ArrayList<Object[]>();
    private MilliPose pose;
    private Scene scene;
    private Mode mode = Mode.STAND;
    private boolean onEdge = true;
    private float u = 0.2f;
    private float px;
    private float py;
    private float vx;
    private float vy;
    private float tx;
    private float speed;
    private float rise = 1.0f;
    private float riseTo = 1.0f;
    private float rot;
    private float holdX;
    private float holdY;
    private float holdOx;
    private float holdOy;
    private boolean bounced;
    private float hit;
    private boolean shaken;
    private Runnable after;
    private int gen;
    private int combo;
    private long pokeAt;
    private int pokes;
    private boolean flipped;
    private float path;
    private int turns;
    private int dir;
    private float strokeX;
    private long strokeAt;
    private long hoverSince;
    private boolean hoverPlayed;
    private long reactAt;
    private long landAt;
    private long lifeAt;
    private long checkAt;
    private long blinkAt;
    private long lastFrame;
    private long lastTouch;
    private long lastClick;
    private int lastMouseX = Integer.MIN_VALUE;
    private int lastMouseY = Integer.MIN_VALUE;
    private long menuMillis;
    private boolean hidden;
    private boolean quiet;
    private boolean loaded;
    private boolean peeking;
    private int peekStage;
    private long peekStageAt;
    private String tip = "";
    private boolean dragging;
    private boolean dragMoved;
    private boolean dragHand;
    private float dragX;
    private float dragY;
    private float dragLx;
    private int dragDirs;
    private int dragDir;
    private String flash = "";
    private long flashUntil;
    private Phase phase = Phase.IDLE;
    private boolean open;
    private long phaseAt;
    private String question = "";
    private String say = "";
    private int shown;
    private long talkAt;
    private String mood = "idle";
    private List<MilliChange> changes = new ArrayList<MilliChange>();
    private final Set<Integer> off = new HashSet<Integer>();
    private List<String> chips = new ArrayList<String>();
    private boolean noPlus;
    private MilliHooks.Pending pending;
    private int run;
    private final List<Object[]> undo = new ArrayList<Object[]>();
    private MilliApply.Applied lastApplied;
    private List<Object[]> frozen;
    private String note = "";
    private final List<String[]> log = new ArrayList<String[]>();
    private HudCanvas canvas;
    private MenuLook look;
    private Host host;
    private float edgeX;
    private float edgeY;
    private float edgeW;
    private int width;
    private int height;
    private float size;
    private int mouseX;
    private int mouseY;
    private long now;
    private Object texture;
    private String textureKey;
    private int[] uploaded;
    private boolean textureFailed;
    private float[] bubble;
    private Runnable closer;
    private String peekTip;
    private float header;
    private int uploads;
    private float[] tipBox;
    static final String[] CHIP_ICONS;

    MilliView() {
    }

    static synchronized MilliView shared() {
        if (shared == null) {
            shared = new MilliView();
        }
        return shared;
    }

    static boolean wanted(Scene scene) {
        if (!HudHooks.started() || !HudHooks.active("milli") || MilliRig.get() == null) {
            return false;
        }
        return scene == Scene.GAME || HudHooks.bool("milli", "show");
    }

    void frame(Scene where, HudCanvas canvas, MenuLook look, Host host, float edgeX, float edgeY, float edgeW, int width, int height, int mouseX, int mouseY, long now) {
        MilliRig rig = MilliRig.get();
        if (rig == null) {
            return;
        }
        if (this.pose == null) {
            this.pose = new MilliPose(rig);
        }
        this.canvas = canvas;
        this.look = look;
        this.host = host;
        this.edgeX = edgeX;
        this.edgeY = edgeY;
        this.edgeW = edgeW;
        this.width = width;
        this.height = height;
        this.now = now;
        this.size = look.u(84.0f) * this.sizeFactor();
        this.load();
        if (this.lastFrame != 0L && now - this.lastFrame > 500L) {
            this.scene = null;
        }
        if (where != this.scene) {
            this.scene = where;
            this.onEdge = true;
            this.mode = Mode.STAND;
            this.rot = 0.0f;
            this.vy = 0.0f;
            this.vx = 0.0f;
            this.dragging = false;
            if (where == Scene.GAME) {
                this.hidden = false;
                this.riseTo = 1.0f;
                this.open();
            }
        }
        long dt = this.lastFrame == 0L ? 16L : Math.max(0L, Math.min(100L, now - this.lastFrame));
        this.lastFrame = now;
        if (where == Scene.MENU) {
            this.menuMillis += dt;
        }
        this.pointer(mouseX, mouseY);
        this.timers();
        this.talk();
        this.poll();
        this.life();
        this.tick(Math.min(0.033f, (float)dt / 1000.0f));
        this.hits.clear();
        this.place();
        this.drawPet();
        this.drawTip();
        this.bubble = null;
        if (this.open) {
            this.drawBubble();
        } else {
            this.drawUndoChip();
        }
    }

    private float sizeFactor() {
        String value;
        ModuleState state = HudHooks.state("milli");
        String string = value = state == null ? "normal" : state.text("size");
        return "small".equals(value) ? 0.75f : ("big".equals(value) ? 1.25f : 1.0f);
    }

    private void load() {
        HudSettings settings;
        if (this.loaded) {
            return;
        }
        this.loaded = true;
        Hud hud = HudHooks.hud();
        HudSettings hudSettings = settings = hud == null ? null : hud.settings();
        if (settings != null) {
            this.hidden = settings.milliHidden();
            this.quiet = settings.milliQuiet();
            this.u = settings.milliAt();
            if (this.hidden) {
                this.riseTo = 0.26f;
                this.rise = 0.26f;
            }
        }
        this.lastTouch = this.now;
    }

    private void persist() {
        HudSettings settings;
        Hud hud = HudHooks.hud();
        HudSettings hudSettings = settings = hud == null ? null : hud.settings();
        if (settings != null) {
            settings.milliHidden(this.hidden);
            settings.milliQuiet(this.quiet);
            settings.milliAt(this.u);
            hud.save();
        }
    }

    private float k() {
        return this.look.k;
    }

    private boolean busy() {
        return this.mode == Mode.AIR || this.mode == Mode.HELD;
    }

    private float floor() {
        return this.height;
    }

    private float spanLeft() {
        return this.onEdge ? this.edgeX : 0.0f;
    }

    private float spanWidth() {
        return this.onEdge ? this.edgeW : (float)this.width;
    }

    private float spanTop() {
        return this.onEdge ? this.edgeY : this.floor();
    }

    private void play(String state, long millis) {
        this.flash = state;
        this.flashUntil = this.now + millis;
    }

    private void play(String state) {
        this.play(state, MilliView.cue(state));
    }

    static long cue(String state) {
        switch (state) {
            case "poke1": 
            case "hop": 
            case "five": {
                return 1000L;
            }
            case "poke2": {
                return 1100L;
            }
            case "poke3": 
            case "grumpy": 
            case "purr": {
                return 1200L;
            }
            case "wake": {
                return 800L;
            }
            case "wow": 
            case "wobble": 
            case "surprise": {
                return 900L;
            }
            case "joy": 
            case "laugh": 
            case "stretch": 
            case "tap": {
                return 1600L;
            }
            case "dizzy": {
                return 2000L;
            }
            case "flip": {
                return 700L;
            }
            case "hi": {
                return 1440L;
            }
            case "look": {
                return 2400L;
            }
            case "yawn": {
                return 2200L;
            }
            case "love": {
                return 2400L;
            }
            case "wave": {
                return 1500L;
            }
        }
        return 1500L;
    }

    private String mood() {
        if (!this.flash.isEmpty() && this.now < this.flashUntil) {
            return this.flash;
        }
        this.flash = "";
        switch (this.phase.ordinal()) {
            case 1: {
                return "think";
            }
            case 2: {
                return "talk";
            }
            case 3: {
                return this.mood;
            }
            case 6: {
                return "sad";
            }
            case 7: {
                return "sleep";
            }
            case 8: 
            case 9: {
                return "worry";
            }
        }
        return !this.open && this.now - this.lastTouch > 90000L && this.scene == Scene.MENU ? "sleep" : "idle";
    }

    private void tick(float dt) {
        float s = this.size;
        float k = this.k();
        if (this.mode == Mode.HELD) {
            float f = 1.0f - (float)Math.exp(-dt * 22.0f);
            float targetX = this.holdX - this.holdOx;
            float targetY = this.holdY - this.holdOy;
            float dx = (targetX - this.px) * f;
            float dy = (targetY - this.py) * f;
            this.px += dx;
            this.py += dy;
            this.vx += (dx / Math.max(dt, 0.004f) - this.vx) * 0.25f;
            this.vy += (dy / Math.max(dt, 0.004f) - this.vy) * 0.25f;
            this.rot += (MilliView.clamp(this.vx / k * 0.03f, -40.0f, 40.0f) - this.rot) * 0.2f;
        } else if (this.mode == Mode.AIR) {
            float before = this.py + s * 0.947f;
            this.vy += 2600.0f * k * dt;
            this.px += this.vx * dt;
            this.py += this.vy * dt;
            this.rot *= (float)Math.exp(-dt * 6.0f);
            if (this.px < 0.0f || this.px > (float)this.width - s) {
                this.px = MilliView.clamp(this.px, 0.0f, (float)this.width - s);
                if (Math.abs(this.vx) > 700.0f * k) {
                    this.play("shock", 900L);
                }
                this.vx *= -0.5f;
            }
            if (this.py < -s * 0.5f && this.vy < 0.0f) {
                this.py = -s * 0.5f;
                this.vy *= -0.3f;
            }
            float feet = this.py + s * 0.947f;
            float cx = this.px + s / 2.0f;
            if (this.vy > 0.0f && before <= this.edgeY + 2.0f && feet >= this.edgeY && cx > this.edgeX && cx < this.edgeX + this.edgeW) {
                this.land(true);
            } else if (feet >= this.floor()) {
                this.land(false);
            }
        } else if (this.mode == Mode.WALK) {
            float w = Math.max(1.0f, this.spanWidth() - s);
            float d = this.tx - this.u;
            float step = this.speed * k * dt / w;
            if (Math.abs(d) <= step) {
                this.u = this.tx;
                this.mode = Mode.STAND;
                Runnable then = this.after;
                this.after = null;
                if (then != null) {
                    then.run();
                }
            } else {
                this.u += Math.signum(d) * step;
            }
        }
        if (this.rise != this.riseTo) {
            float step = dt * 2.6f;
            this.rise = Math.abs(this.riseTo - this.rise) <= step ? this.riseTo : this.rise + Math.signum(this.riseTo - this.rise) * step;
        }
    }

    private void land(boolean edge) {
        float s = this.size;
        float k = this.k();
        float v = this.vy / k;
        this.onEdge = edge;
        this.py = this.spanTop() - s * 0.947f;
        if (v > 900.0f && !this.bounced) {
            this.bounced = true;
            this.vy = -this.vy * 0.32f;
            this.vx *= 0.55f;
            this.hit = Math.max(this.hit, v);
            return;
        }
        float hard = Math.max(v, this.hit);
        boolean wasShaken = this.shaken;
        this.u = MilliView.clamp((this.px - this.spanLeft()) / Math.max(1.0f, this.spanWidth() - s), 0.0f, 1.0f);
        this.mode = Mode.STAND;
        this.rot = 0.0f;
        this.vy = 0.0f;
        this.vx = 0.0f;
        this.bounced = false;
        this.hit = 0.0f;
        this.shaken = false;
        this.landAt = this.now;
        if (wasShaken || hard > 2000.0f) {
            this.play("dizzy");
        } else if (hard > 500.0f) {
            this.play("wobble");
        } else {
            this.play("tap", 700L);
        }
        if (edge) {
            this.persist();
        }
    }

    private void leap(float to) {
        float s = this.size;
        float k = this.k();
        float targetX = this.edgeX + to * Math.max(0.0f, this.edgeW - s);
        float targetY = this.edgeY - s * 0.947f;
        float g = 2600.0f * k;
        float apex = Math.min(this.py, targetY) - 40.0f * k;
        float up = (float)Math.sqrt(2.0f * g * Math.max(1.0f, this.py - apex));
        float t = up / g + (float)Math.sqrt(2.0f * Math.max(0.0f, targetY - apex) / g);
        this.mode = Mode.AIR;
        this.vy = -up;
        this.vx = (targetX - this.px) / t;
        this.riseTo = 1.0f;
        this.rise = 1.0f;
        this.play("joy", 900L);
    }

    private void hop(float v) {
        if (this.busy() || this.hidden) {
            return;
        }
        this.mode = Mode.AIR;
        this.vy = -v * this.k();
        this.vx = 0.0f;
    }

    private void walk(float to, float pace, Runnable then) {
        if (this.busy() || this.hidden && then == null) {
            return;
        }
        this.tx = MilliView.clamp(to, 0.0f, 1.0f);
        this.speed = pace > 0.0f ? pace : (this.open ? 500.0f : 80.0f);
        this.mode = Mode.WALK;
        this.after = then;
    }

    private void toTab(float pace) {
        float[] tab;
        float[] fArray = tab = this.host == null ? null : this.host.tab();
        if (tab == null || !this.onEdge || this.scene != Scene.MENU) {
            return;
        }
        float s = this.size;
        this.walk((tab[0] + tab[2] / 2.0f - s / 2.0f - this.edgeX) / Math.max(1.0f, this.edgeW - s), pace, null);
    }

    private void point() {
        if (this.scene != Scene.MENU || !this.onEdge || this.host == null) {
            return;
        }
        for (MilliChange change : this.changes) {
            if (change.id == null || change.type == MilliChange.Type.ACT) continue;
            this.host.showModule(change.id);
            this.later(60L, new Runnable(){

                @Override
                public void run() {
                    MilliView.this.toTab(520.0f);
                }
            });
            return;
        }
    }

    private void place() {
        float s = this.size;
        if (!this.busy()) {
            this.px = this.spanLeft() + MilliView.clamp(this.u, 0.0f, 1.0f) * Math.max(0.0f, this.spanWidth() - s);
            this.py = this.spanTop() - s * 0.947f;
        }
    }

    private void later(long delay, Runnable action) {
        this.timers.add(new Object[]{this.now + delay, this.gen, action});
    }

    private void timers() {
        ArrayList<Runnable> due = new ArrayList<Runnable>();
        Iterator<Object[]> it = this.timers.iterator();
        while (it.hasNext()) {
            Object[] timer = it.next();
            if ((Long)timer[0] > this.now) continue;
            it.remove();
            if ((Integer)timer[1] != this.gen) continue;
            due.add((Runnable)timer[2]);
        }
        for (Runnable action : due) {
            action.run();
        }
    }

    private void life() {
        if (this.now >= this.blinkAt) {
            this.pose.blink(this.now);
            this.blinkAt = this.now + 2400L + (long)this.random.nextInt(4400);
        }
        if (this.now >= this.checkAt) {
            this.checkAt = this.now + 400L;
            if (MilliPeek.may(this.situation())) {
                this.startPeek();
            }
            if (!(this.onEdge || this.mode != Mode.STAND || this.hidden || this.open || this.now - this.landAt <= 3200L)) {
                this.leap(0.15f + this.random.nextFloat() * 0.7f);
            }
        }
        this.peekStep();
        if (this.lifeAt == 0L) {
            this.lifeAt = this.now + 5000L + (long)this.random.nextInt(5000);
        }
        if (this.now < this.lifeAt) {
            return;
        }
        this.lifeAt = this.now + 5000L + (long)this.random.nextInt(5000);
        if (this.open || this.hidden || this.mode != Mode.STAND || !this.onEdge || !this.flash.isEmpty() || this.scene == Scene.GAME || this.over() || this.now - this.landAt < 4000L || this.now - this.lastTouch > 90000L) {
            return;
        }
        float roll = this.random.nextFloat();
        if (roll < 0.4f) {
            this.walk(this.u + (this.random.nextFloat() - 0.5f) * 0.5f, 0.0f, null);
        } else if (roll < 0.55f) {
            this.play("look");
        } else if (roll < 0.67f) {
            this.play("stretch");
        } else if (roll < 0.79f) {
            this.play("tap");
        } else if (roll < 0.87f) {
            this.play("yawn");
        } else if (roll < 0.94f) {
            this.hop(380.0f);
        } else {
            this.riseTo = 0.42f;
            this.later(2600L, new Runnable(){

                @Override
                public void run() {
                    if (!MilliView.this.hidden) {
                        MilliView.this.riseTo = 1.0f;
                    }
                }
            });
        }
    }

    private MilliPeek.Situation situation() {
        MilliPeek.Situation s = new MilliPeek.Situation();
        Hud hud = HudHooks.hud();
        s.hidden = this.hidden;
        s.quiet = this.quiet || !HudHooks.bool("milli", "peek");
        s.peeking = this.peeking;
        s.peekedThisLaunch = peekedThisLaunch;
        s.peeks = hud == null || hud.settings() == null ? MilliPeek.WAITS.length : hud.settings().milliPeeks();
        s.inWorld = this.scene != Scene.MENU || hud != null && hud.game() != null && hud.game().inWorld;
        s.fighting = CombatPrefs.shown(this.now) != null;
        s.typing = !this.draft.text().isEmpty();
        s.bubbleOpen = this.open;
        s.held = this.dragging || this.busy();
        s.menuMillis = this.menuMillis;
        s.sinceTouch = this.now - this.lastTouch;
        return s;
    }

    static void reactTile(boolean on) {
        MilliView view = shared;
        if (view != null) {
            view.react(true, on);
        }
    }

    static void reactTab() {
        MilliView view = shared;
        if (view != null) {
            view.react(false, false);
        }
    }

    private void react(boolean tile, boolean on) {
        if (this.scene != Scene.MENU || this.hidden || this.open || this.busy() || this.pose == null) {
            return;
        }
        if (this.now - this.reactAt < 6000L) {
            return;
        }
        this.reactAt = this.now;
        if (tile) {
            this.play(on ? "joy" : "look", 1200L);
        } else {
            this.later(30L, new Runnable(){

                @Override
                public void run() {
                    MilliView.this.toTab(260.0f);
                }
            });
        }
    }

    private void hide() {
        final int mine = ++this.gen;
        this.close();
        this.tip = "";
        this.menuMillis = 0L;
        final Runnable sink = new Runnable(){

            @Override
            public void run() {
                MilliView.this.hidden = true;
                MilliView.this.mode = Mode.STAND;
                MilliView.this.riseTo = 0.26f;
                MilliView.this.persist();
            }
        };
        if (!this.onEdge) {
            this.onEdge = true;
            this.u = this.u < 0.5f ? 0.02f : 0.98f;
            sink.run();
            return;
        }
        this.hidden = false;
        this.play("wave", 700L);
        this.later(500L, new Runnable(){

            @Override
            public void run() {
                if (mine == MilliView.this.gen) {
                    MilliView.this.walk(MilliView.this.u < 0.5f ? 0.02f : 0.98f, 420.0f, sink);
                }
            }
        });
    }

    private void back() {
        ++this.gen;
        this.hidden = false;
        this.riseTo = 1.0f;
        this.tip = "";
        this.peeking = false;
        this.peekStage = 0;
        this.mode = Mode.STAND;
        this.persist();
        this.play("joy", 1400L);
        this.later(350L, new Runnable(){

            @Override
            public void run() {
                if (!MilliView.this.hidden && MilliView.this.mode == Mode.STAND) {
                    MilliView.this.hop(520.0f);
                }
            }
        });
    }

    private void startPeek() {
        Hud hud = HudHooks.hud();
        if (hud == null || hud.settings() == null) {
            return;
        }
        peekedThisLaunch = true;
        this.peeking = true;
        int number = hud.settings().milliPeeks() + 1;
        hud.settings().milliPeeks(number);
        hud.save();
        String key = MilliPeek.tipKey(number);
        this.tip = "";
        this.peekTip = key;
        this.peekStage = 1;
        this.peekStageAt = this.now;
        this.riseTo = 0.42f;
        this.play("look", 1800L);
    }

    private void peekStep() {
        if (this.peekStage == 0) {
            return;
        }
        if (!this.hidden || this.dragging) {
            this.peekStage = 0;
            this.peeking = false;
            return;
        }
        long since = this.now - this.peekStageAt;
        if (this.peekStage == 1 && since >= 1700L) {
            this.riseTo = 0.8f;
            this.play("wave", 3200L);
            this.tip = this.peekTip == null ? "" : Lang.tr(this.peekTip);
            this.peekStage = 2;
            this.peekStageAt = this.now;
        } else if (this.peekStage == 2 && since >= (this.tip.isEmpty() ? 2600L : 4200L) && !this.overPetOrTip()) {
            this.play("surprise", 600L);
            this.peekStage = 3;
            this.peekStageAt = this.now;
        } else if (this.peekStage == 3 && since >= 450L) {
            this.tip = "";
            this.riseTo = 0.26f;
            this.peekStage = 0;
            this.peeking = false;
            this.menuMillis = 0L;
        }
    }

    private void beQuiet() {
        this.quiet = true;
        this.tip = "";
        this.riseTo = 0.26f;
        this.peekStage = 0;
        this.peeking = false;
        ++this.gen;
        this.persist();
    }

    private boolean over() {
        return this.overPet(this.mouseX, this.mouseY);
    }

    private boolean overPet(int x, int y) {
        float s = this.size;
        float sunk = this.sunk();
        float top = this.py + sunk + (this.hidden ? s * 0.05f : s * 0.12f);
        float bottom = Math.min(this.py + sunk + s * 0.96f, this.onEdge && !this.busy() ? this.edgeY : Float.MAX_VALUE);
        return (float)x >= this.px + s * 0.12f && (float)x < this.px + s * 0.88f && (float)y >= top && (float)y < bottom;
    }

    private boolean overHand(int x, int y) {
        float s = this.size;
        float ly = ((float)y - this.py - this.sunk()) / s;
        float lx = ((float)x - this.px) / s;
        return ly > 0.52f && ly < 0.7f && (lx < 0.22f || lx > 0.78f);
    }

    private boolean overPetOrTip() {
        if (this.over()) {
            return true;
        }
        float[] box = this.tipBox;
        return box != null && (float)this.mouseX >= box[0] && (float)this.mouseX < box[0] + box[2] && (float)this.mouseY >= box[1] && (float)this.mouseY < box[1] + box[3];
    }

    private void pointer(int x, int y) {
        this.mouseX = x;
        this.mouseY = y;
        if (x != this.lastMouseX || y != this.lastMouseY) {
            if (this.lastMouseX != Integer.MIN_VALUE) {
                this.lastTouch = this.now;
            }
            if (!this.dragging) {
                this.stroke(x);
            }
            this.lastMouseX = x;
            this.lastMouseY = y;
        }
        if (this.pose != null) {
            float s = this.size;
            float dx = (float)x - this.px - s / 2.0f;
            float dy = (float)y - this.py - this.sunk() - s * 0.2f;
            float len = (float)Math.max(1.0, Math.hypot(dx, dy));
            int steps = len < s * 0.3f ? 0 : (len < s * 1.5f ? 1 : 2);
            this.pose.gaze(Math.round(dx / len * (float)steps), Math.round(dy / len * (float)steps));
        }
    }

    private void stroke(int x) {
        int sign;
        if (!this.over() || this.hidden) {
            this.hoverSince = 0L;
            this.hoverPlayed = false;
            this.path = 0.0f;
            this.turns = 0;
            this.dir = 0;
            return;
        }
        if (this.hoverSince == 0L) {
            this.hoverSince = this.now;
        }
        if (this.now - this.strokeAt > 900L) {
            this.path = 0.0f;
            this.turns = 0;
            this.dir = 0;
            this.strokeX = x;
        }
        this.strokeAt = this.now;
        float dx = (float)x - this.strokeX;
        this.strokeX = x;
        if (Math.abs(dx) < 1.0f) {
            return;
        }
        int n = sign = dx > 0.0f ? 1 : -1;
        if (this.dir != 0 && sign != this.dir) {
            ++this.turns;
        }
        this.dir = sign;
        this.path += Math.abs(dx) / this.k();
        if (this.turns >= 2 && this.path >= Math.max(40.0f, 75.6f) && !"purr".equals(this.flash)) {
            this.path = 0.0f;
            this.turns = 0;
            this.play("purr", 1200L);
        }
    }

    private void hoverHi() {
        if (this.hoverSince != 0L && !this.hoverPlayed && this.now - this.hoverSince >= 1400L && this.over() && !this.open && !this.dragging && this.flash.isEmpty() && !this.hidden) {
            this.hoverPlayed = true;
            this.play("hi");
        }
    }

    boolean press(int x, int y, int button) {
        if (this.pose == null || this.scene == null) {
            return false;
        }
        this.lastTouch = this.now;
        if (button == 0 && this.overPet(x, y)) {
            this.dragging = true;
            this.dragMoved = false;
            this.dragX = x;
            this.dragY = y;
            this.dragLx = x;
            this.dragDirs = 0;
            this.dragDir = 0;
            this.dragHand = this.overHand(x, y);
            return true;
        }
        if (this.hits.click(x, y, button)) {
            return true;
        }
        float[] box = this.bubble;
        if (box != null && (float)x >= box[0] && (float)x < box[0] + box[2] && (float)y >= box[1] && (float)y < box[1] + box[3]) {
            return true;
        }
        if (this.open && this.phase == Phase.IDLE && this.scene != Scene.GAME) {
            this.close();
        }
        return this.scene == Scene.GAME;
    }

    boolean drag(int x, int y) {
        int sign;
        if (!this.dragging) {
            return false;
        }
        this.mouseX = x;
        this.mouseY = y;
        if (!this.dragMoved && Math.hypot((float)x - this.dragX, (float)y - this.dragY) > (double)(6.0f * Math.max(0.5f, this.k()))) {
            ++this.gen;
            this.dragMoved = true;
            this.tip = "";
            this.peekStage = 0;
            this.peeking = false;
            if (this.hidden) {
                this.hidden = false;
                this.persist();
            }
            this.mode = Mode.HELD;
            this.riseTo = 1.0f;
            this.rise = 1.0f;
            this.vy = 0.0f;
            this.vx = 0.0f;
            this.holdOx = this.size / 2.0f;
            this.holdOy = this.size * 0.3f;
            this.play("drag", 100000000L);
        }
        if (!this.dragMoved) {
            return true;
        }
        this.holdX = x;
        this.holdY = y;
        int n = sign = (float)x > this.dragLx ? 1 : -1;
        if (Math.abs((float)x - this.dragLx) > 14.0f * this.k()) {
            if (this.dragDir != 0 && sign != this.dragDir) {
                ++this.dragDirs;
            }
            this.dragDir = sign;
            this.dragLx = x;
        }
        return true;
    }

    boolean release(int x, int y) {
        if (!this.dragging) {
            return false;
        }
        this.dragging = false;
        if (this.dragMoved) {
            float k = this.k();
            this.mode = Mode.AIR;
            this.vx = MilliView.clamp(this.vx, -2200.0f * k, 2200.0f * k);
            this.vy = MilliView.clamp(this.vy, -2000.0f * k, 2000.0f * k);
            this.bounced = false;
            this.hit = 0.0f;
            this.shaken = this.dragDirs >= 6;
            this.play(Math.hypot(this.vx / k, this.vy / k) > 1300.0 ? "shock" : "wow", 100000000L);
            return true;
        }
        if (this.now - this.lastClick < 320L && !this.busy() && !this.hidden) {
            this.flipped = !this.flipped;
            this.play("flip");
        }
        this.lastClick = this.now;
        if (this.hidden) {
            this.back();
            return true;
        }
        if (this.dragHand) {
            this.play("five");
            this.hop(260.0f);
            return true;
        }
        this.poke();
        if (!this.open) {
            this.open();
        }
        return true;
    }

    private void poke() {
        this.combo = this.now - this.pokeAt < 650L ? this.combo + 1 : 1;
        this.pokeAt = this.now;
        if (this.combo >= 6) {
            this.combo = 0;
            this.play("dizzy");
        } else if (this.combo >= 4) {
            this.play("grumpy");
        } else {
            this.play("poke" + (1 + this.pokes++ % 3));
        }
    }

    private void open() {
        if (!MilliHooks.askable()) {
            return;
        }
        if (this.open) {
            return;
        }
        MilliHooks.status();
        this.lastTouch = this.now;
        this.open = true;
        this.say = "";
        this.question = "";
        this.changes = new ArrayList<MilliChange>();
        this.frozen = null;
        this.setPhase(Phase.IDLE);
        this.hidden = false;
        this.riseTo = 1.0f;
        this.play("wave", 1400L);
    }

    private void close() {
        ++this.run;
        this.open = false;
        this.draft.clear();
        if (this.phase != Phase.DONE) {
            this.say = "";
            this.changes = new ArrayList<MilliChange>();
            this.frozen = null;
            this.phase = Phase.IDLE;
        }
        if (this.scene == Scene.GAME && this.closer != null) {
            this.closer.run();
        }
    }

    private void setPhase(Phase next) {
        this.phase = next;
        this.phaseAt = this.now;
    }

    private void ask(String text) {
        String clean = text.trim();
        if (clean.isEmpty() || this.phase == Phase.THINK || this.phase == Phase.TALK) {
            return;
        }
        ++this.run;
        this.question = clean.length() > 500 ? clean.substring(0, 500) : clean;
        this.draft.clear();
        this.off.clear();
        this.chips = new ArrayList<String>();
        this.changes = new ArrayList<MilliChange>();
        this.frozen = null;
        this.say = "";
        this.note = "";
        MilliApi.Status status = MilliHooks.status();
        boolean bl = this.noPlus = status != null && !status.plus;
        if (status != null && status.left <= 0 && status.limit > 0) {
            this.setPhase(Phase.LIMIT);
            return;
        }
        this.setPhase(Phase.THINK);
        this.pending = MilliHooks.ask(this.question, new ArrayList<String[]>(this.log));
    }

    private void poll() {
        this.hoverHi();
        MilliHooks.Pending current = this.pending;
        if (!(this.phase != Phase.THINK || current != null && current.done() || this.now - this.phaseAt <= 60000L)) {
            this.pending = null;
            this.setPhase(Phase.ERROR);
            UiSounds.error();
            return;
        }
        if (current == null || !current.done() || this.phase != Phase.THINK) {
            if (this.phase != Phase.THINK) {
                this.pending = null;
            }
            return;
        }
        this.pending = null;
        MilliApi.Outcome outcome = current.outcome();
        if (outcome.failure != null) {
            switch (outcome.failure) {
                case LIMIT: {
                    MilliApi.Status status = MilliHooks.status();
                    this.noPlus = status == null || !status.plus;
                    this.setPhase(Phase.LIMIT);
                    break;
                }
                case CLOSED: {
                    this.setPhase(Phase.CLOSED);
                    break;
                }
                case BLOCKED: {
                    this.setPhase(Phase.BLOCKED);
                    break;
                }
                default: {
                    this.setPhase(Phase.ERROR);
                }
            }
            UiSounds.error();
            return;
        }
        MilliApi.Answer answer = outcome.answer;
        Hud hud = HudHooks.hud();
        MilliGame game = hud == null ? null : new MilliGame(hud);
        ArrayList<MilliChange> useful = new ArrayList<MilliChange>();
        for (MilliChange change : answer.changes) {
            if (game == null || MilliApply.idle(change, game)) continue;
            useful.add(change);
        }
        this.changes = useful;
        this.chips = new ArrayList<String>(answer.chips);
        this.mood = answer.mood;
        String string = this.say = answer.say.isEmpty() ? Lang.tr("milli.ready") : answer.say;
        if (!answer.changes.isEmpty() && useful.isEmpty()) {
            this.say = this.say + " " + Lang.tr("milli.already");
        }
        this.shown = 0;
        this.talkAt = this.now;
        this.setPhase(Phase.TALK);
    }

    private void talk() {
        if (this.phase != Phase.TALK) {
            return;
        }
        this.shown = (int)Math.min((long)this.say.length(), (this.now - this.talkAt) / 26L * 2L);
        if (this.shown >= this.say.length()) {
            this.log.add(new String[]{this.question, this.say});
            while (this.log.size() > 12) {
                this.log.remove(0);
            }
            this.setPhase(Phase.ANSWER);
            this.point();
        }
    }

    private List<MilliChange> picked() {
        ArrayList<MilliChange> out = new ArrayList<MilliChange>();
        for (int i = 0; i < this.changes.size(); ++i) {
            if (this.off.contains(i)) continue;
            out.add(this.changes.get(i));
        }
        return out;
    }

    private void apply() {
        if (this.phase != Phase.ANSWER && this.phase != Phase.REVERTED || this.now - this.phaseAt < 350L) {
            return;
        }
        Hud hud = HudHooks.hud();
        ArrayList<MilliChange> list = new ArrayList<MilliChange>();
        for (MilliChange milliChange : this.picked()) {
            if (this.phase == Phase.REVERTED && milliChange.lasting()) continue;
            list.add(milliChange);
        }
        if (hud == null || list.isEmpty()) {
            return;
        }
        MilliGame game = new MilliGame(hud);
        this.frozen = new ArrayList<Object[]>();
        for (MilliChange change : this.changes) {
            this.frozen.add(new Object[]{change, change.type == MilliChange.Type.ACT ? null : game.read(change)});
        }
        MilliApply.Applied applied = MilliApply.apply(list, game);
        if (!applied.failed.isEmpty() && HudHooks.logger() != null) {
            HudHooks.logger().warn("Milli: not applied " + applied.failed);
        }
        this.lastApplied = applied;
        this.undo.add(new Object[]{this.question, applied, new ArrayList<MilliChange>(this.changes), new HashSet<Integer>(this.off)});
        this.note = "";
        this.setPhase(Phase.DONE);
        this.play("happy", 1700L);
        UiSounds.equip();
    }

    private void revert() {
        if (this.undo.isEmpty()) {
            return;
        }
        Object[] last = this.undo.remove(this.undo.size() - 1);
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return;
        }
        ++this.run;
        MilliApply.Applied applied = (MilliApply.Applied)last[1];
        MilliApply.revert(applied, new MilliGame(hud));
        String string = this.note = applied.lasting() ? Lang.tr("milli.lasting") : "";
        if (this.open) {
            List before;
            this.question = (String)last[0];
            this.changes = before = (List)last[2];
            this.setPhase(Phase.REVERTED);
        } else {
            this.changes = new ArrayList<MilliChange>();
            this.frozen = null;
            this.setPhase(Phase.IDLE);
        }
        this.play("rewind", 1600L);
    }

    private void cancel() {
        ++this.run;
        this.pending = null;
        this.say = "";
        this.changes = new ArrayList<MilliChange>();
        this.frozen = null;
        this.setPhase(Phase.IDLE);
    }

    boolean typing() {
        return this.open && this.pose != null;
    }

    boolean type(char character) {
        if (!this.open || character < ' ' || character == '\u007f') {
            return this.open;
        }
        this.lastTouch = this.now;
        this.draft.type(character);
        return true;
    }

    boolean backspace() {
        if (!this.open) {
            return false;
        }
        this.draft.backspace();
        return true;
    }

    boolean key(int code, boolean glfw) {
        if (!this.open) {
            return false;
        }
        this.lastTouch = this.now;
        if (MilliView.enter(code, glfw)) {
            if (!this.draft.text().trim().isEmpty()) {
                this.ask(this.draft.text());
            } else if (this.phase == Phase.ANSWER && !this.changes.isEmpty()) {
                this.apply();
            } else if (this.phase == Phase.ERROR && !this.question.isEmpty()) {
                String again = this.question;
                this.setPhase(Phase.IDLE);
                this.ask(again);
            }
            return true;
        }
        return true;
    }

    static boolean enter(int code, boolean glfw) {
        if (glfw) {
            int key = SdlKeys.fromGame(code);
            return key == 257 || key == 335;
        }
        return code == 28 || code == 156;
    }

    boolean escape() {
        if (!this.open) {
            return false;
        }
        if (this.phase == Phase.THINK || this.phase == Phase.ANSWER) {
            this.cancel();
            return true;
        }
        this.close();
        return true;
    }

    void header(float drop) {
        this.header = drop;
    }

    void closer(Runnable value) {
        this.closer = value;
    }

    private float sunk() {
        return this.busy() || !this.onEdge && !this.hidden ? 0.0f : (this.rise < 1.0f ? Math.max(0.0f, 0.947f - this.rise) * this.size : 0.0f);
    }

    private void drawPet() {
        boolean behind;
        this.pose.state(this.mood(), this.now);
        this.pose.flag(MilliRig.Flag.WALK, this.mode == Mode.WALK, this.now);
        this.pose.flag(MilliRig.Flag.HID, this.hidden, this.now);
        this.pose.flag(MilliRig.Flag.FLIP, this.flipped, this.now);
        int scale = Math.max(1, this.canvas.guiScale());
        int pixels = Math.max(16, Math.min(320, Math.round(this.size * (float)scale)));
        boolean bl = behind = this.onEdge && !this.busy();
        if (behind) {
            this.canvas.clip(0, 0, this.width, Math.round(this.edgeY));
        }
        float x = this.px;
        float y = this.py + this.sunk();
        float cell = this.size / 37.0f;
        float flameW = 31.0f * cell;
        FlameSprite.draw(this.canvas, x + (this.size - flameW) / 2.0f, y, cell);
        if (behind) {
            this.canvas.unclip();
        }
    }

    private boolean image(int[] argb, int pixels, float x, float y) {
        if (this.textureFailed) {
            return false;
        }
        String key = "milli.pose." + pixels;
        if (this.texture == null || !key.equals(this.textureKey)) {
            this.texture = this.canvas.texture(key + "." + System.identityHashCode(this) + "." + ++this.uploads, pixels, pixels, argb);
            this.textureKey = key;
            this.uploaded = argb;
            if (this.texture == null) {
                this.textureFailed = true;
                return false;
            }
        } else if (this.uploaded != argb) {
            if (!this.canvas.textureUpdate(this.texture, key, pixels, pixels, argb)) {
                this.textureFailed = true;
                return false;
            }
            this.uploaded = argb;
        }
        int scale = Math.max(1, this.canvas.guiScale());
        this.canvas.push();
        this.canvas.scale(1.0f / (float)scale);
        boolean drawn = this.canvas.image(this.texture, Math.round(x * (float)scale), Math.round(y * (float)scale), pixels, pixels, Gfx.fade(-1));
        this.canvas.pop();
        if (!drawn) {
            this.textureFailed = true;
        }
        return drawn;
    }

    private void runs(int[] argb, int pixels, float x, float y) {
        int scale = Math.max(1, this.canvas.guiScale());
        this.canvas.push();
        this.canvas.scale(1.0f / (float)scale);
        int left = Math.round(x * (float)scale);
        int top = Math.round(y * (float)scale);
        for (int row = 0; row < pixels; ++row) {
            int start = 0;
            while (start < pixels) {
                int end;
                int colour = argb[row * pixels + start];
                for (end = start + 1; end < pixels && argb[row * pixels + end] == colour; ++end) {
                }
                if (colour >>> 24 != 0) {
                    this.canvas.fill(left + start, top + row, left + end, top + row + 1, Gfx.fade(colour));
                }
                start = end;
            }
        }
        this.canvas.pop();
    }

    private void drawTip() {
        float y;
        float x;
        boolean preferLeft;
        this.tipBox = null;
        if (this.tip.isEmpty()) {
            return;
        }
        float w = this.look.u(260.0f);
        float pad = this.look.u(10.0f);
        float size = this.look.u(13.0f);
        String link = Lang.tr("milli.quiet");
        float linkW = Type.width(this.canvas, link, Type.Face.BOLD, size);
        List<String> lines = HudMenu.wrapFace(this.canvas, this.tip, w - pad * 3.0f - linkW, size, Type.Face.BOLD);
        float h = pad * 2.0f + (float)Math.max(1, lines.size()) * size * 1.3f;
        float margin = this.look.u(12.0f);
        float left = this.px - w - margin;
        float right = this.px + this.size + margin;
        boolean leftFits = left >= margin;
        boolean rightFits = right + w <= (float)this.width - margin;
        boolean bl = preferLeft = this.px + this.size / 2.0f > (float)this.width / 2.0f;
        float f = preferLeft ? (leftFits ? left : (rightFits ? right : -1.0f)) : (rightFits ? right : (x = leftFits ? left : -1.0f));
        if (this.header > 0.0f && this.onEdge && !this.busy()) {
            y = this.spanTop() + this.header + this.look.u(6.0f);
            if (x < 0.0f) {
                x = MilliView.clamp(this.px + this.size / 2.0f - w / 2.0f, margin, (float)this.width - w - margin);
            }
        } else if (x >= 0.0f) {
            y = this.spanTop() - this.look.u(6.0f) - h;
        } else {
            x = MilliView.clamp(this.px + this.size / 2.0f - w / 2.0f, margin, (float)this.width - w - margin);
            y = this.py + this.sunk() - this.look.u(6.0f) - h;
            if (y < margin) {
                y = this.spanTop() + this.look.u(6.0f);
            }
        }
        y = MilliView.clamp(y, margin, (float)this.height - h - margin);
        this.tipBox = new float[]{x, y, w, h};
        Gfx.rect(this.canvas, x, y, w, h, Gfx.fade(-268435456));
        float ty = y + pad;
        for (String line : lines) {
            Type.draw(this.canvas, line, x + pad, ty, Type.Face.BOLD, size, Gfx.fade(-1183762));
            ty += size * 1.3f;
        }
        float lx = x + w - pad - linkW;
        float ly = y + (h - size * 1.2f) / 2.0f;
        boolean hover = Hits.over(this.mouseX, this.mouseY, Math.round(lx), Math.round(ly), Math.round(linkW), Math.round(size * 1.3f));
        Type.draw(this.canvas, link, lx, ly, Type.Face.BOLD, size, Gfx.fade(hover ? MenuLook.ACCENT_HOVER : MenuLook.ACCENT));
        this.hits.add(Math.round(lx), Math.round(ly - this.look.u(4.0f)), Math.round(linkW), Math.round(size * 1.3f + this.look.u(8.0f)), new Runnable(){

            @Override
            public void run() {
                MilliView.this.beQuiet();
            }
        });
    }

    private void drawUndoChip() {
        if (this.undo.isEmpty() || this.phase != Phase.DONE || !this.tip.isEmpty()) {
            return;
        }
        String label = Lang.tr("milli.undo");
        float size = this.look.u(13.0f);
        float w = this.look.u(14.0f) * 2.0f + this.look.u(18.0f) + Type.width(this.canvas, label, Type.Face.BOLD, size);
        float h = this.look.u(32.0f);
        float x = ((float)this.width - w) / 2.0f;
        float y = this.look.u(40.0f);
        boolean hover = Hits.over(this.mouseX, this.mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        this.look.plate(this.canvas, x, y, w, h, MenuLook.Kind.DARK, hover ? 1.0f : 0.0f, false);
        PxArt.icon(this.canvas, "rewind", x + this.look.u(14.0f), y + (h - this.look.u(14.0f)) / 2.0f, this.look.u(14.0f), true, -1183762);
        Type.draw(this.canvas, label, x + this.look.u(14.0f) + this.look.u(18.0f), y + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, Gfx.fade(-1183762));
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                MilliView.this.revert();
            }
        });
    }

    private void drawBubble() {
        float y;
        boolean up;
        boolean free;
        float w = Math.min(this.look.u(380.0f), (float)this.width - this.look.u(32.0f));
        float pad = this.look.u(14.0f);
        float inner = w - pad * 2.0f;
        float contentH = this.content(false, 0.0f, 0.0f, inner);
        float h = pad * 2.0f + contentH;
        float cx = this.px + this.size / 2.0f;
        float x = MilliView.clamp(cx - w / 2.0f, this.look.u(16.0f), (float)this.width - w - this.look.u(16.0f));
        boolean bl = free = this.busy() || !this.onEdge;
        if (free) {
            float feet = this.py + this.size * 0.947f;
            up = feet > (float)this.height * 0.55f;
            y = up ? this.py - this.look.u(8.0f) - h : feet + this.look.u(12.0f);
        } else {
            up = this.scene != Scene.MENU;
            y = up ? this.edgeY - this.size - this.look.u(8.0f) - h : this.edgeY + this.look.u(12.0f);
        }
        y = MilliView.clamp(y, this.look.u(8.0f), (float)this.height - h - this.look.u(8.0f));
        this.bubble = new float[]{x, y, w, h};
        this.look.popup(this.canvas, x, y, w, h);
        float tail = MilliView.clamp(cx - x - this.look.u(8.0f), this.look.u(16.0f), w - this.look.u(32.0f));
        float tailY = up ? y + h : y - this.look.u(8.0f);
        Gfx.rect(this.canvas, x + tail, up ? tailY : tailY + this.look.u(4.0f), this.look.u(16.0f), this.look.u(4.0f), Gfx.fade(-16777216));
        Gfx.rect(this.canvas, x + tail + this.look.u(4.0f), up ? tailY + this.look.u(4.0f) : tailY, this.look.u(8.0f), this.look.u(4.0f), Gfx.fade(-16777216));
        this.content(true, x + pad, y + pad, inner);
    }

    private float content(boolean draw, float x, float y, float w) {
        float at = y;
        boolean askable = MilliHooks.askable();
        if (this.phase == Phase.IDLE) {
            if (askable) {
                at = this.idleChips(draw, x, at, w);
            }
            if (!this.undo.isEmpty()) {
                at = this.undoRow(draw, x, at, w);
            }
        } else {
            at = this.card(draw, x, at, w);
        }
        if (askable) {
            at += this.look.u(10.0f);
            at = this.input(draw, x, at, w);
        }
        at += this.look.u(10.0f);
        at = this.footer(draw, x, at, w);
        return at - y;
    }

    private float idleChips(boolean draw, float x, float y, float w) {
        ArrayList<String[]> list = new ArrayList<String[]>();
        for (int i = 1; i <= 6; ++i) {
            list.add(new String[]{Lang.tr("milli.chip." + i), Lang.tr("milli.chip." + i + ".ask"), CHIP_ICONS[i - 1]});
        }
        return this.chipGrid(draw, x, y, w, list);
    }

    private float chipGrid(boolean draw, float x, float y, float w, List<String[]> list) {
        float size = this.look.u(13.0f);
        float gap = this.look.u(6.0f);
        float pad = this.look.u(12.0f);
        float icon = this.look.u(16.0f) + this.look.u(6.0f);
        float cw = (w - gap) / 2.0f;
        float room = cw - pad * 2.0f - icon;
        float line = size * 1.25f;
        float cy = y;
        for (int i = 0; i < list.size(); i += 2) {
            ArrayList<List<String>> labels = new ArrayList<List<String>>();
            int lines = 1;
            for (int j = i; j < Math.min(i + 2, list.size()); ++j) {
                List<String> wrapped = HudMenu.wrapFace(this.canvas, list.get(j)[0], room, size, Type.Face.BOLD);
                if (wrapped.size() > 2) {
                    String last = wrapped.get(1) + " " + wrapped.get(2);
                    wrapped = new ArrayList<String>(wrapped.subList(0, 1));
                    wrapped.add(Type.fit(this.canvas, last, Type.Face.BOLD, size, room));
                }
                labels.add(wrapped);
                lines = Math.max(lines, wrapped.size());
            }
            float h = Math.max(this.look.u(30.0f), line * (float)lines + this.look.u(14.0f));
            for (int j = i; j < Math.min(i + 2, list.size()); ++j) {
                final String[] chip = list.get(j);
                float cx = x + (float)(j - i) * (cw + gap);
                if (!draw) continue;
                boolean hover = Hits.over(this.mouseX, this.mouseY, Math.round(cx), Math.round(cy), Math.round(cw), Math.round(h));
                this.look.plate(this.canvas, cx, cy, cw, h, MenuLook.Kind.DARK, hover ? 1.0f : 0.0f, false);
                if (chip[2] != null) {
                    PxArt.icon(this.canvas, chip[2], cx + pad, cy + (h - this.look.u(16.0f)) / 2.0f, this.look.u(16.0f), false, -1);
                }
                List text = (List)labels.get(j - i);
                float ty = cy + (h - line * (float)text.size()) / 2.0f - this.look.u(1.0f);
                for (Object eachIter : text) {
                    String each = (String)eachIter;
                    Type.draw(this.canvas, each, cx + pad + icon, ty, Type.Face.BOLD, size, Gfx.fade(-1183762));
                    ty += line;
                }
                this.hits.add(Math.round(cx), Math.round(cy), Math.round(cw), Math.round(h), new Runnable(){

                    @Override
                    public void run() {
                        MilliView.this.ask(chip[1]);
                    }
                });
            }
            cy += h + gap;
        }
        return list.isEmpty() ? y : cy - gap;
    }

    private float chipRows(boolean draw, float x, float y, float w, List<String[]> list) {
        float size = this.look.u(13.0f);
        float h = this.look.u(30.0f);
        float gap = this.look.u(6.0f);
        float cx = x;
        float cy = y;
        for (final String[] chip : list) {
            float icon = chip[2] == null ? 0.0f : this.look.u(16.0f) + this.look.u(6.0f);
            float cw = Math.min(w, this.look.u(12.0f) * 2.0f + icon + Type.width(this.canvas, chip[0], Type.Face.BOLD, size));
            if (cx > x && cx + cw > x + w) {
                cx = x;
                cy += h + gap;
            }
            if (draw) {
                boolean hover = Hits.over(this.mouseX, this.mouseY, Math.round(cx), Math.round(cy), Math.round(cw), Math.round(h));
                this.look.plate(this.canvas, cx, cy, cw, h, MenuLook.Kind.DARK, hover ? 1.0f : 0.0f, false);
                if (chip[2] != null) {
                    PxArt.icon(this.canvas, chip[2], cx + this.look.u(12.0f), cy + (h - this.look.u(16.0f)) / 2.0f, this.look.u(16.0f), false, -1);
                }
                String label = Type.fit(this.canvas, chip[0], Type.Face.BOLD, size, cw - this.look.u(24.0f) - icon);
                Type.draw(this.canvas, label, cx + this.look.u(12.0f) + icon, cy + (h - size * 1.2f) / 2.0f - this.look.u(1.0f), Type.Face.BOLD, size, Gfx.fade(-1183762));
                this.hits.add(Math.round(cx), Math.round(cy), Math.round(cw), Math.round(h), new Runnable(){

                    @Override
                    public void run() {
                        MilliView.this.ask(chip[1]);
                    }
                });
            }
            cx += cw + gap;
        }
        return list.isEmpty() ? y : cy + h;
    }

    private float undoRow(boolean draw, float x, float y, float w) {
        float top = y + this.look.u(8.0f);
        float h = this.look.u(30.0f);
        if (draw) {
            String title = Lang.tr("milli.undo_title", (String)this.undo.get(this.undo.size() - 1)[0]);
            float size = this.look.u(13.0f);
            boolean hover = Hits.over(this.mouseX, this.mouseY, Math.round(x), Math.round(top), Math.round(w), Math.round(h));
            this.look.plate(this.canvas, x, top, w, h, MenuLook.Kind.DARK, hover ? 1.0f : 0.0f, false);
            PxArt.icon(this.canvas, "rewind", x + this.look.u(12.0f), top + (h - this.look.u(14.0f)) / 2.0f, this.look.u(14.0f), true, -1183762);
            Type.draw(this.canvas, Type.fit(this.canvas, title, Type.Face.BOLD, size, w - this.look.u(44.0f)), x + this.look.u(32.0f), top + (h - size * 1.2f) / 2.0f - this.look.u(1.0f), Type.Face.BOLD, size, Gfx.fade(-1183762));
            this.hits.add(Math.round(x), Math.round(top), Math.round(w), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    MilliView.this.revert();
                }
            });
        }
        return top + h;
    }

    private float card(boolean draw, float x, float y, float w) {
        float at = y;
        float small = this.look.u(12.0f);
        float text = this.look.u(14.0f);
        if (!this.question.isEmpty() && this.phase != Phase.LIMIT) {
            for (String line : HudMenu.wrapFace(this.canvas, this.question, w, small, Type.Face.REGULAR)) {
                if (draw) {
                    Type.draw(this.canvas, line, x, at, Type.Face.REGULAR, small, Gfx.fade(-2131890194));
                }
                at += small * 1.3f;
            }
            at += this.look.u(6.0f);
        }
        at = this.head(draw, x, at, w, text);
        if (this.phase == Phase.ANSWER || this.phase == Phase.DONE || this.phase == Phase.REVERTED) {
            at = this.rows(draw, x, at, w);
        }
        if (this.phase == Phase.ANSWER && !this.chips.isEmpty()) {
            ArrayList<String[]> list = new ArrayList<String[]>();
            for (String chip : this.chips) {
                list.add(new String[]{chip, chip, null});
            }
            at = this.chipRows(draw, x, at + this.look.u(8.0f), w, list);
        }
        at = this.actions(draw, x, at + this.look.u(10.0f), w);
        return at;
    }

    private float head(boolean draw, float x, float y, float w, float size) {
        String line;
        int colour = -1183762;
        String icon = null;
        switch (this.phase.ordinal()) {
            case 1: {
                if (draw) {
                    String label = Lang.tr("milli.think");
                    float tw = Type.draw(this.canvas, label, x, y, Type.Face.REGULAR, size, Gfx.fade(-1460801554));
                    int lit = (int)(this.now / 300L % 3L);
                    for (int i = 0; i < 3; ++i) {
                        Gfx.rect(this.canvas, x + tw + this.look.u(6.0f) + (float)i * this.look.u(8.0f), y + size * 0.75f, this.look.u(4.0f), this.look.u(4.0f), Gfx.fade(i == lit ? -1183762 : -2131890194));
                    }
                }
                return y + size * 1.3f;
            }
            case 2: {
                line = this.say.substring(0, Math.min(this.shown, this.say.length()));
                break;
            }
            case 3: {
                line = this.say;
                break;
            }
            case 4: {
                line = Lang.tr("milli.done", MilliView.changesText(this.lastApplied == null ? 0 : this.lastApplied.count()));
                colour = MenuLook.ACCENT;
                icon = "check";
                break;
            }
            case 5: {
                line = (Lang.tr("milli.reverted") + " " + this.note).trim();
                break;
            }
            case 6: {
                line = Lang.tr("milli.error");
                colour = -30080;
                break;
            }
            case 7: {
                line = Lang.tr("milli.limit") + (this.noPlus ? " " + Lang.tr("milli.limit_plus") : "");
                break;
            }
            case 8: {
                line = Lang.tr("milli.closed");
                break;
            }
            case 9: {
                line = Lang.tr("milli.blocked");
                break;
            }
            default: {
                return y;
            }
        }
        float indent = icon == null ? 0.0f : this.look.u(22.0f);
        List<String> lines = HudMenu.wrapFace(this.canvas, this.phase == Phase.TALK ? this.say : line, w - indent, size, Type.Face.REGULAR);
        float at = y;
        int left = line.length();
        for (String part : lines) {
            if (draw) {
                if (icon != null && at == y) {
                    PxArt.icon(this.canvas, icon, x, at, this.look.u(16.0f), true, colour);
                }
                String visible = this.phase == Phase.TALK ? part.substring(0, Math.max(0, Math.min(part.length(), left))) : part;
                Type.draw(this.canvas, visible, x + indent, at, Type.Face.REGULAR, size, Gfx.fade(colour));
            }
            left -= part.length() + 1;
            at += size * 1.3f;
        }
        return at;
    }

    static String changesText(int n) {
        int m = n % 10;
        int h = n % 100;
        String form = m == 1 && h != 11 ? "one" : (m > 1 && m < 5 && (h < 12 || h > 14) ? "few" : "many");
        return Lang.tr("milli.changes." + form, n);
    }

    private float rows(boolean draw, float x, float y, float w) {
        float at = y;
        float h = this.look.u(30.0f);
        int drawn = 0;
        int more = 0;
        boolean locked = this.phase != Phase.ANSWER;
        for (int i = 0; i < this.changes.size(); ++i) {
            Integer index = i;
            if (locked && this.off.contains(index)) continue;
            if (drawn >= 8) {
                ++more;
                continue;
            }
            if (drawn == 0) {
                at += this.look.u(8.0f);
            }
            if (draw) {
                this.row(x, at, w, h, this.changes.get(i), i, locked);
            }
            ++drawn;
            at += h + this.look.u(2.0f);
        }
        if (more > 0) {
            if (draw) {
                Type.draw(this.canvas, Lang.tr("milli.more", more), x, at + this.look.u(2.0f), Type.Face.REGULAR, this.look.u(12.0f), Gfx.fade(-2131890194));
            }
            at += this.look.u(18.0f);
        }
        return at;
    }

    private void row(float x, float y, float w, float h, MilliChange change, int i, boolean locked) {
        final Integer index = i;
        boolean on = !this.off.contains(index);
        Gfx.rect(this.canvas, x, y, w, h, Gfx.fade(on ? 0x14FFFFFF : 0x8FFFFFF));
        float box = this.look.u(16.0f);
        float bx = x + this.look.u(8.0f);
        float by = y + (h - box) / 2.0f;
        Gfx.rect(this.canvas, bx, by, box, box, Gfx.fade(on ? MenuLook.ACCENT : 0x33FFFFFF));
        if (on) {
            PxArt.icon(this.canvas, "check", bx + this.look.u(2.0f), by + this.look.u(2.0f), box - this.look.u(4.0f), true, MenuLook.ON_ACCENT);
        }
        if (!locked) {
            this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    if (!MilliView.this.off.remove(index)) {
                        MilliView.this.off.add(index);
                    }
                }
            });
        }
        float ix = bx + box + this.look.u(8.0f);
        float icon = this.look.u(18.0f);
        if (change.type == MilliChange.Type.MOD || change.type == MilliChange.Type.OPT) {
            PxArt.module(this.canvas, change.id, ix, y + (h - icon) / 2.0f, icon);
        } else {
            PxArt.icon(this.canvas, MilliView.actIcon(change), ix, y + (h - icon) / 2.0f, icon, false, -1);
        }
        String[] text = this.describe(change, i);
        float size = this.look.u(12.0f);
        float ty = y + (h - size * 1.2f) / 2.0f;
        float right = x + w - this.look.u(8.0f);
        float valueW = 0.0f;
        if (text[3] != null) {
            int colour = Integer.parseInt(text[3]);
            valueW = this.look.u(14.0f);
            Gfx.rect(this.canvas, right - valueW, y + (h - valueW) / 2.0f, valueW, valueW, Gfx.fade(colour));
            if (text[2] != null && !text[2].isEmpty()) {
                int was = Integer.parseInt(text[2]);
                Gfx.rect(this.canvas, right - valueW * 2.0f - this.look.u(18.0f), y + (h - valueW) / 2.0f, valueW, valueW, Gfx.fade(was));
                PxArt.icon(this.canvas, "arrow-r", right - valueW - this.look.u(16.0f), y + (h - this.look.u(12.0f)) / 2.0f, this.look.u(12.0f), true, -2131890194);
                valueW = valueW * 2.0f + this.look.u(18.0f);
            }
        } else {
            String now = Type.fit(this.canvas, text[1], Type.Face.BOLD, size, w * 0.3f);
            float nw = Type.width(this.canvas, now, Type.Face.BOLD, size);
            Type.draw(this.canvas, now, right - nw, ty, Type.Face.BOLD, size, Gfx.fade(-1183762));
            valueW = nw;
            if (text[2] != null && !text[2].isEmpty()) {
                String was = Type.fit(this.canvas, text[2], Type.Face.REGULAR, size, w * 0.2f);
                float ww = Type.width(this.canvas, was, Type.Face.REGULAR, size);
                PxArt.icon(this.canvas, "arrow-r", right - nw - this.look.u(16.0f), y + (h - this.look.u(12.0f)) / 2.0f, this.look.u(12.0f), true, -2131890194);
                Type.draw(this.canvas, was, right - nw - this.look.u(20.0f) - ww, ty, Type.Face.REGULAR, size, Gfx.fade(-2131890194));
                valueW = nw + this.look.u(20.0f) + ww;
            }
        }
        float nameX = ix + icon + this.look.u(8.0f);
        String name = Type.fit(this.canvas, text[0], Type.Face.REGULAR, size, right - valueW - this.look.u(10.0f) - nameX);
        Type.draw(this.canvas, name, nameX, ty, Type.Face.REGULAR, size, Gfx.fade(on ? -1183762 : -2131890194));
    }

    private static String actIcon(MilliChange change) {
        if (change.type == MilliChange.Type.BIND) {
            return "key";
        }
        if ("mark".equals(change.kind)) {
            return "flag";
        }
        if ("timer".equals(change.kind)) {
            return "clock";
        }
        if ("clip".equals(change.kind)) {
            return "cam";
        }
        return "users";
    }

    private String[] describe(MilliChange change, int i) {
        Hud hud = HudHooks.hud();
        Object was = null;
        if (this.frozen != null && i < this.frozen.size()) {
            was = this.frozen.get(i)[1];
        } else if (hud != null && change.type != MilliChange.Type.ACT) {
            was = new MilliGame(hud).read(change);
        }
        HudModule module = hud == null || change.id == null ? null : hud.registry().get(change.id);
        String moduleName = module == null ? String.valueOf(change.id) : ModuleText.name(module);
        switch (change.type) {
            case MOD: {
                return new String[]{moduleName, MilliView.onOff(change.to), was == null ? "" : MilliView.onOff(was), null};
            }
            case OPT: {
                HudOption option = module == null ? null : module.option(change.option);
                String label = option == null ? change.option : ModuleText.option(module, option);
                String name = moduleName + ": " + label.toLowerCase(Locale.ROOT);
                if (option instanceof HudOption.Color) {
                    return new String[]{name, "", was instanceof Integer ? String.valueOf(was) : "", String.valueOf(change.to)};
                }
                return new String[]{name, MilliView.value(module, option, change.to), was == null ? "" : MilliView.value(module, option, was), null};
            }
            case BIND: {
                return new String[]{moduleName + ": " + Lang.tr("milli.key"), MilliView.keyName((String)change.to), MilliView.keyName(was instanceof String ? (String)was : ""), null};
            }
        }
        return this.act(change);
    }

    private String[] act(MilliChange change) {
        String label;
        String string = label = change.label == null ? "" : change.label;
        if ("mark".equals(change.kind)) {
            String where = change.arg("x") == null ? Lang.tr("milli.here") : String.format(Locale.ROOT, "%.0f %.0f %.0f", change.arg("x"), change.arg("y"), change.arg("z"));
            return new String[]{label.isEmpty() ? Lang.tr("milli.mark", change.arg("name")) : label, where, "", null};
        }
        if ("timer".equals(change.kind)) {
            int sec = (Integer)change.arg("sec");
            String time = sec >= 3600 ? String.format(Locale.ROOT, "%d:%02d:%02d", sec / 3600, sec / 60 % 60, sec % 60) : String.format(Locale.ROOT, "%d:%02d", sec / 60, sec % 60);
            return new String[]{label.isEmpty() ? Lang.tr("milli.timer") : label, time, "", null};
        }
        if ("clip".equals(change.kind)) {
            return new String[]{label.isEmpty() ? Lang.tr("milli.clip") : label, Lang.tr("milli.clip_last", change.arg("sec")), "", null};
        }
        if ("invite".equals(change.arg("action"))) {
            return new String[]{label.isEmpty() ? Lang.tr("milli.invite") : label, String.valueOf(change.arg("nick")), "", null};
        }
        return new String[]{label.isEmpty() ? Lang.tr("milli.leave") : label, "", "", null};
    }

    private static String onOff(Object value) {
        return Boolean.TRUE.equals(value) ? Lang.tr("milli.on") : Lang.tr("milli.off");
    }

    private static String value(HudModule module, HudOption option, Object value) {
        if (option instanceof HudOption.Toggle) {
            return MilliView.onOff(value);
        }
        if (option instanceof HudOption.Range) {
            String unit = ((HudOption.Range)option).unit.trim();
            return unit.isEmpty() ? String.valueOf(value) : value + " " + unit;
        }
        if (option instanceof HudOption.Choice) {
            return ((HudOption.Choice)option).labelOf(value);
        }
        if (option instanceof HudOption.Key) {
            return MilliView.keyName(value instanceof String ? (String)value : "");
        }
        return String.valueOf(value);
    }

    private static String keyName(String binding) {
        if (binding == null || binding.isEmpty() || !KeyBinding.valid(binding)) {
            return Lang.tr("milli.none");
        }
        Hud hud = HudHooks.hud();
        String name = hud == null ? null : hud.keyName(binding);
        return name != null ? name : KeyBinding.glfwName(KeyBinding.code(binding));
    }

    private float actions(boolean draw, float x, float y, float w) {
        ArrayList<Object[]> buttons = new ArrayList<Object[]>();
        switch (this.phase.ordinal()) {
            case 1: {
                buttons.add(MilliView.button("milli.stop", MenuLook.Kind.DARK, true, new Runnable(){

                    @Override
                    public void run() {
                        MilliView.this.cancel();
                    }
                }));
                break;
            }
            case 3: {
                if (!this.changes.isEmpty()) {
                    int n = this.picked().size();
                    buttons.add(MilliView.button("milli.cancel", MenuLook.Kind.DARK, true, new Runnable(){

                        @Override
                        public void run() {
                            MilliView.this.cancel();
                        }
                    }));
                    buttons.add(new Object[]{Lang.tr("milli.apply", n), MenuLook.Kind.GREEN, n > 0, new Runnable(){

                        @Override
                        public void run() {
                            MilliView.this.apply();
                        }
                    }});
                    break;
                }
                buttons.add(MilliView.button("milli.got", MenuLook.Kind.DARK, true, new Runnable(){

                    @Override
                    public void run() {
                        MilliView.this.cancel();
                    }
                }));
                break;
            }
            case 4: {
                buttons.add(MilliView.button("milli.revert", MenuLook.Kind.DARK, true, new Runnable(){

                    @Override
                    public void run() {
                        MilliView.this.revert();
                    }
                }));
                buttons.add(MilliView.button("milli.ok", MenuLook.Kind.GREEN, true, new Runnable(){

                    @Override
                    public void run() {
                        MilliView.this.cancel();
                    }
                }));
                break;
            }
            case 5: {
                buttons.add(MilliView.button("milli.again_apply", MenuLook.Kind.DARK, true, new Runnable(){

                    @Override
                    public void run() {
                        MilliView.this.apply();
                    }
                }));
                buttons.add(MilliView.button("milli.ok", MenuLook.Kind.GREEN, true, new Runnable(){

                    @Override
                    public void run() {
                        MilliView.this.cancel();
                    }
                }));
                break;
            }
            case 6: {
                buttons.add(MilliView.button("milli.close", MenuLook.Kind.DARK, true, new Runnable(){

                    @Override
                    public void run() {
                        MilliView.this.close();
                    }
                }));
                buttons.add(MilliView.button("milli.retry", MenuLook.Kind.GREEN, true, new Runnable(){

                    @Override
                    public void run() {
                        String again = MilliView.this.question;
                        MilliView.this.setPhase(Phase.IDLE);
                        MilliView.this.ask(again);
                    }
                }));
                break;
            }
            case 7: 
            case 8: 
            case 9: {
                if (!this.undo.isEmpty()) {
                    buttons.add(MilliView.button("milli.revert", MenuLook.Kind.DARK, true, new Runnable(){

                        @Override
                        public void run() {
                            MilliView.this.revert();
                        }
                    }));
                }
                buttons.add(MilliView.button("milli.close", MenuLook.Kind.DARK, true, new Runnable(){

                    @Override
                    public void run() {
                        MilliView.this.cancel();
                    }
                }));
                break;
            }
            default: {
                return y;
            }
        }
        float h = this.look.u(34.0f);
        float gap = this.look.u(8.0f);
        float size = this.look.u(13.0f);
        float right = x + w;
        for (int i = buttons.size() - 1; i >= 0; --i) {
            Object[] b = (Object[])buttons.get(i);
            String label = (String)b[0];
            float bw = Type.width(this.canvas, label, Type.Face.BOLD, size) + this.look.u(32.0f);
            float bx = right - bw;
            boolean enabled = (Boolean)b[2];
            if (draw) {
                boolean hover = enabled && Hits.over(this.mouseX, this.mouseY, Math.round(bx), Math.round(y), Math.round(bw), Math.round(h));
                Gfx.pushAlpha(enabled ? 1.0f : 0.45f);
                this.look.button(this.canvas, bx, y, bw, h, label, (MenuLook.Kind)((Object)b[1]), hover ? 1.0f : 0.0f, false, size);
                Gfx.popAlpha();
                if (enabled) {
                    this.hits.add(Math.round(bx), Math.round(y), Math.round(bw), Math.round(h), (Runnable)b[3]);
                }
            }
            right = bx - gap;
        }
        return y + h;
    }

    private static Object[] button(String key, MenuLook.Kind kind, boolean enabled, Runnable action) {
        return new Object[]{Lang.tr(key), kind, enabled, action};
    }

    private float input(boolean draw, float x, float y, float w) {
        float h = this.look.u(38.0f);
        if (draw) {
            MilliApi.Status status = MilliHooks.status();
            float send = this.look.u(30.0f);
            String left = status == null || status.limit <= 0 ? "" : String.valueOf(status.left);
            float size = this.look.u(12.0f);
            float leftW = left.isEmpty() ? 0.0f : this.look.u(14.0f) + this.look.u(4.0f) + Type.width(this.canvas, left, Type.Face.BOLD, size) + this.look.u(8.0f);
            this.look.fieldBox(this.canvas, x, y, w, h, true);
            String text = this.draft.text();
            float room = w - this.look.u(14.0f) * 2.0f - send - leftW;
            String shownText = text;
            while (!shownText.isEmpty() && Type.width(this.canvas, shownText, Type.Face.REGULAR, this.look.u(14.0f)) > room) {
                shownText = shownText.substring(1);
            }
            boolean empty = text.isEmpty();
            float ty = y + (h - this.look.u(14.0f) * 1.2f) / 2.0f;
            float drawn = Type.draw(this.canvas, empty ? Lang.tr("milli.placeholder") : shownText, x + this.look.u(14.0f), ty, Type.Face.REGULAR, this.look.u(14.0f), Gfx.fade(empty ? -2131890194 : -1183762));
            if (this.now / 500L % 2L == 0L) {
                Gfx.rect(this.canvas, x + this.look.u(14.0f) + (empty ? 0.0f : drawn) + this.look.u(1.0f), ty, this.look.u(2.0f), this.look.u(14.0f) * 1.2f, Gfx.fade(-1183762));
            }
            float rx = x + w - send - this.look.u(4.0f);
            if (!left.isEmpty()) {
                float lx = rx - leftW;
                int colour = status.left <= 3 ? -11170 : -1460801554;
                PxArt.icon(this.canvas, "zap", lx, y + (h - this.look.u(14.0f)) / 2.0f, this.look.u(14.0f), true, colour);
                Type.draw(this.canvas, left, lx + this.look.u(18.0f), y + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, Gfx.fade(colour));
            }
            boolean hover = Hits.over(this.mouseX, this.mouseY, Math.round(rx), Math.round(y + (h - send) / 2.0f), Math.round(send), Math.round(send));
            PxArt.icon(this.canvas, "send", rx + this.look.u(6.0f), y + (h - this.look.u(18.0f)) / 2.0f, this.look.u(18.0f), true, hover ? MenuLook.ACCENT_HOVER : MenuLook.ACCENT);
            this.hits.add(Math.round(rx), Math.round(y), Math.round(send + this.look.u(4.0f)), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    MilliView.this.ask(MilliView.this.draft.text());
                }
            });
        }
        return y + h;
    }

    private float footer(boolean draw, float x, float y, float w) {
        float size = this.look.u(12.0f);
        float h = size * 1.3f;
        if (draw) {
            String hide = Lang.tr("milli.hide");
            String close = Lang.tr("milli.close");
            float hw = Type.width(this.canvas, hide, Type.Face.BOLD, size);
            float cw = Type.width(this.canvas, close, Type.Face.BOLD, size);
            this.link(hide, x, y, hw, size, new Runnable(){

                @Override
                public void run() {
                    MilliView.this.hide();
                }
            }, this.scene != Scene.GAME);
            this.link(close, x + w - cw, y, cw, size, new Runnable(){

                @Override
                public void run() {
                    MilliView.this.close();
                }
            }, true);
        }
        return y + h;
    }

    private void link(String label, float x, float y, float w, float size, Runnable action, boolean shownHere) {
        if (!shownHere) {
            return;
        }
        boolean hover = Hits.over(this.mouseX, this.mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(size * 1.3f));
        Type.draw(this.canvas, label, x, y, Type.Face.BOLD, size, Gfx.fade(hover ? -1183762 : -1460801554));
        this.hits.add(Math.round(x), Math.round(y - this.look.u(4.0f)), Math.round(w), Math.round(size * 1.3f + this.look.u(8.0f)), action);
    }

    void automate(String step) {
        if ("close".equals(step)) {
            this.close();
            this.hidden = false;
            this.riseTo = 1.0f;
            this.rise = 1.0f;
            this.peekStage = 0;
            this.peeking = false;
            this.tip = "";
        } else if ("hidden".equals(step)) {
            this.close();
            this.onEdge = true;
            this.u = 0.98f;
            this.hidden = true;
            this.riseTo = 0.26f;
            this.rise = 0.26f;
            this.peekStage = 0;
        } else if ("drop".equals(step)) {
            this.close();
            this.hidden = false;
            this.riseTo = 1.0f;
            this.rise = 1.0f;
            this.px = this.edgeX + this.edgeW + this.size * 0.5f > (float)this.width - this.size ? this.edgeX - this.size * 1.2f : this.edgeX + this.edgeW + this.size * 0.2f;
            this.mode = Mode.AIR;
            this.vx = 0.0f;
            this.vy = 0.0f;
            this.bounced = false;
            this.hit = 0.0f;
        } else if ("peek".equals(step)) {
            this.close();
            this.onEdge = true;
            this.u = 0.98f;
            this.hidden = true;
            this.rise = 0.26f;
            this.peekTip = "milli.peek.first";
            this.peeking = true;
            this.peekStage = 1;
            this.peekStageAt = this.now;
            this.riseTo = 0.42f;
            this.play("look", 1800L);
        } else if ("open".equals(step)) {
            this.hidden = false;
            this.riseTo = 1.0f;
            this.rise = 1.0f;
            this.open();
        } else if (step.startsWith("ask:")) {
            this.hidden = false;
            this.riseTo = 1.0f;
            this.rise = 1.0f;
            this.open();
            this.ask(step.substring(4));
        } else if ("apply".equals(step)) {
            this.phaseAt = 0L;
            this.apply();
        }
    }

    String automationState() {
        return "scene=" + (Object)((Object)this.scene) + " phase=" + (Object)((Object)this.phase) + " open=" + this.open + " hidden=" + this.hidden + " changes=" + this.changes.size() + " mode=" + (Object)((Object)this.mode);
    }

    private static float clamp(float v, float a, float b) {
        return Math.max(a, Math.min(b, v));
    }

    static {
        CHIP_ICONS = new String[]{"zap", "info", "sparkle", "key", "alert", "restart"};
    }

    static enum Phase {
        IDLE,
        THINK,
        TALK,
        ANSWER,
        DONE,
        REVERTED,
        ERROR,
        LIMIT,
        CLOSED,
        BLOCKED;

    }

    static enum Mode {
        STAND,
        WALK,
        AIR,
        HELD;

    }

    public static enum Scene {
        MENU,
        HUB,
        GAME;

    }

    static interface Host {
        public float[] tab();

        public void showModule(String var1);
    }
}

