/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.Locale;

public enum PlayerAnchor {
    ROOT("root", 0.0f, 0.0f, 0.0f),
    HEAD("head", 0.0f, 0.0f, 0.0f, -4.0f),
    BODY("body", 0.0f, 0.0f, 0.0f),
    LEFT_ARM("arm_left", 5.0f, 2.0f, 0.0f),
    RIGHT_ARM("arm_right", -5.0f, 2.0f, 0.0f),
    LEFT_LEG("leg_left", 1.9f, 12.0f, 0.0f),
    RIGHT_LEG("leg_right", -1.9f, 12.0f, 0.0f),
    CAPE("cape", 0.0f, 0.0f, 2.0f);

    private final String boneName;
    private final float restX;
    private final float restY;
    private final float restZ;
    private final float centerY;

    private PlayerAnchor(String boneName, float restX, float restY, float restZ) {
        this(boneName, restX, restY, restZ, 0.0f);
    }

    private PlayerAnchor(String boneName, float restX, float restY, float restZ, float centerY) {
        this.boneName = boneName;
        this.restX = restX;
        this.restY = restY;
        this.restZ = restZ;
        this.centerY = centerY;
    }

    public static PlayerAnchor of(String boneName) {
        if (boneName == null) {
            return null;
        }
        String name = boneName.trim().toLowerCase(Locale.ROOT);
        for (PlayerAnchor anchor : PlayerAnchor.values()) {
            if (!anchor.boneName.equals(name)) continue;
            return anchor;
        }
        if (name.equals("left_arm")) {
            return LEFT_ARM;
        }
        if (name.equals("right_arm")) {
            return RIGHT_ARM;
        }
        if (name.equals("left_leg")) {
            return LEFT_LEG;
        }
        if (name.equals("right_leg")) {
            return RIGHT_LEG;
        }
        return null;
    }

    public String boneName() {
        return this.boneName;
    }

    public float restX() {
        return this.restX;
    }

    public float restY() {
        return this.restY;
    }

    public float restZ() {
        return this.restZ;
    }

    public float centerY() {
        return this.centerY;
    }

    public boolean follows() {
        return this != ROOT;
    }
}

