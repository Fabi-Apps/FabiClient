/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.milli;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.regex.Pattern;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleState;
import net.millida.core.i18n.Lang;
import net.millida.core.milli.MilliApi;
import net.millida.core.milli.MilliCatalog;
import net.millida.core.milli.MilliGame;
import net.millida.core.platform.ModLogger;

public final class MilliHooks {
    static final long CRASH_FRESH_MILLIS = 604800000L;
    static final Pattern ABOUT_CRASH = Pattern.compile("(?iu).*(\u0432\u044b\u043b\u0435\u0442|\u043a\u0440\u0430\u0448|\u043a\u0440\u044d\u0448|\u0443\u043f\u0430\u043b[\u0430\u0438]? \u0438\u0433\u0440|crash|\u0437\u0430\u043a\u0440\u044b\u0432\u0430).*");
    private static volatile MilliApi api;
    private static volatile Executor executor;
    private static volatile ModLogger log;
    private static volatile String[] client;
    private static volatile Path gameDir;
    private static volatile MilliApi.Status status;
    private static volatile boolean statusAsked;
    private static volatile MilliCatalog catalog;

    private MilliHooks() {
    }

    public static void start(MilliApi.Transport transport, Executor background, ModLogger logger, String mc, String loader, String mod, Path game) {
        api = new MilliApi(transport);
        executor = background;
        log = logger;
        client = new String[]{mc == null ? "" : mc, loader == null ? "" : loader, mod == null ? "" : mod};
        gameDir = game;
    }

    public static boolean started() {
        return api != null;
    }

    public static MilliApi.Status status() {
        final MilliApi current = api;
        Executor run = executor;
        if (current != null && run != null && !statusAsked) {
            statusAsked = true;
            run.execute(new Runnable(){

                @Override
                public void run() {
                    try {
                        MilliApi.Status known = current.status();
                        if (known != null) {
                            status = known;
                        } else {
                            statusAsked = false;
                        }
                    }
                    catch (RuntimeException failed) {
                        statusAsked = false;
                        MilliHooks.warn("status: " + failed);
                    }
                }
            });
        }
        return status;
    }

    public static boolean askable() {
        MilliApi.Status known = status;
        return api != null && (known == null || known.enabled);
    }

    public static Pending ask(String text, List<String[]> history) {
        final Pending pending = new Pending();
        final MilliApi current = api;
        Executor run = executor;
        final Hud hud = HudHooks.hud();
        if (current == null || run == null || hud == null) {
            pending.outcome = MilliApi.Outcome.failed(MilliApi.Failure.FAILED, "milli is not started");
            return pending;
        }
        final MilliGame game = new MilliGame(hud);
        final String body = MilliHooks.body(hud, game, text, history);
        run.execute(new Runnable(){

            @Override
            public void run() {
                MilliApi.Outcome outcome;
                try {
                    outcome = current.ask(body, MilliHooks.catalog(hud), game);
                }
                catch (Throwable failed) {
                    outcome = MilliApi.Outcome.failed(MilliApi.Failure.FAILED, failed.toString());
                }
                if (outcome.failure != null) {
                    MilliHooks.warn("ask failed: " + (Object)((Object)outcome.failure) + " " + outcome.detail);
                } else if (!outcome.answer.dropped.isEmpty()) {
                    MilliHooks.warn("dropped from the answer: " + outcome.answer.dropped);
                }
                if (outcome.answer != null && outcome.answer.left >= 0 && status != null) {
                    MilliApi.Status was = status;
                    status = new MilliApi.Status(was.enabled, was.plus, outcome.answer.left, outcome.answer.limit > 0 ? outcome.answer.limit : was.limit, was.resetAt);
                } else if (outcome.failure == MilliApi.Failure.LIMIT && status != null) {
                    MilliApi.Status was = status;
                    status = new MilliApi.Status(was.enabled, was.plus, 0, was.limit, outcome.detail);
                }
                pending.outcome = outcome;
            }
        });
        return pending;
    }

    static synchronized MilliCatalog catalog(Hud hud) {
        MilliCatalog known = catalog;
        if (known == null) {
            ArrayList<HudModule> listed = new ArrayList<HudModule>();
            for (HudModule module : hud.registry().modules()) {
                if (!hud.listed(module) || "milli".equals(module.id())) continue;
                listed.add(module);
            }
            catalog = known = MilliCatalog.of(listed);
        }
        return known;
    }

    static String body(Hud hud, MilliGame game, String text, List<String[]> history) {
        int from;
        HudSnapshot snapshot;
        String crash;
        LinkedHashMap<String, Object> root = new LinkedHashMap<String, Object>();
        String question = text.length() > 500 ? text.substring(0, 500) : text;
        root.put("text", question);
        root.put("lang", Lang.code());
        LinkedHashMap<String, String> about = new LinkedHashMap<String, String>();
        about.put("mc", client[0]);
        about.put("loader", client[1]);
        about.put("mod", client[2]);
        root.put("client", about);
        root.put("catalog", MilliHooks.catalog((Hud)hud).hash);
        root.put("state", MilliHooks.state(hud, game));
        root.put("pc", MilliHooks.pc(hud));
        String string = crash = ABOUT_CRASH.matcher(question).matches() ? MilliHooks.crash() : null;
        if (crash != null) {
            root.put("crash", crash);
        }
        if ((snapshot = hud.game()) != null && snapshot.inWorld) {
            LinkedHashMap<String, String> where = new LinkedHashMap<String, String>();
            HudHooks.Sources sources = HudHooks.sources();
            String server = sources == null ? null : sources.serverAddress();
            where.put("server", server == null ? "" : server);
            where.put("dim", snapshot.dimension == null ? "" : snapshot.dimension);
            root.put("game", where);
        }
        ArrayList past = new ArrayList();
        for (int i = from = Math.max(0, history.size() - 6); i < history.size(); ++i) {
            LinkedHashMap<String, String> pair = new LinkedHashMap<String, String>();
            pair.put("q", history.get(i)[0]);
            pair.put("a", history.get(i)[1]);
            past.add(pair);
        }
        if (!past.isEmpty()) {
            root.put("history", past);
        }
        return MilliCatalog.canonical(root);
    }

    private static Map<String, Object> state(Hud hud, MilliGame game) {
        LinkedHashMap modules = new LinkedHashMap();
        for (HudModule module : hud.registry().modules()) {
            ModuleState state = hud.state(module.id());
            if (state == null || !hud.listed(module) || "milli".equals(module.id())) continue;
            LinkedHashMap<String, Serializable> entry = new LinkedHashMap<String, Serializable>();
            entry.put("on", Boolean.valueOf(state.enabled()));
            LinkedHashMap<String, Object> opts = new LinkedHashMap<String, Object>();
            for (HudOption option : module.options()) {
                Object value;
                Object plain = MilliHooks.plain(option, value = state.get(option.id));
                if (plain == null || value == null || value.equals(option.defaultValue())) continue;
                opts.put(option.id, plain);
            }
            if (!opts.isEmpty()) {
                entry.put("opts", opts);
            }
            modules.put(module.id(), entry);
        }
        LinkedHashMap<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("modules", modules);
        out.put("binds", game.glfw() ? new LinkedHashMap<String, String>(game.binds()) : new LinkedHashMap());
        return out;
    }

    static Object plain(HudOption option, Object value) {
        if (option instanceof HudOption.Toggle || option instanceof HudOption.Range || option instanceof HudOption.Choice) {
            return value;
        }
        if (option instanceof HudOption.Color && value instanceof Integer) {
            return String.format(Locale.ROOT, "#%08X", (int)((Integer)value));
        }
        if (option instanceof HudOption.Key && value instanceof String) {
            String key = (String)value;
            return key.isEmpty() || "glfw".equals(KeyBinding.space(key)) ? key : null;
        }
        return null;
    }

    private static Map<String, Object> pc(Hud hud) {
        Runtime runtime = Runtime.getRuntime();
        LinkedHashMap<String, Object> out = new LinkedHashMap<String, Object>();
        out.put("fps", hud.fps());
        out.put("ramMb", (runtime.totalMemory() - runtime.freeMemory()) / 0x100000L);
        out.put("maxMemMb", runtime.maxMemory() / 0x100000L);
        out.put("cores", runtime.availableProcessors());
        return out;
    }

    static String crash() {
        String string;
        File[] reports;
        Path game = gameDir;
        File folder = game == null ? null : game.resolve("crash-reports").toFile();
        File[] fileArray = reports = folder == null ? null : folder.listFiles();
        if (reports == null) {
            return null;
        }
        File newest = null;
        for (File report : reports) {
            if (!report.isFile() || !report.getName().endsWith(".txt") || newest != null && report.lastModified() <= newest.lastModified()) continue;
            newest = report;
        }
        if (newest == null || System.currentTimeMillis() - newest.lastModified() > 604800000L) {
            return null;
        }
        RandomAccessFile file = new RandomAccessFile(newest, "r");
        try {
            long length = file.length();
            int take = (int)Math.min(length, 16384L);
            byte[] bytes = new byte[take];
            file.seek(length - (long)take);
            file.readFully(bytes);
            String text = new String(bytes, StandardCharsets.UTF_8);
            while (text.getBytes(StandardCharsets.UTF_8).length > 16384) {
                text = text.substring(1);
            }
            string = text;
        }
        catch (Throwable throwable) {
            try {
                try {
                    file.close();
                }
                catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
                throw throwable;
            }
            catch (IOException unreadable) {
                MilliHooks.warn("crash report unreadable: " + unreadable);
                return null;
            }
        }
        file.close();
        return string;
    }

    static void warn(String message) {
        ModLogger logger = log;
        if (logger != null) {
            logger.warn("Milli: " + message);
        }
    }

    static {
        client = new String[]{"", "", ""};
    }

    public static final class Pending {
        private volatile MilliApi.Outcome outcome;

        public MilliApi.Outcome outcome() {
            return this.outcome;
        }

        public boolean done() {
            return this.outcome != null;
        }
    }
}

