/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadLocalRandom;
import net.millida.core.identity.SessionProof;
import net.millida.core.voice.VoiceGroup;
import net.millida.core.voice.VoiceLog;
import net.millida.core.voice.VoiceParty;
import net.millida.core.voice.VoiceSettings;
import net.millida.core.voice.VoiceState;
import net.millida.core.voice.VoiceWorld;
import net.millida.core.voice.net.VoiceLink;
import net.millida.core.voice.session.SvcGroups;
import net.millida.core.voice.session.SvcHandshake;
import net.millida.core.voice.session.TicketResult;
import net.millida.core.voice.session.TicketSource;
import net.millida.core.voice.session.VoiceSession;
import net.millida.core.voice.wire.VoicePacket;
import net.millida.core.voice.wire.VoiceProtocol;

public final class VoiceController {
    static final Jitter RANDOM_JITTER = new Jitter(){

        @Override
        public double factor() {
            return 0.8 + ThreadLocalRandom.current().nextDouble() * 2.0 * 0.2;
        }
    };
    public static final String REASON_DISABLED = "disabled";
    public static final String REASON_LOCAL = "local";
    public static final String REASON_NOT_JOINED = "not_joined";
    public static final String REASON_NO_TOKEN = "no_token";
    public static final String REASON_TICKET = "ticket";
    static final long CHANNEL_WAIT_MILLIS = 2000L;
    static final long SECRET_WAIT_MILLIS = 3000L;
    static final long GUESS_MILLIS = 3000L;
    static final long NOTICE_WINDOW_MILLIS = 15000L;
    static final long POSITION_HEARTBEAT_MILLIS = 1000L;
    static final double POSITION_STEP_BLOCKS = 0.5;
    static final long POSITION_MIN_GAP_MILLIS = 200L;
    static final double MAX_RELAY_COORDINATE = 1.0E8;
    static final long RENEW_BEFORE_MILLIS = 600000L;
    static final long MIN_RENEW_GAP_MILLIS = 60000L;
    static final double JITTER = 0.2;
    static final long RETRY_BASE_MILLIS = 2000L;
    static final long RETRY_MAX_MILLIS = 30000L;
    static final int MAX_RETRIES = 6;
    static final long TICKET_RETRY_BASE_MILLIS = 30000L;
    static final long TICKET_RETRY_MAX_MILLIS = 300000L;
    static final long TICKET_RATE_LIMIT_MILLIS = 60000L;
    static final long TICKET_SERVICE_BUSY_MILLIS = 60000L;
    static final long TICKET_FORBIDDEN_RETRY_MILLIS = 600000L;
    static final long LINK_SLOW_RETRY_MILLIS = 300000L;
    static final long NO_RETRY = -1L;
    private final VoiceSettings settings;
    private final VoiceWorldSource worlds;
    private final String gameVersion;
    private final TokenCheck token;
    private final String party = VoiceParty.fromEnvironment();
    private String beganRoom;
    private final TicketSource tickets;
    private final SessionProof proofs;
    private final Executor background;
    private final VoiceLink.Factory links;
    private final Sink sink;
    private final Clock clock;
    private final Jitter jitter;
    private final ConcurrentLinkedQueue<Runnable> events = new ConcurrentLinkedQueue();
    private Phase phase = Phase.IDLE;
    private String reason = "not_joined";
    private volatile boolean joined;
    private volatile int generation;
    private long joinedAt;
    private long handshakeAt;
    private boolean handshakeStarted;
    private long deadline;
    private long nextGuess;
    private boolean noticeSeen;
    private boolean versionCorrected;
    private final List<Integer> requested = new ArrayList<Integer>();
    private VoiceSession session;
    private VoiceLink link;
    private int retries;
    private int ticketFailures;
    private long ticketRetryAt;
    private boolean ticketRejected;
    private String ticketMessage;
    private long retryAt;
    private long linkRetryAt;
    private boolean renewing;
    private long lastTicketFetch;
    private int localPort;
    private long nextPosition;
    private long lastPositionAt;
    private String lastDimension;
    private double[] lastPosition;
    private int lastFlags;

    public VoiceController(VoiceSettings settings, VoiceWorldSource worlds, String gameVersion, TokenCheck token, TicketSource tickets, SessionProof proofs, Executor background, VoiceLink.Factory links, Sink sink, Clock clock) {
        this(settings, worlds, gameVersion, token, tickets, proofs, background, links, sink, clock, RANDOM_JITTER);
    }

    VoiceController(VoiceSettings settings, VoiceWorldSource worlds, String gameVersion, TokenCheck token, TicketSource tickets, SessionProof proofs, Executor background, VoiceLink.Factory links, Sink sink, Clock clock, Jitter jitter) {
        this.settings = settings;
        this.worlds = worlds;
        this.gameVersion = gameVersion;
        this.token = token;
        this.tickets = tickets;
        this.proofs = proofs;
        this.background = background;
        this.links = links;
        this.sink = sink;
        this.clock = clock;
        this.jitter = jitter;
    }

    public VoiceState state() {
        switch (this.phase.ordinal()) {
            case 0: {
                return VoiceState.DISABLED;
            }
            case 5: {
                return this.session != null && this.session.mode == VoiceSession.Mode.MILLIDA ? VoiceState.MILLIDA : VoiceState.SVC;
            }
            case 7: {
                return VoiceState.FAILED;
            }
        }
        return VoiceState.CONNECTING;
    }

    public String reason() {
        Phase current = this.phase;
        return current == Phase.IDLE || current == Phase.FAILED ? this.reason : "";
    }

    public String reasonText() {
        return REASON_TICKET.equals(this.reason()) ? this.ticketMessage : null;
    }

    static long ticketRetryDelay(int status, int failures) {
        switch (status) {
            case 400: 
            case 401: {
                return -1L;
            }
            case 403: {
                return 600000L;
            }
            case 429: {
                return 60000L;
            }
            case 503: {
                return 60000L;
            }
        }
        int shift = Math.min(Math.max(failures, 0), 16);
        return Math.min(300000L, 30000L << shift);
    }

    public VoiceSession session() {
        return this.phase == Phase.CONNECTED ? this.session : null;
    }

    public List<Integer> requestedVersions() {
        return Collections.unmodifiableList(new ArrayList<Integer>(this.requested));
    }

    public void join() {
        this.joined = true;
        this.begin(this.clock.millis());
    }

    public void leave() {
        this.joined = false;
        this.shutdown(REASON_NOT_JOINED);
    }

    private void shutdown(String why) {
        ++this.generation;
        this.closeLink();
        this.requested.clear();
        this.session = null;
        this.renewing = false;
        this.localPort = 0;
        this.linkRetryAt = 0L;
        this.lastDimension = null;
        this.lastPosition = null;
        this.phase = Phase.IDLE;
        this.reason = why;
    }

    private void begin(long now) {
        this.shutdown(REASON_NOT_JOINED);
        if (!this.settings.enabled()) {
            this.reason = REASON_DISABLED;
            return;
        }
        VoiceWorld world = this.worlds.world();
        if (world == null || world.serverAddress() == null || world.serverAddress().trim().isEmpty()) {
            this.reason = world == null ? REASON_NOT_JOINED : REASON_LOCAL;
            return;
        }
        this.joinedAt = now;
        this.handshakeStarted = false;
        this.noticeSeen = false;
        this.versionCorrected = false;
        this.lastTicketFetch = -4611686018427387904L;
        this.retries = 0;
        this.ticketFailures = 0;
        this.ticketRetryAt = 0L;
        this.ticketRejected = false;
        this.ticketMessage = null;
        this.phase = Phase.AWAIT_CHANNEL;
        this.beganRoom = this.partyRoom();
        if (this.beganRoom != null) {
            this.millida(world);
        }
    }

    private static boolean sameRoom(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    private String partyRoom() {
        return VoiceParty.room(this.settings, this.party);
    }

    private void rehandshake(long now) {
        this.session = null;
        this.requested.clear();
        this.localPort = 0;
        this.joinedAt = now;
        this.handshakeStarted = false;
        this.noticeSeen = false;
        this.versionCorrected = false;
        this.phase = Phase.AWAIT_CHANNEL;
    }

    public void tick() {
        Runnable event;
        long now = this.clock.millis();
        while ((event = this.events.poll()) != null) {
            event.run();
        }
        if (!this.joined) {
            return;
        }
        if (!this.settings.enabled()) {
            if (this.phase != Phase.IDLE || !REASON_DISABLED.equals(this.reason)) {
                this.shutdown(REASON_DISABLED);
            }
            return;
        }
        if (this.phase == Phase.IDLE && (REASON_DISABLED.equals(this.reason) || REASON_NOT_JOINED.equals(this.reason))) {
            this.begin(now);
        } else if (this.phase != Phase.IDLE && !VoiceController.sameRoom(this.beganRoom, this.partyRoom())) {
            this.begin(now);
        }
        VoiceWorld world = this.worlds.world();
        if (world == null) {
            return;
        }
        switch (this.phase.ordinal()) {
            case 1: {
                if (world.canSend(SvcHandshake.requestSecretChannel(this.gameVersion))) {
                    this.handshakeAt = now;
                    this.handshakeStarted = true;
                    this.request(world, SvcHandshake.compatibilityVersions(this.gameVersion, VoiceController.installedSimpleVoiceChat(world)).get(0));
                    this.phase = Phase.AWAIT_SECRET;
                    this.deadline = now + 3000L;
                    this.nextGuess = now + 3000L;
                    break;
                }
                if (now - this.joinedAt < 2000L) break;
                this.millida(world);
                break;
            }
            case 2: {
                if (!this.noticeSeen && now >= this.nextGuess && this.guess(world)) {
                    this.nextGuess = now + 3000L;
                    this.deadline = Math.max(this.deadline, now + 3000L);
                    break;
                }
                if (now < this.deadline) break;
                this.millida(world);
                break;
            }
            case 6: {
                if (now < this.retryAt) break;
                if (this.session != null && this.session.mode == VoiceSession.Mode.SVC && this.retries > 1) {
                    this.rehandshake(now);
                    break;
                }
                if (this.session == null || this.session.mode == VoiceSession.Mode.MILLIDA && this.session.expiresAtMillis - 600000L <= now) {
                    this.millida(world);
                    break;
                }
                this.open(this.session, this.session.mode == VoiceSession.Mode.SVC ? this.localPort : 0);
                break;
            }
            case 5: {
                if (this.session.mode != VoiceSession.Mode.MILLIDA) break;
                this.tickMillida(world, now);
                break;
            }
            case 7: {
                if (REASON_TICKET.equals(this.reason) && this.ticketRetryAt > 0L && now >= this.ticketRetryAt) {
                    this.ticketRetryAt = 0L;
                    this.millida(world);
                    break;
                }
                if (this.linkRetryAt <= 0L || now < this.linkRetryAt) break;
                this.linkRetryAt = 0L;
                this.retries = 0;
                if (this.session != null && this.session.mode == VoiceSession.Mode.SVC) {
                    this.rehandshake(now);
                    break;
                }
                this.millida(world);
                break;
            }
        }
    }

    private void tickMillida(VoiceWorld world, long now) {
        if ((now >= this.nextPosition || this.hearingChanged(world) || now - this.lastPositionAt >= 200L && this.moved(world)) && this.sendPosition(world)) {
            this.nextPosition = now + 1000L;
            this.lastPositionAt = now;
        }
        if (!this.renewing && !this.ticketRejected && now >= this.ticketRetryAt && this.session.expiresAtMillis - 600000L <= now && now - this.lastTicketFetch >= 60000L) {
            this.renewing = true;
            this.fetchTicket(world, true);
        }
    }

    private boolean hearingChanged(VoiceWorld world) {
        String dimension = VoiceController.relayDimension(world.dimension());
        return this.lastPosition == null || dimension != null && !dimension.equals(this.lastDimension) || this.flags() != this.lastFlags;
    }

    private boolean moved(VoiceWorld world) {
        double dz;
        double dy;
        double[] last = this.lastPosition;
        if (last == null) {
            return true;
        }
        double dx = world.x() - last[0];
        return dx * dx + (dy = world.y() - last[1]) * dy + (dz = world.z() - last[2]) * dz > 0.25;
    }

    private int flags() {
        return this.sink.voiceDisabled() ? 1 : 0;
    }

    static String relayDimension(String dimension) {
        if (dimension == null || dimension.trim().isEmpty()) {
            return null;
        }
        if (dimension.length() <= 256) {
            return dimension;
        }
        String digest = Integer.toHexString(dimension.hashCode()) + Integer.toHexString(dimension.length());
        return dimension.substring(0, 256 - digest.length() - 1) + "#" + digest;
    }

    static boolean relayCoordinate(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value) && Math.abs(value) <= 1.0E8;
    }

    private boolean sendPosition(VoiceWorld world) {
        VoiceLink current = this.link;
        String dimension = VoiceController.relayDimension(world.dimension());
        if (current == null || dimension == null) {
            return false;
        }
        double x = world.x();
        double y = world.y();
        double z = world.z();
        if (!(VoiceController.relayCoordinate(x) && VoiceController.relayCoordinate(y) && VoiceController.relayCoordinate(z))) {
            return false;
        }
        int flags = this.flags();
        if (!current.send(new VoicePacket.Position(dimension, x, y, z, flags))) {
            return false;
        }
        this.lastDimension = dimension;
        this.lastPosition = new double[]{x, y, z};
        this.lastFlags = flags;
        return true;
    }

    public void voiceDisabledChanged() {
        VoiceWorld world = this.worlds.world();
        if (world == null || this.phase != Phase.CONNECTED) {
            return;
        }
        if (this.session.mode == VoiceSession.Mode.MILLIDA) {
            this.sendPosition(world);
        } else {
            this.sendSvcState(world);
        }
    }

    private void sendSvcState(VoiceWorld world) {
        String channel = SvcHandshake.updateStateChannel(this.gameVersion);
        if (world.canSend(channel)) {
            world.sendPluginMessage(channel, SvcHandshake.updateState(this.sink.voiceDisabled()));
        }
    }

    private void request(VoiceWorld world, int version) {
        this.requested.add(version);
        world.sendPluginMessage(SvcHandshake.requestSecretChannel(this.gameVersion), SvcHandshake.requestSecret(version));
    }

    private boolean guess(VoiceWorld world) {
        for (int version : SvcHandshake.compatibilityVersions(this.gameVersion, VoiceController.installedSimpleVoiceChat(world))) {
            if (this.requested.contains(version)) continue;
            this.request(world, version);
            return true;
        }
        return false;
    }

    private static int installedSimpleVoiceChat(VoiceWorld world) {
        try {
            return world.simpleVoiceChatVersion();
        }
        catch (RuntimeException unknown) {
            return 0;
        }
    }

    public void pluginMessage(String channel, byte[] data) {
        SvcGroups.Joined joined;
        if (channel == null || data == null || !this.joined) {
            return;
        }
        String ns = SvcHandshake.namespace(this.gameVersion);
        if (channel.equals(ns + ":secret")) {
            this.secret(data);
        } else if (channel.equals(ns + ":states") || channel.equals(ns + ":player_states")) {
            List<SvcHandshake.PlayerState> states = SvcHandshake.decodeStates(data);
            if (states != null) {
                this.sink.svcStates(states, true);
            }
        } else if (channel.equals(ns + ":state") || channel.equals(ns + ":player_state")) {
            SvcHandshake.PlayerState state = SvcHandshake.decodeState(data);
            if (state != null) {
                this.sink.svcStates(Collections.singletonList(state), false);
            }
        } else if (channel.equals(ns + ":remove_state")) {
            UUID removed = SvcHandshake.decodeRemovedState(data);
            if (removed != null) {
                this.sink.svcStateRemoved(removed);
            }
        } else if (channel.equals(ns + ":" + "add_group")) {
            VoiceGroup group = SvcGroups.decodeGroup(data, this.groupLayouts());
            if (group != null) {
                this.sink.groupAdded(group);
            }
        } else if (channel.equals(ns + ":" + "remove_group")) {
            UUID removed = SvcGroups.decodeRemoved(data);
            if (removed != null) {
                this.sink.groupRemoved(removed);
            }
        } else if (channel.equals(ns + ":" + "joined_group") && (joined = SvcGroups.decodeJoined(data)) != null) {
            this.sink.groupJoined(joined.group, joined.wrongPassword);
        }
    }

    List<VoiceProtocol> groupLayouts() {
        ArrayList<VoiceProtocol> out = new ArrayList<VoiceProtocol>();
        if (this.session != null && this.session.mode == VoiceSession.Mode.SVC) {
            out.addAll(this.session.protocols);
        }
        for (int i = this.requested.size() - 1; i >= 0; --i) {
            VoiceProtocol protocol = VoiceProtocol.of(this.requested.get(i));
            if (protocol == null || out.contains((Object)protocol)) continue;
            out.add(protocol);
        }
        for (VoiceProtocol protocol : new VoiceProtocol[]{VoiceProtocol.V20, VoiceProtocol.V17}) {
            if (out.contains((Object)protocol)) continue;
            out.add(protocol);
        }
        return out;
    }

    public boolean groupsAvailable() {
        return this.phase == Phase.CONNECTED && this.session != null && this.session.mode == VoiceSession.Mode.SVC && this.session.groupsEnabled;
    }

    public boolean createGroup(String name, String password, int type) {
        return this.sendGroupRequest("create_group", SvcGroups.create(name, password, type));
    }

    public boolean joinGroup(UUID group, String password) {
        return this.sendGroupRequest("set_group", SvcGroups.join(group, password));
    }

    public boolean leaveGroup() {
        return this.sendGroupRequest("leave_group", SvcGroups.leave());
    }

    private boolean sendGroupRequest(String name, byte[] body) {
        VoiceWorld world = this.worlds.world();
        if (body == null || world == null || !this.groupsAvailable()) {
            return false;
        }
        String channel = SvcGroups.channel(this.gameVersion, name);
        if (!world.canSend(channel)) {
            return false;
        }
        world.sendPluginMessage(channel, body);
        return true;
    }

    private void secret(byte[] data) {
        if (this.phase == Phase.IDLE || this.requested.isEmpty()) {
            return;
        }
        SvcHandshake.Grant grant = SvcHandshake.decodeSecret(data, this.requested);
        VoiceWorld world = this.worlds.world();
        if (grant == null || world == null) {
            return;
        }
        VoiceSession next = grant.toSession(VoiceController.gameHost(world));
        if (this.sameSvcSession(next) && (this.phase == Phase.CONNECTED || this.phase == Phase.CONNECTING)) {
            return;
        }
        this.retries = 0;
        this.open(next, this.sameSvcSession(next) ? this.localPort : 0);
    }

    private boolean sameSvcSession(VoiceSession next) {
        VoiceSession current = this.session;
        return current != null && current.mode == VoiceSession.Mode.SVC && current.port == next.port && current.host.equals(next.host) && Arrays.equals(current.secret(), next.secret());
    }

    static String gameHost(VoiceWorld world) {
        InetSocketAddress connected;
        try {
            connected = world.connectionAddress();
        }
        catch (RuntimeException unknown) {
            connected = null;
        }
        if (connected != null) {
            if (connected.getAddress() != null) {
                return connected.getAddress().getHostAddress();
            }
            String host = connected.getHostString();
            if (host != null && !host.isEmpty()) {
                return host;
            }
        }
        return VoiceSession.hostOf(world.serverAddress());
    }

    public boolean incompatibleNotice(String serverVersion) {
        if (!this.joined || !this.handshakeStarted || this.clock.millis() - this.handshakeAt > 15000L) {
            return false;
        }
        int version = SvcHandshake.versionFromNotice(serverVersion);
        if (this.phase == Phase.AWAIT_SECRET) {
            this.noticeSeen = true;
            VoiceWorld world = this.worlds.world();
            if (version > 0 && !this.requested.contains(version) && world != null && SvcHandshake.mayAsk(version, VoiceController.installedSimpleVoiceChat(world))) {
                this.request(world, version);
                this.deadline = Math.max(this.deadline, this.clock.millis() + 3000L);
            }
        }
        return true;
    }

    private void millida(VoiceWorld world) {
        this.closeLink();
        if (!this.token.hasToken()) {
            this.phase = Phase.FAILED;
            this.reason = REASON_NO_TOKEN;
            return;
        }
        if (this.ticketRejected) {
            this.phase = Phase.FAILED;
            this.reason = REASON_TICKET;
            return;
        }
        this.phase = Phase.TICKET;
        this.fetchTicket(world, false);
    }

    private void fetchTicket(VoiceWorld world, final boolean renewal) {
        final int expected = this.generation;
        final String server = world.serverAddress();
        final UUID player = world.localPlayerUuid();
        final String name = world.localPlayerName();
        final VoiceWorld target = world;
        this.lastTicketFetch = this.clock.millis();
        this.background.execute(new Runnable(){

            @Override
            public void run() {
                TicketResult fetched;
                TicketResult answer = null;
                try {
                    answer = VoiceController.this.obtain(expected, target, server, player, name);
                    fetched = answer == null ? TicketResult.failed(0, null) : answer;
                }
                catch (Throwable failed) {
                    TicketResult fetched2;
                    try {
                        VoiceLog.once(VoiceController.REASON_TICKET, failed);
                        fetched2 = answer == null ? TicketResult.failed(0, null) : answer;
                    }
                    catch (Throwable throwable) {
                        TicketResult fetched3 = answer == null ? TicketResult.failed(0, null) : answer;
                        VoiceController.this.events.add(new Runnable(){
                            final /* synthetic */ TicketResult val$fetched;
                            {
                                this.val$fetched = ticketResult;
                            }

                            @Override
                            public void run() {
                                VoiceController.this.ticketArrived(expected, this.val$fetched, renewal);
                            }
                        });
                        throw throwable;
                    }
                    VoiceController.this.events.add(new /* invalid duplicate definition of identical inner class */);
                }
                VoiceController.this.events.add(new /* invalid duplicate definition of identical inner class */);
            }
        });
    }

    private TicketResult obtain(int expected, final VoiceWorld target, String server, UUID player, String name) {
        if (!this.current(expected)) {
            return null;
        }
        String room = this.partyRoom();
        if (room != null) {
            return this.tickets.fetchParty(room);
        }
        SessionProof.Proof done = this.proofs.obtain(new SessionProof.Session(){

            @Override
            public boolean join(String serverId) {
                return target.joinSession(serverId);
            }
        });
        if (!this.current(expected)) {
            return null;
        }
        return this.tickets.fetch(server, player, name, done.challengeToSend(), done.nonceToSend());
    }

    private boolean current(int expected) {
        return this.joined && expected == this.generation;
    }

    private void ticketArrived(int expected, TicketResult answer, boolean renewal) {
        if (expected != this.generation) {
            return;
        }
        VoiceSession fetched = answer.session();
        if (renewal) {
            this.renewing = false;
            if (fetched == null) {
                this.ticketFailed(answer);
            } else if (this.phase == Phase.CONNECTED && this.link != null) {
                this.ticketFailures = 0;
                this.ticketRetryAt = 0L;
                this.session = fetched;
                this.link.renew(fetched);
            }
            return;
        }
        if (this.phase != Phase.TICKET) {
            return;
        }
        if (fetched == null) {
            this.session = null;
            this.phase = Phase.FAILED;
            this.reason = REASON_TICKET;
            this.ticketFailed(answer);
            return;
        }
        this.ticketFailures = 0;
        this.ticketRetryAt = 0L;
        this.open(fetched);
    }

    private void ticketFailed(TicketResult answer) {
        this.ticketMessage = answer.message();
        long delay = VoiceController.ticketRetryDelay(answer.status(), this.ticketFailures++);
        this.ticketRejected = delay == -1L;
        this.ticketRetryAt = this.ticketRejected ? 0L : this.clock.millis() + this.jittered(delay);
    }

    long jittered(long delay) {
        double factor = this.jitter.factor();
        if (Double.isNaN(factor)) {
            return delay;
        }
        return Math.round((double)delay * Math.max(0.8, Math.min(1.2, factor)));
    }

    private void open(VoiceSession next) {
        this.open(next, 0);
    }

    private void open(VoiceSession next, int fromPort) {
        this.closeLink();
        this.session = next;
        this.phase = Phase.CONNECTING;
        final int expected = this.generation;
        this.link = this.links.open(next, new VoiceLink.Listener(){

            @Override
            public void connected(final VoiceLink source) {
                VoiceController.this.events.add(new Runnable(){

                    @Override
                    public void run() {
                        if (expected == VoiceController.this.generation && source == VoiceController.this.link) {
                            VoiceController.this.established();
                        }
                    }
                });
            }

            @Override
            public void sound(VoiceLink source, VoicePacket.Sound sound) {
                if (expected == VoiceController.this.generation) {
                    VoiceController.this.sink.sound(sound);
                }
            }

            @Override
            public void roster(VoiceLink source, VoicePacket.Roster roster) {
                if (expected == VoiceController.this.generation) {
                    VoiceController.this.sink.roster(roster);
                }
            }

            @Override
            public void lost(final VoiceLink source, final String why) {
                VoiceController.this.events.add(new Runnable(){

                    @Override
                    public void run() {
                        if (expected == VoiceController.this.generation && source == VoiceController.this.link) {
                            VoiceController.this.dropped(why);
                        }
                    }
                });
            }
        }, fromPort);
    }

    private void established() {
        VoiceWorld world;
        boolean fresh = this.phase != Phase.CONNECTED;
        this.phase = Phase.CONNECTED;
        this.retries = 0;
        if (fresh) {
            this.sink.connected(this.session, this.link);
        }
        if ((world = this.worlds.world()) == null) {
            return;
        }
        if (this.session.mode == VoiceSession.Mode.MILLIDA) {
            this.lastPosition = null;
            this.lastPositionAt = this.clock.millis();
            this.nextPosition = this.sendPosition(world) ? this.lastPositionAt + 1000L : 0L;
        } else {
            this.correctVersion(world);
            this.sendSvcState(world);
        }
    }

    private void correctVersion(VoiceWorld world) {
        VoiceProtocol confirmed;
        if (this.versionCorrected || this.requested.size() < 2) {
            return;
        }
        VoiceProtocol voiceProtocol = confirmed = this.link == null ? null : this.link.protocol();
        if (confirmed == null && this.session.protocols.size() == 1) {
            confirmed = this.session.protocols.get(0);
        }
        if (confirmed == null) {
            return;
        }
        this.versionCorrected = true;
        if (this.requested.get(this.requested.size() - 1).intValue() != confirmed.compatibility()) {
            this.request(world, confirmed.compatibility());
        }
    }

    private void dropped(String why) {
        this.localPort = this.link == null ? 0 : this.link.localPort();
        this.closeLink();
        this.reason = why;
        if (this.session != null && this.session.mode == VoiceSession.Mode.MILLIDA && "ticket_refused".equals(why)) {
            this.session = null;
        }
        if (this.retries >= 6) {
            this.phase = Phase.FAILED;
            this.linkRetryAt = this.clock.millis() + this.jittered(300000L);
            return;
        }
        this.retryAt = this.clock.millis() + this.jittered(Math.min(30000L, 2000L << this.retries));
        ++this.retries;
        this.phase = Phase.RETRY_WAIT;
    }

    private void closeLink() {
        VoiceLink current = this.link;
        this.link = null;
        if (current != null) {
            current.close();
            if (this.phase == Phase.CONNECTED) {
                this.sink.disconnected();
            }
        }
    }

    public static interface Sink {
        public void connected(VoiceSession var1, VoiceLink var2);

        public void disconnected();

        public void sound(VoicePacket.Sound var1);

        public void roster(VoicePacket.Roster var1);

        public void svcStates(List<SvcHandshake.PlayerState> var1, boolean var2);

        public void svcStateRemoved(UUID var1);

        public boolean voiceDisabled();

        default public void groupAdded(VoiceGroup group) {
        }

        default public void groupRemoved(UUID group) {
        }

        default public void groupJoined(UUID group, boolean wrongPassword) {
        }
    }

    public static interface Jitter {
        public double factor();
    }

    public static interface VoiceWorldSource {
        public VoiceWorld world();
    }

    public static interface TokenCheck {
        public boolean hasToken();
    }

    public static interface Clock {
        public long millis();
    }

    static enum Phase {
        IDLE,
        AWAIT_CHANNEL,
        AWAIT_SECRET,
        TICKET,
        CONNECTING,
        CONNECTED,
        RETRY_WAIT,
        FAILED;

    }
}

