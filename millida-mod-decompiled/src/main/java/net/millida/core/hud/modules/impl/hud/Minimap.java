/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.map.MapView;
import net.millida.core.hud.map.MiniMap;
import net.millida.core.hud.map.diorama.Diorama;
import net.millida.core.hud.modules.impl.hud.Coordinates;
import net.millida.core.hud.play.PlayTweaks;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.i18n.Lang;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointService;

@ModuleInfo(id="minimap", name="\u041c\u0438\u043d\u0438\u043a\u0430\u0440\u0442\u0430", description="\u041a\u0430\u0440\u0442\u0430 \u043c\u0435\u0441\u0442\u043d\u043e\u0441\u0442\u0438 \u0432\u043e\u043a\u0440\u0443\u0433 \u0432\u0430\u0441", category=HudCategory.INFO, group=HudGroup.HUD, capability="minimap", at={Anchor.TOP_RIGHT}, x=-2, y=2)
public final class Minimap
extends HudModule {
    static final int MAP = 96;
    static final int PAD = 2;
    static final int COORDINATES = 11;
    static final int LETTER_INSET = 7;
    static final int MARK_INSET = 3;
    static final int MAX_MARKS = 64;
    private static final int DARK = -15723238;
    private static final int PLAYER = 0xFFFFFF;
    private static final double NOSE = 2.0;
    private static final double NOSE_PIXELS = 3.0;
    private static final int SHADOW = -1879048192;
    private static final int ALTITUDE = -1056964609;
    private static final int RING_COLOR = -14249;
    private static final int RING_POINTS = 20;
    private static final double RING = 5.0;
    private static final double RING_SWING = 1.5;
    private static final double PULSE_MS = 1200.0;
    private static final double EDGE = 4.0;
    private static final long ALTITUDE_TEXT = 8L;
    private static final int NORTH = -38050;
    private static final String[] LETTERS = new String[]{"hud.direction.n", "hud.direction.e", "hud.direction.s", "hud.direction.w"};
    private static final int[][] SIDES = new int[][]{{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
    private static final double[][] SAMPLE_MARKS = new double[][]{{22.0, -16.0, 6211149.0}, {-400.0, 160.0, 6210815.0}};
    private final ModeSetting<Shape> shape = this.mode("shape", "\u0424\u043e\u0440\u043c\u0430", Shape.class, Shape.SQUARE);
    private final BoolSetting rotate = this.bool("rotate", "\u0412\u0440\u0430\u0449\u0430\u0442\u044c \u043f\u043e \u0432\u0437\u0433\u043b\u044f\u0434\u0443", true);
    private final IntSetting zoom = this.slider("zoom", "\u041c\u0430\u0441\u0448\u0442\u0430\u0431", 1, 4, 1, 2, "x");
    private final BoolSetting coordinates = this.bool("coordinates", "\u041a\u043e\u043e\u0440\u0434\u0438\u043d\u0430\u0442\u044b", true);
    private final BoolSetting waypoints = this.bool("waypoints", "\u041c\u0435\u0442\u043a\u0438", true);
    private final ModeSetting<Style> style = this.mode("style", "\u0412\u0438\u0434", Style.class, Style.FLAT);
    private final IntSetting tilt = this.slider("tilt", "\u041d\u0430\u043a\u043b\u043e\u043d", 30, 80, 5, 55, "\u00b0");
    private final IntSetting radius = this.slider("radius", "\u0420\u0430\u0434\u0438\u0443\u0441", 16, 48, 8, 32, "");
    private final MiniMap.Pose pose;
    private final double[] point;
    private final Diorama.Options diorama;

    public Minimap() {
        this.tilt.visibleWhen(() -> this.style.get() == Style.DIORAMA);
        this.radius.visibleWhen(() -> this.style.get() == Style.DIORAMA);
        this.pose = new MiniMap.Pose();
        this.point = new double[2];
        this.diorama = new Diorama.Options();
    }

    @Override
    public int[] measure(HudContext context) {
        int side = 100;
        return new int[]{side, side + (this.showsCoordinates(context) ? 11 : 0)};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        boolean round;
        long nanos;
        HudCanvas canvas = context.canvas;
        HudSnapshot game = context.game;
        MiniMap map = MiniMap.client();
        boolean live = map.live(nanos = System.nanoTime());
        boolean sampled = !live && context.preview;
        boolean bl = round = this.shape.get(context) == Shape.CIRCLE;
        if (this.style.get(context) != Style.DIORAMA) {
            Diorama.client().rest();
        } else if (live && this.drawDiorama(context, width, height, round)) {
            return;
        }
        if (live) {
            map.pose(nanos, this.pose);
        } else {
            this.pose.x = sampled ? 0.0 : game.x;
            this.pose.z = sampled ? 0.0 : game.z;
            this.pose.yaw = game.yaw;
        }
        if (!round) {
            context.theme.modulePlate(canvas, 0, 0, width, height, context.style);
        }
        if (!map.draw(canvas, this.pose, (Boolean)this.rotate.get(context), (Integer)this.zoom.get(context), round, sampled, 2, 2, 96, nanos)) {
            canvas.fill(2, 2, 98, 98, -15723238);
        }
        MapView view = map.view();
        double scale = 96.0 / (double)view.side();
        if (((Boolean)this.waypoints.get(context)).booleanValue()) {
            this.marks(context, view, scale, round, sampled);
        }
        this.letters(context, view, round);
        if (this.showsCoordinates(context)) {
            String text = Coordinates.number(game.x, false) + " " + Coordinates.number(game.y, false) + " " + Coordinates.number(game.z, false);
            context.text(text, (width - context.width(text)) / 2, 101);
        }
    }

    private boolean drawDiorama(HudContext context, int width, int height, boolean round) {
        this.diorama.round = round;
        this.diorama.rotate = (Boolean)this.rotate.get(context);
        this.diorama.zoom = (Integer)this.zoom.get(context);
        this.diorama.tilt = (Integer)this.tilt.get(context);
        this.diorama.radius = (Integer)this.radius.get(context);
        HudCanvas canvas = context.canvas;
        Diorama scene = Diorama.client();
        if (!scene.ready(context.game, this.diorama, context.now)) {
            return false;
        }
        if (!round) {
            context.theme.modulePlate(canvas, 0, 0, width, height, context.style);
        }
        if (!scene.draw(canvas, context.game, this.diorama, 2, 2, 96, context.now)) {
            canvas.fill(2, 2, 98, 98, -15723238);
            return true;
        }
        if (((Boolean)this.waypoints.get(context)).booleanValue()) {
            this.dioramaMarks(context, scene);
        }
        this.playerMarker(context, scene);
        this.dioramaLetters(context, scene);
        if (this.showsCoordinates(context)) {
            HudSnapshot game = context.game;
            String text = Coordinates.number(game.x, false) + " " + Coordinates.number(game.y, false) + " " + Coordinates.number(game.z, false);
            context.text(text, (width - context.width(text)) / 2, 101);
        }
        return true;
    }

    private void dioramaMarks(HudContext context, Diorama scene) {
        WaypointService service = WaypointHooks.service();
        if (service == null || context.hud == null || !context.hud.active("waypoints")) {
            return;
        }
        List<Waypoint> current = service.current();
        int shown = 0;
        for (int i = 0; i < current.size() && shown < 64; ++i) {
            Waypoint mark = current.get(i);
            if (!mark.visible) continue;
            boolean inside = scene.mark(mark.x, mark.y, mark.z, this.point);
            this.dot(context.canvas, this.point, inside ? 2 : 1, mark.color);
            ++shown;
        }
    }

    private void playerMarker(HudContext context, Diorama scene) {
        double top;
        HudSnapshot game = context.game;
        HudCanvas canvas = context.canvas;
        double ground = scene.ground();
        int stance = Diorama.stance(game.y, ground, top = scene.top());
        if (stance == 2) {
            scene.mark(game.x, ground, game.z, this.point);
            int x = Minimap.pixel(this.point[0]);
            int y = Minimap.pixel(this.point[1]);
            double pulse = Math.sin((double)context.now * Math.PI * 2.0 / 1200.0);
            Minimap.ring(canvas, x, y, 5.0 + pulse * 1.5 + 1.0, -15723238);
            Minimap.ring(canvas, x, y, 5.0 + pulse * 1.5, -14249);
            canvas.fill(x - 1, y - 1, x + 2, y + 2, -14249);
            String depth = "-" + Math.round(ground - game.y);
            int textX = Math.max(2, Math.min(98 - context.width(depth), x - context.width(depth) / 2));
            int textY = Math.min(89, y + (int)Math.ceil(6.5) + 2);
            context.text(depth, textX, textY, -14249);
            return;
        }
        double feet = stance == 0 && !Double.isNaN(ground) && !Double.isNaN(top) ? Math.max(ground, Math.min(top, game.y)) : game.y;
        scene.mark(game.x, feet, game.z, this.point);
        Minimap.clamp(this.point);
        int x = Minimap.pixel(this.point[0]);
        int y = Minimap.pixel(this.point[1]);
        if (stance == 1) {
            scene.mark(game.x, top, game.z, this.point);
            int groundY = Math.max(2, Math.min(97, Minimap.pixel(this.point[1])));
            canvas.fill(x - 2, groundY - 1, x + 3, groundY + 1, -1879048192);
            canvas.fill(x, Math.min(y, groundY), x + 1, Math.max(y, groundY), -1056964609);
            long height = Math.round(game.y - top);
            if (height >= 8L) {
                String text = "+" + height;
                int textX = x + 5 + context.width(text) > 98 ? x - 5 - context.width(text) : x + 5;
                context.text(text, textX, Math.max(2, y - 4), context.style.textColor);
            }
        }
        double centerX = Minimap.offset(x);
        double centerY = Minimap.offset(y);
        double yaw = Math.toRadians(game.yaw);
        scene.mark(game.x - Math.sin(yaw) * 2.0, feet, game.z + Math.cos(yaw) * 2.0, this.point);
        double noseX = this.point[0];
        double noseY = this.point[1];
        scene.mark(game.x, feet, game.z, this.point);
        double length = Math.sqrt((noseX -= this.point[0]) * noseX + (noseY -= this.point[1]) * noseY);
        this.point[0] = centerX;
        this.point[1] = centerY;
        this.dot(canvas, this.point, 2, 0xFFFFFF);
        if (length > 1.0E-6) {
            this.point[0] = centerX + noseX / length * 3.0 / 48.0;
            this.point[1] = centerY + noseY / length * 3.0 / 48.0;
            this.dot(canvas, this.point, 1, 0xFFFFFF);
        }
    }

    private static int pixel(double offset) {
        return (int)Math.round(50.0 + offset * 96.0 / 2.0);
    }

    private static double offset(int pixel) {
        return ((double)(pixel - 2) - 48.0) / 48.0;
    }

    private static void clamp(double[] at) {
        double limit = 0.9166666666666666;
        at[0] = Math.max(-limit, Math.min(limit, at[0]));
        at[1] = Math.max(-limit, Math.min(limit, at[1]));
    }

    private static void ring(HudCanvas canvas, int x, int y, double radius, int color) {
        for (int i = 0; i < 20; ++i) {
            double angle = Math.PI * 2 * (double)i / 20.0;
            int px = (int)Math.round((double)x + Math.cos(angle) * radius);
            int py = (int)Math.round((double)y + Math.sin(angle) * radius);
            canvas.fill(px, py, px + 1, py + 1, color);
        }
    }

    private void dot(HudCanvas canvas, double[] at, int reach, int color) {
        int centerX = (int)Math.round(50.0 + at[0] * 96.0 / 2.0);
        int centerY = (int)Math.round(50.0 + at[1] * 96.0 / 2.0);
        canvas.fill(centerX - 2, centerY - 2, centerX + reach + 1, centerY + reach + 1, -15723238);
        canvas.fill(centerX - 1, centerY - 1, centerX + reach, centerY + reach, color | 0xFF000000);
    }

    private void dioramaLetters(HudContext context, Diorama scene) {
        double limit = 41.0;
        for (int i = 0; i < LETTERS.length; ++i) {
            scene.heading(SIDES[i][0], SIDES[i][1], this.point);
            this.point[0] = this.point[0] * 48.0;
            this.point[1] = this.point[1] * 48.0;
            MapView.place(this.point, limit, false);
            String letter = Lang.tr(LETTERS[i]);
            int x = (int)Math.round(50.0 + this.point[0] - (double)context.width(letter) / 2.0);
            int y = (int)Math.round(50.0 + this.point[1] - 4.5);
            context.text(letter, x, y, i == 0 ? -38050 : context.style.textColor);
        }
    }

    private boolean showsCoordinates(HudContext context) {
        return (Boolean)this.coordinates.get(context) != false && (context.preview || !PlayTweaks.streamerHides(context.hud, "coordinates"));
    }

    private void letters(HudContext context, MapView view, boolean round) {
        double half = 41.0;
        for (int i = 0; i < LETTERS.length; ++i) {
            view.heading(SIDES[i][0], SIDES[i][1], this.point);
            this.point[0] = this.point[0] * 96.0;
            this.point[1] = this.point[1] * 96.0;
            MapView.place(this.point, half, round);
            String letter = Lang.tr(LETTERS[i]);
            int x = (int)Math.round(50.0 + this.point[0] - (double)context.width(letter) / 2.0);
            int y = (int)Math.round(50.0 + this.point[1] - 4.5);
            context.text(letter, x, y, i == 0 ? -38050 : context.style.textColor);
        }
    }

    private void marks(HudContext context, MapView view, double scale, boolean round, boolean sampled) {
        if (sampled) {
            for (double[] mark : SAMPLE_MARKS) {
                this.mark(context.canvas, view, scale, round, mark[0], mark[1], (int)mark[2]);
            }
            return;
        }
        WaypointService service = WaypointHooks.service();
        if (service == null || context.hud == null || !context.hud.active("waypoints")) {
            return;
        }
        List<Waypoint> current = service.current();
        int shown = 0;
        for (int i = 0; i < current.size() && shown < 64; ++i) {
            Waypoint mark = current.get(i);
            if (!mark.visible) continue;
            this.mark(context.canvas, view, scale, round, mark.x, mark.z, mark.color);
            ++shown;
        }
    }

    private void mark(HudCanvas canvas, MapView view, double scale, boolean round, double x, double z, int color) {
        view.toMap(x, z, this.point);
        this.point[0] = this.point[0] * scale;
        this.point[1] = this.point[1] * scale;
        boolean inside = MapView.place(this.point, 45.0, round);
        int centerX = (int)Math.round(50.0 + this.point[0]);
        int centerY = (int)Math.round(50.0 + this.point[1]);
        int reach = inside ? 2 : 1;
        canvas.fill(centerX - 2, centerY - 2, centerX + reach + 1, centerY + reach + 1, -15723238);
        canvas.fill(centerX - 1, centerY - 1, centerX + reach, centerY + reach, color | 0xFF000000);
    }

    static enum Shape implements Labeled
    {
        SQUARE("\u041a\u0432\u0430\u0434\u0440\u0430\u0442"),
        CIRCLE("\u041a\u0440\u0443\u0433");

        private final String label;

        private Shape(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }

    static enum Style implements Labeled
    {
        FLAT("\u041f\u043b\u043e\u0441\u043a\u0430\u044f"),
        DIORAMA("\u0414\u0438\u043e\u0440\u0430\u043c\u0430");

        private final String label;

        private Style(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

