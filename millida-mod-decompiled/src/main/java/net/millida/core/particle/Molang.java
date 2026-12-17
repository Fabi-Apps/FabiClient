/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.particle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class Molang {
    public static final Vars NO_VARS = new Vars(){

        @Override
        public float value(String name) {
            return 0.0f;
        }
    };
    static final Set<String> KNOWN = new HashSet<String>(Arrays.asList("random", "round", "floor", "ceil", "abs", "sqrt", "sin", "cos", "min", "max", "clamp", "mod", "pow", "lerp"));

    private Molang() {
    }

    public static Expr constant(final float value) {
        return new Expr(){

            @Override
            public float eval(Vars vars) {
                return value;
            }
        };
    }

    public static Expr parse(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return Molang.constant(Float.parseFloat(trimmed));
        }
        catch (NumberFormatException numberFormatException) {
            try {
                Parser parser = new Parser(trimmed.toLowerCase(Locale.ROOT));
                Expr expr = parser.expression();
                parser.skipSpace();
                return parser.done() ? expr : null;
            }
            catch (RuntimeException e) {
                return null;
            }
        }
    }

    static Expr binary(final Expr left, final Expr right, final char operator) {
        return new Expr(){

            @Override
            public float eval(Vars vars) {
                float a = left.eval(vars);
                float b = right.eval(vars);
                switch (operator) {
                    case '+': {
                        return a + b;
                    }
                    case '-': {
                        return a - b;
                    }
                    case '*': {
                        return a * b;
                    }
                }
                return b == 0.0f ? 0.0f : a / b;
            }
        };
    }

    static Expr function(String name, final List<Expr> args) {
        String call;
        String string = call = name.startsWith("math.") ? name.substring("math.".length()) : name;
        if (!KNOWN.contains(call)) {
            throw new IllegalArgumentException("unknown function " + name);
        }
        return new Expr(){

            @Override
            public float eval(Vars vars) {
                float c;
                float a = args.size() > 0 ? ((Expr)args.get(0)).eval(vars) : 0.0f;
                float b = args.size() > 1 ? ((Expr)args.get(1)).eval(vars) : 0.0f;
                float f = c = args.size() > 2 ? ((Expr)args.get(2)).eval(vars) : 0.0f;
                if (call.equals("random")) {
                    return args.isEmpty() ? (float)Math.random() : a + (float)Math.random() * (b - a);
                }
                if (call.equals("round")) {
                    return Math.round(a);
                }
                if (call.equals("floor")) {
                    return (float)Math.floor(a);
                }
                if (call.equals("ceil")) {
                    return (float)Math.ceil(a);
                }
                if (call.equals("abs")) {
                    return Math.abs(a);
                }
                if (call.equals("sqrt")) {
                    return (float)Math.sqrt(Math.max(0.0f, a));
                }
                if (call.equals("sin")) {
                    return (float)Math.sin(Math.toRadians(a));
                }
                if (call.equals("cos")) {
                    return (float)Math.cos(Math.toRadians(a));
                }
                if (call.equals("min")) {
                    return Math.min(a, b);
                }
                if (call.equals("max")) {
                    return Math.max(a, b);
                }
                if (call.equals("clamp")) {
                    return Math.max(b, Math.min(c, a));
                }
                if (call.equals("mod")) {
                    return b == 0.0f ? 0.0f : a % b;
                }
                if (call.equals("pow")) {
                    return (float)Math.pow(a, b);
                }
                return a + (b - a) * c;
            }
        };
    }

    public static interface Expr {
        public float eval(Vars var1);
    }

    static final class Parser {
        private final String text;
        private int at;

        Parser(String text) {
            this.text = text;
        }

        boolean done() {
            return this.at >= this.text.length();
        }

        void skipSpace() {
            while (this.at < this.text.length() && Character.isWhitespace(this.text.charAt(this.at))) {
                ++this.at;
            }
        }

        Expr expression() {
            Expr left = this.term();
            while (true) {
                this.skipSpace();
                if (this.eat('+')) {
                    left = Molang.binary(left, this.term(), '+');
                    continue;
                }
                if (!this.eat('-')) break;
                left = Molang.binary(left, this.term(), '-');
            }
            return left;
        }

        Expr term() {
            Expr left = this.unary();
            while (true) {
                this.skipSpace();
                if (this.eat('*')) {
                    left = Molang.binary(left, this.unary(), '*');
                    continue;
                }
                if (!this.eat('/')) break;
                left = Molang.binary(left, this.unary(), '/');
            }
            return left;
        }

        Expr unary() {
            this.skipSpace();
            if (this.eat('-')) {
                final Expr inner = this.unary();
                return new Expr(){

                    @Override
                    public float eval(Vars vars) {
                        return -inner.eval(vars);
                    }
                };
            }
            return this.atom();
        }

        Expr atom() {
            this.skipSpace();
            if (this.eat('(')) {
                Expr inner = this.expression();
                this.skipSpace();
                this.require(')');
                return inner;
            }
            char c = this.peek();
            if (Character.isDigit(c) || c == '.') {
                return Molang.constant(this.number());
            }
            String name = this.word();
            this.skipSpace();
            if (this.at < this.text.length() && this.text.charAt(this.at) == '(') {
                return this.call(name);
            }
            return this.variable(name);
        }

        Expr call(String name) {
            ArrayList<Expr> args;
            block1: {
                this.require('(');
                args = new ArrayList<Expr>();
                this.skipSpace();
                if (this.eat(')')) break block1;
                do {
                    args.add(this.expression());
                    this.skipSpace();
                } while (this.eat(','));
                this.require(')');
            }
            return Molang.function(name, args);
        }

        Expr variable(String name) {
            final String key = Parser.key(name);
            if (key == null) {
                throw new IllegalArgumentException("unknown name " + name);
            }
            return new Expr(){

                @Override
                public float eval(Vars vars) {
                    return vars.value(key);
                }
            };
        }

        static String key(String name) {
            if (name.startsWith("variable.")) {
                return name.substring("variable.".length());
            }
            if (name.startsWith("v.")) {
                return name.substring("v.".length());
            }
            return null;
        }

        float number() {
            int start = this.at;
            while (this.at < this.text.length() && (Character.isDigit(this.text.charAt(this.at)) || this.text.charAt(this.at) == '.')) {
                ++this.at;
            }
            return Float.parseFloat(this.text.substring(start, this.at));
        }

        String word() {
            char c;
            int start = this.at;
            while (this.at < this.text.length() && (Character.isLetterOrDigit(c = this.text.charAt(this.at)) || c == '.' || c == '_')) {
                ++this.at;
            }
            if (start == this.at) {
                throw new IllegalArgumentException("empty name at " + this.at);
            }
            return this.text.substring(start, this.at);
        }

        boolean eat(char c) {
            this.skipSpace();
            if (this.at < this.text.length() && this.text.charAt(this.at) == c) {
                ++this.at;
                return true;
            }
            return false;
        }

        void require(char c) {
            if (!this.eat(c)) {
                throw new IllegalArgumentException("expected " + c + " at " + this.at);
            }
        }

        char peek() {
            if (this.at >= this.text.length()) {
                throw new IllegalArgumentException("expression ends too early");
            }
            return this.text.charAt(this.at);
        }
    }

    public static interface Vars {
        public float value(String var1);
    }
}

