/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.wardrobe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSlot;

public final class WardrobeSections {
    public static final Section LOOKS = new Section("looks", "\u041e\u0431\u0440\u0430\u0437\u044b", "ws-looks", Kind.LOOKS, new Chip[0]);
    public static final Section SKINS = new Section("skin", "\u0421\u043a\u0438\u043d\u044b", "ws-skin", Kind.SKINS, new Chip[0]);
    public static final Section CAPES = new Section("cape", "\u041f\u043b\u0430\u0449\u0438", "ws-cape", Kind.CAPES, new Chip("CAPE", "\u041f\u043b\u0430\u0449\u0438", CosmeticSlot.CAPE));
    private static final List<Section> COSMETIC = Collections.unmodifiableList(Arrays.asList(new Section("head", "\u0413\u043e\u043b\u043e\u0432\u0430", "ws-head", Kind.COSMETICS, new Chip("HAT", "\u0428\u043b\u044f\u043f\u044b", CosmeticSlot.HAT), new Chip("HEAD", "\u041f\u0440\u0438\u0447\u0451\u0441\u043a\u0438", CosmeticSlot.HEAD), new Chip("FACE", "\u041b\u0438\u0446\u043e", CosmeticSlot.FACE), new Chip("EARS", "\u0423\u0448\u0438 \u0438 \u0440\u043e\u0433\u0430", CosmeticSlot.EARS)), new Section("body", "\u0422\u0435\u043b\u043e", "ws-body", Kind.COSMETICS, new Chip("FULL_BODY", "\u041a\u043e\u0441\u0442\u044e\u043c\u044b", CosmeticSlot.FULL_BODY), new Chip("TOP", "\u0412\u0435\u0440\u0445", CosmeticSlot.TOP, CosmeticSlot.ACCESSORY), new Chip("PANTS", "\u041d\u0438\u0437", CosmeticSlot.PANTS, CosmeticSlot.SKIRT, CosmeticSlot.WAIST), new Chip("SHOES", "\u041e\u0431\u0443\u0432\u044c", CosmeticSlot.SHOES, CosmeticSlot.FEET), new Chip("ARMS", "\u0420\u0443\u043a\u0438", CosmeticSlot.ARMS, CosmeticSlot.HAND, CosmeticSlot.SHOULDERS, CosmeticSlot.SHOULDER)), new Section("back", "\u0421\u043f\u0438\u043d\u0430", "ws-back", Kind.COSMETICS, new Chip("WINGS", "\u041a\u0440\u044b\u043b\u044c\u044f", CosmeticSlot.WINGS), new Chip("BACK", "\u0417\u0430 \u0441\u043f\u0438\u043d\u043e\u0439", CosmeticSlot.BACK)), new Section("pet", "\u041f\u0438\u0442\u043e\u043c\u0446\u044b", "ws-pet", Kind.COSMETICS, new Chip("PET", "\u041f\u0438\u0442\u043e\u043c\u0446\u044b", CosmeticSlot.PET)), new Section("emote", "\u042d\u043c\u043e\u0446\u0438\u0438", "ws-emote", Kind.COSMETICS, new Chip("EMOTE", "\u042d\u043c\u043e\u0446\u0438\u0438", CosmeticSlot.EMOTE), new Chip("EFFECT", "\u0410\u0443\u0440\u044b", CosmeticSlot.EFFECT, CosmeticSlot.AURA, CosmeticSlot.ICON), new Chip("SPRAY", "\u0421\u043f\u0440\u0435\u0438", CosmeticSlot.SPRAY))));

    private WardrobeSections() {
    }

    public static List<Section> tabs(Collection<CosmeticItem> catalog) {
        ArrayList<Section> out = new ArrayList<Section>();
        out.add(LOOKS);
        out.add(SKINS);
        out.add(CAPES);
        if (catalog == null || catalog.isEmpty()) {
            out.addAll(COSMETIC);
            return out;
        }
        EnumSet<CosmeticSlot> present = EnumSet.noneOf(CosmeticSlot.class);
        for (CosmeticItem item : catalog) {
            present.add(item.slot());
        }
        for (Section section : COSMETIC) {
            ArrayList<Chip> kept = new ArrayList<Chip>();
            block2: for (Chip chip : section.chips) {
                for (CosmeticSlot slot : chip.slots) {
                    if (!present.contains((Object)slot)) continue;
                    kept.add(chip);
                    continue block2;
                }
            }
            if (kept.isEmpty()) continue;
            out.add(new Section(section.key, section.name, section.icon, section.kind, kept.toArray(new Chip[0])));
        }
        return out;
    }

    public static Section byKey(List<Section> tabs, String key) {
        for (Section section : tabs) {
            if (!section.key.equals(key)) continue;
            return section;
        }
        return null;
    }

    public static Section sectionOf(List<Section> tabs, CosmeticSlot slot) {
        if (slot == CosmeticSlot.CAPE) {
            return CAPES;
        }
        for (Section section : tabs) {
            if (section.kind != Kind.COSMETICS || !section.slots().contains((Object)slot)) continue;
            return section;
        }
        return null;
    }

    public static Chip chipOf(Section section, CosmeticSlot slot) {
        if (section == null) {
            return null;
        }
        for (Chip chip : section.chips) {
            if (!chip.slots.contains((Object)slot)) continue;
            return chip;
        }
        return null;
    }

    public static int count(Collection<CosmeticItem> catalog, Chip chip, boolean mineOnly, Owned owned) {
        return WardrobeSections.shelf(catalog, chip, "", mineOnly, owned).size();
    }

    public static List<CosmeticItem> shelf(Collection<CosmeticItem> catalog, Chip chip, String query, boolean mineOnly, Owned owned) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        ArrayList<CosmeticItem> out = new ArrayList<CosmeticItem>();
        for (CosmeticItem item : catalog) {
            boolean bl = needle.isEmpty() ? chip != null && chip.holds(item) : item.name() != null && item.name().toLowerCase(Locale.ROOT).contains(needle);
            boolean matches = bl;
            if (!matches || mineOnly && (owned == null || !owned.owned(item))) continue;
            out.add(item);
        }
        return out;
    }

    public static final class Section {
        private final String key;
        private final String name;
        private final String icon;
        private final Kind kind;
        private final List<Chip> chips;

        Section(String key, String name, String icon, Kind kind, Chip ... chips) {
            this.key = key;
            this.name = name;
            this.icon = icon;
            this.kind = kind;
            this.chips = Collections.unmodifiableList(Arrays.asList(chips));
        }

        public String key() {
            return this.key;
        }

        public String name() {
            return this.name;
        }

        public String icon() {
            return this.icon;
        }

        public Kind kind() {
            return this.kind;
        }

        public List<Chip> chips() {
            return this.chips;
        }

        public Chip chip(String chipKey) {
            for (Chip chip : this.chips) {
                if (!chip.key.equals(chipKey)) continue;
                return chip;
            }
            return this.chips.isEmpty() ? null : this.chips.get(0);
        }

        public Set<CosmeticSlot> slots() {
            EnumSet<CosmeticSlot> out = EnumSet.noneOf(CosmeticSlot.class);
            for (Chip chip : this.chips) {
                out.addAll(chip.slots);
            }
            return out;
        }
    }

    public static final class Chip {
        private final String key;
        private final String name;
        private final Set<CosmeticSlot> slots;

        Chip(String key, String name, CosmeticSlot ... slots) {
            this.key = key;
            this.name = name;
            this.slots = Collections.unmodifiableSet(EnumSet.copyOf(Arrays.asList(slots)));
        }

        public String key() {
            return this.key;
        }

        public String name() {
            return this.name;
        }

        public Set<CosmeticSlot> slots() {
            return this.slots;
        }

        public boolean holds(CosmeticItem item) {
            return item != null && this.slots.contains((Object)item.slot());
        }
    }

    public static enum Kind {
        LOOKS,
        SKINS,
        CAPES,
        COSMETICS;

    }

    public static interface Owned {
        public boolean owned(CosmeticItem var1);
    }
}

