/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.security.SecureRandom;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.menu.MenuApi;
import net.millida.core.menu.MenuFeeds;
import net.millida.core.menu.Room;
import net.millida.core.menu.RoomLogic;
import net.millida.core.menu.RoomWizardLogic;

final class RoomsNet {
    static final String SESSION_KEY = RoomsNet.sessionKey();
    private final MenuFeeds feeds;
    private final Queue<Runnable> later = new ConcurrentLinkedQueue<Runnable>();

    RoomsNet(MenuFeeds feeds) {
        this.feeds = feeds;
    }

    void drain() {
        Runnable task;
        while ((task = this.later.poll()) != null) {
            task.run();
        }
    }

    void reserve(Room room, String nick, String uuid, Done done) {
        this.send("POST", "/rooms/" + RoomsNet.enc(room.id) + "/reserve", RoomsNet.whoBody(null, nick, uuid, SESSION_KEY), "{\"reservedUntil\":0,\"slotsLeft\":1}", done);
    }

    void release(Room room, String nick) {
        this.send("DELETE", RoomsNet.releasePath(room.id, nick, SESSION_KEY), null, "{}", null);
    }

    static String releasePath(String roomId, String nick, String key) {
        return "/rooms/" + RoomsNet.enc(roomId) + "/reserve?nick=" + RoomsNet.enc(nick == null ? "" : nick) + "&key=" + RoomsNet.enc(key);
    }

    static String whoBody(String code, String nick, String uuid, String key) {
        return "{" + (code == null ? "" : "\"code\":\"" + Json.escape(code) + "\",") + "\"nick\":\"" + Json.escape(nick == null ? "" : nick) + "\",\"uuid\":\"" + Json.escape(uuid == null ? "" : uuid) + "\",\"key\":\"" + Json.escape(key) + "\"}";
    }

    private static String sessionKey() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        StringBuilder out = new StringBuilder(32);
        for (byte b : bytes) {
            out.append(Character.forDigit(b >> 4 & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
        }
        return out.toString();
    }

    void joinByCode(String code, String nick, String uuid, Done done) {
        this.send("POST", "/rooms/join", RoomsNet.whoBody(code, nick, uuid, SESSION_KEY), "{\"address\":\"raid.millida.host\",\"roomId\":\"r2\"}", done);
    }

    void players(Room room, Done done) {
        this.send("GET", "/rooms/" + RoomsNet.enc(room.id) + "/players", null, "{\"me\":\"owner\",\"players\":[{\"name\":\"Alex\",\"role\":\"owner\",\"minutes\":84},{\"name\":\"Steve\",\"role\":\"mod\",\"minutes\":51},{\"name\":\"Creeper_Fan\",\"minutes\":32},{\"name\":\"Notch2\",\"minutes\":12},{\"name\":\"Herobrine\",\"minutes\":3}]}", done);
    }

    void moderate(Room room, String action, String player, boolean remove, Done done) {
        String path = "/rooms/" + RoomsNet.enc(room.id) + "/" + action;
        if (remove) {
            this.send("DELETE", path + "/" + RoomsNet.enc(player), null, "{}", done);
        } else {
            this.send("POST", path, "{\"player\":\"" + Json.escape(player) + "\"}", "{}", done);
        }
    }

    void invites(Done done) {
        this.send("GET", "/rooms/invites", null, System.getProperty("millida.menu.invites") == null ? "{\"invites\":[]}" : "{\"invites\":[{\"id\":\"i1\",\"from\":\"Kirpich\",\"roomId\":\"r3\",\"roomName\":\"BedWars Arena\"}]}", done);
    }

    void declineInvite(String id) {
        this.send("DELETE", "/rooms/invites/" + RoomsNet.enc(id), null, "{}", null);
    }

    void listing(String section, String category, String query, int page, Done done) {
        String path = "/catalog/listing?section=" + RoomsNet.enc(section) + (category.isEmpty() ? "" : "&category=" + RoomsNet.enc(category)) + "&sort=popular&page=" + page + "&perPage=" + 20 + (query.trim().length() >= 2 ? "&q=" + RoomsNet.enc(query.trim()) : "");
        this.send("GET", path, null, RoomWizardLogic.mockListing(page, query.trim()), done);
    }

    void quotes(final String lang, final Done done) {
        this.send("GET", "/hosting/plans/quotes/mine?brand=millida&lang=" + RoomsNet.enc(lang), null, "[{\"code\":\"start\",\"displayCurrency\":\"RUB\",\"priceMinor\":14900,\"chargeKopecks\":14900,\"terms\":[{\"months\":1,\"payKopecks\":14900,\"perMonthKopecks\":14900,\"discountBps\":0},{\"months\":12,\"payKopecks\":107300,\"perMonthKopecks\":8942,\"discountKopecks\":71500,\"discountBps\":4000}]},{\"code\":\"plus\",\"displayCurrency\":\"RUB\",\"priceMinor\":29900,\"chargeKopecks\":29900,\"terms\":[{\"months\":1,\"payKopecks\":29900,\"perMonthKopecks\":29900,\"discountBps\":0},{\"months\":12,\"payKopecks\":215300,\"perMonthKopecks\":17942,\"discountKopecks\":143500,\"discountBps\":4000}]},{\"code\":\"max\",\"displayCurrency\":\"RUB\",\"priceMinor\":59900,\"chargeKopecks\":59900,\"terms\":[{\"months\":1,\"payKopecks\":59900,\"perMonthKopecks\":59900,\"discountBps\":0}]}]", new Done(){

            @Override
            public void done(boolean ok, String code, String body) {
                if (ok) {
                    done.done(true, code, body);
                } else {
                    RoomsNet.this.send("GET", "/hosting/plans/quotes?brand=millida&lang=" + RoomsNet.enc(lang), null, "[{\"code\":\"start\",\"displayCurrency\":\"RUB\",\"priceMinor\":14900,\"chargeKopecks\":14900,\"terms\":[{\"months\":1,\"payKopecks\":14900,\"perMonthKopecks\":14900,\"discountBps\":0},{\"months\":12,\"payKopecks\":107300,\"perMonthKopecks\":8942,\"discountKopecks\":71500,\"discountBps\":4000}]},{\"code\":\"plus\",\"displayCurrency\":\"RUB\",\"priceMinor\":29900,\"chargeKopecks\":29900,\"terms\":[{\"months\":1,\"payKopecks\":29900,\"perMonthKopecks\":29900,\"discountBps\":0},{\"months\":12,\"payKopecks\":215300,\"perMonthKopecks\":17942,\"discountKopecks\":143500,\"discountBps\":4000}]},{\"code\":\"max\",\"displayCurrency\":\"RUB\",\"priceMinor\":59900,\"chargeKopecks\":59900,\"terms\":[{\"months\":1,\"payKopecks\":59900,\"perMonthKopecks\":59900,\"discountBps\":0}]}]", done);
                }
            }
        });
    }

    void plans(Done done) {
        this.send("GET", "/hosting/plans?brand=millida", null, "{\"plans\":[{\"code\":\"free\",\"name\":\"Free\",\"line\":\"free\",\"ramMb\":1024,\"maxPlayers\":5,\"priceKopecks\":0},{\"code\":\"start\",\"name\":\"Start\",\"ramMb\":2048,\"maxPlayers\":10,\"priceKopecks\":14900},{\"code\":\"plus\",\"name\":\"Plus\",\"ramMb\":4096,\"maxPlayers\":25,\"priceKopecks\":29900},{\"code\":\"max\",\"name\":\"Max\",\"ramMb\":8192,\"maxPlayers\":60,\"priceKopecks\":59900}]}", done);
    }

    void mine(Done done) {
        this.send("GET", "/rooms/mine", null, MenuFeeds.mockNoHost() ? "{\"servers\":[]}" : "{\"servers\":[{\"id\":\"s1\",\"name\":\"\u041c\u043e\u0439 \u0441\u0435\u0440\u0432\u0435\u0440\",\"address\":\"my.millida.host\",\"canCreateRoom\":true,\"isRoom\":false}]}", done);
    }

    void plan(RoomWizardLogic.Pick pick, Done done) {
        this.send("GET", "/rooms/wizard/plan?slots=" + pick.slots + "&pack=" + RoomsNet.enc(pick.kind), null, "{\"tariff\":\"plus\",\"name\":\"Plus\",\"priceRub\":299,\"ram\":4}", done);
    }

    void create(RoomWizardLogic.Server server, RoomWizardLogic.Pick pick, Done done) {
        this.send("POST", "/rooms", RoomWizardLogic.createBody(server, pick), "{\"room\":{\"address\":\"" + server.address + "\",\"name\":\"" + pick.name + "\"}}", done);
    }

    void money(Done done) {
        this.send("GET", "/me/money", null, "{}", done);
    }

    void myServers(Done done) {
        this.send("GET", "/hosting/servers/me", null, "[]", done);
    }

    void topup(String body, Done done) {
        this.send("POST", "/core/wallet/topup", body, "{}", done);
    }

    void topupStatus(String id, Done done) {
        this.send("GET", "/core/wallet/topups/" + RoomsNet.enc(id) + "/status", null, "{\"status\":\"PENDING\"}", done);
    }

    void orderServer(String body, Done done) {
        this.send("POST", "/hosting/servers", body, "{}", done);
    }

    void openRoom(String serverId, Done done) {
        this.send("POST", "/rooms", "{\"serverId\":\"" + Json.escape(serverId) + "\"}", "{\"room\":{}}", done);
    }

    private static String enc(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        }
        catch (UnsupportedEncodingException never) {
            return "";
        }
    }

    private void send(final String method, final String path, final String body, final String mock, final Done done) {
        this.feeds.async(new Runnable(){

            @Override
            public void run() {
                boolean ok;
                String code = "";
                String text = "";
                if (MenuFeeds.mock()) {
                    ok = true;
                    text = mock;
                } else {
                    HttpTransport.Reply reply = RoomsNet.this.call(method, path, body);
                    ok = reply != null && reply.success();
                    String string = text = reply == null || reply.body() == null ? "" : reply.body();
                    if (!ok) {
                        code = RoomLogic.errorCode(text);
                        if (code.isEmpty() && reply != null && (reply.status() == 401 || reply.status() == 403)) {
                            code = RoomsNet.this.feeds.signedIn() ? "REFUSED" : "SIGNIN";
                        }
                        System.out.println("[Millida] rooms " + method + " " + path + " -> " + (reply == null ? "no answer" : String.valueOf(reply.status())) + (code.isEmpty() ? "" : " " + code));
                    }
                }
                if (done != null) {
                    final boolean fOk = ok;
                    final String fCode = code;
                    final String fText = text;
                    RoomsNet.this.later.add(new Runnable(){

                        @Override
                        public void run() {
                            done.done(fOk, fCode, fText);
                        }
                    });
                }
            }
        });
    }

    private HttpTransport.Reply call(String method, String path, String body) {
        MenuApi api = this.feeds.api();
        try {
            if (api == null) {
                return null;
            }
            if ("GET".equals(method)) {
                return api.get(path);
            }
            if ("POST".equals(method)) {
                return api.post(path, body);
            }
            return api.delete(path);
        }
        catch (RuntimeException failed) {
            return null;
        }
    }

    static interface Done {
        public void done(boolean var1, String var2, String var3);
    }
}

