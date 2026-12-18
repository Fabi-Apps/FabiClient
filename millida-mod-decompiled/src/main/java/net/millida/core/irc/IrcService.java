/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.irc;

import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import net.millida.core.http.HttpTransport;
import net.millida.core.i18n.Lang;
import net.millida.core.irc.IrcCodec;
import net.millida.core.irc.IrcCommand;
import net.millida.core.irc.IrcMessage;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.text.ServiceMessage;

public final class IrcService {
    public static final String MODULE_ID = "millida_chat";
    public static final String CHANNEL = "irc:global";
    public static final long POLL_MILLIS = 15000L;
    public static final long BLOCKS_MILLIS = 600000L;
    static final int SEEN_LIMIT = 512;
    private final Transport transport;
    private final Executor executor;
    private final Gate gate;
    private final Queue<Runnable> inbox = new ConcurrentLinkedQueue<Runnable>();
    private final Set<Long> seen = new LinkedHashSet<Long>();
    private volatile Sink sink;
    private volatile boolean toggleMode;
    private volatile String hook;
    private volatile boolean commandsOnly;
    private Set<String> blocked = Collections.emptySet();
    private long lastId;
    private long nextPoll;
    private long blocksAt = -4611686018427387904L;
    private boolean loading;
    private boolean wasActive;

    public IrcService(Transport transport, Executor executor, Gate gate) {
        this.transport = transport;
        this.executor = executor;
        this.gate = gate;
    }

    public void sink(Sink value) {
        this.sink = value;
    }

    public boolean toggleMode() {
        return this.toggleMode;
    }

    public void hooked(String path) {
        if (path != null && !path.isEmpty() && this.hook == null) {
            this.hook = path;
        }
    }

    public void hookedCommandsOnly(String path) {
        if (path != null && !path.isEmpty() && this.hook == null) {
            this.commandsOnly = true;
            this.hook = path;
        }
    }

    public boolean sendable() {
        return this.hook != null;
    }

    public String hook() {
        return this.hook;
    }

    public Set<String> channels() {
        return this.gate.active() && this.gate.signedIn() ? Collections.singleton(CHANNEL) : Collections.emptySet();
    }

    public boolean outgoing(String line) {
        if (this.hook == null) {
            return false;
        }
        boolean active = this.gate.active();
        IrcCommand command = IrcCommand.parse(line, this.toggleMode && active);
        if (!command.ours()) {
            return false;
        }
        if (command.kind == IrcCommand.Kind.CLIENT_HELP) {
            this.notice(this.commandsOnly ? Lang.tr("irc.help_commands") : Lang.tr("irc.help"), false);
            return true;
        }
        if (!active) {
            this.notice(Lang.tr("irc.disabled"), true);
            return true;
        }
        switch (command.kind) {
            case TOGGLE: {
                if (this.commandsOnly) {
                    this.notice(Lang.tr("irc.commands_only"), true);
                    return true;
                }
                this.toggleMode = !this.toggleMode;
                this.notice(this.toggleMode ? Lang.tr("irc.toggle_on") : Lang.tr("irc.toggle_off"), false);
                return true;
            }
            case HELP: {
                this.notice(this.commandsOnly ? Lang.tr("irc.usage", "/irc") : Lang.tr("irc.help"), false);
                return true;
            }
            case TOO_LONG: {
                this.notice(Lang.tr("irc.too_long", 256), true);
                return true;
            }
        }
        this.send(command.text);
        return true;
    }

    public void say(String line) {
        if (!this.gate.active()) {
            this.notice(Lang.tr("irc.disabled"), true);
            return;
        }
        IrcCommand command = IrcCommand.parse("$" + (line == null ? "" : line), false);
        if (command.kind == IrcCommand.Kind.TOO_LONG) {
            this.notice(Lang.tr("irc.too_long", 256), true);
        } else if (command.kind == IrcCommand.Kind.SEND) {
            this.send(command.text);
        }
    }

    public void published(JsonValue data) {
        IrcCodec.Event event = IrcCodec.publication(data);
        if (event != null && event.message != null) {
            this.show(event.message);
        }
    }

    public void caughtUp() {
        this.nextPoll = 0L;
    }

    public void tick(long now, boolean socketLive) {
        boolean due;
        boolean active;
        Runnable next;
        while ((next = this.inbox.poll()) != null) {
            next.run();
        }
        boolean bl = active = this.gate.active() && this.gate.signedIn();
        if (!active) {
            this.toggleMode = false;
            this.wasActive = false;
            return;
        }
        if (!this.wasActive) {
            this.wasActive = true;
            this.nextPoll = 0L;
        }
        if (this.loading) {
            return;
        }
        boolean blocks = now - this.blocksAt >= 600000L;
        boolean bl2 = due = this.nextPoll == 0L || !socketLive && now >= this.nextPoll;
        if (!blocks && !due) {
            return;
        }
        this.nextPoll = Math.max(1L, now + 15000L);
        if (blocks) {
            this.blocksAt = now;
        }
        this.load(blocks || this.lastId == 0L ? 0L : this.lastId);
    }

    private void load(final long after) {
        this.loading = true;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = IrcService.this.transport.get(after > 0L ? "/irc/messages?after=" + after : "/irc/messages");
                final IrcCodec.History history = reply.success() ? IrcCodec.history(reply.body()) : null;
                IrcService.this.inbox.add(new Runnable(){

                    @Override
                    public void run() {
                        IrcService.this.loading = false;
                        if (history != null) {
                            IrcService.this.absorb(history);
                        }
                    }
                });
            }
        });
    }

    void absorb(IrcCodec.History history) {
        if (history.blocked != null) {
            this.blocked = new HashSet<String>(history.blocked);
        }
        long before = this.lastId;
        for (IrcMessage message : history.messages) {
            if (before == 0L) {
                this.remember(message.id);
                continue;
            }
            if (message.id <= before) continue;
            this.show(message);
        }
    }

    private void send(final String text) {
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = IrcService.this.transport.post("/irc/messages", IrcCodec.sendBody(text));
                if (reply.success()) {
                    final IrcMessage mine = IrcCodec.message(Json.parse(reply.body()));
                    if (mine != null) {
                        IrcService.this.inbox.add(new Runnable(){

                            @Override
                            public void run() {
                                IrcService.this.show(mine);
                            }
                        });
                    }
                    return;
                }
                String reason = ServiceMessage.from(reply.body());
                if (reason == null) {
                    reason = reply.status() == 0 ? Lang.tr("irc.offline") : Lang.tr("irc.not_sent", reply.status());
                }
                final String shown = reason;
                IrcService.this.inbox.add(new Runnable(){

                    @Override
                    public void run() {
                        IrcService.this.notice(shown, true);
                    }
                });
            }
        });
    }

    void show(IrcMessage message) {
        if (!this.remember(message.id) || this.blocked.contains(message.userId)) {
            return;
        }
        Sink current = this.sink;
        if (current != null && this.gate.active()) {
            current.message(message);
        }
    }

    private boolean remember(long id) {
        if (id > this.lastId) {
            this.lastId = id;
        }
        if (!this.seen.add(id)) {
            return false;
        }
        if (this.seen.size() > 512) {
            Iterator<Long> oldest = this.seen.iterator();
            oldest.next();
            oldest.remove();
        }
        return true;
    }

    private void notice(String text, boolean error) {
        Sink current = this.sink;
        if (current != null) {
            current.notice(text, error);
        }
    }

    public static interface Transport {
        public HttpTransport.Reply get(String var1);

        public HttpTransport.Reply post(String var1, String var2);
    }

    public static interface Gate {
        public boolean active();

        public boolean signedIn();
    }

    public static interface Sink {
        public void message(IrcMessage var1);

        public void notice(String var1, boolean var2);
    }
}

