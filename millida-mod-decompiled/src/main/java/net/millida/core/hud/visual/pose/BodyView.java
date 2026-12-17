/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.pose;

import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;

public final class BodyView {
    public static final int HIDE_HEAD = 1;
    public static final int HIDE_RIGHT_ARM = 2;
    public static final int HIDE_LEFT_ARM = 4;
    static final float BACK_STANDING = 0.25f;
    static final float BACK_CROUCHING = 0.27f;
    static final float BACK_RIDING = 0.2f;
    static final float OFFSET_STEP = 0.01f;
    static final float RAISED_LOOK = -35.0f;
    private static boolean drawn;

    private BodyView() {
    }

    public static boolean shown(Input in) {
        drawn = BodyView.decide(BodyView.state(), in);
        return drawn;
    }

    public static boolean drawn() {
        return drawn && HudHooks.active("first_person_body");
    }

    public static boolean ownArms(Input in) {
        ModuleState state = BodyView.state();
        return BodyView.decide(state, in) && BodyView.ownArms(state.bool("vanilla_hands"), in);
    }

    public static int hidden(Input in) {
        ModuleState state = BodyView.state();
        return state == null ? 0 : BodyView.hidden(state.bool("vanilla_hands"), in);
    }

    public static void shift(float bodyYaw, Input in, float[] out) {
        ModuleState state = BodyView.state();
        BodyView.shift(bodyYaw, in, state == null ? 0 : state.integer("offset"), out);
    }

    public static boolean hidesSlot(CosmeticSlot slot) {
        return slot == CosmeticSlot.HAT || slot == CosmeticSlot.HEAD || slot == CosmeticSlot.FACE || slot == CosmeticSlot.EARS;
    }

    static boolean visible(boolean vehicles, Input in) {
        if (!in.firstPerson || !in.ownEyes || in.shadowPass) {
            return false;
        }
        if (in.sleeping || in.gliding || in.prone || in.spectator) {
            return false;
        }
        return vehicles || !in.riding;
    }

    static boolean ownArms(boolean vanillaHands, Input in) {
        return !vanillaHands && in.handsHooked && !in.mainMap && !in.offMap && !BodyView.armsTurnToTheEyes(in);
    }

    static boolean armsTurnToTheEyes(Input in) {
        return in.aiming || in.pitch < -35.0f;
    }

    public static int shell(int hidden) {
        int mask = 0;
        if ((hidden & 1) != 0) {
            mask |= 1;
        }
        if ((hidden & 2) != 0) {
            mask |= 4;
        }
        if ((hidden & 4) != 0) {
            mask |= 8;
        }
        return mask;
    }

    static int hidden(boolean vanillaHands, Input in) {
        int mask = 1;
        if (BodyView.ownArms(vanillaHands, in)) {
            return mask;
        }
        int main = in.mainRight ? 2 : 4;
        int off = in.mainRight ? 4 : 2;
        mask |= main;
        if (!in.offEmpty || in.mainMap || BodyView.armsTurnToTheEyes(in)) {
            mask |= off;
        }
        return mask;
    }

    static void shift(float bodyYaw, Input in, int offset, float[] out) {
        float back = (in.riding ? 0.2f : (in.crouching ? 0.27f : 0.25f)) + (float)offset * 0.01f;
        double turn = Math.toRadians(bodyYaw);
        out[0] = (float)(Math.sin(turn) * (double)back);
        out[1] = (float)(-Math.cos(turn) * (double)back);
    }

    private static boolean decide(ModuleState state, Input in) {
        return state != null && BodyView.visible(state.bool("vehicles"), in);
    }

    private static ModuleState state() {
        return HudHooks.active("first_person_body") ? HudHooks.state("first_person_body") : null;
    }

    public static final class Input {
        public boolean firstPerson;
        public boolean ownEyes;
        public boolean sleeping;
        public boolean gliding;
        public boolean prone;
        public boolean spectator;
        public boolean riding;
        public boolean crouching;
        public boolean mainRight = true;
        public boolean mainEmpty;
        public boolean offEmpty;
        public boolean mainMap;
        public boolean offMap;
        public boolean aiming;
        public float pitch;
        public boolean shadowPass;
        public boolean handsHooked;

        public void clear() {
            this.firstPerson = false;
            this.ownEyes = false;
            this.sleeping = false;
            this.gliding = false;
            this.prone = false;
            this.spectator = false;
            this.riding = false;
            this.crouching = false;
            this.mainRight = true;
            this.mainEmpty = false;
            this.offEmpty = false;
            this.mainMap = false;
            this.offMap = false;
            this.aiming = false;
            this.pitch = 0.0f;
            this.shadowPass = false;
            this.handsHooked = false;
        }
    }
}

