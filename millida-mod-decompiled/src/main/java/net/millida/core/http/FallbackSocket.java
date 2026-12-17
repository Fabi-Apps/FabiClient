/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.http;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.UnknownHostException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class FallbackSocket
extends Socket {
    private static final AtomicInteger TURN = new AtomicInteger();
    private final Lookup lookup;

    public FallbackSocket(Lookup lookup) {
        this.lookup = lookup;
    }

    @Override
    public void connect(SocketAddress endpoint, int timeout) throws IOException {
        super.connect(this.reachable(endpoint), timeout);
    }

    private SocketAddress reachable(SocketAddress endpoint) throws UnknownHostException {
        if (!(endpoint instanceof InetSocketAddress)) {
            return endpoint;
        }
        InetSocketAddress target = (InetSocketAddress)endpoint;
        if (!target.isUnresolved()) {
            return endpoint;
        }
        List<InetAddress> found = this.lookup.addresses(target.getHostString());
        if (found.isEmpty()) {
            throw new UnknownHostException(target.getHostString());
        }
        InetAddress pick = found.get(Math.floorMod(TURN.getAndIncrement(), found.size()));
        return new InetSocketAddress(pick, target.getPort());
    }

    public static interface Lookup {
        public List<InetAddress> addresses(String var1) throws UnknownHostException;
    }
}

