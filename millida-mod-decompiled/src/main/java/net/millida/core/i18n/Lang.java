/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.i18n;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.platform.Resources;

public final class Lang {
    public static final String RUSSIAN = "ru_ru";
    public static final String ENGLISH = "en_us";
    public static final String ROOT = "/assets/millida/i18n/";
    private static final Map<String, Map<String, String>> TABLES = new ConcurrentHashMap<String, Map<String, String>>();
    private static volatile Source source;
    private static volatile String override;

    private Lang() {
    }

    public static void source(Source value) {
        source = value;
    }

    public static void override(String code) {
        override = code == null || code.trim().isEmpty() ? null : code;
    }

    public static String overrideCode() {
        String picked = override;
        return picked == null ? "" : picked.trim().toLowerCase(Locale.ROOT).replace('-', '_');
    }

    public static String code() {
        String picked = override;
        return picked != null ? Lang.resolve(picked) : Lang.gameCode();
    }

    public static String rawGameCode() {
        Source current = source;
        try {
            String raw = current == null ? null : current.code();
            return raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT).replace('-', '_');
        }
        catch (RuntimeException unreadable) {
            return "";
        }
    }

    public static String gameCode() {
        String raw;
        Source current = source;
        try {
            raw = current == null ? null : current.code();
        }
        catch (RuntimeException unreadable) {
            raw = null;
        }
        return Lang.resolve(raw);
    }

    static String resolve(String raw) {
        String wanted;
        String string = wanted = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT).replace('-', '_');
        if (wanted.isEmpty() || wanted.startsWith("ru")) {
            return RUSSIAN;
        }
        if (wanted.equals(ENGLISH) || Lang.table(wanted).isEmpty()) {
            return ENGLISH;
        }
        return wanted;
    }

    public static boolean russian() {
        return RUSSIAN.equals(Lang.code());
    }

    public static String tr(String key) {
        String code = Lang.code();
        String found = Lang.table(code).get(key);
        if (found == null && !ENGLISH.equals(code)) {
            found = Lang.table(ENGLISH).get(key);
        }
        if (found == null) {
            found = Lang.table(RUSSIAN).get(key);
        }
        return found == null ? key : found;
    }

    public static String tr(String key, Object ... args) {
        return Lang.fill(Lang.tr(key), args);
    }

    public static String or(String key, String russian) {
        String code = Lang.code();
        if (RUSSIAN.equals(code)) {
            return russian;
        }
        String found = Lang.table(code).get(key);
        if (found == null && !ENGLISH.equals(code)) {
            found = Lang.table(ENGLISH).get(key);
        }
        return found == null ? russian : found;
    }

    static String fill(String pattern, Object ... args) {
        if (args == null || args.length == 0) {
            return pattern;
        }
        StringBuilder out = new StringBuilder(pattern.length() + 16);
        int i = 0;
        while (i < pattern.length()) {
            int close;
            char c = pattern.charAt(i);
            int n = close = c == '{' ? pattern.indexOf(125, i) : -1;
            if (close > i + 1) {
                int at;
                String index = pattern.substring(i + 1, close);
                int n2 = at = Lang.digits(index) ? Integer.parseInt(index) : -1;
                if (at >= 0 && at < args.length) {
                    out.append(args[at]);
                    i = close + 1;
                    continue;
                }
            }
            out.append(c);
            ++i;
        }
        return out.toString();
    }

    private static boolean digits(String text) {
        if (text.isEmpty() || text.length() > 2) {
            return false;
        }
        for (int i = 0; i < text.length(); ++i) {
            if (Character.isDigit(text.charAt(i))) continue;
            return false;
        }
        return true;
    }

    public static Map<String, String> table(String code) {
        Map<String, String> known = TABLES.get(code);
        if (known == null) {
            known = Lang.load(code);
            TABLES.put(code, known);
        }
        return known;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static Map<String, String> load(String code) {
        if (!code.matches("[a-z]{2,3}_[a-z0-9]{2,4}")) {
            return Collections.emptyMap();
        }
        try (InputStream in = Resources.open(ROOT + code + ".json");){
            if (in == null) {
                Map<String, String> map2 = Collections.emptyMap();
                return map2;
            }
            JsonValue root = Json.parse(Lang.read(in));
            HashMap<String, String> out = new HashMap<String, String>();
            for (String key : root.keys()) {
                JsonValue value = root.get(key);
                if (!value.isString()) continue;
                out.put(key, value.asString(""));
            }
            Map map = Collections.unmodifiableMap(out);
            return map;
        }
        catch (IOException unreadable) {
            return Collections.emptyMap();
        }
    }

    private static String read(InputStream in) throws IOException {
        int read;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        while ((read = in.read(buffer)) > 0) {
            out.write(buffer, 0, read);
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    public static interface Source {
        public String code();
    }
}

