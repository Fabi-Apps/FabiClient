/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.menu.MenuApi;
import net.millida.core.menu.MenuFeeds;
import net.millida.core.menu.MenuHost;

public final class MenuLogin {
    private final MenuApi api;
    private final MenuHost host;
    private final MenuFeeds feeds;
    private volatile State state = State.IDLE;
    private volatile String code = "";
    private volatile String link = "";
    private volatile long generation;

    MenuLogin(MenuApi api, MenuHost host, MenuFeeds feeds) {
        this.api = api;
        this.host = host;
        this.feeds = feeds;
    }

    public State state() {
        return this.state;
    }

    public String link() {
        return this.link;
    }

    public String code() {
        return this.code;
    }

    public synchronized void reset() {
        ++this.generation;
        this.state = State.IDLE;
        this.code = "";
        this.link = "";
    }

    public synchronized void start() {
        if (this.api == null || this.state == State.WAITING) {
            return;
        }
        this.state = State.WAITING;
        final long mine = ++this.generation;
        Thread worker = new Thread(new Runnable(){

            @Override
            public void run() {
                MenuLogin.this.poll(mine);
            }
        }, "FabiClient menu login");
        worker.setDaemon(true);
        worker.start();
    }

    private void poll(long mine) {
        try {
            HttpTransport.Reply init = this.api.post("/auth/launcher/init", "{\"clientName\":\"FabiClient Launcher\"}");
            if (init == null || !init.success()) {
                this.state = State.FAILED;
                return;
            }
            JsonValue start = Json.parse(init.body());
            String device = start.get("deviceCode").asString("");
            this.code = start.get("userCode").asString("");
            String url = start.get("verifyUrl").asString("");
            long deadline = System.currentTimeMillis() + (long)Math.max(60, start.get("expiresInSec").asInt(900)) * 1000L;
            long pause = (long)Math.max(2, start.get("intervalSec").asInt(3)) * 1000L;
            if (device.isEmpty() || !MenuLogin.ours(url)) {
                this.state = State.FAILED;
                return;
            }
            this.link = url;
            this.host.openLink(url);
            while (System.currentTimeMillis() < deadline && mine == this.generation) {
                Thread.sleep(pause);
                HttpTransport.Reply poll = this.api.post("/auth/launcher/poll", "{\"deviceCode\":\"" + Json.escape(device) + "\"}");
                if (poll == null || !poll.success()) continue;
                JsonValue answer = Json.parse(poll.body());
                String status = answer.get("status").asString("");
                if ("ok".equals(status)) {
                    this.api.adopt(answer.get("accessToken").asString(""));
                    this.code = "";
                    this.state = State.IDLE;
                    this.feeds.accountChanged();
                    return;
                }
                if (!"denied".equals(status) && !"expired".equals(status)) continue;
                break;
            }
            this.state = State.FAILED;
        }
        catch (InterruptedException stop) {
            Thread.currentThread().interrupt();
            this.state = State.FAILED;
        }
        catch (RuntimeException failed) {
            this.state = State.FAILED;
        }
    }

    public void again(String url) {
        if (MenuLogin.ours(url)) {
            this.host.openLink(url);
        }
    }

    static boolean ours(String url) {
        try {
            URI uri = new URI(url);
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getUserInfo() == null && (host.equals("fabiapps.us.ci") || host.endsWith(".fabiapps.us.ci"));
        }
        catch (RuntimeException | URISyntaxException bad) {
            return false;
        }
    }

    public static enum State {
        IDLE,
        WAITING,
        FAILED;

    }
}

