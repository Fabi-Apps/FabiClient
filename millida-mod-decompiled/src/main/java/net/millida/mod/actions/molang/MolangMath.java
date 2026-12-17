/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package net.millida.mod.actions.molang;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.Node;
import net.millida.mod.actions.molang.Nodes;
import net.minecraft.class_3532;

public final class MolangMath {
    private static final Map<String, Def> FUNCTIONS = new HashMap<String, Def>();

    private MolangMath() {
    }

    static Fn get(String name, int argc) {
        Def d = FUNCTIONS.get(name);
        if (d == null) {
            return null;
        }
        if (argc >= d.minArgs) {
            return d.fn;
        }
        Fn fn = d.fn;
        int min = d.minArgs;
        return (c, a) -> {
            Node[] padded = new Node[min];
            for (int i = 0; i < min; ++i) {
                padded[i] = i < a.length ? a[i] : new Nodes.Const(0.0);
            }
            return fn.call(c, padded);
        };
    }

    public static boolean exists(String name) {
        return FUNCTIONS.containsKey(name);
    }

    private static void def(String name, int args, Fn fn) {
        FUNCTIONS.put(name, new Def(args, fn));
    }

    private static double rad(double deg) {
        return deg * 0.01745329238474369;
    }

    private static double deg(double rad) {
        return rad * 180.0 / 3.1415927410125732;
    }

    public static double minAngle(double a) {
        if ((a %= 360.0) >= 180.0) {
            a -= 360.0;
        }
        if (a < -180.0) {
            a += 360.0;
        }
        return a;
    }

    static double finite(double v) {
        return Double.isFinite(v) ? v : 0.0;
    }

    private static double randomInt(double lo, double hi) {
        long a = Math.round(Math.min(lo, hi));
        long b = Math.round(Math.max(lo, hi));
        return a + ThreadLocalRandom.current().nextLong(b - a + 1L);
    }

    static double ease(String mode, String family, double t) {
        return switch (mode) {
            case "in" -> MolangMath.easeIn(family, t);
            case "out" -> 1.0 - MolangMath.easeIn(family, 1.0 - t);
            default -> t < 0.5 ? MolangMath.easeIn(family, 2.0 * t) / 2.0 : 1.0 - MolangMath.easeIn(family, 2.0 - 2.0 * t) / 2.0;
        };
    }

    private static double easeIn(String family, double t) {
        return switch (family) {
            case "quad" -> t * t;
            case "cubic" -> t * t * t;
            case "quart" -> t * t * t * t;
            case "quint" -> t * t * t * t * t;
            case "sine" -> 1.0 - Math.cos(t * Math.PI / 2.0);
            case "expo" -> {
                if (t == 0.0) {
                    yield 0.0;
                }
                yield Math.pow(2.0, 10.0 * t - 10.0);
            }
            case "circ" -> 1.0 - Math.sqrt(1.0 - t * t);
            case "back" -> 2.70158 * t * t * t - 1.70158 * t * t;
            case "elastic" -> {
                if (t == 0.0) {
                    yield 0.0;
                }
                if (t == 1.0) {
                    yield 1.0;
                }
                yield -Math.pow(2.0, 10.0 * t - 10.0) * Math.sin((t * 10.0 - 10.75) * 2.0943951023931953);
            }
            case "bounce" -> 1.0 - MolangMath.bounceOut(1.0 - t);
            default -> t;
        };
    }

    private static double bounceOut(double x) {
        double d;
        double n1 = 7.5625;
        double d1 = 2.75;
        if (x < 1.0 / d1) {
            return n1 * x * x;
        }
        if (x < 2.0 / d1) {
            double var8 = x - 1.5 / d1;
            return n1 * var8 * var8 + 0.75;
        }
        if (x < 2.5 / d1) {
            double var6 = x - 2.25 / d1;
            d = n1 * var6 * var6 + 0.9375;
        } else {
            double var7 = x - 2.625 / d1;
            d = n1 * var7 * var7 + 0.984375;
        }
        return d;
    }

    static {
        MolangMath.def("abs", 1, (c, a) -> Math.abs(a[0].eval(c)));
        MolangMath.def("sin", 1, (c, a) -> Math.sin(MolangMath.rad(a[0].eval(c))));
        MolangMath.def("cos", 1, (c, a) -> Math.cos(MolangMath.rad(a[0].eval(c))));
        MolangMath.def("asin", 1, (c, a) -> MolangMath.deg(Math.asin(class_3532.method_15350((double)a[0].eval(c), (double)-1.0, (double)1.0))));
        MolangMath.def("acos", 1, (c, a) -> MolangMath.deg(Math.acos(class_3532.method_15350((double)a[0].eval(c), (double)-1.0, (double)1.0))));
        MolangMath.def("atan", 1, (c, a) -> MolangMath.deg(Math.atan(a[0].eval(c))));
        MolangMath.def("atan2", 2, (c, a) -> MolangMath.deg(Math.atan2(a[0].eval(c), a[1].eval(c))));
        MolangMath.def("ceil", 1, (c, a) -> Math.ceil(a[0].eval(c)));
        MolangMath.def("floor", 1, (c, a) -> Math.floor(a[0].eval(c)));
        MolangMath.def("trunc", 1, (c, a) -> {
            double x = a[0].eval(c);
            return x < 0.0 ? Math.ceil(x) : Math.floor(x);
        });
        MolangMath.def("round", 1, (c, a) -> {
            double x = a[0].eval(c);
            return Math.signum(x) * Math.floor(Math.abs(x) + 0.5);
        });
        MolangMath.def("sqrt", 1, (c, a) -> MolangMath.finite(Math.sqrt(a[0].eval(c))));
        MolangMath.def("exp", 1, (c, a) -> Math.exp(a[0].eval(c)));
        MolangMath.def("ln", 1, (c, a) -> MolangMath.finite(Math.log(a[0].eval(c))));
        MolangMath.def("pow", 2, (c, a) -> MolangMath.finite(Math.pow(a[0].eval(c), a[1].eval(c))));
        MolangMath.def("mod", 2, (c, a) -> {
            double y = a[1].eval(c);
            return y == 0.0 ? 0.0 : MolangMath.finite(a[0].eval(c) % y);
        });
        MolangMath.def("min", 2, (c, a) -> Math.min(a[0].eval(c), a[1].eval(c)));
        MolangMath.def("max", 2, (c, a) -> Math.max(a[0].eval(c), a[1].eval(c)));
        MolangMath.def("clamp", 3, (c, a) -> {
            double x = a[0].eval(c);
            double lo = a[1].eval(c);
            double hi = a[2].eval(c);
            return x < lo ? lo : (x > hi ? hi : x);
        });
        MolangMath.def("sign", 1, (c, a) -> a[0].eval(c) < 0.0 ? -1.0 : 1.0);
        MolangMath.def("copy_sign", 2, (c, a) -> Math.copySign(a[0].eval(c), a[1].eval(c)));
        MolangMath.def("lerp", 3, (c, a) -> {
            double s = a[0].eval(c);
            double e = a[1].eval(c);
            return s + (e - s) * a[2].eval(c);
        });
        MolangMath.def("inverse_lerp", 3, (c, a) -> {
            double s = a[0].eval(c);
            double e = a[1].eval(c);
            double v = a[2].eval(c);
            return e == s ? 0.0 : (v - s) / (e - s);
        });
        MolangMath.def("lerprotate", 3, (c, a) -> {
            double s = MolangMath.minAngle(a[0].eval(c));
            double e = MolangMath.minAngle(a[1].eval(c));
            double diff = MolangMath.minAngle(e - s);
            return s + diff * a[2].eval(c);
        });
        MolangMath.def("min_angle", 1, (c, a) -> MolangMath.minAngle(a[0].eval(c)));
        MolangMath.def("hermite_blend", 1, (c, a) -> {
            double t = a[0].eval(c);
            return 3.0 * t * t - 2.0 * t * t * t;
        });
        MolangMath.def("pi", 0, (c, a) -> Math.PI);
        MolangMath.def("to_deg", 1, (c, a) -> MolangMath.deg(a[0].eval(c)));
        MolangMath.def("to_rad", 1, (c, a) -> MolangMath.rad(a[0].eval(c)));
        MolangMath.def("random", 2, (c, a) -> {
            double lo = a[0].eval(c);
            double hi = a[1].eval(c);
            return lo + (hi - lo) * ThreadLocalRandom.current().nextDouble();
        });
        MolangMath.def("random_integer", 2, (c, a) -> MolangMath.randomInt(a[0].eval(c), a[1].eval(c)));
        MolangMath.def("die_roll", 3, (c, a) -> {
            int n = (int)a[0].eval(c);
            double lo = a[1].eval(c);
            double hi = a[2].eval(c);
            double sum = 0.0;
            for (int i = 0; i < n && i < 1024; ++i) {
                sum += lo + (hi - lo) * ThreadLocalRandom.current().nextDouble();
            }
            return sum;
        });
        MolangMath.def("die_roll_integer", 3, (c, a) -> {
            int n = (int)a[0].eval(c);
            double lo = a[1].eval(c);
            double hi = a[2].eval(c);
            double sum = 0.0;
            for (int i = 0; i < n && i < 1024; ++i) {
                sum += MolangMath.randomInt(lo, hi);
            }
            return sum;
        });
        for (String family : new String[]{"quad", "cubic", "quart", "quint", "sine", "expo", "circ", "back", "elastic", "bounce"}) {
            for (String mode : new String[]{"in", "out", "in_out"}) {
                String name = "ease_" + mode + "_" + family;
                MolangMath.def(name, 3, (c, a) -> {
                    double s = a[0].eval(c);
                    double e = a[1].eval(c);
                    double t = class_3532.method_15350((double)a[2].eval(c), (double)0.0, (double)1.0);
                    return s + (e - s) * MolangMath.ease(mode, family, t);
                });
            }
        }
    }

    private record Def(int minArgs, Fn fn) {
    }

    @FunctionalInterface
    public static interface Fn {
        public double call(MolangContext var1, Node[] var2);
    }
}

