/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.EquippedCosmetic;
import net.millida.core.cosmetics.Wardrobe;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.WardrobeSource;
import net.millida.core.wardrobe.AccountWardrobe;
import net.millida.core.wardrobe.AccountWardrobeService;
import net.millida.core.wardrobe.Outfits;
import net.millida.core.wardrobe.Rarity;

final class WdTiles {
    static final String SKINS_URL = "https://fabiapps.us.ci/skins";
    private final WardrobeSource source;
    private final MenuApp app;

    WdTiles(MenuApp app, WardrobeSource source) {
        this.app = app;
        this.source = source;
    }

    private String t(String key) {
        return MenuLang.text(key);
    }

    private boolean signedIn() {
        return this.source.core().settings().hasToken();
    }

    List<Tile> skins() {
        ArrayList<Tile> out = new ArrayList<Tile>();
        if (this.signedIn()) {
            final AccountWardrobeService account = this.source.core().account();
            String active = account.activeSkinUrl();
            for (final AccountWardrobe.Skin skin : account.skins()) {
                Tile tile = new Tile();
                tile.name = skin.name;
                tile.pictureUrl = skin.url + "#millida-front";
                tile.on = skin.url.equals(active);
                tile.loading = ("skin:" + skin.id).equals(account.busy());
                tile.status = tile.on ? this.t("wd.worn") : (skin.slim ? this.t("wd.slim") : this.t("wd.classic_arms"));
                tile.aspect = 0.5f;
                tile.click = new Runnable(){

                    @Override
                    public void run() {
                        if (skin.url.equals(account.activeSkinUrl())) {
                            return;
                        }
                        account.wearSkin(skin, new AccountWardrobeService.Done(){

                            @Override
                            public void done(boolean ok) {
                                WdTiles.this.skinChanged(ok, WdTiles.this.t("wd.skin_on") + " " + skin.name, WdTiles.this.t("wd.skin_failed"));
                            }
                        });
                    }
                };
                out.add(tile);
            }
        }
        Tile order = new Tile();
        order.action = true;
        order.icon = "ws-skin";
        order.name = this.t("wd.order_skin");
        order.status = "fabiapps.us.ci";
        order.click = new Runnable(){

            @Override
            public void run() {
                ((WdTiles)WdTiles.this).app.host.openLink(WdTiles.SKINS_URL);
            }
        };
        out.add(order);
        return out;
    }

    List<Tile> capes() {
        ArrayList<Tile> out = new ArrayList<Tile>();
        if (!this.signedIn()) {
            return out;
        }
        AccountWardrobeService account = this.source.core().account();
        AccountWardrobe.Cape active = account.activeCape();
        for (final AccountWardrobe.Cape cape : account.capes()) {
            Tile tile = new Tile();
            tile.name = cape.name;
            tile.pictureUrl = cape.url == null ? null : cape.url + "#millida-cape";
            tile.icon = "ws-cape";
            tile.aspect = 0.625f;
            Rarity rarity = Rarity.parse(cape.rarity);
            tile.rarity = rarity == null ? 0 : rarity.color();
            tile.on = active != null && active.key.equals(cape.key);
            tile.locked = cape.locked;
            tile.loading = cape.key.equals(account.busy());
            tile.status = tile.on ? this.t("wd.worn") : (tile.loading ? this.t("wd.putting_on") : (cape.locked ? (cape.requirement != null ? cape.requirement : this.t("wd.closed")) : this.t("wd.cape_catalog")));
            final boolean on = tile.on;
            tile.click = new Runnable(){

                @Override
                public void run() {
                    if (cape.locked) {
                        WdTiles.this.app.toast(cape.requirement != null ? cape.requirement : WdTiles.this.t("wd.closed"));
                    } else if (on) {
                        WdTiles.this.takeOffCape();
                    } else {
                        WdTiles.this.wearCape(cape);
                    }
                }
            };
            out.add(tile);
        }
        return out;
    }

    List<Tile> looks() {
        ArrayList<Tile> out = new ArrayList<Tile>();
        Wardrobe wardrobe = this.source.wardrobe();
        final UUID owner = wardrobe.owner();
        if (owner == null) {
            return out;
        }
        final List<Outfits.Outfit> looks = this.source.core().outfits().of(owner);
        final String cape = this.currentCapeKey();
        final List<Outfits.Piece> worn = this.wornPieces();
        if (looks.size() < 12) {
            Tile save = new Tile();
            save.action = true;
            save.icon = "plus";
            save.name = looks.isEmpty() ? this.t("wd.save_look") : this.t("wd.new_look");
            save.status = looks.size() + " / " + 12;
            save.click = new Runnable(){

                @Override
                public void run() {
                    WdTiles.this.saveLook(owner, looks, cape, worn);
                }
            };
            out.add(save);
        }
        for (final Outfits.Outfit look : looks) {
            Tile tile = new Tile();
            tile.name = look.name;
            tile.icon = "ws-looks";
            tile.on = Outfits.same(look, cape, worn);
            tile.status = tile.on ? this.t("wd.worn") : look.pieces.size() + ("none".equals(look.cape) ? 0 : 1) + " " + this.t("wd.things");
            tile.collage = new ArrayList<String>();
            for (Outfits.Piece piece : look.pieces) {
                CosmeticItem item = this.source.core().catalog().byId(piece.id);
                if (item == null || item.previewUrl() == null || tile.collage.size() >= 4) continue;
                tile.collage.add(item.previewUrl());
            }
            tile.click = new Runnable(){

                @Override
                public void run() {
                    WdTiles.this.wearLook(look);
                }
            };
            tile.remove = new Runnable(){

                @Override
                public void run() {
                    WdTiles.this.source.core().outfits().put(owner, Outfits.remove(looks, look.id));
                    WdTiles.this.app.toast(WdTiles.this.t("wd.look_removed") + " " + look.name);
                }
            };
            out.add(tile);
        }
        return out;
    }

    private String currentCapeKey() {
        AccountWardrobe.Cape active = this.source.core().account().activeCape();
        return active == null ? "none" : active.key;
    }

    private List<Outfits.Piece> wornPieces() {
        ArrayList<Outfits.Piece> out = new ArrayList<Outfits.Piece>();
        for (EquippedCosmetic item : this.source.wardrobe().wornItems()) {
            out.add(new Outfits.Piece(item.itemId(), item.slot(), item.variant()));
        }
        return out;
    }

    private void saveLook(UUID owner, List<Outfits.Outfit> looks, String cape, List<Outfits.Piece> worn) {
        for (Outfits.Outfit look : looks) {
            if (!Outfits.same(look, cape, worn)) continue;
            this.app.toast(this.t("wd.look_same") + " " + look.name);
            return;
        }
        List<Outfits.Outfit> next = Outfits.add(looks, cape, worn, Long.toString(System.currentTimeMillis(), 36));
        if (next == looks) {
            this.app.toast(this.t("wd.look_limit"));
        } else if (this.source.core().outfits().put(owner, next)) {
            this.app.toast(this.t("wd.look_saved") + " " + next.get((int)(next.size() - 1)).name);
        } else {
            this.app.toast(this.t("wd.look_not_saved"));
        }
    }

    private void wearLook(Outfits.Outfit look) {
        int missing;
        if (!this.signedIn()) {
            this.app.toast(this.t("wd.sign_in"));
            return;
        }
        int skipped = 0;
        if (!look.cape.equals(this.currentCapeKey())) {
            if ("none".equals(look.cape)) {
                this.takeOffCape();
            } else {
                AccountWardrobe.Cape target = null;
                for (AccountWardrobe.Cape cape : this.source.core().account().capes()) {
                    if (!cape.key.equals(look.cape)) continue;
                    target = cape;
                }
                if (target == null || target.locked) {
                    ++skipped;
                } else {
                    this.wearCape(target);
                }
            }
        }
        if ((missing = this.source.wardrobe().wearOnly(look.pieces)) < 0) {
            this.app.toast(this.t("wd.not_ready"));
            return;
        }
        this.app.toast((skipped += missing) > 0 ? look.name + " - " + this.t("wd.skipped") + " " + skipped : look.name + " - " + this.t("wd.worn"));
    }

    private void wearCape(final AccountWardrobe.Cape cape) {
        this.source.core().account().wearCape(cape, new AccountWardrobeService.Done(){

            @Override
            public void done(boolean ok) {
                WdTiles.this.skinChanged(ok, WdTiles.this.t("wd.cape_on") + " " + cape.name, WdTiles.this.t("wd.cape_failed"));
            }
        });
    }

    private void takeOffCape() {
        this.source.core().account().takeOffCape(new AccountWardrobeService.Done(){

            @Override
            public void done(boolean ok) {
                WdTiles.this.skinChanged(ok, WdTiles.this.t("wd.cape_off"), WdTiles.this.t("wd.cape_failed"));
            }
        });
    }

    private void skinChanged(boolean ok, String good, String bad) {
        if (ok) {
            this.source.skinChanged();
        }
        this.app.toast(ok ? good : bad);
    }

    static final class Tile {
        String name = "";
        String status = "";
        String pictureUrl;
        List<String> collage;
        boolean on;
        boolean locked;
        boolean loading;
        boolean action;
        String icon = "ws-skin";
        float aspect = 1.0f;
        int rarity = 0;
        Runnable click;
        Runnable remove;

        Tile() {
        }
    }
}

