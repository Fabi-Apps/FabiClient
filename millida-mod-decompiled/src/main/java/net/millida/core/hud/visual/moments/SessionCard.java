/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.moments;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import net.millida.core.hud.visual.moments.Moments;
import net.millida.core.hud.visual.moments.SessionLog;
import net.millida.core.hud.visual.photo.PhotoDevelop;
import net.millida.core.hud.visual.photo.PhotoFolder;
import net.millida.core.i18n.Lang;

public final class SessionCard {
    public static final int WIDTH = 1080;
    public static final int HEIGHT = 1920;
    public static final int MAX_PICTURES = 6;
    static final int MARGIN = 96;
    static final int GAP = 24;
    static final int RADIUS = 28;
    static final int BACKGROUND = 0x101114;
    static final int MUTED = 9211801;
    static final int TILE = 1842724;
    static final long MAX_FILE_BYTES = 0x1E00000L;
    static final String SCREENSHOTS = "screenshots";
    static final String FONT = "SansSerif";

    private SessionCard() {
    }

    public static void make(final SessionLog.Summary summary, final List<Moments.Frame> frames, final int accent, final Done done) {
        PhotoDevelop.background(new Runnable(){

            @Override
            public void run() {
                try {
                    done.done(SessionCard.compose(summary, frames, accent), null);
                }
                catch (IOException | LinkageError | RuntimeException failed) {
                    done.done(null, failed.toString());
                }
            }
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static File compose(SessionLog.Summary summary, List<Moments.Frame> frames, int accent) throws IOException {
        BufferedImage card = new BufferedImage(1080, 1920, 1);
        Graphics2D g = SessionCard.graphics(card);
        try {
            g.setColor(new Color(0x101114));
            g.fillRect(0, 0, 1080, 1920);
            g.setColor(new Color(accent & 0xFFFFFF));
            g.setFont(new Font(FONT, 1, 44));
            g.drawString("MILLIDA", 96, 136);
            g.setColor(new Color(9211801));
            g.setFont(new Font(FONT, 0, 32));
            long day = summary.startedAt == Long.MIN_VALUE ? System.currentTimeMillis() : summary.startedAt;
            String date = new SimpleDateFormat("dd.MM.yyyy", Locale.ROOT).format(new Date(day));
            g.drawString(date, 984 - g.getFontMetrics().stringWidth(date), 136);
            g.setColor(Color.WHITE);
            g.setFont(new Font(FONT, 1, 64));
            g.drawString(Lang.or("module.session_card.title", "\u041e\u0442\u043a\u0440\u044b\u0442\u043a\u0430 \u0441\u0435\u0441\u0441\u0438\u0438"), 96, 250);
            g.setFont(new Font(FONT, 1, 150));
            g.drawString(SessionCard.played(summary.playedMs), 90, 440);
            g.setColor(new Color(9211801));
            g.setFont(new Font(FONT, 0, 40));
            g.drawString(Lang.or("module.session_card.in_game", "\u0432 \u0438\u0433\u0440\u0435"), 96, 500);
            int y = 600;
            y = SessionCard.row(g, Lang.or("module.session_card.server", "\u0421\u0435\u0440\u0432\u0435\u0440"), SessionCard.server(summary.server), y);
            if (summary.friend != null) {
                y = SessionCard.row(g, Lang.or("module.session_card.friend", "\u0414\u0440\u0443\u0433 \u0441\u0435\u0441\u0441\u0438\u0438"), summary.friend, y);
            }
            y = SessionCard.row(g, Lang.or("module.session_card.distance", "\u041f\u0440\u043e\u0439\u0434\u0435\u043d\u043e"), SessionCard.distance(summary.distance), y);
            SessionCard.row(g, Lang.or("module.session_card.deaths", "\u0421\u043c\u0435\u0440\u0442\u0435\u0439"), String.valueOf(summary.deaths), y);
            SessionCard.collage(g, SessionCard.pictures(summary, frames), 1010, 1770);
            g.setColor(new Color(9211801));
            g.setFont(new Font(FONT, 0, 30));
            String site = "fabiapps.us.ci";
            g.drawString(site, (1080 - g.getFontMetrics().stringWidth(site)) / 2, 1850);
        }
        finally {
            g.dispose();
        }
        File out = PhotoFolder.fresh(Lang.or("module.session_card.file", "\u041e\u0442\u043a\u0440\u044b\u0442\u043a\u0430"));
        if (out == null) {
            throw new IOException("cannot write to " + PhotoFolder.folder());
        }
        if (!ImageIO.write((RenderedImage)card, "png", out)) {
            throw new IOException("no PNG writer");
        }
        return out;
    }

    static int row(Graphics2D g, String label, String value, int y) {
        g.setColor(new Color(9211801));
        g.setFont(new Font(FONT, 0, 34));
        g.drawString(label, 96, y);
        g.setColor(Color.WHITE);
        g.setFont(new Font(FONT, 1, 46));
        g.drawString(SessionCard.fit(g, value, 888), 96, y + 54);
        return y + 104;
    }

    static String fit(Graphics2D g, String text, int width) {
        String value;
        String string = value = text == null ? "" : text;
        if (g.getFontMetrics().stringWidth(value) <= width) {
            return value;
        }
        while (value.length() > 1 && g.getFontMetrics().stringWidth(value + "...") > width) {
            value = value.substring(0, value.length() - 1);
        }
        return value + "...";
    }

    static void collage(Graphics2D g, List<BufferedImage> pictures, int top, int bottom) {
        int count = Math.min(6, pictures.size());
        int columns = count <= 1 ? 1 : 2;
        int rows = Math.max(1, (count + columns - 1) / columns);
        int cellWidth = (888 - 24 * (columns - 1)) / columns;
        int cellHeight = Math.min(cellWidth, (bottom - top - 24 * (rows - 1)) / rows);
        if (count == 0) {
            g.setColor(new Color(1842724));
            g.fill(new RoundRectangle2D.Float(96.0f, top, 888.0f, bottom - top, 56.0f, 56.0f));
            g.setColor(new Color(9211801));
            g.setFont(new Font(FONT, 0, 34));
            String text = Lang.or("module.session_card.empty", "\u0421\u043d\u0438\u043c\u043a\u0438 \u0438\u0437 \u0444\u043e\u0442\u043e\u0440\u0435\u0436\u0438\u043c\u0430 \u043f\u043e\u043f\u0430\u0434\u0443\u0442 \u0441\u044e\u0434\u0430");
            g.drawString(SessionCard.fit(g, text, 792), (1080 - g.getFontMetrics().stringWidth(SessionCard.fit(g, text, 792))) / 2, (top + bottom) / 2);
            return;
        }
        for (int i = 0; i < count; ++i) {
            int column = i % columns;
            int rowIndex = i / columns;
            int x = 96 + column * (cellWidth + 24);
            int y = top + rowIndex * (cellHeight + 24);
            SessionCard.cover(g, pictures.get(i), x, y, cellWidth, cellHeight);
        }
    }

    static void cover(Graphics2D g, BufferedImage picture, int x, int y, int w, int h) {
        Shape before = g.getClip();
        g.setClip(new RoundRectangle2D.Float(x, y, w, h, 56.0f, 56.0f));
        float scale = Math.max((float)w / (float)picture.getWidth(), (float)h / (float)picture.getHeight());
        int dw = Math.round((float)picture.getWidth() * scale);
        int dh = Math.round((float)picture.getHeight() * scale);
        g.drawImage(picture, x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, null);
        g.setClip(before);
    }

    static List<BufferedImage> pictures(SessionLog.Summary summary, List<Moments.Frame> frames) {
        BufferedImage image;
        int i;
        List<File> files = SessionCard.screenshots(summary.startedAt);
        files.addAll(summary.photos);
        ArrayList<BufferedImage> out = new ArrayList<BufferedImage>();
        for (i = files.size() - 1; i >= 0 && out.size() < 6; --i) {
            File file = files.get(i);
            if (!file.isFile() || file.length() > 0x1E00000L) continue;
            try {
                image = ImageIO.read(file);
                if (image == null) continue;
                out.add(image);
                continue;
            }
            catch (IOException unreadable) {
                // empty catch block
            }
        }
        for (i = frames.size() - 1; i >= 0 && out.size() < 6; --i) {
            Moments.Frame frame = frames.get(i);
            image = new BufferedImage(frame.width, frame.height, 1);
            image.setRGB(0, 0, frame.width, frame.height, frame.argb, 0, frame.width);
            out.add(image);
        }
        return out;
    }

    static List<File> screenshots(long since) {
        File[] listed = new File(SCREENSHOTS).listFiles();
        if (listed == null || since == Long.MIN_VALUE) {
            return new ArrayList<File>();
        }
        ArrayList<File> out = new ArrayList<File>();
        for (File file : listed) {
            if (!file.isFile() || !file.getName().toLowerCase(Locale.ROOT).endsWith(".png") || file.lastModified() < since) continue;
            out.add(file);
        }
        File[] sorted = out.toArray(new File[0]);
        Arrays.sort(sorted, new Comparator<File>(){

            @Override
            public int compare(File a, File b) {
                return Long.compare(a.lastModified(), b.lastModified());
            }
        });
        return new ArrayList<File>(Arrays.asList(sorted));
    }

    static String played(long ms) {
        long minutes = Math.max(0L, ms / 60000L);
        long hours = minutes / 60L;
        long rest = minutes % 60L;
        String h = Lang.or("module.session_card.hours", "\u0447");
        String m = Lang.or("module.session_card.minutes", "\u043c\u0438\u043d");
        return hours > 0L ? hours + " " + h + " " + rest + " " + m : rest + " " + m;
    }

    static String distance(double blocks) {
        if (blocks >= 1000.0) {
            return String.format(Locale.ROOT, "%.1f ", blocks / 1000.0) + Lang.or("module.session_card.km", "\u043a\u043c");
        }
        return Math.round(blocks) + " " + Lang.or("module.session_card.blocks", "\u0431\u043b\u043e\u043a\u043e\u0432");
    }

    static String server(String server) {
        if (server == null) {
            return "-";
        }
        return server.isEmpty() ? Lang.or("module.session_card.singleplayer", "\u041e\u0434\u0438\u043d\u043e\u0447\u043d\u0430\u044f \u0438\u0433\u0440\u0430") : server;
    }

    static Graphics2D graphics(BufferedImage image) {
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        return g;
    }

    public static interface Done {
        public void done(File var1, String var2);
    }
}

