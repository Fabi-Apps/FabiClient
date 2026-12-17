/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudGlue;
import net.millida.core.hud.HudLayout;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.Placement;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.HandEditor;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudInterface;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.i18n.Lang;

final class HudEditor
implements Hud.Decor {
    static final int GRID = 8;
    static final long CONFIRM_MILLIS = 3000L;
    static final int OUTLINE = 1089335278;
    static final int DRAG_SLOP = 2;
    static final long STALE_MILLIS = 250L;
    static final int GRIP = 5;
    static final int GRIP_OUT = 2;
    static final int GRIP_REACH = 1;
    static final long FADE_MILLIS = 200L;
    static final float DISABLED = 0.4f;
    static final float FOLLOW_RATE = 26.0f;
    static final float LIFT_SPEED = 3000.0f;
    static final float LIFT_MAX = 0.05f;
    static final float MAX_FOLLOW_SECONDS = 0.1f;
    static final int MAGNET_FILL = 777963085;
    static final int MAGNET_EDGE = -10566067;
    private final Hud hud;
    private final HudInterface host;
    private final Hits hits = new Hits();
    private List<Hud.Placed> placed = new ArrayList<Hud.Placed>();
    private Hud.Placed dragging;
    private Hud.Placed resizing;
    private HudLayout.Box resizeFrom;
    private float resizeScale;
    private int resizeGrabX;
    private int resizeGrabY;
    private int grabX;
    private int grabY;
    private int guideX = Integer.MIN_VALUE;
    private int guideY = Integer.MIN_VALUE;
    private int shownGuideX = Integer.MIN_VALUE;
    private int shownGuideY = Integer.MIN_VALUE;
    private int screenWidth;
    private int screenHeight;
    private long resetAskedAt;
    private boolean moved;
    private int pressX;
    private int pressY;
    private long inlineAt = -1L;
    private HudCanvas inlineCanvas;
    private boolean leftHeld;
    private float gridShown;
    private long fadeAt = -1L;
    private MenuLook look = new MenuLook(0.66f);
    private boolean profilesOpen;
    private long profilesAt;
    private int profilesX;
    private int profilesTop;
    private int profilesWidth;
    private boolean following;
    private float followX;
    private float followY;
    private int targetX;
    private int targetY;
    private long followAt = -1L;
    private HudGlue.Candidate magnet;
    private Hud.Placed pulling;
    private boolean syncGlue;
    private final HandEditor hand;

    HudEditor(Hud hud, HudInterface host) {
        this.hud = hud;
        this.host = host;
        this.hand = new HandEditor(hud);
    }

    void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        Hud.Placed sizing;
        this.screenWidth = width;
        this.screenHeight = height;
        this.look = this.lookFor(width, height);
        Theme theme = this.hud.theme();
        HudSettings settings = this.hud.settings();
        if (this.hand.on()) {
            this.hand.render(canvas, this.look, width, height, mouseX);
            this.toolbar(canvas, width, height, mouseX, mouseY, now);
            return;
        }
        canvas.fill(0, 0, width, height, 0x40000000);
        if (settings.grid()) {
            theme.grid(canvas, width, height, 8);
        }
        this.follow(now);
        this.placed = this.hud.layout(canvas, width, height, now, true);
        this.syncGlue(width, height);
        Hud.Placed hover = this.profilesOpen ? null : this.near(mouseX, mouseY);
        for (Hud.Placed module : this.placed) {
            boolean over;
            this.hud.draw(canvas, theme, module, now, true);
            HudLayout.Box box = module.box;
            boolean active = this.dragging != null && this.dragging.module == module.module || this.resizing != null && this.resizing.module == module.module;
            boolean bl = over = hover != null && hover.module == module.module;
            if (active || over) {
                theme.selection(canvas, box.x, box.y, box.width, box.height, active);
            } else {
                HudEditor.outline(canvas, box);
            }
            this.grip(canvas, box, active && this.resizing != null || over && HudEditor.part(box, mouseX, mouseY) == Part.GRIP);
        }
        this.magnetMark(canvas);
        if (this.dragging != null) {
            if (this.guideX != Integer.MIN_VALUE) {
                theme.guide(canvas, this.guideX, 0, this.guideX, height);
            }
            if (this.guideY != Integer.MIN_VALUE) {
                theme.guide(canvas, 0, this.guideY, width, this.guideY);
            }
        }
        Hud.Placed placed = sizing = this.resizing == null ? null : this.find(this.resizing.module);
        if (sizing != null) {
            this.percent(canvas, sizing);
        }
        String hint = this.placed.isEmpty() ? Lang.tr("menu.editor.empty_hint") : Lang.tr("menu.editor.hint");
        theme.text(canvas, hint, (width - canvas.textWidth(hint)) / 2, 6, theme.mutedColor(), true, false, now);
        if (!this.placed.isEmpty() && settings.glue()) {
            String glueHint = Lang.tr("menu.editor.glue_hint");
            theme.text(canvas, glueHint, (width - canvas.textWidth(glueHint)) / 2, 17, theme.mutedColor(), true, false, now);
        }
        this.toolbar(canvas, width, height, mouseX, mouseY, now);
    }

    private static void outline(HudCanvas canvas, HudLayout.Box box) {
        HudEditor.outline(canvas, box, 1089335278);
    }

    private static void outline(HudCanvas canvas, HudLayout.Box box, int color) {
        canvas.fill(box.x - 1, box.y - 1, box.x + box.width + 1, box.y, color);
        canvas.fill(box.x - 1, box.y + box.height, box.x + box.width + 1, box.y + box.height + 1, color);
        canvas.fill(box.x - 1, box.y, box.x, box.y + box.height, color);
        canvas.fill(box.x + box.width, box.y, box.x + box.width + 1, box.y + box.height, color);
    }

    private void magnetMark(HudCanvas canvas) {
        Hud.Placed target;
        Hud.Placed placed = target = this.magnet == null ? null : this.findId(this.magnet.to);
        if (target == null) {
            return;
        }
        HudLayout.Box box = target.box;
        int right = box.x + box.width;
        int bottom = box.y + box.height;
        canvas.fill(box.x, box.y, right, bottom, 777963085);
        HudEditor.outline(canvas, box, -10566067);
        if (this.magnet.side == HudGlue.Side.BELOW) {
            canvas.fill(box.x, bottom - 1, right, bottom + 1, -10566067);
        } else if (this.magnet.side == HudGlue.Side.ABOVE) {
            canvas.fill(box.x, box.y - 1, right, box.y + 1, -10566067);
        } else if (this.magnet.side == HudGlue.Side.RIGHT) {
            canvas.fill(right - 1, box.y, right + 1, bottom, -10566067);
        } else {
            canvas.fill(box.x - 1, box.y, box.x + 1, bottom, -10566067);
        }
    }

    private Hud.Placed findId(String moduleId) {
        for (Hud.Placed candidate : this.placed) {
            if (!candidate.module.id().equals(moduleId)) continue;
            return candidate;
        }
        return null;
    }

    private List<String> group(String moduleId) {
        if (!this.hud.settings().glue()) {
            return Collections.singletonList(moduleId);
        }
        HudGlue.Links links = this.hud.links();
        return HudGlue.members(links, HudGlue.root(links, moduleId));
    }

    private void syncGlue(int width, int height) {
        if (!this.syncGlue) {
            return;
        }
        this.syncGlue = false;
        for (Hud.Placed each : this.placed) {
            if (each.state.glue() == null) continue;
            each.state.placement(Placement.at(each.box.x, each.box.y, each.box.width, each.box.height, width, height));
        }
        this.hud.save();
    }

    private void follow(long now) {
        if (!this.following || this.dragging == null) {
            this.followAt = -1L;
            this.hud.lift(null, 0.0f, 0.0f, 1.0f);
            return;
        }
        float seconds = this.followAt < 0L ? 0.0f : Math.min(0.1f, (float)Math.max(0L, now - this.followAt) / 1000.0f);
        this.followAt = now;
        float k = 1.0f - (float)Math.exp(-seconds * 26.0f);
        float nextX = this.followX + ((float)this.targetX - this.followX) * k;
        float nextY = this.followY + ((float)this.targetY - this.followY) * k;
        float speed = seconds > 0.0f ? (float)Math.hypot(nextX - this.followX, nextY - this.followY) / seconds : 0.0f;
        this.followX = nextX;
        this.followY = nextY;
        if (Math.abs((float)this.targetX - this.followX) < 0.5f && Math.abs((float)this.targetY - this.followY) < 0.5f) {
            this.followX = this.targetX;
            this.followY = this.targetY;
        }
        this.place(this.dragging, Math.round(this.followX), Math.round(this.followY));
        float lift = 1.0f + Math.min(0.05f, speed / 3000.0f);
        List<String> members = this.group(this.dragging.module.id());
        int left = Integer.MAX_VALUE;
        int top = Integer.MAX_VALUE;
        int right = Integer.MIN_VALUE;
        int bottom = Integer.MIN_VALUE;
        for (Hud.Placed each : this.placed) {
            if (!members.contains(each.module.id())) continue;
            left = Math.min(left, each.box.x);
            top = Math.min(top, each.box.y);
            right = Math.max(right, each.box.x + each.box.width);
            bottom = Math.max(bottom, each.box.y + each.box.height);
        }
        if (left > right) {
            this.hud.lift(null, 0.0f, 0.0f, 1.0f);
            return;
        }
        this.hud.lift(members, (float)(left + right) / 2.0f, (float)(top + bottom) / 2.0f, lift);
    }

    private void place(Hud.Placed module, int x, int y) {
        module.state.placement(Placement.at(x, y, module.box.width, module.box.height, this.screenWidth, this.screenHeight));
    }

    private void startDrag(Hud.Placed target, int x, int y) {
        this.dragging = target;
        this.grabX = x - target.box.x;
        this.grabY = y - target.box.y;
        this.pressX = x;
        this.pressY = y;
        this.moved = false;
        this.following = false;
        this.magnet = null;
        HudGlue.Link link = this.hud.settings().glue() ? target.state.glue() : null;
        this.pulling = link != null && this.findId(link.to) != null ? target : null;
    }

    private void unglue(Hud.Placed module) {
        List<String> freed = HudGlue.detach(this.hud.links(), module.module.id());
        this.place(module, module.box.x, module.box.y);
        for (String id : freed) {
            Hud.Placed child = this.findId(id);
            if (child == null) continue;
            this.place(child, child.box.x, child.box.y);
        }
        this.syncGlue = true;
    }

    static int gripX(HudLayout.Box box) {
        return box.x + box.width - 5 + 2;
    }

    static int gripY(HudLayout.Box box) {
        return box.y + box.height - 5 + 2;
    }

    static Part part(HudLayout.Box box, int x, int y) {
        if (Hits.over(x, y, HudEditor.gripX(box) - 1, HudEditor.gripY(box) - 1, 7, 7)) {
            return Part.GRIP;
        }
        return box.contains(x, y) ? Part.BODY : Part.NONE;
    }

    static float resizedScale(float startScale, HudLayout.Box from, int cornerX, int cornerY) {
        float w = Math.max(1, from.width);
        float h = Math.max(1, from.height);
        float ratio = ((float)(cornerX - from.x) * w + (float)(cornerY - from.y) * h) / (w * w + h * h);
        return ModuleState.clampScale(startScale * ratio);
    }

    private void grip(HudCanvas canvas, HudLayout.Box box, boolean lit) {
        int fill;
        float x = HudEditor.gripX(box);
        float y = HudEditor.gripY(box);
        int n = fill = lit ? -9382561 : MenuLook.ACCENT;
        if (this.look.modern) {
            Gfx.roundRect(canvas, x - 1.0f, y - 1.0f, 7.0f, 7.0f, 2.0f, -1291845632);
            Gfx.roundRect(canvas, x, y, 5.0f, 5.0f, 1.5f, fill);
            return;
        }
        canvas.fill(Math.round(x) - 1, Math.round(y) - 1, Math.round(x) + 5 + 1, Math.round(y) + 5 + 1, -872415232);
        canvas.fill(Math.round(x), Math.round(y), Math.round(x) + 5, Math.round(y) + 5, MenuLook.ACCENT_LO);
        canvas.fill(Math.round(x), Math.round(y), Math.round(x) + 5 - 1, Math.round(y) + 5 - 1, fill);
        canvas.fill(Math.round(x), Math.round(y), Math.round(x) + 5 - 1, Math.round(y) + 1, MenuLook.ACCENT_HI);
    }

    private void percent(HudCanvas canvas, Hud.Placed module) {
        String text = Math.round(module.state.scale() * 100.0f) + "%";
        float size = this.look.u(13.0f);
        float w = Type.width(canvas, text, Type.Face.BOLD, size) + this.look.u(20.0f);
        float h = this.look.u(28.0f);
        HudLayout.Box box = module.box;
        float x = Math.min((float)this.screenWidth - w - 2.0f, (float)(box.x + box.width + 2 + 3));
        float y = Math.min((float)this.screenHeight - h - 2.0f, (float)(box.y + box.height + 2 + 3));
        this.look.plate(canvas, x, y, w, h, MenuLook.Kind.DARK, 0.0f, false);
        Type.draw(canvas, text, x + this.look.u(10.0f), y + (h - size * 1.2f) / 2.0f - (this.look.modern ? 0.0f : this.look.u(1.0f)), Type.Face.BOLD, size, -1183762);
    }

    private MenuLook lookFor(int width, int height) {
        HudSettings settings = this.hud.settings();
        return MenuLook.fit(width, height, settings != null && MenuLook.modern(settings.theme()), (float)(settings == null ? 100 : settings.menuScale()) / 100.0f);
    }

    private List<Tool> tools(long now) {
        final HudSettings settings = this.hud.settings();
        boolean confirming = now - this.resetAskedAt < 3000L;
        ArrayList<Tool> tools = new ArrayList<Tool>();
        tools.add(new Tool("list", Lang.tr("menu.editor.modules"), MenuLook.Kind.DARK, true, false, new Runnable(){

            @Override
            public void run() {
                HudEditor.this.host.showMenu(null);
            }
        }));
        tools.add(new Tool("grid", settings.grid() ? Lang.tr("menu.editor.grid_on") : Lang.tr("menu.editor.grid_off"), MenuLook.Kind.DARK, true, false, new Runnable(){

            @Override
            public void run() {
                settings.grid(!settings.grid());
            }
        }));
        tools.add(new Tool("user", Lang.tr("menu.editor.profile", HudSettings.shown(settings.activeProfile())), MenuLook.Kind.DARK, true, true, null));
        tools.add(new Tool("plus", Lang.tr("menu.editor.profile_add"), MenuLook.Kind.DARK, settings.profileNames().size() < 16, false, new Runnable(){

            @Override
            public void run() {
                settings.addProfile();
                HudEditor.this.hud.save();
            }
        }));
        tools.add(new Tool("trash", Lang.tr("menu.editor.profile_remove"), MenuLook.Kind.DARK, settings.profileNames().size() > 1, false, new Runnable(){

            @Override
            public void run() {
                settings.removeActiveProfile();
                HudEditor.this.hud.save();
            }
        }));
        if (this.hand.offered()) {
            tools.add(new Tool("hand", Lang.tr("menu.hand.tool"), this.hand.on() ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, true, false, new Runnable(){

                @Override
                public void run() {
                    HudEditor.this.release();
                    HudEditor.this.handMode();
                }
            }));
        }
        if (this.hand.on()) {
            tools.add(new Tool("restart", Lang.tr("menu.hand.reset"), MenuLook.Kind.DARK, true, false, new Runnable(){

                @Override
                public void run() {
                    HudEditor.this.hand.reset();
                }
            }));
            tools.add(this.done());
            return tools;
        }
        tools.add(new Tool("restart", confirming ? Lang.tr("menu.editor.reset_confirm") : Lang.tr("menu.editor.reset"), confirming ? MenuLook.Kind.DANGER : MenuLook.Kind.DARK, true, false, new Runnable(){

            @Override
            public void run() {
                HudEditor.this.resetPressed();
            }
        }));
        tools.add(this.done());
        return tools;
    }

    void handMode() {
        this.hand.toggle();
    }

    private Tool done() {
        return new Tool("check", Lang.tr("menu.editor.done"), MenuLook.Kind.GREEN, true, false, new Runnable(){

            @Override
            public void run() {
                HudEditor.this.host.close();
            }
        });
    }

    private float toolWidth(HudCanvas canvas, Tool tool, boolean labelled) {
        float width = this.look.u(14.0f) * 2.0f + this.look.u(16.0f);
        if (labelled) {
            width += this.look.u(8.0f) + Type.width(canvas, tool.label, Type.Face.BOLD, this.look.u(13.0f));
        }
        if (tool.opens) {
            width += this.look.u(6.0f) + this.look.u(14.0f);
        }
        return width;
    }

    private void toolbar(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        this.hits.clear();
        List<Tool> tools = this.tools(now);
        float gap = this.look.u(8.0f);
        float pad = this.look.u(8.0f);
        float h = this.look.u(38.0f);
        boolean labelled = true;
        float total = this.rowWidth(canvas, tools, true, gap);
        if (total + pad * 2.0f > (float)(width - 8)) {
            labelled = false;
            total = this.rowWidth(canvas, tools, false, gap);
        }
        float dockW = total + pad * 2.0f;
        float dockH = h + pad * 2.0f;
        float dockX = Math.max(4.0f, ((float)width - dockW) / 2.0f);
        float dockY = (float)height - dockH - this.look.u(16.0f);
        this.look.popup(canvas, dockX, dockY, dockW, dockH);
        float x = dockX + pad;
        float y = dockY + pad;
        float size = this.look.u(13.0f);
        float icon = this.look.u(16.0f);
        float lift = this.look.modern ? 0.0f : this.look.u(1.0f);
        for (Tool tool : tools) {
            boolean open;
            boolean shown = labelled || tool.opens;
            float w = this.toolWidth(canvas, tool, shown);
            boolean over = !this.profilesOpen && tool.enabled && Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
            boolean bl = open = tool.opens && this.profilesOpen;
            if (!tool.enabled) {
                Gfx.pushAlpha(0.4f);
            }
            this.look.plate(canvas, x, y, w, h, tool.kind, over || open ? 1.0f : 0.0f, false);
            int ink = MenuLook.ink(tool.kind);
            float cx = x + this.look.u(14.0f);
            PxArt.icon(canvas, tool.icon, cx, y + (h - icon) / 2.0f - lift, icon, true, ink);
            cx += icon;
            if (shown) {
                Type.draw(canvas, tool.label, cx += this.look.u(8.0f), y + (h - size * 1.2f) / 2.0f - lift, Type.Face.BOLD, size, ink);
            }
            if (tool.opens) {
                float chev = this.look.u(14.0f);
                PxArt.icon(canvas, open ? "chev-u" : "chev-d", x + w - this.look.u(14.0f) - chev, y + (h - chev) / 2.0f - lift, chev, true, -1460801554);
            }
            if (!tool.enabled) {
                Gfx.popAlpha();
            }
            if (tool.opens) {
                this.profilesX = Math.round(x);
                this.profilesTop = Math.round(y);
                this.profilesWidth = Math.round(w);
            }
            if (tool.enabled) {
                this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), tool.opens ? new Runnable(){

                    @Override
                    public void run() {
                        HudEditor.this.toggleProfiles();
                    }
                } : tool.action);
            }
            x += w + gap;
        }
        if (this.profilesOpen) {
            this.profiles(canvas, mouseX, mouseY, now);
        }
    }

    private float rowWidth(HudCanvas canvas, List<Tool> tools, boolean labelled, float gap) {
        float total = 0.0f;
        for (Tool tool : tools) {
            total += this.toolWidth(canvas, tool, labelled || tool.opens);
        }
        return total + gap * (float)(tools.size() - 1);
    }

    void toggleProfiles() {
        this.profilesOpen = !this.profilesOpen;
        this.profilesAt = 0L;
    }

    private void profiles(HudCanvas canvas, int mouseX, int mouseY, long now) {
        this.hits.add(0, 0, this.screenWidth, this.screenHeight, new Runnable(){

            @Override
            public void run() {
                HudEditor.this.profilesOpen = false;
            }
        });
        if (this.profilesAt == 0L) {
            this.profilesAt = now;
        }
        final HudSettings settings = this.hud.settings();
        List<String> names = settings.profileNames();
        int row = Math.max(18, this.look.ui(34.0f));
        int pad = this.look.ui(6.0f);
        int width = Math.max(this.profilesWidth, this.look.ui(200.0f));
        int height = names.size() * row + pad * 2;
        int x = Math.max(4, Math.min(this.profilesX, this.screenWidth - width - 4));
        int y = Math.max(4, this.profilesTop - this.look.ui(6.0f) - height);
        float shown = Math.min(1.0f, (float)(now - this.profilesAt) / 180.0f);
        Gfx.pushAlpha(shown);
        this.look.popup(canvas, x, y, width, height);
        int rowX = x + pad;
        int rowW = width - pad * 2;
        int rowY = y + pad;
        float size = this.look.u(13.0f);
        for (int i = 0; i < names.size(); ++i) {
            float check;
            final String name = names.get(i);
            boolean chosen = name.equals(settings.activeProfile());
            boolean over = Hits.over(mouseX, mouseY, rowX, rowY, rowW, row);
            this.look.popupRow(canvas, rowX, rowY, rowW, row, chosen, over ? 1.0f : 0.0f);
            float f = check = chosen ? this.look.u(26.0f) : 0.0f;
            int ink = chosen ? MenuLook.ON_ACCENT : (over ? -1183762 : -1460801554);
            Type.draw(canvas, HudMenu.fitBold(canvas, HudSettings.shown(name), (float)rowW - this.look.u(24.0f) - check, size), (float)rowX + this.look.u(12.0f), (float)rowY + ((float)row - size * 1.2f) / 2.0f, Type.Face.BOLD, size, ink);
            if (chosen) {
                PxArt.icon(canvas, "check", (float)(rowX + rowW) - this.look.u(28.0f), (float)rowY + ((float)row - this.look.u(16.0f)) / 2.0f, this.look.u(16.0f), true, MenuLook.ON_ACCENT);
            }
            this.hits.add(rowX, rowY, rowW, row, new Runnable(){

                @Override
                public void run() {
                    HudEditor.this.profilesOpen = false;
                    settings.selectProfile(name);
                    HudEditor.this.hud.save();
                }
            });
            rowY += row;
        }
        Gfx.popAlpha();
    }

    void renderInline(HudCanvas canvas, int width, int height, int mouseX, int mouseY, boolean leftDown, long now) {
        Hud.Placed active;
        this.screenWidth = width;
        this.screenHeight = height;
        this.inlineAt = now;
        this.inlineCanvas = canvas;
        this.look = this.lookFor(width, height);
        if (!this.hud.shown()) {
            this.release();
            this.hud.releasePointer();
            this.placed = new ArrayList<Hud.Placed>();
            this.fade(now);
            return;
        }
        this.hud.pointer(mouseX, mouseY, now);
        this.hud.pointerHeld(leftDown);
        if (this.resizing != null) {
            if (!leftDown) {
                this.release();
            } else {
                this.hud.holding(this.resizing.module.id());
                this.resize(mouseX, mouseY);
            }
        } else if (this.dragging != null) {
            if (!leftDown) {
                this.release();
            } else if (this.moved || Math.abs(mouseX - this.pressX) > 2 || Math.abs(mouseY - this.pressY) > 2) {
                this.hud.holding(this.dragging.module.id());
                this.drag(mouseX, mouseY, 0);
            }
        }
        this.fade(now);
        this.follow(now);
        this.placed = this.hud.layout(canvas, width, height, now, false);
        this.syncGlue(width, height);
        Theme theme = this.hud.theme();
        this.guides(canvas, theme, width, height);
        this.magnetMark(canvas);
        Hud.Placed placed = this.resizing != null ? this.find(this.resizing.module) : (active = this.dragging != null && this.moved ? this.find(this.dragging.module) : null);
        if (active != null) {
            if (this.resizing == null) {
                this.dragging = active;
            }
            theme.selection(canvas, active.box.x, active.box.y, active.box.width, active.box.height, true);
            if (this.resizing != null) {
                this.grip(canvas, active.box, true);
                this.percent(canvas, active);
            }
            return;
        }
        Hud.Placed hover = this.near(mouseX, mouseY);
        if (hover != null && !hover.module.interactive()) {
            theme.selection(canvas, hover.box.x, hover.box.y, hover.box.width, hover.box.height, false);
            this.grip(canvas, hover.box, HudEditor.part(hover.box, mouseX, mouseY) == Part.GRIP);
        }
    }

    private boolean arranging() {
        return this.resizing != null || this.dragging != null && this.moved;
    }

    private void fade(long now) {
        float target = this.arranging() ? 1.0f : 0.0f;
        long elapsed = this.fadeAt < 0L ? 0L : Math.max(0L, now - this.fadeAt);
        this.fadeAt = now;
        float step = (float)elapsed / 200.0f;
        this.gridShown = target > this.gridShown ? Math.min(target, this.gridShown + step) : Math.max(target, this.gridShown - step);
    }

    float gridShown() {
        return this.gridShown;
    }

    private void guides(HudCanvas canvas, Theme theme, int width, int height) {
        if (this.gridShown <= 0.0f) {
            return;
        }
        Faded faded = new Faded(canvas, this.gridShown);
        if (this.shownGuideX != Integer.MIN_VALUE) {
            theme.guide(faded, this.shownGuideX, 0, this.shownGuideX, height);
        }
        if (this.shownGuideY != Integer.MIN_VALUE) {
            theme.guide(faded, 0, this.shownGuideY, width, this.shownGuideY);
        }
    }

    @Override
    public void under(HudCanvas canvas, int width, int height, long now) {
        if (this.inlineAt < 0L) {
            return;
        }
        if (now - this.inlineAt > 250L) {
            if (this.dragging != null || this.resizing != null) {
                this.release();
            }
            this.gridShown = 0.0f;
            return;
        }
        if (this.gridShown > 0.0f) {
            this.hud.theme().grid(new Faded(canvas, this.gridShown), width, height, 8);
        }
    }

    boolean pressInline(int x, int y, int button, int reservedBottom, long now) {
        if (button == 0) {
            this.leftHeld = true;
        }
        if (button != 0 || this.inlineCanvas == null || y >= this.screenHeight - reservedBottom || !this.hud.shown()) {
            return false;
        }
        Hud.Placed target = this.near(x, y);
        if (target == null) {
            return false;
        }
        Part part = HudEditor.part(target.box, x, y);
        if (part == Part.GRIP && !target.module.interactive()) {
            this.startResize(target, x, y);
            return true;
        }
        if (!target.box.contains(x, y)) {
            return false;
        }
        this.hud.pointer(x, y, now);
        this.hud.pointerHeld(true);
        if (this.hud.click(this.inlineCanvas, target, x, y, button, now)) {
            return true;
        }
        this.startDrag(target, x, y);
        return true;
    }

    void releasedInline(int button) {
        if (button == 0) {
            this.leftHeld = false;
        }
    }

    boolean leftHeld() {
        return this.leftHeld;
    }

    boolean scrollInline(int x, int y, double amount) {
        if (!this.hud.shown() || !this.scroll(x, y, amount)) {
            return false;
        }
        this.hud.save();
        return true;
    }

    void closedInline() {
        this.release();
        this.hud.releasePointer();
        this.inlineAt = -1L;
        this.inlineCanvas = null;
        this.leftHeld = false;
        this.gridShown = 0.0f;
        this.fadeAt = -1L;
    }

    private Hud.Placed find(HudModule module) {
        for (Hud.Placed candidate : this.placed) {
            if (candidate.module != module) continue;
            return candidate;
        }
        return null;
    }

    void resetPressed() {
        long now = System.currentTimeMillis();
        if (now - this.resetAskedAt < 3000L) {
            for (HudModule module : this.hud.registry().modules()) {
                ModuleState state = this.hud.state(module.id());
                if (state == null) continue;
                state.resetPlacement();
            }
            this.resetAskedAt = 0L;
            this.hud.save();
        } else {
            this.resetAskedAt = now;
        }
    }

    private Hud.Placed under(int x, int y) {
        for (int i = this.placed.size() - 1; i >= 0; --i) {
            if (!this.placed.get((int)i).box.contains(x, y)) continue;
            return this.placed.get(i);
        }
        return null;
    }

    private Hud.Placed near(int x, int y) {
        for (int i = this.placed.size() - 1; i >= 0; --i) {
            if (HudEditor.part(this.placed.get((int)i).box, x, y) == Part.NONE) continue;
            return this.placed.get(i);
        }
        return null;
    }

    boolean click(int x, int y, int button) {
        if (this.hits.click(x, y, button)) {
            return true;
        }
        if (this.hand.on()) {
            this.hand.press(x, y, this.screenWidth, button);
            return true;
        }
        Hud.Placed target = this.near(x, y);
        if (target == null) {
            return false;
        }
        if (button == 1) {
            if (target.box.contains(x, y)) {
                this.host.showMenu(target.module.id());
            }
            return true;
        }
        if (HudEditor.part(target.box, x, y) == Part.GRIP) {
            this.startResize(target, x, y);
            return true;
        }
        this.startDrag(target, x, y);
        return true;
    }

    private void startResize(Hud.Placed target, int x, int y) {
        this.resizing = target;
        this.resizeFrom = target.box;
        this.resizeScale = target.state.scale();
        this.resizeGrabX = x - (target.box.x + target.box.width);
        this.resizeGrabY = y - (target.box.y + target.box.height);
        this.moved = false;
    }

    private void resize(int x, int y) {
        float next = HudEditor.resizedScale(this.resizeScale, this.resizeFrom, x - this.resizeGrabX, y - this.resizeGrabY);
        if (next != this.resizeScale) {
            this.moved = true;
        }
        if (!this.moved) {
            return;
        }
        this.resizing.state.scale(next);
        float scale = this.resizing.state.scale();
        int width = HudLayout.scaled(Math.max(1, this.resizing.baseWidth()), scale);
        int height = HudLayout.scaled(Math.max(1, this.resizing.baseHeight()), scale);
        this.resizing.state.placement(Placement.at(this.resizeFrom.x, this.resizeFrom.y, width, height, this.screenWidth, this.screenHeight));
    }

    boolean drag(int x, int y, int button) {
        if (this.hand.on()) {
            return this.hand.drag(x, y, this.screenHeight);
        }
        if (this.resizing != null) {
            this.resize(x, y);
            return true;
        }
        if (this.dragging == null) {
            return false;
        }
        if (this.pulling != null) {
            if (Math.abs(x - this.pressX) <= 10 && Math.abs(y - this.pressY) <= 10) {
                return true;
            }
            Hud.Placed shown = this.findId(this.pulling.module.id());
            this.dragging = shown == null ? this.pulling : shown;
            this.pulling = null;
            this.unglue(this.dragging);
        }
        HudSettings settings = this.hud.settings();
        HudLayout.Box box = this.dragging.box;
        List<String> members = this.group(this.dragging.module.id());
        ArrayList<HudLayout.Box> others = new ArrayList<HudLayout.Box>();
        LinkedHashMap<String, HudLayout.Box> targets = new LinkedHashMap<String, HudLayout.Box>();
        for (Hud.Placed other : this.placed) {
            if (members.contains(other.module.id())) continue;
            others.add(other.box);
            targets.put(other.module.id(), other.box);
        }
        HudLayout.Box moving = new HudLayout.Box(x - this.grabX, y - this.grabY, box.width, box.height);
        boolean free = this.hud.altDown();
        HudLayout.Snap snap = free ? HudLayout.free(moving, this.screenWidth, this.screenHeight) : HudLayout.snap(moving, this.screenWidth, this.screenHeight, others, settings.grid() ? 8 : 0);
        this.guideX = snap.guideX;
        this.guideY = snap.guideY;
        int toX = snap.x;
        int toY = snap.y;
        HudGlue.Candidate candidate = this.magnet = free || !settings.glue() ? null : HudGlue.magnet(this.hud.links(), this.dragging.module.id(), moving, targets, settings.magnet());
        if (this.magnet != null) {
            toX = this.magnet.x;
            toY = this.magnet.y;
            this.guideX = Integer.MIN_VALUE;
            this.guideY = Integer.MIN_VALUE;
        }
        this.shownGuideX = this.guideX;
        this.shownGuideY = this.guideY;
        this.targetX = toX;
        this.targetY = toY;
        if (settings.jelly()) {
            if (!this.following) {
                this.following = true;
                this.followX = box.x;
                this.followY = box.y;
                this.followAt = -1L;
            }
        } else {
            this.place(this.dragging, toX, toY);
        }
        this.moved = true;
        return true;
    }

    void release() {
        if (this.hand.release()) {
            return;
        }
        if (this.dragging != null && this.moved) {
            if (this.following) {
                this.place(this.dragging, this.targetX, this.targetY);
            }
            if (this.magnet != null && this.hud.settings().glue() && HudGlue.attach(this.hud.links(), this.dragging.module.id(), this.magnet.to, this.magnet.side, this.magnet.align, 0)) {
                this.syncGlue = true;
            }
        }
        if ((this.dragging != null || this.resizing != null) && this.moved) {
            this.hud.save();
        }
        this.following = false;
        this.followAt = -1L;
        this.magnet = null;
        this.pulling = null;
        this.hud.lift(null, 0.0f, 0.0f, 1.0f);
        this.hud.holding((String)null);
        this.dragging = null;
        this.resizing = null;
        this.resizeFrom = null;
        this.moved = false;
        this.guideX = Integer.MIN_VALUE;
        this.guideY = Integer.MIN_VALUE;
    }

    boolean scroll(int x, int y, double amount) {
        if (this.hand.on() && amount != 0.0) {
            this.hand.scroll(x, this.screenWidth, amount);
            return true;
        }
        Hud.Placed target = this.under(x, y);
        if (target == null || amount == 0.0) {
            return false;
        }
        ModuleState state = target.state;
        state.scale(state.scale() + (amount > 0.0 ? 0.1f : -0.1f));
        return true;
    }

    static enum Part {
        NONE,
        BODY,
        GRIP;

    }

    private static final class Tool {
        final String icon;
        final String label;
        final MenuLook.Kind kind;
        final boolean enabled;
        final boolean opens;
        final Runnable action;

        Tool(String icon, String label, MenuLook.Kind kind, boolean enabled, boolean opens, Runnable action) {
            this.icon = icon;
            this.label = label;
            this.kind = kind;
            this.enabled = enabled;
            this.opens = opens;
            this.action = action;
        }
    }

    private static final class Faded
    implements HudCanvas {
        private final HudCanvas canvas;
        private final float alpha;

        Faded(HudCanvas canvas, float alpha) {
            this.canvas = canvas;
            this.alpha = Math.max(0.0f, Math.min(1.0f, alpha));
        }

        private int fade(int argb) {
            return Math.round((float)(argb >>> 24 & 0xFF) * this.alpha) << 24 | argb & 0xFFFFFF;
        }

        @Override
        public void fill(int left, int top, int right, int bottom, int argb) {
            this.canvas.fill(left, top, right, bottom, this.fade(argb));
        }

        @Override
        public void text(String text, int x, int y, int argb) {
            this.canvas.text(text, x, y, this.fade(argb));
        }

        @Override
        public int textWidth(String text) {
            return this.canvas.textWidth(text);
        }

        @Override
        public void push() {
            this.canvas.push();
        }

        @Override
        public void translate(float x, float y) {
            this.canvas.translate(x, y);
        }

        @Override
        public void scale(float factor) {
            this.canvas.scale(factor);
        }

        @Override
        public void pop() {
            this.canvas.pop();
        }

        @Override
        public boolean item(Object stack, int x, int y) {
            return false;
        }

        @Override
        public boolean blur(int left, int top, int right, int bottom) {
            return false;
        }

        @Override
        public int guiScale() {
            return this.canvas.guiScale();
        }
    }
}

