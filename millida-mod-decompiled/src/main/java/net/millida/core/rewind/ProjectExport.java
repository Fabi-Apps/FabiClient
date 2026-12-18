/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import net.millida.core.rewind.ClipFolder;
import net.millida.core.rewind.FrameLook;
import net.millida.core.rewind.Mov;
import net.millida.core.rewind.Project;
import net.millida.core.rewind.sound.ProjectSound;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class ProjectExport {
    static final long FADE_MILLIS = 600L;
    static final float QUALITY = 0.86f;

    private ProjectExport() {
    }

    public static File export(Project project, int height, Progress progress) throws IOException {
        return ProjectExport.export(project, height, false, progress);
    }

    public static File export(Project project, int height, boolean tall, Progress progress) throws IOException {
        Project copy = project.copy();
        copy.height = height;
        copy.tall = tall;
        return ProjectExport.export(copy, progress);
    }

    public static File export(Project project, Progress progress) throws IOException {
        if (project.pieces.isEmpty()) {
            throw new IOException("empty");
        }
        Mov.Info first = Project.info(project.pieces.get((int)0).file);
        if (first == null) {
            throw new IOException("clip");
        }
        int outH = project.height > 0 && project.height < first.height ? project.height : first.height;
        int outW = Math.round((float)(first.width * outH) / (float)first.height) & 0xFFFFFFFE;
        if (project.tall) {
            outW = Math.round((float)outH * 9.0f / 16.0f) & 0xFFFFFFFE;
        }
        int slot = project.fps >= 60 ? 16 : 33;
        int total = 0;
        for (Project.Piece piece : project.pieces) {
            total += Math.max(0, piece.to - piece.from + 1);
        }
        File dir = ClipFolder.folder();
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new IOException("folder");
        }
        File target = new File(dir, ClipFolder.clean(project.name) + " (\u043c\u043e\u043d\u0442\u0430\u0436).mov");
        int i = 2;
        while (target.exists()) {
            target = new File(dir, ClipFolder.clean(project.name) + " (\u043c\u043e\u043d\u0442\u0430\u0436 " + i + ").mov");
            ++i;
        }
        Mov.Writer writer = new Mov.Writer(target, outW, outH);
        Encoder encoder = new Encoder();
        try (ProjectSound sound = new ProjectSound(project);){
            int done = 0;
            long pieceStart = 0L;
            byte[] pending = null;
            long pendingAt = 0L;
            long written = 0L;
            for (Project.Piece piece : project.pieces) {
                Mov.Info info = Project.info(piece.file);
                if (info == null) continue;
                long length = Project.millis(piece);
                long local = 0L;
                for (int f = piece.from; f <= piece.to && f < info.frames(); ++f) {
                    boolean redraw;
                    byte[] jpeg;
                    int millis = Math.max(1, Math.round((float)info.frameMillis(f) / Math.max(0.1f, piece.speed)));
                    long at = pieceStart + local;
                    local += (long)millis;
                    if (progress != null && ++done % 10 == 0) {
                        progress.progress((float)done / (float)Math.max(1, total));
                    }
                    if (pending != null && at - pendingAt < (long)(slot - 1) || (jpeg = Mov.frame(piece.file, info, f)) == null) continue;
                    float shade = 0.0f;
                    long into = at - pieceStart;
                    if (piece.fadeIn && into < 600L) {
                        shade = Math.max(shade, 1.0f - (float)into / 600.0f);
                    }
                    if (piece.fadeOut && length - into < 600L) {
                        shade = Math.max(shade, 1.0f - (float)(length - into) / 600.0f);
                    }
                    List<Project.Caption> captions = project.captionsAt(at);
                    boolean bl = redraw = project.tall || outW != info.width || outH != info.height || piece.styled();
                    if (shade > 0.01f || !captions.isEmpty() || redraw) {
                        jpeg = encoder.draw(jpeg, outW, outH, project.tall, piece, into, shade, captions);
                    }
                    if (pending != null) {
                        writer.add(pending, (int)Math.max(1L, at - pendingAt));
                        written += Math.max(1L, at - pendingAt);
                    }
                    pending = jpeg;
                    pendingAt = at;
                }
                pieceStart += length;
            }
            if (pending != null) {
                writer.add(pending, (int)Math.max(1L, pieceStart - pendingAt));
            }
            if (project.sound != 2 && !sound.silent()) {
                int channels = project.sound == 1 ? 1 : 2;
                writer.sound(new Mov.Sound("game", 48000, channels, sound.feed(channels)));
            }
            File made = writer.finish();
            if (progress != null) {
                progress.progress(1.0f);
            }
            File file = made;
            return file;
        }
    }

    public static interface Progress {
        public void progress(float var1);
    }

    static final class Encoder {
        private ImageWriter writer;
        private ImageWriteParam param;
        private BufferedImage canvas;

        Encoder() {
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        byte[] draw(byte[] jpeg, int w, int h, boolean tall, Project.Piece piece, long localMillis, float shade, List<Project.Caption> captions) throws IOException {
            BufferedImage source = ImageIO.read(new ByteArrayInputStream(jpeg));
            if (source == null) {
                return jpeg;
            }
            this.canvas = FrameLook.draw(source, piece, localMillis, w, h, tall, this.canvas);
            Graphics2D g = this.canvas.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            for (Project.Caption caption : captions) {
                Encoder.caption(g, caption, w, h);
            }
            if (shade > 0.01f) {
                g.setColor(new Color(0, 0, 0, Math.min(255, Math.round(255.0f * shade))));
                g.fillRect(0, 0, w, h);
            }
            g.dispose();
            if (this.writer == null) {
                Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
                if (!writers.hasNext()) {
                    return jpeg;
                }
                this.writer = writers.next();
                this.param = this.writer.getDefaultWriteParam();
                this.param.setCompressionMode(2);
                this.param.setCompressionQuality(0.86f);
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream(131072);
            try (MemoryCacheImageOutputStream stream = new MemoryCacheImageOutputStream(out);){
                this.writer.setOutput(stream);
                this.writer.write(null, new IIOImage(this.canvas, null, null), this.param);
            }
            return out.toByteArray();
        }

        static void caption(Graphics2D g, Project.Caption caption, int w, int h) {
            if (caption.text == null || caption.text.trim().isEmpty()) {
                return;
            }
            float scale = caption.size == 0 ? 0.7f : (caption.size == 2 ? 1.45f : 1.0f);
            Font font = new Font("SansSerif", 1, Math.max(12, Math.round(Math.min((float)h, (float)w * 1.2f) / 13.0f * scale)));
            TextLayout layout = new TextLayout(caption.text, font, g.getFontRenderContext());
            float tw = (float)layout.getBounds().getWidth();
            if (tw > (float)w * 0.9f) {
                font = font.deriveFont(Math.max(10.0f, font.getSize2D() * (float)w * 0.9f / tw));
                layout = new TextLayout(caption.text, font, g.getFontRenderContext());
                tw = (float)layout.getBounds().getWidth();
            }
            float th = (float)layout.getBounds().getHeight();
            float x = ((float)w - tw) / 2.0f;
            float y = caption.place == 0 ? (float)h * 0.08f + th : (caption.place == 1 ? ((float)h + th) / 2.0f : (float)h * 0.92f);
            Shape shape = layout.getOutline(AffineTransform.getTranslateInstance(x, y));
            g.setStroke(new BasicStroke(Math.max(2.0f, (float)h / 160.0f), 1, 1));
            g.setColor(new Color(0, 0, 0, 200));
            g.draw(shape);
            g.setColor(new Color(caption.colour, false));
            g.fill(shape);
        }
    }
}

