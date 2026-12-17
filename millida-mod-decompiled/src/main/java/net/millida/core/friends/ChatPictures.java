/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.friends;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Base64;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.http.HttpTransport;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class ChatPictures {
    public static final int SIDE = 256;
    static final int MAX_SOURCE_SIDE = 512;
    static final int MAX_BODY_CHARS = 0x180000;
    static final int MAX_DECODED = 48;
    static final int MAX_RUNNING = 3;
    static final int SLOTS = 16;
    static final long RETRY_MILLIS = 60000L;
    static final String MESSAGES = "/friends/chat/message/";
    static final String STICKERS = "/chat/stickers/";
    private final Source source;
    private final Executor executor;
    private final Clock clock;
    private final String path;
    private final String textureName;
    private final Map<String, Entry> entries = new LinkedHashMap<String, Entry>(64, 0.75f, true);
    private final Deque<String> waiting = new ArrayDeque<String>();
    private final Slot[] slots = new Slot[16];
    private int running;
    private long frame;
    private boolean texturesRefused;

    public ChatPictures(Source source, Executor executor, Clock clock) {
        this(source, executor, clock, MESSAGES, "millida-chat-picture-");
    }

    ChatPictures(Source source, Executor executor, Clock clock, String path, String textureName) {
        this.path = path;
        this.textureName = textureName;
        this.source = source;
        this.executor = executor;
        this.clock = clock;
        for (int i = 0; i < 16; ++i) {
            this.slots[i] = new Slot(i);
        }
    }

    public synchronized Picture get(String messageId) {
        if (!FriendsCodec.userId(messageId)) {
            return null;
        }
        Entry entry = this.entries.get(messageId);
        if (entry == null) {
            entry = new Entry();
            this.entries.put(messageId, entry);
            this.queue(messageId, entry);
            this.trim();
            return null;
        }
        if (entry.picture == null && !entry.running && entry.failedAt != 0L && this.clock.millis() - entry.failedAt >= 60000L) {
            this.queue(messageId, entry);
        }
        return entry.picture;
    }

    public synchronized boolean failed(String messageId) {
        Entry entry = this.entries.get(messageId);
        return entry != null && entry.picture == null && !entry.running && entry.failedAt != 0L;
    }

    public synchronized void forgetWaiting() {
        for (String id : this.waiting) {
            Entry entry = this.entries.get(id);
            if (entry == null || entry.picture != null) continue;
            entry.running = false;
            this.entries.remove(id);
        }
        this.waiting.clear();
    }

    public void frame() {
        ++this.frame;
    }

    public boolean draw(HudCanvas canvas, String messageId, Picture picture, float x, float y, float width, float height) {
        if (picture == null || this.texturesRefused) {
            return false;
        }
        Slot slot = this.slotFor(canvas, messageId, picture);
        if (slot == null) {
            return false;
        }
        int scale = Math.max(1, canvas.guiScale());
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        boolean drawn = canvas.imageRegion(slot.texture, Math.round(x * (float)scale), Math.round(y * (float)scale), Math.round(width * (float)scale), Math.round(height * (float)scale), 256, 256, 0, 0, picture.width, picture.height, Gfx.fade(-1));
        canvas.pop();
        return drawn;
    }

    private Slot slotFor(HudCanvas canvas, String messageId, Picture picture) {
        Slot oldest = null;
        for (Slot slot : this.slots) {
            if (messageId.equals(slot.messageId) && slot.texture != null) {
                slot.usedFrame = this.frame;
                return slot;
            }
            if (slot.usedFrame == this.frame || oldest != null && slot.usedFrame >= oldest.usedFrame) continue;
            oldest = slot;
        }
        if (oldest == null) {
            return null;
        }
        int[] pixels = ChatPictures.slotPixels(picture);
        String key = this.textureName + oldest.index;
        if (oldest.texture == null) {
            oldest.texture = canvas.texture(key, 256, 256, pixels);
            if (oldest.texture == null) {
                this.texturesRefused = true;
                return null;
            }
        } else if (!canvas.textureUpdate(oldest.texture, key, 256, 256, pixels)) {
            return null;
        }
        oldest.messageId = messageId;
        oldest.usedFrame = this.frame;
        return oldest;
    }

    static int[] slotPixels(Picture picture) {
        int[] out = new int[65536];
        for (int row = 0; row < picture.height; ++row) {
            System.arraycopy(picture.argb, row * picture.width, out, row * 256, picture.width);
        }
        return out;
    }

    private void queue(String messageId, Entry entry) {
        entry.running = true;
        entry.failedAt = 0L;
        this.waiting.remove(messageId);
        this.waiting.addFirst(messageId);
        this.pump();
    }

    private void pump() {
        while (this.running < 3 && !this.waiting.isEmpty()) {
            final String id = this.waiting.pollFirst();
            ++this.running;
            this.executor.execute(new Runnable(){

                @Override
                public void run() {
                    Picture made = null;
                    try {
                        HttpTransport.Reply reply = ChatPictures.this.source.get(ChatPictures.this.path + id + "/preview");
                        made = reply.success() ? ChatPictures.decode(reply.body()) : null;
                    }
                    catch (Throwable throwable) {
                        ChatPictures.this.finished(id, made);
                        throw throwable;
                    }
                    ChatPictures.this.finished(id, made);
                }
            });
        }
    }

    private synchronized void finished(String id, Picture made) {
        --this.running;
        Entry entry = this.entries.get(id);
        if (entry != null) {
            entry.running = false;
            entry.picture = made;
            entry.failedAt = made == null ? Math.max(1L, this.clock.millis()) : 0L;
        }
        this.pump();
    }

    private void trim() {
        Iterator<Map.Entry<String, Entry>> each = this.entries.entrySet().iterator();
        while (this.entries.size() > 48 && each.hasNext()) {
            Map.Entry<String, Entry> next = each.next();
            if (next.getValue().running) continue;
            each.remove();
        }
    }

    static Picture decode(String body) {
        byte[] png;
        if (body == null || body.length() > 0x180000) {
            return null;
        }
        JsonValue root = Json.parse(body);
        if (!"image/png".equals(root.get("mime").asString(null))) {
            return null;
        }
        try {
            png = Base64.getDecoder().decode(root.get("data").asString(""));
        }
        catch (IllegalArgumentException broken) {
            return null;
        }
        return ChatPictures.png(png);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Picture png(byte[] png) {
        if (png == null || png.length < 8 || (png[0] & 0xFF) != 137 || png[1] != 80 || png[2] != 78 || png[3] != 71) {
            return null;
        }
        Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("png");
        if (!readers.hasNext()) {
            return null;
        }
        ImageReader reader = readers.next();
        try {
            int height;
            int width;
            MemoryCacheImageInputStream input;
            block16: {
                Picture picture;
                input = new MemoryCacheImageInputStream(new ByteArrayInputStream(png));
                try {
                    reader.setInput(input, true, true);
                    width = reader.getWidth(0);
                    height = reader.getHeight(0);
                    if (width > 0 && height > 0 && width <= 512 && height <= 512) break block16;
                    picture = null;
                }
                catch (Throwable throwable) {
                    try {
                        try {
                            input.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                        throw throwable;
                    }
                    catch (IOException unreadable) {
                        Picture picture2 = null;
                        return picture2;
                    }
                    catch (RuntimeException unreadable) {
                        Picture picture3 = null;
                        return picture3;
                    }
                }
                input.close();
                return picture;
            }
            BufferedImage image = reader.read(0);
            int[] argb = new int[width * height];
            image.getRGB(0, 0, width, height, argb, 0, width);
            Picture picture = ChatPictures.fit(width, height, argb);
            input.close();
            return picture;
        }
        finally {
            reader.dispose();
        }
    }

    static Picture fit(int width, int height, int[] argb) {
        if (width <= 256 && height <= 256) {
            return new Picture(width, height, argb);
        }
        float factor = Math.min(256.0f / (float)width, 256.0f / (float)height);
        int w = Math.max(1, Math.round((float)width * factor));
        int h = Math.max(1, Math.round((float)height * factor));
        int[] out = new int[w * h];
        for (int y = 0; y < h; ++y) {
            int sy = Math.min(height - 1, (int)((float)y / factor));
            for (int x = 0; x < w; ++x) {
                out[y * w + x] = argb[sy * width + Math.min(width - 1, (int)((float)x / factor))];
            }
        }
        return new Picture(w, h, out);
    }

    public static final class Picture {
        public final int width;
        public final int height;
        final int[] argb;

        Picture(int width, int height, int[] argb) {
            this.width = width;
            this.height = height;
            this.argb = argb;
        }
    }

    public static interface Source {
        public HttpTransport.Reply get(String var1);
    }

    public static interface Clock {
        public long millis();
    }

    private static final class Slot {
        final int index;
        Object texture;
        String messageId;
        long usedFrame = -1L;

        Slot(int index) {
            this.index = index;
        }
    }

    private static final class Entry {
        Picture picture;
        long failedAt;
        boolean running;

        private Entry() {
        }
    }
}

