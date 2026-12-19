/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.gfx;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class Heads {
    private static final String ROOT = "https://api.fabiapps.us.ci/v2/heads/skin/";
    private static final int LIMIT = 128;
    private static final int MAX_PENDING = 24;
    private static final int MAX_BYTES = 65536;
    private static final int MAX_SIDE = 512;
    static final int MAX_NICK = 32;
    static final long RETRY_MILLIS = 60000L;
    private static final int[] NONE = new int[0];
    private static final Map<String, Long> FAILED = new HashMap<String, Long>();
    private static final String[] STEVE_ROWS = new String[]{"HHHHHHHH", "HHHHHHHH", "HSSSSSSH", "SSSSSSSS", "SWESSEWS", "SSSNNSSS", "SSMMMMSS", "SSSSSSSS"};
    private static final int[] STEVE = Heads.steve();
    private static final Map<String, int[]> FACES = new LinkedHashMap<String, int[]>(32, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, int[]> eldest) {
            return this.size() > 128;
        }
    };
    private static final Map<String, Boolean> LOADING = new HashMap<String, Boolean>();
    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "millida-heads");
            thread.setDaemon(true);
            return thread;
        }
    });
    static final int ROUNDED_SCALE = 8;

    private Heads() {
    }

    public static boolean draw(HudCanvas canvas, String nick, float x, float y, float size) {
        int[] shown;
        int[] face = Heads.face(nick);
        boolean real = face != null && face.length > 0;
        String key = real ? "head." + nick.trim().toLowerCase(Locale.ROOT) : "head.~steve";
        final int[] shownPixels = real ? face : STEVE;
        Object texture = Gfx.texture(canvas, key, 8, 8, new Gfx.Source(){
            @Override
            public int[] pixels() {
                return shownPixels;
            }
        });
        if (texture == null) {
            Gfx.rect(canvas, x, y, size, size, -12960702);
            return false;
        }
        canvas.push();
        canvas.translate(x, y);
        canvas.scale(size / 8.0f);
        boolean drawn = canvas.image(texture, 0, 0, 8, 8, Gfx.fade(-1));
        canvas.pop();
        return real && drawn;
    }

    public static boolean drawRounded(HudCanvas canvas, String nick, float x, float y, float size, float radius) {
        int[] face = Heads.face(nick);
        if (face == null || face.length < 64) {
            return false;
        }
        int side = 64;
        int[] big = new int[side * side];
        for (int row = 0; row < side; ++row) {
            for (int col = 0; col < side; ++col) {
                big[row * side + col] = face[row / 8 * 8 + col / 8];
            }
        }
        return Gfx.picture(canvas, "head." + nick.trim().toLowerCase(Locale.ROOT), big, side, side, x, y, size, radius);
    }

    public static String pick(String ... nicks) {
        for (String nick : nicks) {
            if (!Heads.usable(nick)) continue;
            return nick.trim();
        }
        return null;
    }

    static boolean usable(String nick) {
        if (nick == null) {
            return false;
        }
        String trimmed = nick.trim();
        if (trimmed.isEmpty() || trimmed.length() > 32 || trimmed.replace(".", "").isEmpty()) {
            return false;
        }
        for (int i = 0; i < trimmed.length(); ++i) {
            char c = trimmed.charAt(i);
            if (c >= ' ' && c != '\u007f' && "/\\?#%".indexOf(c) < 0) continue;
            return false;
        }
        return true;
    }

    static int[] face(String nick) {
        return Heads.face(nick, System.currentTimeMillis());
    }

    static synchronized int[] face(String nick, long now) {
        if (!Heads.usable(nick)) {
            return null;
        }
        final String name = nick.trim();
        final String key = name.toLowerCase(Locale.ROOT);
        int[] known = FACES.get(key);
        if (known == NONE) {
            Long failed = FAILED.get(key);
            if (failed != null && now - failed < 60000L) {
                return known;
            }
            FACES.remove(key);
            known = null;
        }
        if (known != null || LOADING.containsKey(key) || LOADING.size() >= 24) {
            return known;
        }
        LOADING.put(key, Boolean.TRUE);
        LOADER.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                int[] made = Heads.fetch(name);
                Class<Heads> clazz = Heads.class;
                synchronized (Heads.class) {
                    FACES.put(key, made == null ? NONE : made);
                    if (made == null) {
                        FAILED.put(key, System.currentTimeMillis());
                    } else {
                        FAILED.remove(key);
                    }
                    LOADING.remove(key);
                    // ** MonitorExit[var2_2] (shouldn't be in output)
                    return;
                }
            }
        });
        return null;
    }

    static String url(String nick) throws UnsupportedEncodingException {
        return ROOT + URLEncoder.encode(nick.trim(), "UTF-8").replace("+", "%20");
    }

    private static int[] steve() {
        int[] out = new int[64];
        for (int y = 0; y < 8; ++y) {
            for (int x = 0; x < 8; ++x) {
                char c = STEVE_ROWS[y].charAt(x);
                out[y * 8 + x] = c == 'H' ? -13688819 : (c == 'W' ? -1 : (c == 'E' ? -11912570 : (c == 'N' ? -7710651 : (c == 'M' ? -9815510 : -4684182))));
            }
        }
        return out;
    }

    /*
     * Exception decompiling
     */
    private static int[] fetch(String nick) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [3[TRYBLOCK]], but top level block is 6[TRYBLOCK]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    private static byte[] read(InputStream raw) throws IOException {
        try (InputStream in = raw;){
            int read;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            while ((read = in.read(buffer)) != -1) {
                if (out.size() + read > 65536) {
                    byte[] byArray = null;
                    return byArray;
                }
                out.write(buffer, 0, read);
            }
            byte[] byArray = out.toByteArray();
            return byArray;
        }
    }

    static int[] compose(BufferedImage skin) {
        if (skin.getWidth() < 64 || skin.getHeight() < 32) {
            return null;
        }
        int scale = skin.getWidth() / 64;
        int[] out = new int[64];
        for (int y = 0; y < 8; ++y) {
            for (int x = 0; x < 8; ++x) {
                int face = skin.getRGB((8 + x) * scale, (8 + y) * scale) | 0xFF000000;
                int hat = skin.getRGB((40 + x) * scale, (8 + y) * scale);
                out[y * 8 + x] = hat >>> 24 > 127 ? hat | 0xFF000000 : face;
            }
        }
        return out;
    }
}

