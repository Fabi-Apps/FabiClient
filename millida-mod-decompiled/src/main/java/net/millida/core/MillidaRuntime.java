/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core;

import java.io.File;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import net.millida.core.MillidaCore;
import net.millida.core.MillidaSettings;
import net.millida.core.SettingsFile;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hosting.HostingPanel;
import net.millida.core.http.HttpTransport;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.cloud.CloudConfigs;
import net.millida.core.i18n.Lang;
import net.millida.core.identity.PlayedProfileReporter;
import net.millida.core.identity.SessionProof;
import net.millida.core.integrity.ForeignPatches;
import net.millida.core.milli.MilliApi;
import net.millida.core.milli.MilliHooks;
import net.millida.core.party.PartyDemo;
import net.millida.core.party.PartyFeed;
import net.millida.core.platform.ClientBridge;
import net.millida.core.platform.Platform;
import net.millida.core.selftest.SelfTest;
import net.millida.core.selftest.SelfTestDriver;
import net.millida.core.selftest.SelfTestRun;
import net.millida.core.skin.PlayerIdentity;
import net.millida.core.skin.SkinResolver;
import net.millida.core.telemetry.BridgeInfo;
import net.millida.core.telemetry.LoaderInfo;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.core.telemetry.TelemetrySender;
import net.millida.core.ui.FeaturedEvents;
import net.millida.core.voice.VoiceHooks;
import net.millida.core.voice.VoiceWorld;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.web.WebHandoff;

public final class MillidaRuntime {
    public static final String MOD_ID = "millida";
    private final Platform platform;
    private final MillidaSettings settings;
    private final MillidaCore core;
    private final ClientBridge bridge;
    private final TelemetrySender telemetry;
    private SelfTestRun selfTest;

    public MillidaRuntime(final Platform platform, final MillidaSettings settings, final ClientBridge bridge) {
        this.platform = platform;
        this.settings = settings;
        this.bridge = bridge;
        List<String> foreign = ForeignPatches.settle();
        if (!foreign.isEmpty()) {
            platform.logger().warn("Millida: cosmetics and PLUS are off for this session, another mod patches " + String.join((CharSequence)", ", foreign));
            ModTelemetry.fact("foreign_patch", String.join((CharSequence)",", foreign));
        }
        this.core = new MillidaCore(platform, settings);
        this.telemetry = new TelemetrySender(platform, settings);
        BridgeInfo.reportFacts();
        Lang.source(new Lang.Source(){

            @Override
            public String code() {
                return platform.language();
            }
        });
        HudHooks.start(settings, new Runnable(){

            @Override
            public void run() {
                SettingsFile.save(platform.configFile(), settings);
            }
        }, platform.logger());
        final MillidaCore started = this.core;
        Hud hudNow = HudHooks.hud();
        if (hudNow != null) {
            hudNow.promo(new Callable<Long>(){

                @Override
                public Long call() {
                    return started.plus().promoLeft(System.currentTimeMillis());
                }
            });
            hudNow.plus(new Callable<Boolean>(){

                @Override
                public Boolean call() {
                    return started.plus().active();
                }
            });
        }
        final HttpTransport handoffTransport = started.transport();
        WebHandoff.use(new WebHandoff.Issuer(){

            @Override
            public String issue() {
                HttpTransport.Reply reply = handoffTransport.postJsonReply(settings.apiRoot() + "/auth/web-handoff", "{}", true);
                return reply.success() ? reply.body() : null;
            }
        }, new Executor(){

            @Override
            public void execute(Runnable task) {
                platform.scheduler().runOffThread(task);
            }
        }, platform.modVersion());
        Path configFolder = platform.configFile() == null ? null : platform.configFile().getParent();
        final HttpTransport milliTransport = new HttpTransport(handoffTransport.guard(), "MillidaMod/" + platform.modVersion() + " (" + platform.loaderName() + "; MC " + platform.gameVersion() + ")", 45000, 1);
        milliTransport.tokens(new HttpTransport.Tokens(){

            @Override
            public String token() {
                return settings.token();
            }
        });
        MilliHooks.start(new MilliApi.Transport(){

            @Override
            public HttpTransport.Reply get(String path) {
                return milliTransport.getTextSignedReply(settings.apiRoot() + path);
            }

            @Override
            public HttpTransport.Reply post(String path, String body) {
                return milliTransport.postJsonReply(settings.apiRoot() + path, body, true);
            }
        }, new Executor(){

            @Override
            public void execute(Runnable task) {
                platform.scheduler().runOffThread(task);
            }
        }, platform.logger(), platform.gameVersion(), platform.loaderName(), platform.modVersion(), configFolder == null ? null : configFolder.getParent());
        HudHooks.sources(new HudHooks.Sources(){

            @Override
            public FriendsFeed friends() {
                return started.friends();
            }

            @Override
            public CloudConfigs clouds() {
                return started.cloudConfigs();
            }

            @Override
            public PartyFeed party() {
                PartyFeed demo = PartyDemo.feed();
                return demo != null ? demo : started.party();
            }

            @Override
            public String serverAddress() {
                return VoiceHooks.serverAddress();
            }

            @Override
            public String gameVersion() {
                return platform.gameVersion();
            }

            @Override
            public HostingPanel hosting() {
                return started.hosting();
            }

            @Override
            public String loaderName() {
                return platform.loaderName();
            }

            @Override
            public File gameDir() {
                Path config = platform.configFile();
                Path configDir = config == null ? null : config.getParent();
                Path game = configDir == null ? null : configDir.getParent();
                return game == null ? null : game.toFile();
            }

            @Override
            public String worldFolder() {
                return platform.worldFolder();
            }

            @Override
            public boolean quitGame() {
                return platform.quitGame();
            }

            @Override
            public int rubies() {
                return started.catalog().rubies();
            }

            @Override
            public int shards() {
                return started.catalog().shards();
            }

            @Override
            public void refreshWallet() {
                started.walletWanted();
            }
        });
        WaypointHooks.layer(new WaypointHooks.Layer(){

            @Override
            public List<Waypoint> marks(String scope) {
                return started.party().layer(scope);
            }
        });
        WaypointHooks.start(platform.configFile().getParent(), new Executor(){

            @Override
            public void execute(Runnable task) {
                platform.scheduler().runOffThread(task);
            }
        });
        this.telemetry.closeOnShutdown();
        if (SelfTest.active()) {
            final TelemetrySender sender = this.telemetry;
            SelfTest.beforeQuit(new Runnable(){

                @Override
                public void run() {
                    sender.close();
                }
            });
        }
        final PlayedProfileReporter played = this.core.playedProfiles();
        final SessionProof proof = this.core.sessionProof();
        VoiceHooks.onJoined(new VoiceHooks.Joined(){

            @Override
            public void joined(final VoiceWorld world) {
                proof.connected(world.serverAddress() + "|" + world.localPlayerUuid());
                FeaturedEvents.client().connected(world.serverAddress(), System.currentTimeMillis());
                played.joined(world.localPlayerUuid(), world.localPlayerName(), new SessionProof.Session(){

                    @Override
                    public boolean join(String serverId) {
                        return world.joinSession(serverId);
                    }
                });
            }
        });
        this.core.skins().onResolved(new SkinResolver.Listener(){

            @Override
            public void resolved(PlayerIdentity identity) {
                bridge.forgetPlayer(identity.uuid());
            }
        });
    }

    public void announce() {
        this.platform.logger().info("Millida " + this.platform.modVersion() + " on " + this.platform.loaderName() + " for " + this.platform.gameVersion() + ": skins " + (this.settings.skinsEnabled() ? "on" : "off") + ", cosmetics " + (this.settings.cosmeticsEnabled() ? "on" : "off") + ", session stats " + (TelemetrySender.enabled(this.settings) ? "on" : "off"));
    }

    public Platform platform() {
        return this.platform;
    }

    public MillidaCore core() {
        return this.core;
    }

    public MillidaSettings settings() {
        return this.settings;
    }

    public void tick() {
        this.bridge.frame();
        this.core.cosmetics().tick();
        long now = System.currentTimeMillis();
        this.core.tickRealtime(now);
        this.core.tickSocial(now);
        this.core.tickEntitlements(now);
        Hud hud = HudHooks.hud();
        if (hud != null) {
            WaypointHooks.tick(hud.game(), now);
        }
        HudHooks.featureControlTick(now);
        VoiceHooks.tick();
        this.telemetry.tick(now);
    }

    public void selfTest(SelfTestDriver driver) {
        if (!SelfTest.active() || driver == null) {
            return;
        }
        if (this.selfTest == null) {
            LinkedHashMap<String, Object> version = new LinkedHashMap<String, Object>();
            version.put("mod", this.platform.modVersion());
            version.put("mc", this.platform.gameVersion());
            version.put("loader", this.platform.loaderName());
            version.put("loaderVersion", LoaderInfo.version(this.platform.loaderName()));
            version.put("bridge", BridgeInfo.id(this.platform.loaderName(), this.platform.gameVersion()));
            version.put("java", System.getProperty("java.version"));
            version.put("os", LoaderInfo.os());
            version.put("telemetry", TelemetrySender.enabled(this.settings));
            version.put("apiRoot", this.settings.apiRoot());
            this.selfTest = new SelfTestRun(this.core, driver, version);
        }
        this.selfTest.tick(System.currentTimeMillis());
    }

    public void reload() {
        this.core.forgetAll();
        this.bridge.forgetEverything();
        this.core.refreshCatalog();
    }

    public void leftServer() {
        this.core.sessionProof().disconnected();
        VoiceHooks.onLeave();
        HudHooks.leftServer();
        this.core.channel().connected(false);
        this.core.forgetAll();
        this.bridge.forgetEverything();
    }

    public void forget(UUID player) {
        this.core.forget(player);
        this.bridge.forgetPlayer(player);
    }
}

