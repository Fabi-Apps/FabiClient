/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.class_12079$class_10726
 *  net.minecraft.class_2960
 *  net.minecraft.class_7920
 *  net.minecraft.class_8685
 *  net.minecraft.class_8685$class_11892
 */
package net.millida.mod.skin;

import com.mojang.authlib.GameProfile;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.MillidaCore;
import net.millida.core.animation.EmoteController;
import net.millida.core.cosmetics.CosmeticCover;
import net.millida.core.skin.FirstPersonArms;
import net.millida.core.skin.PlayerIdentity;
import net.millida.core.skin.SkinModel;
import net.millida.core.skin.SkinProfile;
import net.millida.core.skin.SkinTexture;
import net.millida.mod.emote.Emotes;
import net.millida.mod.skin.MaskedSkins;
import net.millida.mod.skin.TextureBridge;
import net.minecraft.class_12079;
import net.minecraft.class_2960;
import net.minecraft.class_7920;
import net.minecraft.class_8685;

public final class SkinBridge {
    private final MillidaCore core;
    private final TextureBridge textures;
    private final Map<UUID, class_8685.class_11892> overrides = new ConcurrentHashMap<UUID, class_8685.class_11892>();
    private final Map<UUID, String> cutFor = new ConcurrentHashMap<UUID, String>();
    private final MaskedSkins masked;

    public SkinBridge(MillidaCore core, TextureBridge textures) {
        this.core = core;
        this.textures = textures;
        this.masked = new MaskedSkins(core, textures);
    }

    public void forget(UUID player) {
        if (player != null) {
            this.overrides.remove(player);
            this.cutFor.remove(player);
        }
    }

    public class_2960 handSkin(class_2960 skin) {
        SkinTexture source = this.masked.sourceOf(skin);
        class_2960 plain = source == null ? null : this.textures.lookup(source);
        return FirstPersonArms.skinInHand(skin, plain, false);
    }

    public void forgetAll() {
        this.overrides.clear();
        this.cutFor.clear();
        this.masked.clear();
    }

    public class_8685 apply(GameProfile profile, class_8685 vanilla) {
        if (profile == null || profile.id() == null) {
            return vanilla;
        }
        class_8685.class_11892 override = this.overrides.get(profile.id());
        if (override != null && this.outfitChanged(profile.id())) {
            this.overrides.remove(profile.id());
            override = null;
        }
        if (override == null && (override = this.build(profile)) == null) {
            return vanilla;
        }
        return override == class_8685.class_11892.field_63029 ? vanilla : vanilla.method_74883(override);
    }

    private class_8685.class_11892 build(GameProfile profile) {
        Optional model;
        PlayerIdentity identity = new PlayerIdentity(profile.id(), profile.name());
        SkinProfile resolved = this.core.skins().peek(identity);
        if (resolved == null) {
            return null;
        }
        List<String> masks = this.maskUrls(profile, resolved);
        Optional<class_12079.class_10726> body = this.maskedAsset(profile, resolved, masks);
        if (body == null) {
            return null;
        }
        Optional<class_12079.class_10726> cape = this.asset(this.core.settings().capesEnabled() ? resolved.cape() : null);
        Optional<class_12079.class_10726> elytra = this.asset(this.core.settings().capesEnabled() ? resolved.elytra() : null);
        Optional<Object> optional = model = resolved.model() == null ? Optional.empty() : Optional.of(SkinBridge.toSkinType(resolved.model()));
        if (this.stillLoading(resolved)) {
            return null;
        }
        class_8685.class_11892 override = body.isEmpty() && cape.isEmpty() && elytra.isEmpty() && model.isEmpty() ? class_8685.class_11892.field_63029 : class_8685.class_11892.method_74885(body, cape, elytra, model);
        this.overrides.put(profile.id(), override);
        return override;
    }

    private Optional<class_12079.class_10726> maskedAsset(GameProfile profile, SkinProfile resolved, List<String> masks) {
        this.cutFor.put(profile.id(), SkinBridge.outfitKey(masks));
        if (!this.core.settings().skinsEnabled()) {
            return Optional.empty();
        }
        class_2960 cut = this.masked.lookup(resolved.skin(), masks);
        if (cut != null) {
            return Optional.of(SkinBridge.assetOf(cut));
        }
        return this.masked.building(resolved.skin(), masks) ? null : this.asset(resolved.skin());
    }

    private List<String> maskUrls(GameProfile profile, SkinProfile resolved) {
        if (!this.core.settings().cosmeticsEnabled()) {
            return Collections.emptyList();
        }
        return CosmeticCover.maskUrls(this.core.catalog(), this.core.cosmetics().peek(profile.id()), resolved.model() == SkinModel.SLIM, this.playingEmote(profile.id()), this.core.cosmeticsDrawn());
    }

    private boolean outfitChanged(UUID player) {
        String known = this.cutFor.get(player);
        String now = SkinBridge.outfitKey(CosmeticCover.maskUrls(this.core.catalog(), this.core.cosmetics().peek(player), false, this.playingEmote(player), this.core.cosmeticsDrawn()));
        String nowSlim = SkinBridge.outfitKey(CosmeticCover.maskUrls(this.core.catalog(), this.core.cosmetics().peek(player), true, this.playingEmote(player), this.core.cosmeticsDrawn()));
        return known != null && !known.equals(now) && !known.equals(nowSlim);
    }

    static String outfitKey(List<String> masks) {
        StringBuilder key = new StringBuilder();
        for (String mask : masks) {
            key.append(mask).append('|');
        }
        return key.toString();
    }

    private boolean stillLoading(SkinProfile profile) {
        return this.waiting(profile.skin()) || this.waiting(profile.cape()) || this.waiting(profile.elytra());
    }

    private boolean waiting(SkinTexture texture) {
        return texture != null && this.textures.lookup(texture) == null && !this.textures.failed(texture);
    }

    private Optional<class_12079.class_10726> asset(SkinTexture texture) {
        if (texture == null) {
            return Optional.empty();
        }
        class_2960 id = this.textures.lookup(texture);
        return id == null ? Optional.empty() : Optional.of(SkinBridge.assetOf(id));
    }

    static class_12079.class_10726 assetOf(class_2960 id) {
        return new class_12079.class_10726(id, id);
    }

    static class_7920 toSkinType(SkinModel model) {
        return model == SkinModel.SLIM ? class_7920.field_41122 : class_7920.field_41123;
    }

    private String playingEmote(UUID player) {
        if (player == null || !this.core.settings().animationsEnabled()) {
            return null;
        }
        EmoteController.Playing emote = Emotes.controller().current(player);
        return emote == null ? null : emote.itemId();
    }
}

