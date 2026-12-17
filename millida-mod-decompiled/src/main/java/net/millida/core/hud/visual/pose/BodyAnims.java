/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.pose;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.pose.BodyAct;
import net.millida.core.hud.visual.pose.BodyAnimator;
import net.millida.core.hud.visual.pose.BodyPose;

public final class BodyAnims {
    static final float MEAL_LIFT = -1.35f;
    static final float MEAL_INWARD = 0.55f;
    static final float MEAL_BOB = 0.12f;
    static final float MEAL_BOB_RATE = 0.8f;
    static final float MEAL_LOOK = 0.5f;
    static final float DRINK_LIFT = -1.5f;
    static final float DRINK_HEAD = -0.2f;
    static final float MAP_LIFT = -0.95f;
    static final float MAP_INWARD = 0.35f;
    static final float MAP_LOOK = 0.4f;
    static final float WATCH_LIFT = -0.9f;
    static final float WATCH_INWARD = 0.45f;
    static final float WATCH_LOOK = 0.3f;
    static final float LIGHT_LIFT = -1.15f;
    static final float LIGHT_INWARD = 0.1f;
    static final float LIGHT_LOOK = 0.5f;
    static final float SHIELD_LOOK = 0.6f;
    static final float SHIELD_REACH = 0.6f;
    static final float SHIELD_TURN = 0.5f;
    static final float CLIMB_RATE = 2.6f;
    static final float CLIMB_ARM = -2.0f;
    static final float CLIMB_ARM_SWING = 0.45f;
    static final float CLIMB_ARM_INWARD = 0.1f;
    static final float CLIMB_LEG = -0.35f;
    static final float CLIMB_LEG_SWING = 0.4f;
    static final float ROW_ARM = -0.85f;
    static final float ROW_PULL = 0.4f;
    static final float ROW_SPREAD = 0.15f;
    static final float ROW_SWEEP = 0.2f;
    static final float ROW_FULL_SPEED = 0.25f;
    static final float ROW_FULL_TURN = 4.0f;
    static final float REINS_LIFT = -0.75f;
    static final float REINS_INWARD = 0.3f;
    static final float FALL_START = 0.6f;
    static final float FALL_FULL = 1.4f;
    static final float FALL_ARM_RAISE = 1.0f;
    static final float FALL_ARM_FORWARD = -0.25f;
    static final float FALL_LEG_SPREAD = 0.1f;
    private static final BodyAnimator ANIMATOR = new BodyAnimator();
    private static final Groups GROUPS = new Groups();

    private BodyAnims() {
    }

    public static BodyAnimator.Track track(int entityId, BodyAct act, long nowMillis) {
        ModuleState state;
        ModuleState moduleState = state = HudHooks.active("third_person_anims") ? HudHooks.state("third_person_anims") : null;
        if (state == null) {
            return null;
        }
        BodyAnims.GROUPS.eating = state.bool("eating");
        BodyAnims.GROUPS.held = state.bool("held");
        BodyAnims.GROUPS.climbing = state.bool("ladder");
        BodyAnims.GROUPS.vehicles = state.bool("vehicles");
        BodyAnims.GROUPS.falling = state.bool("falling");
        return ANIMATOR.advance(entityId, act, GROUPS, state.integer("smoothing"), nowMillis);
    }

    public static void pose(BodyAct act, Groups groups, float row, BodyPose out) {
        boolean leftFree;
        boolean rightBusy;
        out.clear();
        if (act.busy) {
            return;
        }
        boolean useRight = act.useMain == act.mainRight;
        boolean leftBusy = rightBusy = act.use == 4;
        if (act.use == 1 || act.use == 2) {
            if (groups.eating) {
                BodyAnims.meal(act, useRight, out);
            }
            rightBusy |= useRight;
            leftBusy |= !useRight;
        } else if (act.use == 3) {
            if (groups.held) {
                out.add(BodyPose.arm(useRight), BodyAnims.clamp(act.headPitch * 0.6f, -0.6f, 0.6f), act.headYaw * 0.5f, 0.0f);
            }
            rightBusy |= useRight;
            leftBusy |= !useRight;
        }
        if (act.swinging) {
            rightBusy |= act.mainRight;
            leftBusy |= !act.mainRight;
        }
        if (groups.held) {
            BodyAnims.held(act, rightBusy, leftBusy, out);
        }
        boolean rightFree = !rightBusy && !out.taken(2);
        boolean bl = leftFree = !leftBusy && !out.taken(3);
        if (act.ride != 0) {
            if (groups.vehicles) {
                BodyAnims.ride(act, row, rightFree, leftFree, out);
            }
        } else if (act.climbing && !act.grounded) {
            if (groups.climbing) {
                BodyAnims.climb(act.y, rightFree, leftFree, out);
            }
        } else if (groups.falling && !act.grounded) {
            BodyAnims.fall(act.fall, rightFree, leftFree, out);
        }
    }

    public static float rowPower(BodyAct act) {
        if (act.ride != 1) {
            return 0.0f;
        }
        return Math.max(BodyAnims.paddle(act, true), BodyAnims.paddle(act, false));
    }

    static float paddle(BodyAct act, boolean right) {
        float ahead = BodyAnims.clamp(Math.abs(act.rideSpeed) / 0.25f, 0.0f, 1.0f);
        float turn = right ? -act.rideTurn : act.rideTurn;
        return BodyAnims.clamp(ahead + BodyAnims.clamp(turn / 4.0f, 0.0f, 1.0f), 0.0f, 1.0f);
    }

    private static void meal(BodyAct act, boolean right, BodyPose out) {
        if (act.use == 2) {
            out.arm(right, -1.5f + act.headPitch * 0.5f, 0.55f, 0.0f);
            out.add(0, -0.2f, 0.0f, 0.0f);
            return;
        }
        float bob = (float)Math.sin(act.useTicks * 0.8f) * 0.12f;
        out.arm(right, -1.35f + bob + act.headPitch * 0.5f, 0.55f, 0.0f);
    }

    private static void held(BodyAct act, boolean rightBusy, boolean leftBusy, BodyPose out) {
        int leftItem;
        int rightItem = act.mainRight ? act.mainItem : act.offItem;
        int n = leftItem = act.mainRight ? act.offItem : act.mainItem;
        if (!rightBusy) {
            BodyAnims.hold(true, rightItem, act.headPitch, out);
        }
        if (!leftBusy) {
            BodyAnims.hold(false, leftItem, act.headPitch, out);
        }
        if (rightBusy || leftBusy) {
            return;
        }
        if (rightItem == 2 && leftItem == 0) {
            BodyAnims.hold(false, 2, act.headPitch, out);
        } else if (leftItem == 2 && rightItem == 0) {
            BodyAnims.hold(true, 2, act.headPitch, out);
        }
    }

    private static void hold(boolean right, int item, float pitch, BodyPose out) {
        if (item == 2) {
            out.arm(right, -0.95f + pitch * 0.4f, 0.35f, 0.0f);
        } else if (item == 3) {
            out.arm(right, -0.9f + pitch * 0.3f, 0.45f, 0.0f);
        } else if (item == 4) {
            out.arm(right, -1.15f + pitch * 0.5f, 0.1f, 0.0f);
        }
    }

    private static void climb(double y, boolean rightFree, boolean leftFree, BodyPose out) {
        float step = (float)Math.sin(y * (double)2.6f);
        if (rightFree) {
            out.arm(true, -2.0f + 0.45f * step, 0.1f, 0.0f);
        }
        if (leftFree) {
            out.arm(false, -2.0f - 0.45f * step, 0.1f, 0.0f);
        }
        out.set(4, -0.35f - 0.4f * step, 0.0f, 0.0f);
        out.set(5, -0.35f + 0.4f * step, 0.0f, 0.0f);
    }

    private static void ride(BodyAct act, float row, boolean rightFree, boolean leftFree, BodyPose out) {
        float power;
        if (act.ride == 2) {
            if (rightFree) {
                out.arm(true, -0.75f, 0.3f, 0.0f);
            }
            if (leftFree) {
                out.arm(false, -0.75f, 0.3f, 0.0f);
            }
            return;
        }
        if (act.ride != 1) {
            return;
        }
        float pull = (float)Math.sin(row);
        float sweep = (float)Math.cos(row);
        if (rightFree) {
            power = BodyAnims.paddle(act, true);
            out.arm(true, -0.85f - 0.4f * pull * power, -0.15f + 0.2f * sweep * power, 0.0f);
        }
        if (leftFree) {
            power = BodyAnims.paddle(act, false);
            out.arm(false, -0.85f - 0.4f * pull * power, -0.15f + 0.2f * sweep * power, 0.0f);
        }
    }

    private static void fall(float speed, boolean rightFree, boolean leftFree, BodyPose out) {
        float share = BodyAnims.clamp((speed - 0.6f) / 0.79999995f, 0.0f, 1.0f);
        float raise = share * share * (3.0f - 2.0f * share);
        if (raise <= 0.0f) {
            return;
        }
        if (rightFree) {
            out.addArm(true, -0.25f * raise, 0.0f, 1.0f * raise);
        }
        if (leftFree) {
            out.addArm(false, -0.25f * raise, 0.0f, 1.0f * raise);
        }
        out.add(4, 0.0f, 0.0f, 0.1f * raise);
        out.add(5, 0.0f, 0.0f, -0.1f * raise);
    }

    static float clamp(float value, float low, float high) {
        return value < low ? low : (value > high ? high : value);
    }

    public static final class Groups {
        public boolean eating = true;
        public boolean held = true;
        public boolean climbing = true;
        public boolean vehicles = true;
        public boolean falling = true;
    }
}

