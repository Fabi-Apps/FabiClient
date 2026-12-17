/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GraphicsTier {
    public static final int FAST = 0;
    public static final int FANCY = 1;
    public static final int FABULOUS = 2;
    private static final Pattern NVIDIA_GTX = Pattern.compile("gtx\\s*(\\d{3,4})");
    private static final Pattern NVIDIA_RTX = Pattern.compile("rtx\\s*(?:a)?(\\d{3,4})");
    private static final Pattern AMD_RX = Pattern.compile("rx\\s*(\\d{3,4})");

    private GraphicsTier() {
    }

    public static int of(String renderer, long maxMemory) {
        int tier = GraphicsTier.card(renderer == null ? "" : renderer.toLowerCase(Locale.ROOT));
        if (maxMemory > 0L && maxMemory < 2000000000L && tier > 0) {
            --tier;
        }
        return tier;
    }

    static int card(String r) {
        if (r.contains("llvmpipe") || r.contains("swiftshader") || r.contains("software") || r.contains("microsoft basic") || r.contains("mali") || r.contains("adreno") || r.contains("powervr")) {
            return 0;
        }
        if (r.contains("apple")) {
            return r.contains("pro") || r.contains("max") || r.contains("ultra") ? 2 : 1;
        }
        Matcher m = NVIDIA_RTX.matcher(r);
        if (m.find()) {
            return 2;
        }
        m = NVIDIA_GTX.matcher(r);
        if (m.find()) {
            int n = Integer.parseInt(m.group(1));
            if (n >= 1000) {
                return n >= 1060 ? 1 : 0;
            }
            return n >= 960 ? 1 : 0;
        }
        if (r.contains("geforce") && (r.contains(" mx") || r.contains(" gt "))) {
            return 0;
        }
        m = AMD_RX.matcher(r);
        if (m.find()) {
            int n = Integer.parseInt(m.group(1));
            if (n >= 6000) {
                return n % 1000 >= 600 ? 2 : 1;
            }
            if (n >= 5000) {
                return n % 1000 >= 600 ? 1 : 0;
            }
            return n >= 470 && n < 1000 ? 1 : 0;
        }
        if (r.contains("arc")) {
            return 1;
        }
        if (r.contains("intel") || r.contains("radeon(tm) graphics") || r.contains("radeon graphics") || r.contains("vega") || r.contains("uhd") || r.contains("iris")) {
            return 0;
        }
        if (r.contains("nvidia") || r.contains("geforce") || r.contains("radeon") || r.contains("quadro")) {
            return 1;
        }
        return 1;
    }
}

