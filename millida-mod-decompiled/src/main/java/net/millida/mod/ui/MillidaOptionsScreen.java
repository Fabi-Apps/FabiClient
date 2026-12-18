/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.Codec
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_315
 *  net.minecraft.class_437
 *  net.minecraft.class_4667
 *  net.minecraft.class_7172
 *  net.minecraft.class_7172$class_7173
 *  net.minecraft.class_7172$class_7174
 *  net.minecraft.class_7172$class_7178
 *  net.minecraft.class_7172$class_7277
 */
package net.millida.mod.ui;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.Arrays;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.theme.Themes;
import net.millida.core.i18n.Lang;
import net.millida.core.menu.MenuBackground;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.MenuPrefs;
import net.millida.core.music.Music;
import net.millida.core.music.MusicPlayer;
import net.millida.core.music.Station;
import net.millida.mod.ui.MenuV23;
import net.millida.mod.ui.PerformanceOptions;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_437;
import net.minecraft.class_4667;
import net.minecraft.class_7172;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class MillidaOptionsScreen
extends class_4667 {
    static final String[][] LANGUAGES = new String[][]{{"", ""}, {"ru_ru", "\u0420\u0443\u0441\u0441\u043a\u0438\u0439"}, {"uk_ua", "\u0423\u043a\u0440\u0430\u0457\u043d\u0441\u044c\u043a\u0430"}, {"en_us", "English"}, {"de_de", "Deutsch"}, {"es_es", "Espa\u00f1ol"}, {"pt_br", "Portugu\u00eas"}};

    static String languageName(String code) {
        for (String[] each : LANGUAGES) {
            if (!each[0].equals(code)) continue;
            return each[0].isEmpty() ? MenuLang.text("menu23.look.lang.game") : each[1];
        }
        return code;
    }

    MillidaOptionsScreen(class_437 lastScreen, class_315 options) {
        super(lastScreen, options, (class_2561)class_2561.method_43470((String)MenuLang.text("menu23.vs.millida.fn")));
    }

    protected void method_60325() {
        MenuPrefs prefs = MenuV23.prefs();
        class_7172 menu = class_7172.method_41751((String)MenuLang.text("menu23.set.menu.millida"), (boolean)prefs.millidaMenu(), prefs::millidaMenu);
        class_7172<String> background = new class_7172<String>(MenuLang.text("menu23.vs.bg"), class_7172.method_42399(), (caption, id) -> class_2561.method_43470((String)MenuBackground.name(id)), (class_7172.class_7178)new class_7172.class_7173(Arrays.asList(MenuBackground.ids()), (Codec)Codec.STRING), prefs.background(), id -> {
            if (MenuBackground.pick(prefs, id)) {
                class_310.method_1551().execute(() -> this.method_41843());
            }
        });
        class_7172 season = class_7172.method_41751((String)MenuLang.text("menu23.bg.auto"), (boolean)prefs.backgroundAuto(), prefs::backgroundAuto);
        class_7172 motion = class_7172.method_41750((String)MenuLang.text("menu23.set.motion"), (class_7172.class_7277)class_7172.method_42717((class_2561)class_2561.method_43470((String)MenuLang.text("menu23.set.motion.sub"))), (boolean)prefs.motion(), prefs::motion);
        class_7172 music = class_7172.method_41751((String)MenuLang.text("menu23.vs.music"), (boolean)prefs.menuMusic(), prefs::menuMusic);
        class_7172<Integer> volume = new class_7172<Integer>(MenuLang.text("menu23.vs.music.volume"), class_7172.method_42399(), (caption, percent) -> class_315.method_41783((class_2561)caption, (class_2561)class_2561.method_43470((String)(percent + "%"))), (class_7172.class_7178)new class_7172.class_7174(0, 100, true), prefs.menuMusicVolume(), prefs::menuMusicVolume);
        Hud hud = HudHooks.hud();
        HudSettings look = hud == null ? null : hud.settings();
        this.field_51824.method_75365((class_2561)class_2561.method_43470((String)MenuLang.text("menu23.g.millida")));
        this.field_51824.method_20408(new class_7172[]{menu, background});
        this.field_51824.method_20408(new class_7172[]{season, motion});
        this.field_51824.method_20408(new class_7172[]{music, volume});
        PerformanceOptions.add(this.field_51824, (class_437)this, this.field_21336);
        if (look != null) {
            this.field_51824.method_75365((class_2561)class_2561.method_43470((String)MenuLang.text("menu23.g.look")));
            ArrayList<String> themes = new ArrayList<String>();
            for (Theme theme : Themes.all()) {
                themes.add(theme.id());
            }
            class_7172<String> theme = new class_7172<String>(MenuLang.text("menu23.look.theme"), class_7172.method_42399(), (caption, id) -> class_2561.method_43470((String)MenuLang.themeName(Themes.get(id))), (class_7172.class_7178)new class_7172.class_7173(themes, (Codec)Codec.STRING), look.theme(), id -> {
                look.pickTheme((String)id);
                hud.save();
            });
            ArrayList<String> fonts = new ArrayList<String>();
            for (Type.Family family : Type.Family.values()) {
                fonts.add(family.id);
            }
            class_7172<String> font = new class_7172<String>(MenuLang.text("menu23.look.font"), class_7172.method_42399(), (caption, id) -> class_2561.method_43470((String)MenuLang.fontName(Type.Family.of(id))), (class_7172.class_7178)new class_7172.class_7173(fonts, (Codec)Codec.STRING), look.font(), id -> {
                look.font((String)id);
                hud.save();
            });
            class_7172<Integer> scale = new class_7172<Integer>(MenuLang.text("menu23.look.scale"), class_7172.method_42399(), (caption, percent) -> class_315.method_41783((class_2561)caption, (class_2561)class_2561.method_43470((String)(percent + "%"))), (class_7172.class_7178)new class_7172.class_7174(80, 120, true), look.menuScale(), percent -> {
                look.menuScale((int)percent);
                hud.save();
            });
            ArrayList<String> languages = new ArrayList<String>();
            for (String[] each : LANGUAGES) {
                if (!each[0].isEmpty() && !"ru_ru".equals(each[0]) && Lang.table(each[0]).isEmpty()) continue;
                languages.add(each[0]);
            }
            class_7172<String> class_71722 = new class_7172<String>(MenuLang.text("menu23.look.lang"), class_7172.method_42399(), (caption, code) -> class_2561.method_43470((String)MillidaOptionsScreen.languageName(code)), (class_7172.class_7178)new class_7172.class_7173(languages, (Codec)Codec.STRING), (languages.contains(look.language()) ? look.language() : ""), code -> {
                look.language((String)code);
                hud.save();
            });
            this.field_51824.method_20408(new class_7172[]{theme, font});
            this.field_51824.method_20408(new class_7172[]{scale, class_71722});
        }
        this.field_51824.method_75365((class_2561)class_2561.method_43470((String)MenuLang.text("menu23.g.radio")));
        MusicPlayer player = Music.player();
        class_7172 radioMenu = class_7172.method_41751((String)MenuLang.text("menu23.radio.menu"), (boolean)prefs.radioMenu(), prefs::radioMenu);
        class_7172 radioWorld = class_7172.method_41751((String)MenuLang.text("menu23.radio.world"), (boolean)prefs.radioWorld(), prefs::radioWorld);
        class_7172 radioOff = class_7172.method_41751((String)MenuLang.text("menu23.radio.off"), (boolean)prefs.radioOff(), prefs::radioOff);
        class_7172<Integer> radioVolume = new class_7172<Integer>(MenuLang.text("menu23.radio.volume"), class_7172.method_42399(), (caption, percent) -> class_315.method_41783((class_2561)caption, (class_2561)class_2561.method_43470((String)(percent + "%"))), (class_7172.class_7178)new class_7172.class_7174(0, 100, true), (player == null ? 50 : player.prefs().volume()), percent -> {
            if (player != null) {
                player.prefs().volume((int)percent);
            }
        });
        this.field_51824.method_20408(new class_7172[]{radioVolume, radioOff});
        if (player != null && !player.catalog().stations().isEmpty()) {
            ArrayList<String> stations = new ArrayList<String>();
            for (Station each : player.catalog().stations()) {
                stations.add(each.id);
            }
            String string = player.station() != null ? player.station().id : (String)stations.get(0);
            class_7172<String> station = new class_7172<String>(MenuLang.text("menu23.radio.station"), class_7172.method_42399(), (caption, id) -> class_2561.method_43470((String)(player.catalog().station((String)id) != null ? player.catalog().station((String)id).name : id)), (class_7172.class_7178)new class_7172.class_7173(stations, (Codec)Codec.STRING), string, id -> player.select(player.catalog().station((String)id)));
            this.field_51824.method_20408(new class_7172[]{station, null});
        }
        this.field_51824.method_20408(new class_7172[]{radioMenu, radioWorld});
    }
}

