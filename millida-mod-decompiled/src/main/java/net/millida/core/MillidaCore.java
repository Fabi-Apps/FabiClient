/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.function.Predicate;
import net.millida.core.MillidaSettings;
import net.millida.core.SettingsFile;
import net.millida.core.cache.TextureStore;
import net.millida.core.cache.TimedCache;
import net.millida.core.compat.SodiumDonation;
import net.millida.core.cosmetics.CapeRule;
import net.millida.core.cosmetics.CatalogStore;
import net.millida.core.cosmetics.ChannelCosmeticSource;
import net.millida.core.cosmetics.CosmeticCatalog;
import net.millida.core.cosmetics.CosmeticCodec;
import net.millida.core.cosmetics.CosmeticCover;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticService;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticSource;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.cosmetics.DevPlus;
import net.millida.core.cosmetics.Entitlements;
import net.millida.core.cosmetics.PlusStatus;
import net.millida.core.cosmetics.RemoteCosmeticSource;
import net.millida.core.http.HttpTransport;
import net.millida.core.http.UrlGuard;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.map.diorama.DioramaStore;
import net.millida.core.hud.media.LauncherMedia;
import net.millida.core.hud.media.Media;
import net.millida.core.hud.view.HubStore;
import net.millida.core.hud.visual.scene.WorldMemory;
import net.millida.core.identity.SessionProof;
import net.millida.core.integrity.ForeignPatches;
import net.millida.core.json.JsonValue;
import net.millida.core.model.GeometryMesh;
import net.millida.core.model.TextureFrames;
import net.millida.core.platform.ExitHooks;
import net.millida.core.platform.Platform;
import net.millida.core.realtime.CentrifugoClient;
import net.millida.core.realtime.ModTokenGrants;
import net.millida.core.realtime.RealtimeLink;
import net.millida.core.realtime.WebSocketClient;
import net.millida.core.skin.LocalSkinSource;
import net.millida.core.skin.PlayerIdentity;
import net.millida.core.skin.RemoteSkinSource;
import net.millida.core.skin.SkinCoverage;
import net.millida.core.skin.SkinLayout;
import net.millida.core.skin.SkinProfile;
import net.millida.core.skin.SkinResolver;
import net.millida.core.skin.SkinSource;
import net.millida.core.skin.TextureFetcher;
import net.millida.core.voice.VoiceController;
import net.millida.core.voice.VoiceService;
import net.millida.core.voice.session.TicketClient;
import net.millida.core.wardrobe.AccountWardrobeService;
import net.millida.core.wardrobe.Outfits;
import net.millida.core.waypoints.WaypointHooks;

public final class MillidaCore {
    static final long COSMETIC_REFRESH_MILLIS = 30000L;
    static final long ENTITLEMENT_REFRESH_MILLIS = 60000L;
    private final Platform platform;
    private final MillidaSettings settings;
    private final HttpTransport transport;
    private final SkinResolver skins;
    private final CosmeticService cosmetics;
    private final CosmeticCatalog catalog = new CosmeticCatalog();
    private final ChannelCosmeticSource channel = new ChannelCosmeticSource();
    private final RemoteCosmeticSource remoteCosmetics;
    private final TextureStore textures;
    private final Path modelCache;
    private final Set<String> modelsRefreshed = Collections.newSetFromMap(new ConcurrentHashMap());
    private final TextureFetcher textureFetcher;
    private final SkinCoverage skinCoverage = new SkinCoverage(this);
    private volatile CosmeticCover.Drawn cosmeticsDrawn = CosmeticCover.Drawn.ALWAYS;
    private final AccountWardrobeService account;
    private final Outfits.Store outfits;
    private volatile long entitlementsAt;
    private volatile PlusStatus plus = PlusStatus.UNKNOWN;
    private final String userAgent;
    private final boolean devPlus;
    private final RealtimeLink realtime;
    private VoiceService voice;
    private final TicketClient tickets;
    private final SessionProof sessionProof;
    private boolean realtimeStarted;
    private static final int HOSTING_TIMEOUT_MILLIS = 6000;
    private static final int HOSTING_ATTEMPTS = 2;
    private volatile String lastWalletLine;

    public MillidaCore(final Platform platform, final MillidaSettings settings) {
        Path configDir;
        this.platform = platform;
        this.settings = settings;
        CosmeticVisibility.get().settings(settings);
        Path dataRoot = platform.dataDir();
        this.devPlus = DevPlus.enabled(platform.development(), System.getProperty("millida.devPlus"));
        if (this.devPlus) {
            platform.logger().warn("FabiClient: PLUS is on for this development run (millida.devPlus)");
        }
        this.userAgent = "FabiClientMod/" + platform.modVersion() + " (" + platform.loaderName() + "; MC " + platform.gameVersion() + ")";
        this.transport = new HttpTransport(new UrlGuard(settings.textureHosts()), this.userAgent);
        this.transport.tokens(new HttpTransport.Tokens(){

            @Override
            public String token() {
                return settings.token();
            }
        });
        this.textures = new TextureStore(dataRoot.resolve("textures"));
        this.modelCache = dataRoot.resolve("models");
        this.textureFetcher = new TextureFetcher(this.transport, this.textures, SkinLayout.forGame(platform.gameVersion()));
        this.remoteCosmetics = new RemoteCosmeticSource(this.transport, settings.apiRoot(), new CatalogStore(dataRoot.resolve("cosmetics").resolve("catalog.cache"), platform.modVersion()));
        this.skins = new SkinResolver(MillidaCore.buildSkinSources(settings, dataRoot, this.transport), new TimedCache<UUID, SkinProfile>((long)settings.skinCacheMinutes() * 60000L, 512), platform.scheduler(), 120000L, settings.allowNameLookup());
        ArrayList<CosmeticSource> cosmeticSources = new ArrayList<CosmeticSource>(Arrays.asList(this.channel, this.remoteCosmetics));
        this.cosmetics = new CosmeticService(cosmeticSources, new TimedCache<UUID, CosmeticSet>(Math.min((long)settings.cosmeticCacheMinutes() * 60000L, 30000L), 512), platform.scheduler());
        for (SkinSource source : this.skins.sources()) {
            if (!(source instanceof RemoteSkinSource) || !"millida".equals(source.id())) continue;
            final RemoteSkinSource millida = (RemoteSkinSource)source;
            this.cosmetics.strangers(new Predicate<UUID>(){

                @Override
                public boolean test(UUID player) {
                    return millida.stranger(player);
                }
            });
        }
        this.realtime = new RealtimeLink(new RealtimeConsumer(), new TimedCache.Clock(){

            @Override
            public long millis() {
                return System.currentTimeMillis();
            }
        }, Math.random());
        this.cosmetics.live(new CosmeticService.Live(){

            @Override
            public boolean covers(UUID player) {
                return MillidaCore.this.realtime.covers(player);
            }

            @Override
            public boolean socketLive() {
                return MillidaCore.this.realtime.live(System.currentTimeMillis());
            }

            @Override
            public boolean recovered(UUID player) {
                return MillidaCore.this.realtime.recovered(player);
            }
        });
        this.account = new AccountWardrobeService(this.transport, settings.apiRoot(), new Executor(){

            @Override
            public void execute(Runnable task) {
                MillidaCore.this.submit(task);
            }
        }, new AccountWardrobeService.Changed(){

            @Override
            public void changed() {
            }
        });
        this.outfits = new Outfits.Store(dataRoot.resolve("outfits.json"));
        WorldMemory.root(dataRoot.resolve("world-memory"));
        DioramaStore.root(dataRoot.resolve("diorama-cache"));
        this.tickets = new TicketClient(this.transport, settings.apiRoot());
        this.sessionProof = new SessionProof(new SessionProof.Challenges(){

            @Override
            public String challenge() {
                return MillidaCore.this.tickets.challenge();
            }
        }, new SessionProof.Clock(){

            @Override
            public long millis() {
                return System.currentTimeMillis();
            }
        });
        Executor background = new Executor(){

            @Override
            public void execute(Runnable task) {
                MillidaCore.this.submit(task);
            }
        };
        Path configFile = platform.configFile();
        final Path sodiumConfig = configDir = configFile == null ? null : configFile.getParent();
        background.execute(new Runnable(){

            @Override
            public void run() {
                SodiumDonation.hide(sodiumConfig, SodiumDonation.present());
            }
        });
        HubStore.start(configDir, background);
        LauncherMedia media = LauncherMedia.fromEnvironment(this.userAgent);
        if (media != null) {
            Media.use(media);
            media.notices(new LauncherMedia.Notices(){

                @Override
                public void notice(String kind, String title, String detail, boolean positive) {
                    Hud hud = HudHooks.hud();
                    if (hud != null) {
                        hud.feed().launcher(kind, title, detail, positive);
                    }
                }
            });
            media.start();
        }
    }

    public void tickSocial(long now) {
        SodiumDonation.live();
    }

    public SessionProof sessionProof() {
        return this.sessionProof;
    }

    public AccountWardrobeService account() {
        return this.account;
    }

    public Outfits.Store outfits() {
        return this.outfits;
    }

    static List<SkinSource> buildSkinSources(MillidaSettings settings, Path dataRoot, HttpTransport transport) {
        ArrayList<SkinSource> sources = new ArrayList<SkinSource>();
        for (String raw : settings.sourceOrder()) {
            String id = raw.trim().toLowerCase(Locale.ROOT);
            if (id.equals("local")) {
                sources.add(new LocalSkinSource(dataRoot.resolve("local")));
                continue;
            }
            if (id.equals("millida")) {
                sources.add(RemoteSkinSource.millida(transport, settings.apiRoot()));
                continue;
            }
            if (id.equals("ely")) {
                sources.add(RemoteSkinSource.ely(transport));
                continue;
            }
            if (!id.equals("mojang")) continue;
            sources.add(RemoteSkinSource.mojang(transport));
        }
        return sources;
    }

    public Platform platform() {
        return this.platform;
    }

    public MillidaSettings settings() {
        return this.settings;
    }

    public HttpTransport transport() {
        return this.transport;
    }

    public SkinResolver skins() {
        return this.skins;
    }

    public CosmeticService cosmetics() {
        return this.cosmetics;
    }

    public CosmeticCatalog catalog() {
        return this.catalog;
    }

    public ChannelCosmeticSource channel() {
        return this.channel;
    }

    public TextureStore textures() {
        return this.textures;
    }

    public SkinCoverage skinCoverage() {
        return this.skinCoverage;
    }

    public CosmeticCover.Drawn cosmeticsDrawn() {
        return this.cosmeticsDrawn;
    }

    public void cosmeticsDrawn(CosmeticCover.Drawn drawn) {
        this.cosmeticsDrawn = drawn == null ? CosmeticCover.Drawn.ALWAYS : drawn;
    }

    public TextureFetcher textureFetcher() {
        return this.textureFetcher;
    }

    public int frames(CosmeticItem item, String variant, GeometryMesh mesh) {
        if (item == null) {
            return 1;
        }
        int declared = item.frames(variant);
        if (declared > 1) {
            return declared;
        }
        if (mesh == null) {
            return 1;
        }
        int[] size = this.textureFetcher.sizeOf(item.textureUrl(variant));
        if (size == null) {
            return 1;
        }
        return TextureFrames.of(size[0], size[1], mesh.textureWidth(), mesh.textureHeight());
    }

    public float textureWidthShare(CosmeticItem item, String variant, GeometryMesh mesh) {
        if (item == null || mesh == null) {
            return 1.0f;
        }
        int[] size = this.textureFetcher.sizeOf(item.textureUrl(variant));
        if (size == null) {
            return 1.0f;
        }
        return TextureFrames.widthShare(size[0], mesh.textureWidth());
    }

    public String assetJson(final String modelId) {
        final String cached = this.readModel(modelId);
        if (cached != null) {
            if (this.modelsRefreshed.add(modelId)) {
                this.submit(new Runnable(){

                    @Override
                    public void run() {
                        String fresh = MillidaCore.this.remoteCosmetics.assetJson(modelId);
                        if (fresh != null && !fresh.equals(cached)) {
                            MillidaCore.this.writeModel(modelId, fresh);
                        }
                    }
                });
            }
            return cached;
        }
        String fresh = this.remoteCosmetics.assetJson(modelId);
        if (fresh != null) {
            this.modelsRefreshed.add(modelId);
            this.writeModel(modelId, fresh);
        }
        return fresh;
    }

    private Path modelFile(String modelId) {
        return modelId == null || !modelId.matches("[A-Za-z0-9_.:-]{1,64}") ? null : this.modelCache.resolve(modelId.replace(':', '_') + ".json");
    }

    private String readModel(String modelId) {
        Path file = this.modelFile(modelId);
        try {
            return file != null && Files.isRegularFile(file, new LinkOption[0]) ? new String(Files.readAllBytes(file), StandardCharsets.UTF_8) : null;
        }
        catch (IOException unreadable) {
            return null;
        }
    }

    private void writeModel(String modelId, String json) {
        Path file = this.modelFile(modelId);
        if (file == null) {
            return;
        }
        try {
            Files.createDirectories(file.getParent(), new FileAttribute[0]);
            Path part = file.resolveSibling(file.getFileName() + ".part");
            Files.write(part, json.getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
            Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public boolean saveEquipped(String body) {
        return this.transport.postJson(this.settings.apiRoot() + "/cosmetics/worn", body, true) != null;
    }

    public CosmeticSet fetchWornByKey(String key) {
        return this.remoteCosmetics.fetchWorn(key);
    }

    public void submit(Runnable task) {
        this.platform.scheduler().runOffThread(task);
    }


    public synchronized VoiceService voiceService() {
        if (this.voice == null) {
            this.voice = new VoiceService(this.settings.voice(), this.platform.gameVersion(), new VoiceController.TokenCheck(){

                @Override
                public boolean hasToken() {
                    return MillidaCore.this.settings.hasToken();
                }
            }, this.tickets, this.sessionProof, new Executor(){

                @Override
                public void execute(Runnable task) {
                    MillidaCore.this.submit(task);
                }
            }, new Runnable(){

                @Override
                public void run() {
                    MillidaCore.this.submit(new Runnable(){

                        @Override
                        public void run() {
                            SettingsFile.save(MillidaCore.this.platform.configFile(), MillidaCore.this.settings);
                        }
                    });
                }
            });
        }
        return this.voice;
    }

    public RealtimeLink realtime() {
        return this.realtime;
    }

    public void tickRealtime(long now) {
        if (!this.realtimeStarted && this.settings.hasToken()) {
            this.realtimeStarted = true;
            this.startRealtime();
        }
        this.realtime.tick(now);
    }

    private void startRealtime() {
        final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(new ThreadFactory(){

            @Override
            public Thread newThread(Runnable task) {
                Thread thread = new Thread(task, "millida-realtime");
                thread.setDaemon(true);
                return thread;
            }
        });
        this.realtime.attach(new CentrifugoClient(new ModTokenGrants(this.transport, this.settings.apiRoot()), new CentrifugoClient.Opener(){

            @Override
            public WebSocketClient open(URI uri, WebSocketClient.Listener listener) throws IOException {
                return WebSocketClient.connect(uri, WebSocketClient.tls(), MillidaCore.this.userAgent, listener);
            }
        }, this.realtime, executor, this.platform.modVersion(), new Random(), this.platform.logger()));
        this.realtime.start();
        Runnable stopAll = new Runnable(){

            @Override
            public void run() {
                MillidaCore.this.realtime.stop();
                executor.shutdownNow();
            }
        };
        if (!ExitHooks.add("millida-realtime-stop", stopAll)) {
            stopAll.run();
        }
    }

    public void refreshCatalog() {
        this.submit(new Runnable(){

            @Override
            public void run() {
                List<CosmeticItem> items = MillidaCore.this.remoteCosmetics.catalog();
                if (!items.isEmpty()) {
                    MillidaCore.this.catalog.replaceAll(items);
                    MillidaCore.this.catalog.prices(MillidaCore.this.remoteCosmetics.prices());
                    MillidaCore.this.catalog.channels(MillidaCore.this.remoteCosmetics.channels());
                    MillidaCore.this.catalog.rarities(MillidaCore.this.remoteCosmetics.rarities());
                }
                MillidaCore.this.entitlementsNow();
            }
        });
    }

    public void refreshEntitlements() {
        this.entitlementsAt = System.currentTimeMillis();
        this.submit(new Runnable(){

            @Override
            public void run() {
                MillidaCore.this.entitlementsNow();
            }
        });
    }

    public void walletWanted() {
        if (this.settings.hasToken() && this.catalog.rubies() < 0) {
            this.refreshEntitlements();
        }
    }

    public void tickEntitlements(long now) {
        if (now - this.entitlementsAt < 60000L) {
            return;
        }
        if (this.catalog.isEmpty()) {
            this.entitlementsAt = now;
            this.refreshCatalog();
        } else if (this.settings.hasToken() && (!this.realtime.live(now) || this.catalog.rubies() < 0)) {
            this.refreshEntitlements();
        }
    }

    private void entitlementsNow() {
        PlusStatus status;
        int shards;
        int rubies;
        if (!this.settings.hasToken()) {
            return;
        }
        this.entitlementsAt = System.currentTimeMillis();
        Entitlements owned = this.remoteCosmetics.ownedOrNull();
        if (owned != null) {
            this.catalog.entitlements(owned);
        }
        if ((rubies = this.remoteCosmetics.rubies()) >= 0) {
            this.catalog.rubies(rubies);
        }
        if ((shards = this.remoteCosmetics.shards()) >= 0) {
            this.catalog.shards(shards);
        }
        int[] codes = this.remoteCosmetics.walletStatus();
        String line = "FabiClient wallet: rubies " + (rubies >= 0 ? "ok" : "failed") + " (" + codes[0] + "), shards " + (shards >= 0 ? "ok" : "failed") + " (" + codes[1] + ")";
        if (!line.equals(this.lastWalletLine)) {
            this.lastWalletLine = line;
            this.platform.logger().info(line);
        }
        if ((status = this.remoteCosmetics.plus()).known()) {
            this.plus = status;
        }
        if (this.devPlus || status.known()) {
            this.catalog.plusActive(this.devPlus || status.active());
        }
        if (status.known()) {
            Brand.status(status.active() && status.promo() == null, status.diamond());
        }
    }

    public boolean keyRejected() {
        return this.settings.hasToken() && this.remoteCosmetics.keyRejected();
    }

    public boolean devPlus() {
        return this.devPlus;
    }

    public PlusStatus plus() {
        if (ForeignPatches.present()) {
            return PlusStatus.UNKNOWN;
        }
        return this.devPlus ? DevPlus.status() : this.plus;
    }

    public void subscribePlus(final Subscribed done) {
        if (!this.settings.hasToken()) {
            done.done(null);
            return;
        }
        this.submit(new Runnable(){

            @Override
            public void run() {
                done.done(MillidaCore.this.remoteCosmetics.subscribePlus());
            }
        });
    }

    public void buyAll(List<CosmeticItem> items, Bought done) {
        this.buyAll(items, null, done);
    }

    public void buyAll(List<CosmeticItem> items, List<String> codes, final Bought done) {
        if (items == null || items.isEmpty() || !this.settings.hasToken()) {
            done.done(items == null ? new ArrayList<CosmeticItem>() : new ArrayList<CosmeticItem>(items));
            return;
        }
        final ArrayList<CosmeticItem> copy = new ArrayList<CosmeticItem>(items);
        final ArrayList<String> codeCopy = codes == null || codes.size() != items.size() ? null : new ArrayList<String>(codes);
        this.submit(new Runnable(){

            @Override
            public void run() {
                ArrayList<CosmeticItem> failed = new ArrayList<CosmeticItem>();
                for (int i = 0; i < copy.size(); ++i) {
                    CosmeticItem item = (CosmeticItem)copy.get(i);
                    int left = MillidaCore.this.remoteCosmetics.buy(codeCopy == null ? item.id() : (String)codeCopy.get(i));
                    if (left >= 0) {
                        MillidaCore.this.catalog.rubies(left);
                        continue;
                    }
                    failed.add(item);
                }
                Entitlements owned = MillidaCore.this.remoteCosmetics.ownedOrNull();
                if (owned != null) {
                    MillidaCore.this.catalog.entitlements(owned);
                }
                done.done(failed);
            }
        });
    }

    public void buy(final CosmeticItem item, final Runnable done) {
        if (item == null || !this.settings.hasToken()) {
            return;
        }
        this.submit(new Runnable(){

            @Override
            public void run() {
                int left = MillidaCore.this.remoteCosmetics.buy(item.id());
                if (left >= 0) {
                    MillidaCore.this.catalog.rubies(left);
                    Entitlements owned = MillidaCore.this.remoteCosmetics.ownedOrNull();
                    if (owned != null) {
                        MillidaCore.this.catalog.entitlements(owned);
                    }
                }
                if (done != null) {
                    done.run();
                }
            }
        });
    }

    public boolean hidesRegularCape(UUID player) {
        return player != null && this.settings.cosmeticsEnabled() && !CosmeticVisibility.get().hidden(player) && CapeRule.hidesRegularCape(this.cosmetics.peek(player), System.currentTimeMillis());
    }

    public void forget(UUID player) {
        this.skins.invalidate(player);
        this.cosmetics.invalidate(player);
        this.channel.forget(player);
    }

    public void forgetAll() {
        CosmeticVisibility.get().forgetCombat();
        this.skins.invalidateAll();
        this.cosmetics.invalidateAll();
        this.skinCoverage.clear();
    }

    public SkinProfile resolveNow(PlayerIdentity identity) {
        return this.skins.collect(identity);
    }

    private final class RealtimeConsumer
    implements RealtimeLink.Consumer {
        private RealtimeConsumer() {
        }

        @Override
        public void account() {
            MillidaCore.this.refreshEntitlements();
        }

        @Override
        public void duo(JsonValue data, long receivedAt) {
        }

        @Override
        public void equip(UUID player, JsonValue data) {
        }

        @Override
        public void caughtUp() {
            MillidaCore.this.refreshEntitlements();
            MillidaCore.this.cosmetics.refreshWatched();
        }

        @Override
        public List<UUID> watched(long now, int limit) {
            return MillidaCore.this.cosmetics.watched(now, limit);
        }
    }

    private final class SocialChannels
    implements RealtimeLink.Extension {
        private SocialChannels() {
        }

        @Override
        public Set<String> channels(long now) {
            return new java.util.HashSet<String>();
        }

        @Override
        public void publication(String channel, JsonValue data) {
        }

        @Override
        public void personal(String type, JsonValue data) {
        }

        @Override
        public void caughtUp() {
        }
    }

    public static interface Subscribed {
        public void done(String var1);
    }

    public static interface Bought {
        public void done(List<CosmeticItem> var1);
    }
}

