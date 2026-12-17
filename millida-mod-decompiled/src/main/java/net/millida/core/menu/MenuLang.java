/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.i18n.Lang;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.platform.Resources;

public final class MenuLang {
    static final String ROOT = "/assets/millida/menu_i18n/";
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final Map<String, Map<String, String>> TABLES = new ConcurrentHashMap<String, Map<String, String>>();
    private static volatile String code = "en_us";
    private static volatile String pinned;

    private MenuLang() {
    }

    public static void use(String fileCode) {
        code = fileCode == null ? "en_us" : fileCode;
    }

    public static String current() {
        return code;
    }

    public static void pin(String fileCode) {
        pinned = fileCode;
        if (fileCode != null) {
            MenuLang.use(fileCode);
        }
    }

    public static void follow() {
        String next;
        if (pinned != null) {
            return;
        }
        String raw = Lang.overrideCode();
        if (raw.isEmpty()) {
            raw = Lang.rawGameCode();
        }
        if (raw.isEmpty()) {
            raw = System.getProperty("millida.lang", "").trim();
        }
        if (!raw.isEmpty() && !(next = MenuLang.nearest(raw)).equals(code)) {
            MenuLang.use(next);
        }
    }

    static String nearest(String raw) {
        String base;
        String wanted;
        String string = wanted = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT).replace('-', '_');
        if (wanted.isEmpty()) {
            return "en_us";
        }
        if (!MenuLang.table(wanted).isEmpty()) {
            return wanted;
        }
        switch (base = wanted.indexOf(95) > 0 ? wanted.substring(0, wanted.indexOf(95)) : wanted) {
            case "pt": {
                return "pt_br";
            }
            case "es": {
                return "es_es";
            }
            case "de": {
                return "de_de";
            }
            case "uk": {
                return "uk_ua";
            }
            case "ru": 
            case "be": 
            case "kk": {
                return "ru_ru";
            }
        }
        return "en_us";
    }

    public static String themeName(Theme theme) {
        return MenuLang.named("theme." + theme.id(), theme.name());
    }

    public static String fontName(Type.Family family) {
        return MenuLang.named("font." + family.id, family.label);
    }

    private static String named(String key, String russian) {
        MenuLang.follow();
        String found = Lang.table(code).get(key);
        if (found == null && !"ru_ru".equals(code)) {
            found = Lang.table("en_us").get(key);
        }
        return found == null ? russian : found;
    }

    public static String text(String key) {
        MenuLang.follow();
        String found = MenuLang.table(code).get(key);
        if (found == null) {
            found = MenuLang.table("en_us").get(key);
        }
        if (found == null) {
            found = MenuLang.table("ru_ru").get(key);
        }
        return found == null ? key : found;
    }

    static Map<String, String> table(String fileCode) {
        Map<String, String> known = TABLES.get(fileCode);
        if (known == null && !(known = MenuLang.load(fileCode)).isEmpty()) {
            TABLES.put(fileCode, known);
        }
        return known;
    }

    public static boolean ready() {
        return !MenuLang.table("en_us").isEmpty();
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static Map<String, String> load(String fileCode) {
        if (!fileCode.matches("[a-z]{2,3}_[a-z0-9]{2,4}")) {
            return Collections.emptyMap();
        }
        try (InputStream in = Resources.open(ROOT + fileCode + ".json");){
            int read;
            if (in == null) {
                Map<String, String> map2 = Collections.emptyMap();
                return map2;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
            JsonValue root = Json.parse(new String(out.toByteArray(), UTF8));
            HashMap<String, String> table = new HashMap<String, String>();
            for (String key : root.keys()) {
                table.put(key, root.get(key).asString(key));
            }
            Map map = Collections.unmodifiableMap(table);
            return map;
        }
        catch (IOException unreadable) {
            return Collections.emptyMap();
        }
    }
}

