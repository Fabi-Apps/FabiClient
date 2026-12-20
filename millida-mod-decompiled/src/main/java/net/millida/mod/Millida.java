/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.UUID;
import net.millida.core.MillidaCore;
import net.millida.core.MillidaRuntime;
import net.millida.core.MillidaSettings;
import net.millida.core.SettingsFile;
import net.millida.core.animation.AnimationClip;
import net.millida.core.animation.EmoteSequence;
import net.millida.core.animation.ForeignAnimations;
import net.millida.core.cosmetics.CosmeticCatalog;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.Wardrobe;
import net.millida.core.platform.ClientBridge;
import net.millida.core.platform.Platform;
import net.millida.core.selftest.SelfTest;
import net.millida.core.skin.SkinTexture;
import net.millida.core.voice.VoiceHooks;
import net.millida.mod.combat.CombatGlue;
import net.millida.mod.cosmetics.CosmeticAssets;
import net.millida.mod.cosmetics.CosmeticMotion;
import net.millida.mod.emote.Emotes;
import net.millida.mod.hud.GameSoundOutput;
import net.millida.mod.mods.LoaderModConfigs;
import net.millida.mod.selftest.GameDriver;
import net.millida.mod.skin.SkinBridge;
import net.millida.mod.skin.TextureBridge;

public final class Millida {
    public static final String MOD_ID = "millida";
    private static MillidaRuntime runtime;
    private static Path configFile;
    private static TextureBridge textures;
    private static SkinBridge skins;
    private static CosmeticAssets assets;
    private static CosmeticMotion motion;
    private static Wardrobe wardrobe;
    private static CosmeticItem pendingEmote;
    private static long pendingEmoteUntil;
    private static long nextWardrobeSyncAt;
    static final long EMOTE_WAIT_MILLIS = 8000L;
    static final long WARDROBE_SYNC_MILLIS = 10000L;

    private Millida() {
    }

    public static void start(Platform host) {
        configFile = host.configFile();
        MillidaSettings settings = SettingsFile.load(host.configFile());
        Path gameDir = configFile != null && configFile.getParent() != null ? configFile.getParent().getParent() : null;
        settings.applyBridgeProperties(gameDir);
        settings.tokenFromEnvironment();
        nextWardrobeSyncAt = 0L;
        String tokenSource = System.getProperty("fabiclient.token") != null
            || System.getProperty("fabianclient.token") != null
            || System.getProperty("millida.token") != null
            ? " (property)"
            : (System.getenv("FABICLIENT_TOKEN") != null
                || System.getenv("FABIANCLIENT_TOKEN") != null
                || System.getenv("MILLIDA_TOKEN") != null
                ? " (env)"
                : "");
        host.logger().info("FabiClient: launcher session " + (settings.hasToken() ? "present" : "absent") + tokenSource);
        runtime = new MillidaRuntime(host, settings, new Bridge());
        textures = new TextureBridge(runtime.core());
        skins = new SkinBridge(runtime.core(), textures);
        assets = new CosmeticAssets(runtime.core(), textures);
        runtime.core().cosmeticsDrawn(assets::ready);
        motion = new CosmeticMotion();
        wardrobe = new Wardrobe(runtime.core());
        wardrobe.emotePlayer(new Wardrobe.EmotePlayer(){

            @Override
            public void play(CosmeticItem item) {
                Millida.playEmote(item);
            }

            @Override
            public void stop() {
                Millida.stopEmote();
            }
        });
        runtime.core().refreshCatalog();
        VoiceHooks.load(host.logger());
        GameSoundOutput.install();
        LoaderModConfigs.install();
        ForeignAnimations.yieldToEmotes(id -> Millida.settings().animationsEnabled() && Emotes.controller().isPlaying((UUID)id), host.logger());
        SettingsFile.save(host.configFile(), settings);
        runtime.announce();
    }

    public static void saveSettings() {
        if (configFile != null && runtime != null) {
            SettingsFile.save(configFile, runtime.settings());
        }
    }

    public static boolean started() {
        return runtime != null;
    }

    public static Platform platform() {
        return runtime.platform();
    }

    public static MillidaCore core() {
        return runtime.core();
    }

    public static MillidaSettings settings() {
        return runtime.settings();
    }

    public static TextureBridge textures() {
        return textures;
    }

    public static SkinBridge skins() {
        return skins;
    }

    public static CosmeticAssets assets() {
        return assets;
    }

    public static Wardrobe wardrobe() {
        return wardrobe;
    }

    public static CosmeticMotion motion() {
        return motion;
    }

    public static void tick() {
        if (runtime != null) {
            runtime.tick();
            long now = System.currentTimeMillis();
            if (wardrobe != null && wardrobe.owner() != null && now >= nextWardrobeSyncAt) {
                nextWardrobeSyncAt = now + WARDROBE_SYNC_MILLIS;
                wardrobe.sync();
            }
            Millida.startPendingEmote();
            CombatGlue.tick();
            if (SelfTest.active()) {
                runtime.selfTest(GameDriver.get());
            }
        }
    }

    public static void reload() {
        if (runtime != null) {
            nextWardrobeSyncAt = 0L;
            runtime.reload();
        }
    }

    public static void leftServer() {
        if (runtime != null) {
            runtime.leftServer();
        }
    }

    private static void stopEmote() {
        UUID id;
        pendingEmote = null;
        UUID uUID = id = wardrobe == null ? null : wardrobe.owner();
        if (id != null) {
            Emotes.stop(id);
        }
    }

    public static void stopEmoteNow() {
        Millida.stopEmote();
    }

    public static void playEmoteNow(CosmeticItem item) {
        Millida.playEmote(item);
    }

    private static void playEmote(CosmeticItem item) {
        pendingEmote = item;
        pendingEmoteUntil = System.currentTimeMillis() + 8000L;
        Millida.startPendingEmote();
    }

    private static void startPendingEmote() {
        Iterator<AnimationClip> iterator;
        AnimationClip clip;
        CosmeticItem item = pendingEmote;
        if (item == null) {
            return;
        }
        if (System.currentTimeMillis() > pendingEmoteUntil) {
            pendingEmote = null;
            return;
        }
        CosmeticAssets.Asset asset = assets.asset(item);
        if (asset == null) {
            return;
        }
        pendingEmote = null;
        AnimationClip animationClip = clip = item.animationId() == null ? null : asset.animations().get(item.animationId());
        if (clip == null && (iterator = asset.animations().values().iterator()).hasNext()) {
            AnimationClip first;
            clip = first = iterator.next();
        }
        Emotes.play(wardrobe.owner(), EmoteSequence.of(asset.animations(), clip), asset.skeleton(), item.id());
    }

    private static final class Bridge
    implements ClientBridge {
        private boolean warmed;

        private Bridge() {
        }

        @Override
        public void forgetPlayer(UUID player) {
            skins.forget(player);
            motion.forget(player);
        }

        @Override
        public void forgetEverything() {
            skins.forgetAll();
            textures.forgetAll();
            assets.clear();
            motion.clear();
        }

        @Override
        public void frame() {
            motion.frame();
            this.warmPreviews();
        }

        private void warmPreviews() {
            if (this.warmed || runtime == null || textures == null) {
                return;
            }
            CosmeticCatalog catalog = runtime.core().catalog();
            if (catalog.isEmpty()) {
                return;
            }
            this.warmed = true;
            ArrayList<SkinTexture> previews = new ArrayList<SkinTexture>();
            for (CosmeticItem item : catalog.all()) {
                if (item.previewUrl() == null) continue;
                previews.add(SkinTexture.remote(item.previewUrl()));
            }
            textures.warm(previews);
        }
    }
}

