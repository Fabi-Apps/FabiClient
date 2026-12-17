/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.core.hud.play.QuickPhrases;

public final class MacroScript {
    public static final char SEPARATOR = ';';
    public static final int MAX_STEPS = 20;
    public static final int MAX_LINE = 256;
    public static final long MIN_GAP_MILLIS = 500L;
    public static final long ACTION_GAP_MILLIS = 250L;
    public static final long MIN_WAIT_MILLIS = 100L;
    public static final long MAX_WAIT_MILLIS = 60000L;
    public static final long MIN_HOLD_MILLIS = 100L;
    public static final long MAX_HOLD_MILLIS = 10000L;
    public static final long JUMP_MILLIS = 100L;
    public static final long MAX_TOTAL_MILLIS = 300000L;
    public static final int HOTBAR_SLOTS = 9;
    public static final float MAX_PITCH = 90.0f;
    public static final float MAX_YAW = 360.0f;
    private static final double MILLIS_PER_SECOND = 1000.0;
    private static final int FLAGS = 66;
    private static final String NUMBER = "([0-9]+(?:[.,][0-9]+)?)";
    private static final String SIGNED = "([-+]?[0-9]+(?:[.,][0-9]+)?)";
    private static final String SECONDS = "\\s*(?:s|\u0441|\u0441\u0435\u043a)?";
    private static final Pattern WAIT_WORD = Pattern.compile("^(wait|\u0436\u0434\u0430\u0442\u044c|\u043f\u0430\u0443\u0437\u0430)\\s+(?=[0-9.,])", 66);
    private static final Pattern WAIT = Pattern.compile("^(?:wait|\u0436\u0434\u0430\u0442\u044c|\u043f\u0430\u0443\u0437\u0430)\\s+([0-9]+(?:[.,][0-9]+)?)\\s*(?:s|\u0441|\u0441\u0435\u043a)?$", 66);
    private static final Pattern DROP = Pattern.compile("^(?:drop|\u0432\u044b\u0431\u0440\u043e\u0441\u0438\u0442\u044c)(\\s+(?:all|\u0432\u0441\u0451|\u0432\u0441\u0435))?$", 66);
    private static final Pattern JUMP = Pattern.compile("^(?:jump|\u043f\u0440\u044b\u0436\u043e\u043a)$", 66);
    private static final Pattern USE = Pattern.compile("^(?:use|\u0438\u0441\u043f\u043e\u043b\u044c\u0437\u043e\u0432\u0430\u0442\u044c)$", 66);
    private static final Pattern ATTACK = Pattern.compile("^(?:attack|\u0430\u0442\u0430\u043a\u043e\u0432\u0430\u0442\u044c)$", 66);
    private static final Pattern SLOT_WORD = Pattern.compile("^(?:slot|\u0441\u043b\u043e\u0442)\\s+(?=[-+0-9.,])", 66);
    private static final Pattern SLOT = Pattern.compile("^(?:slot|\u0441\u043b\u043e\u0442)\\s+([0-9]+)$", 66);
    private static final Pattern SNEAK_WORD = Pattern.compile("^(?:sneak|\u043f\u0440\u0438\u0441\u0435\u0441\u0442\u044c)\\s+(?=[-+0-9.,])", 66);
    private static final Pattern SNEAK = Pattern.compile("^(?:sneak|\u043f\u0440\u0438\u0441\u0435\u0441\u0442\u044c)\\s+([0-9]+(?:[.,][0-9]+)?)\\s*(?:s|\u0441|\u0441\u0435\u043a)?$", 66);
    private static final Pattern WALK_WORD = Pattern.compile("^(?:walk|\u0438\u0434\u0442\u0438)\\s+(forward|back|left|right|\u0432\u043f\u0435\u0440\u0451\u0434|\u0432\u043f\u0435\u0440\u0435\u0434|\u043d\u0430\u0437\u0430\u0434|\u0432\u043b\u0435\u0432\u043e|\u0432\u043f\u0440\u0430\u0432\u043e)(?=\\s|$)", 66);
    private static final Pattern WALK = Pattern.compile("^(?:walk|\u0438\u0434\u0442\u0438)\\s+(forward|back|left|right|\u0432\u043f\u0435\u0440\u0451\u0434|\u0432\u043f\u0435\u0440\u0435\u0434|\u043d\u0430\u0437\u0430\u0434|\u0432\u043b\u0435\u0432\u043e|\u0432\u043f\u0440\u0430\u0432\u043e)\\s+([0-9]+(?:[.,][0-9]+)?)\\s*(?:s|\u0441|\u0441\u0435\u043a)?$", 66);
    private static final Pattern LOOK_WORD = Pattern.compile("^(?:look|\u0441\u043c\u043e\u0442\u0440\u0435\u0442\u044c)\\s+(?=[-+0-9.,])", 66);
    private static final Pattern LOOK = Pattern.compile("^(?:look|\u0441\u043c\u043e\u0442\u0440\u0435\u0442\u044c)\\s+([-+]?[0-9]+(?:[.,][0-9]+)?)\\s+([-+]?[0-9]+(?:[.,][0-9]+)?)$", 66);
    public final List<Step> steps;
    public final Problem problem;
    public final int at;
    public final long durationMillis;

    private MacroScript(List<Step> steps, Problem problem, int at, long durationMillis) {
        this.steps = steps;
        this.problem = problem;
        this.at = at;
        this.durationMillis = durationMillis;
    }

    private static MacroScript refused(Problem problem, int at) {
        return new MacroScript(Collections.emptyList(), problem, at, 0L);
    }

    public boolean runnable() {
        return this.problem == null;
    }

    public static MacroScript parse(String text) {
        ArrayList<Step> steps = new ArrayList<Step>();
        int doing = 0;
        for (String raw : MacroScript.split(text)) {
            String piece = raw.trim();
            if (piece.isEmpty()) continue;
            int number = steps.size() + 1;
            if (number > 20) {
                return MacroScript.refused(Problem.TOO_MANY_STEPS, 0);
            }
            if (!piece.startsWith("/")) {
                Object read = MacroScript.special(piece);
                if (read instanceof Problem) {
                    return MacroScript.refused((Problem)((Object)read), number);
                }
                if (read instanceof Step) {
                    Step step = (Step)read;
                    steps.add(step);
                    if (step.action == Action.WAIT) continue;
                    ++doing;
                    continue;
                }
            }
            if (piece.length() > 256) {
                return MacroScript.refused(Problem.LINE_TOO_LONG, number);
            }
            String line = QuickPhrases.line(piece);
            if (line == null) continue;
            steps.add(Step.send(line));
            ++doing;
        }
        if (doing == 0) {
            return MacroScript.refused(Problem.EMPTY, 0);
        }
        long duration = MacroScript.duration(steps);
        if (duration > 300000L) {
            return MacroScript.refused(Problem.TOO_LONG, 0);
        }
        return new MacroScript(Collections.unmodifiableList(steps), null, 0, duration);
    }

    private static Object special(String piece) {
        if (WAIT_WORD.matcher(piece).find()) {
            long millis = MacroScript.waitMillis(piece);
            return millis < 0L ? Problem.BAD_WAIT : Step.pause(millis);
        }
        Matcher drop = DROP.matcher(piece);
        if (drop.matches()) {
            return Step.act(drop.group(1) == null ? Action.DROP : Action.DROP_ALL);
        }
        if (JUMP.matcher(piece).matches()) {
            return Step.hold(Action.JUMP, 100L);
        }
        if (USE.matcher(piece).matches()) {
            return Step.act(Action.USE);
        }
        if (ATTACK.matcher(piece).matches()) {
            return Step.act(Action.ATTACK);
        }
        if (SLOT_WORD.matcher(piece).find()) {
            Matcher slot = SLOT.matcher(piece);
            int number = slot.matches() ? MacroScript.integer(slot.group(1)) : -1;
            return number < 1 || number > 9 ? Problem.BAD_SLOT : Step.slot(number - 1);
        }
        if (SNEAK_WORD.matcher(piece).find()) {
            Matcher sneak = SNEAK.matcher(piece);
            long millis = sneak.matches() ? MacroScript.holdMillis(sneak.group(1)) : -1L;
            return millis < 0L ? Problem.BAD_HOLD : Step.hold(Action.SNEAK, millis);
        }
        Matcher walkWord = WALK_WORD.matcher(piece);
        if (walkWord.find()) {
            Matcher walk = WALK.matcher(piece);
            long millis = walk.matches() ? MacroScript.holdMillis(walk.group(2)) : -1L;
            return millis < 0L ? Problem.BAD_HOLD : Step.hold(MacroScript.direction(walkWord.group(1)), millis);
        }
        if (LOOK_WORD.matcher(piece).find()) {
            Matcher look = LOOK.matcher(piece);
            if (!look.matches()) {
                return Problem.BAD_LOOK;
            }
            double yaw = MacroScript.number(look.group(1));
            double pitch = MacroScript.number(look.group(2));
            if (Double.isNaN(yaw) || Double.isNaN(pitch) || Math.abs(yaw) > 360.0 || Math.abs(pitch) > 90.0) {
                return Problem.BAD_LOOK;
            }
            return Step.look((float)yaw, (float)pitch);
        }
        return null;
    }

    private static Action direction(String word) {
        String lower = word.toLowerCase(Locale.ROOT);
        if ("back".equals(lower) || "\u043d\u0430\u0437\u0430\u0434".equals(lower)) {
            return Action.BACK;
        }
        if ("left".equals(lower) || "\u0432\u043b\u0435\u0432\u043e".equals(lower)) {
            return Action.LEFT;
        }
        if ("right".equals(lower) || "\u0432\u043f\u0440\u0430\u0432\u043e".equals(lower)) {
            return Action.RIGHT;
        }
        return Action.FORWARD;
    }

    private static List<String> split(String text) {
        ArrayList<String> pieces = new ArrayList<String>();
        if (text == null) {
            return pieces;
        }
        int start = 0;
        for (int i = 0; i < text.length(); ++i) {
            char character = text.charAt(i);
            if (character != ';' && character != '\n' && character != '\r') continue;
            pieces.add(text.substring(start, i));
            start = i + 1;
        }
        pieces.add(text.substring(start));
        return pieces;
    }

    static long waitMillis(String piece) {
        Matcher matcher = WAIT.matcher(piece.trim());
        if (!matcher.matches()) {
            return -1L;
        }
        long millis = MacroScript.millis(matcher.group(1));
        return millis < 100L || millis > 60000L ? -1L : millis;
    }

    private static long holdMillis(String seconds) {
        long millis = MacroScript.millis(seconds);
        return millis < 100L || millis > 10000L ? -1L : millis;
    }

    private static long millis(String seconds) {
        double value = MacroScript.number(seconds);
        return Double.isNaN(value) ? -1L : Math.round(value * 1000.0);
    }

    private static double number(String text) {
        try {
            return Double.parseDouble(text.replace(',', '.'));
        }
        catch (NumberFormatException unreadable) {
            return Double.NaN;
        }
    }

    private static int integer(String text) {
        try {
            return Integer.parseInt(text);
        }
        catch (NumberFormatException unreadable) {
            return -1;
        }
    }

    static long duration(List<Step> steps) {
        long time = 0L;
        long lastSent = -1L;
        long lastPressed = -1L;
        for (Step step : steps) {
            if (step.action == Action.WAIT || step.action.held()) {
                time += step.millis;
                continue;
            }
            if (step.sends()) {
                if (lastSent >= 0L) {
                    time = Math.max(time, lastSent + 500L);
                }
                lastSent = time;
                continue;
            }
            if (lastPressed >= 0L) {
                time = Math.max(time, lastPressed + 250L);
            }
            lastPressed = time;
        }
        return time;
    }

    public static enum Problem {
        EMPTY("macro.problem.empty"),
        TOO_MANY_STEPS("macro.problem.steps"),
        LINE_TOO_LONG("macro.problem.line"),
        BAD_WAIT("macro.problem.wait"),
        BAD_SLOT("macro.problem.slot"),
        BAD_HOLD("macro.problem.hold"),
        BAD_LOOK("macro.problem.look"),
        TOO_LONG("macro.problem.total");

        public final String key;

        private Problem(String key) {
            this.key = key;
        }
    }

    public static final class Step {
        public final Action action;
        public final String line;
        public final long millis;
        public final int slot;
        public final float yaw;
        public final float pitch;

        private Step(Action action, String line, long millis, int slot, float yaw, float pitch) {
            this.action = action;
            this.line = line;
            this.millis = millis;
            this.slot = slot;
            this.yaw = yaw;
            this.pitch = pitch;
        }

        static Step send(String line) {
            return new Step(Action.SAY, line, 0L, -1, 0.0f, 0.0f);
        }

        static Step pause(long millis) {
            return new Step(Action.WAIT, null, millis, -1, 0.0f, 0.0f);
        }

        static Step act(Action action) {
            return new Step(action, null, 0L, -1, 0.0f, 0.0f);
        }

        static Step hold(Action action, long millis) {
            return new Step(action, null, millis, -1, 0.0f, 0.0f);
        }

        static Step slot(int slot) {
            return new Step(Action.SLOT, null, 0L, slot, 0.0f, 0.0f);
        }

        static Step look(float yaw, float pitch) {
            return new Step(Action.LOOK, null, 0L, -1, yaw, pitch);
        }

        public boolean sends() {
            return this.action == Action.SAY;
        }
    }

    public static enum Action {
        SAY,
        WAIT,
        DROP,
        DROP_ALL,
        SLOT,
        USE,
        ATTACK,
        LOOK,
        JUMP,
        SNEAK,
        FORWARD,
        BACK,
        LEFT,
        RIGHT;


        public boolean held() {
            return this == JUMP || this == SNEAK || this == FORWARD || this == BACK || this == LEFT || this == RIGHT;
        }

        public boolean press() {
            return this == DROP || this == DROP_ALL || this == SLOT || this == USE || this == ATTACK || this == LOOK;
        }
    }
}

