/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.menu.HostData;
import net.millida.core.menu.RoomLogic;

final class RoomWizardLogic {
    static final int[] SLOTS = new int[]{2, 4, 8, 16, 30};
    static final String[] KINDS = new String[]{"survival", "maps", "mini", "pack"};
    static final String[] VERSIONS = new String[]{"1.21.11", "1.21.4", "1.21.1", "1.20.1"};
    private static final Pattern TECH = Pattern.compile("benchmark|stress|fps|\\btest(er)?\\b|\u0442\u0435\u0441\u0442|data.?pack|\u0434\u0430\u0442\u0430\u043f\u0430\u043a", 66);
    static final String MOCK_PLANS = "{\"plans\":[{\"code\":\"free\",\"name\":\"Free\",\"line\":\"free\",\"ramMb\":1024,\"maxPlayers\":5,\"priceKopecks\":0},{\"code\":\"start\",\"name\":\"Start\",\"ramMb\":2048,\"maxPlayers\":10,\"priceKopecks\":14900},{\"code\":\"plus\",\"name\":\"Plus\",\"ramMb\":4096,\"maxPlayers\":25,\"priceKopecks\":29900},{\"code\":\"max\",\"name\":\"Max\",\"ramMb\":8192,\"maxPlayers\":60,\"priceKopecks\":59900}]}";
    static final String[] LANGS = new String[]{"ru", "en", "uk", "kk"};
    static final int NAME_MIN = 3;
    static final int LIST_PER_PAGE = 20;
    static final int NAME_MAX = 24;
    static final String ORDER_URL = "https://millida.net/hosting/new";
    static final String MOCK_MINE = "{\"servers\":[{\"id\":\"s1\",\"name\":\"\u041c\u043e\u0439 \u0441\u0435\u0440\u0432\u0435\u0440\",\"address\":\"my.millida.host\",\"canCreateRoom\":true,\"isRoom\":false}]}";
    static final String MOCK_QUOTES = "[{\"code\":\"start\",\"displayCurrency\":\"RUB\",\"priceMinor\":14900,\"chargeKopecks\":14900,\"terms\":[{\"months\":1,\"payKopecks\":14900,\"perMonthKopecks\":14900,\"discountBps\":0},{\"months\":12,\"payKopecks\":107300,\"perMonthKopecks\":8942,\"discountKopecks\":71500,\"discountBps\":4000}]},{\"code\":\"plus\",\"displayCurrency\":\"RUB\",\"priceMinor\":29900,\"chargeKopecks\":29900,\"terms\":[{\"months\":1,\"payKopecks\":29900,\"perMonthKopecks\":29900,\"discountBps\":0},{\"months\":12,\"payKopecks\":215300,\"perMonthKopecks\":17942,\"discountKopecks\":143500,\"discountBps\":4000}]},{\"code\":\"max\",\"displayCurrency\":\"RUB\",\"priceMinor\":59900,\"chargeKopecks\":59900,\"terms\":[{\"months\":1,\"payKopecks\":59900,\"perMonthKopecks\":59900,\"discountBps\":0}]}]";

    private RoomWizardLogic() {
    }

    static boolean nameOk(String name) {
        return name != null && name.trim().length() >= 3 && name.length() <= 24;
    }

    static List<Server> mine(String body) {
        ArrayList<Server> out = new ArrayList<Server>();
        try {
            JsonValue root = Json.parse(body);
            JsonValue list = root.isArray() ? root : root.get("servers");
            for (JsonValue item : list.items()) {
                String id = item.get("id").asString("");
                if (!RoomLogic.validToken(id)) continue;
                out.add(new Server(id, item.get("name").asString(id), item.get("address").asString(""), item.get("canCreateRoom").asBoolean(false), item.get("isRoom").asBoolean(false)));
            }
        }
        catch (RuntimeException unreadable) {
            out.clear();
        }
        return out;
    }

    static List<Server> own(List<Server> all) {
        ArrayList<Server> out = new ArrayList<Server>();
        for (Server each : all) {
            if (!each.canCreate || each.isRoom) continue;
            out.add(each);
        }
        return out;
    }

    static Server opened(List<Server> all) {
        for (Server each : all) {
            if (!each.isRoom) continue;
            return each;
        }
        return null;
    }

    static String[] plan(String body) {
        try {
            JsonValue root = Json.parse(body);
            String tariff = root.get("tariff").asString("");
            if (tariff.isEmpty()) {
                return null;
            }
            return new String[]{tariff, root.get("name").asString(tariff), String.valueOf(root.get("priceRub").asInt(0)), String.valueOf(root.get("ram").asInt(0))};
        }
        catch (RuntimeException unreadable) {
            return null;
        }
    }

    static String createBody(Server server, Pick pick) {
        return "{\"serverId\":\"" + Json.escape(server.id) + "\"}";
    }

    static String hostingUrl(Pick pick, String tariff, int months) {
        return "https://millida.net/hosting/new?" + (tariff == null || tariff.isEmpty() ? "" : "plan=" + RoomWizardLogic.enc(tariff) + "&") + "months=" + months + "&kind=" + RoomWizardLogic.enc(pick.kind) + (!pick.install.isEmpty() ? "&install=" + RoomWizardLogic.enc(pick.install) : (pick.intent.isEmpty() ? "" : "&na-server=" + RoomWizardLogic.enc(pick.intent))) + "&utm_source=millida-mod&utm_medium=room_wizard";
    }

    static String launcherUrl(Pick pick, String version) {
        return "millida://room/new?slots=" + pick.slots + "&kind=" + RoomWizardLogic.enc(pick.kind) + "&version=" + RoomWizardLogic.enc(version);
    }

    static CardPage cards(String body, String section) {
        CardPage out = new CardPage();
        try {
            for (JsonValue card : Json.parse(body).get("items").items()) {
                String version;
                ++out.raw;
                String slug = card.get("slug").asString("");
                String title = card.get("title").asString("");
                String edition = card.get("edition").asString("");
                boolean java = edition.isEmpty() || "JAVA".equals(edition) || "BOTH".equals(edition);
                String text = title + " " + card.get("summary").asString("") + " " + slug;
                if (!RoomLogic.validToken(slug) || title.isEmpty() || !java || "addons".equals(card.get("section").asString("")) || TECH.matcher(text).find()) continue;
                String author = card.get("author").asString("");
                String string = version = card.get("versions").items().isEmpty() ? card.get("version").asString("") : card.get("versions").items().get(0).asString("");
                String line = author.isEmpty() ? version : (version.isEmpty() ? author : author + " \u00b7 " + version);
                out.items.add(new String[]{slug, title, line, RoomWizardLogic.installOf(card), section + "/" + slug});
            }
        }
        catch (RuntimeException unreadable) {
            return null;
        }
        return out;
    }

    static String installOf(JsonValue card) {
        int curse = card.get("curseforgeId").asInt(0);
        if (curse > 0) {
            return "curseforge:" + curse;
        }
        Matcher modrinth = Pattern.compile("modrinth\\.com/[a-z-]+/([A-Za-z0-9._~-]+)").matcher(card.get("sourceUrl").asString(""));
        return modrinth.find() ? "modrinth:" + modrinth.group(1) : "";
    }

    static String mockListing(int page, String query) {
        StringBuilder out = new StringBuilder("{\"items\":[");
        int count = page >= 3 ? 7 : 20;
        for (int i = 0; i < count; ++i) {
            int n = (page - 1) * 20 + i + 1;
            String title = i == 3 ? "FPS Benchmark " + n : "Map " + n + (query.isEmpty() ? "" : " " + query);
            out.append(i == 0 ? "" : ",").append("{\"slug\":\"map-").append(n).append("\",\"title\":\"").append(title).append("\",\"author\":\"Author").append(n % 7).append("\",\"versions\":[\"1.21.").append(n % 5).append("\"],\"downloads\":").append(10000 - n).append(",\"edition\":\"").append(i == 5 ? "BEDROCK" : "JAVA").append("\",\"section\":\"maps\"}");
        }
        return out.append("]}").toString();
    }

    static List<HostData.Plan> paid(List<HostData.Plan> all) {
        ArrayList<HostData.Plan> out = new ArrayList<HostData.Plan>();
        for (HostData.Plan each : all) {
            if (each.free() || each.hidden) continue;
            out.add(each);
        }
        if (out.size() > 6) {
            for (int i = out.size() - 1; i >= 0; --i) {
                if (!"mc-24".equals(((HostData.Plan)out.get((int)i)).code)) continue;
                out.remove(i);
            }
        }
        Collections.sort(out, new Comparator<HostData.Plan>(){

            @Override
            public int compare(HostData.Plan a, HostData.Plan b) {
                return Long.compare(a.priceKopecks, b.priceKopecks);
            }
        });
        return out;
    }

    static String fitting(List<HostData.Plan> paid, String tariff, int slots) {
        for (HostData.Plan each : paid) {
            if (!each.code.equals(tariff)) continue;
            return tariff;
        }
        for (HostData.Plan each : paid) {
            if (each.maxPlayers < slots) continue;
            return each.code;
        }
        return paid.isEmpty() ? "" : paid.get((int)(paid.size() - 1)).code;
    }

    static List<Quote> quotes(String body) {
        ArrayList<Quote> out = new ArrayList<Quote>();
        try {
            JsonValue root = Json.parse(body);
            JsonValue list = root.isArray() ? root : root.get("plans");
            for (JsonValue item : list.items()) {
                String code = item.get("code").asString("");
                String currency = item.get("displayCurrency").asString("");
                if (code.isEmpty() || currency.isEmpty() || !item.get("priceMinor").isNumber()) continue;
                long month = (long)item.get("priceMinor").asDouble(0.0);
                long year = 0L;
                long yearList = 0L;
                int bps = 0;
                ArrayList<JsonValue> terms = new ArrayList<JsonValue>(item.get("terms").items());
                if (item.get("holiday").isObject()) {
                    terms.add(item.get("holiday"));
                }
                for (JsonValue term : terms) {
                    long pay = (long)term.get("payKopecks").asDouble(0.0);
                    int months = term.get("months").asInt(0);
                    if (months == 1 && term.get("holiday").asBoolean(false) && pay > 0L) {
                        month = pay;
                    }
                    if (months != 12 || pay <= 0L || year != 0L && !term.get("holiday").asBoolean(false)) continue;
                    year = pay;
                    yearList = (long)term.get("listKopecks").asDouble(pay);
                    bps = term.get("discountBps").asInt(0);
                }
                out.add(new Quote(code, currency, month, year, yearList, bps));
            }
        }
        catch (RuntimeException unreadable) {
            out.clear();
        }
        return out;
    }

    static Quote quoteOf(List<Quote> all, String code) {
        for (Quote each : all) {
            if (!each.code.equals(code)) continue;
            return each;
        }
        return null;
    }

    static String money(long minor, String currency) {
        if ("RUB".equals(currency)) {
            return (minor + 99L) / 100L + " \u20bd";
        }
        String number = String.format(Locale.ROOT, "%d.%02d", minor / 100L, minor % 100L);
        return "USD".equals(currency) ? "$" + number : ("INR".equals(currency) ? "\u20b9" + number : number + " " + currency);
    }

    private static String enc(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        }
        catch (UnsupportedEncodingException never) {
            return "";
        }
    }

    static final class Server {
        final String id;
        final String name;
        final String address;
        final boolean canCreate;
        final boolean isRoom;

        Server(String id, String name, String address, boolean canCreate, boolean isRoom) {
            this.id = id;
            this.name = name;
            this.address = address;
            this.canCreate = canCreate;
            this.isRoom = isRoom;
        }
    }

    static final class Pick {
        int slots = 10;
        String kind = "survival";
        String what = "";
        String install = "";
        String intent = "";
        String name = "";
        String lang = "ru";
        String version = "";

        Pick() {
        }
    }

    static final class CardPage {
        final List<String[]> items = new ArrayList<String[]>();
        int raw;

        CardPage() {
        }
    }

    static final class Quote {
        final String code;
        final String currency;
        final long month;
        final long year;
        final long yearList;
        final int discountBps;

        Quote(String code, String currency, long month, long year, long yearList, int discountBps) {
            this.code = code;
            this.currency = currency;
            this.month = month;
            this.year = year;
            this.yearList = yearList;
            this.discountBps = discountBps;
        }

        boolean hasYear() {
            return this.year > 0L;
        }

        long saving() {
            return Math.max(0L, this.month * 12L - this.year);
        }
    }
}

