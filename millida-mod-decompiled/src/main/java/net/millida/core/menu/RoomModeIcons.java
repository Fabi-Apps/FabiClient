/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.regex.Pattern;

public final class RoomModeIcons {
    private static final String[][] RULES = new String[][]{{"bed ?wars|\u0431\u0435\u0434 ?\u0432\u0430\u0440\u0441|\u043a\u0440\u043e\u0432\u0430\u0442", "bedwars"}, {"sky ?wars|\u0441\u043a\u0430\u0439 ?\u0432\u0430\u0440\u0441", "skywars"}, {"one ?block|\u0432\u0430\u043d ?\u0431\u043b\u043e\u043a|\u0432\u0430\u043d\u0431\u043b\u043e\u043a", "oneblock"}, {"sky ?block|\u0441\u043a\u0430\u0439 ?\u0431\u043b\u043e\u043a", "skyblock"}, {"murder|\u043c\u0430\u0440\u0434\u0435\u0440|\u043c\u0451\u0440\u0442\u0432|\u0443\u0431\u0438\u0439\u0446", "murder"}, {"hide|seek|\u043f\u0440\u044f\u0442\u043e\u043a|\u043f\u0440\u044f\u0442\u043a\u0438", "hide_seek"}, {"lucky|\u043b\u0430\u043a\u0438|\u0443\u0434\u0430\u0447", "lucky"}, {"parkour|\u043f\u0430\u0440\u043a\u0443\u0440", "parkour"}, {"duel|\u0434\u0443\u044d\u043b|pvp|\u043f\u0432\u043f|kit ?pvp", "duels"}, {"horror|\u0445\u043e\u0440\u0440\u043e\u0440|\u0443\u0436\u0430\u0441|\u0441\u0442\u0440\u0430\u0448|fnaf", "horror"}, {"zombi|\u0437\u043e\u043c\u0431\u0438", "zombies"}, {"escape|\u043a\u0432\u0435\u0441\u0442|\u043f\u043e\u0431\u0435\u0433", "escape"}, {"puzzle|\u0433\u043e\u043b\u043e\u0432\u043e\u043b\u043e\u043c", "puzzle"}, {"tower|\u043e\u0431\u043e\u0440\u043e\u043d|\u0431\u0430\u0448\u043d", "tower"}, {"race|racing|\u0433\u043e\u043d\u043a", "racing"}, {"boss|\u0431\u043e\u0441\u0441|\u0440\u0435\u0439\u0434|dragon|\u0434\u0440\u0430\u043a\u043e\u043d", "boss"}, {"anarch|\u0430\u043d\u0430\u0440\u0445|tnt", "anarchy"}, {"prison|\u0442\u044e\u0440\u044c\u043c|\u043f\u0440\u0438\u0437\u043e\u043d", "prison"}, {"build ?battle|\u0431\u0438\u0442\u0432\u0430 \u0441\u0442\u0440\u043e\u0438\u0442|creative|\u0442\u0432\u043e\u0440\u0447", "build_battle"}, {"hunger|\u0433\u043e\u043b\u043e\u0434\u043d", "hunger_games"}, {"spleef|\u0441\u043f\u043b\u0438\u0444", "spleef"}, {"tnt ?run|\u0442\u043d\u0442 ?\u0440\u0430\u043d", "tntrun"}, {"lifesteal|\u043b\u0430\u0439\u0444\u0441\u0442\u0438\u043b", "lifesteal"}, {"faction|\u0444\u0440\u0430\u043a\u0446\u0438", "factions"}, {"towny|\u0442\u0430\u0443\u043d", "towny"}, {"cobblemon|\u043f\u043e\u043a\u0435\u043c\u043e\u043d|\u043a\u043e\u0431\u0431\u043b\u0435\u043c\u043e\u043d", "cobblemon"}, {"hardcore|\u0445\u0430\u0440\u0434\u043a\u043e\u0440", "hardcore"}, {"manhunt|\u043e\u0445\u043e\u0442\u043d\u0438\u043a", "manhunt"}, {"bingo|\u0431\u0438\u043d\u0433\u043e", "bingo"}, {"uhc", "uhc"}, {"archery|shoot|\u0441\u0442\u0440\u0435\u043b\u044c\u0431|\u043b\u0443\u043a", "shooter"}, {"story|\u0441\u044e\u0436\u0435\u0442|\u0438\u0441\u0442\u043e\u0440\u0438", "story"}, {"adventure|\u043f\u0440\u0438\u043a\u043b\u044e\u0447|\u043f\u0440\u043e\u0445\u043e\u0436\u0434", "adventure"}, {"map|\u043a\u0430\u0440\u0442", "maps"}, {"\u043c\u043e\u044f \u0441\u0431\u043e\u0440\u043a\u0430|\u0441\u0432\u043e\u044f \u0441\u0431\u043e\u0440\u043a\u0430|my pack|my build", "pack"}, {"modpack|\u043c\u043e\u0434|\u0441\u0431\u043e\u0440\u043a|techno|\u0442\u0435\u0445\u043d\u043e|magic|\u043c\u0430\u0433\u0438\u044f|rlcraft", "modpack"}, {"rp\\b|roleplay|\u0440\u043f\\b|\u0440\u043e\u043b\u0435\u0432", "rp"}, {"mini ?games|\u043c\u0438\u043d\u0438|\u0438\u0433\u0440\u044b", "minigames"}, {"survival|\u0432\u044b\u0436\u0438\u0432|vanilla|\u0432\u0430\u043d\u0438\u043b", "survival"}, {"trade|\u0442\u043e\u0440\u0433|economy|\u044d\u043a\u043e\u043d\u043e\u043c\u0438", "emerald"}};
    private static final Pattern[] PATTERNS = new Pattern[RULES.length];

    private RoomModeIcons() {
    }

    public static String code(String title, String kind) {
        String t = title == null ? "" : title;
        for (int i = 0; i < RULES.length; ++i) {
            if (!PATTERNS[i].matcher(t).find()) continue;
            return RULES[i][1];
        }
        if ("maps".equals(kind)) {
            return "maps";
        }
        if ("mini".equals(kind)) {
            return "minigames";
        }
        if ("pack".equals(kind)) {
            return "pack";
        }
        return "survival";
    }

    public static String resource(String title, String kind) {
        return "/assets/millida/menu/modes/" + RoomModeIcons.code(title, kind) + ".png";
    }

    static {
        for (int i = 0; i < RULES.length; ++i) {
            RoomModeIcons.PATTERNS[i] = Pattern.compile(RULES[i][0], 66);
        }
    }
}

