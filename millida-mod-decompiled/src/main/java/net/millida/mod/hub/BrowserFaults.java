/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.hub;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.hud.HudHooks;
import net.millida.core.platform.ModLogger;

final class BrowserFaults
implements Thread.UncaughtExceptionHandler {
    private static final int MAX_KINDS = 64;
    private static final String AWT_THREAD = "AWT-";
    private static final String[] BROWSER_CODE = new String[]{"org.cef.", "com.cinemamod.mcef.", "net.dimaskama.mcef.", "me.friwi.jcefmaven.", "net.millida.mod.hub.", "java.awt.", "javax.swing.", "sun.awt."};
    private final Thread.UncaughtExceptionHandler previous;
    private final Set<String> reported = ConcurrentHashMap.newKeySet();

    private BrowserFaults(Thread.UncaughtExceptionHandler previous) {
        this.previous = previous;
    }

    static synchronized void install() {
        Thread.UncaughtExceptionHandler current = Thread.getDefaultUncaughtExceptionHandler();
        if (current instanceof BrowserFaults) {
            return;
        }
        Thread.setDefaultUncaughtExceptionHandler(new BrowserFaults(current));
    }

    @Override
    public void uncaughtException(Thread thread, Throwable error) {
        ModLogger logger = HudHooks.logger();
        if (logger == null || !BrowserFaults.browserThread(thread, error)) {
            this.pass(thread, error);
            return;
        }
        String kind = BrowserFaults.kind(error);
        if (this.reported.contains(kind)) {
            return;
        }
        if (this.reported.size() >= 64) {
            this.pass(thread, error);
            return;
        }
        if (this.reported.add(kind)) {
            logger.warn("FabiClient: in-game browser error in thread \"" + thread.getName() + "\", later ones of this kind are not repeated\n" + BrowserFaults.trace(error));
        }
    }

    private void pass(Thread thread, Throwable error) {
        if (this.previous != null) {
            this.previous.uncaughtException(thread, error);
            return;
        }
        System.err.print("Exception in thread \"" + thread.getName() + "\" ");
        error.printStackTrace(System.err);
    }

    private static boolean browserThread(Thread thread, Throwable error) {
        if (thread.getName().startsWith(AWT_THREAD)) {
            return true;
        }
        Throwable cause = error;
        while (cause != null) {
            for (StackTraceElement frame : cause.getStackTrace()) {
                for (String prefix : BROWSER_CODE) {
                    if (!frame.getClassName().startsWith(prefix)) continue;
                    return true;
                }
            }
            cause = cause.getCause() == cause ? null : cause.getCause();
        }
        return false;
    }

    private static String kind(Throwable error) {
        StackTraceElement[] frames = error.getStackTrace();
        String origin = frames.length == 0 ? String.valueOf(error.getMessage()) : frames[0].toString();
        return error.getClass().getName() + "@" + origin;
    }

    private static String trace(Throwable error) {
        StringWriter text = new StringWriter();
        PrintWriter out = new PrintWriter(text);
        error.printStackTrace(out);
        out.flush();
        return text.toString();
    }
}

