/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.play.CommandGuard;
import net.millida.core.hud.play.MacroScript;
import net.millida.core.hud.play.QuickPhrases;
import net.millida.core.i18n.Lang;

public final class MacroRunner {
    public static final int MAX_MACROS = 50;
    public static final int LEGACY_SLOTS = 6;
    public static final int NAME_LENGTH = 32;
    public static final int SCRIPT_LENGTH = 1024;
    public static final String LIST = "list";
    public static final String KEY = "key";
    public static final String NAME = "name";
    public static final String STEPS = "steps";
    public static final String LEGACY_STEPS = "script";
    private static final MacroRunner CLIENT = new MacroRunner();
    public static final Guard COMMAND_SAFE = new Guard(){

        @Override
        public boolean blocks(String line) {
            CommandGuard.Kind kind = CommandGuard.kind(line);
            Hud hud = HudHooks.hud();
            return kind != null && hud != null && hud.active("command_safe") && hud.state("command_safe").bool(kind.option);
        }
    };
    private MacroScript script;
    private int slot = -1;
    private String name;
    private int next;
    private long startedAt;
    private long dueAt;
    private long lastSentAt;
    private boolean sentAny;
    private long lastPressedAt;
    private boolean pressedAny;
    private MacroScript.Action holding;
    private long holdUntil;
    private boolean bound;
    private Object session;
    private String notice;

    public static MacroRunner client() {
        return CLIENT;
    }

    public static String title(int slot, String name) {
        String clean = QuickPhrases.line(name);
        return clean == null ? Lang.tr("macro.default_name", slot + 1) : clean;
    }

    public static MacroScript.Step tick(long now, Object session, boolean blocked) {
        return CLIENT.take(now, session, HudHooks.active("macros"), blocked, COMMAND_SAFE);
    }

    public synchronized void press(int slot, String name, String text, long now) {
        String title = MacroRunner.title(slot, name);
        if (this.script != null) {
            String string = this.notice = this.slot == slot ? Lang.tr("macro.stopped", this.name) : Lang.tr("macro.busy", this.name);
            if (this.slot == slot) {
                this.finish();
            }
            return;
        }
        MacroScript parsed = MacroScript.parse(text);
        if (!parsed.runnable()) {
            this.notice = Lang.tr("macro.refused", title, Lang.tr(parsed.problem.key, parsed.at));
            return;
        }
        this.script = parsed;
        this.slot = slot;
        this.name = title;
        this.next = 0;
        this.startedAt = now;
        this.dueAt = now;
        this.sentAny = false;
        this.pressedAny = false;
        this.holding = null;
        this.bound = false;
        this.session = null;
        this.notice = Lang.tr("macro.started", title);
    }

    public synchronized MacroScript.Step take(long now, Object session, boolean allowed, boolean blocked, Guard guard) {
        if (this.script == null) {
            return null;
        }
        if (!this.bound) {
            this.bound = true;
            this.session = session;
        }
        if (!allowed || session == null || session != this.session || now < this.startedAt) {
            this.finish();
            return null;
        }
        if (now - this.startedAt > 300500L) {
            this.notice = Lang.tr("macro.stopped", this.name);
            this.finish();
            return null;
        }
        if (this.holding != null) {
            if (now < this.holdUntil) {
                return null;
            }
            this.holding = null;
            this.dueAt = now;
            ++this.next;
        }
        while (this.next < this.script.steps.size()) {
            if (now < this.dueAt) {
                return null;
            }
            MacroScript.Step step = this.script.steps.get(this.next);
            if (step.action == MacroScript.Action.WAIT) {
                this.dueAt += step.millis;
                ++this.next;
                continue;
            }
            if (step.action.held()) {
                if (blocked) {
                    return null;
                }
                this.holding = step.action;
                this.holdUntil = now + step.millis;
                return null;
            }
            if (step.sends()) {
                if (this.sentAny && now < this.lastSentAt + 500L) {
                    return null;
                }
                if (guard != null && guard.blocks(step.line)) {
                    this.notice = Lang.tr("macro.guarded", this.name, CommandGuard.root(step.line));
                    this.finish();
                    return null;
                }
                this.sentAny = true;
                this.lastSentAt = now;
            } else {
                if (blocked || this.pressedAny && now < this.lastPressedAt + 250L) {
                    return null;
                }
                this.pressedAny = true;
                this.lastPressedAt = now;
            }
            ++this.next;
            this.dueAt = now;
            if (this.next >= this.script.steps.size()) {
                this.finish();
            }
            return step;
        }
        this.finish();
        return null;
    }

    public synchronized MacroScript.Action held() {
        return this.script == null ? null : this.holding;
    }

    public synchronized String notice() {
        String out = this.notice;
        this.notice = null;
        return out;
    }

    public synchronized boolean running() {
        return this.script != null;
    }

    public synchronized int runningSlot() {
        return this.script == null ? -1 : this.slot;
    }

    public synchronized void cancel() {
        this.finish();
    }

    private void finish() {
        this.script = null;
        this.slot = -1;
        this.name = null;
        this.session = null;
        this.bound = false;
        this.holding = null;
    }

    public static interface Guard {
        public boolean blocks(String var1);
    }
}

