/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.http;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.http.DnsWire;
import net.millida.core.http.DohSource;
import net.millida.core.http.FallbackSocket;
import net.millida.core.http.UrlGuard;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class FallbackDns
implements FallbackSocket.Lookup {
    static final long KEEP_MILLIS = 300000L;
    static final long MISS_MILLIS = 30000L;
    static final int KEEP_MAX = 64;
    private static final FallbackDns SHARED = new FallbackDns(new DohSource(), new Clock(){

        @Override
        public long millis() {
            return System.currentTimeMillis();
        }
    });
    private final Source source;
    private final Clock clock;
    private final Map<String, Entry> kept = new HashMap<String, Entry>();

    public FallbackDns(Source source, Clock clock) {
        this.source = source;
        this.clock = clock;
    }

    public static FallbackDns shared() {
        return SHARED;
    }

    @Override
    public List<InetAddress> addresses(String rawHost) throws UnknownHostException {
        List<Object> found;
        String host;
        String string = host = rawHost == null ? "" : UrlGuard.normaliseHost(rawHost);
        if (!FallbackDns.worthAsking(host)) {
            throw new UnknownHostException(rawHost);
        }
        Entry known = this.recall(host);
        if (known != null) {
            if (known.addresses.isEmpty()) {
                throw new UnknownHostException(host + " did not resolve over https either");
            }
            return known.addresses;
        }
        List<InetAddress> found;
        try {
            found = this.source.ask(host);
        }
        catch (IOException failed) {
            found = Collections.emptyList();
        }
        ArrayList<InetAddress> usable = new ArrayList<InetAddress>();
        for (Object inetAddressIter : found) {
            InetAddress inetAddress = (InetAddress)inetAddressIter;
            if (!DnsWire.publicAddress(inetAddress)) continue;
            usable.add(inetAddress);
        }
        this.remember(host, Collections.unmodifiableList(usable));
        if (usable.isEmpty()) {
            throw new UnknownHostException(host + " did not resolve over https either");
        }
        return Collections.unmodifiableList(usable);
    }

    static boolean worthAsking(String host) {
        String h = host.toLowerCase(Locale.ROOT);
        return h.indexOf(46) > 0 && h.length() <= 253 && !h.equals("localhost") && !h.endsWith(".localhost") && !h.endsWith(".local") && !h.endsWith(".lan") && h.indexOf(58) < 0 && !h.matches("[0-9.]+");
    }

    private synchronized Entry recall(String host) {
        long keep;
        Entry entry = this.kept.get(host);
        if (entry == null) {
            return null;
        }
        long age = this.clock.millis() - entry.at;
        long l = keep = entry.addresses.isEmpty() ? 30000L : 300000L;
        if (age >= 0L && age < keep) {
            return entry;
        }
        this.kept.remove(host);
        return null;
    }

    private synchronized void remember(String host, List<InetAddress> addresses) {
        if (this.kept.size() >= 64) {
            this.kept.clear();
        }
        this.kept.put(host, new Entry(this.clock.millis(), addresses));
    }

    public static interface Source {
        public List<InetAddress> ask(String var1) throws IOException;
    }

    public static interface Clock {
        public long millis();
    }

    private static final class Entry {
        final long at;
        final List<InetAddress> addresses;

        Entry(long at, List<InetAddress> addresses) {
            this.at = at;
            this.addresses = addresses;
        }
    }
}

