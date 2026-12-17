/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.realtime;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.net.ssl.SNIHostName;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import net.millida.core.http.FallbackTls;

public final class WebSocketClient {
    public static final int MAX_MESSAGE_BYTES = 0x100000;
    public static final int READ_TIMEOUT_MILLIS = 60000;
    public static final int CONNECT_TIMEOUT_MILLIS = 10000;
    public static final int CLOSE_NORMAL = 1000;
    public static final int CLOSE_PROTOCOL = 1002;
    public static final int CLOSE_UNSUPPORTED = 1003;
    public static final int CLOSE_NO_STATUS = 1005;
    public static final int CLOSE_ABNORMAL = 1006;
    public static final int CLOSE_BAD_DATA = 1007;
    public static final int CLOSE_TOO_BIG = 1009;
    public static final int CLOSE_INTERNAL = 1011;
    static final int MAX_HEAD_BYTES = 16384;
    static final String ACCEPT_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11";
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final Charset ASCII = Charset.forName("US-ASCII");
    private static final int OP_CONTINUATION = 0;
    private static final int OP_TEXT = 1;
    private static final int OP_BINARY = 2;
    private static final int OP_CLOSE = 8;
    private static final int OP_PING = 9;
    private static final int OP_PONG = 10;
    private final Socket socket;
    private final InputStream in;
    private final OutputStream out;
    private final Listener listener;
    private final SecureRandom random;
    private final Object writeLock = new Object();
    private final AtomicBoolean finished = new AtomicBoolean();
    private volatile boolean closeSent;

    private WebSocketClient(Socket socket, InputStream in, OutputStream out, Listener listener, SecureRandom random) {
        this.socket = socket;
        this.in = in;
        this.out = out;
        this.listener = listener;
        this.random = random;
    }

    public static Connector tls() {
        return new Connector(){

            @Override
            public Socket open(String host, int port) throws IOException {
                Socket plain = FallbackTls.socket();
                try {
                    plain.connect(new InetSocketAddress(host, port), 10000);
                    plain.setSoTimeout(10000);
                    SSLSocket secure = (SSLSocket)((SSLSocketFactory)SSLSocketFactory.getDefault()).createSocket(plain, host, port, true);
                    SSLParameters parameters = secure.getSSLParameters();
                    parameters.setEndpointIdentificationAlgorithm("HTTPS");
                    parameters.setServerNames(Collections.singletonList(new SNIHostName(host)));
                    secure.setSSLParameters(parameters);
                    secure.startHandshake();
                    return secure;
                }
                catch (IOException e) {
                    WebSocketClient.closeQuietly(plain);
                    throw e;
                }
                catch (RuntimeException e) {
                    WebSocketClient.closeQuietly(plain);
                    throw new IOException("tls setup failed for " + host, e);
                }
            }
        };
    }

    public static WebSocketClient connect(URI uri, Connector connector, String userAgent, Listener listener) throws IOException {
        return WebSocketClient.connect(uri, connector, userAgent, listener, 60000);
    }

    public static Connector plain() {
        return new Connector(){

            @Override
            public Socket open(String host, int port) throws IOException {
                Socket socket = new Socket();
                try {
                    socket.connect(new InetSocketAddress(host, port), 10000);
                    return socket;
                }
                catch (IOException e) {
                    WebSocketClient.closeQuietly(socket);
                    throw e;
                }
            }
        };
    }

    public static WebSocketClient connect(URI uri, Connector connector, String userAgent, Listener listener, int readTimeoutMillis) throws IOException {
        return WebSocketClient.connect(uri, connector, userAgent, Collections.emptyMap(), listener, readTimeoutMillis);
    }

    public static WebSocketClient connect(URI uri, Connector connector, String userAgent, Map<String, String> headers, Listener listener, int readTimeoutMillis) throws IOException {
        String host = uri.getHost();
        if (host == null || host.isEmpty()) {
            throw new IOException("socket address has no host");
        }
        boolean secure = "wss".equalsIgnoreCase(uri.getScheme());
        int port = uri.getPort() > 0 ? uri.getPort() : (secure ? 443 : 80);
        Socket socket = connector.open(host, port);
        try {
            socket.setSoTimeout(readTimeoutMillis);
            socket.setTcpNoDelay(true);
            BufferedInputStream in = new BufferedInputStream(socket.getInputStream());
            BufferedOutputStream out = new BufferedOutputStream(socket.getOutputStream());
            SecureRandom random = new SecureRandom();
            String key = WebSocketClient.newKey(random);
            ((OutputStream)out).write(WebSocketClient.request(uri, host, port, secure, key, userAgent, headers).getBytes(ASCII));
            ((OutputStream)out).flush();
            WebSocketClient.verify(WebSocketClient.readHead(in), key);
            WebSocketClient client = new WebSocketClient(socket, in, out, listener, random);
            client.startReader();
            return client;
        }
        catch (IOException e) {
            WebSocketClient.closeQuietly(socket);
            throw e;
        }
        catch (RuntimeException e) {
            WebSocketClient.closeQuietly(socket);
            throw new IOException("socket handshake failed", e);
        }
    }

    public boolean open() {
        return !this.finished.get();
    }

    public boolean send(String text) {
        if (this.finished.get() || this.closeSent) {
            return false;
        }
        try {
            this.writeFrame(1, text.getBytes(UTF8));
            return true;
        }
        catch (IOException e) {
            this.finish(1006, "write failed: " + e.getMessage());
            return false;
        }
    }

    public void close(int code, String reason) {
        this.sendClose(code, reason);
        this.finish(code, reason);
    }

    static String newKey(SecureRandom random) {
        byte[] nonce = new byte[16];
        random.nextBytes(nonce);
        return Base64.getEncoder().encodeToString(nonce);
    }

    static String expectedAccept(String key) {
        try {
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            return Base64.getEncoder().encodeToString(sha1.digest((key + ACCEPT_GUID).getBytes(ASCII)));
        }
        catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-1 is required by every Java runtime", e);
        }
    }

    private static String request(URI uri, String host, int port, boolean secure, String key, String userAgent, Map<String, String> headers) {
        String path;
        String string = path = uri.getRawPath() == null || uri.getRawPath().isEmpty() ? "/" : uri.getRawPath();
        if (uri.getRawQuery() != null) {
            path = path + "?" + uri.getRawQuery();
        }
        boolean defaultPort = port == (secure ? 443 : 80);
        String hostHeader = host.indexOf(58) >= 0 && !host.startsWith("[") ? "[" + host + "]" : host;
        StringBuilder head = new StringBuilder();
        head.append("GET ").append(path).append(" HTTP/1.1\r\n");
        head.append("Host: ").append(hostHeader).append(defaultPort ? "" : ":" + port).append("\r\n");
        head.append("Upgrade: websocket\r\n");
        head.append("Connection: Upgrade\r\n");
        head.append("Sec-WebSocket-Key: ").append(key).append("\r\n");
        head.append("Sec-WebSocket-Version: 13\r\n");
        if (userAgent != null && !userAgent.isEmpty()) {
            head.append("User-Agent: ").append(userAgent.replaceAll("[\\r\\n]", "")).append("\r\n");
        }
        for (Map.Entry<String, String> header : headers.entrySet()) {
            head.append(header.getKey().replaceAll("[\\r\\n:]", "")).append(": ").append(header.getValue().replaceAll("[\\r\\n]", "")).append("\r\n");
        }
        head.append("\r\n");
        return head.toString();
    }

    private static String readHead(InputStream in) throws IOException {
        ByteArrayOutputStream head = new ByteArrayOutputStream();
        int matched = 0;
        while (matched < 4) {
            boolean expected;
            int next = in.read();
            if (next < 0) {
                throw new EOFException("socket closed during handshake");
            }
            head.write(next);
            if (head.size() > 16384) {
                throw new IOException("handshake answer too long");
            }
            boolean bl = matched % 2 == 0 ? next == 13 : (expected = next == 10);
            matched = expected ? matched + 1 : (next == 13 ? 1 : 0);
        }
        return new String(head.toByteArray(), ASCII);
    }

    static void verify(String head, String key) throws IOException {
        String[] status;
        String[] lines = head.split("\r\n");
        String[] stringArray = status = lines.length == 0 ? new String[]{} : lines[0].split(" ");
        if (status.length < 2 || !status[0].startsWith("HTTP/1.1") || !"101".equals(status[1])) {
            throw new IOException("socket upgrade refused: " + (lines.length == 0 ? "" : lines[0]));
        }
        HashMap<String, String> headers = new HashMap<String, String>();
        for (int i = 1; i < lines.length; ++i) {
            int colon = lines[i].indexOf(58);
            if (colon <= 0) continue;
            headers.put(lines[i].substring(0, colon).trim().toLowerCase(Locale.ROOT), lines[i].substring(colon + 1).trim());
        }
        if (!"websocket".equalsIgnoreCase((String)headers.get("upgrade"))) {
            throw new IOException("socket upgrade answered without websocket");
        }
        String connection = (String)headers.get("connection");
        if (connection == null || !connection.toLowerCase(Locale.ROOT).contains("upgrade")) {
            throw new IOException("socket upgrade answered without connection upgrade");
        }
        if (!WebSocketClient.expectedAccept(key).equals(headers.get("sec-websocket-accept"))) {
            throw new IOException("socket upgrade answered with a wrong accept key");
        }
        String extensions = (String)headers.get("sec-websocket-extensions");
        if (extensions != null && !extensions.isEmpty()) {
            throw new IOException("socket upgrade forced extensions that were not asked for");
        }
    }

    private void startReader() {
        Thread reader = new Thread(new Runnable(){

            @Override
            public void run() {
                WebSocketClient.this.readLoop();
            }
        }, "millida-realtime-read");
        reader.setDaemon(true);
        reader.start();
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private void readLoop() {
        ByteArrayOutputStream message = null;
        boolean text = false;
        try {
            while (!this.finished.get()) {
                String decoded;
                boolean continuation;
                int first = this.readByte();
                int second = this.readByte();
                boolean fin = (first & 0x80) != 0;
                int opcode = first & 0xF;
                if ((first & 0x70) != 0 || (second & 0x80) != 0) {
                    this.fail(1002, "reserved bits or a masked server frame");
                    return;
                }
                long length = second & 0x7F;
                if (length == 126L) {
                    length = this.readLength(2);
                } else if (length == 127L) {
                    length = this.readLength(8);
                }
                if ((opcode & 8) != 0) {
                    if (!fin || length > 125L) {
                        this.fail(1002, "fragmented or oversized control frame");
                        return;
                    }
                    if (this.control(opcode, this.readFully((int)length))) continue;
                    return;
                }
                boolean bl = continuation = opcode == 0;
                if (continuation ? message == null : message != null || opcode != 1 && opcode != 2) {
                    this.fail(1002, "unexpected frame opcode " + opcode);
                    return;
                }
                long total = (message == null ? 0L : (long)message.size()) + length;
                if (length < 0L || total > 0x100000L) {
                    this.fail(1009, "message over 1048576 bytes");
                    return;
                }
                byte[] payload = this.readFully((int)length);
                if (message == null) {
                    message = new ByteArrayOutputStream();
                    text = opcode == 1;
                }
                message.write(payload, 0, payload.length);
                if (!fin) continue;
                byte[] whole = message.toByteArray();
                message = null;
                if (!text) {
                    this.fail(1003, "binary messages are not part of the json protocol");
                    return;
                }
                try {
                    decoded = WebSocketClient.decode(whole);
                }
                catch (CharacterCodingException e) {
                    this.fail(1007, "message is not valid utf-8");
                    return;
                }
                try {
                    this.listener.message(decoded);
                }
                catch (RuntimeException e) {
                    this.fail(1011, "message handler failed: " + e);
                    return;
                }
            }
        }
        catch (SocketTimeoutException e) {
            this.fail(1006, "server silent for too long");
            return;
        }
        catch (IOException e) {
            this.finish(1006, "connection lost: " + e.getMessage());
        }
    }

    private boolean control(int opcode, byte[] payload) throws IOException {
        if (opcode == 9) {
            this.writeFrame(10, payload);
            return true;
        }
        if (opcode == 10) {
            return true;
        }
        if (opcode == 8) {
            String reason;
            int code = payload.length >= 2 ? (payload[0] & 0xFF) << 8 | payload[1] & 0xFF : 1005;
            try {
                reason = payload.length > 2 ? WebSocketClient.decode(Arrays.copyOfRange(payload, 2, payload.length)) : "";
            }
            catch (CharacterCodingException e) {
                reason = "";
            }
            this.sendClose(code == 1005 ? 1000 : code, "");
            this.finish(code, reason);
            return false;
        }
        this.fail(1002, "unknown control opcode " + opcode);
        return false;
    }

    private void fail(int code, String reason) {
        this.sendClose(code, reason);
        this.finish(code, reason);
    }

    private void sendClose(int code, String reason) {
        if (this.finished.get() || this.closeSent) {
            return;
        }
        this.closeSent = true;
        byte[] text = reason == null ? new byte[]{} : reason.getBytes(UTF8);
        int reasonLength = Math.min(text.length, 123);
        byte[] payload = new byte[2 + reasonLength];
        payload[0] = (byte)(code >> 8);
        payload[1] = (byte)code;
        System.arraycopy(text, 0, payload, 2, reasonLength);
        try {
            this.writeFrame(8, payload);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    private void finish(int code, String reason) {
        if (!this.finished.compareAndSet(false, true)) {
            return;
        }
        WebSocketClient.closeQuietly(this.socket);
        try {
            this.listener.closed(code, reason == null ? "" : reason);
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void writeFrame(int opcode, byte[] payload) throws IOException {
        byte[] mask = new byte[4];
        Object object = this.writeLock;
        synchronized (object) {
            this.random.nextBytes(mask);
            int length = payload.length;
            this.out.write(0x80 | opcode);
            if (length < 126) {
                this.out.write(0x80 | length);
            } else if (length <= 65535) {
                this.out.write(254);
                this.out.write(length >> 8);
                this.out.write(length);
            } else {
                this.out.write(255);
                for (int shift = 56; shift >= 0; shift -= 8) {
                    this.out.write((int)((long)length >> shift));
                }
            }
            this.out.write(mask);
            byte[] masked = new byte[length];
            for (int i = 0; i < length; ++i) {
                masked[i] = (byte)(payload[i] ^ mask[i & 3]);
            }
            this.out.write(masked);
            this.out.flush();
        }
    }

    private int readByte() throws IOException {
        int value = this.in.read();
        if (value < 0) {
            throw new EOFException("socket closed by the server");
        }
        return value;
    }

    private long readLength(int bytes) throws IOException {
        long value = 0L;
        for (int i = 0; i < bytes; ++i) {
            value = value << 8 | (long)this.readByte();
        }
        return value;
    }

    private byte[] readFully(int length) throws IOException {
        int read;
        byte[] data = new byte[length];
        for (int offset = 0; offset < length; offset += read) {
            read = this.in.read(data, offset, length - offset);
            if (read >= 0) continue;
            throw new EOFException("socket closed inside a frame");
        }
        return data;
    }

    private static String decode(byte[] bytes) throws CharacterCodingException {
        return UTF8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static void closeQuietly(Socket socket) {
        try {
            socket.close();
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public static interface Listener {
        public void message(String var1);

        public void closed(int var1, String var2);
    }

    public static interface Connector {
        public Socket open(String var1, int var2) throws IOException;
    }
}

