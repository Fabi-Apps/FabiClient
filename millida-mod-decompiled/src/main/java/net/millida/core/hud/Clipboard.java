/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;

public final class Clipboard {
    public static final int MAX_PASTE = 4096;
    private static final Access AWT;
    private static volatile Access access;

    private Clipboard() {
    }

    public static void use(Access value) {
        access = value == null ? AWT : value;
    }

    public static String get() {
        String text;
        try {
            text = access.get();
        }
        catch (RuntimeException unavailable) {
            return "";
        }
        if (text == null) {
            return "";
        }
        if (text.length() <= 4096) {
            return text;
        }
        int end = Character.isHighSurrogate(text.charAt(4095)) ? 4095 : 4096;
        return text.substring(0, end);
    }

    public static void set(String text) {
        if (text == null || text.isEmpty()) {
            return;
        }
        try {
            access.set(text);
        }
        catch (RuntimeException unavailable) {
            return;
        }
    }

    static {
        access = AWT = new Access(){

            @Override
            public String get() {
                try {
                    Object data = Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
                    return data instanceof String ? (String)data : "";
                }
                catch (Exception unavailable) {
                    return "";
                }
                catch (LinkageError unavailable) {
                    return "";
                }
            }

            @Override
            public void set(String text) {
                try {
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
                }
                catch (Exception unavailable) {
                    return;
                }
                catch (LinkageError unavailable) {
                    return;
                }
            }
        };
    }

    public static interface Access {
        public String get();

        public void set(String var1);
    }
}

