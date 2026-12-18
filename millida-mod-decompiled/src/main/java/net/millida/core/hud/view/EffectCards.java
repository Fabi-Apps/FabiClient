/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PlusMark;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.visual.fx.FxStage;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class EffectCards
extends HudMenu.ChoiceItem {
    static final int PICTURE_WIDTH = 176;
    static final int PICTURE_HEIGHT = 120;
    static final int LAYER_WIDTH = 220;
    static final int LAYER_HEIGHT = 124;
    private static final int COLUMNS = 2;
    private static final float GAP = 8.0f;
    private static final float NAME = 24.0f;
    private static final int STAGES_A_FRAME = 3;
    private static final long KEEP_MS = 60L;
    private final HudMenu menu;
    private final HudModule module;
    private final ModuleState state;
    private final HudOption.Choice choice;

    EffectCards(HudMenu menu, String label, HudModule module, ModuleState state, HudOption.Choice choice, List<String> labels) {
        menu.super(label, labels);
        this.menu = menu;
        this.module = module;
        this.state = state;
        this.choice = choice;
    }

    static HudOption.Choice choiceOf(HudModule module) {
        for (HudOption option : module.allOptions()) {
            if (!(option instanceof HudOption.Choice) || !FxStage.fits((HudOption.Choice)option, module.id())) continue;
            return (HudOption.Choice)option;
        }
        return null;
    }

    static boolean onFigure(HudModule module) {
        HudOption.Choice choice = EffectCards.choiceOf(module);
        return choice != null && choice.visible() && FxStage.onSelf(FxStage.kind(module.id(), choice.id));
    }

    static void around(HudMenu menu, HudCanvas canvas, HudModule module, ModuleState state, boolean front, float x, float y, float width, float height, float yaw, long now) {
        HudOption.Choice choice = EffectCards.choiceOf(module);
        if (choice == null) {
            return;
        }
        Deck deck = menu.deck();
        int kind = FxStage.kind(module.id(), choice.id);
        if (deck.layer == null || deck.layer.kind != kind) {
            deck.layer = new Layer(kind);
        }
        if (!front) {
            deck.layer.stage.read(state, deck.shown(state, choice.id, module.id(), now));
            deck.layer.stage.pose(now, yaw);
        }
        float drawn = Math.min(width, height * 220.0f / 124.0f);
        float tall = drawn * 124.0f / 220.0f;
        deck.layer.draw(canvas, front, x + (width - drawn) / 2.0f, y + (height - tall) / 2.0f, drawn, tall);
    }

    @Override
    int current() {
        return this.choice.values.indexOf(this.choice.validate(this.state.get(this.choice.id)));
    }

    @Override
    boolean locked(int index) {
        return this.menu.plusLocked(this.module, this.choice, index);
    }

    @Override
    void pick(int index) {
        this.menu.choose(this.module, this.state, this.choice, index);
    }

    private float cardWidth(float width) {
        MenuLook look = this.menu.look();
        return (width - look.u(28.0f) - look.u(8.0f) * 1.0f) / 2.0f;
    }

    private float cardHeight(float width) {
        return this.cardWidth(width) * 120.0f / 176.0f + this.menu.look().u(24.0f);
    }

    @Override
    float height(HudCanvas canvas) {
        MenuLook look = this.menu.look();
        int rows = (this.labels.size() + 2 - 1) / 2;
        return look.u(39.0f) + (float)rows * (this.cardHeight(look.u(385.0f)) + look.u(8.0f)) + look.u(6.0f);
    }

    @Override
    void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
        MenuLook look = this.menu.look();
        this.label(canvas, x, y + look.u(12.0f));
        int current = this.current();
        float cw = this.cardWidth(width);
        float ch = this.cardHeight(width);
        for (int i = 0; i < this.labels.size(); ++i) {
            float cx = x + look.u(14.0f) + (float)(i % 2) * (cw + look.u(8.0f));
            float cy = y + look.u(39.0f) + (float)(i / 2) * (ch + look.u(8.0f));
            if (cy + ch < this.menu.drawerTop() || cy > this.menu.drawerBottom()) continue;
            this.card(canvas, look, i, cx, cy, cw, ch, i == current, mouseX, mouseY, now);
        }
    }

    private void card(HudCanvas canvas, MenuLook look, final int index, float x, float y, float w, float h, boolean on, int mouseX, int mouseY, long now) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.menu.hover("fxc:" + this.module.id() + ":" + index, over, now);
        String style = this.choice.values.get(index);
        if (over) {
            this.menu.deck().hover(this.module.id(), style, now);
        }
        look.tile(canvas, x, y, w, h, on, lit);
        float inset = look.u(4.0f);
        float pw = w - inset * 2.0f;
        float ph = h - look.u(24.0f) - inset;
        Picture picture = this.picture(canvas, style, over, now);
        if (picture.texture == null) {
            Gfx.rect(canvas, x + inset, y + inset, pw, ph, -15263458);
        } else {
            canvas.image(picture.texture, Math.round(x + inset), Math.round(y + inset), Math.round(pw), Math.round(ph), Gfx.fade(-1));
        }
        boolean locked = this.locked(index);
        boolean paid = this.choice.plus(style);
        if (paid) {
            float mark = look.u(11.0f);
            PlusMark.draw(canvas, x + w - inset - look.u(5.0f) - PlusMark.width(mark), y + inset + look.u(5.0f), mark, false);
        }
        if (on) {
            float tick = look.u(16.0f);
            Px.bevel(canvas, x + inset + look.u(5.0f), y + inset + look.u(5.0f), tick, tick, look.u(2.0f), MenuLook.ACCENT, 0x1FFFFFFF, look.u(1.0f), 0x66000000, look.u(2.0f));
            PxArt.icon(canvas, "check", x + inset + look.u(7.0f), y + inset + look.u(7.0f), look.u(12.0f), true, -16375794);
        }
        String name = Type.fit(canvas, (String)this.labels.get(index), Type.Face.BOLD, look.u(12.0f), w - inset * 2.0f);
        float nw = Type.width(canvas, name, Type.Face.BOLD, look.u(12.0f));
        Type.draw(canvas, name, x + (w - nw) / 2.0f, y + h - look.u(24.0f) + (look.u(24.0f) - look.u(12.0f) * 1.2f) / 2.0f, Type.Face.BOLD, look.u(12.0f), locked && !on ? -1460801554 : look.tileText(on));
        this.menu.hits().add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                EffectCards.this.pick(index);
            }
        });
    }

    private Picture picture(HudCanvas canvas, String style, boolean over, long now) {
        Deck deck = this.menu.deck();
        String key = this.module.id() + "." + style;
        Picture picture = (Picture)deck.pictures.get(key);
        if (picture == null) {
            picture = new Picture(new FxStage(FxStage.kind(this.module.id(), this.choice.id), 176, 120));
            deck.pictures.put(key, picture);
        }
        if (picture.failed || now - picture.at < 60L && picture.texture != null || !over && !deck.turn(now)) {
            return picture;
        }
        picture.at = now;
        picture.stage.read(this.state, style);
        int[] pixels = picture.stage.card(now);
        String texture = "millida.fx.card." + key.toLowerCase(Locale.ROOT);
        if (picture.texture == null || !canvas.textureUpdate(picture.texture, texture, 176, 120, pixels)) {
            picture.texture = canvas.texture(texture, 176, 120, pixels);
            picture.failed = picture.texture == null;
        }
        return picture;
    }

    static final class Deck {
        private final Map<String, Picture> pictures = new HashMap<String, Picture>();
        private Layer layer;
        private long frame;
        private int drawn;
        private String hovered;
        private String hoveredFor;
        private long hoveredAt;

        Deck() {
        }

        private void hover(String moduleId, String style, long now) {
            this.hoveredFor = moduleId;
            this.hovered = style;
            this.hoveredAt = now;
        }

        private String shown(ModuleState state, String optionId, String moduleId, long now) {
            return this.hovered != null && moduleId.equals(this.hoveredFor) && now - this.hoveredAt < 120L ? this.hovered : state.text(optionId);
        }

        private boolean turn(long now) {
            if (this.frame != now) {
                this.frame = now;
                this.drawn = 0;
            }
            return this.drawn++ < 3;
        }
    }

    static final class Layer {
        private final FxStage stage;
        private final int kind;
        private final Object[] textures = new Object[2];

        Layer(int kind) {
            this.kind = kind;
            this.stage = new FxStage(kind, 220, 124);
        }

        private boolean draw(HudCanvas canvas, boolean front, float x, float y, float width, float height) {
            int slot = front ? 1 : 0;
            String key = "millida.fx.layer." + slot;
            int[] pixels = this.stage.layer(front);
            if (this.textures[slot] == null || !canvas.textureUpdate(this.textures[slot], key, 220, 124, pixels)) {
                this.textures[slot] = canvas.texture(key, 220, 124, pixels);
            }
            return this.textures[slot] != null && canvas.image(this.textures[slot], Math.round(x), Math.round(y), Math.round(width), Math.round(height), Gfx.fade(-1));
        }
    }

    private static final class Picture {
        final FxStage stage;
        Object texture;
        long at;
        boolean failed;

        Picture(FxStage stage) {
            this.stage = stage;
        }
    }
}

