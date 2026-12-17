/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.duo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import net.millida.core.duo.DuoCodec;
import net.millida.core.duo.DuoEmote;
import net.millida.core.duo.DuoRole;
import net.millida.core.duo.DuoScene;

public final class DuoService {
    public static final double WATCH_RADIUS = 12.0;
    public static final long BUSY_POLL_MILLIS = 1000L;
    public static final long IDLE_POLL_MILLIS = 10000L;
    public static final long MIN_IDLE_POLL_MILLIS = 1000L;
    public static final long MAX_IDLE_POLL_MILLIS = 60000L;
    public static final long OBSERVED_TTL_MILLIS = 60000L;
    public static final long LATEST_START_MILLIS = 4000L;
    public static final long LATEST_WATCH_MILLIS = 15000L;
    public static final int MAX_PARTNERS = 5;
    private static final Live NEVER_LIVE = new Live(){

        @Override
        public boolean live(long now) {
            return false;
        }
    };
    private static final SignedIn ALWAYS_SIGNED_IN = new SignedIn(){

        @Override
        public boolean signedIn() {
            return true;
        }
    };
    private final Transport transport;
    private final Executor executor;
    private final Stage stage;
    private final Notices notices;
    private final Queue<Runnable> results = new ConcurrentLinkedQueue<Runnable>();
    private final Map<String, Long> observed = new HashMap<String, Long>();
    private final Map<String, Boolean> announced = new HashMap<String, Boolean>();
    private final List<DuoCodec.Session> scheduled = new ArrayList<DuoCodec.Session>();
    private final Map<String, Long> scheduledStart = new HashMap<String, Long>();
    private World world;
    private Outgoing outgoing;
    private DuoCodec.Invite incoming;
    private long incomingLocalExpiry;
    private Active active;
    private Active spinning;
    private float spinBase;
    private long clockOffset;
    private long nextPoll;
    private long idlePollMillis = 10000L;
    private boolean requesting;
    private boolean polling;
    private boolean resync;
    private int generation;
    private volatile Live live = NEVER_LIVE;
    private volatile SignedIn signedIn = ALWAYS_SIGNED_IN;

    public DuoService(Transport transport, Executor executor, Stage stage, Notices notices) {
        this.transport = transport;
        this.executor = executor;
        this.stage = stage;
        this.notices = notices;
    }

    public void world(World value) {
        this.world = value;
    }

    public World world() {
        return this.world;
    }

    public void live(Live value) {
        this.live = value == null ? NEVER_LIVE : value;
    }

    public void signedIn(SignedIn value) {
        this.signedIn = value == null ? ALWAYS_SIGNED_IN : value;
    }

    public void published(final DuoCodec.Feed feed, final long receivedAt) {
        if (feed == null) {
            this.resync();
            return;
        }
        this.results.add(new Runnable(){

            @Override
            public void run() {
                UUID self;
                World at = DuoService.this.world;
                UUID uUID = self = at == null ? null : at.self();
                if (self == null) {
                    return;
                }
                DuoService.this.syncClock(feed.now, receivedAt, receivedAt);
                DuoService.this.apply(feed, self, System.currentTimeMillis());
            }
        });
    }

    public void resync() {
        this.results.add(new Runnable(){

            @Override
            public void run() {
                DuoService.this.resync = true;
                DuoService.this.nextPoll = 0L;
            }
        });
    }

    public DuoCodec.Invite incoming(long now) {
        return this.incoming != null && now < this.incomingLocalExpiry ? this.incoming : null;
    }

    public long incomingExpiresLocal() {
        return this.incomingLocalExpiry;
    }

    public boolean inviting() {
        return this.outgoing != null;
    }

    public boolean busy() {
        return this.outgoing != null || this.active != null || this.requesting;
    }

    public void reset() {
        ++this.generation;
        this.results.clear();
        this.observed.clear();
        this.announced.clear();
        this.scheduled.clear();
        this.scheduledStart.clear();
        this.outgoing = null;
        this.incoming = null;
        this.active = null;
        this.spinning = null;
        this.requesting = false;
        this.polling = false;
        this.nextPoll = 0L;
    }

    public List<Partner> partners() {
        double[] me;
        ArrayList<Partner> out = new ArrayList<Partner>();
        World at = this.world;
        UUID self = at == null ? null : at.self();
        double[] dArray = me = self == null ? null : at.locate(self);
        if (me == null) {
            return out;
        }
        for (UUID other : at.around(3.0)) {
            double[] there = other == null || other.equals(self) ? null : at.locate(other);
            if (there == null || !DuoScene.reachable(me[0], me[2], there[0], there[2])) continue;
            double dx = there[0] - me[0];
            double dz = there[2] - me[2];
            String name = at.name(other);
            out.add(new Partner(other, name == null || name.isEmpty() ? other.toString().substring(0, 8) : name, Math.sqrt(dx * dx + dz * dz)));
        }
        Collections.sort(out, new Comparator<Partner>(){

            @Override
            public int compare(Partner left, Partner right) {
                int byDistance = Double.compare(left.distance, right.distance);
                return byDistance != 0 ? byDistance : left.id.compareTo(right.id);
            }
        });
        while (out.size() > 5) {
            out.remove(out.size() - 1);
        }
        return out;
    }

    public Start start(DuoEmote emote, long now) {
        if (emote == null || this.world == null || this.world.self() == null) {
            return Start.NO_PARTNER;
        }
        if (this.busy()) {
            return Start.BUSY;
        }
        List<Partner> near = this.partners();
        if (near.isEmpty()) {
            this.notices.notice(Notice.NO_PARTNER, null, emote);
            return Start.NO_PARTNER;
        }
        if (near.size() > 1) {
            return Start.CHOOSE;
        }
        this.invite(emote, near.get((int)0).id, now);
        return Start.SENT;
    }

    public void invite(final DuoEmote emote, final UUID target, long now) {
        UUID self;
        World at = this.world;
        UUID uUID = self = at == null ? null : at.self();
        if (emote == null || self == null || this.busy()) {
            return;
        }
        if (target == null || !this.isPartner(target)) {
            this.notices.notice(Notice.NO_PARTNER, null, emote);
            return;
        }
        this.requesting = true;
        final int issued = this.generation;
        final long sentAt = now;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                final DuoCodec.Answer answer = DuoCodec.parseAnswer(DuoService.this.transport.post("/cosmetics/duo/invite", DuoCodec.invite(self, target, emote.code)));
                DuoService.this.results.add(new Runnable(){

                    @Override
                    public void run() {
                        if (issued != DuoService.this.generation) {
                            return;
                        }
                        DuoService.this.requesting = false;
                        if (!answer.ok || answer.id == null) {
                            DuoService.this.notices.notice(Notice.REFUSED, answer.code, emote);
                            return;
                        }
                        DuoService.this.syncClock(answer.now, sentAt);
                        DuoService.this.outgoing = new Outgoing(answer.id, emote, target, answer.expiresAt - DuoService.this.clockOffset);
                        DuoService.this.notices.notice(Notice.SENT, null, emote);
                    }
                });
            }
        });
    }

    private boolean isPartner(UUID target) {
        for (Partner partner : this.partners()) {
            if (!partner.id.equals(target)) continue;
            return true;
        }
        return false;
    }

    public void accept(long now) {
        this.answerIncoming(true, now);
    }

    public void decline(long now) {
        this.answerIncoming(false, now);
    }

    private void answerIncoming(final boolean accept, long now) {
        UUID self;
        final DuoCodec.Invite invite = this.incoming(now);
        World at = this.world;
        UUID uUID = self = at == null ? null : at.self();
        if (invite == null || self == null || this.requesting || this.active != null) {
            return;
        }
        this.incoming = null;
        this.requesting = true;
        final int issued = this.generation;
        final long sentAt = now;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                final DuoCodec.Answer answer = DuoCodec.parseAnswer(DuoService.this.transport.post("/cosmetics/duo/answer", DuoCodec.answer(invite.id, accept)));
                DuoService.this.results.add(new Runnable(){

                    @Override
                    public void run() {
                        if (issued != DuoService.this.generation) {
                            return;
                        }
                        DuoService.this.requesting = false;
                        if (!accept) {
                            return;
                        }
                        if (!answer.ok) {
                            DuoService.this.notices.notice(Notice.REFUSED, answer.code, invite.emote);
                            return;
                        }
                        DuoService.this.syncClock(answer.now, sentAt);
                        DuoService.this.begin(invite.id, invite.emote, DuoRole.B, invite.from, answer.startAt, System.currentTimeMillis());
                    }
                });
            }
        });
    }

    public void cancel() {
        String id;
        String string = this.active != null ? this.active.id : (id = this.outgoing != null ? this.outgoing.id : null);
        if (this.active != null) {
            UUID self;
            World at = this.world;
            UUID uUID = self = at == null ? null : at.self();
            if (self != null) {
                this.stage.stop(self);
            }
            this.stage.stop(this.active.partner);
            this.announced.put(this.active.id, Boolean.TRUE);
        }
        this.active = null;
        this.outgoing = null;
        if (id == null) {
            return;
        }
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                DuoService.this.transport.post("/cosmetics/duo/cancel", DuoCodec.cancel(id));
            }
        });
    }

    public void tick(long now) {
        Runnable result;
        while ((result = this.results.poll()) != null) {
            result.run();
        }
        if (this.outgoing != null && now > this.outgoing.expiresLocal + 2000L) {
            this.notices.notice(Notice.EXPIRED, null, this.outgoing.emote);
            this.outgoing = null;
        }
        if (this.incoming != null && now >= this.incomingLocalExpiry) {
            this.incoming = null;
        }
        this.stepActive(now);
        this.stepSpin(now);
        this.startScheduled(now);
        this.pruneObserved(now);
        this.maybePoll(now);
    }

    private void syncClock(long serverNow, long sentAt) {
        this.syncClock(serverNow, sentAt, System.currentTimeMillis());
    }

    private void syncClock(long serverNow, long sentAt, long receivedAt) {
        if (serverNow <= 0L) {
            return;
        }
        this.clockOffset = serverNow - (sentAt + receivedAt) / 2L;
    }

    long clockOffset() {
        return this.clockOffset;
    }

    private void begin(String id, DuoEmote emote, DuoRole role, UUID partner, long startAtServer, long now) {
        if (this.announced.containsKey(id)) {
            return;
        }
        this.announced.put(id, Boolean.TRUE);
        long startLocal = startAtServer - this.clockOffset;
        if (startAtServer <= 0L || startLocal < now - 4000L) {
            return;
        }
        this.outgoing = null;
        this.active = new Active(id, emote, role, partner, Math.max(startLocal, now));
        this.notices.notice(Notice.ACCEPTED, null, emote);
    }

    private void stepActive(long now) {
        Active playing = this.active;
        World at = this.world;
        if (playing == null || at == null) {
            return;
        }
        UUID self = at.self();
        double[] me = self == null ? null : at.locate(self);
        double[] partner = at.locate(playing.partner);
        if (me == null || partner == null || !DuoScene.reachable(me[0], me[2], partner[0], partner[2])) {
            this.notices.notice(Notice.TOO_FAR, null, playing.emote);
            this.cancel();
            return;
        }
        if (!playing.started) {
            double[] step;
            DuoScene scene;
            DuoScene duoScene = scene = playing.role == DuoRole.A ? DuoScene.place(playing.emote, DuoRole.A, me[0], me[2], (float)me[3], partner[0], partner[2]) : DuoScene.place(playing.emote, DuoRole.B, partner[0], partner[2], (float)partner[3], me[0], me[2]);
            if (playing.role == DuoRole.B && ((step = scene.stepFrom(me[0], me[2]))[0] != 0.0 || step[1] != 0.0)) {
                at.walk(step[0], step[1]);
            }
            at.face(scene.yaw);
            if (now >= playing.startLocal) {
                playing.started = true;
                DuoRole other = playing.role == DuoRole.A ? DuoRole.B : DuoRole.A;
                this.stage.play(self, playing.emote, playing.role, playing.startLocal);
                this.stage.play(playing.partner, playing.emote, other, playing.startLocal);
                this.observed.put(playing.id, now);
                this.active = null;
                if (playing.emote.spins(playing.role)) {
                    this.spinning = playing;
                    this.spinBase = scene.yaw;
                }
            }
        }
    }

    private void stepSpin(long now) {
        Active turning = this.spinning;
        World at = this.world;
        if (turning == null || at == null) {
            return;
        }
        float seconds = (float)(now - turning.startLocal) / 1000.0f;
        at.face(DuoScene.wrap(this.spinBase + turning.emote.spinAt(turning.role, seconds)));
        if (seconds >= turning.emote.spinTo) {
            this.spinning = null;
        }
    }

    private void startScheduled(long now) {
        Iterator<DuoCodec.Session> it = this.scheduled.iterator();
        while (it.hasNext()) {
            DuoCodec.Session session = it.next();
            Long startLocal = this.scheduledStart.get(session.id);
            if (startLocal != null && now < startLocal) continue;
            it.remove();
            this.scheduledStart.remove(session.id);
            if (startLocal == null) continue;
            this.stage.play(session.a, session.emote, DuoRole.A, startLocal);
            this.stage.play(session.b, session.emote, DuoRole.B, startLocal);
        }
    }

    private void pruneObserved(long now) {
        Iterator<Map.Entry<String, Long>> it = this.observed.entrySet().iterator();
        while (it.hasNext()) {
            if (now - it.next().getValue() <= 60000L) continue;
            it.remove();
        }
        if (this.announced.size() > 256) {
            this.announced.clear();
        }
    }

    private void maybePoll(final long now) {
        UUID self;
        if (this.live.live(now) && !this.resync) {
            return;
        }
        if (!this.signedIn.signedIn()) {
            return;
        }
        World at = this.world;
        UUID uUID = self = at == null ? null : at.self();
        if (this.polling || self == null || now < this.nextPoll) {
            return;
        }
        this.resync = false;
        boolean pending = this.outgoing != null || this.incoming != null || this.active != null;
        final ArrayList<UUID> around = new ArrayList<UUID>(at.around(12.0));
        around.remove(self);
        this.nextPoll = now + (pending ? 1000L : this.idlePollMillis);
        if (!pending && around.isEmpty()) {
            return;
        }
        this.polling = true;
        final int issued = this.generation;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                final DuoCodec.Feed feed = DuoCodec.parseFeed(DuoService.this.transport.post("/cosmetics/duo/poll", DuoCodec.poll(self, around)));
                DuoService.this.results.add(new Runnable(){

                    @Override
                    public void run() {
                        if (issued != DuoService.this.generation) {
                            return;
                        }
                        DuoService.this.polling = false;
                        if (feed != null) {
                            DuoService.this.syncClock(feed.now, now);
                            DuoService.this.apply(feed, self, System.currentTimeMillis());
                        }
                    }
                });
            }
        });
    }

    long idlePollMillis() {
        return this.idlePollMillis;
    }

    void apply(DuoCodec.Feed feed, UUID self, long now) {
        if (feed.pollMillis > 0L) {
            this.idlePollMillis = Math.max(1000L, Math.min(60000L, feed.pollMillis));
        }
        for (DuoCodec.Invite invite : feed.invites) {
            long expiry;
            if (this.announced.containsKey("invite:" + invite.id) || this.active != null || (expiry = invite.expiresAt - this.clockOffset) <= now) continue;
            this.announced.put("invite:" + invite.id, Boolean.TRUE);
            this.incoming = invite;
            this.incomingLocalExpiry = expiry;
            this.notices.notice(Notice.INVITED, invite.fromName, invite.emote);
            break;
        }
        for (DuoCodec.Session session : feed.sessions) {
            boolean mine;
            boolean bl = mine = self.equals(session.a) || self.equals(session.b);
            if (mine) {
                this.applyOwn(session, self, now);
                continue;
            }
            if (!session.accepted() || this.observed.containsKey(session.id)) continue;
            long startLocal = session.startAt - this.clockOffset;
            if (session.startAt <= 0L || startLocal < now - 15000L) continue;
            this.observed.put(session.id, now);
            this.scheduled.add(session);
            this.scheduledStart.put(session.id, startLocal);
        }
    }

    private void applyOwn(DuoCodec.Session session, UUID self, long now) {
        Active playing = this.active;
        if (playing != null && playing.id.equals(session.id) && "cancelled".equals(session.status)) {
            this.cancel();
            this.notices.notice(Notice.CANCELLED, null, session.emote);
            return;
        }
        if (this.outgoing == null || !this.outgoing.id.equals(session.id)) {
            return;
        }
        if (session.accepted()) {
            this.begin(session.id, session.emote, DuoRole.A, session.b, session.startAt, now);
        } else if ("declined".equals(session.status)) {
            World at = this.world;
            String who = at == null ? null : at.name(this.outgoing.target);
            this.outgoing = null;
            this.notices.notice(Notice.DECLINED, who, session.emote);
        } else if ("expired".equals(session.status)) {
            this.outgoing = null;
            this.notices.notice(Notice.EXPIRED, null, session.emote);
        } else if ("cancelled".equals(session.status)) {
            this.outgoing = null;
            this.notices.notice(Notice.CANCELLED, null, session.emote);
        }
    }

    static final class Outgoing {
        final String id;
        final DuoEmote emote;
        final UUID target;
        final long expiresLocal;

        Outgoing(String id, DuoEmote emote, UUID target, long expiresLocal) {
            this.id = id;
            this.emote = emote;
            this.target = target;
            this.expiresLocal = expiresLocal;
        }
    }

    public static interface Notices {
        public void notice(Notice var1, String var2, DuoEmote var3);
    }

    public static interface Transport {
        public String post(String var1, String var2);
    }

    public static interface World {
        public UUID self();

        public double[] locate(UUID var1);

        public List<UUID> around(double var1);

        public String name(UUID var1);

        default public boolean shown(UUID player) {
            return false;
        }

        public void face(float var1);

        public void walk(double var1, double var3);
    }

    public static interface Live {
        public boolean live(long var1);
    }

    public static interface SignedIn {
        public boolean signedIn();
    }

    public static interface Stage {
        public void play(UUID var1, DuoEmote var2, DuoRole var3, long var4);

        public void stop(UUID var1);
    }

    static final class Active {
        final String id;
        final DuoEmote emote;
        final DuoRole role;
        final UUID partner;
        final long startLocal;
        boolean started;

        Active(String id, DuoEmote emote, DuoRole role, UUID partner, long startLocal) {
            this.id = id;
            this.emote = emote;
            this.role = role;
            this.partner = partner;
            this.startLocal = startLocal;
        }
    }

    public static final class Partner {
        public final UUID id;
        public final String name;
        public final double distance;

        Partner(UUID id, String name, double distance) {
            this.id = id;
            this.name = name;
            this.distance = distance;
        }
    }

    public static enum Start {
        SENT,
        CHOOSE,
        NO_PARTNER,
        BUSY;

    }

    public static enum Notice {
        SENT,
        INVITED,
        ACCEPTED,
        DECLINED,
        EXPIRED,
        CANCELLED,
        TOO_FAR,
        NO_PARTNER,
        REFUSED;

    }
}

