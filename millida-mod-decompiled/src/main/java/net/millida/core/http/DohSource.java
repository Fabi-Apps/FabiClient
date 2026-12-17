/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.http;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import net.millida.core.http.DnsWire;
import net.millida.core.http.FallbackDns;
import net.millida.core.http.HttpTransport;

final class DohSource
implements FallbackDns.Source {
    static final String[] ENDPOINTS = new String[]{"https://1.1.1.1/dns-query", "https://8.8.8.8/dns-query", "https://77.88.8.8/dns-query"};
    static final int TIMEOUT_MILLIS = 4000;
    static final int MAX_ANSWER_BYTES = 4096;

    DohSource() {
    }

    @Override
    public List<InetAddress> ask(final String host) throws IOException {
        final byte[] query = DnsWire.query(host);
        if (query == null) {
            throw new UnknownHostException(host);
        }
        final ArrayBlockingQueue answers = new ArrayBlockingQueue(ENDPOINTS.length);
        for (final String endpoint : ENDPOINTS) {
            Thread asker = new Thread(new Runnable(){

                @Override
                public void run() {
                    answers.add(DohSource.askOne(endpoint, host, query));
                }
            }, "millida-doh");
            asker.setDaemon(true);
            asker.start();
        }
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(5000L);
        try {
            for (int i = 0; i < ENDPOINTS.length; ++i) {
                List answer;
                long left = deadline - System.nanoTime();
                List list = answer = left > 0L ? (List)answers.poll(left, TimeUnit.NANOSECONDS) : null;
                if (answer != null) {
                    if (answer.isEmpty()) continue;
                    return answer;
                }
                break;
            }
        }
        catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new InterruptedIOException("lookup of " + host + " interrupted");
        }
        throw new UnknownHostException(host + " did not resolve over https");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static List<InetAddress> askOne(String endpoint, String host, byte[] query) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection)new URL(DohSource.address(endpoint, query)).openConnection();
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(4000);
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            connection.setRequestProperty("accept", "application/dns-message");
            connection.setRequestProperty("accept-encoding", "identity");
            if (connection.getResponseCode() != 200) {
                List<InetAddress> list = Collections.emptyList();
                return list;
            }
            byte[] message = HttpTransport.readLimited(connection.getInputStream(), 4096);
            List<InetAddress> list = DnsWire.answers(host, message);
            return list;
        }
        catch (IOException | RuntimeException unanswered) {
            List<InetAddress> list = Collections.emptyList();
            return list;
        }
        finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    static String address(String endpoint, byte[] query) {
        return endpoint + "?dns=" + Base64.getUrlEncoder().withoutPadding().encodeToString(query);
    }
}

