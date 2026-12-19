/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_2561
 *  net.minecraft.class_315
 *  net.minecraft.class_339
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 *  net.minecraft.class_4667
 *  net.minecraft.class_6599
 *  net.minecraft.class_7172
 *  net.minecraft.class_7919
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.view.SettingsFinder;
import net.millida.core.menu.MenuLang;
import net.millida.mod.ui.ButtonIcons;
import net.millida.mod.ui.HudScreen;
import net.millida.mod.ui.SearchBox;
import net.millida.mod.ui.SettingsIndex;
import net.millida.mod.ui.VanillaSettings;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_315;
import net.minecraft.class_339;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_4667;
import net.minecraft.class_6599;
import net.minecraft.class_7172;
import net.minecraft.class_7919;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;

final class SettingsSearchScreen
extends class_4667 {
    private static SettingsIndex index;
    private static String indexLanguage;
    private String query;
    private SearchBox box;
    private boolean swapping;

    SettingsSearchScreen(class_437 lastScreen, class_315 options, String query) {
        super(lastScreen, options, (class_2561)class_2561.method_43470((String)MenuLang.text("menu23.vs.title")));
        this.query = query;
    }

    String query() {
        return this.query;
    }

    private SettingsIndex index() {
        String language = this.field_22787.field_1690.field_1883;
        if (index == null || !language.equals(indexLanguage)) {
            index = new SettingsIndex(this.field_22787);
            indexLanguage = language;
        }
        return index;
    }

    protected void method_25426() {
        super.method_25426();
        this.box = VanillaSettings.searchField(this.field_22787, (class_437)this, this.query);
        this.box.method_1863(text -> {
            if (!text.equals(this.query)) {
                this.swapping = true;
                this.field_22787.method_1507((class_437)new SettingsSearchScreen(this.field_21335, this.field_21336, (String)text));
            }
        });
        this.method_37063(this.box);
    }

    protected void method_57732() {
    }

    public void method_25432() {
        if (!this.swapping) {
            super.method_25432();
        }
    }

    protected void method_56131() {
        if (this.box != null) {
            this.method_48265((class_364)this.box);
        } else {
            super.method_56131();
        }
    }

    protected void method_48640() {
        super.method_48640();
        if (this.box != null) {
            VanillaSettings.placeField((class_437)this, this.box);
        }
    }

    protected void method_60325() {
        if (this.query.trim().isEmpty()) {
            return;
        }
        List<SettingsIndex.Item> found = this.index().search(this.field_21336, this.query);
        List<SettingsFinder.Result> millida = SettingsFinder.find(this.query, 12);
        if (found.isEmpty() && millida.isEmpty()) {
            this.field_51824.method_75365((class_2561)class_2561.method_43470((String)MenuLang.text("menu23.vs.none")).method_27692(class_124.field_1080));
            return;
        }
        this.addMillida(millida);
        String section = null;
        ArrayList pending = new ArrayList();
        ArrayList<class_339> keys = new ArrayList<class_339>();
        for (SettingsIndex.Item item : found) {
            if (!item.section.equals(section)) {
                this.flush(pending, keys);
                section = item.section;
                this.field_51824.method_75365((class_2561)class_2561.method_43470((String)(section + " \u203a")).method_27692(class_124.field_1080));
            }
            if (item.key != null) {
                keys.add((class_339)class_4185.method_46430((class_2561)class_2561.method_43471((String)item.key.method_1431()).method_27693(": ").method_10852(item.key.method_16007()), self -> this.field_22787.method_1507((class_437)new class_6599((class_437)this, this.field_21336))).method_46432(150).method_46431());
                continue;
            }
            pending.add(item.option);
        }
        this.flush(pending, keys);
    }

    private void addMillida(List<SettingsFinder.Result> found) {
        if (found.isEmpty()) {
            return;
        }
        this.field_51824.method_75365((class_2561)class_2561.method_43470((String)"FabiClient \u203a").method_27692(class_124.field_1080));
        ArrayList<class_4185> row = new ArrayList<class_4185>();
        for (SettingsFinder.Result result : found) {
            String text = result.path == null ? result.title : result.path + ": " + result.title;
            class_4185 button = class_4185.method_46430((class_2561)class_2561.method_43470((String)text), self -> this.field_22787.method_1507((class_437)HudScreen.search((class_437)this, this.query))).method_46432(150).method_46431();
            button.method_47400(class_7919.method_47407((class_2561)class_2561.method_43470((String)text)));
            ButtonIcons.force((class_339)button, "millida-mark");
            row.add(button);
            if (row.size() != 2) continue;
            this.field_51824.method_58227(new ArrayList(row));
            row.clear();
        }
        if (!row.isEmpty()) {
            this.field_51824.method_58227(new ArrayList(row));
        }
    }

    private void flush(List<class_7172<?>> pending, List<class_339> keys) {
        if (!pending.isEmpty()) {
            this.field_51824.method_20408(pending.toArray(new class_7172[0]));
            pending.clear();
        }
        if (!keys.isEmpty()) {
            this.field_51824.method_58227(new ArrayList<class_339>(keys));
            keys.clear();
        }
    }

    static {
        indexLanguage = "";
    }
}

