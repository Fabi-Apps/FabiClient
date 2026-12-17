/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.cache.TextureStore;
import net.millida.core.http.HttpTransport;
import net.millida.core.skin.PreviewEdge;
import net.millida.core.skin.SkinFront;
import net.millida.core.skin.SkinLayout;
import net.millida.core.skin.SkinTexture;

public final class TextureFetcher {
    public static final int MAX_BYTES = 0x200000;
    private static final String DATA_PREFIX = "data:";
    private static final byte[] PNG_MAGIC = new byte[]{-119, 80, 78, 71, 13, 10, 26, 10};
    private final HttpTransport transport;
    private final TextureStore store;
    private final SkinLayout layout;
    private final Map<String, int[]> sizes = new ConcurrentHashMap<String, int[]>();

    public TextureFetcher(HttpTransport transport, TextureStore store, SkinLayout layout) {
        this.transport = transport;
        this.store = store;
        this.layout = layout;
    }

    public byte[] fetch(SkinTexture texture) {
        if (texture == null) {
            return null;
        }
        byte[] data = this.fetchAsStored(texture);
        return data != null && texture.isBody() ? this.layout.fit(data) : data;
    }

    public byte[] cached(SkinTexture texture) {
        byte[] data;
        if (texture == null) {
            return null;
        }
        if (!texture.isRemote()) {
            byte[] local = TextureFetcher.readFile(texture.file());
            data = (byte[])(TextureFetcher.looksLikePng(local) ? local : null);
        } else {
            String url = texture.url();
            if (url.startsWith(DATA_PREFIX)) {
                data = TextureFetcher.inline(url);
            } else {
                String id = SkinFront.wanted(url) || !url.contains("/previews/") ? url : url + "|edge";
                data = this.store.read(TextureStore.digest(id.getBytes(Charset.forName("UTF-8"))));
                if (!TextureFetcher.looksLikePng(data)) {
                    return null;
                }
                this.noteSize(url, data);
            }
        }
        return data != null && texture.isBody() ? this.layout.fit(data) : data;
    }

    private byte[] fetchAsStored(SkinTexture texture) {
        byte[] out;
        if (!texture.isRemote()) {
            byte[] local = TextureFetcher.readFile(texture.file());
            return (byte[])(TextureFetcher.looksLikePng(local) ? local : null);
        }
        String url = texture.url();
        if (url.startsWith(DATA_PREFIX)) {
            return TextureFetcher.inline(url);
        }
        if (SkinFront.wanted(url)) {
            return this.flat(url);
        }
        boolean edged = url.contains("/previews/");
        String key = TextureStore.digest((edged ? url + "|edge" : url).getBytes(Charset.forName("UTF-8")));
        byte[] cached = this.store.read(key);
        if (TextureFetcher.looksLikePng(cached)) {
            this.noteSize(url, cached);
            return cached;
        }
        byte[] downloaded = this.transport.getBytes(url, 0x200000);
        if (!TextureFetcher.looksLikePng(downloaded)) {
            return null;
        }
        byte[] byArray = out = edged ? PreviewEdge.add(downloaded) : downloaded;
        if (!TextureFetcher.looksLikePng(out)) {
            out = downloaded;
        }
        this.store.write(key, out);
        this.noteSize(url, out);
        return out;
    }

    private byte[] flat(String url) {
        byte[] out;
        String key = TextureStore.digest(url.getBytes(Charset.forName("UTF-8")));
        byte[] cached = this.store.read(key);
        if (TextureFetcher.looksLikePng(cached)) {
            this.noteSize(url, cached);
            return cached;
        }
        byte[] source = this.transport.getBytes(SkinFront.source(url), 0x200000);
        byte[] byArray = out = TextureFetcher.looksLikePng(source) ? SkinFront.render(url, source) : null;
        if (!TextureFetcher.looksLikePng(out)) {
            return null;
        }
        this.store.write(key, out);
        this.noteSize(url, out);
        return out;
    }

    public int[] sizeOf(String url) {
        return url == null ? null : this.sizes.get(url);
    }

    private void noteSize(String url, byte[] png) {
        int[] size = TextureFetcher.sizeOfPng(png);
        if (size != null) {
            this.sizes.put(url, size);
        }
    }

    public static int[] sizeOfPng(byte[] data) {
        int[] nArray;
        if (!TextureFetcher.looksLikePng(data) || data.length < 24) {
            return null;
        }
        int width = (data[16] & 0xFF) << 24 | (data[17] & 0xFF) << 16 | (data[18] & 0xFF) << 8 | data[19] & 0xFF;
        int height = (data[20] & 0xFF) << 24 | (data[21] & 0xFF) << 16 | (data[22] & 0xFF) << 8 | data[23] & 0xFF;
        if (width <= 0 || height <= 0) {
            nArray = null;
        } else {
            int[] nArray2 = new int[2];
            nArray2[0] = width;
            nArray = nArray2;
            nArray2[1] = height;
        }
        return nArray;
    }

    static byte[] inline(String url) {
        int comma = url.indexOf(44);
        if (comma < 0 || !url.substring(0, comma).contains("base64")) {
            return null;
        }
        try {
            byte[] body = Base64.getDecoder().decode(url.substring(comma + 1).trim());
            return TextureFetcher.looksLikePng(body) && body.length <= 0x200000 ? body : null;
        }
        catch (IllegalArgumentException broken) {
            return null;
        }
    }

    static byte[] readFile(Path path) {
        try {
            if (!Files.isRegularFile(path, new LinkOption[0]) || Files.size(path) > 0x200000L) {
                return null;
            }
            return Files.readAllBytes(path);
        }
        catch (IOException e) {
            return null;
        }
    }

    public static boolean looksLikePng(byte[] data) {
        if (data == null || data.length < PNG_MAGIC.length + 8) {
            return false;
        }
        for (int i = 0; i < PNG_MAGIC.length; ++i) {
            if (data[i] == PNG_MAGIC[i]) continue;
            return false;
        }
        return true;
    }
}

