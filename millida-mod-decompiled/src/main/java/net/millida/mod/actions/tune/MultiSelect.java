/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 */
package net.millida.mod.actions.tune;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.mod.actions.molang.PackSettings;
import net.minecraft.class_310;
import net.minecraft.class_3298;

public final class MultiSelect {
    public static final String NONE = "none";
    private static Map<String, List<String>> defaults;
    private static final Map<String, Object[]> CACHE;

    private MultiSelect() {
    }

    private static synchronized Map<String, List<String>> defaults() {
        if (defaults == null) {
            HashMap<String, List<String>> var0;
            block11: {
                var0 = new HashMap<String, List<String>>();
                try {
                    Optional var1 = class_310.method_1551().method_1478().method_14486(PackSettings.DEFAULTS);
                    if (!var1.isPresent()) break block11;
                    try (BufferedReader var2 = ((class_3298)var1.get()).method_43039();){
                        JsonObject var3 = JsonParser.parseReader((Reader)var2).getAsJsonObject();
                        for (Map.Entry var5 : var3.entrySet()) {
                            JsonObject var6;
                            JsonElement var7;
                            if (!((JsonElement)var5.getValue()).isJsonObject() || (var7 = (var6 = ((JsonElement)var5.getValue()).getAsJsonObject()).get("type")) == null || !"multiselect".equals(var7.getAsString())) continue;
                            ArrayList var8 = new ArrayList();
                            if (var6.has("defaults")) {
                                var6.getAsJsonArray("defaults").forEach(var1x -> var8.add(var1x.getAsString()));
                            }
                            var0.put((String)var5.getKey(), List.copyOf(var8));
                        }
                    }
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }
            defaults = var0;
        }
        return defaults;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void invalidate() {
        Class<MultiSelect> clazz = MultiSelect.class;
        synchronized (MultiSelect.class) {
            defaults = null;
            // ** MonitorExit[var0] (shouldn't be in output)
            CACHE.clear();
            return;
        }
    }

    public static boolean isMulti(String var0) {
        return MultiSelect.defaults().containsKey(var0);
    }

    public static Set<String> get(String var0) {
        String var1 = PackSettings.value(var0);
        LinkedHashSet<String> var2 = new LinkedHashSet<String>();
        if (var1.isEmpty()) {
            var2.addAll(MultiSelect.defaults().getOrDefault(var0, List.of()));
        } else if (!NONE.equals(var1)) {
            for (String var6 : var1.split(",")) {
                if (var6.isBlank()) continue;
                var2.add(var6.strip());
            }
        }
        return var2;
    }

    public static String encode(Set<String> var0) {
        return var0.isEmpty() ? NONE : String.join((CharSequence)",", var0);
    }

    public static boolean contains(String var0, String var1) {
        String var2 = PackSettings.value(var0);
        Object[] var3 = CACHE.get(var0);
        if (var3 == null || !var2.equals(var3[0])) {
            var3 = new Object[]{var2, MultiSelect.get(var0)};
            CACHE.put(var0, var3);
        }
        return ((Set)var3[1]).contains(var1);
    }

    static {
        CACHE = new ConcurrentHashMap<String, Object[]>();
    }
}

