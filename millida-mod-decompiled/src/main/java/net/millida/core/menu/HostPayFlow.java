/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.millida.core.menu.Ds;
import net.millida.core.menu.HostPayLogic;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuFeeds;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.RoomRows;
import net.millida.core.menu.RoomsNet;

final class HostPayFlow {
    private static final long PAY_POLL_NANOS = 3000000000L;
    private static final long MAKE_POLL_NANOS = 5000000000L;
    private static final long PAY_WAIT_MS = 1800000L;
    private static final long MAKE_WAIT_MS = 300000L;
    private static final long ROOM_WAIT_MS = 240000L;
    private final MenuApp app;
    private volatile Phase phase = Phase.IDLE;
    private HostPayLogic.Order order;
    private String topupId = "";
    private String pageUrl = "";
    private Set<String> known = new HashSet<String>();
    private HostPayLogic.Srv server;
    private String address = "";
    private boolean polling;
    private boolean roomStage;
    private long polledAt;
    private long startedAt;
    private long paidAt;

    HostPayFlow(MenuApp app) {
        this.app = app;
    }

    Phase phase() {
        return this.phase;
    }

    boolean active() {
        return this.phase != Phase.IDLE;
    }

    HostPayLogic.Srv server() {
        return this.server;
    }

    String address() {
        return this.address;
    }

    void reset() {
        this.phase = Phase.IDLE;
        this.topupId = "";
        this.pageUrl = "";
        this.server = null;
        this.address = "";
        this.polling = false;
        this.roomStage = false;
        this.known = new HashSet<String>();
    }

    void preview() {
        this.reset();
        this.phase = Phase.PAYING;
        this.startedAt = System.currentTimeMillis();
        this.polling = true;
    }

    void start(HostPayLogic.Order bought) {
        this.reset();
        this.order = bought;
        this.phase = Phase.CHECKING;
        this.startedAt = System.currentTimeMillis();
        if (MenuFeeds.mock()) {
            this.site();
            return;
        }
        this.polling = true;
        this.app.roomsNet().myServers(new RoomsNet.Done(){

            @Override
            public void done(boolean ok, String code, String body) {
                if (!ok) {
                    HostPayFlow.this.failed();
                    return;
                }
                HostPayFlow.this.known = new HashSet<String>(HostPayLogic.ids(HostPayLogic.servers(body)));
                HostPayFlow.this.app.roomsNet().money(new RoomsNet.Done(){

                    @Override
                    public void done(boolean ok2, String code2, String body2) {
                        HostPayFlow.this.pay(ok2 ? HostPayLogic.wallet(body2) : null);
                    }
                });
            }
        });
    }

    private void pay(HostPayLogic.Wallet wallet) {
        long amount;
        HostPayLogic.Split split = HostPayLogic.split(this.order.priceMinor, this.order.currency, wallet);
        if ("enough".equals(split.kind)) {
            this.app.roomsNet().orderServer(HostPayLogic.orderBody(this.order), new RoomsNet.Done(){

                @Override
                public void done(boolean ok, String code, String body) {
                    HostPayLogic.Srv made;
                    HostPayLogic.Srv srv = made = ok ? HostPayFlow.madeServer(body) : null;
                    if (made != null) {
                        HostPayFlow.this.found(made);
                    } else {
                        HostPayFlow.this.site();
                    }
                }
            });
            return;
        }
        long l = amount = "short".equals(split.kind) ? split.due : HostPayLogic.topup(this.order.priceMinor, this.order.currency, wallet);
        if (amount <= 0L) {
            this.site();
            return;
        }
        this.app.roomsNet().topup(HostPayLogic.topupBody(amount, this.order.currency, this.order), new RoomsNet.Done(){

            @Override
            public void done(boolean ok, String code, String body) {
                String id;
                String string = id = ok ? HostPayLogic.topupId(body) : "";
                if (id.isEmpty()) {
                    HostPayFlow.this.site();
                    return;
                }
                HostPayFlow.this.topupId = id;
                HostPayFlow.this.pageUrl = HostPayLogic.checkoutUrl(id);
                HostPayFlow.this.polling = false;
                HostPayFlow.this.polledAt = System.nanoTime();
                HostPayFlow.this.phase = Phase.PAYING;
                ((HostPayFlow)HostPayFlow.this).app.host.openLink(HostPayFlow.this.pageUrl);
            }
        });
    }

    private static HostPayLogic.Srv madeServer(String body) {
        List<HostPayLogic.Srv> one = HostPayLogic.servers("[" + body + "]");
        return one.isEmpty() ? null : one.get(0);
    }

    private void site() {
        this.topupId = "";
        this.pageUrl = this.order.siteUrl;
        this.polling = false;
        this.polledAt = System.nanoTime();
        this.phase = Phase.PAYING;
        this.app.host.openLink(this.pageUrl);
    }

    private void failed() {
        this.polling = false;
        this.phase = Phase.FAILED;
    }

    private void found(HostPayLogic.Srv made) {
        this.server = made;
        this.address = made.address;
        this.polling = false;
        if (this.order.room()) {
            this.roomStage = true;
            this.paidAt = System.currentTimeMillis();
            this.polledAt = 0L;
            this.phase = Phase.MAKING;
        } else {
            this.phase = Phase.READY;
        }
    }

    void reopen() {
        if (!this.pageUrl.isEmpty()) {
            this.app.host.openLink(this.pageUrl);
        }
    }

    void cancel() {
        this.reset();
    }

    void tick() {
        boolean paying;
        this.app.roomsNet().drain();
        if (this.polling || this.phase != Phase.PAYING && this.phase != Phase.MAKING) {
            return;
        }
        long now = System.nanoTime();
        if (now - this.polledAt < ((paying = this.phase == Phase.PAYING) ? 3000000000L : 5000000000L) && this.polledAt != 0L) {
            return;
        }
        this.polledAt = now;
        long wall = System.currentTimeMillis();
        if (paying && wall - this.startedAt > 1800000L) {
            this.failed();
            return;
        }
        if (this.phase == Phase.MAKING && wall - this.paidAt > (this.roomStage ? 240000L : 300000L)) {
            this.phase = Phase.LATE;
            return;
        }
        this.polling = true;
        if (this.roomStage && this.server != null) {
            this.app.roomsNet().openRoom(this.server.id, new RoomsNet.Done(){

                @Override
                public void done(boolean ok, String code, String body) {
                    HostPayFlow.this.polling = false;
                    if (HostPayFlow.this.phase != Phase.MAKING) {
                        return;
                    }
                    if (ok) {
                        String found = RoomRows.addressOf(body);
                        HostPayFlow.this.address = found.isEmpty() ? HostPayFlow.this.address : found;
                        HostPayFlow.this.phase = Phase.READY;
                    }
                }
            });
        } else if (paying && !this.topupId.isEmpty()) {
            this.app.roomsNet().topupStatus(this.topupId, new RoomsNet.Done(){

                @Override
                public void done(boolean ok, String code, String body) {
                    String result;
                    HostPayFlow.this.polling = false;
                    if (HostPayFlow.this.phase != Phase.PAYING) {
                        return;
                    }
                    String string = result = ok ? HostPayLogic.phase(body) : "pending";
                    if ("failed".equals(result)) {
                        HostPayFlow.this.failed();
                    } else if ("paid".equals(result)) {
                        HostPayFlow.this.phase = Phase.MAKING;
                        HostPayFlow.this.paidAt = System.currentTimeMillis();
                        HostPayFlow.this.polledAt = 0L;
                    }
                }
            });
        } else {
            this.app.roomsNet().myServers(new RoomsNet.Done(){

                @Override
                public void done(boolean ok, String code, String body) {
                    HostPayLogic.Srv fresh;
                    HostPayFlow.this.polling = false;
                    if (HostPayFlow.this.phase != Phase.PAYING && HostPayFlow.this.phase != Phase.MAKING) {
                        return;
                    }
                    HostPayLogic.Srv srv = fresh = ok ? HostPayLogic.fresh(HostPayLogic.servers(body), HostPayFlow.this.known) : null;
                    if (fresh != null) {
                        HostPayFlow.this.found(fresh);
                    }
                }
            });
        }
    }

    void render(Ds d, float x, float y, float w) {
        this.tick();
        if (this.phase == Phase.FAILED || this.phase == Phase.LATE) {
            boolean late = this.phase == Phase.LATE;
            d.textMid(MenuLang.text(late ? "menu23.wiz.pay.late" : "menu23.wiz.pay.failed"), x, y + 70.0f, Ds.BOLD, 24.0f, late ? -14029 : -38050);
            Kit.button(d, this.app.hits, x, y + 110.0f, 200.0f, 52.0f, MenuLang.text("menu23.btn.back"), "arrow-l", Kit.Look.DARK, true, new Runnable(){

                @Override
                public void run() {
                    HostPayFlow.this.reset();
                }
            });
            return;
        }
        boolean making = this.phase == Phase.MAKING;
        d.textMid(MenuLang.text(making ? "menu23.wiz.pay.making" : "menu23.wiz.pay.checking"), x, y + 70.0f, Ds.BOLD, 24.0f, -14029);
        float run = (float)(System.currentTimeMillis() / 8L) % (w - 60.0f);
        d.notch(x, y + 104.0f, w, 6.0f, 2.0f, 0x24FFFFFF);
        d.notch(x + run, y + 104.0f, 60.0f, 6.0f, 2.0f, -14029);
        if (!making) {
            Kit.button(d, this.app.hits, x, y + 140.0f, 220.0f, 52.0f, MenuLang.text("menu23.wiz.pay.again"), "ext", Kit.Look.DARK, !this.pageUrl.isEmpty(), new Runnable(){

                @Override
                public void run() {
                    HostPayFlow.this.reopen();
                }
            });
            Kit.button(d, this.app.hits, x + 232.0f, y + 140.0f, 200.0f, 52.0f, MenuLang.text("menu23.wiz.pay.cancel"), null, Kit.Look.DARK, true, new Runnable(){

                @Override
                public void run() {
                    HostPayFlow.this.cancel();
                }
            });
        }
    }

    static enum Phase {
        IDLE,
        CHECKING,
        PAYING,
        MAKING,
        READY,
        FAILED,
        LATE;

    }
}

