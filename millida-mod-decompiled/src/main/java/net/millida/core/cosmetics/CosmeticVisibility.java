/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.List;
import java.util.UUID;
import net.millida.core.MillidaSettings;
import net.millida.core.combat.CombatFeed;
import net.millida.core.combat.CombatTracker;
import net.millida.core.integrity.ForeignPatches;

public final class CosmeticVisibility {
    private static final CosmeticVisibility SHARED = new CosmeticVisibility();
    private final CombatTracker combat = new CombatTracker();
    private MillidaSettings settings = new MillidaSettings();
    private boolean hiddenByKey;
    private boolean dressing;

    CosmeticVisibility() {
    }

    public static CosmeticVisibility get() {
        return SHARED;
    }

    public synchronized void settings(MillidaSettings value) {
        if (value != null) {
            this.settings = value;
        }
    }

    public synchronized void observe(long now, CombatTracker.Body me, UUID aimed, List<CombatTracker.Body> others) {
        if (this.combat.observe(now, me, aimed, others)) {
            CombatFeed.exchange(now);
        }
    }

    public synchronized UUID attacker(long now) {
        return this.combat.attacker(now);
    }

    public synchronized UUID self() {
        return this.combat.self();
    }

    public synchronized boolean fightingWith(UUID id, long now) {
        return id != null && this.combat.involved(id, now);
    }

    public boolean hidden(UUID id) {
        return this.hidden(id, System.currentTimeMillis());
    }

    public synchronized boolean hidden(UUID id, long now) {
        if (id == null) {
            return false;
        }
        if (ForeignPatches.present()) {
            return true;
        }
        if (this.dressing) {
            return false;
        }
        if (this.hiddenByKey) {
            return true;
        }
        return this.settings.hideCosmeticsInCombat() && this.combat.involved(id, now);
    }

    public boolean armorShown(UUID id) {
        return this.armorShown(id, System.currentTimeMillis());
    }

    public synchronized boolean armorShown(UUID id, long now) {
        if (id == null || id.equals(this.combat.self())) {
            return false;
        }
        if (this.settings.armorInfoAlways()) {
            return true;
        }
        return this.settings.combatArmorInfo() && this.combat.opponent(id, now);
    }

    public synchronized boolean toggleHidden() {
        this.hiddenByKey = !this.hiddenByKey;
        return this.hiddenByKey;
    }

    public synchronized boolean hiddenByKey() {
        return this.hiddenByKey;
    }

    public synchronized void dressing(boolean value) {
        this.dressing = value;
    }

    public synchronized void forgetCombat() {
        this.combat.reset();
    }
}

