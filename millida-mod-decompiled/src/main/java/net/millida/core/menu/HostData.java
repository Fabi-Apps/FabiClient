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
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.regex.Pattern;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.menu.MenuApi;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;

final class HostData {
    static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private final MenuApi api;
    private final Executor pool = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "Millida hosting panel");
            thread.setDaemon(true);
            return thread;
        }
    });
    private final Queue<Runnable> inbox = new ConcurrentLinkedQueue<Runnable>();
    String path = "";
    List<File> files = Collections.emptyList();
    boolean filesLoaded;
    List<Install> installs = Collections.emptyList();
    boolean installsLoaded;
    List<Plan> plans = Collections.emptyList();
    boolean plansLoaded;
    String error;
    boolean busy;

    HostData(MenuApi api) {
        this.api = api;
    }

    void tick() {
        Runnable next;
        while ((next = this.inbox.poll()) != null) {
            next.run();
        }
    }

    void clear() {
        this.path = "";
        this.files = Collections.emptyList();
        this.filesLoaded = false;
        this.installs = Collections.emptyList();
        this.installsLoaded = false;
        this.error = null;
    }

    void loadFiles(final String server, final String folder) {
        if (this.api == null || !ID.matcher(server).matches()) {
            return;
        }
        this.path = folder;
        this.filesLoaded = false;
        this.run(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = HostData.this.api.get("/hosting/servers/" + server + "/files?path=" + HostData.encode(folder));
                final List<File> list = reply != null && reply.success() ? HostData.files(reply.body()) : null;
                HostData.this.inbox.add(new Runnable(){

                    @Override
                    public void run() {
                        HostData.this.files = list == null ? Collections.emptyList() : list;
                        HostData.this.error = list == null ? MenuLang.text("host.error") : null;
                        HostData.this.filesLoaded = true;
                    }
                });
            }
        });
    }

    void loadInstalls(final String server) {
        if (this.api == null || !ID.matcher(server).matches()) {
            return;
        }
        this.installsLoaded = false;
        this.run(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = HostData.this.api.get("/hosting/servers/" + server + "/installs");
                final List<Install> list = reply != null && reply.success() ? HostData.installs(reply.body()) : null;
                HostData.this.inbox.add(new Runnable(){

                    @Override
                    public void run() {
                        HostData.this.installs = list == null ? Collections.emptyList() : list;
                        HostData.this.installsLoaded = true;
                    }
                });
            }
        });
    }

    void loadPlans() {
        if (this.api == null || this.plansLoaded) {
            return;
        }
        this.run(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = HostData.this.api.get("/hosting/plans?brand=millida");
                final List<Plan> list = reply != null && reply.success() ? HostData.plans(reply.body()) : null;
                HostData.this.inbox.add(new Runnable(){

                    @Override
                    public void run() {
                        HostData.this.plans = list == null ? Collections.emptyList() : list;
                        HostData.this.plansLoaded = list != null;
                    }
                });
            }
        });
    }

    void command(final String server, final String command, final MenuApp app) {
        if (this.api == null || !ID.matcher(server).matches() || command.trim().isEmpty()) {
            return;
        }
        this.run(new Runnable(){

            @Override
            public void run() {
                final HttpTransport.Reply reply = HostData.this.api.post("/hosting/servers/" + server + "/console/command", "{\"command\":\"" + Json.escape(command.trim()) + "\"}");
                HostData.this.inbox.add(new Runnable(){

                    @Override
                    public void run() {
                        if (reply == null || !reply.success()) {
                            app.toast(MenuLang.text("host.error"));
                        }
                    }
                });
            }
        });
    }

    void createFree(final String kind, final String plan, final MenuApp app, final Runnable done) {
        if (this.api == null || this.busy) {
            return;
        }
        this.busy = true;
        this.run(new Runnable(){

            @Override
            public void run() {
                final HttpTransport.Reply reply = HostData.this.api.post("/hosting/servers", "{\"playKind\":\"" + Json.escape(kind) + "\",\"planCode\":\"" + Json.escape(plan) + "\",\"brand\":\"millida\"}");
                HostData.this.inbox.add(new Runnable(){

                    @Override
                    public void run() {
                        HostData.this.busy = false;
                        if (reply != null && reply.success()) {
                            done.run();
                        } else {
                            app.toast(MenuLang.text("host.error"));
                        }
                    }
                });
            }
        });
    }

    void action(final String path, final String body, final MenuApp app, final Runnable after) {
        if (this.api == null) {
            return;
        }
        this.run(new Runnable(){

            @Override
            public void run() {
                final HttpTransport.Reply reply = HostData.this.api.post(path, body);
                HostData.this.inbox.add(new Runnable(){

                    @Override
                    public void run() {
                        boolean good = reply != null && reply.success();
                        app.toast(MenuLang.text(good ? "host.done" : "host.error"));
                        if (good && after != null) {
                            after.run();
                        }
                    }
                });
            }
        });
    }

    private void run(final Runnable task) {
        try {
            this.pool.execute(new Runnable(){

                @Override
                public void run() {
                    try {
                        task.run();
                    }
                    catch (RuntimeException broken) {
                        HostData.this.inbox.add(new Runnable(){

                            @Override
                            public void run() {
                                HostData.this.error = MenuLang.text("host.error");
                                HostData.this.filesLoaded = true;
                                HostData.this.installsLoaded = true;
                                HostData.this.busy = false;
                            }
                        });
                    }
                }
            });
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    static List<File> files(String body) {
        JsonValue root = Json.parse(body);
        JsonValue list = root.isArray() ? root : (root.get("entries").isArray() ? root.get("entries") : root.get("files"));
        ArrayList<File> out = new ArrayList<File>();
        for (JsonValue item : list.items()) {
            String name = item.get("name").asString("");
            if (name.isEmpty()) continue;
            out.add(new File(name, item.get("dir").asBoolean(false), (long)item.get("size").asDouble(0.0)));
        }
        Collections.sort(out, new Comparator<File>(){

            @Override
            public int compare(File a, File b) {
                return a.dir != b.dir ? (a.dir ? -1 : 1) : a.name.compareToIgnoreCase(b.name);
            }
        });
        return out;
    }

    static List<Install> installs(String body) {
        JsonValue root = Json.parse(body);
        JsonValue list = root.isArray() ? root : root.get("installs");
        ArrayList<Install> out = new ArrayList<Install>();
        for (JsonValue item : list.items()) {
            String name = item.get("title").asString(item.get("name").asString(item.get("slug").asString("")));
            if (name.isEmpty()) continue;
            out.add(new Install(name, item.get("kind").asString(item.get("type").asString("")), item.get("version").asString(item.get("versionNumber").asString(""))));
        }
        return out;
    }

    static List<Plan> plans(String body) {
        JsonValue root = Json.parse(body);
        JsonValue list = root.isArray() ? root : root.get("plans");
        ArrayList<Plan> out = new ArrayList<Plan>();
        for (JsonValue item : list.items()) {
            String code = item.get("code").asString("");
            if (code.isEmpty()) continue;
            Plan plan = new Plan(code, item.get("name").asString(code), item.get("line").asString(""), item.get("ramMb").asInt(0), item.get("maxPlayers").asInt(0), (long)item.get("priceKopecks").asDouble(0.0));
            plan.hidden = item.get("custom").asBoolean(false) || item.get("proxyOnly").asBoolean(false);
            out.add(plan);
        }
        return out;
    }

    static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        }
        catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    static final class File {
        final String name;
        final boolean dir;
        final long size;

        File(String name, boolean dir, long size) {
            this.name = name;
            this.dir = dir;
            this.size = size;
        }
    }

    static final class Install {
        final String name;
        final String kind;
        final String version;

        Install(String name, String kind, String version) {
            this.name = name;
            this.kind = kind;
            this.version = version;
        }
    }

    static final class Plan {
        final String code;
        final String name;
        final String line;
        final int ramMb;
        final int maxPlayers;
        final long priceKopecks;
        boolean hidden;

        Plan(String code, String name, String line, int ramMb, int maxPlayers, long priceKopecks) {
            this.code = code;
            this.name = name;
            this.line = line;
            this.ramMb = ramMb;
            this.maxPlayers = maxPlayers;
            this.priceKopecks = priceKopecks;
        }

        boolean free() {
            return "free".equals(this.line) || "free".equals(this.code) || this.priceKopecks <= 0L;
        }
    }
}

