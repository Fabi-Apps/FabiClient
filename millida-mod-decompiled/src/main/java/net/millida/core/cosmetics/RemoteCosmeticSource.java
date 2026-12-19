/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.millida.core.cosmetics.CatalogStore;
import net.millida.core.cosmetics.CosmeticCodec;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticSource;
import net.millida.core.cosmetics.Entitlements;
import net.millida.core.cosmetics.PlusStatus;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class RemoteCosmeticSource
implements CosmeticSource {
    public static final int MAX_BATCH = 64;
    static final int REMEMBERED_BATCHES = 8;
    static final int UNAUTHORIZED = 401;
    private final HttpTransport transport;
    private final Equipped equipped;
    private final Map<String, Answered> answered = new LinkedHashMap<String, Answered>(16, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Answered> eldest) {
            return this.size() > 8;
        }
    };
    private volatile Map<String, Integer> lastPrices = Collections.emptyMap();
    private volatile Map<String, String> lastChannels = Collections.emptyMap();
    private volatile Map<String, String> lastRarities = Collections.emptyMap();
    private final String apiRoot;
    private final CatalogStore catalogStore;
    private volatile boolean keyRejected;
    private volatile int lastWalletStatus = -1;
    private volatile int lastShardsStatus = -1;

    public RemoteCosmeticSource(HttpTransport transport, String apiRoot) {
        this(transport, apiRoot, (CatalogStore)null);
    }

    public RemoteCosmeticSource(final HttpTransport transport, String apiRoot, CatalogStore catalogStore) {
        this(transport, apiRoot, catalogStore, new Equipped(){

            @Override
            public HttpTransport.Reply post(String url, String body, String ifNoneMatch) {
                return transport.postJsonConditional(url, body, ifNoneMatch);
            }
        });
    }

    RemoteCosmeticSource(HttpTransport transport, String apiRoot, Equipped equipped) {
        this(transport, apiRoot, null, equipped);
    }

    private RemoteCosmeticSource(HttpTransport transport, String apiRoot, CatalogStore catalogStore, Equipped equipped) {
        this.transport = transport;
        this.apiRoot = RemoteCosmeticSource.strip(apiRoot);
        this.catalogStore = catalogStore;
        this.equipped = equipped;
    }

    @Override
    public String id() {
        return "millida-api";
    }

    @Override
    public boolean available() {
        return true;
    }

    @Override
    public Map<UUID, CosmeticSet> fetch(List<UUID> players) {
        String body;
        if (players.isEmpty()) {
            return Collections.emptyMap();
        }
        ArrayList<UUID> batch = new ArrayList<UUID>(players.size() > 64 ? players.subList(0, 64) : players);
        Collections.sort(batch);
        String url = this.apiRoot + "/cosmetics/equipped";
        String request = CosmeticCodec.equippedRequest(batch);
        String key = url + '\n' + request;
        Answered before = this.remembered(key);
        HttpTransport.Reply reply = this.equipped.post(url, request, before == null ? null : before.etag);
        if (reply.status() == 304 && before != null) {
            return before.sets;
        }
        String string = body = reply.success() ? reply.body() : null;
        if (body == null) {
            throw new IllegalStateException("cosmetics service did not answer");
        }
        Map<UUID, CosmeticSet> sets = CosmeticCodec.parseEquipped(body);
        this.remember(key, reply.etag(), sets);
        return sets;
    }

    public CosmeticSet fetchWorn(String key) {
        if (key == null || key.trim().isEmpty()) {
            return null;
        }
        String encoded;
        try {
            encoded = URLEncoder.encode(key.trim(), "UTF-8");
        }
        catch (UnsupportedEncodingException impossible) {
            return null;
        }
        HttpTransport.Reply reply = this.transport.getTextReply(this.apiRoot + "/cosmetics/worn?key=" + encoded);
        if (!reply.success() || reply.body() == null) {
            return null;
        }
        JsonValue root = Json.parse(reply.body());
        if (!root.isObject()) {
            return null;
        }
        JsonValue updatedAt = root.get("updatedAt");
        boolean hasUpdate = (updatedAt.isString() && !updatedAt.asString("").trim().isEmpty())
                || (updatedAt.isNumber() && updatedAt.asDouble(0.0) > 0.0);
        if (!hasUpdate) {
            return null;
        }
        return CosmeticCodec.parseSet(root.get("items"));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private Answered remembered(String key) {
        Map<String, Answered> map = this.answered;
        synchronized (map) {
            return this.answered.get(key);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void remember(String key, String etag, Map<UUID, CosmeticSet> sets) {
        Map<String, Answered> map = this.answered;
        synchronized (map) {
            if (etag == null || etag.isEmpty()) {
                this.answered.remove(key);
            } else {
                this.answered.put(key, new Answered(etag, sets));
            }
        }
    }

    public List<CosmeticItem> catalog() {
        String url = this.apiRoot + "/cosmetics/catalog";
        CatalogStore.Entry kept = this.catalogStore == null ? null : this.catalogStore.read(url);
        HttpTransport.Reply reply = this.transport.getTextConditional(url, kept == null ? null : kept.etag);
        boolean unchanged = kept != null && reply.status() == 304;
        String body = unchanged ? kept.body : (reply.success() ? reply.body() : null);
        if (body == null) {
            return Collections.emptyList();
        }
        this.lastPrices = CosmeticCodec.parsePrices(body);
        this.lastChannels = CosmeticCodec.parseChannels(body);
        this.lastRarities = CosmeticCodec.parseRarities(body);
        List<CosmeticItem> items = CosmeticCodec.parseCatalog(body);
        if (this.catalogStore != null && !unchanged && !items.isEmpty()) {
            this.catalogStore.write(url, reply.etag(), body);
        }
        return items;
    }

    public Map<String, Integer> prices() {
        return this.lastPrices;
    }

    public Map<String, String> rarities() {
        return this.lastRarities;
    }

    public Map<String, String> channels() {
        return this.lastChannels;
    }

    public int rubies() {
        HttpTransport.Reply reply = this.transport.getTextSignedReply(this.apiRoot + "/rubies/balance");
        this.lastWalletStatus = reply.status();
        if (!reply.success() || reply.body() == null) {
            return -1;
        }
        return Json.parse(reply.body()).get("balance").asInt(-1);
    }

    public int shards() {
        HttpTransport.Reply reply = this.transport.getTextSignedReply(this.apiRoot + "/rubies/shards");
        this.lastShardsStatus = reply.status();
        return RemoteCosmeticSource.shardsOf(reply.success() ? reply.body() : null);
    }

    public int[] walletStatus() {
        return new int[]{this.lastWalletStatus, this.lastShardsStatus};
    }

    static int shardsOf(String body) {
        if (body == null) {
            return -1;
        }
        return Json.parse(body).get("shards").asInt(-1);
    }

    public int buy(String code) {
        if (code == null || code.trim().isEmpty()) {
            return -1;
        }
        String body = this.transport.postJson(this.apiRoot + "/rubies/shop/buy", RemoteCosmeticSource.buyRequest(code), true);
        if (body == null) {
            return -1;
        }
        return Json.parse(body).get("balance").asInt(-1);
    }

    static String buyRequest(String code) {
        return "{\"code\":\"" + Json.escape(code.trim()) + "\",\"source\":\"wardrobe\"}";
    }

    public Entitlements ownedOrNull() {
        HttpTransport.Reply reply = this.transport.getTextSignedReply(this.apiRoot + "/cosmetics/owned");
        this.keyRejected = RemoteCosmeticSource.keyRejected(this.keyRejected, reply);
        return reply.success() ? Entitlements.parse(reply.body()) : null;
    }

    public boolean keyRejected() {
        return this.keyRejected;
    }

    static boolean keyRejected(boolean before, HttpTransport.Reply reply) {
        if (reply.status() == 401) {
            return true;
        }
        return !reply.success() && before;
    }

    public PlusStatus plus() {
        HttpTransport.Reply reply = this.transport.getTextSignedReply(this.apiRoot + "/launcher/plus");
        if (reply == null || !reply.success()) {
            return PlusStatus.UNKNOWN;
        }
        return PlusStatus.parse(reply.body(), reply.serverDate(), System.currentTimeMillis());
    }

    public String subscribePlus() {
        String body = this.transport.postJson(this.apiRoot + "/launcher/plus/subscribe", "{}", true);
        if (body == null) {
            return null;
        }
        String url = Json.parse(body).get("paymentUrl").asString(null);
        return url != null && url.startsWith("https://") ? url : null;
    }

    public String assetJson(String modelId) {
        if (modelId == null || !modelId.matches("[A-Za-z0-9_.:-]{1,64}")) {
            return null;
        }
        return this.transport.getTextSigned(this.apiRoot + "/cosmetics/models/" + modelId);
    }

    static String strip(String root) {
        String value;
        String string = value = root == null ? "" : root.trim();
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    static interface Equipped {
        public HttpTransport.Reply post(String var1, String var2, String var3);
    }

    private static final class Answered {
        final String etag;
        final Map<UUID, CosmeticSet> sets;

        Answered(String etag, Map<UUID, CosmeticSet> sets) {
            this.etag = etag;
            this.sets = sets;
        }
    }
}

