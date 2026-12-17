/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuSearch;

public final class SettingsFinder {
    private SettingsFinder() {
    }

    public static List<Result> find(String query, int limit) {
        Hud hud;
        Hud hud2 = hud = HudHooks.started() ? HudHooks.hud() : null;
        if (hud == null || query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<MenuSearch.Item> items = new ArrayList<MenuSearch.Item>();
        for (MenuSearch.Item item : MenuSearch.index(hud, Arrays.asList(HudMenu.Tab.values()))) {
            if (item.key.startsWith("tab:")) continue;
            items.add(item);
        }
        ArrayList<Result> out = new ArrayList<Result>();
        for (MenuSearch.Hit hit : MenuSearch.find(items, query, limit)) {
            out.add(new Result(hit.item.title, hit.item.crumb, hit.item.moduleId));
        }
        return out;
    }

    public static final class Result {
        public final String title;
        public final String path;
        public final String moduleId;

        Result(String title, String path, String moduleId) {
            this.title = title;
            this.path = path;
            this.moduleId = moduleId;
        }
    }
}

