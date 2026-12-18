/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.party;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import net.millida.core.http.HttpTransport;
import net.millida.core.i18n.Lang;
import net.millida.core.json.JsonValue;
import net.millida.core.party.PartyCodec;
import net.millida.core.party.PartyLook;
import net.millida.core.party.PartyMarks;
import net.millida.core.text.ServiceMessage;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointScope;

public final class PartyFeed {
    public static final long POLL_MILLIS = 20000L;
    public static final long IDLE_POLL_MILLIS = 120000L;
    public static final long LIVE_POLL_MILLIS = 600000L;
    public static final long SHARES_POLL_MILLIS = 10000L;
    public static final long POSITION_MILLIS = 2000L;
    public static final long INVENTORY_MILLIS = 3000L;
    public static final long KEEPALIVE_MILLIS = 30000L;
    public static final long STALE_MILLIS = 100000L;
    static final String TOKEN_REFUSED = "\u0422\u043e\u043a\u0435\u043d \u043c\u043e\u0434\u0430";
    static final long RETRY_MILLIS = 5000L;
    static final long UNKNOWN_REFRESH_MILLIS = 5000L;
    static final long VISIBLE_MILLIS = 1500L;
    static final double MOVE_BLOCKS = 1.0;
    static final String DEFAULT_DIMENSION = "minecraft:overworld";
    public static final String OPTION_COORDS = "shareCoords";
    public static final String OPTION_INVENTORY = "shareInventory";
    public static final String OPTION_MARKS = "shareMarks";
    public static final String OPTION_SHOW_MARKS = "showMarks";
    public static final String PART_COORDS = "party_coords";
    public static final String PART_INVENTORY = "party_inventory";
    public static final String PART_MARKS = "party_marks";
    private final Transport transport;
    private final Executor executor;
    private final SignedIn signedIn;
    private final Gate gate;
    private final PartyMarks marks;
    private final Queue<Runnable> inbox = new ConcurrentLinkedQueue<Runnable>();
    private final Map<String, Held> shares = new LinkedHashMap<String, Held>();
    private final Set<String> hiddenMarks = new HashSet<String>();
    private volatile PartyCodec.State state;
    private volatile boolean loaded;
    private volatile String error;
    private volatile long version;
    private long seenAt = -4611686018427387904L;
    private long nextPoll;
    private long polledAt;
    private boolean loading;
    private boolean loadAgain;
    private boolean sharesWanted;
    private boolean sharesLoading;
    private long nextSharesPoll;
    private long unknownRefreshAt = -4611686018427387904L;
    private boolean sending;
    private long retryAt;
    private String sentParty;
    private String sentPlace;
    private double sentX;
    private double sentY;
    private double sentZ;
    private long sentPositionAt = -4611686018427387904L;
    private long sentAnyAt = -4611686018427387904L;
    private String sentInventory;
    private long sentInventoryAt = -4611686018427387904L;
    private String sentMarks;
    private String sentCooldowns;
    private boolean cooldownsRefused;
    private long now;
    private List<Waypoint> layer = Collections.emptyList();
    private long layerVersion = -1L;
    private String layerScope;

    public PartyFeed(Transport transport, Executor executor, SignedIn signedIn, Gate gate, PartyMarks marks) {
        this.transport = transport;
        this.executor = executor;
        this.signedIn = signedIn;
        this.gate = gate;
        this.marks = marks;
    }

    public PartyMarks marks() {
        return this.marks;
    }

    public boolean signedIn() {
        return this.signedIn.signedIn();
    }

    public boolean loaded() {
        return this.loaded;
    }

    public String error() {
        return this.error;
    }

    public long version() {
        return this.version;
    }

    public boolean active() {
        return this.gate.active();
    }

    public boolean seesCoords() {
        return this.gate.allows(PART_COORDS);
    }

    public boolean seesInventory() {
        return this.gate.allows(PART_INVENTORY);
    }

    public boolean seesMarks() {
        return this.gate.allows(PART_MARKS);
    }

    public boolean option(String id) {
        return this.gate.option(id);
    }

    public PartyCodec.Party party() {
        PartyCodec.State current = this.state;
        return current == null ? null : current.party;
    }

    public String me() {
        PartyCodec.State current = this.state;
        return current == null ? null : current.me;
    }

    public List<PartyCodec.Invite> invites() {
        PartyCodec.State current = this.state;
        return current == null ? Collections.emptyList() : current.invites;
    }

    public PartyCodec.Member member(String userId) {
        PartyCodec.Party party = this.party();
        return party == null || userId == null ? null : party.member(userId);
    }

    public List<PartyCodec.Member> others() {
        PartyCodec.Party party = this.party();
        if (party == null) {
            return Collections.emptyList();
        }
        String self = this.me();
        ArrayList<PartyCodec.Member> out = new ArrayList<PartyCodec.Member>();
        for (PartyCodec.Member member : party.members) {
            if (member.userId.equals(self)) continue;
            out.add(member);
        }
        return out;
    }

    public PartyCodec.Share share(String userId) {
        if (!this.gate.active() || userId == null) {
            return null;
        }
        Held held = this.shares.get(userId);
        return held == null || this.now - held.receivedAt > 100000L ? null : held.share;
    }

    public long cooldownLeft(String userId, String item) {
        if (!this.gate.active() || userId == null) {
            return -1L;
        }
        Held held = this.shares.get(userId);
        Map<String, Long> cooldowns = held == null || this.now - held.receivedAt > 100000L ? null : held.share.cooldowns;
        Long left = cooldowns == null ? null : (Long)cooldowns.get(item);
        return left == null ? -1L : Math.max(0L, left - (this.now - held.receivedAt));
    }

    public boolean sharesCooldowns(String userId) {
        Held held = userId == null ? null : this.shares.get(userId);
        return held != null && held.share.cooldowns != null;
    }

    public boolean markShown(String userId, String markId) {
        return !this.hiddenMarks.contains(userId + "\n" + markId);
    }

    public void showMark(String userId, String markId, boolean shown) {
        boolean changed;
        boolean bl = changed = shown ? this.hiddenMarks.remove(userId + "\n" + markId) : this.hiddenMarks.add(userId + "\n" + markId);
        if (changed) {
            this.changed();
        }
    }

    public void seen(long at) {
        if (at - this.seenAt > 1500L) {
            this.nextPoll = 0L;
        }
        this.seenAt = at;
    }

    public void refresh() {
        this.nextPoll = 0L;
    }

    public static boolean samePlace(String server, String dimension, String otherServer, String otherDimension) {
        String one = WaypointScope.key(server, null, dimension);
        return one != null && one.equals(WaypointScope.key(otherServer, null, otherDimension));
    }

    public List<Waypoint> layer(String scope) {
        if (scope == null || !this.seesMarks() || !this.gate.option(OPTION_SHOW_MARKS)) {
            return Collections.emptyList();
        }
        if (this.layerVersion == this.version && scope.equals(this.layerScope)) {
            return this.layer;
        }
        ArrayList<Waypoint> out = new ArrayList<Waypoint>();
        for (Map.Entry<String, Held> entry : this.shares.entrySet()) {
            PartyCodec.Share share = this.share(entry.getKey());
            PartyCodec.Member owner = this.member(entry.getKey());
            if (share == null || owner == null) continue;
            for (PartyCodec.Mark mark : share.markList()) {
                if (!this.markShown(share.from, mark.id) || !scope.equals(WaypointScope.key(share.server, null, mark.dimension))) continue;
                out.add(new Waypoint("party-" + share.from + "-" + mark.id, owner.nickname + ": " + mark.name, mark.x, mark.y, mark.z, mark.color, Waypoint.Kind.MANUAL, 0L, true));
            }
        }
        this.layer = Collections.unmodifiableList(out);
        this.layerVersion = this.version;
        this.layerScope = scope;
        return this.layer;
    }

    public void create(PartyLook look, Done done) {
        this.act("/party", look == null ? "{}" : look.body(), Lang.tr("party.error.create"), done);
    }

    public void look(PartyLook look, Done done) {
        this.act("/party/look", look.body(), Lang.tr("party.error.look"), Lang.tr("party.error.look_closed"), done);
    }

    public void code(final Coded done) {
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                String code;
                HttpTransport.Reply reply = PartyFeed.this.transport.post("/party/code", "{}");
                String string = code = reply.success() ? PartyCodec.codeOf(reply.body()) : null;
                final String failure = code != null ? null : (reply.success() ? Lang.tr("party.error.code") : (PartyFeed.closedTo(reply) ? Lang.tr("party.error.code_closed") : PartyFeed.failure(reply, Lang.tr("party.error.code"))));
                PartyFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        PartyFeed.this.nextPoll = 0L;
                        done.coded(code, failure);
                    }
                });
            }
        });
    }

    public void join(String code, Done done) {
        if (!PartyCodec.code(code)) {
            done.done(Lang.tr("party.error.join_code"));
            return;
        }
        this.act("/party/join", PartyCodec.joinBody(code.trim()), Lang.tr("party.error.join"), Lang.tr("party.error.join_closed"), done);
    }

    public void leave(Done done) {
        this.act("/party/leave", "{}", Lang.tr("party.error.leave"), done);
    }

    public void invite(String userId, Done done) {
        if (!PartyCodec.id(userId)) {
            done.done(Lang.tr("party.error.invite"));
            return;
        }
        this.act("/party/invite", PartyCodec.userIdBody(userId), Lang.tr("party.error.invite"), done);
    }

    public void accept(String inviteId, Done done) {
        this.answer(inviteId, "/accept", done);
    }

    public void decline(String inviteId, Done done) {
        this.answer(inviteId, "/decline", done);
    }

    private void answer(String inviteId, String action, Done done) {
        if (!PartyCodec.id(inviteId)) {
            done.done(Lang.tr("party.error.answer"));
            return;
        }
        this.act("/party/invites/" + inviteId + action, "{}", Lang.tr("party.error.answer"), done);
    }

    private void act(String path, String body, String fallback, Done done) {
        this.act(path, body, fallback, null, done);
    }

    private void act(final String path, final String body, final String fallback, final String closed, final Done done) {
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = PartyFeed.this.transport.post(path, body);
                final String failure = closed != null && PartyFeed.closedTo(reply) ? closed : PartyFeed.failure(reply, fallback);
                PartyFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        PartyFeed.this.nextPoll = 0L;
                        done.done(failure);
                    }
                });
            }
        });
    }

    public void personal(String type, JsonValue data) {
        if ("party".equals(type)) {
            this.nextPoll = 0L;
            return;
        }
        if ("party-share-gone".equals(type)) {
            String from = PartyCodec.gone(data);
            if (from != null && this.shares.remove(from) != null) {
                this.changed();
            }
            return;
        }
        if ("party-share".equals(type)) {
            this.take(PartyCodec.share(data));
        }
    }

    public void caughtUp() {
        this.nextPoll = 0L;
        this.sharesWanted = true;
    }

    private void take(PartyCodec.Share share) {
        PartyCodec.Party party = this.party();
        if (share == null || party == null || share.from.equals(this.me())) {
            return;
        }
        if (party.member(share.from) == null) {
            if (this.now - this.unknownRefreshAt > 5000L) {
                this.unknownRefreshAt = this.now;
                this.nextPoll = 0L;
            }
            return;
        }
        Held before = this.shares.get(share.from);
        this.shares.put(share.from, new Held(share.over(before == null ? null : before.share), this.now));
        this.changed();
    }

    public void tick(long at, boolean socketLive, Me player) {
        Runnable next;
        this.now = at;
        while ((next = this.inbox.poll()) != null) {
            next.run();
        }
        if (!this.signedIn.signedIn()) {
            if (this.loaded || this.state != null) {
                this.state = null;
                this.loaded = false;
                this.shares.clear();
                this.forgetSent();
                this.changed();
            }
            return;
        }
        boolean active = this.gate.active();
        boolean visible = at - this.seenAt <= 1500L;
        boolean inParty = this.party() != null;
        long pace = PartyFeed.pollPace(socketLive, visible, active && inParty);
        if (this.nextPoll == 0L || (active || visible) && at >= Math.min(this.nextPoll, this.polledAt + pace)) {
            this.polledAt = at;
            this.nextPoll = Math.max(1L, at + pace);
            this.load();
        }
        if (inParty && active && (this.sharesWanted || !socketLive && at >= this.nextSharesPoll)) {
            this.loadShares();
        }
        this.expire(at);
        if (active && inParty && !this.others().isEmpty() && player != null && player.inWorld() && this.sharing(PART_COORDS, OPTION_COORDS)) {
            this.send(at, player);
        } else if (inParty && this.sentPlace != null) {
            this.stopSharing();
        }
    }

    private void stopSharing() {
        if (this.sending) {
            return;
        }
        this.sending = true;
        this.forgetSent();
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                PartyFeed.this.transport.post("/party/share/stop", "{}");
                PartyFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        PartyFeed.this.sending = false;
                    }
                });
            }
        });
    }

    private void expire(long at) {
        boolean dropped = false;
        Iterator<Held> each = this.shares.values().iterator();
        while (each.hasNext()) {
            if (at - each.next().receivedAt <= 100000L) continue;
            each.remove();
            dropped = true;
        }
        if (dropped) {
            this.changed();
        }
    }

    static String dimension(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return DEFAULT_DIMENSION;
        }
        String clean = raw.trim().toLowerCase(Locale.ROOT);
        return PartyCodec.dimension(clean.indexOf(58) < 0 ? "minecraft:" + clean : clean);
    }

    private void send(long at, Me player) {
        String dimension;
        PartyCodec.Party party = this.party();
        if (this.sending || at < this.retryAt || party == null) {
            return;
        }
        if (!party.id.equals(this.sentParty)) {
            this.forgetSent();
            this.sentParty = party.id;
        }
        if ((dimension = PartyFeed.dimension(player.dimension())) == null) {
            return;
        }
        String server = player.server();
        String place = (server == null ? "" : server) + "|" + dimension;
        double x = player.x();
        double y = player.y();
        double z = player.z();
        boolean moved = this.sentPlace == null || !this.sentPlace.equals(place) || this.distance(x, y, z) > 1.0;
        boolean paced = at - this.sentAnyAt >= 2000L;
        boolean positionDue = moved && at - this.sentPositionAt >= 2000L || at - this.sentPositionAt >= 30000L;
        String inventory = null;
        if (paced && at - this.sentInventoryAt >= 3000L) {
            String current = this.sharing(PART_INVENTORY, OPTION_INVENTORY) ? PartyCodec.itemsJson(player.inventory()) : "[]";
            inventory = current.equals(this.sentInventory) ? null : current;
        }
        String shared = null;
        if (paced) {
            String current = this.sharing(PART_MARKS, OPTION_MARKS) ? PartyCodec.marksJson(player.marks()) : "[]";
            shared = current.equals(this.sentMarks) ? null : current;
        }
        String cooling = null;
        String coolingMarkNow = null;
        if (paced && !this.cooldownsRefused) {
            String mark;
            Map<String, Long> left = player.cooldowns();
            String string = mark = left == null ? null : PartyFeed.coolingMark(left, at);
            if (mark != null && !mark.equals(this.sentCooldowns)) {
                cooling = PartyCodec.cooldownsJson(left);
                coolingMarkNow = mark;
            }
        }
        if (!positionDue && inventory == null && shared == null && cooling == null) {
            return;
        }
        final String full = PartyCodec.shareBody(server, dimension, x, y, z, player.health(), player.maxHealth(), player.food(), inventory, shared, cooling);
        final String coolingNow = coolingMarkNow;
        final String sentPartyNow = party.id;
        final String placeNow = place;
        final double sx = x;
        final double sy = y;
        final double sz = z;
        final String inventoryNow = inventory;
        final String marksNow = shared;
        final long startedAt = at;
        this.sending = true;
        this.sentAnyAt = at;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                final HttpTransport.Reply reply = PartyFeed.this.transport.post("/party/share", full);
                PartyFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        PartyFeed.this.sending = false;
                        if (!sentPartyNow.equals(PartyFeed.this.sentParty)) {
                            return;
                        }
                        if (reply.success()) {
                            PartyFeed.this.sentPlace = placeNow;
                            PartyFeed.this.sentX = sx;
                            PartyFeed.this.sentY = sy;
                            PartyFeed.this.sentZ = sz;
                            PartyFeed.this.sentPositionAt = startedAt;
                            if (inventoryNow != null) {
                                PartyFeed.this.sentInventory = inventoryNow;
                                PartyFeed.this.sentInventoryAt = startedAt;
                            }
                            if (marksNow != null) {
                                PartyFeed.this.sentMarks = marksNow;
                            }
                            if (coolingNow != null) {
                                PartyFeed.this.sentCooldowns = coolingNow;
                            }
                            return;
                        }
                        if (coolingNow != null && reply.status() == 400) {
                            PartyFeed.this.cooldownsRefused = true;
                            return;
                        }
                        PartyFeed.this.retryAt = PartyFeed.this.now + 5000L;
                        if (reply.status() == 409) {
                            PartyFeed.this.nextPoll = 0L;
                        }
                    }
                });
            }
        });
    }

    static String coolingMark(Map<String, Long> left, long at) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, Long> each : left.entrySet()) {
            long millis = each.getValue() == null ? 0L : Math.max(0L, each.getValue());
            out.append(each.getKey()).append('@').append((at + millis) / 1000L).append(';');
        }
        return out.toString();
    }

    static long pollPace(boolean socketLive, boolean visible, boolean playingInParty) {
        if (socketLive) {
            return 600000L;
        }
        return visible || playingInParty ? 20000L : 120000L;
    }

    private boolean sharing(String part, String option) {
        return this.gate.allows(part) && this.gate.option(option);
    }

    private double distance(double x, double y, double z) {
        double dx = x - this.sentX;
        double dy = y - this.sentY;
        double dz = z - this.sentZ;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private void forgetSent() {
        this.sentParty = null;
        this.sentPlace = null;
        this.sentPositionAt = -4611686018427387904L;
        this.sentAnyAt = -4611686018427387904L;
        this.sentInventory = null;
        this.sentInventoryAt = -4611686018427387904L;
        this.sentMarks = null;
        this.sentCooldowns = null;
        this.retryAt = 0L;
    }

    private void load() {
        if (this.loading) {
            this.loadAgain = true;
            return;
        }
        this.loading = true;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = PartyFeed.this.transport.get("/party");
                final PartyCodec.State parsed = reply.success() ? PartyCodec.state(reply.body()) : null;
                final String failure = parsed == null ? PartyFeed.failure(reply, Lang.tr("party.error.load")) : null;
                PartyFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        PartyFeed.this.loading = false;
                        if (parsed != null) {
                            PartyFeed.this.apply(parsed);
                        }
                        PartyFeed.this.error = failure;
                        PartyFeed.this.changed();
                        if (PartyFeed.this.loadAgain) {
                            PartyFeed.this.loadAgain = false;
                            PartyFeed.this.load();
                        }
                    }
                });
            }
        });
    }

    private void apply(PartyCodec.State next) {
        PartyCodec.Party before = this.party();
        this.state = next;
        this.loaded = true;
        if (next.party == null) {
            this.shares.clear();
            this.forgetSent();
            return;
        }
        if (before == null || !before.id.equals(next.party.id)) {
            this.shares.clear();
            this.sharesWanted = true;
        }
        Iterator<String> each = this.shares.keySet().iterator();
        while (each.hasNext()) {
            if (next.party.member(each.next()) != null) continue;
            each.remove();
        }
    }

    private void loadShares() {
        if (this.sharesLoading) {
            return;
        }
        this.sharesLoading = true;
        this.sharesWanted = false;
        this.nextSharesPoll = this.now + 10000L;
        final PartyCodec.Party asked = this.party();
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply = PartyFeed.this.transport.get("/party/shared");
                final List<PartyCodec.Share> parsed = reply.success() ? PartyCodec.shares(reply.body()) : null;
                PartyFeed.this.later(new Runnable(){

                    @Override
                    public void run() {
                        PartyFeed.this.sharesLoading = false;
                        PartyCodec.Party current = PartyFeed.this.party();
                        if (parsed == null || current == null || asked == null || !current.id.equals(asked.id)) {
                            return;
                        }
                        for (PartyCodec.Share share : parsed) {
                            PartyFeed.this.take(share);
                        }
                    }
                });
            }
        });
    }

    private void later(Runnable task) {
        this.inbox.add(task);
    }

    private void changed() {
        ++this.version;
    }

    static boolean closedTo(HttpTransport.Reply reply) {
        if (reply.status() != 403) {
            return false;
        }
        String said = ServiceMessage.from(reply.body());
        return said == null || said.startsWith(TOKEN_REFUSED) || "Forbidden".equalsIgnoreCase(said);
    }

    static String failure(HttpTransport.Reply reply, String fallback) {
        if (reply.success()) {
            return null;
        }
        if (reply.status() == 0) {
            return Lang.tr("net.offline", fallback.toLowerCase(Locale.ROOT));
        }
        if (reply.status() == 401) {
            return Lang.tr("friends.error.login");
        }
        String said = ServiceMessage.from(reply.body());
        return said != null ? said : fallback + " (" + reply.status() + ")";
    }

    public static interface Transport {
        public HttpTransport.Reply get(String var1);

        public HttpTransport.Reply post(String var1, String var2);
    }

    public static interface SignedIn {
        public boolean signedIn();
    }

    public static interface Gate {
        public boolean active();

        public boolean allows(String var1);

        public boolean option(String var1);
    }

    private static final class Held {
        final PartyCodec.Share share;
        final long receivedAt;

        Held(PartyCodec.Share share, long receivedAt) {
            this.share = share;
            this.receivedAt = receivedAt;
        }
    }

    public static interface Done {
        public void done(String var1);
    }

    public static interface Coded {
        public void coded(String var1, String var2);
    }

    public static interface Me {
        public boolean inWorld();

        public String server();

        public String dimension();

        public double x();

        public double y();

        public double z();

        public float health();

        public float maxHealth();

        public int food();

        public List<PartyCodec.Item> inventory();

        public List<PartyCodec.Mark> marks();

        default public Map<String, Long> cooldowns() {
            return null;
        }
    }
}

