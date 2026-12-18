/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hosting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.regex.Pattern;
import net.millida.core.hosting.Hosting;
import net.millida.core.hosting.HostingCodec;
import net.millida.core.hosting.HostingConsole;
import net.millida.core.hosting.HostingStatus;
import net.millida.core.http.HttpTransport;
import net.millida.core.i18n.Lang;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.text.ServiceMessage;

public final class HostingPanel {
    public static final long LIST_POLL_MILLIS = 30000L;
    public static final long LIVE_POLL_MILLIS = 5000L;
    public static final long MOVING_POLL_MILLIS = 2500L;
    public static final int FULL_EVERY = 3;
    public static final long CONSOLE_POLL_MILLIS = 4000L;
    public static final long BACKUP_POLL_MILLIS = 30000L;
    public static final long BACKUP_PENDING_POLL_MILLIS = 5000L;
    public static final long NOTICE_MILLIS = 6000L;
    public static final long JOIN_WAIT_MILLIS = 240000L;
    static final String ROOT = "/hosting/servers/";
    static final String MINE = "/hosting/servers/me";
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private static final Pattern MILLIDA_NICK = Pattern.compile("[A-Za-z0-9_]{3,32}");
    private final Transport transport;
    private final Executor executor;
    private final SignedIn signedIn;
    private final Queue<Runnable> inbox = new ConcurrentLinkedQueue<Runnable>();
    private final HostingConsole console = new HostingConsole();
    private final Set<String> busy = new HashSet<String>();
    private boolean visible;
    private List<Hosting.Server> servers = Collections.emptyList();
    private boolean listLoaded;
    private boolean listLoading;
    private String listError;
    private long nextList;
    private String selected;
    private Hosting.Server card;
    private Hosting.Stats stats;
    private List<Hosting.Player> players = Collections.emptyList();
    private boolean liveLoading;
    private String liveError;
    private long nextLive;
    private int liveRound;
    private int liveSeq;
    private boolean consoleOpen;
    private boolean consoleLoading;
    private boolean consoleLoaded;
    private long nextConsole;
    private boolean backupsOpen;
    private boolean backupsLoading;
    private boolean backupsLoaded;
    private String backupsError;
    private List<Hosting.Backup> backups = Collections.emptyList();
    private long nextBackups;
    private String waitJoin;
    private long waitJoinUntil;
    private Hosting.Server joinReady;
    private String notice;
    private boolean noticeGood;
    private long noticeUntil;
    private long version;
    private long clock;

    public HostingPanel(final Transport transport, Executor executor, SignedIn signedIn) {
        this.transport = new Transport(){

            @Override
            public HttpTransport.Reply get(String path) {
                HttpTransport.Reply reply = transport.get(path);
                return reply != null ? reply : HttpTransport.Reply.of(0, null);
            }

            @Override
            public HttpTransport.Reply post(String path, String body) {
                HttpTransport.Reply reply = transport.post(path, body);
                return reply != null ? reply : HttpTransport.Reply.of(0, null);
            }
        };
        this.executor = executor;
        this.signedIn = signedIn;
    }

    public void open() {
        if (this.visible) {
            return;
        }
        this.visible = true;
        this.nextList = 0L;
        this.nextLive = 0L;
        this.changed();
    }

    public void close() {
        this.visible = false;
        this.consoleOpen = false;
        this.backupsOpen = false;
        this.waitJoin = null;
        this.joinReady = null;
    }

    public boolean signedIn() {
        return this.signedIn.signedIn();
    }

    public List<Hosting.Server> servers() {
        return this.servers;
    }

    public boolean listLoaded() {
        return this.listLoaded;
    }

    public String listError() {
        return this.listError;
    }

    public String selected() {
        return this.selected;
    }

    public Hosting.Server card() {
        return this.card;
    }

    public Hosting.Stats stats() {
        return this.stats;
    }

    public List<Hosting.Player> players() {
        return this.players;
    }

    public String liveError() {
        return this.liveError;
    }

    public List<String> consoleLines() {
        return this.console.lines();
    }

    public boolean consoleLoaded() {
        return this.consoleLoaded;
    }

    public List<Hosting.Backup> backups() {
        return this.backups;
    }

    public boolean backupsLoaded() {
        return this.backupsLoaded;
    }

    public String backupsError() {
        return this.backupsError;
    }

    public boolean busy(String key) {
        return this.busy.contains(key);
    }

    public Hosting.Server takeJoin() {
        Hosting.Server ready = this.joinReady;
        this.joinReady = null;
        return ready;
    }

    public boolean waitingToJoin(String id) {
        return id != null && id.equals(this.waitJoin);
    }

    public String notice(long now) {
        return this.notice != null && now < this.noticeUntil ? this.notice : null;
    }

    public boolean noticeGood() {
        return this.noticeGood;
    }

    public long version() {
        return this.version;
    }

    public void say(String text, boolean good, long now) {
        this.notice = text;
        this.noticeGood = good;
        this.noticeUntil = now + 6000L;
        this.changed();
    }

    public void select(String id) {
        if (id == null || !ID.matcher(id).matches()) {
            return;
        }
        if (!id.equals(this.selected)) {
            this.selected = id;
            this.card = this.find(id);
            this.stats = null;
            this.players = Collections.emptyList();
            this.liveError = null;
            this.liveRound = 0;
            ++this.liveSeq;
            this.console.clear();
            this.consoleLoaded = false;
            this.backups = Collections.emptyList();
            this.backupsLoaded = false;
            this.backupsError = null;
        }
        this.nextLive = 0L;
        this.nextConsole = 0L;
        this.nextBackups = 0L;
        this.changed();
    }

    public void back() {
        this.selected = null;
        this.card = null;
        this.consoleOpen = false;
        this.backupsOpen = false;
        ++this.liveSeq;
        this.nextList = 0L;
        this.changed();
    }

    public void consoleOpen(boolean open) {
        this.consoleOpen = open;
        if (open) {
            this.nextConsole = 0L;
        }
    }

    public void backupsOpen(boolean open) {
        this.backupsOpen = open;
        if (open) {
            this.nextBackups = 0L;
        }
    }

    public void refresh() {
        this.nextList = 0L;
        this.nextLive = 0L;
        this.nextConsole = 0L;
        this.nextBackups = 0L;
        this.liveRound = 0;
    }

    public boolean listLoading() {
        return this.listLoading;
    }

    public boolean liveLoading() {
        return this.liveLoading;
    }

    public void retry() {
        this.listError = null;
        this.liveError = null;
        this.refresh();
        this.changed();
    }

    public void tick(long now) {
        Runnable next;
        this.clock = now;
        while ((next = this.inbox.poll()) != null) {
            next.run();
        }
        if (!this.signedIn.signedIn()) {
            if (this.listLoaded || !this.servers.isEmpty()) {
                this.servers = Collections.emptyList();
                this.listLoaded = false;
                this.selected = null;
                this.card = null;
                this.changed();
            }
            return;
        }
        if (!this.visible) {
            return;
        }
        if (this.waitJoin != null && now > this.waitJoinUntil) {
            this.waitJoin = null;
            this.say(Lang.tr("hosting.join.timeout"), false, now);
        }
        if (!(this.listLoading || this.listLoaded && this.selected != null || now < this.nextList)) {
            this.loadList(now);
        }
        if (this.selected != null && !this.liveLoading && now >= this.nextLive) {
            this.loadLive(now);
        }
        Hosting.Server open = this.card;
        if (this.consoleOpen && open != null && open.can("console") && !this.consoleLoading && now >= this.nextConsole) {
            this.loadConsole(now);
        }
        if (this.backupsOpen && open != null && open.can("backups") && open.backupsAllowed && !this.backupsLoading && now >= this.nextBackups) {
            this.loadBackups(now);
        }
    }

    private void loadList(long now) {
        this.listLoading = true;
        this.nextList = now + 30000L;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                final HttpTransport.Reply reply = HostingPanel.this.transport.get(HostingPanel.MINE);
                HostingPanel.this.later(new Runnable(){

                    @Override
                    public void run() {
                        HostingPanel.this.listLoading = false;
                        String error = HostingPanel.failure(reply, Lang.tr("hosting.error.list"));
                        if (error != null) {
                            HostingPanel.this.listError = error;
                        } else {
                            Hosting.Server fresh;
                            HostingPanel.this.servers = Collections.unmodifiableList(HostingCodec.servers(reply.body()));
                            HostingPanel.this.listLoaded = true;
                            HostingPanel.this.listError = null;
                            if (HostingPanel.this.selected != null && HostingPanel.this.card != null && (fresh = HostingPanel.this.find(HostingPanel.this.selected)) != null) {
                                HostingPanel.this.card = fresh.withMembers(((HostingPanel)HostingPanel.this).card.members);
                            }
                        }
                        HostingPanel.this.changed();
                    }
                });
            }
        });
    }

    private void loadLive(long now) {
        final String id = this.selected;
        final int seq = this.liveSeq;
        Hosting.Server known = this.card;
        final boolean full = this.liveRound % 3 == 0 || known == null || HostingStatus.moving(known.status) || id.equals(this.waitJoin);
        ++this.liveRound;
        this.liveLoading = true;
        this.nextLive = now + (known != null && HostingStatus.moving(known.status) || id.equals(this.waitJoin) ? 2500L : 5000L);
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                final HttpTransport.Reply reply = HostingPanel.this.transport.get(HostingPanel.ROOT + id + "/live" + (full ? "" : "?light=1"));
                HostingPanel.this.later(new Runnable(){

                    @Override
                    public void run() {
                        HostingPanel.this.liveLoading = false;
                        if (seq != HostingPanel.this.liveSeq) {
                            return;
                        }
                        String error = HostingPanel.failure(reply, Lang.tr("hosting.error.server"));
                        if (error != null) {
                            HostingPanel.this.liveError = error;
                            HostingPanel.this.changed();
                            return;
                        }
                        HostingPanel.this.liveError = null;
                        Hosting.Live live = HostingCodec.live(reply.body());
                        if (live.server != null) {
                            HostingPanel.this.put(live.server);
                        }
                        if (live.stats != null) {
                            HostingPanel.this.stats = live.stats;
                        }
                        if (live.players != null) {
                            HostingPanel.this.players = Collections.unmodifiableList(live.players);
                        }
                        HostingPanel.this.checkJoin(HostingPanel.this.clock);
                        HostingPanel.this.changed();
                    }
                });
            }
        });
    }

    private void loadConsole(long now) {
        final String id = this.selected;
        final int seq = this.liveSeq;
        this.consoleLoading = true;
        this.nextConsole = now + 4000L;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                final HttpTransport.Reply reply = HostingPanel.this.transport.get(HostingPanel.ROOT + id + "/crash");
                HostingPanel.this.later(new Runnable(){

                    @Override
                    public void run() {
                        HostingPanel.this.consoleLoading = false;
                        if (seq != HostingPanel.this.liveSeq || !reply.success()) {
                            return;
                        }
                        HostingPanel.this.consoleLoaded = true;
                        if (HostingPanel.this.console.take(HostingCodec.logLines(reply.body())) > 0) {
                            HostingPanel.this.changed();
                        }
                    }
                });
            }
        });
    }

    private void loadBackups(long now) {
        final String id = this.selected;
        final int seq = this.liveSeq;
        this.backupsLoading = true;
        this.nextBackups = now + 30000L;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                final HttpTransport.Reply reply = HostingPanel.this.transport.get(HostingPanel.ROOT + id + "/backups");
                HostingPanel.this.later(new Runnable(){

                    @Override
                    public void run() {
                        HostingPanel.this.backupsLoading = false;
                        if (seq != HostingPanel.this.liveSeq) {
                            return;
                        }
                        String error = HostingPanel.failure(reply, Lang.tr("hosting.error.backups"));
                        if (error != null) {
                            HostingPanel.this.backupsError = error;
                        } else {
                            HostingPanel.this.backups = HostingCodec.backups(reply.body());
                            HostingPanel.this.backupsLoaded = true;
                            HostingPanel.this.backupsError = null;
                            for (Hosting.Backup backup : HostingPanel.this.backups) {
                                if (!backup.pending()) continue;
                                HostingPanel.this.nextBackups = HostingPanel.this.clock + 5000L;
                                break;
                            }
                        }
                        HostingPanel.this.changed();
                    }
                });
            }
        });
    }

    public void power(final String id, final String action, final Done done) {
        if (!ID.matcher(id == null ? "" : id).matches() || !"start".equals(action) && !"stop".equals(action) && !"restart".equals(action)) {
            done.done(Lang.tr("hosting.error.action"));
            return;
        }
        final String key = "power:" + id;
        if (!this.busy.add(key)) {
            return;
        }
        this.changed();
        this.post(ROOT + id + "/" + action, "{}", new Answer(){

            @Override
            public void answer(HttpTransport.Reply reply) {
                HostingPanel.this.busy.remove(key);
                String error = HostingPanel.failure(reply, Lang.tr("hosting.error.action"));
                if (error == null) {
                    Hosting.Server server;
                    JsonValue body = Json.parse(reply.body());
                    Hosting.Server server2 = server = body.isObject() ? HostingCodec.server(body) : null;
                    if (server != null) {
                        HostingPanel.this.put(server);
                    }
                    if ("stop".equals(action) && id.equals(HostingPanel.this.waitJoin)) {
                        HostingPanel.this.waitJoin = null;
                    }
                    HostingPanel.this.say(Lang.tr("hosting.done." + action), true, HostingPanel.this.clock);
                } else {
                    if ("start".equals(action) && id.equals(HostingPanel.this.waitJoin)) {
                        HostingPanel.this.waitJoin = null;
                    }
                    HostingPanel.this.say(error, false, HostingPanel.this.clock);
                }
                HostingPanel.this.nextLive = 0L;
                HostingPanel.this.liveRound = 0;
                HostingPanel.this.changed();
                done.done(error);
            }
        });
    }

    public void join(String id, long now) {
        Hosting.Server server;
        Hosting.Server server2 = server = id != null && id.equals(this.selected) && this.card != null ? this.card : this.find(id);
        if (server == null) {
            return;
        }
        if (HostingStatus.joinable(server)) {
            this.joinReady = server;
            this.changed();
            return;
        }
        if (HostingStatus.blocked(server.status)) {
            this.say(Lang.tr("hosting.join.blocked"), false, now);
            return;
        }
        this.waitJoin = server.id;
        this.waitJoinUntil = now + 240000L;
        if (HostingStatus.canStart(server.status) && server.can("control")) {
            this.power(server.id, "start", new Done(){

                @Override
                public void done(String error) {
                }
            });
        }
        this.nextLive = 0L;
        this.changed();
    }

    private void checkJoin(long now) {
        Hosting.Server open = this.card;
        if (this.waitJoin != null && open != null && this.waitJoin.equals(open.id) && "RUNNING".equals(open.status)) {
            this.waitJoin = null;
            this.joinReady = open;
        } else if (this.waitJoin != null && open != null && this.waitJoin.equals(open.id) && "CRASHED".equals(open.status)) {
            this.waitJoin = null;
            this.say(Lang.tr("hosting.join.crashed"), false, now);
        }
    }

    public void call(final String userId, final String millidaNick, final Messenger messenger, final Done done) {
        final Hosting.Server server = this.card;
        if (server == null || millidaNick == null || !MILLIDA_NICK.matcher(millidaNick).matches()) {
            done.done(Lang.tr("hosting.error.nick"));
            return;
        }
        final String key = "call:" + millidaNick.toLowerCase(Locale.ROOT);
        if (!this.busy.add(key)) {
            return;
        }
        this.changed();
        this.post(ROOT + server.id + "/players/invite-account", "{\"nickname\":\"" + millidaNick + "\"}", new Answer(){

            @Override
            public void answer(HttpTransport.Reply reply) {
                String error = HostingPanel.failure(reply, Lang.tr("hosting.error.call"));
                if (error != null || messenger == null || userId == null) {
                    HostingPanel.this.busy.remove(key);
                    HostingPanel.this.say(error != null ? error : Lang.tr("hosting.call.done", millidaNick), error == null, HostingPanel.this.clock);
                    HostingPanel.this.changed();
                    done.done(error);
                    return;
                }
                messenger.invite(userId, server.address, server.name, server.version, new Done(){

                    @Override
                    public void done(String sent) {
                        HostingPanel.this.busy.remove(key);
                        HostingPanel.this.say(sent == null ? Lang.tr("hosting.call.done", millidaNick) : Lang.tr("hosting.call.no_message", millidaNick), true, HostingPanel.this.clock);
                        HostingPanel.this.nextLive = 0L;
                        HostingPanel.this.liveRound = 0;
                        HostingPanel.this.changed();
                        done.done(null);
                    }
                });
            }
        });
    }

    private void post(final String path, final String body, final Answer answer) {
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                final HttpTransport.Reply reply = HostingPanel.this.transport.post(path, body);
                HostingPanel.this.later(new Runnable(){

                    @Override
                    public void run() {
                        answer.answer(reply);
                    }
                });
            }
        });
    }

    private Hosting.Server find(String id) {
        if (id == null) {
            return null;
        }
        for (Hosting.Server server : this.servers) {
            if (!server.id.equals(id)) continue;
            return server;
        }
        return null;
    }

    private void put(Hosting.Server server) {
        Hosting.Server stored = server;
        if (server.members.isEmpty() && this.card != null && this.card.id.equals(server.id)) {
            stored = server.withMembers(this.card.members);
        }
        ArrayList<Hosting.Server> list = new ArrayList<Hosting.Server>(this.servers);
        boolean replaced = false;
        for (int i = 0; i < list.size(); ++i) {
            if (!((Hosting.Server)list.get((int)i)).id.equals(server.id)) continue;
            list.set(i, stored);
            replaced = true;
        }
        if (!replaced) {
            list.add(stored);
        }
        this.servers = Collections.unmodifiableList(list);
        if (server.id.equals(this.selected)) {
            this.card = stored;
        }
    }

    private void later(Runnable task) {
        this.inbox.add(task);
    }

    private void changed() {
        ++this.version;
    }

    static String failure(HttpTransport.Reply reply, String fallback) {
        if (reply.success()) {
            return null;
        }
        if (reply.status() == 0) {
            return Lang.tr("net.offline", fallback.toLowerCase(Locale.ROOT));
        }
        if (reply.status() == 401) {
            return Lang.tr("hosting.error.login");
        }
        String said = ServiceMessage.from(reply.body());
        if (reply.status() == 403 && said != null && said.toLowerCase(Locale.ROOT).contains("\u0442\u043e\u043a\u0435\u043d \u043c\u043e\u0434\u0430")) {
            return Lang.tr("hosting.error.mod_token");
        }
        return said != null ? said : fallback + " (" + reply.status() + ")";
    }

    public static interface Transport {
        public HttpTransport.Reply get(String var1);

        public HttpTransport.Reply post(String var1, String var2);
    }

    public static interface SignedIn {
        public boolean signedIn();
    }

    public static interface Done {
        public void done(String var1);
    }

    private static interface Answer {
        public void answer(HttpTransport.Reply var1);
    }

    public static interface Messenger {
        public void invite(String var1, String var2, String var3, String var4, Done var5);
    }
}

