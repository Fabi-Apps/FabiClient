package com.fabiclient.mod.combat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Tracks real PvP / combat encounters in memory: hits landed & taken, combos, reach,
 * health/damage delta, and a timestamped hit timeline. Zero fabricated data.
 */
public final class FightRecapTracker {

    public record HitEvent(long offsetMs, boolean outgoing, double reach, float selfHealth) {}

    public static final class Fight {
        public final String opponent;
        public final long startedAt;
        public long endedAt;
        public int hitsLanded;
        public int hitsTaken;
        public int currentCombo;
        public int bestCombo;
        public float damageDealt;
        public float damageTaken;
        public double maxReach;
        public double reachSum;
        public int reachSamples;
        public String result = "En curso";
        public final List<HitEvent> timeline = new ArrayList<>();

        Fight(String opponent, long startedAt) {
            this.opponent = opponent;
            this.startedAt = startedAt;
            this.endedAt = startedAt;
        }

        public double avgReach() {
            return reachSamples == 0 ? 0.0 : reachSum / reachSamples;
        }

        public long durationMs() {
            return Math.max(0L, endedAt - startedAt);
        }
    }

    private static final long FIGHT_TIMEOUT_MS = 10_000L;
    private static final int MAX_HISTORY = 25;

    private static final List<Fight> HISTORY = new ArrayList<>();
    private static Fight active;
    private static float lastSelfHealth = -1f;
    private static float lastOpponentHealth = -1f;
    private static int activeOpponentId = -1;
    private static int currentComboGlobal = 0;
    private static double lastReachGlobal = 0.0;
    private static long lastHitAtGlobal = 0L;

    private FightRecapTracker() {}

    public static int currentCombo() { return currentComboGlobal; }
    public static double lastReach() { return lastReachGlobal; }
    public static long lastHitAt() { return lastHitAtGlobal; }

    public static synchronized List<Fight> history() {
        return Collections.unmodifiableList(new ArrayList<>(HISTORY));
    }

    public static synchronized void clear() {
        HISTORY.clear();
        active = null;
        activeOpponentId = -1;
        lastOpponentHealth = -1f;
    }

    public static synchronized void recordOutgoingHit(Entity target) {
        if (!(target instanceof LivingEntity living)) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null) return;

        long now = System.currentTimeMillis();
        double reach = mc.player.getEyePosition().distanceTo(living.getBoundingBox().getCenter());
        lastReachGlobal = reach;
        lastHitAtGlobal = now;
        currentComboGlobal++;

        if (!(living instanceof Player)) return; // Fight Recap tracks PvP duels specifically

        String oppName = living.getName().getString();
        if (active == null || !active.opponent.equals(oppName) || now - active.endedAt > FIGHT_TIMEOUT_MS) {
            finishActive("Finalizada");
            active = new Fight(oppName, now);
            HISTORY.add(0, active);
            while (HISTORY.size() > MAX_HISTORY) HISTORY.remove(HISTORY.size() - 1);
            activeOpponentId = living.getId();
            lastOpponentHealth = living.getHealth();
        }
        active.hitsLanded++;
        active.currentCombo++;
        if (active.currentCombo > active.bestCombo) active.bestCombo = active.currentCombo;
        active.reachSum += reach;
        active.reachSamples++;
        if (reach > active.maxReach) active.maxReach = reach;
        active.endedAt = now;
        active.timeline.add(new HitEvent(now - active.startedAt, true, reach, mc.player.getHealth()));
    }

    public static synchronized void tick(Minecraft mc) {
        if (mc == null || mc.player == null || mc.level == null) {
            lastSelfHealth = -1f;
            return;
        }
        long now = System.currentTimeMillis();
        float hp = mc.player.getHealth();

        if (lastSelfHealth > 0f && hp < lastSelfHealth) {
            float dmg = lastSelfHealth - hp;
            currentComboGlobal = 0;
            if (active != null) {
                active.hitsTaken++;
                active.damageTaken += dmg;
                active.currentCombo = 0;
                active.endedAt = now;
                active.timeline.add(new HitEvent(now - active.startedAt, false, 0.0, hp));
            }
        }
        lastSelfHealth = hp;

        if (active != null) {
            if (activeOpponentId >= 0) {
                Entity e = mc.level.getEntity(activeOpponentId);
                if (e instanceof LivingEntity le) {
                    float oppHp = le.getHealth();
                    if (lastOpponentHealth > 0f && oppHp < lastOpponentHealth) {
                        active.damageDealt += (lastOpponentHealth - oppHp);
                    }
                    lastOpponentHealth = oppHp;
                    if (!le.isAlive() || oppHp <= 0f) {
                        finishActive("Victoria");
                        return;
                    }
                }
            }
            if (!mc.player.isAlive() || hp <= 0f) {
                finishActive("Derrota");
                return;
            }
            if (now - active.endedAt > FIGHT_TIMEOUT_MS) {
                finishActive("Finalizada");
            }
        }
    }

    private static void finishActive(String result) {
        if (active != null) {
            active.result = result;
            active = null;
            activeOpponentId = -1;
            lastOpponentHealth = -1f;
        }
    }
}
