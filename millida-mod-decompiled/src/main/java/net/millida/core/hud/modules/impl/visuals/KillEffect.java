/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.fx.kill.KillScenes;
import net.millida.core.hud.visual.fx.kill.KillTitle;
import net.millida.core.hud.visual.fx.kill.Ragdolls;

@ModuleInfo(id="kill_effect", name="\u042d\u0444\u0444\u0435\u043a\u0442 \u0443\u0431\u0438\u0439\u0441\u0442\u0432\u0430", description="\u041c\u043e\u043b\u043d\u0438\u044f, \u0437\u0432\u0451\u0437\u0434\u043d\u044b\u0439 \u0432\u0437\u0440\u044b\u0432, \u0434\u0443\u0448\u0430 \u0438\u043b\u0438 \u043a\u043e\u043d\u0444\u0435\u0442\u0442\u0438 \u043d\u0430\u0434 \u0442\u0435\u043c, \u043a\u043e\u0433\u043e \u0432\u044b \u043f\u043e\u0431\u0435\u0434\u0438\u043b\u0438", category=HudCategory.VISUAL, group=HudGroup.VISUALS, cosmetic=true, capability="visual.combat")
public final class KillEffect
extends Visual {
    private static final float TITLE_SIZE = 9.0f;
    private static final float TITLE_PAD = 8.0f;
    private static final float TITLE_HEIGHT = 17.0f;
    private static final float TITLE_PLACE = 0.66f;
    final ChoiceSetting style = this.choice("style", "\u0412\u0438\u0434", "lightning", "lightning", "\u041c\u043e\u043b\u043d\u0438\u044f", "burst", "\u0417\u0432\u0451\u0437\u0434\u043d\u044b\u0439 \u0432\u0437\u0440\u044b\u0432", "soul", "\u0414\u0443\u0448\u0430", "confetti", "\u041a\u043e\u043d\u0444\u0435\u0442\u0442\u0438", "shards", "\u041e\u0441\u043a\u043e\u043b\u043a\u0438", "frag", "\u0424\u0440\u0430\u0433", "pillar", "\u0421\u0442\u043e\u043b\u0431", "pixels", "\u0420\u0430\u0441\u043f\u0430\u0434 \u043d\u0430 \u043f\u0438\u043a\u0441\u0435\u043b\u0438", "glitch", "\u0413\u043b\u0438\u0442\u0447", "tombstone", "\u041d\u0430\u0434\u0433\u0440\u043e\u0431\u0438\u0435", "snap", "\u0429\u0435\u043b\u0447\u043e\u043a", "angel", "\u0410\u043d\u0433\u0435\u043b", "ringFlash", "\u0412\u0441\u043f\u044b\u0448\u043a\u0430-\u043a\u043e\u043b\u044c\u0446\u043e", "blood", "\u041a\u0440\u043e\u0432\u044c", "storm", "\u041f\u043e\u0440\u0442\u0430\u043b \u0438 \u0441\u043c\u0435\u0440\u0447", "ragdoll", "\u0420\u044d\u0433\u0434\u043e\u043b\u043b", "salute", "\u0421\u0430\u043b\u044e\u0442", "waves", "\u0412\u043e\u043b\u043d\u044b", "galaxy", "\u0413\u0430\u043b\u0430\u043a\u0442\u0438\u043a\u0430", "freeze", "\u0417\u0430\u043c\u043e\u0440\u043e\u0437\u043a\u0430", "flame", "\u041f\u043e\u0433\u0440\u0435\u0431\u0430\u043b\u044c\u043d\u044b\u0439 \u043e\u0433\u043e\u043d\u044c", "combo", "\u041a\u043e\u043c\u0431\u043e", "shark", "\u0410\u043a\u0443\u043b\u0430", "tentacles", "\u0429\u0443\u043f\u0430\u043b\u044c\u0446\u0430", "thunderCloud", "\u0413\u0440\u043e\u0437\u043e\u0432\u0430\u044f \u0442\u0443\u0447\u0430", "hellfire", "\u0410\u0434\u0441\u043a\u0430\u044f \u043a\u043e\u0441\u0430", "glacial", "\u041b\u0435\u0434\u044f\u043d\u043e\u0439 \u043f\u0440\u0438\u0433\u043e\u0432\u043e\u0440", "soulCrystal", "\u041a\u0440\u0438\u0441\u0442\u0430\u043b\u043b \u0434\u0443\u0448\u0438", "singularity", "\u0421\u0438\u043d\u0433\u0443\u043b\u044f\u0440\u043d\u043e\u0441\u0442\u044c", "prison", "\u0422\u044e\u0440\u044c\u043c\u0430").plus(KillScenes.plus());
    final ChoiceSetting fall = this.choice("fall", "\u0410\u043d\u0438\u043c\u0430\u0446\u0438\u044f \u0441\u043c\u0435\u0440\u0442\u0438", "physics", Ragdolls.falls()).plus(Ragdolls.plusFalls());
    final ChoiceSetting colorMode = this.colorMode("solid");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -6301441);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -1);
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 1, 10, 1, 5, "");
    final BoolSetting playersOnly = this.bool("playersOnly", "\u0422\u043e\u043b\u044c\u043a\u043e \u0438\u0433\u0440\u043e\u043a\u0438", false);
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 60, "%");
    final BoolSetting title = this.bool("title", "\u041f\u043b\u0430\u0448\u043a\u0430 \u0441 \u043d\u0430\u0437\u0432\u0430\u043d\u0438\u0435\u043c", false);

    public KillEffect() {
        this.fall.visibleWhen(() -> "ragdoll".equals(this.style.get()));
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        if (!((Boolean)this.title.get(context)).booleanValue() || context.preview || context.game.screenOpen) {
            return;
        }
        long age = context.now - KillTitle.shownAt();
        float shown = KillTitle.alpha(age);
        if (shown <= 0.0f) {
            return;
        }
        String name = ModuleText.choice((HudModule)this, (HudOption.Choice)this.option("style"), KillTitle.style());
        float textWidth = Plates.labelWidth(context, name, 9.0f, true);
        float plateWidth = textWidth + 16.0f;
        float x = Math.round(((float)width - plateWidth) / 2.0f);
        float y = Math.round((float)height * 0.66f + KillTitle.lift(age));
        int alpha = Math.round(255.0f * shown);
        Gfx.roundRect(context.canvas, x, y, plateWidth, 17.0f, 4.0f, alpha * 3 / 5 << 24 | 0x101216);
        int mark = KillTitle.color() & 0xFFFFFF;
        float grow = plateWidth * KillTitle.line(age);
        Gfx.rect(context.canvas, x + (plateWidth - grow) / 2.0f, y + 17.0f - 1.0f, grow, 1.0f, alpha << 24 | mark);
        context.theme.label(context.canvas, name, x + 8.0f, y + 3.1f, 9.0f, true, alpha << 24 | 0xFFFFFF);
    }
}

