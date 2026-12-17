/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import java.util.concurrent.Callable;
import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.chat.SpeechBubbles;
import net.millida.core.hud.play.QuickPhrases;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.hud.setting.TextSetting;
import net.millida.core.hud.view.PhraseWheel;

@ModuleInfo(id="autotext", name="\u0411\u044b\u0441\u0442\u0440\u044b\u0435 \u0444\u0440\u0430\u0437\u044b", description="\u0421\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u0435 \u0438\u043b\u0438 \u043a\u043e\u043c\u0430\u043d\u0434\u0430 \u0432 \u0447\u0430\u0442 \u043f\u043e \u043a\u043b\u0430\u0432\u0438\u0448\u0435 \u0438 \u043a\u043e\u043b\u0435\u0441\u043e \u043e\u0437\u0432\u0443\u0447\u0435\u043d\u043d\u044b\u0445 \u0444\u0440\u0430\u0437", category=HudCategory.CHAT, group=HudGroup.UTILITIES, capability="autotext")
public final class Autotext
extends HudModule {
    static final long MILLIS_PER_SECOND = 1000L;
    static final long BUBBLE_MILLIS = 5000L;
    final IntSetting pause = this.slider("pause", "\u041f\u0430\u0443\u0437\u0430 \u043c\u0435\u0436\u0434\u0443 \u043e\u0442\u043f\u0440\u0430\u0432\u043a\u0430\u043c\u0438", 1, 10, 1, 2, " \u0441");
    final BoolSetting wheel = this.bool("wheel", "\u041a\u043e\u043b\u0435\u0441\u043e \u043e\u0437\u0432\u0443\u0447\u0435\u043d\u043d\u044b\u0445 \u0444\u0440\u0430\u0437", true);
    final KeySetting wheelKey = this.key("wheelKey", "\u041a\u043e\u043b\u0435\u0441\u043e \u0444\u0440\u0430\u0437, \u0434\u0435\u0440\u0436\u0430\u0442\u044c", KeyBinding.of("glfw", 86));
    final BoolSetting wheelChat = this.bool("wheelChat", "\u0424\u0440\u0430\u0437\u0430 \u0443\u0445\u043e\u0434\u0438\u0442 \u0432 \u0447\u0430\u0442 \u0441\u0435\u0440\u0432\u0435\u0440\u0430", true);
    final BoolSetting wheelHear = this.bool("wheelHear", "\u0421\u043b\u044b\u0448\u0430\u0442\u044c \u0438 \u0432\u0438\u0434\u0435\u0442\u044c \u0444\u0440\u0430\u0437\u044b \u0434\u0440\u0443\u0433\u0438\u0445", true);
    final IntSetting wheelVolume = this.slider("wheelVolume", "\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c \u0444\u0440\u0430\u0437", 0, 100, 5, 80, "%");
    final KeySetting[] keys = new KeySetting[4];
    final TextSetting[] texts = new TextSetting[4];
    private final SpeechBubbles bubbles = new SpeechBubbles();

    public Autotext() {
        Callable<Boolean> whenProvided = new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return PhraseWheel.available();
            }
        };
        this.wheel.visibleWhen(whenProvided);
        this.wheelKey.visibleWhen(whenProvided);
        this.wheelChat.visibleWhen(whenProvided);
        for (int slot = 0; slot < 4; ++slot) {
            this.keys[slot] = this.key(QuickPhrases.keyOption(slot), "\u041a\u043b\u0430\u0432\u0438\u0448\u0430 " + (slot + 1));
            this.texts[slot] = this.text(QuickPhrases.textOption(slot), "\u0424\u0440\u0430\u0437\u0430 " + (slot + 1), 256);
        }
    }

    @Override
    public void keyPressed(String optionId) {
        if ("wheelKey".equals(optionId)) {
            if (((Boolean)this.wheel.get()).booleanValue()) {
                PhraseWheel.shared().press(System.currentTimeMillis());
            }
            return;
        }
        int slot = QuickPhrases.slotOf(optionId);
        if (slot < 0) {
            return;
        }
        QuickPhrases.client().press((String)this.texts[slot].get(), System.currentTimeMillis(), (long)this.pause.value() * 1000L);
    }

    @Override
    public void keyUp(String optionId) {
        if ("wheelKey".equals(optionId)) {
            PhraseWheel.shared().release();
        }
    }

    @Subscribe
    void tick(TickEvent event) {
        PhraseWheel.shared().tick(event.game.inWorld && !event.game.screenOpen, event.now);
    }

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        if (!context.preview && !context.hud.active("speech_bubbles")) {
            this.bubbles.render(context, screenWidth, screenHeight, "glass", 5000L, 24, 1.0f, true);
        }
    }
}

