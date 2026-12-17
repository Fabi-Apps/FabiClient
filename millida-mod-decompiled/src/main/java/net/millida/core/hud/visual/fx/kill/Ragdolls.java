/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.hud.visual.fx.kill.KillSpot;
import net.millida.core.hud.visual.fx.kill.PixelDecay;
import net.millida.core.hud.visual.fx.kill.Ragdoll;
import net.millida.core.hud.visual.fx.kill.RagdollAccents;

public final class Ragdolls {
    public static final int SLOTS = 2;
    public static final int SELF = -2;
    public static final String PHYSICS = "physics";
    public static final String KNEES = "knees";
    public static final String KNOCKOUT = "knockout";
    public static final String KNOCKBACK = "knockback";
    public static final String TELEKINESIS = "telekinesis";
    static final long DRAWER_GRACE_MS = 3000L;
    static final long CLAIM_MS = 400L;
    static final float PUSH = 2.2f;
    static final int CRUMBS = 10;
    private static final Ragdolls CLIENT = new Ragdolls();
    private final Ragdoll[] dolls = new Ragdoll[2];
    private final int[] entity = new int[2];
    private final boolean[] claimed = new boolean[2];
    private final boolean[] crumbled = new boolean[2];
    private final boolean[] ghost = new boolean[2];
    private final long[] serial = new long[2];
    private final int[] first = new int[2];
    private final int[] second = new int[2];
    private final float[] glow = new float[2];
    private final FxPool.Spec spec = new FxPool.Spec();
    private final Random random = new Random();
    private final PixelDecay fallback = new PixelDecay();
    private final KillSpot spot = new KillSpot();
    private final RagdollAccents accents = new RagdollAccents();
    private long counter;
    private long drawnAt = -4611686018427387904L;

    Ragdolls() {
        for (int i = 0; i < 2; ++i) {
            this.dolls[i] = new Ragdoll();
            this.entity[i] = -1;
        }
    }

    public static Ragdolls client() {
        return CLIENT;
    }

    public static String[] falls() {
        return new String[]{PHYSICS, "\u0420\u044d\u0433\u0434\u043e\u043b\u043b", KNEES, "\u041d\u0430 \u043a\u043e\u043b\u0435\u043d\u0438", KNOCKOUT, "\u041d\u043e\u043a\u0430\u0443\u0442", KNOCKBACK, "\u041e\u0442\u0431\u0440\u043e\u0441", TELEKINESIS, "\u0422\u0435\u043b\u0435\u043a\u0438\u043d\u0435\u0437"};
    }

    public static String[] plusFalls() {
        return new String[]{KNEES, KNOCKOUT, KNOCKBACK, TELEKINESIS};
    }

    static int motion(String fall) {
        if (KNEES.equals(fall)) {
            return 1;
        }
        if (KNOCKOUT.equals(fall)) {
            return 2;
        }
        if (KNOCKBACK.equals(fall)) {
            return 3;
        }
        if (TELEKINESIS.equals(fall)) {
            return 4;
        }
        return 0;
    }

    private int free() {
        int slot = 0;
        for (int i = 0; i < 2; ++i) {
            if (!this.dolls[i].active()) {
                return i;
            }
            if (this.dolls[i].born() >= this.dolls[slot].born()) continue;
            slot = i;
        }
        return slot;
    }

    public boolean soul(double x, double y, double z, float height, float lookX, float lookZ, long now) {
        int slot = this.free();
        this.dolls[slot].script(5, x, y, z, height, lookX, lookZ, 0.0f, now);
        this.dolls[slot].tint(0.55f, 0.92f, 1.0f, 0.6f);
        this.entity[slot] = -2;
        this.claimed[slot] = false;
        this.crumbled[slot] = true;
        this.ghost[slot] = true;
        this.serial[slot] = ++this.counter;
        return true;
    }

    public void frame(long wall) {
        this.drawnAt = wall;
    }

    public boolean available(long wall) {
        return wall - this.drawnAt <= 3000L;
    }

    public boolean preview(String fall, double x, double y, double z, float height, float towardX, float towardZ, long now) {
        FxLook look = new FxLook().set("", "gradient", -6301441, -1);
        look.fall = fall;
        if (!this.start(-2, look, this.spot.set(x, y, z, height, towardX, towardZ, look.size, now))) {
            return false;
        }
        for (int i = 0; i < 2; ++i) {
            if (this.entity[i] != -2 || this.serial[i] != this.counter) continue;
            this.ghost[i] = true;
        }
        return true;
    }

    boolean start(int target, FxLook look, KillSpot from) {
        if (target < 0 && target != -2) {
            return false;
        }
        int slot = this.free();
        int motion = Ragdolls.motion(look.fall);
        if (motion == 0) {
            this.dolls[slot].start(from.x, from.y, from.z, from.height, from.towardX, from.towardZ, 2.2f * from.grow, from.now, this.random);
        } else {
            this.dolls[slot].script(motion, from.x, from.y, from.z, from.height, -from.towardX, -from.towardZ, 2.2f * from.grow, from.now);
        }
        this.entity[slot] = target;
        this.claimed[slot] = false;
        this.crumbled[slot] = false;
        this.ghost[slot] = false;
        this.serial[slot] = ++this.counter;
        this.first[slot] = look.pick(0.0f, from.now);
        this.second[slot] = look.pick(1.0f, from.now);
        this.glow[slot] = look.glow;
        this.accents.play(motion, FxScene.client().pool(), Ragdolls.limit(), look, from, 2.2f * from.grow, this.random);
        return true;
    }

    private static int limit() {
        return FxScene.lowQuality() ? 320 : 1024;
    }

    public boolean hides(int target) {
        for (int i = 0; i < 2; ++i) {
            if (!this.claimed[i] || this.ghost[i] || this.entity[i] != target || !this.dolls[i].active()) continue;
            return true;
        }
        return false;
    }

    public boolean active(int slot) {
        return this.dolls[slot].active();
    }

    public boolean claimed(int slot) {
        return this.claimed[slot];
    }

    public int entity(int slot) {
        return this.entity[slot];
    }

    public long serial(int slot) {
        return this.serial[slot];
    }

    public void claim(int slot) {
        this.claimed[slot] = true;
    }

    public void drop(int slot) {
        Ragdoll doll = this.dolls[slot];
        if (!doll.active()) {
            return;
        }
        doll.stop();
        if (this.ghost[slot]) {
            return;
        }
        FxScene scene = FxScene.client();
        FxLook look = new FxLook().set("pixels", "gradient", this.first[slot], this.second[slot]);
        look.glow = this.glow[slot];
        this.spot.set(doll.partX(0), doll.floorY(), doll.partZ(0), 1.8f, 0.0f, 1.0f, look.size, scene.now());
        this.fallback.play(scene.pool(), FxScene.lowQuality() ? 320 : 1024, look, this.spot, this.random);
    }

    public int build(int slot, double cameraX, double cameraY, double cameraZ, long now) {
        Ragdoll doll = this.dolls[slot];
        if (!doll.active()) {
            return 0;
        }
        if (!this.claimed[slot] && now - doll.born() > 400L) {
            this.drop(slot);
            return 0;
        }
        doll.advance(now);
        if (!this.crumbled[slot] && now - doll.born() >= 2000L) {
            this.crumbled[slot] = true;
            this.crumble(slot, now);
        }
        return doll.build(cameraX, cameraY, cameraZ, now);
    }

    private void crumble(int slot, long now) {
        Ragdoll doll = this.dolls[slot];
        FxScene scene = FxScene.client();
        int limit = FxScene.lowQuality() ? 320 : 1024;
        for (int p = 0; p < 6; ++p) {
            for (int n = 0; n < 10; ++n) {
                int color = FxColor.lerp(this.first[slot], this.second[slot], this.random.nextFloat());
                this.spec.reset(0, 6, now + (long)this.random.nextInt(500), 700 + this.random.nextInt(400)).at(doll.partX(p) + (double)((this.random.nextFloat() - 0.5f) * 0.2f), doll.partY(p), doll.partZ(p) + (double)((this.random.nextFloat() - 0.5f) * 0.2f)).velocity((this.random.nextFloat() - 0.5f) * 0.6f, 0.6f + this.random.nextFloat() * 0.8f, (this.random.nextFloat() - 0.5f) * 0.6f).size(0.035f, 0.008f).colors(FxColor.hot(color, 0.3f), color);
                this.spec.drag = 1.2f;
                this.spec.gravity = 0.6f;
                this.spec.glow = this.glow[slot] * 0.5f;
                this.spec.angle = this.random.nextFloat() * 6.28f;
                this.spec.spin = (this.random.nextFloat() - 0.5f) * 6.0f;
                this.spec.fadeFrom = 0.4f;
                scene.pool().spawn(this.spec, limit);
            }
        }
    }

    public float[] vertices(int slot) {
        return this.dolls[slot].vertices();
    }

    public static int floatsPerPart() {
        return 216;
    }
}

