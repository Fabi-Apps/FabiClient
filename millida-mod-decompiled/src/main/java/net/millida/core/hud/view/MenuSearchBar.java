/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.MenuSearch;
import net.millida.core.i18n.Lang;

final class MenuSearchBar {
    static final long OPEN_MILLIS = 160L;
    static final long LIST_MILLIS = 120L;
    static final float FIELD_WIDTH = 380.0f;
    static final float ROW_HEIGHT = 36.0f;
    static final float LIST_PAD = 4.0f;
    static final int VISIBLE_ROWS = 7;
    static final int RESULT_LIMIT = 40;
    static final int QUERY_LIMIT = 40;
    static final int RECENT_LIMIT = 5;
    private static final String[] POPULAR = new String[]{"crosshair", "fps", "weather", "own_nametag"};
    private static final LinkedList<String> RECENT = new LinkedList();
    private final HudMenu menu;
    private final StringBuilder query = new StringBuilder();
    private boolean open;
    private boolean shown;
    private List<MenuSearch.Item> index = Collections.emptyList();
    private List<Row> rows = Collections.emptyList();
    private int active;
    private int top;
    private float fieldX;
    private float fieldY;
    private float fieldW;
    private float fieldH;
    private float listX;
    private float listY;
    private float listW;
    private float listH;
    private int mouseX = -100000;
    private int mouseY = -100000;
    private int rowStep;

    MenuSearchBar(HudMenu menu) {
        this.menu = menu;
    }

    boolean isOpen() {
        return this.open;
    }

    String query() {
        return this.query.toString();
    }

    void frame() {
        if (this.open && !this.shown) {
            this.close();
        }
        this.shown = false;
    }

    boolean available() {
        return this.shown;
    }

    boolean covers(int x, int y) {
        return !(!this.open && !(this.listH > 0.0f) || !MenuSearchBar.inside(x, y, this.fieldX, this.fieldY, this.fieldW, this.fieldH) && !MenuSearchBar.inside(x, y, this.listX, this.listY, this.listW, this.listH));
    }

    private static boolean inside(int x, int y, float rx, float ry, float rw, float rh) {
        return rw > 0.0f && (float)x >= rx && (float)x < rx + rw && (float)y >= ry && (float)y < ry + rh;
    }

    void open(String typed) {
        if (!this.open) {
            this.open = true;
            this.query.setLength(0);
            this.index = MenuSearch.index(this.menu.hud(), this.menu.tabs());
        }
        if (typed != null && this.query.length() + typed.length() <= 40) {
            this.query.append(typed);
        }
        this.refresh();
    }

    boolean close() {
        if (!this.open) {
            return false;
        }
        this.open = false;
        this.query.setLength(0);
        this.rows = Collections.emptyList();
        this.index = Collections.emptyList();
        return true;
    }

    boolean type(char character) {
        if (character >= ' ' && character != '\u007f' && this.query.length() < 40) {
            this.query.append(character);
            this.refresh();
        }
        return true;
    }

    boolean backspace() {
        if (this.query.length() > 0) {
            this.query.setLength(this.query.length() - 1);
            this.refresh();
        }
        return true;
    }

    boolean key(boolean enter, int vertical) {
        if (enter) {
            this.activate(this.active);
            return true;
        }
        if (vertical != 0 && !this.rows.isEmpty()) {
            this.active = (this.active + vertical + this.rows.size()) % this.rows.size();
            this.keepVisible();
            return true;
        }
        return false;
    }

    int wheelStep(int x, int y) {
        if (!this.open || !MenuSearchBar.inside(x, y, this.listX, this.listY, this.listW, this.listH)) {
            return -1;
        }
        return this.rows.size() > 7 ? this.rowStep : 0;
    }

    boolean scroll(int x, int y, double amount) {
        if (!this.open || !MenuSearchBar.inside(x, y, this.listX, this.listY, this.listW, this.listH)) {
            return false;
        }
        int most = Math.max(0, this.rows.size() - 7);
        this.top = Math.max(0, Math.min(most, this.top + (amount > 0.0 ? -1 : 1)));
        return true;
    }

    private void refresh() {
        ArrayList<Row> out = new ArrayList<Row>();
        String text = this.query.toString();
        if (text.trim().isEmpty()) {
            for (String each : RECENT) {
                out.add(new Row(null, each, true));
            }
            for (String id : POPULAR) {
                String name;
                HudModule module = this.menu.hud().registry().get(id);
                if (module == null || !this.menu.hud().listed(module) || out.size() >= 7 || RECENT.contains(name = ModuleText.name(module))) continue;
                out.add(new Row(null, name, false));
            }
        } else {
            for (MenuSearch.Hit hit : MenuSearch.find(this.index, text, 40)) {
                out.add(new Row(hit, null, false));
            }
        }
        this.rows = out;
        this.active = 0;
        this.top = 0;
    }

    private void keepVisible() {
        if (this.active < this.top) {
            this.top = this.active;
        } else if (this.active >= this.top + 7) {
            this.top = this.active - 7 + 1;
        }
    }

    private void activate(int which) {
        if (which < 0 || which >= this.rows.size()) {
            return;
        }
        Row row = this.rows.get(which);
        if (row.fill != null) {
            this.query.setLength(0);
            this.query.append(row.fill);
            this.refresh();
            return;
        }
        MenuSearchBar.remember(this.query.toString().trim());
        MenuSearch.Item item = row.hit.item;
        this.close();
        this.menu.openFound(item);
    }

    private static void remember(String text) {
        if (text.isEmpty()) {
            return;
        }
        RECENT.remove(text);
        RECENT.addFirst(text);
        while (RECENT.size() > 5) {
            RECENT.removeLast();
        }
    }

    void header(HudCanvas canvas, MenuLook look, float x, float y, float width, float height, int mouseX, int mouseY, long now) {
        this.shown = true;
        float progress = 1.0f;
        this.fieldX = x;
        this.fieldY = y;
        this.fieldW = width;
        this.fieldH = height;
        look.well(canvas, x, y, width, height);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(width), Math.round(height));
        float lit = this.menu.hover("search:icon", over, now);
        float icon = look.u(16.0f);
        float pad = (height - icon) / 2.0f;
        PxArt.icon(canvas, "search", x + pad, y + pad, icon, true, this.open ? -1183762 : MenuLook.mix(-1460801554, -1183762, lit));
        this.text(canvas, look, x + pad + icon + look.u(8.0f), y, x + width - look.u(10.0f), height, progress, now);
        this.menu.hits().add(Math.round(x), Math.round(y), Math.round(width), Math.round(height), new Runnable(){

            @Override
            public void run() {
                if (!MenuSearchBar.this.open) {
                    MenuSearchBar.this.open(null);
                }
            }
        });
    }

    private void text(HudCanvas canvas, MenuLook look, float left, float y, float right, float height, float alpha, long now) {
        float size = look.u(14.0f);
        float ty = y + (height - size * 1.2f) / 2.0f;
        String typed = this.query.toString();
        boolean empty = typed.isEmpty();
        float room = right - left;
        float typedW = empty ? 0.0f : Type.width(canvas, typed, Type.Face.BOLD, size);
        float shift = Math.min(0.0f, room - typedW - look.u(4.0f));
        canvas.clip(Math.round(left), Math.round(y), Math.round(right), Math.round(y + height));
        Gfx.pushAlpha(alpha);
        if (empty) {
            Type.draw(canvas, Lang.tr("menu.search"), left, ty, Type.Face.REGULAR, size, -2131890194);
        } else {
            Type.draw(canvas, typed, left + shift, ty, Type.Face.BOLD, size, -1183762);
        }
        if (this.open && now / 500L % 2L == 0L) {
            Gfx.rect(canvas, left + shift + typedW + look.u(1.0f), ty, look.u(2.0f), size * 1.2f, -1183762);
        }
        Gfx.popAlpha();
        canvas.unclip();
    }

    void dropdown(HudCanvas canvas, MenuLook look, int mouseX, int mouseY, long now) {
        boolean nothing;
        float alpha = this.menu.motion().to("search:list", this.open ? 1.0f : 0.0f, now, 120L);
        boolean moved = mouseX != this.mouseX || mouseY != this.mouseY;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        this.listH = 0.0f;
        boolean bl = nothing = this.rows.isEmpty() && this.query.toString().trim().length() > 0;
        if (!this.open || alpha <= 0.01f || this.rows.isEmpty() && !nothing) {
            return;
        }
        float rowH = look.u(36.0f);
        this.rowStep = Math.round(rowH);
        float pad = look.u(4.0f);
        int visible = Math.max(1, Math.min(7, this.rows.size()));
        this.listX = this.fieldX;
        this.listY = this.fieldY + this.fieldH + look.u(6.0f);
        this.listW = this.fieldW;
        this.listH = pad * 2.0f + rowH * (float)visible;
        Gfx.pushAlpha(alpha);
        look.well(canvas, this.listX, this.listY, this.listW, this.listH);
        this.menu.hits().add(Math.round(this.listX), Math.round(this.listY), Math.round(this.listW), Math.round(this.listH), new Runnable(){

            @Override
            public void run() {
            }
        });
        if (nothing) {
            float size = look.u(13.0f);
            Type.draw(canvas, Lang.tr("menu.modules.not_found"), this.listX + pad + look.u(10.0f), this.listY + pad + (rowH - size * 1.2f) / 2.0f, Type.Face.REGULAR, size, -2131890194);
            Gfx.popAlpha();
            return;
        }
        float rowX = this.listX + pad;
        float rowW = this.listW - pad * 2.0f - (this.rows.size() > 7 ? look.u(8.0f) : 0.0f);
        int i = this.top;
        while (i < Math.min(this.rows.size(), this.top + 7)) {
            float rowY = this.listY + pad + (float)(i - this.top) * rowH;
            boolean over = Hits.over(mouseX, mouseY, Math.round(rowX), Math.round(rowY), Math.round(rowW), Math.round(rowH));
            if (over && moved) {
                this.active = i;
            }
            if (i == this.active) {
                look.tile(canvas, rowX, rowY, rowW, rowH, false, 1.0f);
            }
            this.row(canvas, look, this.rows.get(i), rowX, rowY, rowW, rowH);
            final int which = i++;
            this.menu.hits().add(Math.round(rowX), Math.round(rowY), Math.round(rowW), Math.round(rowH), new Runnable(){

                @Override
                public void run() {
                    MenuSearchBar.this.activate(which);
                }
            });
        }
        if (this.rows.size() > 7) {
            float trackTop = this.listY + pad;
            float trackH = this.listH - pad * 2.0f;
            float thumbH = Math.max(look.u(24.0f), trackH * 7.0f / (float)this.rows.size());
            float thumbY = trackTop + (trackH - thumbH) * (float)this.top / (float)Math.max(1, this.rows.size() - 7);
            look.scrollbar(canvas, this.listX + this.listW - pad - look.u(6.0f), trackTop, trackH, thumbY, thumbH);
        }
        Gfx.popAlpha();
    }

    private void row(HudCanvas canvas, MenuLook look, Row row, float x, float y, float width, float height) {
        String separator;
        float sepW;
        float crumbRoom;
        float icon = look.u(24.0f);
        float ix = x + look.u(8.0f);
        float iy = y + (height - icon) / 2.0f;
        float size = look.u(13.0f);
        float metaSize = look.u(12.0f);
        float ty = y + (height - size * 1.2f) / 2.0f;
        float tx = ix + icon + look.u(10.0f);
        float right = x + width - look.u(10.0f);
        if (row.hit == null) {
            if (!PxArt.icon(canvas, row.recent ? "restart" : "search", ix + look.u(4.0f), iy + look.u(4.0f), icon - look.u(8.0f), true, -2131890194)) {
                PxArt.icon(canvas, "search", ix + look.u(4.0f), iy + look.u(4.0f), icon - look.u(8.0f), true, -2131890194);
            }
            String meta = row.recent ? Lang.tr("menu.search.recent") : Lang.tr("menu.search.popular");
            String text = HudMenu.fitBold(canvas, row.fill, (right - tx) * 0.7f, size);
            float drawn = Type.draw(canvas, text, tx, ty, Type.Face.BOLD, size, -1183762);
            float mx = tx + drawn + look.u(8.0f);
            Type.draw(canvas, HudMenu.fitFace(canvas, meta, right - mx, metaSize, Type.Face.REGULAR), mx, y + (height - metaSize * 1.2f) / 2.0f, Type.Face.REGULAR, metaSize, -2131890194);
            return;
        }
        MenuSearch.Item item = row.hit.item;
        if (item.moduleId != null) {
            PxArt.module(canvas, item.moduleId, ix, iy, icon);
        } else if (item.tab != null) {
            PxArt.icon(canvas, item.tab.icon, ix, iy, icon, false, -1);
        }
        String meta = item.tab == null ? "" : item.tab.title();
        float room = right - tx;
        float metaW = Math.min(Type.width(canvas, meta, Type.Face.REGULAR, metaSize), room * 0.3f);
        float nameRoom = room - metaW - look.u(8.0f);
        String title = HudMenu.fitBold(canvas, item.title, nameRoom, size);
        float titleW = Type.width(canvas, title, Type.Face.BOLD, size);
        float cx = tx;
        if (item.crumb != null && (crumbRoom = nameRoom - titleW - (sepW = Type.width(canvas, separator = " \u203a ", Type.Face.REGULAR, size))) > look.u(30.0f)) {
            String crumb = HudMenu.fitFace(canvas, item.crumb, crumbRoom, size, Type.Face.REGULAR);
            cx += MenuSearchBar.marked(canvas, crumb, item.crumb, row.hit.tokens, cx, ty, Type.Face.REGULAR, size, -1460801554);
            cx += Type.draw(canvas, separator, cx, ty, Type.Face.REGULAR, size, -2131890194);
        }
        cx += MenuSearchBar.marked(canvas, title, item.title, row.hit.tokens, cx, ty, Type.Face.BOLD, size, -1183762);
        float mx = cx + look.u(8.0f);
        Type.draw(canvas, HudMenu.fitFace(canvas, meta, right - mx, metaSize, Type.Face.REGULAR), mx, y + (height - metaSize * 1.2f) / 2.0f, Type.Face.REGULAR, metaSize, -2131890194);
    }

    private static float marked(HudCanvas canvas, String shown, String full, List<String> tokens, float x, float y, Type.Face face, float size, int colour) {
        boolean[] marks = MenuSearch.marks(full, tokens);
        boolean cut = !shown.equals(full);
        float drawn = 0.0f;
        int start = 0;
        while (start < shown.length()) {
            int end;
            boolean lit = start < marks.length && (!cut || start != shown.length() - 1) && marks[start];
            for (end = start + 1; end < shown.length(); ++end) {
                boolean next;
                boolean bl = next = end < marks.length && (!cut || end != shown.length() - 1) && marks[end];
                if (next != lit) break;
            }
            drawn += Type.draw(canvas, shown.substring(start, end), x + drawn, y, face, size, lit ? MenuLook.ACCENT : colour);
            start = end;
        }
        return drawn;
    }

    private static final class Row {
        final MenuSearch.Hit hit;
        final String fill;
        final boolean recent;

        Row(MenuSearch.Hit hit, String fill, boolean recent) {
            this.hit = hit;
            this.fill = fill;
            this.recent = recent;
        }
    }
}

