/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.Collections;
import java.util.List;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.Placement;

public abstract class TextModule
extends HudModule {
    protected TextModule() {
    }

    protected TextModule(String id, String name, String description, HudCategory category, boolean defaultEnabled, Placement defaultPlacement) {
        super(id, name, description, category, defaultEnabled, defaultPlacement, null);
    }

    protected TextModule(String id, String name, String description, HudCategory category, boolean defaultEnabled, Placement defaultPlacement, String capability) {
        super(id, name, description, category, defaultEnabled, defaultPlacement, capability);
    }

    protected abstract List<String> lines(HudContext var1);

    private List<String> frameLines(HudContext context) {
        Object known = context.kept(this);
        if (known != null) {
            return (List)known;
        }
        List<String> lines = this.lines(context);
        context.keep(this, lines);
        return lines;
    }

    protected static List<String> one(String line) {
        return Collections.singletonList(line);
    }

    @Override
    public int[] measure(HudContext context) {
        List<String> lines = this.frameLines(context);
        int pad = context.theme.padding();
        int width = 0;
        int brackets = context.style.brackets ? context.width("[]") : 0;
        for (String line : lines) {
            width = Math.max(width, context.width(line) + brackets);
        }
        int height = Math.max(1, lines.size()) * 10 - 1;
        return new int[]{width + pad * 2, height + pad * 2 - 1};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        int pad;
        context.theme.modulePlate(context.canvas, 0, 0, width, height, context.style);
        int y = pad = context.theme.padding();
        int column = context.state.placement().anchor.column;
        boolean brackets = context.style.brackets;
        int open = brackets ? context.width("[") : 0;
        int close = brackets ? context.width("]") : 0;
        List<String> lines = this.frameLines(context);
        for (int i = 0; i < lines.size(); ++i) {
            int color;
            int x;
            String line = lines.get(i);
            int free = width - pad * 2 - context.width(line) - open - close;
            int n = column == 0 ? pad : (x = column == 1 ? pad + free / 2 : pad + free);
            if (brackets) {
                context.text("[", x, y, context.style.bracketColor);
                context.text("]", x + open + context.width(line), y, context.style.bracketColor);
            }
            if ((color = this.lineColor(context, i)) == context.style.textColor) {
                context.text(line, x + open, y);
            } else {
                context.text(line, x + open, y, color);
            }
            y += 10;
        }
    }

    protected int lineColor(HudContext context, int line) {
        return context.style.textColor;
    }

    @Override
    public boolean visible(HudContext context) {
        return !this.frameLines(context).isEmpty();
    }
}

