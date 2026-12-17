/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="optimization", name="\u041e\u043f\u0442\u0438\u043c\u0438\u0437\u0430\u0446\u0438\u044f", description="\u041c\u0435\u043d\u044c\u0448\u0435 \u0447\u0430\u0441\u0442\u0438\u0446, \u0434\u0430\u043b\u044c\u043d\u0438\u0435 \u0441\u0443\u0449\u043d\u043e\u0441\u0442\u0438 \u043d\u0435 \u0440\u0438\u0441\u0443\u044e\u0442\u0441\u044f, \u0431\u0435\u0437 \u0442\u0443\u043c\u0430\u043d\u0430; \u0442\u043e\u043b\u044c\u043a\u043e \u043d\u0430 \u0432\u0430\u0448\u0435\u043c \u044d\u043a\u0440\u0430\u043d\u0435", category=HudCategory.VISUAL, group=HudGroup.OPTIMIZATION, capability="optimization")
public final class Optimization
extends HudModule {
    final IntSetting particles = this.slider("particles", "\u0427\u0430\u0441\u0442\u0438\u0446\u044b", 0, 100, 10, 50, "%");
    final BoolSetting limitEntities = this.bool("limitEntities", "\u041e\u0433\u0440\u0430\u043d\u0438\u0447\u0438\u0442\u044c \u0434\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0441\u0443\u0449\u043d\u043e\u0441\u0442\u0435\u0439", true);
    final IntSetting entityDistance = this.slider("entityDistance", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0441\u0443\u0449\u043d\u043e\u0441\u0442\u0435\u0439", 16, 128, 8, 48, " \u0431\u043b.");
    final BoolSetting keepPlayers = this.bool("keepPlayers", "\u0418\u0433\u0440\u043e\u043a\u043e\u0432 \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u0432\u0441\u0435\u0433\u0434\u0430", true);
    final BoolSetting noFog = this.bool("noFog", "\u0411\u0435\u0437 \u0442\u0443\u043c\u0430\u043d\u0430", false);
    final BoolSetting limitBlockEntities = this.bool("limitBlockEntities", "\u041e\u0433\u0440\u0430\u043d\u0438\u0447\u0438\u0442\u044c \u0434\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0441\u0443\u043d\u0434\u0443\u043a\u043e\u0432 \u0438 \u0442\u0430\u0431\u043b\u0438\u0447\u0435\u043a", false);
    final IntSetting blockEntityDistance = this.slider("blockEntityDistance", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0441\u0443\u043d\u0434\u0443\u043a\u043e\u0432 \u0438 \u0442\u0430\u0431\u043b\u0438\u0447\u0435\u043a", 8, 64, 8, 32, " \u0431\u043b.");
    final BoolSetting staticTextures = this.bool("staticTextures", "\u0411\u0435\u0437 \u0430\u043d\u0438\u043c\u0430\u0446\u0438\u0438 \u0432\u043e\u0434\u044b, \u043b\u0430\u0432\u044b \u0438 \u043e\u0433\u043d\u044f", false);
    final BoolSetting singleItems = this.bool("singleItems", "\u041f\u0440\u0435\u0434\u043c\u0435\u0442\u044b \u043d\u0430 \u0437\u0435\u043c\u043b\u0435 \u043f\u043e \u043e\u0434\u043d\u043e\u043c\u0443", false);
    final BoolSetting hideFoliage = this.bool("hideFoliage", "\u0411\u0435\u0437 \u0442\u0440\u0430\u0432\u044b \u0438 \u0446\u0432\u0435\u0442\u043e\u0432", false);
    final BoolSetting smoothChunks = this.bool("smoothChunks", "\u041f\u043b\u0430\u0432\u043d\u0430\u044f \u0437\u0430\u0433\u0440\u0443\u0437\u043a\u0430 \u0447\u0430\u043d\u043a\u043e\u0432", false);
    final BoolSetting hideSkulls = this.bool("hideSkulls", "\u0411\u0435\u0437 \u0433\u043e\u043b\u043e\u0432 \u043d\u0430 \u0431\u043b\u043e\u043a\u0430\u0445", false);
    final BoolSetting hidePortals = this.bool("hidePortals", "\u0411\u0435\u0437 \u044d\u0444\u0444\u0435\u043a\u0442\u0430 \u043f\u043e\u0440\u0442\u0430\u043b\u043e\u0432 \u042d\u043d\u0434\u0430", false);
    final BoolSetting noBreakParticles = this.bool("noBreakParticles", "\u0411\u0435\u0437 \u043a\u0440\u043e\u0448\u0435\u043a \u043e\u0442 \u043b\u043e\u043c\u0430\u043d\u0438\u044f \u0431\u043b\u043e\u043a\u043e\u0432", false);
    final BoolSetting simpleParticles = this.bool("simpleParticles", "\u0427\u0430\u0441\u0442\u0438\u0446\u044b \u0431\u0435\u0437 \u0441\u0442\u043e\u043b\u043a\u043d\u043e\u0432\u0435\u043d\u0438\u0439", false);
    final BoolSetting simplifyFarMobs = this.bool("simplifyFarMobs", "\u0414\u0430\u043b\u044c\u043d\u0438\u0435 \u043c\u043e\u0431\u044b \u0431\u0435\u0437 \u0431\u0440\u043e\u043d\u0438 \u0438 \u0432\u0435\u0449\u0435\u0439 \u0432 \u0440\u0443\u043a\u0430\u0445", false);
    final IntSetting farMobDistance = this.slider("farMobDistance", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0443\u043f\u0440\u043e\u0449\u0435\u043d\u0438\u044f \u043c\u043e\u0431\u043e\u0432", 16, 96, 8, 32, " \u0431\u043b.");
    final BoolSetting simplifyFarPlayers = this.bool("simplifyFarPlayers", "\u0414\u0430\u043b\u044c\u043d\u0438\u0435 \u0438\u0433\u0440\u043e\u043a\u0438 \u0431\u0435\u0437 \u0431\u0440\u043e\u043d\u0438 \u0438 \u0432\u0442\u043e\u0440\u043e\u0433\u043e \u0441\u043b\u043e\u044f \u0441\u043a\u0438\u043d\u0430", false);
    final IntSetting farPlayerDistance = this.slider("farPlayerDistance", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0443\u043f\u0440\u043e\u0449\u0435\u043d\u0438\u044f \u0438\u0433\u0440\u043e\u043a\u043e\u0432", 16, 96, 8, 48, " \u0431\u043b.");
    final BoolSetting restingItems = this.bool("restingItems", "\u041b\u0435\u0436\u0430\u0449\u0438\u0435 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b \u043d\u0435 \u043f\u0435\u0440\u0435\u0441\u0447\u0438\u0442\u044b\u0432\u0430\u044e\u0442\u0441\u044f \u043a\u0430\u0436\u0434\u044b\u0439 \u0442\u0438\u043a", false);
    final BoolSetting thinFarParticles = this.bool("thinFarParticles", "\u0414\u0430\u043b\u044c\u043d\u0438\u0435 \u0447\u0430\u0441\u0442\u0438\u0446\u044b \u0440\u0435\u0436\u0435", false);
    final BoolSetting cullHolograms = this.bool("cullHolograms", "\u0413\u043e\u043b\u043e\u0433\u0440\u0430\u043c\u043c\u044b \u0437\u0430 \u044d\u043a\u0440\u0430\u043d\u043e\u043c \u043d\u0435 \u0440\u0438\u0441\u0443\u044e\u0442\u0441\u044f", false);
    final BoolSetting hideSpawnerMobs = this.bool("hideSpawnerMobs", "\u0411\u0435\u0437 \u043c\u043e\u0431\u0430 \u0432 \u0434\u0430\u043b\u044c\u043d\u0438\u0445 \u0441\u043f\u0430\u0432\u043d\u0435\u0440\u0430\u0445", false);
    final IntSetting spawnerDistance = this.slider("spawnerDistance", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u043c\u043e\u0431\u043e\u0432 \u0432 \u0441\u043f\u0430\u0432\u043d\u0435\u0440\u0430\u0445", 8, 64, 8, 16, " \u0431\u043b.");

    public Optimization() {
        Callable<Boolean> deep = HudHooks.whenProvided("optimization.deep");
        Callable<Boolean> far = HudHooks.whenProvided("optimization.far");
        this.limitBlockEntities.visibleWhen(deep);
        this.staticTextures.visibleWhen(deep);
        this.singleItems.visibleWhen(Optimization.either(deep, far));
        this.hideFoliage.visibleWhen(deep);
        this.smoothChunks.visibleWhen(deep);
        this.hideSkulls.visibleWhen(deep);
        this.hidePortals.visibleWhen(deep);
        this.noBreakParticles.visibleWhen(deep);
        this.simpleParticles.visibleWhen(deep);
        this.blockEntityDistance.visibleWhen(Optimization.both(deep, this.limitBlockEntities));
        this.simplifyFarMobs.visibleWhen(far);
        this.farMobDistance.visibleWhen(Optimization.both(far, this.simplifyFarMobs));
        this.simplifyFarPlayers.visibleWhen(far);
        this.farPlayerDistance.visibleWhen(Optimization.both(far, this.simplifyFarPlayers));
        this.restingItems.visibleWhen(far);
        this.thinFarParticles.visibleWhen(far);
        this.cullHolograms.visibleWhen(far);
        this.hideSpawnerMobs.visibleWhen(far);
        this.spawnerDistance.visibleWhen(Optimization.both(far, this.hideSpawnerMobs));
    }

    private static Callable<Boolean> both(final Callable<Boolean> capability, final BoolSetting toggle) {
        return new Callable<Boolean>(){

            @Override
            public Boolean call() throws Exception {
                return (Boolean)capability.call() != false && (Boolean)toggle.get() != false;
            }
        };
    }

    private static Callable<Boolean> either(final Callable<Boolean> first, final Callable<Boolean> second) {
        return new Callable<Boolean>(){

            @Override
            public Boolean call() throws Exception {
                return (Boolean)first.call() != false || (Boolean)second.call() != false;
            }
        };
    }
}

