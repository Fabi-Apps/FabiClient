/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.List;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.theme.Themes;
import net.millida.core.hud.view.Hub;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HubView;
import net.millida.core.hud.view.HubWindow;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.i18n.Lang;

final class HubSettingsApp
extends HubApp {
    static final int ROW = 52;
    static final int SLIDER = 160;
    private int scroll;
    private int scrollMax;

    HubSettingsApp() {
        super("settings", "hub.app.settings", "h-settings", -7498852, 580, 620);
    }

    @Override
    int[] place(int hubWidth, int hubHeight) {
        return HubWindow.centred(hubWidth, hubHeight, 580, Math.min(620, hubHeight - 220), 0);
    }

    @Override
    boolean pinnable() {
        return false;
    }

    @Override
    void render(final HubFrame frame, int x, int y, int width, int height) {
        final HubView view = frame.view();
        final Hud hud = HudHooks.hud();
        ModuleState state = Hub.state();
        if (hud == null || state == null) {
            frame.empty(x, y, width, height, "settings", Lang.tr("hub.settings.off"), Lang.tr("hub.settings.off_hint"));
            return;
        }
        float content = this.measure(frame, view);
        this.scrollMax = Math.max(0, Math.round(content - (float)height));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        float right = (float)(x + width) - frame.u(10.0f);
        float cy = y - this.scroll;
        cy = this.caption(frame, Lang.tr("hub.settings.key"), x, cy);
        String keys = view.capturing() ? Lang.tr("hub.settings.press") : HubSettingsApp.join(Hub.keyLabels());
        float kw = frame.buttonWidth(keys) + frame.u(10.0f);
        cy = this.row(frame, x, cy, width, Lang.tr("hub.settings.key_row"), Lang.tr("hub.settings.key_hint"), y, height);
        frame.button(right - kw, cy - frame.u(52.0f) + (frame.u(52.0f) - frame.u(32.0f)) / 2.0f, kw, frame.u(32.0f), keys, view.capturing() ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, "hub:set:key", new Runnable(){

            @Override
            public void run() {
                view.capture(!view.capturing());
            }
        });
        cy = this.caption(frame, Lang.tr("hub.settings.look"), x, cy);
        cy = this.row(frame, x, cy, width, Lang.tr("hub.settings.theme"), Lang.tr("hub.settings.theme_hint"), y, height);
        float chipX = right;
        final HudSettings settings = hud.settings();
        List<Theme> themes = Themes.all();
        for (int i = themes.size() - 1; i >= 0; --i) {
            final Theme theme = themes.get(i);
            String label = Lang.or("theme." + theme.id(), theme.name());
            float probe = frame.u(32.0f) + frame.width(label, frame.u(13.0f), true);
            final boolean locked = theme.premium() && !hud.plus();
            boolean on = settings != null && theme.id().equals(settings.theme()) && !locked;
            frame.chip(chipX -= probe, cy - frame.u(52.0f) + (frame.u(52.0f) - frame.u(34.0f)) / 2.0f, label, null, on, "hub:set:theme:" + theme.id(), new Runnable(){

                @Override
                public void run() {
                    if (locked) {
                        frame.say(Lang.tr("menu.settings.style_plus"));
                        return;
                    }
                    if (settings != null) {
                        settings.pickTheme(theme.id());
                        hud.save();
                    }
                }
            });
            chipX -= frame.u(4.0f);
        }
        cy = this.slider(frame, x, cy, width, Lang.tr("hub.settings.dim"), null, state, "dim", 0, 90, y, height);
        cy = this.slider(frame, x, cy, width, Lang.tr("hub.settings.pin_opacity"), Lang.tr("hub.settings.pin_opacity_hint"), state, "pin_opacity", 30, 100, y, height);
        cy = this.caption(frame, Lang.tr("hub.settings.pins"), x, cy);
        for (final HubApp app : view.apps().all()) {
            if (!app.pinnable()) continue;
            final HubWindow window = view.window(app.id());
            float plate = frame.u(24.0f);
            float py = cy + (frame.u(52.0f) - plate) / 2.0f;
            frame.plate(x, py, plate, plate, app.colour());
            frame.icon(app.icon(), (float)x + frame.u(4.0f), py + frame.u(4.0f), frame.u(16.0f), -1);
            cy = this.row(frame, (float)x + plate + frame.u(10.0f), cy, (float)width - plate - frame.u(10.0f), app.title(), null, y, height);
            frame.toggle(right - frame.u(42.0f), cy - frame.u(52.0f) + (frame.u(52.0f) - frame.u(22.0f)) / 2.0f, window.pinned, "hub:set:pin:" + app.id(), new Runnable(){

                @Override
                public void run() {
                    view.pin(app.id(), !window.pinned);
                }
            });
        }
        cy = this.caption(frame, Lang.tr("hub.settings.notices"), x, cy);
        cy = this.toggle(frame, x, cy, width, Lang.tr("hub.settings.friends"), null, state, "notify_friends", y, height);
        cy = this.toggle(frame, x, cy, width, Lang.tr("hub.settings.messages"), null, state, "notify_messages", y, height);
        cy = this.toggle(frame, x, cy, width, Lang.tr("hub.settings.party"), null, state, "notify_party", y, height);
        cy = this.toggle(frame, x, cy, width, Lang.tr("hub.settings.sound"), null, state, "notify_sound", y, height);
        cy = this.caption(frame, Lang.tr("hub.settings.other"), x, cy);
        cy = this.toggle(frame, x, cy, width, Lang.tr("hub.settings.wheel"), Lang.tr("hub.settings.wheel_hint"), state, "wheel", y, height);
        String reset = Lang.tr("hub.settings.reset");
        float rw = frame.buttonWidth(reset);
        cy = this.row(frame, x, cy, width, Lang.tr("hub.settings.windows"), Lang.tr("hub.settings.windows_hint"), y, height);
        frame.button(right - rw, cy - frame.u(52.0f) + (frame.u(52.0f) - frame.u(32.0f)) / 2.0f, rw, frame.u(32.0f), reset, MenuLook.Kind.DARK, "hub:set:reset", new Runnable(){

            @Override
            public void run() {
                view.resetWindows();
                frame.say(Lang.tr("hub.settings.reset_done"));
            }
        });
    }

    private float measure(HubFrame frame, HubView view) {
        int pins = 0;
        for (HubApp app : view.apps().all()) {
            if (!app.pinnable()) continue;
            ++pins;
        }
        int rows = 4 + pins + 4 + 2;
        int captions = 5;
        return (float)rows * frame.u(52.0f) + (float)captions * HubSettingsApp.captionHeight(frame);
    }

    private static float captionHeight(HubFrame frame) {
        return frame.u(12.0f) * 1.3f + frame.u(16.0f);
    }

    private float caption(HubFrame frame, String text, float x, float y) {
        frame.caption(text, x + frame.u(2.0f), y + frame.u(10.0f));
        return y + HubSettingsApp.captionHeight(frame);
    }

    private float row(HubFrame frame, float x, float y, float width, String title, String hint, float top, float height) {
        float size = frame.u(14.0f);
        float hintSize = frame.u(12.0f);
        float block = size * 1.25f + (hint == null ? 0.0f : frame.u(2.0f) + hintSize * 1.25f);
        float ty = y + (frame.u(52.0f) - block) / 2.0f;
        float room = width - frame.u(240.0f);
        frame.bold(frame.fit(title, size, true, room), x, ty, size, -1183762);
        if (hint != null) {
            frame.text(frame.fit(hint, hintSize, false, room), x, ty + size * 1.25f + frame.u(2.0f), hintSize, -2131890194);
        }
        if (y + frame.u(52.0f) <= top + height) {
            frame.line(x, y + frame.u(52.0f) - frame.u(1.0f), width);
        }
        return y + frame.u(52.0f);
    }

    private float toggle(HubFrame frame, float x, float y, float width, String title, String hint, final ModuleState state, final String option, float top, float height) {
        float next = this.row(frame, x, y, width, title, hint, top, height);
        final boolean on = state.bool(option);
        frame.toggle(x + width - frame.u(10.0f) - frame.u(42.0f), y + (frame.u(52.0f) - frame.u(22.0f)) / 2.0f, on, "hub:set:" + option, new Runnable(){

            @Override
            public void run() {
                state.set(option, !on);
                HubSettingsApp.save();
            }
        });
        return next;
    }

    private float slider(HubFrame frame, float x, float y, float width, String title, String hint, final ModuleState state, final String option, final int min, final int max, float top, float height) {
        float next = this.row(frame, x, y, width, title, hint, top, height);
        int value = Math.max(min, Math.min(max, state.integer(option)));
        String shown = value + "%";
        float valueW = frame.u(44.0f);
        float right = x + width - frame.u(10.0f);
        frame.text(shown, right - frame.width(shown, frame.u(12.0f), false), y + (frame.u(52.0f) - frame.u(12.0f) * 1.2f) / 2.0f, frame.u(12.0f), -1460801554);
        float sw = frame.u(160.0f);
        frame.slider(right - valueW - sw, y + (frame.u(52.0f) - frame.u(22.0f)) / 2.0f, sw, (float)(value - min) / (float)(max - min), "hub:set:" + option, new HubFrame.Slide(){

            @Override
            public void to(float fraction) {
                float clamped = Math.max(0.0f, Math.min(1.0f, fraction));
                int step = 5;
                int picked = min + Math.round(clamped * (float)(max - min) / (float)step) * step;
                state.set(option, Math.max(min, Math.min(max, picked)));
            }
        });
        return next;
    }

    private static void save() {
        Hud hud = HudHooks.hud();
        if (hud != null) {
            hud.save();
        }
    }

    private static String join(List<String> parts) {
        StringBuilder out = new StringBuilder();
        for (String part : parts) {
            out.append(out.length() == 0 ? "" : " + ").append(part);
        }
        return out.toString();
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        this.scroll = Math.max(0, Math.min(this.scrollMax, this.scroll + (amount > 0.0 ? -40 : 40)));
        return true;
    }
}

