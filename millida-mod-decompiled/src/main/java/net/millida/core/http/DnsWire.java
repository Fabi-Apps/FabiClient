/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.http;

import java.io.ByteArrayOutputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class DnsWire {
    private static final Charset ASCII = Charset.forName("US-ASCII");
    private static final int HEADER_BYTES = 12;
    private static final int TYPE_A = 1;
    private static final int MAX_POINTER_HOPS = 128;
    private static final int MAX_ANSWERS = 64;

    private DnsWire() {
    }

    static byte[] query(String host) {
        if (host == null) {
            return null;
        }
        String name = host;
        while (name.endsWith(".")) {
            name = name.substring(0, name.length() - 1);
        }
        if (name.isEmpty() || name.length() > 253) {
            return null;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(new byte[]{0, 0, 1, 0, 0, 1, 0, 0, 0, 0, 0, 0}, 0, 12);
        for (String label : name.split("\\.", -1)) {
            if (label.isEmpty() || label.length() > 63 || !DnsWire.ascii(label)) {
                return null;
            }
            byte[] bytes = label.getBytes(ASCII);
            out.write(bytes.length);
            out.write(bytes, 0, bytes.length);
        }
        out.write(0);
        out.write(new byte[]{0, 1, 0, 1}, 0, 4);
        return out.toByteArray();
    }

    static List<InetAddress> answers(String host, byte[] message) {
        int next;
        int i;
        if (message == null || message.length < 12) {
            return Collections.emptyList();
        }
        int rcode = message[3] & 0xF;
        if (rcode != 0) {
            return Collections.emptyList();
        }
        int questions = DnsWire.u16(message, 4);
        int answers = Math.min(DnsWire.u16(message, 6), 64);
        ArrayList<InetAddress> found = new ArrayList<InetAddress>();
        int at = 12;
        for (i = 0; i < questions; ++i) {
            next = DnsWire.skipName(message, at);
            if (next < 0) {
                return found;
            }
            at = next + 4;
        }
        for (i = 0; i < answers; ++i) {
            next = DnsWire.skipName(message, at);
            if (next < 0 || next + 10 > message.length) {
                return found;
            }
            int kind = DnsWire.u16(message, next);
            int data = next + 10;
            int length = DnsWire.u16(message, next + 8);
            if (data + length > message.length) {
                return found;
            }
            if (kind == 1 && length == 4) {
                byte[] raw = new byte[]{message[data], message[data + 1], message[data + 2], message[data + 3]};
                try {
                    found.add(InetAddress.getByAddress(host, raw));
                }
                catch (UnknownHostException impossible) {
                    return found;
                }
            }
            at = data + length;
        }
        return found;
    }

    static boolean publicAddress(InetAddress address) {
        byte[] raw = address.getAddress();
        boolean carrierNat = raw.length == 4 && (raw[0] & 0xFF) == 100 && (raw[1] & 0xC0) == 64;
        boolean zeroNetwork = raw.length == 4 && raw[0] == 0;
        return !address.isAnyLocalAddress() && !address.isLoopbackAddress() && !address.isLinkLocalAddress() && !address.isSiteLocalAddress() && !address.isMulticastAddress() && !carrierNat && !zeroNetwork && (raw.length != 4 || (raw[0] & 0xFF) != 255);
    }

    private static int skipName(byte[] message, int start) {
        int at = start;
        for (int hop = 0; hop < 128; ++hop) {
            if (at >= message.length) {
                return -1;
            }
            int length = message[at] & 0xFF;
            if (length == 0) {
                return at + 1;
            }
            if ((length & 0xC0) == 192) {
                return at + 2 <= message.length ? at + 2 : -1;
            }
            if ((length & 0xC0) != 0) {
                return -1;
            }
            at += 1 + length;
        }
        return -1;
    }

    private static int u16(byte[] message, int at) {
        return (message[at] & 0xFF) << 8 | message[at + 1] & 0xFF;
    }

    private static boolean ascii(String label) {
        for (int i = 0; i < label.length(); ++i) {
            if (label.charAt(i) <= '\u007f') continue;
            return false;
        }
        return true;
    }
}

