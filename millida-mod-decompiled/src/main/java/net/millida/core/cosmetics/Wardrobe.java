/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.millida.core.MillidaCore;
import net.millida.core.cosmetics.CosmeticAccess;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.EffectLoadout;
import net.millida.core.cosmetics.EquippedCosmetic;
import net.millida.core.cosmetics.PlusStatus;
import net.millida.core.json.Json;
import net.millida.core.wardrobe.OutfitSwitch;
import net.millida.core.wardrobe.Outfits;

public final class Wardrobe {
    private final MillidaCore core;
    private final Map<CosmeticSlot, EquippedCosmetic> worn = new EnumMap<CosmeticSlot, EquippedCosmetic>(CosmeticSlot.class);
    private final List<Listener> listeners = new ArrayList<Listener>();
    static final long SAVE_GRACE_MILLIS = 8000L;
    static final long FITTING_HOLD_MILLIS = 60000L;
    static final long WORN_REFRESH_MILLIS = 10000L;
    static final long WORN_HOLD_MILLIS = 30000L;
    private EmotePlayer emotePlayer;
    private Trouble trouble;
    private volatile UUID owner;
    private volatile String ownerName;
    private volatile boolean loaded;
    private volatile long editedAt;
    private volatile long wornFetchedAt;
    private volatile String wornFetchedKey;
    private volatile boolean wornFetching;
    private final Map<CosmeticSlot, CosmeticItem> fitting = new LinkedHashMap<CosmeticSlot, CosmeticItem>();
    private final Map<String, String> fittingVariants = new HashMap<String, String>();
    private long fittingShownAt;

    public Wardrobe(MillidaCore core) {
        this.core = core;
        OutfitSwitch.install(this, core);
        EffectLoadout.install(core);
    }

    public void bind(UUID player) {
        this.bind(player, null);
    }

    public void bind(UUID player, String nick) {
        if (player == null) {
            return;
        }
        this.core.refreshEntitlements();
        String trimmedNick = nick == null ? null : nick.trim();
        if (trimmedNick != null && trimmedNick.isEmpty()) {
            trimmedNick = null;
        }
        boolean playerChanged = !player.equals(this.owner);
        boolean nickChanged = trimmedNick != null && !trimmedNick.equals(this.ownerName);
        if (playerChanged) {
            this.owner = player;
            this.ownerName = trimmedNick;
            this.loaded = false;
            this.editedAt = 0L;
            this.wornFetchedAt = 0L;
            this.wornFetchedKey = null;
        } else if (nickChanged) {
            this.ownerName = trimmedNick;
            this.wornFetchedAt = 0L;
            this.wornFetchedKey = null;
        }
        this.sync();
        this.refreshWornFromStore(playerChanged || nickChanged);
    }

    public boolean sync() {
        UUID currentOwner = this.owner;
        if (currentOwner == null) {
            return false;
        }
        this.refreshWornFromStore(false);
        if (!this.fitting.isEmpty() || System.currentTimeMillis() - this.editedAt < SAVE_GRACE_MILLIS) {
            return this.loaded;
        }
        CosmeticSet set = this.core.cosmetics().peek(currentOwner);
        if (set == null && !this.core.cosmetics().known(currentOwner)) {
            return false;
        }
        synchronized (this) {
            this.applySetLocked(set);
        }
        this.notifyListeners();
        return true;
    }

    private void applySetLocked(CosmeticSet set) {
        this.worn.clear();
        if (set != null) {
            long now = System.currentTimeMillis();
            for (EquippedCosmetic item : set.activeAt(now)) {
                if (item.slot().isEffect()) continue;
                this.worn.put(item.slot(), item);
            }
        }
        this.loaded = true;
    }

    private void refreshWornFromStore(boolean force) {
        final UUID currentOwner = this.owner;
        final String key = this.wornKey();
        if (currentOwner == null || key == null || key.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (!this.fitting.isEmpty() || now - this.editedAt < SAVE_GRACE_MILLIS) {
            return;
        }
        if (this.wornFetching) {
            return;
        }
        if (!force && key.equals(this.wornFetchedKey) && now - this.wornFetchedAt < WORN_REFRESH_MILLIS) {
            return;
        }
        this.wornFetching = true;
        this.wornFetchedAt = now;
        this.wornFetchedKey = key;
        this.core.submit(new Runnable(){

            @Override
            public void run() {
                try {
                    CosmeticSet fresh = Wardrobe.this.core.fetchWornByKey(key);
                    if (fresh == null) {
                        return;
                    }
                    boolean updated = false;
                    synchronized (Wardrobe.this) {
                        if (!currentOwner.equals(Wardrobe.this.owner) || !key.equals(Wardrobe.this.wornKey())) {
                            return;
                        }
                        if (!Wardrobe.this.fitting.isEmpty() || System.currentTimeMillis() - Wardrobe.this.editedAt < SAVE_GRACE_MILLIS) {
                            return;
                        }
                        CosmeticSet before = Wardrobe.this.core.cosmetics().peek(currentOwner);
                        CosmeticSet merged = before == null
                                ? fresh
                                : new CosmeticSet(fresh.activeAt(System.currentTimeMillis()), before.badge(), before.mark(), before.flair());
                        Wardrobe.this.core.cosmetics().hold(currentOwner, WORN_HOLD_MILLIS);
                        Wardrobe.this.core.cosmetics().accept(currentOwner, merged);
                        Wardrobe.this.applySetLocked(merged);
                        updated = true;
                    }
                    if (updated) {
                        Wardrobe.this.notifyListeners();
                    }
                }
                finally {
                    Wardrobe.this.wornFetching = false;
                }
            }
        });
    }

    public boolean loaded() {
        return this.loaded;
    }

    private boolean ready() {
        return this.loaded || this.sync();
    }

    public UUID owner() {
        return this.owner;
    }

    public String emoteToAdopt() {
        String code;
        EquippedCosmetic emote = this.worn.get((Object)CosmeticSlot.EMOTE);
        String string = code = emote == null ? null : emote.itemId();
        if (code == null || code.equals(this.core.settings().adoptedEmote())) {
            return null;
        }
        CosmeticItem item = this.core.catalog().byId(code);
        if (item == null || this.locked(item)) {
            return null;
        }
        this.core.settings().adoptedEmote(code);
        return code;
    }

    public void emotePlayer(EmotePlayer player) {
        this.emotePlayer = player;
    }

    public void onTrouble(Trouble listener) {
        this.trouble = listener;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void onChange(Listener listener) {
        List<Listener> list = this.listeners;
        synchronized (list) {
            this.listeners.add(listener);
        }
    }

    public List<CosmeticSlot> slots() {
        ArrayList<CosmeticSlot> out = new ArrayList<CosmeticSlot>();
        for (CosmeticSlot slot : CosmeticSlot.values()) {
            if (this.core.catalog().inSlot(slot).isEmpty()) continue;
            out.add(slot);
        }
        return out;
    }

    public List<CosmeticItem> itemsIn(CosmeticSlot slot) {
        return this.core.catalog().inSlot(slot);
    }

    public EquippedCosmetic wornIn(CosmeticSlot slot) {
        return this.worn.get((Object)slot);
    }

    public boolean isWorn(CosmeticItem item) {
        EquippedCosmetic current = this.worn.get((Object)item.slot());
        return current != null && current.itemId().equals(item.id());
    }

    public int price(CosmeticItem item) {
        return this.core.catalog().price(item);
    }

    public int rubies() {
        return this.core.catalog().rubies();
    }

    public void buy(CosmeticItem item) {
        if (item == null || this.owner == null || !this.locked(item) || this.price(item) <= 0) {
            return;
        }
        this.core.buy(item, new Runnable(){

            @Override
            public void run() {
                Wardrobe.this.notifyListeners();
            }
        });
    }

    public PlusStatus plus() {
        return this.core.plus();
    }

    public boolean locked(CosmeticItem item) {
        return item != null && !this.core.catalog().available(item);
    }

    public boolean lockedVariant(CosmeticItem item, String variant) {
        return item != null && !this.core.catalog().availableVariant(item, variant);
    }

    public int fittingPrice(CosmeticItem item) {
        return this.core.catalog().price(item, this.fittingVariantOf(item));
    }

    public String channel(CosmeticItem item) {
        return this.core.catalog().channel(item);
    }

    public void toggle(CosmeticItem item) {
        if (item == null || this.owner == null || this.locked(item) || !this.ready()) {
            return;
        }
        if (item.slot() == CosmeticSlot.EMOTE) {
            this.worn.put(item.slot(), Wardrobe.wearing(item, this.core.catalog().firstOwnedVariant(item)));
            this.apply();
            if (this.emotePlayer != null) {
                this.emotePlayer.play(item);
            }
            return;
        }
        if (this.isWorn(item)) {
            this.worn.remove((Object)item.slot());
        } else {
            this.worn.put(item.slot(), Wardrobe.wearing(item, this.core.catalog().firstOwnedVariant(item)));
            this.fitting.remove((Object)item.slot());
        }
        this.apply();
    }

    public List<EquippedCosmetic> wornItems() {
        return new ArrayList<EquippedCosmetic>(this.worn.values());
    }

    public boolean takeOff(Set<CosmeticSlot> slots) {
        if (this.owner == null || !this.ready()) {
            return false;
        }
        boolean fitted = false;
        for (CosmeticSlot slot : slots) {
            fitted |= this.fitting.remove((Object)slot) != null;
        }
        boolean changed = false;
        for (CosmeticSlot slot : slots) {
            changed |= this.worn.remove((Object)slot) != null;
        }
        if (changed) {
            this.apply();
        } else if (fitted) {
            this.showFitting();
        }
        return changed || fitted;
    }

    public boolean wearsAny(Set<CosmeticSlot> slots) {
        for (CosmeticSlot slot : slots) {
            if (!this.worn.containsKey((Object)slot) && !this.fitting.containsKey((Object)slot)) continue;
            return true;
        }
        return false;
    }

    public int wearOnly(List<Outfits.Piece> pieces) {
        if (this.owner == null || !this.ready()) {
            return -1;
        }
        this.worn.clear();
        int skipped = 0;
        for (Outfits.Piece piece : pieces) {
            CosmeticItem item = this.core.catalog().byId(piece.id);
            if (item == null || this.lockedVariant(item, piece.variant)) {
                ++skipped;
                continue;
            }
            this.worn.put(item.slot(), Wardrobe.wearing(item, piece.variant));
        }
        this.fitting.clear();
        this.apply();
        return skipped;
    }

    public void wearVariant(CosmeticItem item, String variant) {
        boolean same;
        if (item == null || this.owner == null || this.lockedVariant(item, variant) || !this.ready()) {
            return;
        }
        EquippedCosmetic current = this.worn.get((Object)item.slot());
        boolean bl = same = current != null && current.itemId().equals(item.id()) && variant != null && variant.equalsIgnoreCase(current.variant());
        if (same) {
            this.worn.remove((Object)item.slot());
        } else {
            this.worn.put(item.slot(), Wardrobe.wearing(item, variant));
        }
        this.apply();
    }

    public String variantOf(CosmeticItem item) {
        EquippedCosmetic current = item == null ? null : this.worn.get((Object)item.slot());
        return current != null && current.itemId().equals(item.id()) ? current.variant() : null;
    }

    static String firstVariant(CosmeticItem item) {
        return item.variants().isEmpty() ? null : item.variants().get(0).name();
    }

    static EquippedCosmetic wearing(CosmeticItem item, String variant) {
        return new EquippedCosmetic(item.id(), item.slot(), item.defaultColor(), 0L, variant, item.side());
    }

    public void clearSlot(CosmeticSlot slot) {
        if (this.ready() && this.worn.remove((Object)slot) != null) {
            this.apply();
        }
    }

    private void apply() {
        ArrayList<EquippedCosmetic> items = new ArrayList<EquippedCosmetic>(this.worn.values());
        this.editedAt = System.currentTimeMillis();
        this.core.cosmetics().hold(this.owner, 8000L);
        this.core.cosmetics().accept(this.owner, this.display(items));
        if (!this.fitting.isEmpty()) {
            this.showFitting();
        }
        this.notifyListeners();
        final String body = this.requestBody(items);
        this.core.submit(new Runnable(){

            @Override
            public void run() {
                if (!Wardrobe.this.core.saveEquipped(body) && Wardrobe.this.trouble != null) {
                    Wardrobe.this.trouble.saveFailed();
                }
            }
        });
    }

    private CosmeticSet display(List<EquippedCosmetic> items) {
        CosmeticSet before = this.core.cosmetics().peek(this.owner);
        return before == null ? (items.isEmpty() ? CosmeticSet.EMPTY : new CosmeticSet(items)) : new CosmeticSet(items, before.badge(), before.mark(), before.flair());
    }

    public void tryOn(CosmeticItem item) {
        if (item == null || this.owner == null) {
            return;
        }
        this.ready();
        if (this.isWorn(item) && !this.locked(item) && item.slot() != CosmeticSlot.EMOTE) {
            this.toggle(item);
            return;
        }
        CosmeticItem current = this.fitting.get((Object)item.slot());
        if (current != null && current.id().equals(item.id())) {
            this.fitting.remove((Object)item.slot());
        } else {
            this.fitting.remove((Object)item.slot());
            this.fitting.put(item.slot(), item);
            if (item.slot() == CosmeticSlot.EMOTE && this.emotePlayer != null) {
                this.emotePlayer.play(item);
            }
        }
        this.showFitting();
    }

    public List<CosmeticItem> fitting() {
        return new ArrayList<CosmeticItem>(this.fitting.values());
    }

    public boolean isFitting(CosmeticItem item) {
        CosmeticItem current = item == null ? null : this.fitting.get((Object)item.slot());
        return current != null && current.id().equals(item.id());
    }

    public void takeOffFitting(CosmeticItem item) {
        if (this.isFitting(item)) {
            this.fitting.remove((Object)item.slot());
            this.showFitting();
        }
    }

    public void clearFitting() {
        if (this.fitting.isEmpty()) {
            return;
        }
        boolean tried = this.fitting.containsKey((Object)CosmeticSlot.EMOTE);
        this.fitting.clear();
        if (tried && this.emotePlayer != null) {
            this.emotePlayer.stop();
        }
        this.showFitting();
    }

    public String fittingVariantOf(CosmeticItem item) {
        String chosen;
        String string = chosen = item == null ? null : this.fittingVariants.get(item.id());
        return chosen != null ? chosen : (item == null ? null : Wardrobe.firstVariant(item));
    }

    public void fittingVariant(CosmeticItem item, String variant) {
        if (item == null || variant == null) {
            return;
        }
        this.fittingVariants.put(item.id(), variant);
        this.showFitting();
    }

    public List<CosmeticItem> fittingBill() {
        ArrayList<CosmeticItem> out = new ArrayList<CosmeticItem>();
        for (CosmeticItem item : this.fitting.values()) {
            if (!this.lockedVariant(item, this.fittingVariantOf(item)) || item.access() != CosmeticAccess.PURCHASE || this.fittingPrice(item) <= 0) continue;
            out.add(item);
        }
        return out;
    }

    public int fittingTotal() {
        int total = 0;
        for (CosmeticItem item : this.fittingBill()) {
            total += this.fittingPrice(item);
        }
        return total;
    }

    public boolean fittingHasOwned() {
        for (CosmeticItem item : this.fitting.values()) {
            if (this.lockedVariant(item, this.fittingVariantOf(item)) || item.slot() == CosmeticSlot.EMOTE) continue;
            return true;
        }
        return false;
    }

    public void wearFitting() {
        if (this.owner == null || !this.ready()) {
            return;
        }
        boolean changed = false;
        for (CosmeticItem item : new ArrayList<CosmeticItem>(this.fitting.values())) {
            if (this.lockedVariant(item, this.fittingVariantOf(item)) || item.slot() == CosmeticSlot.EMOTE) continue;
            this.worn.put(item.slot(), Wardrobe.wearing(item, this.fittingVariantOf(item)));
            this.fitting.remove((Object)item.slot());
            changed = true;
        }
        if (changed) {
            this.apply();
        }
    }

    public void buyFitting(final MillidaCore.Bought done) {
        List<CosmeticItem> bill = this.fittingBill();
        ArrayList<String> codes = new ArrayList<String>();
        for (CosmeticItem item : bill) {
            codes.add(this.core.catalog().shopCode(item, this.fittingVariantOf(item)));
        }
        this.core.buyAll(bill, codes, new MillidaCore.Bought(){

            @Override
            public void done(List<CosmeticItem> failed) {
                Wardrobe.this.notifyListeners();
                done.done(failed);
            }
        });
    }

    public void tickFitting() {
        if (!this.fitting.isEmpty() && System.currentTimeMillis() - this.fittingShownAt > 30000L) {
            this.showFitting();
        }
    }

    private void showFitting() {
        if (this.owner == null) {
            return;
        }
        EnumMap<CosmeticSlot, EquippedCosmetic> shown = new EnumMap<CosmeticSlot, EquippedCosmetic>(CosmeticSlot.class);
        shown.putAll(this.worn);
        for (CosmeticItem item : this.fitting.values()) {
            if (item.slot() == CosmeticSlot.EMOTE) continue;
            shown.put(item.slot(), Wardrobe.wearing(item, this.fittingVariantOf(item)));
        }
        this.fittingShownAt = System.currentTimeMillis();
        this.core.cosmetics().hold(this.owner, this.fitting.isEmpty() ? 8000L : 60000L);
        this.core.cosmetics().accept(this.owner, this.display(new ArrayList<EquippedCosmetic>(shown.values())));
        this.notifyListeners();
    }

    String wornKey() {
        if (this.owner == null) {
            return null;
        }
        if (this.ownerName != null && !this.ownerName.isEmpty()) {
            UUID offline = UUID.nameUUIDFromBytes(("OfflinePlayer:" + this.ownerName).getBytes(StandardCharsets.UTF_8));
            if (offline.equals(this.owner)) {
                String slug = this.ownerName.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]+", "-").replaceAll("^-+|-+$", "");
                if (slug.length() > 80) {
                    slug = slug.substring(0, 80);
                }
                if (!slug.isEmpty()) {
                    return "offline:" + slug;
                }
            }
        }
        return "uuid:" + this.owner.toString().replace("-", "");
    }

    String requestBody(List<EquippedCosmetic> items) {
        StringBuilder body = new StringBuilder("{\"items\":[");
        for (int i = 0; i < items.size(); ++i) {
            EquippedCosmetic item = items.get(i);
            if (i > 0) {
                body.append(',');
            }
            body.append("{\"id\":\"").append(Json.escape(item.itemId())).append("\",\"slot\":\"").append(item.slot().name()).append('\"');
            if (item.color() >= 0) {
                body.append(",\"color\":\"").append(String.format("%06X", item.color())).append('\"');
            }
            if (item.variant() != null) {
                body.append(",\"variant\":\"").append(Json.escape(item.variant())).append('\"');
            }
            if (item.side() != null) {
                body.append(",\"side\":\"").append(Json.escape(item.side())).append('\"');
            }
            body.append('}');
        }
        String key = this.wornKey();
        if (key == null) {
            return body.append("]}").toString();
        }
        body.append("],\"key\":\"").append(Json.escape(key)).append('\"');
        if (this.ownerName != null && !this.ownerName.isEmpty()) {
            body.append(",\"nick\":\"").append(Json.escape(this.ownerName)).append('\"');
        }
        return body.append("}").toString();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void notifyListeners() {
        ArrayList<Listener> copy;
        List<Listener> list = this.listeners;
        synchronized (list) {
            copy = new ArrayList<Listener>(this.listeners);
        }
        for (Listener listener : copy) {
            try {
                listener.changed();
            }
            catch (RuntimeException runtimeException) {}
        }
    }

    public static interface Trouble {
        public void saveFailed();
    }

    public static interface EmotePlayer {
        public void play(CosmeticItem var1);

        public void stop();
    }

    public static interface Listener {
        public void changed();
    }
}

