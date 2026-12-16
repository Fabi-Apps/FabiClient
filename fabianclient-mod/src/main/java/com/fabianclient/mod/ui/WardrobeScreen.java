package com.fabianclient.mod.ui;

import java.util.List;

import com.fabianclient.mod.FabianClient;
import com.fabianclient.mod.config.FabianSettings;
import com.fabianclient.mod.cosmetics.CosmeticItem;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

/**
 * Vestidor de FabiClient sobre Screen vanilla de 1.21.11.
 * Incluye localización i18n, visor de avatar con cosméticos equipados,
 * filtros por categoría y ajustes rápidos (activar cosméticos / vista propia).
 */
public final class WardrobeScreen extends Screen {
    private static final int PAGE_SIZE = 7;
    private static final String[] FILTERS = {null, "CAPE", "HAT", "BACK"};
    private static final String[] FILTER_KEYS = {"all", "cape", "hat", "back"};

    private int filter = 0;
    private int page = 0;
    private int totalPages = 1;
    private boolean catalogEmpty = false;

    public WardrobeScreen() {
        super(Text.translatable("fabianclient.wardrobe.title"));
    }

    @Override
    protected void init() {
        populate();
    }

    private void populate() {
        List<ClickableWidget> buttons = Screens.getButtons(this);
        int listX = Math.max(20, this.width / 2 - 200);
        int listW = 220;

        for (int i = 0; i < FILTERS.length; i++) {
            final int target = i;
            String prefix = filter == i ? "> " : "";
            Text label = Text.literal(prefix).append(Text.translatable("fabianclient.wardrobe.filter." + FILTER_KEYS[i]));
            buttons.add(ButtonWidget.builder(label, self -> {
                filter = target;
                page = 0;
                rebuild();
            }).dimensions(listX + i * 56, 36, 54, 20).build());
        }

        List<CosmeticItem> items = filtered();
        totalPages = Math.max(1, (items.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        if (page >= totalPages) {
            page = totalPages - 1;
        }
        catalogEmpty = items.isEmpty();

        if (!catalogEmpty) {
            int start = page * PAGE_SIZE;
            int end = Math.min(items.size(), start + PAGE_SIZE);
            for (int row = start; row < end; row++) {
                CosmeticItem item = items.get(row);
                String equipped = FabianClient.wardrobe().equippedIn(item.slot().name());
                boolean isOn = item.id().equals(equipped);
                Text label = Text.literal((isOn ? "[ON] " : "") + item.name() + " · ")
                        .append(rarityText(item.rarity()));
                buttons.add(ButtonWidget.builder(label, self -> {
                    FabianClient.wardrobe().equip(item);
                    rebuild();
                }).dimensions(listX, 64 + (row - start) * 23, listW, 20).build());
            }
        }

        FabianSettings s = FabianClient.settings();
        buttons.add(ButtonWidget.builder(Text.literal("<"), self -> {
            if (page > 0) {
                page--;
                rebuild();
            }
        }).dimensions(listX, this.height - 54, 30, 20).build());

        buttons.add(ButtonWidget.builder(Text.literal(">"), self -> {
            if (page < totalPages - 1) {
                page++;
                rebuild();
            }
        }).dimensions(listX + listW - 30, this.height - 54, 30, 20).build());

        buttons.add(ButtonWidget.builder(
                Text.translatable(s.cosmeticsEnabled ? "fabianclient.wardrobe.cosmetics_on" : "fabianclient.wardrobe.cosmetics_off"),
                self -> {
                    s.cosmeticsEnabled = !s.cosmeticsEnabled;
                    s.save(FabianClient.platform().configFile());
                    rebuild();
                }).dimensions(listX + 236, this.height - 54, 150, 20).build());

        buttons.add(ButtonWidget.builder(
                Text.translatable(s.showOwn ? "fabianclient.wardrobe.show_own_on" : "fabianclient.wardrobe.show_own_off"),
                self -> {
                    s.showOwn = !s.showOwn;
                    s.save(FabianClient.platform().configFile());
                    rebuild();
                }).dimensions(listX + 236, this.height - 30, 150, 20).build());

        buttons.add(ButtonWidget.builder(Text.translatable("fabianclient.wardrobe.close"), self -> this.close())
                .dimensions(listX, this.height - 30, listW, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int listX = Math.max(20, this.width / 2 - 200);
        int listW = 220;
        int panelX = listX + listW + 16;
        int panelW = 150;
        int panelY = 36;
        int panelH = Math.max(150, this.height - 98);

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 14, 0xFF5EC64D);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal((page + 1) + " / " + totalPages),
                listX + listW / 2,
                this.height - 48,
                0xFFD4D8D5);

        if (catalogEmpty) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    Text.translatable("fabianclient.wardrobe.empty"),
                    listX + listW / 2,
                    96,
                    0xFFA5ADA7);
        }

        // Tarjeta derecha: muñequito de vista previa + resumen de slots equipados
        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0x99111512);
        context.fill(panelX, panelY, panelX + panelW, panelY + 2, 0xFF5EC64D);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.translatable("fabianclient.wardrobe.preview"),
                panelX + panelW / 2,
                panelY + 8,
                0xFFFFFFFF);

        drawAvatarDoll(context, panelX + panelW / 2, panelY + 34);
        drawEquippedSummary(context, panelX + 10, panelY + 118, panelW - 20);
    }

    private void drawAvatarDoll(DrawContext context, int cx, int topY) {
        FabianSettings s = FabianClient.settings();
        CosmeticItem cape = itemIn("CAPE");
        CosmeticItem back = itemIn("BACK");
        CosmeticItem hat = itemIn("HAT");

        // Capa detrás del torso
        if (s.cosmeticsEnabled && cape != null) {
            int col = rarityColor(cape.rarity());
            context.fill(cx - 14, topY + 20, cx + 14, topY + 60, col);
        }
        // Mochila / accesorio espalda visible a los lados
        if (s.cosmeticsEnabled && back != null) {
            int col = rarityColor(back.rarity());
            context.fill(cx - 15, topY + 22, cx + 15, topY + 42, col);
        }
        // Cabeza
        context.fill(cx - 10, topY, cx + 10, topY + 20, 0xFFD9A681);
        context.fill(cx - 7, topY + 7, cx - 3, topY + 10, 0xFF232825);
        context.fill(cx + 3, topY + 7, cx + 7, topY + 10, 0xFF232825);
        // Sombrero encima de la cabeza
        if (s.cosmeticsEnabled && hat != null) {
            int col = rarityColor(hat.rarity());
            context.fill(cx - 12, topY - 4, cx + 12, topY + 4, col);
            context.fill(cx - 8, topY - 8, cx + 8, topY - 3, col);
        }
        // Torso + brazos + piernas (acentos verde FabiClient)
        context.fill(cx - 10, topY + 20, cx + 10, topY + 46, 0xFF3E9C42);
        context.fill(cx - 16, topY + 20, cx - 10, topY + 44, 0xFF2B6F2F);
        context.fill(cx + 10, topY + 20, cx + 16, topY + 44, 0xFF2B6F2F);
        context.fill(cx - 10, topY + 46, cx - 1, topY + 70, 0xFF27303C);
        context.fill(cx + 1, topY + 46, cx + 10, topY + 70, 0xFF27303C);

        MinecraftClient mc = MinecraftClient.getInstance();
        String playerName = mc.player != null ? mc.player.getName().getString() : "FabiClient";
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(playerName), cx, topY + 74, 0xFFE8F5E9);
    }

    private void drawEquippedSummary(DrawContext context, int x, int y, int w) {
        drawSlotLine(context, x, y, w, "CAPE", "fabianclient.wardrobe.slot.cape");
        drawSlotLine(context, x, y + 18, w, "HAT", "fabianclient.wardrobe.slot.hat");
        drawSlotLine(context, x, y + 36, w, "BACK", "fabianclient.wardrobe.slot.back");
    }

    private void drawSlotLine(DrawContext context, int x, int y, int w, String slot, String key) {
        CosmeticItem item = itemIn(slot);
        Text value = item != null
                ? Text.literal(item.name())
                : Text.translatable("fabianclient.wardrobe.slot.empty");
        int col = item != null ? rarityColor(item.rarity()) : 0xFF88928B;
        Text line = Text.translatable(key).append(Text.literal(": ")).append(value);
        String clipped = this.textRenderer.trimToWidth(line.getString(), w);
        context.drawTextWithShadow(this.textRenderer, Text.literal(clipped), x, y, col);
    }

    private CosmeticItem itemIn(String slot) {
        String id = FabianClient.wardrobe().equippedIn(slot);
        return id == null ? null : FabianClient.catalog().byId(id);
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

    private Text rarityText(String rarity) {
        return switch (rarity) {
            case "rare" -> Text.translatable("fabianclient.wardrobe.rarity.rare");
            case "epic" -> Text.translatable("fabianclient.wardrobe.rarity.epic");
            case "legendary" -> Text.translatable("fabianclient.wardrobe.rarity.legendary");
            default -> Text.translatable("fabianclient.wardrobe.rarity.common");
        };
    }

    private int rarityColor(String rarity) {
        return switch (rarity) {
            case "rare" -> 0xFF55C4FF;
            case "epic" -> 0xFFC77DFF;
            case "legendary" -> 0xFFFFB703;
            default -> 0xFF9BE28C;
        };
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
