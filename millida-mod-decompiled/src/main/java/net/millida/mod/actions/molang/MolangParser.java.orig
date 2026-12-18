/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.actions.molang;

import java.lang.runtime.SwitchBootstraps;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.millida.mod.actions.molang.Molang;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangMath;
import net.millida.mod.actions.molang.MolangScope;
import net.millida.mod.actions.molang.MolangVars;
import net.millida.mod.actions.molang.Node;
import net.millida.mod.actions.molang.Nodes;

final class MolangParser {
    private final String src;
    private final List<Tok> toks = new ArrayList<Tok>();
    private int pos;
    private int depth;
    private static final int MAX_DEPTH = 256;
    private static final MolangContext FOLD = new MolangContext(new MolangScope());

    private MolangParser(String src) {
        this.src = src;
        this.tokenize();
    }

    static Node parse(String src) {
        return new MolangParser(src).program();
    }

    private void tokenize() {
        String s = this.src;
        int i = 0;
        int n = s.length();
        while (i < n) {
            char ch = s.charAt(i);
            if (Character.isWhitespace(ch)) {
                ++i;
                continue;
            }
            if (Character.isDigit(ch) || ch == '.' && i + 1 < n && Character.isDigit(s.charAt(i + 1))) {
                int st = i;
                while (i < n && Character.isDigit(s.charAt(i))) {
                    ++i;
                }
                if (i < n && s.charAt(i) == '.') {
                    ++i;
                    while (i < n && Character.isDigit(s.charAt(i))) {
                        ++i;
                    }
                }
                if (i < n && (s.charAt(i) == 'e' || s.charAt(i) == 'E')) {
                    int save = i++;
                    if (i < n && (s.charAt(i) == '+' || s.charAt(i) == '-')) {
                        ++i;
                    }
                    if (i < n && Character.isDigit(s.charAt(i))) {
                        while (i < n && Character.isDigit(s.charAt(i))) {
                            ++i;
                        }
                    } else {
                        i = save;
                    }
                }
                String num = s.substring(st, i);
                if (!(i >= n || s.charAt(i) != 'f' && s.charAt(i) != 'F' || i + 1 < n && Character.isLetterOrDigit(s.charAt(i + 1)))) {
                    ++i;
                }
                this.toks.add(new Tok(T.NUM, num));
                continue;
            }
            if (ch == '\'') {
                int end = s.indexOf(39, i + 1);
                if (end < 0) {
                    throw this.error("unterminated string");
                }
                this.toks.add(new Tok(T.STR, s.substring(i + 1, end)));
                i = end + 1;
                continue;
            }
            if (!Character.isLetter(ch) && ch != '_') {
                String two;
                String string = two = i + 1 < n ? s.substring(i, i + 2) : "";
                if (!(two.equals("->") || two.equals("&&") || two.equals("||") || two.equals("==") || two.equals("!=") || two.equals("<=") || two.equals(">=") || two.equals("??"))) {
                    if ("-+*/%!?:=<>(){}[],;".indexOf(ch) < 0) {
                        throw this.error("bad character '" + ch + "'");
                    }
                    this.toks.add(new Tok(T.OP, String.valueOf(ch)));
                    ++i;
                    continue;
                }
                this.toks.add(new Tok(T.OP, two));
                i += 2;
                continue;
            }
            int st = i;
            while (i < n) {
                char c = s.charAt(i);
                if (Character.isLetterOrDigit(c) || c == '_') {
                    ++i;
                    continue;
                }
                if (c != '.' || i + 1 >= n || !Character.isLetter(s.charAt(i + 1)) && s.charAt(i + 1) != '_') break;
                ++i;
            }
            this.toks.add(new Tok(T.ID, s.substring(st, i)));
        }
        this.toks.add(new Tok(T.EOF, ""));
    }

    private Tok peek() {
        return this.toks.get(this.pos);
    }

    private Tok peek(int ahead) {
        return this.toks.get(Math.min(this.pos + ahead, this.toks.size() - 1));
    }

    private Tok next() {
        return this.toks.get(this.pos++);
    }

    private boolean isOp(Tok t, String op) {
        return t.type == T.OP && t.text.equals(op);
    }

    private boolean at(String op) {
        return this.isOp(this.peek(), op);
    }

    private void expect(String op) {
        Tok t = this.next();
        if (!this.isOp(t, op)) {
            throw this.error("expected '" + op + "' but found '" + t.text + "'");
        }
    }

    private IllegalArgumentException error(String msg) {
        return new IllegalArgumentException(msg + " in \"" + this.src + "\"");
    }

    private Node program() {
        List<Node> statements = this.statements(null);
        if (this.peek().type != T.EOF) {
            throw this.error("unexpected '" + this.peek().text + "'");
        }
        boolean simple = this.src.indexOf(59) < 0;
        return new Nodes.Program(statements, simple);
    }

    private List<Node> statements(String end) {
        ArrayList<Node> out = new ArrayList<Node>();
        while (true) {
            Tok t = this.peek();
            if (t.type == T.EOF || end != null && this.isOp(t, end)) {
                return out;
            }
            if (this.isOp(t, ";")) {
                this.next();
                continue;
            }
            out.add(this.statement());
            if (!this.at(";")) continue;
            this.next();
        }
    }

    private Node statement() {
        Tok t = this.peek();
        if (t.type == T.ID) {
            String low;
            switch (low = t.text.toLowerCase(Locale.ROOT)) {
                case "return": {
                    this.next();
                    return new Nodes.Return(this.expr());
                }
                case "break": {
                    this.next();
                    return new Nodes.Flow(2);
                }
                case "continue": {
                    this.next();
                    return new Nodes.Flow(3);
                }
                case "loop": {
                    if (!this.isOp(this.peek(1), "(")) break;
                    this.next();
                    this.expect("(");
                    Node count = this.expr();
                    this.expect(",");
                    Node body = this.expr();
                    this.expect(")");
                    return new Nodes.Loop(count, body);
                }
            }
        }
        return this.expr();
    }

    private Node expr() {
        if (++this.depth > 256) {
            throw new IllegalArgumentException("expression nested deeper than 256");
        }
        try {
            Node node = this.assignment();
            return node;
        }
        finally {
            --this.depth;
        }
    }

    private Node assignment() {
        Node left = this.ternary();
        if (this.at("=")) {
            this.next();
            Node rhs = this.expr();
            if (left instanceof Nodes.Var) {
                Nodes.Var v = (Nodes.Var)left;
                return new Nodes.Assign(v, rhs);
            }
            throw this.error("can only assign to variable.* or temp.*");
        }
        return left;
    }

    private Node ternary() {
        Node cond = this.binary(0);
        if (this.at("?")) {
            this.next();
            Node a = this.ternary();
            if (this.at(":")) {
                this.next();
                Node b = this.ternary();
                return MolangParser.fold(new Nodes.Ternary(cond, a, b));
            }
            return new Nodes.Ternary(cond, a, null);
        }
        return cond;
    }

    private static int prec(Tok t) {
        String var1;
        if (t.type != T.OP) {
            return -1;
        }
        return switch (var1 = t.text) {
            case "??" -> 3;
            case "||" -> 4;
            case "&&" -> 5;
            case "==", "!=" -> 6;
            case "<", "<=", ">", ">=" -> 7;
            case "+", "-" -> 8;
            case "*", "/", "%" -> 9;
            default -> -1;
        };
    }

    private Node binary(int minPrec) {
        Node left = this.unary();
        Tok t;
        int p;
        while ((p = MolangParser.prec(t = this.peek())) >= 0 && p >= minPrec) {
            String var6;
            this.next();
            Node right = this.binary(p + 1);
            left = MolangParser.fold(switch (var6 = t.text) {
                case "??" -> new Nodes.Coalesce(left, right);
                case "||" -> new Nodes.Or(left, right);
                case "&&" -> new Nodes.And(left, right);
                case "==" -> new Nodes.Eq(false, left, right);
                case "!=" -> new Nodes.Eq(true, left, right);
                case "<" -> new Nodes.Bin('<', left, right);
                case "<=" -> new Nodes.Bin('l', left, right);
                case ">" -> new Nodes.Bin('>', left, right);
                case ">=" -> new Nodes.Bin('g', left, right);
                default -> new Nodes.Bin(t.text.charAt(0), left, right);
            });
        }
        return left;
    }

    private Node unary() {
        if (++this.depth > 256) {
            throw new IllegalArgumentException("expression nested deeper than 256");
        }
        try {
            Node node = this.unaryAt();
            return node;
        }
        finally {
            --this.depth;
        }
    }

    private Node unaryAt() {
        if (this.at("!")) {
            this.next();
            return MolangParser.fold(new Nodes.Not(this.unary()));
        }
        if (this.at("-")) {
            Node node;
            this.next();
            Node x = this.unary();
            if (x instanceof Nodes.Const) {
                Nodes.Const k = (Nodes.Const)x;
                node = new Nodes.Const(-k.v);
            } else {
                node = new Nodes.Neg(x);
            }
            return node;
        }
        if (this.at("+")) {
            this.next();
            return this.unary();
        }
        return this.postfix();
    }

    /*
     * Unable to fully structure code
     * Could not resolve type clashes
     */
    private Node postfix() {
        x = this.primary();
        while (true) {
            block4: {
                if (this.at("->")) break block4;
                if (!this.at("[")) {
                    return x;
                }
                this.next();
                index = this.expr();
                this.expect("]");
                if (!(x instanceof Nodes.Str)) ** GOTO lbl-1000
                s = (Nodes.Str)x;
                if (s.s.startsWith("array.")) {
                    v0 /* !! */  = new Nodes.ArrayIndex(s.s, index);
                } else lbl-1000:
                // 2 sources

                {
                    v0 /* !! */  = new Nodes.Const(0.0);
                }
                x = v0 /* !! */ ;
                continue;
            }
            this.next();
            x = new Nodes.Arrow(x, this.primary());
        }
    }

    private Node primary() {
        Tok t = this.next();
        switch (t.type.ordinal()) {
            case 0: {
                try {
                    return new Nodes.Const(Double.parseDouble(t.text));
                }
                catch (NumberFormatException var3) {
                    throw this.error("bad number '" + t.text + "'");
                }
            }
            case 1: {
                return new Nodes.Str(t.text);
            }
            case 2: {
                return this.identifier(MolangParser.normalize(t.text));
            }
            case 3: {
                if (t.text.equals("(")) {
                    Node e = this.expr();
                    this.expect(")");
                    return e;
                }
                if (t.text.equals("{")) {
                    List<Node> body = this.statements("}");
                    this.expect("}");
                    return new Nodes.Block(body);
                }
                throw this.error("unexpected '" + t.text + "'");
            }
        }
        throw this.error("unexpected end of expression");
    }

    static String normalize(String raw) {
        String v = raw.toLowerCase(Locale.ROOT);
        if (v.startsWith("query.")) {
            return "q." + v.substring(6);
        }
        if (v.startsWith("variable.")) {
            return "v." + v.substring(9);
        }
        if (v.startsWith("temp.")) {
            return "t." + v.substring(5);
        }
        return v.startsWith("context.") ? "c." + v.substring(8) : v;
    }

    private Node[] args() {
        this.expect("(");
        ArrayList<Node> args = new ArrayList<Node>();
        if (!this.at(")")) {
            while (true) {
                args.add(this.expr());
                if (!this.at(",")) break;
                this.next();
            }
        }
        this.expect(")");
        return args.toArray(new Node[0]);
    }

    private Node identifier(String name) {
        boolean call = this.at("(");
        switch (name) {
            case "true": {
                return new Nodes.Const(1.0);
            }
            case "false": {
                return new Nodes.Const(0.0);
            }
            case "this": {
                return new Nodes.This();
            }
        }
        if (name.startsWith("q.")) {
            return new Nodes.Query(name.substring(2), call ? this.args() : new Node[]{});
        }
        if (name.startsWith("math.")) {
            Node[] args;
            String fn = name.substring(5);
            Node[] nodeArray = args = call ? this.args() : new Node[]{};
            if (!fn.equals("pi") && !fn.equals("e")) {
                MolangMath.Fn f = MolangMath.get(fn, args.length);
                if (f == null) {
                    Molang.warn("unknown function 'math." + fn + "' (reads 0) in \"" + this.src + "\"");
                    return new Nodes.Const(0.0);
                }
                Nodes.MathCall node = new Nodes.MathCall(fn, f, args);
                return MolangParser.foldCall(node, fn);
            }
            return new Nodes.Const(fn.equals("pi") ? Math.PI : Math.E);
        }
        if (call) {
            this.args();
            Molang.warn("unknown function '" + name + "' (reads 0) in \"" + this.src + "\"");
            return new Nodes.Const(0.0);
        }
        if (name.startsWith("v.")) {
            return new Nodes.Var(false, MolangVars.id(name.substring(2)));
        }
        if (name.startsWith("t.")) {
            return new Nodes.Var(true, MolangVars.id(name.substring(2)));
        }
        if (name.startsWith("c.")) {
            return new Nodes.ContextVar(name.substring(2));
        }
        if (!(name.startsWith("geometry.") || name.startsWith("texture.") || name.startsWith("material.") || name.startsWith("array."))) {
            Molang.warn("unknown identifier '" + name + "' (reads 0) in \"" + this.src + "\"");
            return new Nodes.Const(0.0);
        }
        return new Nodes.Str(name);
    }

    private static Node fold(Node n) {
        boolean constant;
        Node node = n;
        Objects.requireNonNull(node);
        Node node2 = node;
        int n2 = 0;
        switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{Nodes.Bin.class, Nodes.Eq.class, Nodes.And.class, Nodes.Or.class, Nodes.Not.class, Nodes.Ternary.class}, (Object)node2, n2)) {
            case 0: {
                boolean bl;
                Nodes.Bin b = (Nodes.Bin)node2;
                if (b.a.isConstant() && b.b.isConstant() && !b.a.stringy() && !b.b.stringy()) {
                    bl = true;
                    break;
                }
                bl = false;
                break;
            }
            case 1: {
                boolean bl;
                Nodes.Eq e = (Nodes.Eq)node2;
                if (e.a.isConstant() && e.b.isConstant()) {
                    bl = true;
                    break;
                }
                bl = false;
                break;
            }
            case 2: {
                boolean bl;
                Nodes.And a = (Nodes.And)node2;
                if (a.a.isConstant() && a.b.isConstant()) {
                    bl = true;
                    break;
                }
                bl = false;
                break;
            }
            case 3: {
                boolean bl;
                Nodes.Or o = (Nodes.Or)node2;
                if (o.a.isConstant() && o.b.isConstant()) {
                    bl = true;
                    break;
                }
                bl = false;
                break;
            }
            case 4: {
                Nodes.Not x = (Nodes.Not)node2;
                boolean bl = x.x.isConstant();
                break;
            }
            case 5: {
                boolean bl;
                Nodes.Ternary t = (Nodes.Ternary)node2;
                if (t.cond.isConstant() && !t.cond.stringy()) {
                    bl = true;
                    break;
                }
                bl = false;
                break;
            }
            default: {
                boolean bl = constant = false;
            }
        }
        if (!constant) {
            return n;
        }
        if (n instanceof Nodes.Ternary) {
            Nodes.Ternary t = (Nodes.Ternary)n;
            Node chosen = Nodes.truthy(t.cond.eval(FOLD)) ? t.a : t.b;
            return chosen != null ? chosen : new Nodes.Const(0.0);
        }
        return new Nodes.Const(n.eval(FOLD));
    }

    private static Node foldCall(Nodes.MathCall call, String fn) {
        if (!fn.startsWith("random") && !fn.startsWith("die_roll")) {
            for (Node a : call.args) {
                if (a.isConstant() && !a.stringy()) continue;
                return call;
            }
            return new Nodes.Const(call.eval(FOLD));
        }
        return call;
    }

    private record Tok(T type, String text) {
    }

    private static enum T {
        NUM,
        STR,
        ID,
        OP,
        EOF;

    }
}

