/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.menu.HostData;
import net.millida.core.menu.RoomLogic;

final class HostPayLogic {
    private static final int[] TERMS = new int[]{1, 3, 6, 12};
    static final int ROOM_NAME_MAX = 32;
    private static final long MIN_RUB = 10000L;
    private static final long MIN_USD = 500L;

    private HostPayLogic() {
    }

    static int term(int months) {
        for (int each : TERMS) {
            if (each != months) continue;
            return months;
        }
        return 1;
    }

    static String intent(Order order) {
        StringBuilder out = new StringBuilder("{\"kind\":\"hosting-new\",\"ref\":\"").append(Json.escape(order.planCode)).append("\",\"meta\":{\"months\":").append(HostPayLogic.term(order.months)).append(",\"playKind\":\"").append(Json.escape(order.playKind)).append("\",\"direct\":\"y\"");
        if (order.room()) {
            out.append(",\"openRoom\":\"y\"");
            String name = HostPayLogic.roomName(order.roomName);
            if (!name.isEmpty()) {
                out.append(",\"roomName\":\"").append(Json.escape(name)).append("\"");
            }
            String lang = order.roomLang == null ? "" : order.roomLang.toLowerCase(Locale.ROOT);
            String string = lang = lang.length() > 2 ? lang.substring(0, 2) : lang;
            if (lang.matches("[a-z]{2}")) {
                out.append(",\"roomLang\":\"").append(lang).append("\"");
            }
        }
        return out.append("}}").toString();
    }

    static String roomName(String raw) {
        String name = raw == null ? "" : raw.replaceAll("\\s+", " ").trim();
        return name.codePointCount(0, name.length()) <= 32 ? name : name.substring(0, name.offsetByCodePoints(0, 32));
    }

    static String topupBody(long amountMinor, String currency, Order order) {
        return "{\"amountKopecks\":" + amountMinor + ",\"currency\":\"" + Json.escape(currency) + "\",\"intent\":" + HostPayLogic.intent(order) + "}";
    }

    static String orderBody(Order order) {
        return "{\"playKind\":\"" + Json.escape(order.playKind) + "\",\"planCode\":\"" + Json.escape(order.planCode) + "\",\"months\":" + HostPayLogic.term(order.months) + "}";
    }

    static String checkoutUrl(String topupId) {
        return "https://millida.net/checkout/topup/" + HostData.encode(topupId);
    }

    static String topupId(String body) {
        try {
            String id = Json.parse(body).get("topupId").asString("");
            return RoomLogic.validToken(id) ? id : "";
        }
        catch (RuntimeException unreadable) {
            return "";
        }
    }

    static String phase(String body) {
        String status;
        try {
            status = Json.parse(body).get("status").asString("");
        }
        catch (RuntimeException unreadable) {
            return "pending";
        }
        if ("PAID".equals(status)) {
            return "paid";
        }
        if ("FAILED".equals(status) || "CANCELLED".equals(status) || "EXPIRED".equals(status) || "REFUNDED".equals(status)) {
            return "failed";
        }
        return "pending";
    }

    static Wallet wallet(String body) {
        try {
            JsonValue root = Json.parse(body);
            JsonValue balance = root.get("balance");
            if (!balance.get("displayMinor").isNumber()) {
                return null;
            }
            JsonValue rub = root.get("topup").get("RUB");
            JsonValue usd = root.get("topup").get("USD");
            return new Wallet(balance.get("displayCurrency").asString(""), (long)balance.get("displayMinor").asDouble(0.0), (long)rub.get("minMinor").asDouble(0.0), (long)rub.get("maxMinor").asDouble(0.0), (long)usd.get("minMinor").asDouble(0.0), (long)usd.get("maxMinor").asDouble(0.0));
        }
        catch (RuntimeException unreadable) {
            return null;
        }
    }

    static Split split(long price, String currency, Wallet wallet) {
        if (wallet == null || price <= 0L || !wallet.currency.equals(currency)) {
            return new Split("unknown", 0L, currency);
        }
        long balance = Math.max(0L, wallet.balance);
        if (balance >= price) {
            return new Split("enough", 0L, currency);
        }
        return new Split("short", HostPayLogic.topup(price - balance, currency, wallet), currency);
    }

    static long topup(long missing, String currency, Wallet wallet) {
        boolean rub = "RUB".equals(currency);
        if (!rub && !"USD".equals(currency)) {
            return 0L;
        }
        long min = Math.max(rub ? 10000L : 500L, wallet == null ? 0L : (rub ? wallet.minRub : wallet.minUsd));
        long max = wallet == null ? 0L : (rub ? wallet.maxRub : wallet.maxUsd);
        long rounded = rub ? (missing + 99L) / 100L * 100L : missing;
        long due = Math.max(rounded, min);
        return max > 0L ? Math.min(due, max) : due;
    }

    static List<Srv> servers(String body) {
        ArrayList<Srv> out = new ArrayList<Srv>();
        try {
            JsonValue root = Json.parse(body);
            JsonValue list = root.isArray() ? root : root.get("servers");
            for (JsonValue item : list.items()) {
                String id = item.get("id").asString("");
                if (!RoomLogic.validToken(id)) continue;
                out.add(new Srv(id, item.get("name").asString(id), item.get("address").asString("")));
            }
        }
        catch (RuntimeException unreadable) {
            out.clear();
        }
        return out;
    }

    static Set<String> ids(List<Srv> list) {
        HashSet<String> out = new HashSet<String>();
        for (Srv each : list) {
            out.add(each.id);
        }
        return out;
    }

    static Srv fresh(List<Srv> list, Set<String> known) {
        for (Srv each : list) {
            if (known.contains(each.id)) continue;
            return each;
        }
        return null;
    }

    static final class Order {
        final String planCode;
        final int months;
        final String playKind;
        final long priceMinor;
        final String currency;
        final String roomName;
        final String roomLang;
        final String siteUrl;

        Order(String planCode, int months, String playKind, long priceMinor, String currency, String roomName, String roomLang, String siteUrl) {
            this.planCode = planCode;
            this.months = months;
            this.playKind = playKind;
            this.priceMinor = priceMinor;
            this.currency = currency;
            this.roomName = roomName;
            this.roomLang = roomLang;
            this.siteUrl = siteUrl;
        }

        boolean room() {
            return this.roomName != null;
        }
    }

    static final class Wallet {
        final String currency;
        final long balance;
        final long minRub;
        final long maxRub;
        final long minUsd;
        final long maxUsd;

        Wallet(String currency, long balance, long minRub, long maxRub, long minUsd, long maxUsd) {
            this.currency = currency;
            this.balance = balance;
            this.minRub = minRub;
            this.maxRub = maxRub;
            this.minUsd = minUsd;
            this.maxUsd = maxUsd;
        }
    }

    static final class Split {
        final String kind;
        final long due;
        final String currency;

        Split(String kind, long due, String currency) {
            this.kind = kind;
            this.due = due;
            this.currency = currency;
        }
    }

    static final class Srv {
        final String id;
        final String name;
        final String address;

        Srv(String id, String name, String address) {
            this.id = id;
            this.name = name;
            this.address = address;
        }
    }
}

