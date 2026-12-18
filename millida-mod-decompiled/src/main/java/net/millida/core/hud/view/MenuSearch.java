/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.i18n.Lang;
import net.millida.core.text.SearchText;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class MenuSearch {
    static final float MIN_SCORE = 28.0f;
    static final int MARK_SCORE = 30;
    private static final String[][] TRANSLIT = new String[][]{{"shch", "\u0449"}, {"sch", "\u0449"}, {"zh", "\u0436"}, {"kh", "\u0445"}, {"ch", "\u0447"}, {"sh", "\u0448"}, {"ts", "\u0446"}, {"yu", "\u044e"}, {"ya", "\u044f"}, {"yo", "\u0435"}, {"ye", "\u0435"}, {"a", "\u0430"}, {"b", "\u0431"}, {"v", "\u0432"}, {"g", "\u0433"}, {"d", "\u0434"}, {"e", "\u0435"}, {"z", "\u0437"}, {"i", "\u0438"}, {"y", "\u044b"}, {"j", "\u0439"}, {"k", "\u043a"}, {"l", "\u043b"}, {"m", "\u043c"}, {"n", "\u043d"}, {"o", "\u043e"}, {"p", "\u043f"}, {"r", "\u0440"}, {"s", "\u0441"}, {"t", "\u0442"}, {"u", "\u0443"}, {"f", "\u0444"}, {"h", "\u0445"}, {"c", "\u0446"}, {"w", "\u0432"}, {"x", "\u043a\u0441"}, {"q", "\u043a"}};
    private static final String[][] SYNONYMS = MenuSearch.normalized(new String[][]{{"fps", "\u0444\u043f\u0441", "\u043a\u0430\u0434\u0440\u044b", "\u043a\u0430\u0434\u0440\u043e\u0432"}, {"hud", "\u0445\u0443\u0434", "\u0438\u043d\u0442\u0435\u0440\u0444\u0435\u0439\u0441"}, {"\u043d\u0438\u043a", "\u043d\u0438\u043a\u043d\u0435\u0439\u043c", "nick", "nickname", "nametag", "\u043d\u0435\u0439\u043c\u0442\u0435\u0433"}, {"\u043f\u043e\u0433\u043e\u0434\u0430", "\u0434\u043e\u0436\u0434\u044c", "\u0441\u043d\u0435\u0433", "weather", "rain", "\u044f\u0441\u043d\u0430\u044f"}, {"\u043f\u0440\u0438\u0446\u0435\u043b", "crosshair", "\u043a\u0440\u043e\u0441\u0441\u0445\u0435\u0439\u0440", "\u043f\u0435\u0440\u0435\u043a\u0440\u0435\u0441\u0442\u0438\u0435"}, {"\u043f\u0438\u043d\u0433", "ping", "\u0437\u0430\u0434\u0435\u0440\u0436\u043a\u0430", "\u043b\u0430\u0433\u0438"}, {"\u043a\u043e\u043e\u0440\u0434\u0438\u043d\u0430\u0442\u044b", "\u043a\u043e\u043e\u0440\u0434\u044b", "xyz", "coords"}, {"zoom", "\u0437\u0443\u043c", "\u043f\u0440\u0438\u0431\u043b\u0438\u0436\u0435\u043d\u0438\u0435", "\u043e\u043f\u0442\u0438\u043a\u0430"}, {"\u043e\u043f\u0442\u0438\u043c\u0438\u0437\u0430\u0446\u0438\u044f", "\u043b\u0430\u0433\u0430\u0435\u0442", "\u0442\u043e\u0440\u043c\u043e\u0437\u0438\u0442", "\u0431\u0443\u0441\u0442"}, {"\u0431\u0440\u043e\u043d\u044f", "armor", "\u0430\u0440\u043c\u043e\u0440"}, {"\u0437\u0435\u043b\u044c\u044f", "\u044d\u0444\u0444\u0435\u043a\u0442\u044b", "potion", "\u043f\u043e\u0442\u0438\u043e\u043d\u044b"}, {"\u0441\u043f\u0440\u0438\u043d\u0442", "\u0431\u0435\u0433", "sprint"}, {"\u043f\u043b\u0430\u0449", "\u043f\u043b\u0430\u0449\u0438", "cape", "\u043a\u0435\u0439\u043f"}, {"\u043a\u0440\u044b\u043b\u044c\u044f", "wings"}, {"\u043f\u0438\u0442\u043e\u043c\u0435\u0446", "\u043f\u0438\u0442\u043e\u043c\u0446\u044b", "pet", "\u043f\u0435\u0442"}, {"\u044d\u043c\u043e\u0446\u0438\u0438", "emote", "\u044d\u043c\u043e\u0443\u0442", "\u0442\u0430\u043d\u0435\u0446"}, {"\u0433\u043e\u043b\u043e\u0441", "\u0432\u043e\u0439\u0441", "voice", "\u043c\u0438\u043a\u0440\u043e\u0444\u043e\u043d", "mic"}, {"\u0434\u0440\u0443\u0437\u044c\u044f", "\u0434\u0440\u0443\u0433", "friends", "\u0444\u0440\u0435\u043d\u0434\u044b"}, {"\u043c\u0435\u0442\u043a\u0438", "\u0432\u0435\u0439\u043f\u043e\u0438\u043d\u0442", "waypoint", "\u0442\u043e\u0447\u043a\u0430"}, {"\u0441\u0442\u0440\u0438\u043c", "\u0441\u0442\u0440\u0438\u043c\u0435\u0440", "streamer", "obs"}, {"\u0447\u0430\u0441\u044b", "\u0432\u0440\u0435\u043c\u044f", "clock"}, {"\u044f\u0440\u043a\u043e\u0441\u0442\u044c", "fullbright", "\u0444\u0443\u043b\u0431\u0440\u0430\u0439\u0442", "\u0433\u0430\u043c\u043c\u0430"}, {"\u0447\u0430\u0442", "chat"}, {"\u0442\u0435\u043c\u0430", "\u043e\u0444\u043e\u0440\u043c\u043b\u0435\u043d\u0438\u0435", "theme"}, {"\u0437\u0432\u0443\u043a", "\u0437\u0432\u0443\u043a\u0438", "sound", "\u0433\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c"}, {"cps", "\u043a\u043f\u0441", "\u043a\u043b\u0438\u043a\u0438"}, {"keystrokes", "\u043a\u0435\u0439\u0441\u0442\u0440\u043e\u043a\u0438"}, {"\u0442\u043e\u0442\u0435\u043c", "\u0442\u043e\u0442\u0435\u043c\u044b", "totem"}, {"\u0447\u0430\u0441\u0442\u0438\u0446\u044b", "particles", "\u043f\u0430\u0440\u0442\u0438\u043a\u043b\u044b"}, {"\u043d\u0435\u0431\u043e", "sky"}, {"\u0431\u043b\u0435\u0441\u043a", "glint", "\u0437\u0430\u0447\u0430\u0440\u043e\u0432\u0430\u043d\u0438\u044f", "\u044d\u043d\u0447\u0430\u043d\u0442"}, {"\u0441\u0432\u0435\u0447\u0435\u043d\u0438\u0435", "glow"}, {"freelook", "\u0441\u0432\u043e\u0431\u043e\u0434\u043d\u044b\u0439", "\u043f\u0435\u0440\u0441\u043f\u0435\u043a\u0442\u0438\u0432\u0430", "f5"}, {"\u043a\u043e\u043d\u0444\u0438\u0433", "\u043a\u043e\u043d\u0444\u0438\u0433\u0438", "\u043f\u0440\u043e\u0444\u0438\u043b\u044c", "\u043f\u0440\u0435\u0441\u0435\u0442", "config"}});
    private static final String[][] SETTINGS = new String[][]{{"tab_profiles", "0"}, {"tab_general", "1"}, {"tab_controls", "2"}, {"appearance", "1"}, {"theme_pixel", "1"}, {"theme_modern", "1"}, {"language", "1"}, {"game_language", "1"}, {"menu", "1"}, {"scale", "1"}, {"sounds", "1"}, {"place_hud", "1"}, {"guide", "1"}, {"all", "1"}, {"low", "1"}, {"debug", "1"}, {"font", "1"}, {"icons", "1"}, {"menu_key", "2"}};

    private MenuSearch() {
    }

    static String normalize(String text) {
        return SearchText.normalize(text);
    }

    static List<Word> words(String normalized) {
        ArrayList<Word> out = new ArrayList<Word>();
        int start = -1;
        for (int i = 0; i <= normalized.length(); ++i) {
            boolean space;
            boolean bl = space = i == normalized.length() || normalized.charAt(i) == ' ';
            if (!space && start < 0) {
                start = i;
                continue;
            }
            if (!space || start < 0) continue;
            out.add(new Word(normalized.substring(start, i), start));
            start = -1;
        }
        return out;
    }

    static String layout(String text, boolean toRussian) {
        return SearchText.layout(text, toRussian);
    }

    static String translit(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < lower.length()) {
            String[] found = null;
            for (String[] pair : TRANSLIT) {
                if (!lower.startsWith(pair[0], i)) continue;
                found = pair;
                break;
            }
            if (found == null) {
                out.append(lower.charAt(i));
                ++i;
                continue;
            }
            out.append((String)found[1]);
            i += found[0].length();
        }
        return out.toString();
    }

    private static List<Variant> variants(String query) {
        ArrayList<Variant> out = new ArrayList<Variant>();
        out.add(new Variant(query, 1.0f));
        boolean latin = false;
        boolean cyrillic = false;
        for (int i = 0; i < query.length(); ++i) {
            char c = Character.toLowerCase(query.charAt(i));
            latin |= c >= 'a' && c <= 'z';
            cyrillic |= c >= '\u0430' && c <= '\u044f' || c == '\u0451';
        }
        if (latin) {
            out.add(new Variant(MenuSearch.layout(query, true), 0.93f));
            out.add(new Variant(MenuSearch.translit(query), 0.86f));
        }
        if (cyrillic) {
            out.add(new Variant(MenuSearch.layout(query, false), 0.93f));
        }
        ArrayList<Variant> kept = new ArrayList<Variant>();
        for (Variant each : out) {
            if (each.tokens.isEmpty()) continue;
            kept.add(each);
        }
        return kept;
    }

    static int distance(String a, String b) {
        int i;
        int[][] d = new int[a.length() + 1][b.length() + 1];
        for (i = 0; i <= a.length(); ++i) {
            d[i][0] = i;
        }
        for (int j = 0; j <= b.length(); ++j) {
            d[0][j] = j;
        }
        for (i = 1; i <= a.length(); ++i) {
            for (int j = 1; j <= b.length(); ++j) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                d[i][j] = Math.min(Math.min(d[i - 1][j] + 1, d[i][j - 1] + 1), d[i - 1][j - 1] + cost);
                if (i <= 1 || j <= 1 || a.charAt(i - 1) != b.charAt(j - 2) || a.charAt(i - 2) != b.charAt(j - 1)) continue;
                d[i][j] = Math.min(d[i][j], d[i - 2][j - 2] + 1);
            }
        }
        return d[a.length()][b.length()];
    }

    private static int[] subsequence(String token, String word) {
        if (word.isEmpty() || token.charAt(0) != word.charAt(0)) {
            return null;
        }
        int[] at = new int[token.length()];
        int j = 1;
        for (int i = 1; i < token.length(); ++i) {
            while (j < word.length() && word.charAt(j) != token.charAt(i)) {
                ++j;
            }
            if (j >= word.length()) {
                return null;
            }
            at[i] = j++;
        }
        return (int[])(at[at.length - 1] < token.length() + 2 ? at : null);
    }

    private static Match match(String token, Word word) {
        int inside;
        String w = word.text;
        int at = word.at;
        if (w.equals(token)) {
            return new Match(100.0f, new int[][]{{at, at + w.length()}});
        }
        if (w.startsWith(token)) {
            return new Match(92.0f - (float)Math.min(8, w.length() - token.length()), new int[][]{{at, at + token.length()}});
        }
        if (token.length() >= 3 && (inside = w.indexOf(token)) > 0) {
            return new Match(54.0f, new int[][]{{at + inside, at + inside + token.length()}});
        }
        if (token.length() >= 4) {
            int most = token.length() >= 7 ? 2 : 1;
            int d = MenuSearch.distance(token, w.substring(0, Math.min(w.length(), token.length())));
            if (Math.abs(w.length() - token.length()) <= 1) {
                d = Math.min(d, MenuSearch.distance(token, w));
            }
            if (d <= most) {
                return new Match(46.0f - (float)d * 8.0f, new int[][]{{at, at + Math.min(w.length(), token.length())}});
            }
            int[] letters = MenuSearch.subsequence(token, w);
            if (letters != null) {
                int[][] ranges = new int[letters.length][];
                for (int i = 0; i < letters.length; ++i) {
                    ranges[i] = new int[]{at + letters[i], at + letters[i] + 1};
                }
                return new Match(30.0f, ranges);
            }
        }
        return null;
    }

    private static float score(Item item, Variant variant, boolean loose) {
        if (item.fields.isEmpty()) {
            return 0.0f;
        }
        float sum = 0.0f;
        int found = 0;
        for (String token : variant.tokens) {
            float best = 0.0f;
            for (Field field : item.fields) {
                if (token.length() < 2 && field.weight < 0.9f) continue;
                for (Word word : field.words) {
                    Match m = MenuSearch.match(token, word);
                    if (m == null) continue;
                    best = Math.max(best, m.score * field.weight);
                }
            }
            if (best <= 0.0f && !loose) {
                return 0.0f;
            }
            if (best > 0.0f) {
                ++found;
            }
            sum += best;
        }
        if (found == 0) {
            return 0.0f;
        }
        String phrase = MenuSearch.join(variant.tokens);
        float bonus = item.fields.get((int)0).text.trim().startsWith(phrase) ? 8.0f : 0.0f;
        return (sum / (float)variant.tokens.size() + bonus) * variant.weight + item.boost;
    }

    private static String join(List<String> tokens) {
        StringBuilder out = new StringBuilder();
        for (String token : tokens) {
            if (out.length() > 0) {
                out.append(' ');
            }
            out.append(token);
        }
        return out.toString();
    }

    static List<Hit> find(List<Item> items, String query, int limit) {
        List<Variant> variants = MenuSearch.variants(query == null ? "" : query);
        if (variants.isEmpty()) {
            return Collections.emptyList();
        }
        List<Hit> hits = MenuSearch.pass(items, variants, false);
        boolean several = false;
        for (Variant each : variants) {
            several |= each.tokens.size() > 1;
        }
        if (hits.isEmpty() && several) {
            hits = MenuSearch.pass(items, variants, true);
        }
        return hits.size() > limit ? new ArrayList<Hit>(hits.subList(0, limit)) : hits;
    }

    private static List<Hit> pass(List<Item> items, List<Variant> variants, boolean loose) {
        ArrayList<Hit> out = new ArrayList<Hit>();
        float least = loose ? 16.800001f : 28.0f;
        for (Item item : items) {
            float best = 0.0f;
            Variant won = null;
            for (Variant each : variants) {
                float s = MenuSearch.score(item, each, loose);
                if (!(s > best)) continue;
                best = s;
                won = each;
            }
            if (won == null || !(best >= least)) continue;
            out.add(new Hit(item, best, won.tokens));
        }
        Collections.sort(out, new Comparator<Hit>(){

            @Override
            public int compare(Hit a, Hit b) {
                int byScore = Float.compare(b.score, a.score);
                return byScore != 0 ? byScore : a.item.title.length() - b.item.title.length();
            }
        });
        return out;
    }

    static boolean[] marks(String text, List<String> tokens) {
        boolean[] out = new boolean[text == null ? 0 : text.length()];
        if (text == null || tokens == null) {
            return out;
        }
        for (Word word : MenuSearch.words(MenuSearch.normalize(text))) {
            for (String token : tokens) {
                Match m = MenuSearch.match(token, word);
                if (m == null || m.score < 30.0f) continue;
                for (int[] range : m.ranges) {
                    for (int i = range[0]; i < range[1] && i < out.length; ++i) {
                        out[i] = true;
                    }
                }
            }
        }
        return out;
    }

    static String synonyms(String text) {
        List<Word> found = MenuSearch.words(MenuSearch.normalize(text));
        StringBuilder out = new StringBuilder();
        for (String[] group : SYNONYMS) {
            boolean hit = false;
            for (String member : group) {
                for (Word word : found) {
                    if (!word.text.equals(member) && (member.length() < 4 || !word.text.startsWith(member))) continue;
                    hit = true;
                }
            }
            if (!hit) continue;
            for (String member : group) {
                out.append(member).append(' ');
            }
        }
        return out.toString();
    }

    private static String[][] normalized(String[][] groups) {
        String[][] out = new String[groups.length][];
        for (int i = 0; i < groups.length; ++i) {
            out[i] = new String[groups[i].length];
            for (int j = 0; j < groups[i].length; ++j) {
                out[i][j] = MenuSearch.normalize(groups[i][j]).trim();
            }
        }
        return out;
    }

    static List<Item> index(Hud hud, List<HudMenu.Tab> tabs) {
        Map<String, String> ru = Lang.table("ru_ru");
        Map<String, String> en = Lang.table("en_us");
        ArrayList<Item> out = new ArrayList<Item>();
        for (HudMenu.Tab tab : tabs) {
            String key = "menu.tab." + tab.name().toLowerCase(Locale.ROOT);
            String string = ru.get(key);
            String enTitle = en.get(key);
            out.add(new Item("tab:" + tab.name(), tab.title(), null, tab, null, null, -1, 20.0f).field(string, 1.0f).field(enTitle, 0.9f).field(MenuSearch.synonyms(string + " " + enTitle), 0.7f));
        }
        for (HudModule module : hud.registry().modules()) {
            HudMenu.Tab tab = MenuSearch.tabOf(HudGroup.of(module), tabs);
            if (tab == null || !hud.listed(module)) continue;
            String string = module.id();
            String enName = en.get(ModuleText.nameKey(string));
            String shownName = ModuleText.name(module);
            out.add(new Item("mod:" + string, shownName, null, tab, string, null, -1, 16.0f).field(module.name(), 1.0f).field(enName, 0.9f).field(MenuSearch.synonyms(module.name() + " " + enName), 0.75f).field(string.replace('_', ' '), 0.6f).field(module.description(), 0.4f).field(en.get(ModuleText.descriptionKey(string)), 0.35f));
            for (HudOption option : module.allOptions()) {
                if (option.label == null || option.label.trim().isEmpty() || !option.visible()) continue;
                String enOption = en.get(ModuleText.optionKey(string, option.id));
                if (enOption == null) {
                    enOption = en.get(ModuleText.styleKey(option.id));
                }
                String shownOption = ModuleText.option(module, option);
                out.add(new Item("opt:" + string + ":" + option.id, shownOption, shownName, tab, string, option, -1, 4.0f).field(option.label, 1.0f).field(enOption, 0.9f).field(MenuSearch.synonyms(option.label + " " + enOption), 0.7f).field(module.name(), 0.45f).field(enName, 0.4f));
                if (!(option instanceof HudOption.Choice)) continue;
                HudOption.Choice choice = (HudOption.Choice)option;
                for (int i = 0; i < choice.values.size(); ++i) {
                    String label = choice.labels.get(i);
                    out.add(new Item("val:" + string + ":" + option.id + ":" + choice.values.get(i), ModuleText.choice(module, choice, i), shownName + " \u203a " + shownOption, tab, string, option, -1, 0.0f).field(label, 1.0f).field(en.get(ModuleText.choiceKey(string, option.id, choice.values.get(i))), 0.9f).field(MenuSearch.synonyms(label), 0.7f).field(option.label, 0.5f).field(module.name(), 0.4f));
                }
            }
        }
        if (tabs.contains((Object)HudMenu.Tab.SETTINGS)) {
            for (String[] iterator : SETTINGS) {
                String key = "menu.settings." + iterator[0];
                String ruText = ru.get(key);
                if (ruText == null) continue;
                String enText = en.get(key);
                out.add(new Item("set:" + iterator[0], Lang.tr(key), null, HudMenu.Tab.SETTINGS, null, null, Integer.parseInt(iterator[1]), 6.0f).field(ruText, 1.0f).field(enText, 0.9f).field(MenuSearch.synonyms(ruText + " " + enText), 0.7f));
            }
        }
        return out;
    }

    static HudMenu.Tab tabOf(HudGroup group, List<HudMenu.Tab> tabs) {
        for (HudMenu.Tab tab : tabs) {
            if (tab.group == null || tab.group != group) continue;
            return tab;
        }
        return null;
    }

    static final class Word {
        final String text;
        final int at;

        Word(String text, int at) {
            this.text = text;
            this.at = at;
        }
    }

    private static final class Variant {
        final List<String> tokens;
        final float weight;

        Variant(String text, float weight) {
            ArrayList<String> out = new ArrayList<String>();
            for (Word word : MenuSearch.words(MenuSearch.normalize(text))) {
                out.add(word.text);
            }
            this.tokens = out;
            this.weight = weight;
        }
    }

    private static final class Match {
        final float score;
        final int[][] ranges;

        Match(float score, int[][] ranges) {
            this.score = score;
            this.ranges = ranges;
        }
    }

    static final class Item {
        final String key;
        final String title;
        final String crumb;
        final HudMenu.Tab tab;
        final String moduleId;
        final HudOption option;
        final int settings;
        final float boost;
        final List<Field> fields = new ArrayList<Field>();

        Item(String key, String title, String crumb, HudMenu.Tab tab, String moduleId, HudOption option, int settings, float boost) {
            this.key = key;
            this.title = title == null ? "" : title;
            this.crumb = crumb;
            this.tab = tab;
            this.moduleId = moduleId;
            this.option = option;
            this.settings = settings;
            this.boost = boost;
        }

        Item field(String text, float weight) {
            if (text != null && !text.trim().isEmpty()) {
                this.fields.add(new Field(text, weight));
            }
            return this;
        }
    }

    static final class Field {
        final String text;
        final List<Word> words;
        final float weight;

        Field(String text, float weight) {
            this.text = MenuSearch.normalize(text);
            this.words = MenuSearch.words(this.text);
            this.weight = weight;
        }
    }

    static final class Hit {
        final Item item;
        final float score;
        final List<String> tokens;

        Hit(Item item, float score, List<String> tokens) {
            this.item = item;
            this.score = score;
            this.tokens = tokens;
        }
    }
}

