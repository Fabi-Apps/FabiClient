/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.combat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ServerEvents {
    private static volatile List<Event> events = Collections.emptyList();

    private ServerEvents() {
    }

    public static List<Event> list() {
        return events;
    }

    public static void replace(List<Event> next) {
        events = next == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<Event>(next));
    }

    public static void clear() {
        events = Collections.emptyList();
    }

    public static final class Event {
        public final String id;
        public final String name;
        public final String place;
        public final String icon;
        public final long startsAt;
        public final String joinCommand;

        public Event(String id, String name, String place, String icon, long startsAt, String joinCommand) {
            this.id = id == null ? "" : id;
            this.name = name == null ? "" : name;
            this.place = place == null ? "" : place;
            this.icon = icon == null ? "" : icon;
            this.startsAt = startsAt;
            this.joinCommand = joinCommand == null ? "" : joinCommand;
        }

        public boolean joinable() {
            return !this.joinCommand.isEmpty();
        }
    }
}

