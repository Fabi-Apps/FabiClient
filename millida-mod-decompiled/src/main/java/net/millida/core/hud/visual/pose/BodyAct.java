/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.pose;

public final class BodyAct {
    public static final int USE_NONE = 0;
    public static final int USE_EAT = 1;
    public static final int USE_DRINK = 2;
    public static final int USE_BLOCK = 3;
    public static final int USE_OTHER = 4;
    public static final int ITEM_NONE = 0;
    public static final int ITEM_OTHER = 1;
    public static final int ITEM_MAP = 2;
    public static final int ITEM_WATCH = 3;
    public static final int ITEM_LIGHT = 4;
    public static final int RIDE_NONE = 0;
    public static final int RIDE_BOAT = 1;
    public static final int RIDE_MOUNT = 2;
    public static final int RIDE_SEAT = 3;
    public boolean mainRight = true;
    public int use;
    public boolean useMain = true;
    public float useTicks;
    public int mainItem;
    public int offItem;
    public boolean swinging;
    public boolean climbing;
    public boolean grounded = true;
    public double y;
    public float fall;
    public int ride;
    public float rideSpeed;
    public float rideTurn;
    public boolean busy;
    public float headPitch;
    public float headYaw;

    public void clear() {
        this.mainRight = true;
        this.use = 0;
        this.useMain = true;
        this.useTicks = 0.0f;
        this.mainItem = 0;
        this.offItem = 0;
        this.swinging = false;
        this.climbing = false;
        this.grounded = true;
        this.y = 0.0;
        this.fall = 0.0f;
        this.ride = 0;
        this.rideSpeed = 0.0f;
        this.rideTurn = 0.0f;
        this.busy = false;
        this.headPitch = 0.0f;
        this.headYaw = 0.0f;
    }

    public static int use(String animation) {
        if (animation == null || animation.length() == 0 || "NONE".equalsIgnoreCase(animation)) {
            return 0;
        }
        if ("EAT".equalsIgnoreCase(animation)) {
            return 1;
        }
        if ("DRINK".equalsIgnoreCase(animation)) {
            return 2;
        }
        if ("BLOCK".equalsIgnoreCase(animation)) {
            return 3;
        }
        return 4;
    }

    public static int item(String descriptionId) {
        String name = BodyAct.tail(descriptionId);
        if (name.length() == 0 || "air".equals(name)) {
            return 0;
        }
        if ("filled_map".equals(name)) {
            return 2;
        }
        if ("compass".equals(name) || "recovery_compass".equals(name) || "clock".equals(name)) {
            return 3;
        }
        if ("torch".equals(name) || name.endsWith("_torch") || "lantern".equals(name) || name.endsWith("_lantern")) {
            return 4;
        }
        return 1;
    }

    public static int ride(String descriptionId) {
        String name = BodyAct.tail(descriptionId);
        if (name.length() == 0) {
            return 0;
        }
        if ("boat".equals(name) || name.endsWith("_boat") || name.endsWith("_raft")) {
            return 1;
        }
        if ("minecart".equals(name) || name.endsWith("_minecart")) {
            return 3;
        }
        return 2;
    }

    private static String tail(String descriptionId) {
        if (descriptionId == null) {
            return "";
        }
        return descriptionId.substring(descriptionId.lastIndexOf(46) + 1);
    }
}

