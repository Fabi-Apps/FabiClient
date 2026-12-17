/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods;

import java.util.ArrayList;
import java.util.Locale;

final class Versions {
    private Versions() {
    }

    static Boolean matches(String range, String version) {
        if (range == null || version == null) {
            return null;
        }
        String trimmed = range.trim();
        if (trimmed.isEmpty() || trimmed.equals("*")) {
            return Boolean.TRUE;
        }
        if (Versions.parse(version, false) == null) {
            return null;
        }
        char first = trimmed.charAt(0);
        return first == '[' || first == '(' ? Versions.maven(trimmed, version) : Versions.predicates(trimmed, version);
    }

    static int compare(String a, String b) {
        int[] left = Versions.parse(a, false);
        int[] right = Versions.parse(b, false);
        if (left == null || right == null) {
            return 0;
        }
        return Versions.compare(left, right);
    }

    static int[] parse(String raw, boolean wildcards) {
        int cut;
        if (raw == null) {
            return null;
        }
        String text = raw.trim().toLowerCase(Locale.ROOT);
        if (text.startsWith("v")) {
            text = text.substring(1);
        }
        if ((cut = Versions.firstOf(text, '-', '+')) >= 0) {
            text = text.substring(0, cut);
        }
        if (text.isEmpty()) {
            return null;
        }
        String[] parts = text.split("\\.", -1);
        int[] out = new int[parts.length];
        for (int i = 0; i < parts.length; ++i) {
            String part = parts[i];
            if (wildcards && (part.equals("x") || part.equals("*"))) {
                out[i] = -1;
                continue;
            }
            if (part.matches("[0-9]{1,9}")) {
                out[i] = Integer.parseInt(part);
                continue;
            }
            return null;
        }
        return out;
    }

    private static int firstOf(String text, char a, char b) {
        int i = text.indexOf(a);
        int j = text.indexOf(b);
        return i < 0 ? j : (j < 0 ? i : Math.min(i, j));
    }

    private static int compare(int[] left, int[] right) {
        for (int i = 0; i < Math.max(left.length, right.length); ++i) {
            int r;
            int l = i < left.length ? left[i] : 0;
            int n = r = i < right.length ? right[i] : 0;
            if (l == r) continue;
            return l < r ? -1 : 1;
        }
        return 0;
    }

    private static Boolean maven(String range, String version) {
        ArrayList<String> groups = new ArrayList<String>();
        int start = -1;
        for (int i = 0; i < range.length(); ++i) {
            char c = range.charAt(i);
            if (c == '[' || c == '(') {
                start = i;
                continue;
            }
            if (c != ']' && c != ')' || start < 0) continue;
            groups.add(range.substring(start, i + 1));
            start = -1;
        }
        if (groups.isEmpty()) {
            return null;
        }
        int[] v = Versions.parse(version, false);
        boolean known = true;
        for (String group : groups) {
            Boolean one = Versions.mavenGroup(group, v);
            if (Boolean.TRUE.equals(one)) {
                return Boolean.TRUE;
            }
            known &= one != null;
        }
        return known ? Boolean.FALSE : null;
    }

    private static Boolean mavenGroup(String group, int[] v) {
        int c;
        int[] bound;
        boolean lowInclusive = group.charAt(0) == '[';
        boolean highInclusive = group.charAt(group.length() - 1) == ']';
        String body = group.substring(1, group.length() - 1);
        int comma = body.indexOf(44);
        if (comma < 0) {
            int[] exact = Versions.parse(body, false);
            return exact == null ? null : Boolean.valueOf(Versions.compare(v, exact) == 0);
        }
        String low = body.substring(0, comma).trim();
        String high = body.substring(comma + 1).trim();
        if (!low.isEmpty()) {
            bound = Versions.parse(low, false);
            if (bound == null) {
                return null;
            }
            c = Versions.compare(v, bound);
            if (c < 0 || c == 0 && !lowInclusive) {
                return Boolean.FALSE;
            }
        }
        if (!high.isEmpty()) {
            bound = Versions.parse(high, false);
            if (bound == null) {
                return null;
            }
            c = Versions.compare(v, bound);
            if (c > 0 || c == 0 && !highInclusive) {
                return Boolean.FALSE;
            }
        }
        return Boolean.TRUE;
    }

    private static Boolean predicates(String range, String version) {
        int[] v = Versions.parse(version, false);
        boolean known = true;
        for (String alternative : range.split("\\|\\|")) {
            Boolean all = Boolean.TRUE;
            for (String term : alternative.trim().split("\\s+")) {
                if (term.isEmpty()) continue;
                Boolean one = Versions.term(term, v);
                if (Boolean.FALSE.equals(one)) {
                    all = Boolean.FALSE;
                    break;
                }
                if (one != null) continue;
                all = null;
            }
            if (Boolean.TRUE.equals(all)) {
                return Boolean.TRUE;
            }
            known &= all != null;
        }
        return known ? Boolean.FALSE : null;
    }

    private static Boolean term(String term, int[] v) {
        int[] bound;
        if (term.equals("*")) {
            return Boolean.TRUE;
        }
        String op = "";
        for (String candidate : new String[]{">=", "<=", ">", "<", "=", "~", "^"}) {
            if (!term.startsWith(candidate)) continue;
            op = candidate;
            break;
        }
        if ((bound = Versions.parse(term.substring(op.length()), op.isEmpty() || op.equals("="))) == null) {
            return null;
        }
        if (op.equals(">=")) {
            return Versions.compare(v, bound) >= 0;
        }
        if (op.equals("<=")) {
            return Versions.compare(v, bound) <= 0;
        }
        if (op.equals(">")) {
            return Versions.compare(v, bound) > 0;
        }
        if (op.equals("<")) {
            return Versions.compare(v, bound) < 0;
        }
        if (op.equals("~")) {
            return Versions.compare(v, bound) >= 0 && Versions.compare(v, Versions.bump(bound, Math.min(1, bound.length - 1))) < 0;
        }
        if (op.equals("^")) {
            return Versions.compare(v, bound) >= 0 && Versions.compare(v, Versions.bump(bound, 0)) < 0;
        }
        return Versions.wildcard(bound, v);
    }

    private static int[] bump(int[] bound, int index) {
        int[] out = new int[index + 1];
        System.arraycopy(bound, 0, out, 0, index);
        out[index] = bound[index] + 1;
        return out;
    }

    private static boolean wildcard(int[] pattern, int[] v) {
        for (int i = 0; i < Math.max(pattern.length, v.length); ++i) {
            int actual;
            int p;
            int n = p = i < pattern.length ? pattern[i] : 0;
            if (p == -1) {
                return true;
            }
            int n2 = actual = i < v.length ? v[i] : 0;
            if (p == actual) continue;
            return false;
        }
        return true;
    }
}

