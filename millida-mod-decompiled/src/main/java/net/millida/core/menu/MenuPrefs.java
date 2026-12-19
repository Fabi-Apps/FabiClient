/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import net.millida.core.SettingsFile;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.menu.MenuBackground;
import net.millida.core.menu.MenuLang;
import net.millida.core.music.Music;
import net.millida.core.music.MusicPlayer;

public final class MenuPrefs {
    public static final String FILE_NAME = "millida-menu.json";
    public static final String MENU_MILLIDA = "millida";
    public static final String MENU_VANILLA = "vanilla";
    public static final String BG_CAVE = "cave";
    public static final String[][] LANGUAGES = new String[][]{{"ru", "ru_ru", "\u0420\u0443\u0441\u0441\u043a\u0438\u0439"}, {"en", "en_us", "English"}, {"uk", "uk_ua", "\u0423\u043a\u0440\u0430\u0457\u043d\u0441\u044c\u043a\u0430"}, {"es", "es_es", "Espa\u00f1ol"}, {"pt-BR", "pt_br", "Portugu\u00eas (Brasil)"}, {"de", "de_de", "Deutsch"}};
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final MenuPrefs SHARED = new MenuPrefs();
    private volatile String menu = "millida";
    private volatile String background = "millida";
    private volatile boolean backgroundAuto = true;
    private volatile boolean motion = true;
    private volatile boolean graphicsAuto;
    private volatile boolean setupDone;
    private volatile boolean menuMusic = true;
    private volatile int menuMusicVolume = 50;
    private volatile boolean radioMenu = true;
    private volatile boolean radioWorld = false;
    private volatile boolean radioOff = false;
    private volatile Path file;
    private volatile boolean loaded;

    public static MenuPrefs shared() {
        return SHARED;
    }

    public boolean loaded() {
        return this.loaded && this.file != null;
    }

    public synchronized void load(Path configFile) {
        if (!this.loaded) {
            this.loaded = true;
            Path path = this.file = configFile == null ? null : configFile.resolveSibling(FILE_NAME);
            if (this.file != null && Files.isRegularFile(this.file, new LinkOption[0])) {
                try {
                    this.parse(new String(Files.readAllBytes(this.file), UTF8));
                }
                catch (Exception unreadable) {
                    System.err.println("FabiClient: menu settings unreadable, defaults used: " + unreadable);
                }
            }
        }
        this.applyLanguage();
    }

    void parse(String text) {
        JsonValue root = Json.parse(text);
        if (root == null || !root.isObject()) {
            return;
        }
        this.menu = MENU_VANILLA.equals(root.get("menu").asString("")) ? MENU_VANILLA : MENU_MILLIDA;
        this.background = root.get("bg").asString(MENU_MILLIDA);
        if (!MenuBackground.known(this.background)) {
            this.background = MENU_MILLIDA;
        }
        this.backgroundAuto = root.get("bgAuto").asBoolean(true);
        this.motion = root.get("motion").asBoolean(true);
        this.graphicsAuto = root.get("gfxAuto").asBoolean(false);
        this.setupDone = root.get("setup").asBoolean(false);
        this.menuMusic = root.get("music").asBoolean(true);
        this.menuMusicVolume = MenuPrefs.clampVolume(root.get("musicVol").asInt(50));
        this.radioMenu = root.get("radioMenu").asBoolean(true);
        this.radioWorld = root.get("radioWorld").asBoolean(false);
        this.radioOff = root.get("radioOff").asBoolean(false);
        this.radioRules();
    }

    String toJson() {
        return "{\"menu\":\"" + this.menu + "\",\"bg\":\"" + Json.escape(this.background) + "\",\"bgAuto\":" + this.backgroundAuto + ",\"motion\":" + this.motion + ",\"gfxAuto\":" + this.graphicsAuto + ",\"setup\":" + this.setupDone + ",\"music\":" + this.menuMusic + ",\"musicVol\":" + this.menuMusicVolume + ",\"radioMenu\":" + this.radioMenu + ",\"radioWorld\":" + this.radioWorld + ",\"radioOff\":" + this.radioOff + "}\n";
    }

    private void save() {
        Path target = this.file;
        if (target != null) {
            SettingsFile.writeAtomically(target, this.toJson(), "menu settings");
        }
    }

    public boolean millidaMenu() {
        return MENU_MILLIDA.equals(this.menu);
    }

    public void millidaMenu(boolean value) {
        this.menu = value ? MENU_MILLIDA : MENU_VANILLA;
        this.save();
    }

    public String background() {
        return this.background;
    }

    public void background(String id) {
        this.background = id;
        this.save();
    }

    public boolean backgroundAuto() {
        return this.backgroundAuto;
    }

    public void backgroundAuto(boolean value) {
        this.backgroundAuto = value;
        this.save();
    }

    public boolean motion() {
        return this.motion;
    }

    public void motion(boolean value) {
        this.motion = value;
        this.save();
    }

    public boolean graphicsAuto() {
        return this.graphicsAuto;
    }

    public void graphicsAuto(boolean value) {
        this.graphicsAuto = value;
        this.save();
    }

    public boolean setupDone() {
        return this.setupDone;
    }

    public void setupDone(boolean value) {
        this.setupDone = value;
        this.save();
    }

    public boolean menuMusic() {
        return this.menuMusic;
    }

    public void menuMusic(boolean value) {
        this.menuMusic = value;
        this.save();
    }

    public int menuMusicVolume() {
        return this.menuMusicVolume;
    }

    public void menuMusicVolume(int percent) {
        this.menuMusicVolume = MenuPrefs.clampVolume(percent);
        this.save();
    }

    public boolean radioMenu() {
        return this.radioMenu;
    }

    public void radioMenu(boolean value) {
        this.radioMenu = value;
        this.radioRules();
        this.save();
    }

    public boolean radioWorld() {
        return this.radioWorld;
    }

    public void radioWorld(boolean value) {
        this.radioWorld = value;
        this.radioRules();
        this.save();
    }

    public boolean radioOff() {
        return this.radioOff;
    }

    public void radioOff(boolean value) {
        MusicPlayer player;
        this.radioOff = value;
        this.radioRules();
        if (value && (player = Music.player()) != null) {
            player.pause();
        }
        this.save();
    }

    private void radioRules() {
        MusicPlayer.inMenuAllowed = this.radioMenu;
        MusicPlayer.inWorldAllowed = this.radioWorld;
        MusicPlayer.off = this.radioOff;
    }

    private static int clampVolume(int percent) {
        return Math.max(0, Math.min(100, percent));
    }

    public String languageId() {
        String code = MenuLang.current();
        for (String[] each : LANGUAGES) {
            if (!each[1].equals(code)) continue;
            return each[0];
        }
        return "en";
    }

    public void language(String id) {
        MenuLang.pin(id == null || id.isEmpty() ? null : MenuPrefs.codeOf(id));
        this.applyLanguage();
    }

    private void applyLanguage() {
        MenuLang.follow();
    }

    private static String codeOf(String id) {
        for (String[] each : LANGUAGES) {
            if (!each[0].equals(id)) continue;
            return each[1];
        }
        return "en_us";
    }
}

