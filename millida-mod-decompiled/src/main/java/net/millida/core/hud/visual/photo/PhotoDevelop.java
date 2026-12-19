/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.photo;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import javax.imageio.ImageIO;
import net.millida.core.hud.visual.photo.PhotoFolder;
import net.millida.core.hud.visual.photo.PhotoLook;

public final class PhotoDevelop {
    static final int POLAROID_PAPER = 16052714;
    static final int POLAROID_INK = 0x2A2A2E;
    static final int POLAROID_STAMP = 9078656;
    static final int SHADOW = -1728053248;
    static final float CAPTION_SHARE = 0.045f;
    static final float STAMP_SHARE = 0.022f;
    static final float MARGIN_SHARE = 0.03f;
    static final String FONT = "SansSerif";
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "millida-photo");
            thread.setDaemon(true);
            thread.setPriority(1);
            return thread;
        }
    });

    private PhotoDevelop() {
    }

    public static void submit(final Job job, final Done done) {
        WORKER.execute(new Runnable(){

            @Override
            public void run() {
                try {
                    done.done(PhotoDevelop.develop(job), null);
                }
                catch (IOException | LinkageError | RuntimeException failed) {
                    done.done(null, failed.toString());
                }
                finally {
                    if (job.raw != null && job.raw.exists() && !job.raw.delete()) {
                        job.raw.deleteOnExit();
                    }
                }
            }
        });
    }

    public static void background(Runnable task) {
        WORKER.execute(task);
    }

    static File develop(Job job) throws IOException {
        BufferedImage source = ImageIO.read(job.raw);
        if (source == null) {
            throw new IOException("the screenshot is not a picture");
        }
        BufferedImage picture = PhotoDevelop.filtered(PhotoDevelop.cropped(source, job.format), job.filter);
        BufferedImage finished = PhotoDevelop.framed(picture, job.frame, job.caption, job.stamp);
        File out = PhotoFolder.fresh(job.prefix);
        if (out == null) {
            throw new IOException("cannot write to " + PhotoFolder.folder());
        }
        if (!ImageIO.write((RenderedImage)finished, "png", out)) {
            throw new IOException("no PNG writer");
        }
        return out;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static BufferedImage cropped(BufferedImage source, String format) {
        int[] box = PhotoLook.crop(format, source.getWidth(), source.getHeight());
        BufferedImage out = new BufferedImage(box[2], box[3], 1);
        Graphics2D g = out.createGraphics();
        try {
            g.drawImage((Image)source, -box[0], -box[1], null);
        }
        finally {
            g.dispose();
        }
        return out;
    }

    static BufferedImage filtered(BufferedImage picture, String filter) {
        if ("none".equals(filter)) {
            return picture;
        }
        int w = picture.getWidth();
        int h = picture.getHeight();
        int[] row = new int[w];
        for (int y = 0; y < h; ++y) {
            picture.getRGB(0, y, w, 1, row, 0, w);
            for (int x = 0; x < w; ++x) {
                row[x] = PhotoLook.filter(filter, row[x]);
            }
            picture.setRGB(0, y, w, 1, row, 0, w);
        }
        return picture;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static BufferedImage framed(BufferedImage picture, String frame, String caption, String stamp) {
        int w = picture.getWidth();
        int h = picture.getHeight();
        if ("polaroid".equals(frame)) {
            int side = Math.max(4, Math.round((float)w * 0.04f));
            int bottom = Math.max(16, Math.round((float)w * 0.16f));
            BufferedImage out = new BufferedImage(w + side * 2, h + side + bottom, 1);
            Graphics2D g = PhotoDevelop.graphics(out);
            try {
                g.setColor(new Color(16052714));
                g.fillRect(0, 0, out.getWidth(), out.getHeight());
                g.drawImage((Image)picture, side, side, null);
                int textTop = side + h;
                if (!caption.isEmpty()) {
                    g.setFont(new Font(FONT, 1, Math.max(12, Math.round((float)bottom * 0.3f))));
                    PhotoDevelop.centered(g, caption, out.getWidth() / 2, textTop + Math.round((float)bottom * 0.5f), new Color(0x2A2A2E), null);
                }
                if (!stamp.isEmpty()) {
                    g.setFont(new Font(FONT, 0, Math.max(10, Math.round((float)bottom * 0.14f))));
                    PhotoDevelop.centered(g, stamp, out.getWidth() / 2, textTop + Math.round((float)bottom * 0.82f), new Color(9078656), null);
                }
            }
            finally {
                g.dispose();
            }
            return out;
        }
        Graphics2D g = PhotoDevelop.graphics(picture);
        try {
            int captionSize = Math.max(12, Math.round((float)Math.min(w, h) * 0.045f));
            int stampSize = Math.max(10, Math.round((float)Math.min(w, h) * 0.022f));
            int margin = Math.round((float)Math.min(w, h) * 0.03f);
            if ("film".equals(frame)) {
                int bar = Math.max(0, Math.round(((float)h - (float)w / 2.39f) / 2.0f));
                g.setColor(Color.BLACK);
                g.fillRect(0, 0, w, bar);
                g.fillRect(0, h - bar, w, bar);
                Font captionFont = new Font(FONT, 0, Math.max(12, Math.min(captionSize, bar / 2)));
                if (!caption.isEmpty() && bar > 0) {
                    g.setFont(captionFont);
                    PhotoDevelop.centered(g, caption, w / 2, h - bar / 2, Color.WHITE, null);
                }
                if (!stamp.isEmpty() && bar > 0) {
                    g.setFont(new Font(FONT, 0, Math.max(10, Math.min(stampSize, bar / 3))));
                    PhotoDevelop.right(g, stamp, w - margin, bar / 2, new Color(0xB0B0B0), null);
                }
                BufferedImage bufferedImage = picture;
                return bufferedImage;
            }
            if ("thin".equals(frame)) {
                int border = Math.max(2, Math.round((float)Math.min(w, h) * 0.012f));
                g.setColor(Color.WHITE);
                g.fillRect(0, 0, w, border);
                g.fillRect(0, h - border, w, border);
                g.fillRect(0, 0, border, h);
                g.fillRect(w - border, 0, border, h);
                margin += border;
            }
            if (!caption.isEmpty()) {
                g.setFont(new Font(FONT, 1, captionSize));
                FontMetrics metrics = g.getFontMetrics();
                PhotoDevelop.shadowed(g, caption, margin, h - margin - metrics.getDescent(), Color.WHITE);
            }
            if (!stamp.isEmpty()) {
                g.setFont(new Font(FONT, 0, stampSize));
                PhotoDevelop.right(g, stamp, w - margin, h - margin - g.getFontMetrics().getDescent(), Color.WHITE, new Color(-1728053248, true));
            }
        }
        finally {
            g.dispose();
        }
        return picture;
    }

    static Graphics2D graphics(BufferedImage image) {
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g;
    }

    static void shadowed(Graphics2D g, String text, int x, int baseline, Color color) {
        int offset = Math.max(1, g.getFont().getSize() / 14);
        g.setColor(new Color(-1728053248, true));
        g.drawString(text, x + offset, baseline + offset);
        g.setColor(color);
        g.drawString(text, x, baseline);
    }

    static void centered(Graphics2D g, String text, int centreX, int centreY, Color color, Color shadow) {
        FontMetrics metrics = g.getFontMetrics();
        int x = centreX - metrics.stringWidth(text) / 2;
        int baseline = centreY + (metrics.getAscent() - metrics.getDescent()) / 2;
        if (shadow != null) {
            g.setColor(shadow);
            g.drawString(text, x + 1, baseline + 1);
        }
        g.setColor(color);
        g.drawString(text, x, baseline);
    }

    static void right(Graphics2D g, String text, int rightX, int baseline, Color color, Color shadow) {
        int x = rightX - g.getFontMetrics().stringWidth(text);
        if (shadow != null) {
            g.setColor(shadow);
            g.drawString(text, x + 1, baseline + 1);
        }
        g.setColor(color);
        g.drawString(text, x, baseline);
    }

    public static interface Done {
        public void done(File var1, String var2);
    }

    public static final class Job {
        public File raw;
        public String filter = "none";
        public String frame = "none";
        public String format = "screen";
        public String caption = "";
        public String stamp = "";
        public String prefix = "FabiClient";
    }
}

