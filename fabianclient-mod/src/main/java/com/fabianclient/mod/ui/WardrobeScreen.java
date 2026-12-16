package com.fabianclient.mod.ui;

import java.util.List;

import com.fabianclient.mod.FabianClient;
import com.fabianclient.mod.cosmetics.CosmeticItem;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Vestidor de FabiClient sobre la Screen vanilla de 1.21.11.
 * Solo botones nativos (ButtonWidget.builder(...)), sin dibujo propio de texto:
 * catálogo en páginas, filtro por tipo y equipar/desequipar con un clic.
 */
public final class WardrobeScreen extends Screen {
    private static final int PAGE_SIZE = 8;
    private static final String[] FILTERS = {null, "CAPE", "HAT", "BACK"};
    private static final String[] FILTER_KEYS = {"all", "cape", "hat", "back"};

    private int filter = 0;
    private int page = 0;

    public WardrobeScreen() {
        super(Text.literal("FabiClient"));
    }

    @Override
    protected void init() {
        populate();
    }

    private void populate() {
        List<net.minecraft.client.gui.widget.ClickableWidget> buttons = Screens.getButtons(this);
        int cx = this.width / 2;

        buttons.add(ButtonWidget.builder(Text.literal("Vestidor FabiClient"), self -> {
        }).dimensions(cx - 110, 10, 220, 20).build());

        for (int i = 0; i < FILTERS.length; i++) {
            final int target = i;
            buttons.add(ButtonWidget.builder(Text.literal(filterLabel(FILTER_KEYS[i])), self -> {
                filter = target;
                page = 0;
                rebuild();
            }).dimensions(cx - 170 + i * 86, 34, 82, 20).build());
        }

        List<CosmeticItem> items = filtered();
        int pages = Math.max(1, (items.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (page >= pages) {
            page = pages - 1;
        }
        if (items.isEmpty()) {
            buttons.add(ButtonWidget.builder(
                    Text.literal("Sin cosméticos: el launcher rellena el catálogo"), self -> {
                    }).dimensions(cx - 150, 70, 300, 20).build());
        } else {
            int start = page * PAGE_SIZE;
            int end = Math.min(items.size(), start + PAGE_SIZE);
            for (int row = start; row < end; row++) {
                CosmeticItem item = items.get(row);
                String equipped = FabianClient.wardrobe().equippedIn(item.slot().name());
                String mark = item.id().equals(equipped) ? "[ON] " : "";
                buttons.add(ButtonWidget.builder(
                        Text.literal(mark + item.name() + "  (" + rarityLabel(item.rarity()) + ")"),
                        self -> {
                            FabianClient.wardrobe().equip(item);
                            rebuild();
                        }).dimensions(cx - 110, 62 + (row - start) * 24, 220, 20).build());
            }
        }

        buttons.add(ButtonWidget.builder(Text.literal("<"), self -> {
            if (page > 0) {
                page--;
                rebuild();
            }
        }).dimensions(cx - 60, this.height - 48, 28, 20).build());

        buttons.add(ButtonWidget.builder(Text.literal((page + 1) + "/" + pages), self -> {
        }).dimensions(cx - 26, this.height - 48, 52, 20).build());

        buttons.add(ButtonWidget.builder(Text.literal(">"), self -> {
            if (page < pages - 1) {
                page++;
                rebuild();
            }
        }).dimensions(cx + 32, this.height - 48, 28, 20).build());

        buttons.add(ButtonWidget.builder(Text.literal("Cerrar"), self -> this.close())
                .dimensions(cx - 60, this.height - 24, 120, 20).build());
    }

    private void rebuild() {
        Screens.getButtons(this).clear();
        populate();
    }

    private List<CosmeticItem> filtered() {
        if (FILTERS[filter] == null) {
            return FabianClient.catalog().all();
        }
        return FabianClient.catalog().all().stream()
                .filter(item -> item.slot().name().equals(FILTERS[filter]))
                .toList();
    }

    private String filterLabel(String key) {
        return switch (key) {
            case "cape" -> "Capas";
            case "hat" -> "Sombreros";
            case "back" -> "Espalda";
            default -> "Todo";
        };
    }

    private String rarityLabel(String rarity) {
        return switch (rarity) {
            case "rare" -> "raro";
            case "epic" -> "épico";
            case "legendary" -> "legendario";
            default -> "común";
        };
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
