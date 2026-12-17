/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.party;

import java.util.Locale;
import java.util.concurrent.Executor;
import net.millida.core.http.HttpTransport;
import net.millida.core.hud.visual.ping.Pings;
import net.millida.core.party.PartyFeed;
import net.millida.core.party.PartyGame;

public final class PartyDemo {
    public static final String SERVER = "demo.millida.test";
    private static volatile PartyFeed feed;

    private PartyDemo() {
    }

    public static PartyFeed feed() {
        PartyFeed demo = feed;
        if (demo != null) {
            demo.tick(System.currentTimeMillis(), false, null);
        }
        return demo;
    }

    public static void start(String nick, double x, double y, double z) {
        final String state = "{\"me\":\"me\",\"party\":{\"id\":\"demo\",\"leaderId\":\"me\",\"name\":\"\u041d\u043e\u0447\u043d\u043e\u0439 \u0440\u0435\u0439\u0434\",\"icon\":\"flame\",\"color\":16747068,\"open\":true,\"members\":[{\"userId\":\"me\",\"nickname\":\"You\"},{\"userId\":\"a\",\"nickname\":\"" + nick + "\"},{\"userId\":\"b\",\"nickname\":\"Steve\"}]},\"invites\":[]}";
        final String shares = "{\"shares\":[" + PartyDemo.share("a", x, y, z, 13.0f, 0.88, 0.73, "{\"minecraft:ender_pearl\":9,\"minecraft:golden_apple\":5}") + "," + PartyDemo.share("b", x + 400.0, y, z, 20.0f, 0.1, 0.45, "{}") + "]}";
        Executor direct = new Executor(){

            @Override
            public void execute(Runnable task) {
                task.run();
            }
        };
        PartyFeed demo = new PartyFeed(new PartyFeed.Transport(){

            @Override
            public HttpTransport.Reply get(String path) {
                return HttpTransport.Reply.of(200, "/party/shared".equals(path) ? shares : state);
            }

            @Override
            public HttpTransport.Reply post(String path, String body) {
                return HttpTransport.Reply.of(200, "{}");
            }
        }, direct, new PartyFeed.SignedIn(){

            @Override
            public boolean signedIn() {
                return true;
            }
        }, new PartyGame.HudGate(), null);
        long now = System.currentTimeMillis();
        for (int i = 0; i < 4; ++i) {
            demo.tick(now, false, null);
        }
        Pings.client().clear();
        feed = demo;
    }

    public static void stop() {
        feed = null;
    }

    private static String share(String from, double x, double y, double z, float health, double helmet, double chest, String cooldowns) {
        return String.format(Locale.ROOT, "{\"from\":\"%s\",\"at\":1,\"server\":\"%s\",\"dimension\":\"minecraft:overworld\",\"pos\":{\"x\":%.2f,\"y\":%.2f,\"z\":%.2f},\"health\":%.1f,\"maxHealth\":20,\"food\":18,\"inventory\":[%s,%s,%s,%s,%s,%s,%s,%s],\"marks\":[],\"cooldowns\":%s}", from, SERVER, x, y, z, Float.valueOf(health), PartyDemo.item(36, "diamond_helmet", 1, helmet), PartyDemo.item(37, "netherite_chestplate", 1, chest), PartyDemo.item(38, "netherite_leggings", 1, 0.2), PartyDemo.item(39, "diamond_boots", 1, 0.35), PartyDemo.item(0, "netherite_sword", 1, 0.3), PartyDemo.item(1, "ender_pearl", 16, -1.0), PartyDemo.item(2, "golden_apple", 8, -1.0), PartyDemo.item(9, "cobblestone", 64, -1.0), cooldowns);
    }

    private static String item(int slot, String id, int count, double damage) {
        return "{\"slot\":" + slot + ",\"id\":\"minecraft:" + id + "\",\"count\":" + count + (damage < 0.0 ? "" : ",\"damage\":" + damage) + "}";
    }
}

