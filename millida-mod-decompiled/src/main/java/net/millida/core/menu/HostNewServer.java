/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import net.millida.core.menu.Ds;
import net.millida.core.menu.HostData;
import net.millida.core.menu.HostPayFlow;
import net.millida.core.menu.HostPayLogic;
import net.millida.core.menu.HostPlanLogic;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.PlanPicker;

final class HostNewServer {
    private static final String[][] JAVA = new String[][]{{"vanilla", "host.mode.vanilla", "sun"}, {"modpack", "host.mode.mods", "box"}, {"map", "host.mode.map", "map"}, {"minigames", "host.mode.mini", "play"}};
    private static final String[][] BEDROCK = new String[][]{{"bedrock", "host.mode.bmaps", "map"}, {"bedrock", "host.mode.bmini", "play"}, {"bedrock", "host.mode.addons", "box"}};
    private final MenuApp app;
    private final PlanPicker tariffs;
    private final HostPayFlow flow;
    private final Runnable created;
    private String edition;
    private String kind;
    private boolean term;

    HostNewServer(MenuApp app, Runnable created) {
        this.app = app;
        this.tariffs = new PlanPicker(app);
        this.flow = new HostPayFlow(app);
        this.created = created;
    }

    void reset() {
        this.edition = null;
        this.kind = null;
        this.term = false;
        this.flow.reset();
    }

    boolean back() {
        if (this.flow.active()) {
            this.flow.cancel();
        } else if (this.term) {
            this.term = false;
        } else if (this.kind != null) {
            this.kind = null;
        } else if (this.edition != null) {
            this.edition = null;
        } else {
            return false;
        }
        return true;
    }

    void render(Ds d, float x, float y, float w, float h) {
        this.app.roomsNet().drain();
        this.flow.tick();
        if (this.flow.phase() == HostPayFlow.Phase.READY) {
            this.reset();
            this.app.toast(MenuLang.text("menu23.wiz.pay.made"));
            this.created.run();
            return;
        }
        if (this.flow.active()) {
            this.flow.render(d, x, y, w);
            return;
        }
        if (this.edition == null) {
            this.editions(d, x, y, w);
        } else if (this.kind == null) {
            this.modes(d, x, y, w);
        } else if (this.term) {
            this.tariffs.renderTerm(d, x, y, w, "menu23.wiz.pay", false, new Runnable(){

                @Override
                public void run() {
                    HostNewServer.this.buy();
                }
            });
        } else {
            this.tariffs.renderPlans(d, x, y, w, h, "menu23.wiz.next", new Runnable(){

                @Override
                public void run() {
                    HostNewServer.this.term = true;
                }
            }, new Runnable(){

                @Override
                public void run() {
                    HostNewServer.this.tryFree();
                }
            });
        }
    }

    private void editions(Ds d, float x, float y, float w) {
        d.textMid(MenuLang.text("host.create.edition"), x, y + 20.0f, Ds.BOLD, 20.0f, -527894);
        float tile = (w - 16.0f) / 2.0f;
        String[][] two = new String[][]{{"java", "host.edition.java", "pic:main/grass.png"}, {"bedrock", "host.edition.bedrock", "gem"}};
        for (int i = 0; i < 2; ++i) {
            final String pickedEdition = two[i][0];
            Kit.button(d, this.app.hits, x + (float)i * (tile + 16.0f), y + 60.0f, tile, 120.0f, MenuLang.text(two[i][1]), two[i][2], Kit.Look.DARK, true, new Runnable(){

                @Override
                public void run() {
                    HostNewServer.this.edition = pickedEdition;
                }
            });
        }
        String label = MenuLang.text("host.create.network");
        float lw = d.measure(label, Ds.TEXT, 14.0f);
        d.textMid(label, x, y + 214.0f, Ds.TEXT, 14.0f, -1711803926);
        d.rect(x, y + 224.0f, lw, 1.0f, -1711803926);
        this.app.hits.add(x, y + 200.0f, lw, 28.0f, new Runnable(){

            @Override
            public void run() {
                HostNewServer.this.edition = "java";
                HostNewServer.this.choose("proxy");
            }
        });
    }

    private void modes(Ds d, float x, float y, float w) {
        d.textMid(MenuLang.text("host.create.mode"), x, y + 20.0f, Ds.BOLD, 20.0f, -527894);
        String[][] list = "bedrock".equals(this.edition) ? BEDROCK : JAVA;
        int columns = w >= 760.0f ? list.length : 2;
        float tile = (w - (float)(columns - 1) * 16.0f) / (float)columns;
        for (int i = 0; i < list.length; ++i) {
            final String[] entry = list[i];
            Kit.button(d, this.app.hits, x + (float)(i % columns) * (tile + 16.0f), y + 60.0f + (float)(i / columns) * 136.0f, tile, 120.0f, MenuLang.text(entry[1]), entry[2], Kit.Look.DARK, true, new Runnable(){

                @Override
                public void run() {
                    HostNewServer.this.choose(entry[0]);
                }
            });
        }
    }

    private void choose(String playKind) {
        this.kind = playKind;
        this.term = false;
        this.tariffs.reset(8, "modpack".equals(playKind));
    }

    private void tryFree() {
        HostData.Plan free = this.tariffs.freePlan();
        if (free == null || this.app.hostView.data().busy) {
            return;
        }
        this.app.hostView.data().createFree(this.kind, free.code, this.app, new Runnable(){

            @Override
            public void run() {
                HostNewServer.this.reset();
                HostNewServer.this.created.run();
            }
        });
    }

    private void buy() {
        HostPlanLogic.View view = this.tariffs.chosen();
        if (view == null) {
            return;
        }
        int months = this.tariffs.months;
        String url = "https://millida.net/hosting/new?plan=" + HostData.encode(view.code()) + "&months=" + months + "&kind=" + HostData.encode(this.kind) + "&resume=1&utm_source=millida-mod&utm_medium=host_new";
        this.flow.start(new HostPayLogic.Order(view.code(), months, this.kind, HostPlanLogic.pay(view, months), view.currency, null, null, url));
    }
}

