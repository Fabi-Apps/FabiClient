/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleStyle;
import net.millida.core.i18n.Lang;

public final class ModuleText {
    private ModuleText() {
    }

    public static String nameKey(String moduleId) {
        return "module." + moduleId + ".name";
    }

    public static String descriptionKey(String moduleId) {
        return "module." + moduleId + ".desc";
    }

    public static String optionKey(String moduleId, String optionId) {
        return "module." + moduleId + ".option." + optionId;
    }

    public static String choiceKey(String moduleId, String optionId, String value) {
        return ModuleText.optionKey(moduleId, optionId) + "." + value;
    }

    public static String unitKey(String moduleId, String optionId) {
        return ModuleText.optionKey(moduleId, optionId) + ".unit";
    }

    public static String name(HudModule module) {
        return Lang.or(ModuleText.nameKey(module.id()), module.name());
    }

    public static String description(HudModule module) {
        String russian = module.description() == null ? "" : module.description();
        return russian.isEmpty() ? russian : Lang.or(ModuleText.descriptionKey(module.id()), russian);
    }

    public static String styleKey(String optionId) {
        return "module.style.option." + optionId;
    }

    public static String option(HudModule module, HudOption option) {
        if (ModuleStyle.options().contains(option)) {
            return Lang.or(ModuleText.styleKey(option.id), option.label);
        }
        return Lang.or(ModuleText.optionKey(module.id(), option.id), option.label);
    }

    public static String choice(HudModule module, HudOption.Choice option, int index) {
        return Lang.or(ModuleText.choiceKey(module.id(), option.id, option.values.get(index)), option.labels.get(index));
    }

    public static String choice(HudModule module, HudOption.Choice option, Object value) {
        int index = option.values.indexOf(option.validate(value));
        return index < 0 ? "" : ModuleText.choice(module, option, index);
    }

    public static String unit(HudModule module, HudOption.Range option) {
        return ModuleText.translatable(option.unit) ? Lang.or(ModuleText.unitKey(module.id(), option.id), option.unit) : option.unit;
    }

    public static boolean translatable(String text) {
        if (text == null) {
            return false;
        }
        for (int i = 0; i < text.length(); ++i) {
            if (Character.UnicodeBlock.of(text.charAt(i)) != Character.UnicodeBlock.CYRILLIC) continue;
            return true;
        }
        return false;
    }
}

