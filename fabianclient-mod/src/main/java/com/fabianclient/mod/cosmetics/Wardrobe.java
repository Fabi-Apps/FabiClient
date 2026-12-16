package com.fabianclient.mod.cosmetics;

import java.util.UUID;

import com.fabianclient.mod.config.FabianSettings;
import net.minecraft.client.MinecraftClient;

/**
 * Vestidor: qué cosmético lleva equipado cada slot y quién es el dueño local
 * (port simplificado de net.millida.core.cosmetics.Wardrobe, sin social).
 */
public final class Wardrobe {
    private final FabianSettings settings;
    private final CosmeticCatalog catalog;
    private UUID owner;
    private UUID lastSeenOwner;

    public Wardrobe(FabianSettings settings, CosmeticCatalog catalog) {
        this.settings = settings;
        this.catalog = catalog;
    }

    public UUID owner() {
        return owner;
    }

    /** Recuerda el UUID del jugador local en cuanto hay uno (usado por el render layer). */
    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            owner = client.player.getUuid();
            if (!owner.equals(lastSeenOwner)) {
                lastSeenOwner = owner;
            }
        }
    }

    /** ID del ítem equipado en el slot o null. */
    public String equippedIn(String slot) {
        String id = settings.equippedIn(slot);
        if (id != null && catalog.byId(id) == null) {
            return null; // el launcher quitó el ítem del catálogo
        }
        return id;
    }

    public void equip(CosmeticItem item) {
        if (item == null) {
            return;
        }
        String current = settings.equippedIn(item.slot().name());
        settings.equip(item.slot().name(), item.id().equals(current) ? null : item.id());
    }

    public void unequip(String slot) {
        settings.equip(slot, null);
    }
}
