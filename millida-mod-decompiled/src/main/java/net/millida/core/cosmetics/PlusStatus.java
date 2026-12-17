/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import net.millida.core.cosmetics.PlusPromo;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class PlusStatus {
    public static final PlusStatus UNKNOWN = new PlusStatus(false, false, null, false, 29900, 0, 1.0f);
    private final boolean known;
    private final boolean active;
    private final String paidUntil;
    private final boolean canceled;
    private final int priceKopecks;
    private final int rubiesOnPay;
    private final float shardBoost;
    private final String promo;
    private final long untilMillis;
    private final long skewMillis;
    private boolean diamond;

    PlusStatus(boolean known, boolean active, String paidUntil, boolean canceled, int priceKopecks, int rubiesOnPay, float shardBoost) {
        this(known, active, paidUntil, canceled, priceKopecks, rubiesOnPay, shardBoost, null, 0L);
    }

    PlusStatus(boolean known, boolean active, String paidUntil, boolean canceled, int priceKopecks, int rubiesOnPay, float shardBoost, String promo, long skewMillis) {
        this.promo = promo == null || promo.isEmpty() ? null : promo;
        this.untilMillis = PlusPromo.parseIso(paidUntil);
        this.skewMillis = skewMillis;
        this.known = known;
        this.active = active;
        this.paidUntil = paidUntil;
        this.canceled = canceled;
        this.priceKopecks = priceKopecks;
        this.rubiesOnPay = Math.max(0, rubiesOnPay);
        this.shardBoost = shardBoost > 1.0f ? shardBoost : 1.0f;
    }

    public static PlusStatus parse(String body) {
        return PlusStatus.parse(body, 0L, 0L);
    }

    public static PlusStatus parse(String body, long serverNow, long localNow) {
        if (body == null) {
            return UNKNOWN;
        }
        JsonValue root = Json.parse(body);
        if (!root.isObject()) {
            return UNKNOWN;
        }
        PlusStatus status = new PlusStatus(true, root.get("active").asBoolean(false), root.get("paidUntil").asString(null), root.get("canceled").asBoolean(false), root.get("priceKopecks").asInt(PlusStatus.UNKNOWN.priceKopecks), root.get("rubiesOnPay").asInt(0), root.get("shardBoost").asFloat(1.0f), root.get("promo").asString(null), serverNow > 0L && localNow > 0L ? serverNow - localNow : 0L);
        status.diamond = "DIAMOND".equalsIgnoreCase(root.get("tier").asString(""));
        return status;
    }

    public boolean diamond() {
        return this.diamond;
    }

    public boolean known() {
        return this.known;
    }

    public boolean active() {
        return this.active;
    }

    public String paidUntil() {
        return this.paidUntil;
    }

    public String promo() {
        return this.active && this.promo != null && this.untilMillis > 0L ? this.promo : null;
    }

    public long promoLeft(long localNow) {
        if (this.promo() == null) {
            return -1L;
        }
        return Math.max(0L, this.untilMillis - (localNow + this.skewMillis));
    }

    public boolean canceled() {
        return this.canceled;
    }

    public int priceKopecks() {
        return this.priceKopecks;
    }

    public int rubiesOnPay() {
        return this.rubiesOnPay;
    }

    public float shardBoost() {
        return this.shardBoost;
    }
}

