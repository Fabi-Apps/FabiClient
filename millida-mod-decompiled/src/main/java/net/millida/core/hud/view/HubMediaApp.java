/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import javax.imageio.ImageIO;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.view.Hub;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HubPageApp;
import net.millida.core.hud.view.HubShots;
import net.millida.core.hud.view.HubWindow;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.PackBrowser;
import net.millida.core.i18n.Lang;
import net.millida.core.packs.PackCatalog;

final class HubMediaApp
extends HubPageApp {
    static final String FOLDER = "screenshots";
    static final long LIST_MILLIS = 3000L;
    static final int MAX_SHOTS = 300;
    static final int SLOTS = 24;
    static final long UNDO_MILLIS = 10000L;
    private static final ExecutorService DECODER = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "millida-hub-shots");
            thread.setDaemon(true);
            thread.setPriority(1);
            return thread;
        }
    });
    private boolean clips;
    private List<File> shots = Collections.emptyList();
    private long listedAt;
    private final HubShots bin = new HubShots(new File("screenshots"));
    private File opened;
    private boolean confirming;
    private HubShots.Removed removed;
    private long removedAt;
    private int scroll;
    private int scrollMax;
    private long frameCount;
    private final Map<String, PackCatalog.Picture> pictures = new HashMap<String, PackCatalog.Picture>();
    private final Set<String> loading = new HashSet<String>();
    private final Textures small = new Textures(PackCatalog.Shape.COVER, 24);
    private final Textures large = new Textures(PackCatalog.Shape.LARGE, 2);

    HubMediaApp() {
        super("media", "hub.app.media", "h-media", -7709450, 840, 580, HudMenu.Page.REWIND);
    }

    @Override
    int[] place(int hubWidth, int hubHeight) {
        return HubWindow.centred(hubWidth, hubHeight, 840, Math.min(580, hubHeight - 220), 2);
    }

    @Override
    void render(final HubFrame frame, int x, int y, int width, int height) {
        ++this.frameCount;
        float row = frame.u(34.0f);
        float cx = x;
        cx += frame.chip(cx, y, Lang.tr("hub.media.shots"), String.valueOf(this.shots().size()), !this.clips, "hub:media:shots", new Runnable(){

            @Override
            public void run() {
                HubMediaApp.this.clips = false;
            }
        }) + frame.u(4.0f);
        frame.chip(cx, y, Lang.tr("hub.media.clips"), null, this.clips, "hub:media:clips", new Runnable(){

            @Override
            public void run() {
                HubMediaApp.this.clips = true;
                HubMediaApp.this.opened = null;
                HubMediaApp.this.confirming = false;
            }
        });
        String folder = Lang.tr("hub.media.folder");
        float fw = frame.buttonWidth(folder);
        frame.button((float)(x + width) - fw, y, fw, row, folder, MenuLook.Kind.DARK, "hub:media:folder", new Runnable(){

            @Override
            public void run() {
                File dir = new File(HubMediaApp.FOLDER);
                if (!dir.isDirectory() && !dir.mkdirs()) {
                    frame.say(Lang.tr("hub.media.no_folder"));
                    return;
                }
                if (!Hub.openFile(dir)) {
                    frame.say(Lang.tr("hub.media.no_folder"));
                }
            }
        });
        if (!this.clips && this.opened == null) {
            String hint = Lang.tr("hub.media.keys");
            float hw = frame.width(hint, frame.u(12.0f), false);
            if ((float)(x + width) - fw - frame.u(12.0f) - hw > cx + frame.u(140.0f)) {
                frame.text(hint, (float)(x + width) - fw - frame.u(12.0f) - hw, (float)y + (row - frame.u(12.0f) * 1.2f) / 2.0f, frame.u(12.0f), -2131890194);
            }
        }
        int top = Math.round((float)y + row + frame.u(10.0f));
        int rest = y + height - top;
        if (this.clips) {
            super.render(frame, x, top, width, rest);
            return;
        }
        rest -= this.undo(frame, x, y + height, width);
        if (this.opened != null) {
            this.big(frame, x, top, width, rest);
            return;
        }
        this.gallery(frame, x, top, width, rest);
    }

    private void gallery(HubFrame frame, int x, int y, int width, int height) {
        List<File> list = this.shots();
        if (list.isEmpty()) {
            frame.empty(x, y, width, height, "image", Lang.tr("hub.media.empty"), Lang.tr("hub.media.empty_hint"));
            this.scrollMax = 0;
            return;
        }
        float gap = frame.u(10.0f);
        int columns = Math.max(1, (int)(((float)width + gap) / (frame.u(200.0f) + gap)));
        float tileW = ((float)width - gap * (float)(columns - 1)) / (float)columns;
        float imageH = tileW * 9.0f / 16.0f;
        float tileH = imageH + frame.u(8.0f) + frame.u(13.0f) * 1.3f + frame.u(12.0f) * 1.3f + frame.u(6.0f);
        int rows = (list.size() + columns - 1) / columns;
        int content = Math.round((float)rows * tileH + (float)(rows - 1) * gap);
        this.scrollMax = Math.max(0, content - height);
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        SimpleDateFormat format = new SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.ROOT);
        for (int i = 0; i < list.size(); ++i) {
            final File file = list.get(i);
            float tx = (float)x + (float)(i % columns) * (tileW + gap);
            float ty = (float)y + (float)(i / columns) * (tileH + gap) - (float)this.scroll;
            if (ty + tileH < (float)y || ty > (float)(y + height)) continue;
            boolean over = frame.over(tx, ty, tileW, tileH) && frame.mouseY >= y && frame.mouseY < y + height;
            float lit = frame.hover("hub:shot:" + file.getName(), over);
            if (!this.thumb(frame, file, PackCatalog.Shape.COVER, this.small, tx, ty, tileW, imageH)) {
                frame.plate(tx, ty, tileW, imageH, -15790063);
            }
            if (lit > 0.0f) {
                frame.rect(tx, ty, tileW, imageH, Math.round(lit * 26.0f) << 24 | 0xFFFFFF);
            }
            float ny = ty + imageH + frame.u(8.0f);
            frame.bold(frame.fit(HubMediaApp.title(file), frame.u(13.0f), true, tileW), tx, ny, frame.u(13.0f), -1183762);
            frame.text(format.format(new Date(file.lastModified())), tx, ny + frame.u(13.0f) * 1.3f, frame.u(12.0f), -2131890194);
            float visibleTop = Math.max(ty, (float)y);
            float visibleBottom = Math.min(ty + tileH, (float)(y + height));
            frame.hit(tx, visibleTop, tileW, visibleBottom - visibleTop, new Runnable(){

                @Override
                public void run() {
                    HubMediaApp.this.opened = file;
                    HubMediaApp.this.confirming = false;
                }
            });
        }
    }

    private void big(final HubFrame frame, int x, int y, int full, int height) {
        int width = full;
        final File file = this.opened;
        String back = Lang.tr("hub.media.back");
        float bw = frame.buttonWidth(back) + frame.u(18.0f);
        frame.button(x, y, bw, frame.u(32.0f), back, MenuLook.Kind.DARK, "hub:media:back", new Runnable(){

            @Override
            public void run() {
                HubMediaApp.this.opened = null;
                HubMediaApp.this.confirming = false;
            }
        });
        if (this.confirming) {
            this.confirm(frame, file, (float)x + bw + frame.u(12.0f), y, x + width);
            this.preview(frame, file, x, (float)y + frame.u(42.0f), width, (float)height - frame.u(42.0f));
            return;
        }
        String delete = Lang.tr("hub.media.delete");
        float dw = frame.buttonWidth(delete);
        frame.button((float)(x + width) - dw, y, dw, frame.u(32.0f), delete, MenuLook.Kind.DANGER, "hub:media:delete", new Runnable(){

            @Override
            public void run() {
                HubMediaApp.this.confirming = true;
            }
        });
        String open = Lang.tr("hub.media.open");
        float ow = frame.buttonWidth(open);
        frame.button((float)(x + (width -= Math.round(dw + frame.u(8.0f)))) - ow, y, ow, frame.u(32.0f), open, MenuLook.Kind.GREEN, "hub:media:open", new Runnable(){

            @Override
            public void run() {
                if (!file.isFile() || !Hub.openFile(file)) {
                    frame.say(Lang.tr("hub.media.no_open"));
                }
            }
        });
        float tx = (float)x + bw + frame.u(12.0f);
        frame.bold(frame.fit(HubMediaApp.title(file), frame.u(14.0f), true, (float)(x + width) - ow - frame.u(12.0f) - tx), tx, (float)y + frame.u(2.0f), frame.u(14.0f), -1183762);
        frame.text(Lang.tr("hub.media.shot"), tx, (float)y + frame.u(2.0f) + frame.u(14.0f) * 1.25f, frame.u(12.0f), -2131890194);
        this.preview(frame, file, x, (float)y + frame.u(42.0f), full, (float)height - frame.u(42.0f));
    }

    private void confirm(final HubFrame frame, final File file, float x, float y, float right) {
        String yes = Lang.tr("hub.media.delete_yes");
        String no = Lang.tr("hub.media.delete_no");
        float yw = frame.buttonWidth(yes);
        float nw = frame.buttonWidth(no);
        frame.button(right - nw, y, nw, frame.u(32.0f), no, MenuLook.Kind.DARK, "hub:media:keep", new Runnable(){

            @Override
            public void run() {
                HubMediaApp.this.confirming = false;
            }
        });
        float yx = right - nw - frame.u(8.0f) - yw;
        frame.button(yx, y, yw, frame.u(32.0f), yes, MenuLook.Kind.DANGER, "hub:media:delete_yes", new Runnable(){

            @Override
            public void run() {
                HubMediaApp.this.remove(frame, file);
            }
        });
        float size = frame.u(13.0f);
        frame.text(frame.fit(Lang.tr("hub.media.delete_ask"), size, false, yx - frame.u(12.0f) - x), x, y + (frame.u(32.0f) - size * 1.2f) / 2.0f, size, -1460801554);
    }

    private void remove(HubFrame frame, File file) {
        this.confirming = false;
        try {
            this.removed = this.bin.remove(file);
        }
        catch (IOException failed) {
            System.err.println("FabiClient: screenshot was not deleted: " + failed);
            frame.say(Lang.tr("hub.media.delete_failed"));
            return;
        }
        this.removedAt = System.currentTimeMillis();
        this.opened = null;
        this.listedAt = 0L;
    }

    private void restore(HubFrame frame) {
        HubShots.Removed last = this.removed;
        this.removed = null;
        try {
            this.bin.restore(last);
        }
        catch (IOException failed) {
            System.err.println("FabiClient: screenshot was not put back: " + failed);
            frame.say(Lang.tr("hub.media.restore_failed"));
        }
        this.listedAt = 0L;
    }

    private int undo(final HubFrame frame, float x, float bottom, float width) {
        if (this.removed == null) {
            return 0;
        }
        if (System.currentTimeMillis() - this.removedAt > 10000L) {
            this.removed = null;
            return 0;
        }
        float row = frame.u(40.0f);
        float y = bottom - row;
        frame.panel(x, y, width, row);
        String back = Lang.tr("hub.media.restore");
        float bw = frame.buttonWidth(back);
        frame.button(x + width - bw - frame.u(6.0f), y + frame.u(5.0f), bw, row - frame.u(10.0f), back, MenuLook.Kind.DARK, "hub:media:restore", new Runnable(){

            @Override
            public void run() {
                HubMediaApp.this.restore(frame);
            }
        });
        float size = frame.u(13.0f);
        frame.text(frame.fit(Lang.tr("hub.media.deleted"), size, false, width - bw - frame.u(30.0f)), x + frame.u(12.0f), y + (row - size * 1.2f) / 2.0f, size, -1183762);
        return Math.round(row + frame.u(8.0f));
    }

    private void preview(HubFrame frame, File file, float x, float top, float width, float room) {
        float w = width;
        float h = w * 9.0f / 16.0f;
        if (h > room) {
            h = room;
            w = h * 16.0f / 9.0f;
        }
        if (!this.thumb(frame, file, PackCatalog.Shape.LARGE, this.large, x + (width - w) / 2.0f, top, w, h) && !this.thumb(frame, file, PackCatalog.Shape.COVER, this.small, x + (width - w) / 2.0f, top, w, h)) {
            frame.plate(x + (width - w) / 2.0f, top, w, h, -15790063);
        }
    }

    private boolean thumb(HubFrame frame, File file, PackCatalog.Shape shape, Textures slots, float x, float y, float w, float h) {
        PackCatalog.Picture picture = this.picture(file, shape);
        if (picture == null) {
            return false;
        }
        HudCanvas canvas = frame.canvas;
        String key = shape.name() + ":" + file.getPath() + "@" + file.lastModified();
        Object texture = slots.get(canvas, key, picture, this.frameCount, frame.modern(), Math.round(frame.u(frame.modern() ? 8.0f : 4.0f) / Math.max(1.0f, w) * (float)picture.width));
        if (texture == null) {
            return false;
        }
        int scale = Math.max(1, canvas.guiScale());
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        boolean drawn = canvas.image(texture, Math.round(x * (float)scale), Math.round(y * (float)scale), Math.round(w * (float)scale), Math.round(h * (float)scale), Gfx.fade(-1));
        canvas.pop();
        return drawn;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private PackCatalog.Picture picture(final File file, final PackCatalog.Shape shape) {
        final String key = shape.name() + ":" + file.getPath() + "@" + file.lastModified();
        Map<String, PackCatalog.Picture> map = this.pictures;
        synchronized (map) {
            PackCatalog.Picture known = this.pictures.get(key);
            if (known != null || this.loading.contains(key)) {
                return known;
            }
            this.loading.add(key);
        }
        DECODER.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                PackCatalog.Picture made = null;
                try {
                    BufferedImage image = ImageIO.read(file);
                    if (image != null) {
                        made = PackCatalog.fill(image, shape.width, shape.height);
                    }
                }
                catch (Exception unreadable) {
                    System.err.println("FabiClient: screenshot " + file.getName() + " unreadable: " + unreadable);
                }
                Map map = HubMediaApp.this.pictures;
                synchronized (map) {
                    if (made != null) {
                        HubMediaApp.this.pictures.put(key, made);
                    }
                    if (HubMediaApp.this.pictures.size() > 96) {
                        HubMediaApp.this.pictures.clear();
                        HubMediaApp.this.loading.clear();
                    }
                }
            }
        });
        return null;
    }

    private List<File> shots() {
        long now = System.currentTimeMillis();
        if (now - this.listedAt < 3000L && this.listedAt != 0L) {
            return this.shots;
        }
        this.listedAt = now;
        File[] listed = new File(FOLDER).listFiles();
        ArrayList<File> out = new ArrayList<File>();
        if (listed != null) {
            for (File file : listed) {
                if (!file.isFile() || !file.getName().toLowerCase(Locale.ROOT).endsWith(".png")) continue;
                out.add(file);
            }
        }
        File[] sorted = out.toArray(new File[0]);
        Arrays.sort(sorted, new Comparator<File>(){

            @Override
            public int compare(File a, File b) {
                return Long.compare(b.lastModified(), a.lastModified());
            }
        });
        this.shots = new ArrayList<File>(Arrays.asList(sorted).subList(0, Math.min(300, sorted.length)));
        if (this.opened != null && !this.opened.isFile()) {
            this.opened = null;
        }
        return this.shots;
    }

    private static String title(File file) {
        String name = file.getName();
        int dot = name.lastIndexOf(46);
        return dot > 0 ? name.substring(0, dot) : name;
    }

    @Override
    boolean click(int x, int y, int button) {
        return this.clips && super.click(x, y, button);
    }

    @Override
    boolean drag(int x, int y) {
        return this.clips && super.drag(x, y);
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        if (this.clips) {
            return super.scroll(x, y, amount);
        }
        if (this.opened != null) {
            return false;
        }
        this.scroll = Math.max(0, Math.min(this.scrollMax, this.scroll + (amount > 0.0 ? -40 : 40)));
        return true;
    }

    @Override
    boolean key(int code, boolean enter) {
        return this.clips && super.key(code, enter);
    }

    @Override
    boolean type(char character) {
        return this.clips && super.type(character);
    }

    @Override
    boolean backspace() {
        return this.clips && super.backspace();
    }

    @Override
    boolean typing() {
        return this.clips && super.typing();
    }

    @Override
    boolean pinnable() {
        return false;
    }

    private static final class Textures {
        final PackCatalog.Shape shape;
        final Object[] handles;
        final String[] keys;
        final long[] used;
        boolean refused;

        Textures(PackCatalog.Shape shape, int count) {
            this.shape = shape;
            this.handles = new Object[count];
            this.keys = new String[count];
            this.used = new long[count];
        }

        Object get(HudCanvas canvas, String key, PackCatalog.Picture picture, long frame, boolean round, int radius) {
            if (this.refused) {
                return null;
            }
            int free = 0;
            for (int i = 0; i < this.keys.length; ++i) {
                if (key.equals(this.keys[i]) && this.handles[i] != null) {
                    this.used[i] = frame;
                    return this.handles[i];
                }
                if (this.used[i] >= this.used[free]) continue;
                free = i;
            }
            if (this.used[free] == frame && this.keys[free] != null) {
                return null;
            }
            int[] pixels = PackBrowser.Slots.corners(picture, round, radius);
            String name = "hub.shots." + this.shape.name().toLowerCase(Locale.ROOT) + "." + free;
            try {
                if (this.handles[free] == null || !canvas.textureUpdate(this.handles[free], name, this.shape.width, this.shape.height, pixels)) {
                    this.handles[free] = canvas.texture(name, this.shape.width, this.shape.height, pixels);
                }
            }
            catch (RuntimeException unsupported) {
                this.handles[free] = null;
            }
            if (this.handles[free] == null) {
                this.refused = true;
                return null;
            }
            this.keys[free] = key;
            this.used[free] = frame;
            return this.handles[free];
        }
    }
}

