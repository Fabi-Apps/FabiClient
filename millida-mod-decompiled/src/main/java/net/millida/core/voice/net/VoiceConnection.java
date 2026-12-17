/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.net;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.PortUnreachableException;
import java.net.UnknownHostException;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.millida.core.voice.VoiceLog;
import net.millida.core.voice.net.VoiceLink;
import net.millida.core.voice.net.VoiceSocket;
import net.millida.core.voice.session.VoiceSession;
import net.millida.core.voice.wire.VoiceDatagrams;
import net.millida.core.voice.wire.VoicePacket;
import net.millida.core.voice.wire.VoiceProtocol;

public final class VoiceConnection
implements Runnable,
VoiceLink {
    public static final String LOST_UNRESOLVED = "unresolved";
    public static final String LOST_ADDRESS = "address";
    public static final String LOST_SOCKET = "socket";
    public static final String LOST_AUTH = "auth_timeout";
    public static final String LOST_TICKET = "ticket_refused";
    public static final String LOST_TIMEOUT = "timeout";
    static final long RESEND_MILLIS = 1000L;
    static final int MAX_TICKET_SENDS = 10;
    static final int MAX_HANDSHAKE_SENDS = 20;
    static final int AUTH_TRIES_PER_PROTOCOL = 2;
    static final int MISSED_KEEPALIVES = 10;
    static final long PING_MILLIS = 5000L;
    static final int RELAY_RESYNC_KEEPALIVES = 3;
    private final VoiceSocket.Factory sockets;
    private final VoiceLink.Listener listener;
    private final Thread thread;
    private final int wantedLocalPort;
    private volatile int localPort;
    private volatile VoiceSession session;
    private volatile VoiceSession joining;
    private volatile VoiceSession pending;
    private volatile int protocolIndex;
    private volatile boolean running = true;
    private volatile boolean connected;
    private volatile VoiceProtocol confirmed;
    private volatile VoiceSocket socket;
    private boolean handshaking;
    private boolean acknowledged;
    private byte[] cookie;
    private long lastKeepAlive;
    private int ticketSends;
    private long nextTicket;
    private int authSends;
    private long nextAuth;
    private int checkSends;
    private long nextCheck;
    private long nextPing;
    private final UUID pingId = UUID.randomUUID();
    private volatile long roundTrip = -1L;

    public VoiceConnection(VoiceSession session, VoiceSocket.Factory sockets, VoiceLink.Listener listener) {
        this(session, sockets, listener, 0);
    }

    public VoiceConnection(VoiceSession session, VoiceSocket.Factory sockets, VoiceLink.Listener listener, int localPort) {
        this.session = session;
        this.joining = session;
        this.sockets = sockets;
        this.listener = listener;
        this.wantedLocalPort = localPort;
        this.thread = new Thread(this, "millida-voice-udp");
        this.thread.setDaemon(true);
    }

    public void start() {
        this.thread.start();
    }

    public VoiceSession session() {
        return this.session;
    }

    @Override
    public long roundTripMillis() {
        return this.roundTrip;
    }

    @Override
    public boolean ready() {
        return this.running && this.connected;
    }

    @Override
    public int localPort() {
        return this.localPort;
    }

    @Override
    public VoiceProtocol protocol() {
        return this.confirmed;
    }

    @Override
    public void renew(VoiceSession next) {
        this.pending = next;
    }

    @Override
    public void close() {
        this.running = false;
        VoiceSocket current = this.socket;
        if (current != null) {
            current.close();
        }
        this.thread.interrupt();
    }

    @Override
    public boolean send(VoicePacket packet) {
        return this.ready() && this.seal(this.session, packet);
    }

    private VoiceProtocol protocolOf(VoiceSession target) {
        VoiceProtocol known;
        List<VoiceProtocol> protocols = target.protocols;
        if ((target != this.joining || !this.handshaking) && (known = this.confirmed) != null && protocols.contains((Object)known)) {
            return known;
        }
        return protocols.get(Math.min(this.protocolIndex, protocols.size() - 1));
    }

    private boolean seal(VoiceSession target, VoicePacket packet) {
        VoiceSocket current = this.socket;
        if (current == null) {
            return false;
        }
        VoiceProtocol protocol = this.protocolOf(target);
        try {
            current.send(VoiceDatagrams.client(target.player, packet, protocol, protocol.cipher(target.secret())));
            return true;
        }
        catch (GeneralSecurityException broken) {
            return false;
        }
        catch (IOException unreachable) {
            return false;
        }
    }

    private void sendTicket(VoiceSession target) {
        VoiceSocket current = this.socket;
        byte[] ticket = target.ticket();
        if (current == null || ticket == null) {
            return;
        }
        try {
            current.send(VoiceDatagrams.ticket(ticket));
        }
        catch (IOException unreachable) {
            return;
        }
    }

    @Override
    public void run() {
        try {
            if (!this.connect(System.currentTimeMillis())) {
                return;
            }
            byte[] buffer = new byte[4096];
            boolean alive = true;
            while (alive) {
                alive = this.step(buffer, System.currentTimeMillis());
            }
        }
        catch (Throwable broken) {
            VoiceLog.once("udp", broken);
            this.finish(LOST_SOCKET);
        }
    }

    boolean connect(long now) {
        VoiceSocket opened;
        VoiceSession start = this.session;
        InetAddress address = VoiceConnection.resolve(start);
        if (address == null) {
            this.finish(LOST_UNRESOLVED);
            return false;
        }
        if (!VoiceConnection.allowedTarget(start.mode, address, VoiceConnection.resolveQuietly(start.gameHost))) {
            this.finish(LOST_ADDRESS);
            return false;
        }
        try {
            opened = this.sockets.open(new InetSocketAddress(address, start.port), this.wantedLocalPort);
        }
        catch (IOException failed) {
            this.finish(LOST_SOCKET);
            return false;
        }
        this.socket = opened;
        if (!this.running) {
            opened.close();
            return false;
        }
        this.localPort = opened.localPort();
        this.handshake(start, now);
        return true;
    }

    static InetAddress resolve(VoiceSession target) {
        try {
            return InetAddress.getByName(target.host);
        }
        catch (UnknownHostException unknown) {
            if (target.mode != VoiceSession.Mode.MILLIDA) {
                return null;
            }
            for (String literal : target.fallbackAddresses()) {
                try {
                    InetAddress address = InetAddress.getByName(literal);
                    if (!VoiceConnection.publicAddress(address)) continue;
                    return address;
                }
                catch (UnknownHostException unusable) {
                }
            }
            return null;
        }
    }

    boolean step(byte[] buffer, long now) {
        int length;
        if (!this.running) {
            return false;
        }
        String failure = this.housekeeping(now);
        if (failure != null) {
            this.finish(failure);
            return false;
        }
        try {
            length = this.socket.receive(buffer, 50);
        }
        catch (PortUnreachableException notYet) {
            return true;
        }
        catch (IOException closed) {
            if (this.running) {
                this.finish(LOST_SOCKET);
            }
            return false;
        }
        if (length > 0) {
            this.handle(buffer, length, now);
        }
        return this.running;
    }

    private void finish(String reason) {
        boolean wasRunning = this.running;
        this.running = false;
        VoiceSocket current = this.socket;
        if (current != null) {
            current.close();
        }
        if (wasRunning) {
            this.listener.lost(this, reason);
        }
    }

    private void handshake(VoiceSession target, long now) {
        boolean resync = target == this.session && this.connected;
        this.joining = target;
        this.handshaking = true;
        this.acknowledged = false;
        if (!resync) {
            this.cookie = null;
        }
        if (target != this.session) {
            this.protocolIndex = 0;
        }
        this.ticketSends = 0;
        this.nextTicket = now;
        this.authSends = 0;
        this.nextAuth = now;
        this.checkSends = 0;
        this.nextCheck = now;
    }

    private boolean relay(VoiceSession target) {
        return target.mode == VoiceSession.Mode.MILLIDA;
    }

    private boolean authenticated() {
        return this.acknowledged && (!this.relay(this.joining) || this.cookie != null);
    }

    private String housekeeping(long now) {
        VoiceSession next = this.pending;
        if (next != null) {
            this.pending = null;
            this.handshake(next, now);
        }
        if (this.handshaking) {
            return this.handshakeStep(now);
        }
        VoiceSession active = this.session;
        if (this.lastKeepAlive > 0L && now - this.lastKeepAlive > (long)active.keepAliveMillis * 10L) {
            return LOST_TIMEOUT;
        }
        if (this.relay(active) && this.lastKeepAlive > 0L && now - this.lastKeepAlive > (long)active.keepAliveMillis * 3L) {
            this.lastKeepAlive = 0L;
            this.handshake(active, now);
            return this.handshakeStep(now);
        }
        if (this.relay(active) && now >= this.nextPing) {
            this.seal(active, new VoicePacket.Ping(this.pingId, now));
            this.nextPing = now + 5000L;
        }
        return null;
    }

    private String handshakeStep(long now) {
        VoiceSession target = this.joining;
        if (!this.authenticated()) {
            if (this.relay(target) && now >= this.nextTicket) {
                if (this.ticketSends >= 10) {
                    return LOST_TIMEOUT;
                }
                this.sendTicket(target);
                ++this.ticketSends;
                this.nextTicket = now + 1000L;
            }
            if (now >= this.nextAuth) {
                if (this.authSends >= 20) {
                    return this.relay(target) ? LOST_TIMEOUT : LOST_AUTH;
                }
                if (!this.acknowledged && this.authSends > 0 && this.authSends % 2 == 0 && target.protocols.size() > 1) {
                    this.protocolIndex = (this.protocolIndex + 1) % target.protocols.size();
                }
                this.seal(target, new VoicePacket.Authenticate(target.player, target.secret()));
                ++this.authSends;
                this.nextAuth = now + 1000L;
            }
            return null;
        }
        if (now >= this.nextCheck) {
            if (this.checkSends >= 20) {
                return this.relay(target) ? LOST_TIMEOUT : LOST_AUTH;
            }
            if (this.relay(target)) {
                this.seal(target, new VoicePacket.Cookie(67, this.cookie));
            }
            this.seal(target, new VoicePacket.Empty(9));
            ++this.checkSends;
            this.nextCheck = now + 1000L;
        }
        return null;
    }

    private VoicePacket open(byte[] buffer, int length) {
        VoiceProtocol protocol;
        VoiceSession target = this.joining;
        VoicePacket packet = null;
        if (this.handshaking && !this.acknowledged) {
            for (int i = 0; i < target.protocols.size() && packet == null; ++i) {
                protocol = target.protocols.get(i);
                packet = VoiceDatagrams.fromServer(buffer, length, protocol, protocol.cipher(target.secret()));
                if (packet == null) continue;
                this.protocolIndex = i;
            }
        } else {
            VoiceProtocol protocol2 = this.protocolOf(target);
            packet = VoiceDatagrams.fromServer(buffer, length, protocol2, protocol2.cipher(target.secret()));
        }
        VoiceSession active = this.session;
        if (packet == null && active != target) {
            protocol = this.protocolOf(active);
            packet = VoiceDatagrams.fromServer(buffer, length, protocol, protocol.cipher(active.secret()));
        }
        return packet;
    }

    private void handle(byte[] buffer, int length, long now) {
        VoicePacket packet = this.open(buffer, length);
        if (packet == null) {
            return;
        }
        switch (packet.type()) {
            case 6: {
                if (!this.handshaking || this.acknowledged) break;
                this.acknowledged = true;
                this.confirmed = this.protocolOf(this.joining);
                this.afterAuthenticated(now);
                break;
            }
            case 66: {
                if (!this.handshaking || !this.relay(this.joining)) break;
                byte[] value = ((VoicePacket.Cookie)packet).value();
                boolean changed = this.cookie == null || !Arrays.equals(this.cookie, value);
                this.cookie = value;
                if (!changed) break;
                this.afterAuthenticated(now);
                break;
            }
            case 10: {
                if (!this.handshaking || !this.authenticated()) break;
                this.handshaking = false;
                this.session = this.joining;
                this.lastKeepAlive = now;
                this.connected = true;
                this.listener.connected(this);
                break;
            }
            case 8: {
                this.lastKeepAlive = now;
                this.seal(this.session, new VoicePacket.Empty(8));
                break;
            }
            case 7: {
                if (this.session.mode == VoiceSession.Mode.SVC) {
                    this.seal(this.session, packet);
                    break;
                }
                long sent = ((VoicePacket.Ping)packet).timestamp;
                if (sent <= 0L || sent > now) break;
                this.roundTrip = now - sent;
                break;
            }
            case 2: 
            case 3: 
            case 4: {
                if (!this.connected) break;
                this.listener.sound(this, (VoicePacket.Sound)packet);
                break;
            }
            case 65: {
                this.listener.roster(this, (VoicePacket.Roster)packet);
                break;
            }
        }
    }

    private void afterAuthenticated(long now) {
        if (this.authenticated()) {
            this.checkSends = 0;
            this.nextCheck = now;
            this.handshakeStep(now);
        }
    }

    static boolean allowedTarget(VoiceSession.Mode mode, InetAddress voice, InetAddress game) {
        if (VoiceConnection.publicAddress(voice)) {
            return true;
        }
        return mode == VoiceSession.Mode.SVC && game != null && voice.equals(game) && !voice.isMulticastAddress() && !voice.isAnyLocalAddress() && !VoiceConnection.broadcast(voice);
    }

    static boolean publicAddress(InetAddress address) {
        if (address.isLoopbackAddress() || address.isSiteLocalAddress() || address.isLinkLocalAddress() || address.isAnyLocalAddress() || address.isMulticastAddress() || VoiceConnection.broadcast(address)) {
            return false;
        }
        byte[] raw = address.getAddress();
        if (raw.length == 4) {
            int first = raw[0] & 0xFF;
            int second = raw[1] & 0xFF;
            return first != 0 && (first != 100 || second < 64 || second > 127);
        }
        return (raw[0] & 0xFE) != 252;
    }

    private static boolean broadcast(InetAddress address) {
        byte[] raw = address.getAddress();
        return raw.length == 4 && (raw[0] & 0xFF) == 255 && (raw[1] & 0xFF) == 255 && (raw[2] & 0xFF) == 255 && (raw[3] & 0xFF) == 255;
    }

    private static InetAddress resolveQuietly(String host) {
        if (host == null || host.trim().isEmpty()) {
            return null;
        }
        try {
            return InetAddress.getByName(host.trim());
        }
        catch (UnknownHostException unknown) {
            return null;
        }
    }
}

