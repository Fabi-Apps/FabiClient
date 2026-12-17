/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.modules.BuiltInModules;

public final class HudRegistry {
    private final Map<String, HudModule> modules = new LinkedHashMap<String, HudModule>();
    private final List<HudModule> ordered;
    private static HudRegistry builtIn;

    public HudRegistry(List<? extends HudModule> list) {
        for (HudModule hudModule : list) {
            if (this.modules.containsKey(hudModule.id())) {
                throw new IllegalArgumentException("Two HUD modules share the id " + hudModule.id());
            }
            this.modules.put(hudModule.id(), hudModule);
        }
        this.ordered = Collections.unmodifiableList(new ArrayList<HudModule>(this.modules.values()));
    }

    public static synchronized HudRegistry builtIn() {
        if (builtIn == null) {
            builtIn = new HudRegistry(BuiltInModules.all());
        }
        return builtIn;
    }

    public List<HudModule> modules() {
        return this.ordered;
    }

    public HudModule get(String id) {
        return this.modules.get(id);
    }
}

