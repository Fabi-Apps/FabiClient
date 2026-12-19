/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.millida.core.chat.ChatTabs;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.i18n.Lang;

public final class ChatTabsView {
    public static final float ROW = 11.0f;
    public static final float GAP = 2.0f;
    static final float PAD = 4.0f;
    static final float TEXT = 7.0f;
    static final float BADGE_TEXT = 6.0f;
    static final float FIELD = 112.0f;
    static final int ARROW_ROWS = 3;
    static final int BACKDROP = -804121836;
    static final int MUTED = -1712459794;
    private static final ChatTabsView CLIENT = new ChatTabsView();
    private final List<Hit> hits = new ArrayList<Hit>();

    public static ChatTabsView client() {
        return CLIENT;
    }

    public static float linesTop(float bottom, float fullHeight, float line, int shown) {
        if (shown < 0 || line <= 0.0f) {
            return bottom - fullHeight;
        }
        int page = (int)Math.floor(fullHeight / line + 0.001f);
        return bottom - (float)Math.min(shown, page) * line;
    }

    public synchronized void render(HudCanvas canvas, ChatTabs model, float left, float top, float width, int mouseX, int mouseY) {
        ChatTabs.Tab tab;
        float w;
        float right;
        this.hits.clear();
        ChatTabs.Options options = model.options();
        float searchLeft = right = left + Math.max(width, 160.0f);
        if (options.search) {
            searchLeft = this.drawSearch(canvas, model, right, top, mouseX, mouseY);
        }
        if (!options.tabs) {
            return;
        }
        float x = left;
        Iterator<ChatTabs.Tab> iterator = model.tabs().iterator();
        while (iterator.hasNext() && !(x + (w = this.tabWidth(canvas, tab = iterator.next())) + 11.0f + 2.0f > searchLeft - 2.0f)) {
            this.drawTab(canvas, tab, x, top, w, ChatTabsView.inside(mouseX, mouseY, x, top, w, 11.0f));
            this.hits.add(new Hit(x, top, w, 11.0f, Action.TAB, tab));
            x += w + 2.0f;
        }
        this.button(canvas, 57665, x, top, Action.PLUS, mouseX, mouseY, model.adding());
    }

    private float tabWidth(HudCanvas canvas, ChatTabs.Tab tab) {
        float w = Type.width(canvas, ChatTabsView.title(tab), Type.Face.REGULAR, 7.0f) + 8.0f;
        if (tab.unread > 0) {
            w += Type.width(canvas, ChatTabsView.badge(tab.unread), Type.Face.BOLD, 6.0f) + 4.0f + 2.0f;
        }
        return (float)Math.ceil(w);
    }

    private void drawTab(HudCanvas canvas, ChatTabs.Tab tab, float x, float y, float w, boolean hover) {
        int fill = tab.active ? -13947856 : (hover ? -14474201 : -804121836);
        Gfx.roundRect(canvas, x, y, w, 11.0f, 2.0f, fill);
        if (tab.active) {
            Gfx.rect(canvas, x + 1.0f, y + 11.0f - 1.0f, w - 2.0f, 1.0f, MenuLook.ACCENT);
        }
        float textY = y + 1.2999997f;
        float drawn = Type.draw(canvas, ChatTabsView.title(tab), x + 4.0f, textY, Type.Face.REGULAR, 7.0f, tab.active ? -1183762 : -6644317);
        if (tab.unread > 0) {
            String count = ChatTabsView.badge(tab.unread);
            float bw = Type.width(canvas, count, Type.Face.BOLD, 6.0f) + 4.0f;
            float bx = x + 4.0f + drawn + 2.0f;
            Gfx.roundRect(canvas, bx, y + 2.0f, bw, 7.0f, 3.0f, MenuLook.ACCENT);
            Type.draw(canvas, count, bx + 2.0f, y + 1.8999999f, Type.Face.BOLD, 6.0f, MenuLook.ON_ACCENT);
        }
    }

    static String badge(int unread) {
        return unread > 99 ? "99+" : String.valueOf(unread);
    }

    static String title(ChatTabs.Tab tab) {
        switch (tab.kind) {
            case SERVER: {
                return Lang.tr("chat_tabs.tab.server");
            }
            case MILLIDA: {
                return "FabiClient";
            }
            case PARTY: {
                return Lang.tr("chat_tabs.tab.party");
            }
        }
        return tab.title;
    }

    private float drawSearch(HudCanvas canvas, ChatTabs model, float right, float top, int mouseX, int mouseY) {
        if (!model.searchOpen()) {
            float x = right - 11.0f;
            this.button(canvas, 57685, x, top, Action.SEARCH, mouseX, mouseY, false);
            return x;
        }
        float x = right - 11.0f;
        this.button(canvas, 57778, x, top, Action.CLOSE, mouseX, mouseY, false);
        this.arrowButton(canvas, false, x -= 12.0f, top, Action.NEWER, mouseX, mouseY);
        this.arrowButton(canvas, true, x -= 12.0f, top, Action.OLDER, mouseX, mouseY);
        Gfx.roundRect(canvas, x -= 114.0f, top, 112.0f, 11.0f, 2.0f, -15855856);
        Gfx.rect(canvas, x + 1.0f, top + 11.0f - 1.0f, 110.0f, 1.0f, MenuLook.ACCENT_LO);
        Type.icon(canvas, 57685, x + 1.0f, top + 1.0f, 9.0f, -1712459794);
        String query = model.query();
        String counter = query.isEmpty() ? "" : (model.matchCount() == 0 ? Lang.tr("chat_tabs.search.none") : model.matchIndex() + "/" + model.matchCount());
        float counterW = Type.width(canvas, counter, Type.Face.REGULAR, 7.0f);
        float textX = x + 11.0f + 1.0f;
        float textY = top + 1.2999997f;
        float room = 101.0f - counterW - 8.0f;
        if (query.isEmpty()) {
            Type.draw(canvas, Type.fit(canvas, Lang.tr("chat_tabs.search.hint"), Type.Face.REGULAR, 7.0f, room), textX, textY, Type.Face.REGULAR, 7.0f, -2131890194);
        } else {
            Type.draw(canvas, Type.fit(canvas, query, Type.Face.REGULAR, 7.0f, room), textX, textY, Type.Face.REGULAR, 7.0f, -1183762);
            Type.draw(canvas, counter, x + 112.0f - 4.0f - counterW, textY, Type.Face.REGULAR, 7.0f, -1712459794);
        }
        return x;
    }

    private void button(HudCanvas canvas, int icon, float x, float y, Action action, int mouseX, int mouseY, boolean on) {
        boolean hover = ChatTabsView.inside(mouseX, mouseY, x, y, 11.0f, 11.0f);
        Gfx.roundRect(canvas, x, y, 11.0f, 11.0f, 2.0f, hover || on ? -13947856 : -804121836);
        if (on) {
            Gfx.rect(canvas, x + 1.0f, y + 11.0f - 1.0f, 9.0f, 1.0f, MenuLook.ACCENT);
        }
        Type.icon(canvas, icon, x + 1.0f, y + 1.0f, 9.0f, hover || on ? -1183762 : -6644317);
        this.hits.add(new Hit(x, y, 11.0f, 11.0f, action, null));
    }

    private void arrowButton(HudCanvas canvas, boolean up, float x, float y, Action action, int mouseX, int mouseY) {
        boolean hover = ChatTabsView.inside(mouseX, mouseY, x, y, 11.0f, 11.0f);
        Gfx.roundRect(canvas, x, y, 11.0f, 11.0f, 2.0f, hover ? -13947856 : -804121836);
        int ink = hover ? -1183762 : -6644317;
        float centre = x + 5.5f;
        float first = y + 4.0f;
        for (int row = 0; row < 3; ++row) {
            int half = up ? row : 2 - row;
            Gfx.rect(canvas, centre - (float)half - 0.5f, first + (float)row, half * 2 + 1, 1.0f, ink);
        }
        this.hits.add(new Hit(x, y, 11.0f, 11.0f, action, null));
    }

    private static boolean inside(int px, int py, float x, float y, float w, float h) {
        return (float)px >= x && (float)px < x + w && (float)py >= y && (float)py < y + h;
    }

    public synchronized boolean press(ChatTabs model, int x, int y, int button) {
        for (Hit hit : this.hits) {
            if (!hit.contains(x, y)) continue;
            switch (hit.action.ordinal()) {
                case 0: {
                    if (button == 1 && hit.tab.kind == ChatTabs.TabKind.FRIEND) {
                        model.closeTab(hit.tab.id);
                        break;
                    }
                    if (button != 0) break;
                    model.select(hit.tab.id);
                    break;
                }
                case 1: {
                    model.requestPlus();
                    break;
                }
                case 2: {
                    model.openSearch();
                    break;
                }
                case 3: {
                    model.older();
                    break;
                }
                case 4: {
                    model.newer();
                    break;
                }
                default: {
                    model.closeSearch();
                }
            }
            return true;
        }
        return false;
    }

    public synchronized void closed() {
        this.hits.clear();
    }

    private static final class Hit {
        final float x;
        final float y;
        final float w;
        final float h;
        final Action action;
        final ChatTabs.Tab tab;

        Hit(float x, float y, float w, float h, Action action, ChatTabs.Tab tab) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.action = action;
            this.tab = tab;
        }

        boolean contains(int px, int py) {
            return (float)px >= this.x && (float)px < this.x + this.w && (float)py >= this.y && (float)py < this.y + this.h;
        }
    }

    static enum Action {
        TAB,
        PLUS,
        SEARCH,
        OLDER,
        NEWER,
        CLOSE;

    }
}

