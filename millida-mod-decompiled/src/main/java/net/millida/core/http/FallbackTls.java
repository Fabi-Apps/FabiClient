/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.http;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URLConnection;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocketFactory;
import net.millida.core.http.FallbackDns;
import net.millida.core.http.FallbackSocket;

public final class FallbackTls
extends SSLSocketFactory {
    private static final FallbackTls SHARED = new FallbackTls(FallbackDns.shared());
    private final FallbackSocket.Lookup lookup;

    FallbackTls(FallbackSocket.Lookup lookup) {
        this.lookup = lookup;
    }

    public static void apply(URLConnection connection) {
        if (connection instanceof HttpsURLConnection) {
            ((HttpsURLConnection)connection).setSSLSocketFactory(SHARED);
        }
    }

    public static Socket socket() {
        return new FallbackSocket(FallbackDns.shared());
    }

    private static SSLSocketFactory platform() {
        return HttpsURLConnection.getDefaultSSLSocketFactory();
    }

    @Override
    public Socket createSocket() {
        return new FallbackSocket(this.lookup);
    }

    @Override
    public Socket createSocket(Socket plain, String host, int port, boolean autoClose) throws IOException {
        return FallbackTls.platform().createSocket(plain, host, port, autoClose);
    }

    @Override
    public Socket createSocket(String host, int port) throws IOException {
        FallbackSocket plain = new FallbackSocket(this.lookup);
        try {
            plain.connect(new InetSocketAddress(host, port));
            return FallbackTls.platform().createSocket(plain, host, port, true);
        }
        catch (IOException | RuntimeException failed) {
            plain.close();
            throw failed;
        }
    }

    @Override
    public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException {
        return FallbackTls.platform().createSocket(host, port, localHost, localPort);
    }

    @Override
    public Socket createSocket(InetAddress host, int port) throws IOException {
        return FallbackTls.platform().createSocket(host, port);
    }

    @Override
    public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException {
        return FallbackTls.platform().createSocket(address, port, localAddress, localPort);
    }

    @Override
    public String[] getDefaultCipherSuites() {
        return FallbackTls.platform().getDefaultCipherSuites();
    }

    @Override
    public String[] getSupportedCipherSuites() {
        return FallbackTls.platform().getSupportedCipherSuites();
    }
}

