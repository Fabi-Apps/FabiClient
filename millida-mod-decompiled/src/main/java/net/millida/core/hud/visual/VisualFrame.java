/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

public final class VisualFrame {
    public static final int NONE = -1;
    public boolean inWorld;
    public boolean thirdPerson;
    public boolean paused;
    public double x;
    public double y;
    public double z;
    public float height = 1.8f;
    public float bodyYaw;
    public double motionY;
    public double fallDistance;
    public boolean jumpKey;
    public boolean inFluid;
    public boolean onGround;
    public boolean sprinting;
    public boolean swimming;
    public long dayTime = -1L;
    public boolean raining;
    public float rainLevel;
    public float thunderLevel;
    public int falls;
    public boolean swingStarted;
    public int aimedId = -1;
    public final Target target = new Target();

    public void clear() {
        this.inWorld = false;
        this.thirdPerson = false;
        this.paused = false;
        this.x = 0.0;
        this.y = 0.0;
        this.z = 0.0;
        this.height = 1.8f;
        this.bodyYaw = 0.0f;
        this.motionY = 0.0;
        this.fallDistance = 0.0;
        this.jumpKey = false;
        this.inFluid = false;
        this.onGround = false;
        this.sprinting = false;
        this.swimming = false;
        this.dayTime = -1L;
        this.raining = false;
        this.rainLevel = 0.0f;
        this.thunderLevel = 0.0f;
        this.falls = 0;
        this.swingStarted = false;
        this.aimedId = -1;
        this.target.clear();
    }

    public static final class Target {
        public boolean present;
        public double x;
        public double y;
        public double z;
        public float width;
        public float height;
        public int hurtTime;
        public boolean dead;
        public boolean player;
        public boolean blocking;
        public boolean inSight;

        public void clear() {
            this.present = false;
            this.x = 0.0;
            this.y = 0.0;
            this.z = 0.0;
            this.width = 0.0f;
            this.height = 0.0f;
            this.hurtTime = 0;
            this.dead = false;
            this.player = false;
            this.blocking = false;
            this.inSight = false;
        }
    }
}

