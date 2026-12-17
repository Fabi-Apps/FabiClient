/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.http;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import net.millida.core.selftest.SelfTest;

public final class UrlGuard {
    private final Set<String> allowedHosts = new LinkedHashSet<String>();

    public UrlGuard(Collection<String> hosts) {
        for (String host : hosts) {
            String normalised = UrlGuard.normaliseHost(host);
            if (normalised.length() <= 0) continue;
            this.allowedHosts.add(normalised);
        }
    }

    public Set<String> allowedHosts() {
        return Collections.unmodifiableSet(this.allowedHosts);
    }

    public URI accept(String raw) {
        URI uri;
        if (raw == null || raw.trim().isEmpty() || raw.length() > 2048) {
            return null;
        }
        try {
            uri = new URI(raw.trim());
        }
        catch (URISyntaxException e) {
            return null;
        }
        if (UrlGuard.selfTestLoopback(uri)) {
            return uri;
        }
        if ("http".equalsIgnoreCase(uri.getScheme())) {
            uri = UrlGuard.secured(uri);
        }
        if (uri == null || !"https".equalsIgnoreCase(uri.getScheme())) {
            return null;
        }
        String host = UrlGuard.normaliseHost(uri.getHost());
        if (host.isEmpty() || UrlGuard.isLiteralPrivateAddress(host) || !this.matchesAllowList(host)) {
            return null;
        }
        return uri;
    }

    static boolean selfTestLoopback(URI uri) {
        return SelfTest.active() && "http".equalsIgnoreCase(uri.getScheme()) && "127.0.0.1".equals(uri.getHost());
    }

    private static URI secured(URI uri) {
        try {
            return new URI("https", uri.getUserInfo(), uri.getHost(), uri.getPort(), uri.getPath(), uri.getQuery(), uri.getFragment());
        }
        catch (URISyntaxException broken) {
            return null;
        }
    }

    public boolean accepts(String raw) {
        return this.accept(raw) != null;
    }

    public URI acceptWebSocket(String raw) {
        URI asHttps;
        URI uri;
        if (raw == null || raw.trim().isEmpty() || raw.length() > 2048) {
            return null;
        }
        try {
            uri = new URI(raw.trim());
        }
        catch (URISyntaxException e) {
            return null;
        }
        if (!"wss".equalsIgnoreCase(uri.getScheme()) || uri.getRawUserInfo() != null || uri.getRawFragment() != null) {
            return null;
        }
        try {
            asHttps = new URI("https", null, uri.getHost(), uri.getPort(), uri.getPath(), uri.getQuery(), null);
        }
        catch (URISyntaxException broken) {
            return null;
        }
        if (this.accept(asHttps.toString()) == null) {
            return null;
        }
        try {
            return new URI("wss", null, uri.getHost(), uri.getPort(), uri.getPath(), uri.getQuery(), null);
        }
        catch (URISyntaxException broken) {
            return null;
        }
    }

    private boolean matchesAllowList(String host) {
        for (String allowed : this.allowedHosts) {
            if (!host.equals(allowed) && !host.endsWith("." + allowed)) continue;
            return true;
        }
        return false;
    }

    static String normaliseHost(String host) {
        if (host == null) {
            return "";
        }
        String value = host.trim().toLowerCase(Locale.ROOT);
        while (value.endsWith(".")) {
            value = value.substring(0, value.length() - 1);
        }
        if (value.startsWith("[") && value.endsWith("]")) {
            value = value.substring(1, value.length() - 1);
        }
        return value;
    }

    static boolean isLiteralPrivateAddress(String host) {
        boolean literal;
        if (host.isEmpty()) {
            return true;
        }
        boolean bl = literal = host.indexOf(58) >= 0 || host.matches("\\d{1,3}(\\.\\d{1,3}){3}");
        if (!literal) {
            return false;
        }
        try {
            InetAddress address = InetAddress.getByName(host);
            return address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress() || address.isSiteLocalAddress() || address.isMulticastAddress();
        }
        catch (UnknownHostException e) {
            return true;
        }
    }
}

