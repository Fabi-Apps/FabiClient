/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.milli;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleText;

public final class MilliCatalog {
    public static final int MAX_MODULES = 600;
    public static final int MAX_BYTES = 524288;
    public final String json;
    public final String hash;

    MilliCatalog(String json) {
        this.json = json;
        this.hash = MilliCatalog.sha256(json);
    }

    public static MilliCatalog of(List<HudModule> modules) {
        ArrayList out = new ArrayList();
        for (HudModule module : modules) {
            if (out.size() >= 600) break;
            LinkedHashMap<String, Object> entry = new LinkedHashMap<String, Object>();
            entry.put("id", module.id());
            entry.put("name", ModuleText.name(module));
            entry.put("group", module.group().name());
            entry.put("desc", ModuleText.description(module));
            ArrayList<Map<String, Object>> options = new ArrayList<Map<String, Object>>();
            for (HudOption option : module.options()) {
                Map<String, Object> described = MilliCatalog.option(module, option);
                if (described == null) continue;
                options.add(described);
            }
            entry.put("options", options);
            out.add(entry);
        }
        LinkedHashMap root = new LinkedHashMap();
        root.put("modules", out);
        return new MilliCatalog(MilliCatalog.canonical(root));
    }

    private static Map<String, Object> option(HudModule module, HudOption option) {
        LinkedHashMap<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("id", option.id);
        out.put("label", ModuleText.option(module, option));
        if (option instanceof HudOption.Toggle) {
            out.put("type", "toggle");
        } else if (option instanceof HudOption.Range) {
            HudOption.Range range = (HudOption.Range)option;
            out.put("type", "slider");
            out.put("min", range.min);
            out.put("max", range.max);
            out.put("step", range.step);
        } else if (option instanceof HudOption.Choice) {
            HudOption.Choice choice = (HudOption.Choice)option;
            out.put("type", "select");
            ArrayList values = new ArrayList();
            for (int i = 0; i < choice.values.size(); ++i) {
                LinkedHashMap<String, String> value = new LinkedHashMap<String, String>();
                value.put("value", choice.values.get(i));
                value.put("label", choice.labels.get(i));
                values.add(value);
            }
            out.put("values", values);
        } else if (option instanceof HudOption.Color) {
            out.put("type", "color");
        } else if (option instanceof HudOption.Key) {
            out.put("type", "key");
        } else {
            return null;
        }
        return out;
    }

    public static String canonical(Object value) {
        StringBuilder out = new StringBuilder();
        MilliCatalog.write(out, value);
        return out.toString();
    }

    private static void write(StringBuilder out, Object value) {
        if (value == null) {
            out.append("null");
        } else if (value instanceof String) {
            MilliCatalog.string(out, (String)value);
        } else if (value instanceof Boolean) {
            out.append((Boolean)value);
        } else if (value instanceof Number) {
            double d = ((Number)value).doubleValue();
            if (d == Math.rint(d) && !Double.isInfinite(d) && Math.abs(d) < 1.0E15) {
                out.append((long)d);
            } else {
                out.append(d);
            }
        } else if (value instanceof Map) {
            out.append('{');
            boolean first = true;
            for (Object entryObj : new TreeMap((Map)value).entrySet()) {
                Map.Entry entry = (Map.Entry)entryObj;
                if (!first) {
                    out.append(',');
                }
                first = false;
                MilliCatalog.string(out, (String)entry.getKey());
                out.append(':');
                MilliCatalog.write(out, entry.getValue());
            }
            out.append('}');
        } else if (value instanceof List) {
            out.append('[');
            boolean first = true;
            for (Object item : (List)value) {
                if (!first) {
                    out.append(',');
                }
                first = false;
                MilliCatalog.write(out, item);
            }
            out.append(']');
        } else {
            MilliCatalog.string(out, String.valueOf(value));
        }
    }

    private static void string(StringBuilder out, String text) {
        out.append('\"');
        block9: for (int i = 0; i < text.length(); ++i) {
            char c = text.charAt(i);
            switch (c) {
                case '\"': {
                    out.append("\\\"");
                    continue block9;
                }
                case '\\': {
                    out.append("\\\\");
                    continue block9;
                }
                case '\n': {
                    out.append("\\n");
                    continue block9;
                }
                case '\r': {
                    out.append("\\r");
                    continue block9;
                }
                case '\t': {
                    out.append("\\t");
                    continue block9;
                }
                case '\b': {
                    out.append("\\b");
                    continue block9;
                }
                case '\f': {
                    out.append("\\f");
                    continue block9;
                }
                default: {
                    if (c < ' ' || c == '\u2028' || c == '\u2029') {
                        out.append(String.format("\\u%04x", c));
                        continue block9;
                    }
                    out.append(c);
                }
            }
        }
        out.append('\"');
    }

    static String sha256(String text) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(64);
            for (byte b : digest) {
                hex.append(Character.forDigit(b >> 4 & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
            }
            return hex.toString();
        }
        catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("every Java has SHA-256", impossible);
        }
    }
}

