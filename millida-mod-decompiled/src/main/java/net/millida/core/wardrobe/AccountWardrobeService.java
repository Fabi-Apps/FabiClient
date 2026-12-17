/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.wardrobe;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import net.millida.core.http.HttpTransport;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.core.wardrobe.AccountWardrobe;

public final class AccountWardrobeService {
    private final HttpTransport transport;
    private final String apiRoot;
    private final Executor background;
    private final Changed onChange;
    private volatile AccountWardrobe.Library library = AccountWardrobe.Library.EMPTY;
    private volatile List<AccountWardrobe.Cape> capes = Collections.emptyList();
    private volatile boolean loading;
    private volatile boolean failed;
    private volatile boolean loaded;
    private volatile String busy;

    public AccountWardrobeService(HttpTransport transport, String apiRoot, Executor background, Changed onChange) {
        this.transport = transport;
        this.apiRoot = apiRoot;
        this.background = background;
        this.onChange = onChange;
    }

    public List<AccountWardrobe.Skin> skins() {
        return this.library.skins;
    }

    public List<AccountWardrobe.Cape> capes() {
        return this.capes;
    }

    public AccountWardrobe.Cape activeCape() {
        return AccountWardrobe.activeCape(this.capes, this.library.activeCapeUrl);
    }

    public String activeSkinUrl() {
        return this.library.activeSkinUrl;
    }

    public boolean loading() {
        return this.loading;
    }

    public boolean loaded() {
        return this.loaded;
    }

    public boolean failed() {
        return this.failed;
    }

    public String busy() {
        return this.busy;
    }

    public void refresh() {
        if (this.loading) {
            return;
        }
        this.loading = true;
        this.background.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                try {
                    String libraryJson = AccountWardrobeService.this.transport.getTextSigned(AccountWardrobeService.this.apiRoot + "/launcher/wardrobe");
                    String catalogJson = AccountWardrobeService.this.transport.getTextSigned(AccountWardrobeService.this.apiRoot + "/launcher/wardrobe/capes/catalog");
                    String mojangJson = AccountWardrobeService.this.transport.getText(AccountWardrobeService.this.apiRoot + "/launcher/wardrobe/capes/mojang");
                    AccountWardrobe.Library fresh = AccountWardrobe.parseLibrary(libraryJson);
                    AccountWardrobeService.this.library = fresh;
                    AccountWardrobeService.this.capes = AccountWardrobe.capes(fresh, AccountWardrobe.parseCatalog(catalogJson), AccountWardrobe.parseMojang(mojangJson));
                    AccountWardrobeService.this.failed = libraryJson == null;
                    AccountWardrobeService.this.loaded = true;
                }
                catch (RuntimeException broken) {
                    ModTelemetry.error("wardrobe", broken);
                    AccountWardrobeService.this.failed = true;
                }
                finally {
                    AccountWardrobeService.this.loading = false;
                    AccountWardrobeService.this.onChange.changed();
                }
            }
        });
    }

    public void wearCape(AccountWardrobe.Cape cape, Done done) {
        this.change(cape.key, AccountWardrobe.capeApplyPath(cape), "{}", done);
    }

    public void takeOffCape(Done done) {
        this.change("none", "/launcher/wardrobe/capes/off", "{}", done);
    }

    public void wearSkin(AccountWardrobe.Skin skin, Done done) {
        this.change("skin:" + skin.id, AccountWardrobe.skinApplyPath(skin), "{}", done);
    }

    private void change(String key, final String path, final String body, final Done done) {
        if (this.busy != null) {
            done.done(false);
            return;
        }
        this.busy = key;
        this.background.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                boolean ok = false;
                try {
                    String libraryJson;
                    boolean bl = ok = AccountWardrobeService.this.transport.postJson(AccountWardrobeService.this.apiRoot + path, body, true) != null;
                    if (ok && (libraryJson = AccountWardrobeService.this.transport.getTextSigned(AccountWardrobeService.this.apiRoot + "/launcher/wardrobe")) != null) {
                        AccountWardrobe.Library fresh = AccountWardrobe.parseLibrary(libraryJson);
                        AccountWardrobeService.this.library = fresh;
                    }
                }
                catch (RuntimeException broken) {
                    ModTelemetry.error("wardrobe", broken);
                    ok = false;
                }
                finally {
                    AccountWardrobeService.this.busy = null;
                    AccountWardrobeService.this.onChange.changed();
                    done.done(ok);
                }
            }
        });
    }

    public static interface Changed {
        public void changed();
    }

    public static interface Done {
        public void done(boolean var1);
    }
}

