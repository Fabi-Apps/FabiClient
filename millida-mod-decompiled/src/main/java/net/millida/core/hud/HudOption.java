/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.Callable;
import net.millida.core.hud.EntryList;
import net.millida.core.hud.KeyBinding;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public abstract class HudOption {
    public final String id;
    public final String label;
    private volatile Callable<Boolean> visibleWhen;

    HudOption(String id, String label) {
        this.id = id;
        this.label = label;
    }

    public void visibleWhen(Callable<Boolean> condition) {
        this.visibleWhen = condition;
    }

    public boolean visible() {
        Callable<Boolean> condition = this.visibleWhen;
        if (condition == null) {
            return true;
        }
        try {
            Boolean shown = condition.call();
            return shown == null || shown != false;
        }
        catch (Exception broken) {
            return true;
        }
    }

    public abstract Object defaultValue();

    public abstract Object read(JsonValue var1);

    public abstract Object validate(Object var1);

    public abstract String toJson(Object var1);

    public Object migrate(JsonValue options) {
        return null;
    }

    public static Toggle toggle(String id, String label, boolean fallback) {
        return new Toggle(id, label, fallback);
    }

    public static Range range(String id, String label, int min, int max, int step, int fallback, String unit) {
        return new Range(id, label, min, max, step, fallback, unit);
    }

    public static Choice choice(String id, String label, String fallback, String ... pairs) {
        return new Choice(id, label, fallback, pairs);
    }

    public static Color color(String id, String label, int fallback, int ... presets) {
        return new Color(id, label, fallback, presets);
    }

    public static Key key(String id, String label) {
        return new Key(id, label, "");
    }

    public static Key key(String id, String label, String fallback) {
        return new Key(id, label, fallback);
    }

    public static Text text(String id, String label, int max) {
        return new Text(id, label, max);
    }

    public static Entries entries(String id, String label, String item, String help, int max, int legacySlots, Field ... fields) {
        return new Entries(id, label, item, help, max, legacySlots, fields);
    }

    static List<HudOption> list(HudOption ... options) {
        return Collections.unmodifiableList(new ArrayList<HudOption>(Arrays.asList(options)));
    }

    public static final class Toggle
    extends HudOption {
        final boolean fallback;

        Toggle(String id, String label, boolean fallback) {
            super(id, label);
            this.fallback = fallback;
        }

        @Override
        public Object defaultValue() {
            return this.fallback;
        }

        @Override
        public Object read(JsonValue raw) {
            return raw.asBoolean(this.fallback);
        }

        @Override
        public Object validate(Object value) {
            return value instanceof Boolean ? value : this.defaultValue();
        }

        @Override
        public String toJson(Object value) {
            return String.valueOf(this.validate(value));
        }
    }

    public static final class Range
    extends HudOption {
        public final int min;
        public final int max;
        public final int step;
        public final String unit;
        final int fallback;

        Range(String id, String label, int min, int max, int step, int fallback, String unit) {
            super(id, label);
            this.min = min;
            this.max = max;
            this.step = Math.max(1, step);
            this.fallback = fallback;
            this.unit = unit == null ? "" : unit;
        }

        @Override
        public Object defaultValue() {
            return this.fallback;
        }

        @Override
        public Object read(JsonValue raw) {
            if (!raw.isNumber()) {
                return this.defaultValue();
            }
            return this.validate(raw.asInt(this.fallback));
        }

        @Override
        public Object validate(Object value) {
            if (!(value instanceof Integer)) {
                return this.defaultValue();
            }
            int number = (Integer)value;
            return number < this.min || number > this.max ? this.defaultValue() : value;
        }

        public int stepped(int current, int direction) {
            return Math.max(this.min, Math.min(this.max, current + direction * this.step));
        }

        @Override
        public String toJson(Object value) {
            return String.valueOf(this.validate(value));
        }
    }

    public static final class Choice
    extends HudOption {
        public final List<String> values;
        public final List<String> labels;
        final String fallback;
        private volatile Set<String> plus = Collections.emptySet();

        Choice(String id, String label, String fallback, String ... pairs) {
            super(id, label);
            ArrayList<String> ids = new ArrayList<String>();
            ArrayList<String> names = new ArrayList<String>();
            int i = 0;
            while (i + 1 < pairs.length) {
                ids.add(pairs[i]);
                names.add(pairs[i + 1]);
                i += 2;
            }
            this.values = Collections.unmodifiableList(ids);
            this.labels = Collections.unmodifiableList(names);
            this.fallback = ids.contains(fallback) ? fallback : (ids.isEmpty() ? "" : (String)ids.get(0));
        }

        @Override
        public Object defaultValue() {
            return this.fallback;
        }

        @Override
        public Object read(JsonValue raw) {
            return this.validate(raw.asString(null));
        }

        @Override
        public Object validate(Object value) {
            return value instanceof String && this.values.contains(value) ? value : this.fallback;
        }

        public Choice markPlus(String ... ids) {
            LinkedHashSet<String> marked = new LinkedHashSet<String>(this.plus);
            for (String each : ids) {
                if (!this.values.contains(each)) continue;
                marked.add(each);
            }
            this.plus = Collections.unmodifiableSet(marked);
            return this;
        }

        public boolean plus(Object value) {
            return value instanceof String && this.plus.contains(value);
        }

        public boolean hasPlus() {
            return !this.plus.isEmpty();
        }

        public String firstFree() {
            for (String each : this.values) {
                if (this.plus.contains(each)) continue;
                return each;
            }
            return this.fallback;
        }

        public String unlocked(Object value, boolean withPlus) {
            String valid = (String)this.validate(value);
            return withPlus || !this.plus.contains(valid) ? valid : this.firstFree();
        }

        public String labelOf(Object value) {
            int index = this.values.indexOf(this.validate(value));
            return index < 0 ? "" : this.labels.get(index);
        }

        public String next(Object value, int direction) {
            int index = this.values.indexOf(this.validate(value));
            int size = this.values.size();
            return this.values.get(((index + direction) % size + size) % size);
        }

        @Override
        public String toJson(Object value) {
            return "\"" + Json.escape((String)this.validate(value)) + "\"";
        }
    }

    public static final class Color
    extends HudOption {
        public final List<Integer> presets;
        final int fallback;

        Color(String id, String label, int fallback, int ... presets) {
            super(id, label);
            this.fallback = fallback;
            ArrayList<Integer> list = new ArrayList<Integer>();
            for (int preset : presets) {
                list.add(preset);
            }
            if (!list.contains(fallback)) {
                list.add(0, fallback);
            }
            this.presets = Collections.unmodifiableList(list);
        }

        @Override
        public Object defaultValue() {
            return this.fallback;
        }

        @Override
        public Object read(JsonValue raw) {
            if (raw.isNumber()) {
                return (int)raw.asDouble(this.fallback);
            }
            Integer parsed = Color.parse(raw.asString(null));
            return parsed == null ? this.defaultValue() : parsed;
        }

        static Integer parse(String text) {
            if (text == null) {
                return null;
            }
            String hex = text.trim();
            if (hex.startsWith("#")) {
                hex = hex.substring(1);
            }
            if (hex.length() != 6 && hex.length() != 8) {
                return null;
            }
            try {
                long value = Long.parseLong(hex, 16);
                return (int)(hex.length() == 6 ? 0xFF000000L | value : value);
            }
            catch (NumberFormatException notHex) {
                return null;
            }
        }

        @Override
        public Object validate(Object value) {
            return value instanceof Integer ? value : this.defaultValue();
        }

        public int next(Object value, int direction) {
            int index = this.presets.indexOf(this.validate(value));
            int size = this.presets.size();
            int from = index < 0 ? 0 : index;
            return this.presets.get(((from + direction) % size + size) % size);
        }

        @Override
        public String toJson(Object value) {
            return "\"#" + String.format(Locale.ROOT, "%08X", (int)((Integer)this.validate(value))) + "\"";
        }
    }

    public static final class Key
    extends HudOption {
        final String fallback;

        Key(String id, String label, String fallback) {
            super(id, label);
            this.fallback = KeyBinding.valid(fallback) ? fallback : "";
        }

        @Override
        public Object defaultValue() {
            return this.fallback;
        }

        @Override
        public Object read(JsonValue raw) {
            return this.validate(raw.asString(null));
        }

        @Override
        public Object validate(Object value) {
            if ("".equals(value)) {
                return "";
            }
            return value instanceof String && KeyBinding.valid((String)value) ? value : this.fallback;
        }

        @Override
        public String toJson(Object value) {
            return "\"" + Json.escape((String)this.validate(value)) + "\"";
        }
    }

    public static final class Text
    extends HudOption {
        public final int max;

        Text(String id, String label, int max) {
            super(id, label);
            this.max = Math.max(1, max);
        }

        @Override
        public Object defaultValue() {
            return "";
        }

        @Override
        public Object read(JsonValue raw) {
            return this.validate(raw.asString(null));
        }

        @Override
        public Object validate(Object value) {
            return value instanceof String ? Text.clean((String)value, this.max) : "";
        }

        @Override
        public String toJson(Object value) {
            return "\"" + Json.escape((String)this.validate(value)) + "\"";
        }

        public static String clean(String text, int max) {
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < text.length() && out.length() < max; ++i) {
                char character = text.charAt(i);
                if (character < ' ' || character == '\u007f' || character >= '\u0080' && character < '\u00a0') continue;
                if (Character.isHighSurrogate(character)) {
                    boolean paired;
                    boolean bl = paired = i + 1 < text.length() && Character.isLowSurrogate(text.charAt(i + 1));
                    if (!paired || out.length() + 2 > max) continue;
                    out.append(character).append(text.charAt(++i));
                    continue;
                }
                if (Character.isLowSurrogate(character)) continue;
                out.append(character);
            }
            return out.toString();
        }
    }

    public static final class Entries
    extends HudOption {
        public final int max;
        public final List<Field> fields;
        public final String item;
        public final String help;
        final int legacySlots;

        Entries(String id, String label, String item, String help, int max, int legacySlots, Field ... fields) {
            super(id, label);
            this.item = item;
            this.help = help;
            this.max = Math.max(1, max);
            this.legacySlots = Math.max(0, legacySlots);
            this.fields = Collections.unmodifiableList(new ArrayList<Field>(Arrays.asList(fields)));
        }

        public int field(String fieldId) {
            for (int i = 0; i < this.fields.size(); ++i) {
                if (!this.fields.get((int)i).id.equals(fieldId)) continue;
                return i;
            }
            return -1;
        }

        @Override
        public Object defaultValue() {
            return EntryList.empty(this.fields.size());
        }

        @Override
        public Object read(JsonValue raw) {
            if (!raw.isArray()) {
                return this.defaultValue();
            }
            ArrayList<String[]> rows = new ArrayList<String[]>();
            for (JsonValue item : raw.items()) {
                if (rows.size() >= this.max) break;
                if (!item.isObject()) continue;
                String[] row = new String[this.fields.size()];
                for (int i = 0; i < row.length; ++i) {
                    row[i] = this.fields.get(i).clean(item.get(this.fields.get((int)i).id).asString(""));
                }
                rows.add(row);
            }
            return new EntryList(this.fields.size(), rows);
        }

        @Override
        public Object migrate(JsonValue options) {
            if (this.legacySlots == 0 || options == null || !options.isObject()) {
                return null;
            }
            ArrayList<String[]> rows = new ArrayList<String[]>();
            for (int slot = 1; slot <= this.legacySlots && rows.size() < this.max; ++slot) {
                String[] row = new String[this.fields.size()];
                boolean used = false;
                for (int i = 0; i < row.length; ++i) {
                    Field field = this.fields.get(i);
                    String raw = field.legacy == null ? "" : options.get(field.legacy + slot).asString("");
                    row[i] = field.clean(raw);
                    used |= !row[i].trim().isEmpty();
                }
                if (!used) continue;
                rows.add(row);
            }
            return rows.isEmpty() ? null : new EntryList(this.fields.size(), rows);
        }

        @Override
        public Object validate(Object value) {
            if (!(value instanceof EntryList) || ((EntryList)value).width() != this.fields.size()) {
                return this.defaultValue();
            }
            EntryList list = (EntryList)value;
            ArrayList<String[]> rows = new ArrayList<String[]>();
            for (String[] row : list.rows()) {
                if (rows.size() >= this.max) break;
                String[] clean = new String[row.length];
                for (int i = 0; i < row.length; ++i) {
                    clean[i] = this.fields.get(i).clean(row[i]);
                }
                rows.add(clean);
            }
            return new EntryList(this.fields.size(), rows);
        }

        @Override
        public String toJson(Object value) {
            EntryList list = (EntryList)this.validate(value);
            StringBuilder out = new StringBuilder("[");
            for (int row = 0; row < list.size(); ++row) {
                out.append(row == 0 ? "{" : ",{");
                for (int i = 0; i < this.fields.size(); ++i) {
                    if (i > 0) {
                        out.append(',');
                    }
                    out.append('\"').append(Json.escape(this.fields.get((int)i).id)).append("\":\"").append(Json.escape(list.get(row, i))).append('\"');
                }
                out.append('}');
            }
            return out.append(']').toString();
        }
    }

    public static final class Field {
        public final String id;
        public final String label;
        public final Kind kind;
        public final int max;
        final String legacy;

        private Field(String id, String label, Kind kind, int max, String legacy) {
            this.id = id;
            this.label = label;
            this.kind = kind;
            this.max = Math.max(1, max);
            this.legacy = legacy;
        }

        public static Field key(String id, String label, String legacy) {
            return new Field(id, label, Kind.KEY, 1, legacy);
        }

        public static Field line(String id, String label, int max, String legacy) {
            return new Field(id, label, Kind.LINE, max, legacy);
        }

        public static Field lines(String id, String label, int max, String legacy) {
            return new Field(id, label, Kind.LINES, max, legacy);
        }

        public boolean multiline() {
            return this.kind == Kind.LINES;
        }

        String clean(String raw) {
            if (raw == null) {
                return "";
            }
            if (this.kind == Kind.KEY) {
                return KeyBinding.valid(raw) ? raw : "";
            }
            if (this.kind == Kind.LINE) {
                return Text.clean(raw, this.max);
            }
            StringBuilder out = new StringBuilder();
            String[] lines = raw.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1);
            for (int i = 0; i < lines.length; ++i) {
                String line = Text.clean(lines[i], Math.max(0, this.max - out.length() - (i == 0 ? 0 : 1)));
                if (i > 0) {
                    if (out.length() >= this.max) break;
                    out.append('\n');
                }
                out.append(line);
            }
            return out.toString();
        }

        public static enum Kind {
            KEY,
            LINE,
            LINES;

        }
    }
}

