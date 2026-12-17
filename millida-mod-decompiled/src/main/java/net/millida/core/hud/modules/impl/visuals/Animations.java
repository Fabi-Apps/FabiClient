/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.hud.ChatGradient;
import net.millida.core.hud.modules.impl.hud.ChatTyping;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;

@ModuleInfo(id="animations", name="\u0410\u043d\u0438\u043c\u0430\u0446\u0438\u0438", description="\u041f\u043b\u0430\u0432\u043d\u0430\u044f \u0441\u043c\u0435\u043d\u0430 \u0432\u0438\u0434\u0430, \u0441\u043b\u043e\u0442\u0430, \u043e\u0442\u043a\u0440\u044b\u0442\u0438\u0435 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044f, \u0447\u0430\u0442\u0430 \u0438 \u0441\u043f\u0438\u0441\u043a\u0430 \u0438\u0433\u0440\u043e\u043a\u043e\u0432. \u041d\u0430 \u00ab\u0421\u043b\u0430\u0431\u043e\u043c \u041f\u041a\u00bb \u0432\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u044b", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="animations")
public final class Animations
extends HudModule {
    public final BoolSetting perspective = this.bool("perspective", "\u0421\u043c\u0435\u043d\u0430 \u0432\u0438\u0434\u0430 (F5)", true);
    public final IntSetting perspectiveSpeed = this.speed("perspectiveSpeed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u0441\u043c\u0435\u043d\u044b \u0432\u0438\u0434\u0430", this.perspective);
    public final BoolSetting hotbar = this.bool("hotbar", "\u0421\u043b\u043e\u0442 \u0445\u043e\u0442\u0431\u0430\u0440\u0430", true);
    public final BoolSetting hotbarBob = this.bool("hotbarBob", "\u041f\u043e\u0434\u0441\u043a\u043e\u043a \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430", true);
    public final IntSetting hotbarSpeed = this.speed("hotbarSpeed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u0441\u043b\u043e\u0442\u0430", this.hotbar);
    public final BoolSetting screens = this.bool("screens", "\u0418\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c \u0438 \u0441\u0443\u043d\u0434\u0443\u043a\u0438", true);
    public final ModeSetting<ScreenStyle> screenStyle = this.mode("screenStyle", "\u041f\u043e\u044f\u0432\u043b\u0435\u043d\u0438\u0435", ScreenStyle.class, ScreenStyle.SCALE);
    public final IntSetting screenSpeed = this.speed("screenSpeed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044f", this.screens);
    public final BoolSetting chat = this.bool("chat", "\u0427\u0430\u0442", true);
    public final IntSetting chatSpeed = this.speed("chatSpeed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u0447\u0430\u0442\u0430", this.chat);
    public final BoolSetting tab = this.bool("tab", "\u0421\u043f\u0438\u0441\u043e\u043a \u0438\u0433\u0440\u043e\u043a\u043e\u0432", true);
    public final BoolSetting titles = this.bool("titles", "\u0417\u0430\u0433\u043e\u043b\u043e\u0432\u043a\u0438", true);
    public final BoolSetting bossBar = this.bool("bossBar", "\u041f\u043e\u043b\u043e\u0441\u0430 \u0431\u043e\u0441\u0441\u0430", true);
    public final BoolSetting scoreboard = this.bool("scoreboard", "\u0422\u0430\u0431\u043b\u0438\u0446\u0430 \u0441\u0447\u0451\u0442\u0430", true);
    public final IntSetting overlaySpeed = this.slider("overlaySpeed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u043f\u0430\u043d\u0435\u043b\u0435\u0439", 50, 200, 10, 100, "%");
    public final ModeSetting<ChatTyping.Style> typing = this.mode("typing", "\u0410\u043d\u0438\u043c\u0430\u0446\u0438\u044f \u0432\u0432\u043e\u0434\u0430 \u0432 \u0447\u0430\u0442", ChatTyping.Style.class, ChatTyping.Style.OFF);
    public final ModeSetting<ChatGradient.Style> chatGradient = this.mode("chatGradient", "\u0413\u0440\u0430\u0434\u0438\u0435\u043d\u0442 \u0442\u0435\u043a\u0441\u0442\u0430 \u0432 \u0447\u0430\u0442\u0435", ChatGradient.Style.class, ChatGradient.Style.OFF);

    public Animations() {
        this.hotbarBob.visibleWhen(Animations.shown(this.hotbar));
        this.screenStyle.visibleWhen(Animations.shown(this.screens));
        this.typing.visibleWhen(HudHooks.whenProvided("animations.typing"));
        this.chatGradient.visibleWhen(HudHooks.whenProvided("animations.chat_gradient"));
    }

    private IntSetting speed(String optionId, String label, BoolSetting owner) {
        IntSetting setting = this.slider(optionId, label, 50, 200, 10, 100, "%");
        setting.visibleWhen(Animations.shown(owner));
        return setting;
    }

    private static Callable<Boolean> shown(final BoolSetting owner) {
        return new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)owner.get();
            }
        };
    }

    public static enum ScreenStyle implements Labeled
    {
        SCALE("\u041c\u0430\u0441\u0448\u0442\u0430\u0431"),
        SLIDE("\u0412\u044b\u0435\u0437\u0434 \u0441\u043d\u0438\u0437\u0443"),
        CINEMA("\u041a\u0438\u043d\u043e-\u0437\u0443\u043c"),
        SHARDS("\u041e\u0441\u043a\u043e\u043b\u043a\u0438 \u0441\u0442\u0435\u043a\u043b\u0430"){

            @Override
            public boolean plus() {
                return true;
            }
        };

        private final String label;

        private ScreenStyle(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

