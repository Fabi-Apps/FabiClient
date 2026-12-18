/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.FriendsPage;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.MenuPage;
import net.millida.core.hud.view.ScrollPane;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointService;
import net.millida.core.waypoints.WaypointShare;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class WaypointsPage
extends MenuPage {
    static final int[] WAYPOINT_COLORS = new int[]{6211149, 6210815, 12029183, 16766046, 16739166, 0xFFFFFF};
    static final float SIDE = 286.0f;
    static final float ROW = 64.0f;
    static final int MAX_SHARE_TARGETS = 8;
    private String picked;
    private String editing;
    private final StringBuilder draft = new StringBuilder();
    private final StringBuilder query = new StringBuilder();
    private boolean searching;
    private int sort;
    private final ScrollPane side = this.pane();

    WaypointsPage(HudMenu menu) {
        super(menu);
    }

    @Override
    void render(HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now) {
        MenuLook look = this.menu.look();
        WaypointService service = WaypointHooks.service();
        if (service == null || service.scope() == null) {
            this.empty(canvas, theme, x, top, width, bottom, Lang.tr("menu.waypoints.no_world"), Lang.tr("menu.waypoints.no_world_hint"));
            return;
        }
        if (service.blockedByServer()) {
            this.empty(canvas, theme, x, top, width, bottom, Lang.tr("menu.waypoints.blocked"), Lang.tr("menu.waypoints.blocked_hint"));
            return;
        }
        List<String> scopes = service.scopes();
        if (this.picked == null || !scopes.contains(this.picked)) {
            this.picked = service.scope();
        }
        float side = look.u(286.0f);
        this.sidebar(canvas, theme, look, service, scopes, x, top, side, bottom, mouseX, mouseY, now);
        float mainX = (float)x + side + look.u(14.0f);
        this.list(canvas, theme, look, service, mainX, top, (float)(x + width) - mainX, bottom, mouseX, mouseY, now);
    }

    private void sidebar(HudCanvas canvas, Theme theme, MenuLook look, final WaypointService service, List<String> scopes, float x, float top, float w, float bottom, int mouseX, int mouseY, long now) {
        look.panel(canvas, x, top, w, bottom - top);
        float pad = look.u(14.0f);
        float y = top + pad;
        int total = 0;
        for (String scope : scopes) {
            total += service.list(scope).size();
        }
        Type.draw(canvas, Lang.tr("menu.waypoints.navigator"), x + pad, y, Type.Face.BOLD, look.u(17.0f), -1183762);
        String count = String.valueOf(total);
        float cw = Type.width(canvas, count, Type.Face.BOLD, look.u(11.0f)) + look.u(14.0f);
        float titleW = Type.width(canvas, Lang.tr("menu.waypoints.navigator"), Type.Face.BOLD, look.u(17.0f));
        this.pill(canvas, look, x + pad + titleW + look.u(10.0f), y + look.u(1.0f), cw, look.u(20.0f), 0x30FFFFFF);
        Type.draw(canvas, count, x + pad + titleW + look.u(17.0f), y + look.u(11.0f) - Type.figureMiddle(canvas, Type.Face.BOLD, look.u(11.0f)), Type.Face.BOLD, look.u(11.0f), -1460801554);
        y += look.u(36.0f);
        float buttonH = look.u(42.0f);
        float listBottom = bottom - pad - buttonH - look.u(10.0f);
        LinkedHashMap<String, ArrayList<String>> places = new LinkedHashMap<String, ArrayList<String>>();
        for (String scope : scopes) {
            String place = WaypointService.place(scope);
            ArrayList<String> dims = (ArrayList<String>)places.get(place);
            if (dims == null) {
                dims = new ArrayList<String>();
                places.put(place, dims);
            }
            dims.add(scope);
        }
        String here = service.scope();
        canvas.clip(Math.round(x), Math.round(y), Math.round(x + w), Math.round(listBottom));
        int first = this.hits.size();
        float listTop = y;
        int sideScroll = this.side.offset();
        float cy = y - (float)sideScroll;
        float rowH = look.u(34.0f);
        float pickedY = -1.0f;
        for (Map.Entry entry : places.entrySet()) {
            String place = (String)entry.getKey();
            boolean current = place.equals(WaypointService.place(here));
            String label = WaypointsPage.placeName(place);
            PxArt.icon(canvas, place.startsWith("server:") ? "dim-server" : "sec-world", x + pad, cy + look.u(5.0f), look.u(18.0f), false, -1);
            Type.draw(canvas, HudMenu.fitBold(canvas, label, w - pad * 2.0f - look.u(60.0f), look.u(13.0f)), x + pad + look.u(26.0f), cy + look.u(14.0f) - Type.figureMiddle(canvas, Type.Face.BOLD, look.u(13.0f)), Type.Face.BOLD, look.u(13.0f), -1183762);
            if (current) {
                String tag = Lang.tr("menu.waypoints.you_here");
                float tw = Type.width(canvas, tag, Type.Face.BOLD, look.u(10.0f));
                this.pill(canvas, look, x + w - pad - tw - look.u(12.0f), cy + look.u(5.0f), tw + look.u(12.0f), look.u(18.0f), 861849165);
                Type.draw(canvas, tag, x + w - pad - tw - look.u(6.0f), cy + look.u(14.0f) - Type.figureMiddle(canvas, Type.Face.BOLD, look.u(10.0f)), Type.Face.BOLD, look.u(10.0f), MenuLook.ACCENT);
            }
            cy += look.u(30.0f);
            List dims = (List)entry.getValue();
            Collections.sort(dims, new Comparator<String>(){

                @Override
                public int compare(String a, String b) {
                    return WaypointsPage.dimOrder(WaypointService.dimension(a)) - WaypointsPage.dimOrder(WaypointService.dimension(b));
                }
            });
            for (Object scopeIter : dims) {
                final String scope = (String)scopeIter;
                boolean on = scope.equals(this.picked);
                if (on) {
                    pickedY = cy;
                }
                boolean over = Hits.over(mouseX, mouseY, Math.round(x + pad), Math.round(cy), Math.round(w - pad * 2.0f), Math.round(rowH));
                float lit = this.menu.hover("wp:dim:" + scope, over && !on, now);
                if (lit > 0.01f) {
                    this.block(canvas, look, x + pad, cy, w - pad * 2.0f, rowH, Math.round(20.0f * lit) << 24 | 0xFFFFFF);
                }
                String dimension = WaypointService.dimension(scope);
                PxArt.icon(canvas, WaypointsPage.dimIcon(dimension), x + pad + look.u(14.0f), cy + (rowH - look.u(18.0f)) / 2.0f, look.u(18.0f), false, -1);
                Type.draw(canvas, WaypointsPage.dimName(dimension), x + pad + look.u(40.0f), cy + rowH / 2.0f - Type.figureMiddle(canvas, Type.Face.REGULAR, look.u(12.5f)), Type.Face.REGULAR, look.u(12.5f), -1183762);
                String n = String.valueOf(service.list(scope).size());
                float nw = Type.width(canvas, n, Type.Face.BOLD, look.u(11.0f));
                Type.draw(canvas, n, x + w - pad - look.u(12.0f) - nw, cy + rowH / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, look.u(11.0f)), Type.Face.BOLD, look.u(11.0f), -2131890194);
                this.hits.add(Math.round(x + pad), Math.round(cy), Math.round(w - pad * 2.0f), Math.round(rowH), new Runnable(){

                    @Override
                    public void run() {
                        if (!scope.equals(WaypointsPage.this.picked)) {
                            UiSounds.tab();
                        }
                        WaypointsPage.this.picked = scope;
                        WaypointsPage.this.scroll = 0;
                        WaypointsPage.this.editing = null;
                    }
                });
                cy += rowH + look.u(2.0f);
            }
            cy += look.u(10.0f);
        }
        if (pickedY >= 0.0f) {
            float hy = this.menu.motion().to("wp:pickY", pickedY + (float)sideScroll, now) - (float)sideScroll;
            if (look.modern) {
                Gfx.roundRect(canvas, x + pad, hy, w - pad * 2.0f, rowH, look.u(9.0f), 777963085);
                Gfx.roundRect(canvas, x + pad, hy + look.u(7.0f), look.u(3.0f), rowH - look.u(14.0f), look.u(1.5f), MenuLook.ACCENT);
            } else {
                Px.bevel(canvas, x + pad, hy, w - pad * 2.0f, rowH, look.u(3.0f), 1079952973, 0x1AFFFFFF, look.u(1.0f), 0x33000000, look.u(2.0f));
                Gfx.rect(canvas, x + pad, hy, look.u(3.0f), rowH, MenuLook.ACCENT);
            }
        }
        this.side.measure(Math.round(cy + (float)sideScroll - listTop), Math.round(listBottom - listTop));
        this.side.area(Math.round(x), Math.round(listTop), Math.round(x + w), Math.round(listBottom));
        this.hits.clip(first, Math.round(listTop), Math.round(listBottom));
        canvas.unclip();
        float by = bottom - pad - buttonH;
        String add = Lang.tr("menu.waypoints.add_here");
        boolean addOver = Hits.over(mouseX, mouseY, Math.round(x + pad), Math.round(by), Math.round(w - pad * 2.0f), Math.round(buttonH));
        look.button(canvas, x + pad, by, w - pad * 2.0f, buttonH, "", MenuLook.Kind.GREEN, this.menu.hover("wp:add", addOver, now), false, look.u(13.0f));
        float aw = look.u(16.0f) + look.u(8.0f) + Type.width(canvas, add, Type.Face.BOLD, look.u(13.0f));
        float ax = x + pad + (w - pad * 2.0f - aw) / 2.0f;
        float lift = look.modern ? 0.0f : look.u(1.0f);
        PxArt.icon(canvas, "plus", ax, by + (buttonH - look.u(16.0f)) / 2.0f - lift, look.u(16.0f), true, MenuLook.ON_ACCENT);
        Type.draw(canvas, add, ax + look.u(24.0f), by + buttonH / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, look.u(13.0f)) - lift, Type.Face.BOLD, look.u(13.0f), MenuLook.ON_ACCENT);
        this.hits.add(Math.round(x + pad), Math.round(by), Math.round(w - pad * 2.0f), Math.round(buttonH), new Runnable(){

            @Override
            public void run() {
                WaypointsPage.this.addHere(service);
            }
        });
    }

    private void addHere(WaypointService service) {
        Waypoint made = service.quick();
        if (made == null && this.switchOn()) {
            made = service.quick();
        }
        if (made == null) {
            this.menu.say(Lang.tr("menu.waypoints.cant_add"), System.currentTimeMillis());
        } else {
            this.picked = service.scope();
            this.startEdit(made);
        }
    }

    private boolean switchOn() {
        ModuleState state;
        Hud hud = this.menu.hud();
        HudModule module = hud == null ? null : hud.registry().get("waypoints");
        ModuleState moduleState = state = hud == null ? null : hud.state("waypoints");
        if (module == null || state == null || !hud.available(module) || hud.blockedByServer(module)) {
            return false;
        }
        if (!state.enabled()) {
            state.enabled(true);
            hud.save();
        }
        return hud.active("waypoints");
    }

    static int dimOrder(String dimension) {
        if (dimension.endsWith("overworld")) {
            return 0;
        }
        if (dimension.endsWith("nether")) {
            return 1;
        }
        return dimension.endsWith("end") ? 2 : 3;
    }

    static String dimIcon(String dimension) {
        if (dimension.endsWith("nether")) {
            return "dim-nether";
        }
        if (dimension.endsWith("the_end") || dimension.endsWith(":end")) {
            return "dim-end";
        }
        return "sec-world";
    }

    static String dimName(String dimension) {
        if (dimension.endsWith("overworld")) {
            return Lang.tr("menu.waypoints.overworld");
        }
        if (dimension.endsWith("nether")) {
            return Lang.tr("menu.waypoints.nether");
        }
        if (dimension.endsWith("the_end")) {
            return Lang.tr("menu.waypoints.end");
        }
        int colon = dimension.indexOf(58);
        return colon < 0 ? dimension : dimension.substring(colon + 1);
    }

    static String placeName(String place) {
        if (place.startsWith("server:")) {
            String address = place.substring("server:".length());
            return address.endsWith(":25565") ? address.substring(0, address.length() - 6) : address;
        }
        if (place.startsWith("local:")) {
            return place.substring("local:".length());
        }
        return place;
    }

    private void list(HudCanvas canvas, Theme theme, MenuLook look, final WaypointService service, float x, float top, float w, float bottom, int mouseX, int mouseY, long now) {
        float fieldH = look.u(38.0f);
        String[] sorts = new String[]{Lang.tr("menu.waypoints.sort_near"), Lang.tr("menu.waypoints.sort_name"), Lang.tr("menu.waypoints.sort_new")};
        float sortW = 0.0f;
        for (String each : sorts) {
            sortW += look.u(30.0f) + Type.width(canvas, each, Type.Face.BOLD, look.u(13.0f)) + look.u(8.0f);
        }
        float fieldW = Math.max(look.u(200.0f), w - sortW - look.u(14.0f));
        look.field(canvas, x, top, fieldW, fieldH, this.query.toString(), Lang.tr("menu.waypoints.search"), this.searching, now);
        PxArt.icon(canvas, "search", x + fieldW - look.u(30.0f), top + (fieldH - look.u(14.0f)) / 2.0f, look.u(14.0f), true, -2131890194);
        this.hits.add(Math.round(x), Math.round(top), Math.round(fieldW), Math.round(fieldH), new Runnable(){

            @Override
            public void run() {
                WaypointsPage.this.searching = true;
                WaypointsPage.this.editing = null;
            }
        });
        this.menu.pills(canvas, "wp:sort", x + fieldW + look.u(14.0f), top + (fieldH - look.u(36.0f)) / 2.0f, sorts, null, this.sort, mouseX, mouseY, now, new HudMenu.Pick(){

            @Override
            public void pick(int index) {
                WaypointsPage.this.sort = index;
            }
        });
        float listTop = top + fieldH + look.u(14.0f);
        String scope = this.picked;
        ArrayList<Waypoint> marks = new ArrayList<Waypoint>(service.list(scope));
        String needle = this.query.toString().trim().toLowerCase(Locale.ROOT);
        if (!needle.isEmpty()) {
            ArrayList<Waypoint> found = new ArrayList<Waypoint>();
            for (Waypoint mark : marks) {
                if (!mark.name.toLowerCase(Locale.ROOT).contains(needle)) continue;
                found.add(mark);
            }
            marks = found;
        }
        final boolean here = scope.equals(service.scope());
        Collections.sort(marks, new Comparator<Waypoint>(){

            @Override
            public int compare(Waypoint a, Waypoint b) {
                if (WaypointsPage.this.sort == 1) {
                    return a.name.compareToIgnoreCase(b.name);
                }
                if (WaypointsPage.this.sort == 2 || !here) {
                    return Long.compare(b.createdAt, a.createdAt);
                }
                return Double.compare(service.distance(a), service.distance(b));
            }
        });
        if (marks.isEmpty()) {
            this.nothing(canvas, look, service, x, listTop, w, bottom, !needle.isEmpty(), here, mouseX, mouseY, now);
            return;
        }
        float rowH = look.u(64.0f);
        float gap = look.u(8.0f);
        int content = Math.round((float)marks.size() * (rowH + gap));
        this.scrollMax = Math.max(0, content - Math.round(bottom - listTop));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        canvas.clip(Math.round(x - look.u(2.0f)), Math.round(listTop), Math.round(x + w + look.u(2.0f)), Math.round(bottom));
        int first = this.hits.size();
        float y = listTop - (float)this.scroll;
        for (Waypoint mark : marks) {
            if (y + rowH >= listTop && y <= bottom) {
                boolean live = (float)mouseY >= listTop && (float)mouseY < bottom;
                this.menu.staggerIn(canvas, theme, now);
                this.card(canvas, look, service, scope, here, mark, x, y, w - look.u(10.0f), rowH, live ? mouseX : -100000, live ? mouseY : -100000, now);
                this.menu.staggerOut(canvas);
            }
            y += rowH + gap;
        }
        this.hits.clip(first, Math.round(listTop), Math.round(bottom));
        canvas.unclip();
        this.menu.scrollbarAt(canvas, theme, Math.round(x + w - look.u(4.0f)), Math.round(listTop), Math.round(bottom - listTop), content, this.scroll);
    }

    private void nothing(HudCanvas canvas, MenuLook look, final WaypointService service, float x, float top, float w, float bottom, boolean searched, boolean here, int mouseX, int mouseY, long now) {
        float cx = x + w / 2.0f;
        float cy = top + (bottom - top) / 2.0f - look.u(50.0f);
        float r = look.u(40.0f);
        Gfx.circle(canvas, cx, cy, r, look.modern ? 0x14FFFFFF : 0x1AFFFFFF);
        float icon = look.u(44.0f);
        PxArt.icon(canvas, searched ? "search" : "flag", cx - icon / 2.0f, cy - icon / 2.0f, icon, searched, -5196614);
        String title = searched ? Lang.tr("menu.waypoints.nothing_found") : Lang.tr("menu.waypoints.empty");
        float tw = Type.width(canvas, title, Type.Face.BOLD, look.u(16.0f));
        Type.draw(canvas, title, cx - tw / 2.0f, cy + r + look.u(16.0f), Type.Face.BOLD, look.u(16.0f), -1183762);
        String hint = searched ? Lang.tr("menu.waypoints.nothing_found_hint") : Lang.tr("menu.waypoints.empty_hint");
        float ly = cy + r + look.u(42.0f);
        for (String line : HudMenu.wrapFace(canvas, hint, Math.min(w - look.u(40.0f), look.u(460.0f)), look.u(12.0f), Type.Face.REGULAR)) {
            float lw = Type.width(canvas, line, Type.Face.REGULAR, look.u(12.0f));
            Type.draw(canvas, line, cx - lw / 2.0f, ly, Type.Face.REGULAR, look.u(12.0f), -2131890194);
            ly += look.u(17.0f);
        }
        if (searched || !here) {
            return;
        }
        String add = Lang.tr("menu.waypoints.add_here");
        float bw = Type.width(canvas, add, Type.Face.BOLD, look.u(13.0f)) + look.u(60.0f);
        float bh = look.u(38.0f);
        float bx = cx - bw / 2.0f;
        float by = ly + look.u(10.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh));
        look.button(canvas, bx, by, bw, bh, add, MenuLook.Kind.DARK, this.menu.hover("wp:add2", over, now), false, look.u(13.0f));
        this.hits.add(Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh), new Runnable(){

            @Override
            public void run() {
                WaypointsPage.this.addHere(service);
            }
        });
    }

    private void card(HudCanvas canvas, MenuLook look, final WaypointService service, final String scope, boolean here, final Waypoint mark, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.menu.hover("wp:card:" + mark.id, over, now);
        if (look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, look.u(14.0f), MenuLook.mix(-15066339, -14671580, lit));
            Gfx.outline(canvas, x, y, w, h, look.u(14.0f), Math.max(look.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale())), MenuLook.mix(0xFFFFFFF, 0x24FFFFFF, lit));
        } else {
            Px.framed(canvas, x, y, w, h, look.u(5.0f), MenuLook.mix(-13947599, -11907756, lit), look.u(2.0f), look.u(4.0f), MenuLook.mix(-14474201, -14013650, lit), 0xFFFFFFF, look.u(2.0f), 0x59000000, look.u(4.0f));
        }
        int colour = 0xFF000000 | mark.color;
        float box = look.u(40.0f);
        float bx = x + look.u(12.0f);
        float by = y + (h - box) / 2.0f;
        if (look.modern) {
            Gfx.roundRect(canvas, bx, by, box, box, look.u(10.0f), colour & 0xFFFFFF | 0x33000000);
        } else {
            Gfx.notch(canvas, bx, by, box, box, look.u(4.0f), Px.blend(-15197924, colour & 0xFFFFFF | 0x40000000));
            Gfx.notchRing(canvas, bx, by, box, box, look.u(4.0f), look.u(2.0f), colour);
        }
        PxArt.icon(canvas, mark.kind == Waypoint.Kind.DEATH ? "alert" : "flag", bx + look.u(8.0f), by + look.u(8.0f), box - look.u(16.0f), mark.kind != Waypoint.Kind.DEATH, mark.kind == Waypoint.Kind.DEATH ? -1 : colour);
        boolean edit = mark.id.equals(this.editing);
        float tx = bx + box + look.u(14.0f);
        final String shareText = WaypointShare.text(scope, mark);
        FriendsFeed friends = HudMenu.feed();
        boolean sendable = shareText != null && friends != null && friends.signedIn() && !friends.friends().isEmpty();
        float actions = look.u(sendable ? 208.0f : 170.0f);
        if (edit) {
            look.field(canvas, tx, y + look.u(6.0f), Math.min(look.u(300.0f), w - (tx - x) - actions - look.u(20.0f)), look.u(28.0f), this.draft.toString(), mark.name, true, now);
            float sx = tx;
            float size = look.u(16.0f);
            for (final int c : WAYPOINT_COLORS) {
                boolean chosen;
                boolean bl = chosen = (mark.color & 0xFFFFFF) == c;
                if (chosen) {
                    this.block(canvas, look, sx - look.u(2.0f), y + look.u(40.0f) - look.u(2.0f), size + look.u(4.0f), size + look.u(4.0f), -1);
                }
                this.block(canvas, look, sx, y + look.u(40.0f), size, size, 0xFF000000 | c);
                this.hits.add(Math.round(sx), Math.round(y + look.u(40.0f)), Math.round(size), Math.round(size), new Runnable(){

                    @Override
                    public void run() {
                        service.recolor(scope, mark.id, c);
                    }
                });
                sx += size + look.u(8.0f);
            }
        } else {
            double distance;
            Type.draw(canvas, HudMenu.fitBold(canvas, mark.name, w - (tx - x) - actions - look.u(20.0f), look.u(15.0f)), tx, y + look.u(13.0f), Type.Face.BOLD, look.u(15.0f), -1183762);
            String place = String.format(Locale.ROOT, "X %d \u00b7 Y %d \u00b7 Z %d", Math.round(mark.x), Math.round(mark.y), Math.round(mark.z));
            Type.draw(canvas, place, tx, y + look.u(36.0f), Type.Face.REGULAR, look.u(12.0f), -2131890194);
            double d = distance = here ? service.distance(mark) : -1.0;
            if (distance >= 0.0) {
                String far = Lang.tr("menu.waypoints.meters", Math.round(distance));
                float fw = Type.width(canvas, far, Type.Face.BOLD, look.u(11.5f)) + look.u(16.0f);
                float fx = tx + Type.width(canvas, place, Type.Face.REGULAR, look.u(12.0f)) + look.u(12.0f);
                this.pill(canvas, look, fx, y + look.u(33.0f), fw, look.u(20.0f), colour & 0xFFFFFF | 0x2E000000);
                Type.draw(canvas, far, fx + look.u(8.0f), y + look.u(43.0f) - Type.figureMiddle(canvas, Type.Face.BOLD, look.u(11.5f)), Type.Face.BOLD, look.u(11.5f), colour);
            }
        }
        float b = look.u(32.0f);
        float ay = y + (h - b) / 2.0f;
        float ax = x + w - look.u(12.0f) - look.u(46.0f);
        boolean visible = mark.visible;
        look.toggle(canvas, ax + look.u(4.0f), y + (h - look.u(22.0f)) / 2.0f, this.menu.motion().to("wp:show:" + mark.id, visible ? 1.0f : 0.0f, now));
        this.hits.add(Math.round(ax), Math.round(y), look.ui(50.0f), Math.round(h), new Runnable(){

            @Override
            public void run() {
                service.show(scope, mark.id, !mark.visible);
                UiSounds.toggle(!mark.visible);
            }
        });
        this.action(canvas, look, ax -= b + look.u(10.0f), ay, b, look.modern ? "mo-trash" : "trash", "wp:d:" + mark.id, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                service.remove(scope, mark.id);
                if (mark.id.equals(WaypointsPage.this.editing)) {
                    WaypointsPage.this.editing = null;
                }
            }
        });
        this.action(canvas, look, ax -= b + look.u(6.0f), ay, b, edit ? "check" : (look.modern ? "mo-pencil" : "edit"), "wp:e:" + mark.id, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                if (mark.id.equals(WaypointsPage.this.editing)) {
                    WaypointsPage.this.finishEdit(service);
                } else {
                    WaypointsPage.this.startEdit(mark);
                }
            }
        });
        if (sendable) {
            final int menuX = Math.round((ax -= b + look.u(6.0f)) + b);
            final int menuY = Math.round(ay + b);
            this.action(canvas, look, ax, ay, b, "send", "wp:s:" + mark.id, mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    WaypointsPage.this.sendToFriend(shareText, menuX, menuY);
                }
            });
        }
    }

    private void sendToFriend(final String text, int x, int y) {
        List<FriendsCodec.Friend> targets;
        final FriendsFeed feed = HudMenu.feed();
        List<FriendsCodec.Friend> list = targets = feed == null ? Collections.emptyList() : WaypointsPage.shareTargets(feed.friends());
        if (targets.isEmpty()) {
            this.menu.say(Lang.tr("menu.waypoints.send_no_friends"), System.currentTimeMillis());
            return;
        }
        ArrayList<String> labels = new ArrayList<String>(targets.size());
        for (FriendsCodec.Friend friend : targets) {
            labels.add(FriendsPage.nameOf(friend));
        }
        this.menu.menuList(x, y, labels, new HudMenu.Pick(){

            @Override
            public void pick(int index) {
                final String name = FriendsPage.nameOf((FriendsCodec.Friend)targets.get(index));
                feed.send(((FriendsCodec.Friend)targets.get((int)index)).userId, text, new FriendsFeed.Done(){

                    @Override
                    public void done(String error) {
                        WaypointsPage.this.menu.say(error != null ? error : Lang.tr("menu.waypoints.sent_to", name), System.currentTimeMillis());
                    }
                });
            }
        });
    }

    static List<FriendsCodec.Friend> shareTargets(List<FriendsCodec.Friend> all) {
        ArrayList sorted = new ArrayList(all);
        Collections.sort(sorted, new Comparator<FriendsCodec.Friend>(){

            @Override
            public int compare(FriendsCodec.Friend a, FriendsCodec.Friend b) {
                if (a.online != b.online) {
                    return a.online ? -1 : 1;
                }
                return Long.compare(b.lastMessageAt, a.lastMessageAt);
            }
        });
        return sorted.size() > 8 ? new ArrayList(sorted.subList(0, 8)) : sorted;
    }

    private void action(HudCanvas canvas, MenuLook look, float x, float y, float b, String icon, String key, int mouseX, int mouseY, long now, Runnable run) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(b), Math.round(b));
        look.iconPlate(canvas, x, y, b, b, this.menu.hover(key, over, now), false);
        float i = b * 0.5f;
        PxArt.icon(canvas, icon, x + (b - i) / 2.0f, y + (b - i) / 2.0f - (look.modern ? 0.0f : look.u(1.0f)), i, true, -1183762);
        this.hits.add(Math.round(x), Math.round(y), Math.round(b), Math.round(b), run);
    }

    private void pill(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, int fill) {
        if (look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, h / 2.0f, fill);
        } else {
            Gfx.notch(canvas, x, y, w, h, look.u(2.0f), fill);
        }
    }

    private void block(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, int fill) {
        if (look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, Math.min(h / 2.0f, look.u(8.0f)), fill);
        } else {
            Gfx.notch(canvas, x, y, w, h, Math.min(h / 3.0f, look.u(3.0f)), fill);
        }
    }

    private void startEdit(Waypoint mark) {
        this.editing = mark.id;
        this.searching = false;
        this.draft.setLength(0);
        this.draft.append(mark.name);
    }

    private void finishEdit(WaypointService service) {
        if (this.editing != null && service != null && this.draft.length() > 0) {
            service.rename(this.picked, this.editing, this.draft.toString());
        }
        this.editing = null;
        this.draft.setLength(0);
    }

    @Override
    boolean typing() {
        return this.editing != null || this.searching;
    }

    @Override
    boolean type(char character) {
        if (character < ' ') {
            return this.typing();
        }
        if (this.editing != null) {
            if (this.draft.length() < 32) {
                this.draft.append(character);
            }
            return true;
        }
        if (this.searching) {
            if (this.query.length() < 32) {
                this.query.append(character);
                this.scroll = 0;
            }
            return true;
        }
        return false;
    }

    @Override
    boolean backspace() {
        StringBuilder text;
        StringBuilder stringBuilder = this.editing != null ? this.draft : (text = this.searching ? this.query : null);
        if (text == null) {
            return false;
        }
        if (text.length() > 0) {
            text.setLength(text.length() - 1);
        }
        return true;
    }

    @Override
    boolean key(int code, boolean enter) {
        if (this.editing != null) {
            if (enter) {
                this.finishEdit(WaypointHooks.service());
            }
            return true;
        }
        if (this.searching) {
            if (enter) {
                this.searching = false;
            }
            return true;
        }
        return false;
    }

    @Override
    boolean back() {
        if (this.editing != null) {
            this.editing = null;
            this.draft.setLength(0);
            return true;
        }
        if (this.searching) {
            this.searching = false;
            return true;
        }
        return false;
    }

    @Override
    void left() {
        this.editing = null;
        this.searching = false;
        this.draft.setLength(0);
    }
}

