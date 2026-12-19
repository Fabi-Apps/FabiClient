package net.millida.core.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.millida.core.menu.ServerRow;

final class TopServers {
    private static final String[][] CRACKED = new String[][]{
        {"UniversoCraft", "mc.universocraft.com"},
        {"Librecraft", "mc.librecraft.com"},
        {"PikaNetwork", "msc.pika.host"},
        {"JartexNetwork", "play.jartexnetwork.com"},
        {"ExtremeCraft", "sl.extremecraft.net"},
        {"Twenture", "sl.twenture.net"}
    };

    private static final String[][] PREMIUM = new String[][]{
        {"Hypixel", "mc.hypixel.net"},
        {"Wynncraft", "play.wynncraft.com"},
        {"CubeCraft", "play.cubecraft.net"},
        {"ManaCube", "play.manacube.com"},
        {"Complex Gaming", "hub.mc-complex.com"},
        {"DonutSMP", "donutsmp.net"},
        {"Hoplite", "hoplite.gg"}
    };

    private static final Comparator<ServerRow> BY_ONLINE = new Comparator<ServerRow>(){

        @Override
        public int compare(ServerRow a, ServerRow b) {
            int ao = a.checked && !a.failed && a.online >= 0 ? a.online : -1;
            int bo = b.checked && !b.failed && b.online >= 0 ? b.online : -1;
            if (ao != bo) {
                return Integer.compare(bo, ao);
            }
            return 0;
        }
    };

    private TopServers() {
    }

    static List<ServerRow> cracked() {
        return TopServers.build(CRACKED, ServerRow.Source.TOP_CRACKED);
    }

    static List<ServerRow> premium() {
        return TopServers.build(PREMIUM, ServerRow.Source.TOP_PREMIUM);
    }

    private static List<ServerRow> build(String[][] defs, ServerRow.Source source) {
        ArrayList<ServerRow> rows = new ArrayList<ServerRow>(defs.length);
        for (int i = 0; i < defs.length; ++i) {
            rows.add(new ServerRow(source, defs[i][0], defs[i][1], -1));
        }
        return rows;
    }

    static List<ServerRow> sorted(List<ServerRow> rows) {
        ArrayList<ServerRow> out = new ArrayList<ServerRow>(rows);
        Collections.sort(out, BY_ONLINE);
        return out;
    }
}
