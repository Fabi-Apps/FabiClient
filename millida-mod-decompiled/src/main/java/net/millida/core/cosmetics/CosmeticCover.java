/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.millida.core.cosmetics.ArmorPart;
import net.millida.core.cosmetics.CosmeticCatalog;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.EquippedCosmetic;

public final class CosmeticCover {
    private CosmeticCover() {
    }

    public static Set<String> hiddenBones(CosmeticCatalog catalog, CosmeticSet worn, String itemId) {
        if (catalog == null || worn == null || itemId == null) {
            return Collections.emptySet();
        }
        LinkedHashSet<String> bones = new LinkedHashSet<String>();
        for (EquippedCosmetic other : worn.activeAt(System.currentTimeMillis())) {
            CosmeticItem item;
            if (other.itemId().equals(itemId) || (item = catalog.byId(other.itemId())) == null) continue;
            bones.addAll(item.hiddenBonesOf(itemId));
        }
        return bones.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(bones);
    }

    public static List<String> maskUrls(CosmeticCatalog catalog, CosmeticSet worn, boolean slim) {
        return CosmeticCover.maskUrls(catalog, worn, slim, null);
    }

    public static List<String> maskUrls(CosmeticCatalog catalog, CosmeticSet worn, boolean slim, String playingEmote) {
        return CosmeticCover.maskUrls(catalog, worn, slim, playingEmote, Drawn.ALWAYS);
    }

    public static List<String> maskUrls(CosmeticCatalog catalog, CosmeticSet worn, boolean slim, String playingEmote, Drawn drawn) {
        String url;
        CosmeticItem emote;
        if (catalog == null) {
            return Collections.emptyList();
        }
        ArrayList<String> urls = new ArrayList<String>();
        CosmeticItem cosmeticItem = emote = playingEmote == null ? null : catalog.byId(playingEmote);
        if (emote != null && drawn.ready(emote, CosmeticCover.variantOf(worn, emote.id())) && (url = emote.maskUrl(slim, emote.side())) != null) {
            urls.add(url);
        }
        if (worn == null) {
            Collections.sort(urls);
            return Collections.unmodifiableList(urls);
        }
        for (EquippedCosmetic entry : worn.activeAt(System.currentTimeMillis())) {
            String url2;
            CosmeticItem item = catalog.byId(entry.itemId());
            if (item == null || item.slot() == CosmeticSlot.EMOTE || !drawn.ready(item, entry.variant()) || (url2 = item.maskUrl(slim, entry.side() == null ? item.side() : entry.side())) == null || urls.contains(url2)) continue;
            urls.add(url2);
        }
        Collections.sort(urls);
        return Collections.unmodifiableList(urls);
    }

    public static String variantOf(CosmeticSet worn, String itemId) {
        if (worn == null || itemId == null) {
            return null;
        }
        for (EquippedCosmetic entry : worn.activeAt(System.currentTimeMillis())) {
            if (!itemId.equals(entry.itemId())) continue;
            return entry.variant();
        }
        return null;
    }

    public static Set<ArmorPart> hiddenArmor(CosmeticCatalog catalog, CosmeticSet worn) {
        if (catalog == null || worn == null) {
            return Collections.emptySet();
        }
        EnumSet<ArmorPart> parts = EnumSet.noneOf(ArmorPart.class);
        List<EquippedCosmetic> active = worn.activeAt(System.currentTimeMillis());
        for (EquippedCosmetic entry : active) {
            CosmeticItem item = catalog.byId(entry.itemId());
            if (item == null) continue;
            parts.addAll(item.hidesArmor());
        }
        return parts.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(parts);
    }

    public static interface Drawn {
        public static final Drawn ALWAYS = new Drawn(){

            @Override
            public boolean ready(CosmeticItem item, String variant) {
                return true;
            }
        };

        public boolean ready(CosmeticItem var1, String var2);
    }
}

