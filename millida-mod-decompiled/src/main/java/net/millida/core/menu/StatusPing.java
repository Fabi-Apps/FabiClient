/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.Charset;
import java.util.Base64;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.InitialDirContext;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.menu.Motd;
import net.millida.core.menu.ServerRow;

final class StatusPing {
    static final int DEFAULT_PORT = 25565;
    private static final int TIMEOUT_MILLIS = 4000;
    private static final long DEADLINE_MILLIS = 6000L;
    private static final int ICON_SIZE = 64;
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final Executor POOL = Executors.newFixedThreadPool(4, new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "FabiClient server ping");
            thread.setDaemon(true);
            return thread;
        }
    });

    private StatusPing() {
    }

    static void ask(final ServerRow row) {
        if (row.address.isEmpty()) {
            return;
        }
        POOL.execute(new Runnable(){

            @Override
            public void run() {
                try {
                    StatusPing.fill(row);
                    row.failed = false;
                }
                catch (IOException | RuntimeException unreachable) {
                    row.failed = true;
                }
                row.checked = true;
            }
        });
    }

    static String host(String address) {
        int colon = address.lastIndexOf(58);
        return colon > 0 && address.indexOf(58) == colon ? address.substring(0, colon) : address;
    }

    static int port(String address) {
        int colon = address.lastIndexOf(58);
        if (colon > 0 && address.indexOf(58) == colon) {
            try {
                return Integer.parseInt(address.substring(colon + 1).trim());
            }
            catch (NumberFormatException bad) {
                return 25565;
            }
        }
        return 25565;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void fill(ServerRow row) throws IOException {
        String[] srv;
        long deadline = System.currentTimeMillis() + 6000L;
        String host = StatusPing.host(row.address);
        int port = StatusPing.port(row.address);
        if (row.address.indexOf(58) < 0 && (srv = StatusPing.srv(host)) != null) {
            host = srv[0];
            port = Integer.parseInt(srv[1]);
        }
        Socket socket = new Socket();
        try {
            long started = System.nanoTime();
            socket.connect(new InetSocketAddress(host, port), (int)Math.min(4000L, StatusPing.left(deadline)));
            socket.setSoTimeout((int)Math.min(4000L, StatusPing.left(deadline)));
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(new Deadline(socket, deadline));
            ByteArrayOutputStream handshake = new ByteArrayOutputStream();
            DataOutputStream body = new DataOutputStream(handshake);
            StatusPing.writeVarInt(body, 0);
            StatusPing.writeVarInt(body, -1);
            byte[] hostBytes = host.getBytes(UTF8);
            StatusPing.writeVarInt(body, hostBytes.length);
            body.write(hostBytes);
            body.writeShort(port);
            StatusPing.writeVarInt(body, 1);
            StatusPing.writeVarInt(out, handshake.size());
            out.write(handshake.toByteArray());
            StatusPing.writeVarInt(out, 1);
            StatusPing.writeVarInt(out, 0);
            out.flush();
            StatusPing.readVarInt(in);
            int id = StatusPing.readVarInt(in);
            if (id != 0) {
                throw new IOException("unexpected packet " + id);
            }
            int length = StatusPing.readVarInt(in);
            if (length <= 0 || length > 0x100000) {
                throw new IOException("bad length");
            }
            byte[] json = new byte[length];
            in.readFully(json);
            row.pingMillis = (int)((System.nanoTime() - started) / 1000000L);
            JsonValue status = Json.parse(new String(json, UTF8));
            JsonValue players = status.get("players");
            row.favicon = StatusPing.icon(status.get("favicon").asString(""));
            row.motd = Motd.parse(status.get("description"));
            row.online = players.get("online").asInt(-1);
            row.max = players.get("max").asInt(-1);
        }
        finally {
            try {
                socket.close();
            }
            catch (IOException iOException) {}
        }
    }

    private static long left(long deadline) throws SocketTimeoutException {
        long left = deadline - System.currentTimeMillis();
        if (left <= 0L) {
            throw new SocketTimeoutException("status ping deadline");
        }
        return left;
    }

    private static String[] srv(String host) {
        try {
            Hashtable<String, String> env = new Hashtable<String, String>();
            env.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
            env.put("com.sun.jndi.dns.timeout.initial", "1500");
            env.put("com.sun.jndi.dns.timeout.retries", "1");
            Attributes found = new InitialDirContext(env).getAttributes("_minecraft._tcp." + host, new String[]{"SRV"});
            Attribute record = found.get("srv");
            if (record == null || record.size() == 0) {
                return null;
            }
            String[] parts = record.get(0).toString().split(" ");
            String target = parts[3].endsWith(".") ? parts[3].substring(0, parts[3].length() - 1) : parts[3];
            return new String[]{target, parts[2]};
        }
        catch (Exception none) {
            return null;
        }
    }

    static int[] icon(String favicon) {
        int comma = favicon.indexOf(44);
        if (comma < 0 || !favicon.startsWith("data:image/png")) {
            return null;
        }
        try {
            byte[] png = Base64.getMimeDecoder().decode(favicon.substring(comma + 1));
            BufferedImage image = StatusPing.decodeIcon(png);
            if (image == null) {
                return null;
            }
            int[] out = new int[1024];
            for (int y = 0; y < 32; ++y) {
                for (int x = 0; x < 32; ++x) {
                    out[y * 32 + x] = image.getRGB(x * image.getWidth() / 32, y * image.getHeight() / 32);
                }
            }
            return out;
        }
        catch (Exception bad) {
            return null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static BufferedImage decodeIcon(byte[] png) throws IOException {
        try (MemoryCacheImageInputStream stream = new MemoryCacheImageInputStream(new ByteArrayInputStream(png));){
            ImageReader reader;
            block10: {
                Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
                if (!readers.hasNext()) {
                    BufferedImage bufferedImage = null;
                    return bufferedImage;
                }
                reader = readers.next();
                try {
                    reader.setInput(stream, true, true);
                    if (reader.getWidth(0) == 64 && reader.getHeight(0) == 64) break block10;
                    BufferedImage bufferedImage = null;
                    reader.dispose();
                    return bufferedImage;
                }
                catch (Throwable throwable) {
                    reader.dispose();
                    throw throwable;
                }
            }
            BufferedImage bufferedImage = reader.read(0);
            reader.dispose();
            return bufferedImage;
        }
    }

    private static void writeVarInt(DataOutputStream out, int value) throws IOException {
        int rest = value;
        while ((rest & 0xFFFFFF80) != 0) {
            out.writeByte(rest & 0x7F | 0x80);
            rest >>>= 7;
        }
        out.writeByte(rest);
    }

    private static int readVarInt(DataInputStream in) throws IOException {
        int result = 0;
        for (int shift = 0; shift < 35; shift += 7) {
            int next = in.readUnsignedByte();
            result |= (next & 0x7F) << shift;
            if ((next & 0x80) != 0) continue;
            return result;
        }
        throw new IOException("varint too long");
    }

    private static final class Deadline
    extends FilterInputStream {
        private final Socket socket;
        private final long deadline;

        Deadline(Socket socket, long deadline) throws IOException {
            super(socket.getInputStream());
            this.socket = socket;
            this.deadline = deadline;
        }

        @Override
        public int read() throws IOException {
            this.socket.setSoTimeout((int)Math.min(4000L, StatusPing.left(this.deadline)));
            return super.read();
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            this.socket.setSoTimeout((int)Math.min(4000L, StatusPing.left(this.deadline)));
            return super.read(buffer, offset, length);
        }
    }
}

