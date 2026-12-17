/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.millida.core.menu.Ds;
import net.millida.core.menu.HostPayFlow;
import net.millida.core.menu.HostPayLogic;
import net.millida.core.menu.HostPlanLogic;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.PlanPicker;
import net.millida.core.menu.RoomFlags;
import net.millida.core.menu.RoomLogic;
import net.millida.core.menu.RoomRows;
import net.millida.core.menu.RoomWizardLogic;
import net.millida.core.menu.RoomsNet;
import net.millida.core.menu.ServerRow;
import net.millida.core.menu.WizardPicker;

final class RoomWizard {
    private static final String[] KIND_ICONS = new String[]{"sun", "map", "play", "box"};
    static final int STEP_NAME = 4;
    static final int STEP_LAST = 5;
    static final int STEP_TERM = 6;
    static final int STEP_DONE = 7;
    private final MenuApp app;
    final RoomWizardLogic.Pick pick = new RoomWizardLogic.Pick();
    private volatile int step;
    private volatile List<RoomWizardLogic.Server> servers = Collections.emptyList();
    private volatile boolean serversLoaded;
    private int chosen;
    private final WizardPicker picker;
    private final PlanPicker tariffs;
    private final HostPayFlow flow;
    private boolean ownOpen;
    private volatile boolean busy;
    private volatile boolean failed;
    private volatile String failedKey = "menu23.wiz.failed";
    private volatile String address = "";

    RoomWizard(MenuApp app) {
        this.app = app;
        this.picker = new WizardPicker(app);
        this.tariffs = new PlanPicker(app);
        this.flow = new HostPayFlow(app);
    }

    void show() {
        this.step = 0;
        this.pick.version = this.app.host.gameVersion() == null ? "" : this.app.host.gameVersion();
        this.pick.lang = RoomLogic.base(this.app.prefs.languageId()).isEmpty() ? "ru" : RoomLogic.base(this.app.prefs.languageId());
        this.pick.what = "";
        this.pick.install = "";
        this.pick.intent = "";
        this.servers = Collections.emptyList();
        this.serversLoaded = false;
        this.tariffs.reset(8, false);
        this.flow.reset();
        this.ownOpen = false;
        this.failed = false;
        this.busy = false;
        this.address = "";
    }

    void preview(int target) {
        this.pick.kind = "maps";
        this.pick.name = "Night raid";
        this.go(Math.min(target, 5));
        if (target >= 6) {
            this.step = 6;
        }
        if (target > 6) {
            this.flow.preview();
        }
    }

    int step() {
        return this.step;
    }

    boolean scroll(float amount) {
        return this.step == 2 && this.picker.scroll(amount);
    }

    boolean type(char character) {
        if (this.step == 2) {
            return this.picker.type(character);
        }
        if (this.step != 4 || character < ' ' || character == '\u007f' || this.pick.name.length() >= 24) {
            return this.step == 4;
        }
        this.pick.name = this.pick.name + character;
        return true;
    }

    boolean key(int code) {
        if (this.step == 2) {
            return code == 259 && this.picker.backspace();
        }
        if (this.step != 4) {
            return false;
        }
        if (code == 259) {
            if (!this.pick.name.isEmpty()) {
                this.pick.name = this.pick.name.substring(0, this.pick.name.length() - 1);
            }
            return true;
        }
        if (code == 257 && RoomWizardLogic.nameOk(this.pick.name)) {
            this.go(5);
            return true;
        }
        return false;
    }

    private boolean asksWhat() {
        return !"survival".equals(this.pick.kind);
    }

    boolean escape() {
        if (this.flow.active()) {
            this.flow.cancel();
        } else if (this.step == 0 || this.step == 7) {
            this.app.open(MenuApp.Page.NET);
        } else {
            this.step = this.step == 3 && !this.asksWhat() ? 1 : this.step - 1;
        }
        return true;
    }

    void go(int next) {
        this.step = next;
        if (next == 2) {
            this.picker.open(this.pick.kind);
        }
        if (next == 5) {
            this.tariffs.reset(this.pick.slots, "pack".equals(this.pick.kind));
            this.ownOpen = false;
            this.loadMine();
        }
    }

    private void forward() {
        this.go(this.step == 1 && !this.asksWhat() ? 3 : this.step + 1);
    }

    private void loadMine() {
        this.app.roomsNet().mine(new RoomsNet.Done(){

            @Override
            public void done(boolean ok, String code, String body) {
                if (ok) {
                    RoomWizard.this.servers = RoomWizardLogic.mine(body);
                } else if ("SIGNIN".equals(code)) {
                    RoomWizard.this.app.signIn(null);
                }
                RoomWizard.this.serversLoaded = true;
            }
        });
    }

    void openFirst() {
        List<RoomWizardLogic.Server> own = RoomWizardLogic.own(this.servers);
        if (!own.isEmpty()) {
            this.open(own.get(0));
        }
    }

    private String playKind() {
        return "maps".equals(this.pick.kind) ? "map" : ("mini".equals(this.pick.kind) ? "minigames" : ("pack".equals(this.pick.kind) ? "modpack" : "vanilla"));
    }

    void buy() {
        HostPlanLogic.View view = this.tariffs.chosen();
        if (view == null) {
            return;
        }
        int months = this.tariffs.months;
        this.flow.start(new HostPayLogic.Order(view.code(), months, this.playKind(), HostPlanLogic.pay(view, months), view.currency, this.pick.name, this.pick.lang, RoomWizardLogic.hostingUrl(this.pick, view.code(), months) + "&resume=1"));
    }

    private void open(RoomWizardLogic.Server server) {
        if (this.busy) {
            return;
        }
        this.busy = true;
        this.failed = false;
        final RoomWizardLogic.Server target = server;
        this.app.roomsNet().create(server, this.pick, new RoomsNet.Done(){

            @Override
            public void done(boolean ok, String code, String body) {
                RoomWizard.this.busy = false;
                if (ok) {
                    String found = RoomRows.addressOf(body);
                    RoomWizard.this.address = found.isEmpty() ? target.address : found;
                    RoomWizard.this.step = 7;
                    ((RoomWizard)RoomWizard.this).app.feeds.loadRooms();
                } else {
                    RoomWizard.this.failed = true;
                    RoomWizard.this.failedKey = code == null || code.isEmpty() ? "menu23.wiz.failed" : RoomLogic.errorKey(code);
                }
            }
        });
    }

    void render(Ds d) {
        this.app.roomsNet().drain();
        this.flow.tick();
        if (this.flow.phase() == HostPayFlow.Phase.READY && this.step < 7) {
            this.address = this.flow.address();
            this.step = 7;
            this.flow.reset();
            this.app.feeds.loadRooms();
        }
        float w = d.width;
        Kit.button(d, this.app.hits, 48.0f, 48.0f, 56.0f, 56.0f, null, "arrow-l", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                RoomWizard.this.escape();
            }
        });
        d.textMid(MenuLang.text("menu23.rooms.create"), 120.0f, 76.0f, Ds.BOLD, 28.0f, -527894);
        float column = Math.min(640.0f, w - 96.0f);
        float x = d.centred(column);
        float y = 140.0f;
        if (this.step < 7) {
            for (int i = 0; i < 7; ++i) {
                d.rect(x + (float)i * 36.0f, y, 28.0f, 4.0f, i == this.step ? -14029 : (i < this.step ? -10566067 : 871887338));
            }
        }
        y += 28.0f;
        if (this.step == 0) {
            this.slots(d, x, y, column);
        } else if (this.step == 1) {
            this.kinds(d, x, y, column);
        } else if (this.step == 2) {
            this.what(d, x, y, column);
        } else if (this.step == 3) {
            this.versions(d, x, y, column);
        } else if (this.step == 4) {
            this.name(d, x, y, column);
        } else if (this.step == 5) {
            this.last(d, x, y, column);
        } else if (this.step == 6) {
            this.term(d, x, y, column);
        } else {
            this.done(d, x, y, column);
        }
    }

    private void head(Ds d, float x, float y, String key) {
        d.textMid(MenuLang.text(key), x, y + 14.0f, Ds.BOLD, 24.0f, -527894);
    }

    private void next(Ds d, float x, float y, float column, boolean enabled) {
        Kit.button(d, this.app.hits, x + column - 200.0f, y, 200.0f, 52.0f, MenuLang.text("menu23.wiz.next"), "arrow-r", Kit.Look.ACCENT, enabled, new Runnable(){

            @Override
            public void run() {
                RoomWizard.this.forward();
            }
        });
    }

    private void slots(Ds d, float x, float y, float column) {
        this.head(d, x, y, "menu23.wiz.slots");
        d.textMid(MenuLang.text("menu23.wiz.pitch"), x, y + 48.0f, Ds.TEXT, 15.0f, -1711803926);
        float bw = (column - 40.0f) / 5.0f;
        for (int i = 0; i < RoomWizardLogic.SLOTS.length; ++i) {
            final int value = RoomWizardLogic.SLOTS[i];
            Kit.button(d, this.app.hits, x + (float)i * (bw + 10.0f), y + 80.0f, bw, 72.0f, value == RoomWizardLogic.SLOTS[RoomWizardLogic.SLOTS.length - 1] ? value + "+" : String.valueOf(value), null, this.pick.slots == value ? Kit.Look.ACCENT : Kit.Look.DARK, true, new Runnable(){

                @Override
                public void run() {
                    RoomWizard.this.pick.slots = value;
                }
            });
        }
        this.next(d, x, y + 190.0f, column, true);
    }

    private void kinds(Ds d, float x, float y, float column) {
        this.head(d, x, y, "menu23.wiz.kind");
        float bw = (column - 10.0f) / 2.0f;
        for (int i = 0; i < RoomWizardLogic.KINDS.length; ++i) {
            final String kind = RoomWizardLogic.KINDS[i];
            Kit.button(d, this.app.hits, x + (float)(i % 2) * (bw + 10.0f), y + 56.0f + (float)(i / 2) * 72.0f, bw, 62.0f, MenuLang.text("menu23.wiz.kind." + kind), KIND_ICONS[i], kind.equals(this.pick.kind) ? Kit.Look.ACCENT : Kit.Look.DARK, true, new Runnable(){

                @Override
                public void run() {
                    RoomWizard.this.pick.kind = kind;
                    RoomWizard.this.pick.what = "";
                }
            });
        }
        this.next(d, x, y + 220.0f, column, true);
    }

    private void what(Ds d, float x, float y, float column) {
        this.head(d, x, y, "mini".equals(this.pick.kind) ? "menu23.wiz.minis" : ("pack".equals(this.pick.kind) ? "menu23.wiz.packs" : "menu23.wiz.maps"));
        float bottom = d.height - 48.0f - 56.0f - 16.0f;
        this.picker.render(d, x, y + 48.0f, column, bottom - (y + 48.0f));
        Kit.button(d, this.app.hits, x + column - 200.0f, d.height - 48.0f - 56.0f, 200.0f, 52.0f, MenuLang.text("menu23.wiz.next"), "arrow-r", Kit.Look.ACCENT, this.picker.picked, new Runnable(){

            @Override
            public void run() {
                RoomWizard.this.pick.what = ((RoomWizard)RoomWizard.this).picker.chosen;
                RoomWizard.this.pick.install = ((RoomWizard)RoomWizard.this).picker.chosenInstall;
                RoomWizard.this.pick.intent = ((RoomWizard)RoomWizard.this).picker.chosenIntent;
                RoomWizard.this.forward();
            }
        });
    }

    private void versions(Ds d, float x, float y, float column) {
        this.head(d, x, y, "menu23.wiz.version.pick");
        float ry = y + 56.0f;
        for (int i = 0; i < RoomWizardLogic.VERSIONS.length; ++i) {
            final String version = RoomWizardLogic.VERSIONS[i];
            boolean mine = version.equals(this.app.host.gameVersion());
            boolean on = version.equals(this.pick.version) && mine;
            d.plate(d.centred(column), ry, column, 52.0f, 5.0f, on ? -619570672 : -871100659, on ? -10566067 : 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            d.textMid(version, x + 18.0f, ry + 26.0f, Ds.BOLD, 20.0f, -527894);
            if (mine) {
                d.icon("check", x + 110.0f, ry + 16.0f, 20.0f, -10566067);
                d.textMid(MenuLang.text("menu23.wiz.yours"), x + 138.0f, ry + 26.0f, Ds.BOLD, 14.0f, -10566067);
                this.app.hits.add(x, ry, column, 52.0f, new Runnable(){

                    @Override
                    public void run() {
                        RoomWizard.this.pick.version = version;
                    }
                });
            } else {
                Kit.button(d, this.app.hits, x + column - 12.0f - 220.0f, ry + 6.0f, 220.0f, 40.0f, MenuLang.text("menu23.rooms.launcher"), "ext", Kit.Look.DARK, true, new Runnable(){

                    @Override
                    public void run() {
                        ((RoomWizard)RoomWizard.this).app.host.openLink(RoomWizardLogic.launcherUrl(RoomWizard.this.pick, version));
                    }
                });
            }
            ry += 60.0f;
        }
        this.next(d, x, ry + 12.0f, column, this.pick.version.equals(this.app.host.gameVersion()));
    }

    private void name(Ds d, float x, float y, float column) {
        this.head(d, x, y, "menu23.wiz.name");
        d.plate(x, y + 50.0f, column, 52.0f, 5.0f, -871626489, -14029, 2.0f, 0, 0.0f, 0, 0.0f);
        boolean empty = this.pick.name.isEmpty();
        String shown = empty ? MenuLang.text("menu23.wiz.name.hint") : this.pick.name + (System.currentTimeMillis() / 500L % 2L == 0L ? "_" : "");
        d.textMid(d.fit(shown, Ds.BOLD, 20.0f, column - 32.0f), x + 16.0f, y + 76.0f, Ds.BOLD, 20.0f, empty ? -1711803926 : -527894);
        float lx = x;
        for (int i = 0; i < RoomWizardLogic.LANGS.length; ++i) {
            final String lang = RoomWizardLogic.LANGS[i];
            boolean on = lang.equals(this.pick.lang);
            String label = lang.toUpperCase(Locale.ROOT);
            float flag = RoomFlags.has(lang) ? 22.0f : 0.0f;
            float bw = d.measure(label, Ds.BOLD, 15.0f) + 32.0f + flag;
            d.notch(lx, y + 120.0f, bw, 34.0f, 4.0f, on ? -14029 : 0x24FFFFFF);
            if (flag > 0.0f) {
                RoomFlags.draw(d, lang, lx + 12.0f, y + 131.0f);
            }
            d.textMid(label, lx + 14.0f + flag, y + 137.0f, Ds.BOLD, 15.0f, on ? -15462387 : -527894);
            this.app.hits.add(lx, y + 120.0f, bw, 34.0f, new Runnable(){

                @Override
                public void run() {
                    RoomWizard.this.pick.lang = lang;
                }
            });
            lx += bw + 8.0f;
        }
        this.next(d, x, y + 190.0f, column, RoomWizardLogic.nameOk(this.pick.name));
    }

    private void last(Ds d, float x, float y, float column) {
        d.textMid(MenuLang.text("menu23.wiz.sum").replace("{slots}", String.valueOf(this.pick.slots)).replace("{kind}", MenuLang.text("menu23.wiz.kind." + this.pick.kind)).replace("{v}", this.pick.version).replace("{lang}", this.pick.lang.toUpperCase(Locale.ROOT)), x, y + 10.0f, Ds.TEXT, 15.0f, -1711803926);
        if (this.flow.active()) {
            this.flow.render(d, x, y, column);
            return;
        }
        List<RoomWizardLogic.Server> own = RoomWizardLogic.own(this.servers);
        if (this.ownOpen && !own.isEmpty()) {
            this.ownServers(d, x, y, column, own);
            return;
        }
        this.tariffs.renderPlans(d, x, y + 28.0f, column, d.height - 48.0f - (y + 28.0f), "menu23.wiz.newserver", new Runnable(){

            @Override
            public void run() {
                RoomWizard.this.go(6);
            }
        }, null);
        if (!own.isEmpty()) {
            this.smallLink(d, x, d.height - 48.0f - 56.0f + 38.0f, "menu23.wiz.onown", true);
        }
    }

    private void smallLink(Ds d, float x, float middle, String key, final boolean toOwn) {
        String label = MenuLang.text(key);
        float lw = d.measure(label, Ds.TEXT, 14.0f);
        d.textMid(label, x, middle, Ds.TEXT, 14.0f, -1711803926);
        d.rect(x, middle + 10.0f, lw, 1.0f, -1711803926);
        this.app.hits.add(x, middle - 12.0f, lw, 28.0f, new Runnable(){

            @Override
            public void run() {
                RoomWizard.this.ownOpen = toOwn;
                RoomWizard.this.failed = false;
            }
        });
    }

    private void ownServers(Ds d, float x, float y, float column, List<RoomWizardLogic.Server> own) {
        d.textMid(MenuLang.text("menu23.wiz.pickserver"), x, y + 50.0f, Ds.BOLD, 20.0f, -527894);
        float ry = y + 80.0f;
        int chosenAt = Math.min(this.chosen, own.size() - 1);
        for (int i = 0; i < own.size() && i < 4; ++i) {
            final int index = i;
            RoomWizardLogic.Server server = own.get(i);
            Kit.button(d, this.app.hits, x, ry, column, 52.0f, d.fit(server.name, Ds.BOLD, 16.0f, column - 80.0f), "server", i == chosenAt ? Kit.Look.ACCENT : Kit.Look.DARK, true, new Runnable(){

                @Override
                public void run() {
                    RoomWizard.this.chosen = index;
                }
            });
            ry += 60.0f;
        }
        final RoomWizardLogic.Server target = own.get(chosenAt);
        Kit.button(d, this.app.hits, x + column - 240.0f, ry + 12.0f, 240.0f, 56.0f, MenuLang.text("menu23.wiz.open"), "check", Kit.Look.GREEN, !this.busy, new Runnable(){

            @Override
            public void run() {
                RoomWizard.this.open(target);
            }
        });
        if (this.failed) {
            d.textMid(d.fit(MenuLang.text(this.failedKey), Ds.BOLD, 16.0f, column - 260.0f), x, ry + 40.0f, Ds.BOLD, 16.0f, -38050);
        }
        this.smallLink(d, x, ry + 90.0f, "menu23.wiz.onnew", false);
    }

    private void term(Ds d, float x, float y, float column) {
        if (this.flow.active()) {
            this.flow.render(d, x, y, column);
            return;
        }
        this.tariffs.renderTerm(d, x, y, column, "menu23.wiz.pay", false, new Runnable(){

            @Override
            public void run() {
                RoomWizard.this.buy();
            }
        });
    }

    private void done(Ds d, float x, float y, float column) {
        float cx = d.width / 2.0f;
        d.icon("check", cx - 28.0f, y + 20.0f, 56.0f, -10566067);
        d.textMidCentered(MenuLang.text("menu23.wiz.opened"), cx, y + 110.0f, Ds.BOLD, 26.0f, -527894);
        float bw = 220.0f;
        Kit.button(d, this.app.hits, cx - bw - 6.0f, y + 150.0f, bw, 56.0f, MenuLang.text("menu23.btn.play"), "play", Kit.Look.GREEN, !this.address.isEmpty(), new Runnable(){

            @Override
            public void run() {
                ((RoomWizard)RoomWizard.this).app.host.connect(new ServerRow(ServerRow.Source.TOP, RoomWizard.this.pick.name, RoomWizard.this.address, -1));
            }
        });
        Kit.button(d, this.app.hits, cx + 6.0f, y + 150.0f, bw, 56.0f, MenuLang.text("menu23.wiz.torooms"), "arrow-l", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                RoomWizard.this.app.open(MenuApp.Page.NET);
                ((RoomWizard)RoomWizard.this).app.feeds.loadRooms();
            }
        });
    }
}

