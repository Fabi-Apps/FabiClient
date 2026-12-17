/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_310
 *  net.minecraft.class_634
 *  net.minecraft.class_642
 *  net.minecraft.class_742
 *  net.minecraft.class_746
 */
package net.millida.mod.voice;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import net.millida.core.voice.VoiceAim;
import net.millida.core.voice.VoiceHooks;
import net.millida.core.voice.VoicePeers;
import net.millida.core.voice.VoiceWorld;
import net.millida.mod.Millida;
import net.millida.mod.mixin.VoiceSeedAccessor;
import net.millida.mod.voice.SvcRoute;
import net.millida.mod.voice.VoiceChannel;
import net.millida.mod.voice.VoiceMc;
import net.millida.mod.voice.VoiceScreenLink;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_642;
import net.minecraft.class_742;
import net.minecraft.class_746;

public final class VoiceGlue
implements VoiceWorld {
    private VoiceGlue() {
    }

    public static void install() {
        VoiceHooks.install(Millida.core().voiceService(), new VoiceGlue());
        VoiceHooks.screen(new VoiceScreenLink());
    }

    private static class_746 player() {
        class_310 client = class_310.method_1551();
        return client.field_1687 == null ? null : client.field_1724;
    }

    @Override
    public UUID localPlayerUuid() {
        class_746 player = VoiceGlue.player();
        return player == null ? null : player.method_5667();
    }

    @Override
    public String localPlayerName() {
        class_746 player = VoiceGlue.player();
        return player == null ? null : player.method_5477().getString();
    }

    @Override
    public String serverAddress() {
        class_310 client = class_310.method_1551();
        if (client.method_1496()) {
            return null;
        }
        class_642 server = client.method_1558();
        if (server == null || server.method_2994() || server.field_3761 == null || server.field_3761.trim().isEmpty()) {
            return null;
        }
        return server.field_3761.trim();
    }

    @Override
    public InetSocketAddress connectionAddress() {
        class_634 listener = class_310.method_1551().method_1562();
        SocketAddress remote = listener == null ? null : listener.method_48296().method_10755();
        return remote instanceof InetSocketAddress ? (InetSocketAddress)remote : null;
    }

    @Override
    public String dimension() {
        class_310 client = class_310.method_1551();
        if (client.field_1687 == null) {
            return "";
        }
        String id = VoiceMc.dimension(client.field_1687);
        long seed = ((VoiceSeedAccessor)client.field_1687.method_22385()).millida$voiceSeed();
        return seed == 0L ? id : id + "#" + Long.toHexString(seed);
    }

    @Override
    public double x() {
        class_746 player = VoiceGlue.player();
        return player == null ? 0.0 : player.method_23317();
    }

    @Override
    public double y() {
        class_746 player = VoiceGlue.player();
        return player == null ? 0.0 : player.method_23320();
    }

    @Override
    public double z() {
        class_746 player = VoiceGlue.player();
        return player == null ? 0.0 : player.method_23321();
    }

    @Override
    public float yaw() {
        class_746 player = VoiceGlue.player();
        return player == null ? 0.0f : player.method_5705(1.0f);
    }

    @Override
    public double[] positionOf(UUID id) {
        double[] dArray;
        class_310 client = class_310.method_1551();
        if (client.field_1687 == null || id == null) {
            return null;
        }
        class_1657 other = client.field_1687.method_18470(id);
        if (other == null) {
            dArray = null;
        } else {
            double[] dArray2 = new double[3];
            dArray2[0] = other.method_23317();
            dArray2[1] = other.method_23320();
            dArray = dArray2;
            dArray2[2] = other.method_23321();
        }
        return dArray;
    }

    @Override
    public boolean canSend(String channel) {
        if (VoiceHooks.overSimpleVoiceChat() && !VoiceHooks.simpleVoiceChatPaused()) {
            return false;
        }
        return VoiceChannel.canSend(channel);
    }

    @Override
    public void sendPluginMessage(String channel, byte[] data) {
        if (!VoiceHooks.overSimpleVoiceChat()) {
            VoiceChannel.send(channel, data);
        } else if (VoiceHooks.simpleVoiceChatPaused()) {
            SvcRoute.send(channel, data);
        }
    }

    @Override
    public boolean pausesSimpleVoiceChat() {
        return SvcRoute.fits();
    }

    @Override
    public int simpleVoiceChatVersion() {
        return VoiceHooks.overSimpleVoiceChat() ? SvcRoute.compatibilityVersion() : 0;
    }

    @Override
    public boolean joinSession(String serverId) {
        if (serverId == null || serverId.isEmpty()) {
            return false;
        }
        try {
            return VoiceMc.joinSession(class_310.method_1551(), serverId);
        }
        catch (Exception refused) {
            Millida.platform().logger().debug("Voice chat session join failed: " + String.valueOf(refused));
            return false;
        }
        catch (LinkageError missing) {
            Millida.platform().logger().debug("Voice chat session join is not available: " + String.valueOf(missing));
            return false;
        }
    }

    public static String[] split(String channel) {
        String[] stringArray;
        int colon = channel.indexOf(58);
        if (colon < 0) {
            String[] stringArray2 = new String[2];
            stringArray2[0] = "minecraft";
            stringArray = stringArray2;
            stringArray2[1] = channel;
        } else {
            String[] stringArray3 = new String[2];
            stringArray3[0] = channel.substring(0, colon);
            stringArray = stringArray3;
            stringArray3[1] = channel.substring(colon + 1);
        }
        return stringArray;
    }

    public static List<Nearby> nearby() {
        class_310 client = class_310.method_1551();
        class_746 self = VoiceGlue.player();
        if (client.field_1687 == null || self == null) {
            return Collections.emptyList();
        }
        ArrayList<Nearby> out = new ArrayList<Nearby>();
        for (class_742 other : client.field_1687.method_18456()) {
            if (other == self || other.method_5667().equals(self.method_5667())) continue;
            out.add(new Nearby(other.method_5667(), other.method_5477().getString(), other.method_5858((class_1297)self)));
        }
        return VoicePeers.visible(out, self.method_5667());
    }

    public static Nearby aimed() {
        class_310 client = class_310.method_1551();
        class_746 self = VoiceGlue.player();
        if (client.field_1687 == null || self == null) {
            return null;
        }
        ArrayList<VoiceAim.Candidate> candidates = new ArrayList<VoiceAim.Candidate>();
        HashMap<UUID, Nearby> byId = new HashMap<UUID, Nearby>();
        for (class_742 other : client.field_1687.method_18456()) {
            if (other == self || other.method_5667().equals(self.method_5667())) continue;
            candidates.add(new VoiceAim.Candidate(other.method_5667(), other.method_23317(), other.method_23318(), other.method_23321()));
            byId.put(other.method_5667(), new Nearby(other.method_5667(), other.method_5477().getString(), other.method_5858((class_1297)self)));
        }
        UUID id = VoiceAim.pick(self.method_23317(), self.method_23320(), self.method_23321(), self.method_5705(1.0f), self.method_5695(1.0f), candidates);
        return id == null ? null : (Nearby)byId.get(id);
    }

    public static final class Nearby
    implements VoicePeers.Peer {
        public final UUID id;
        public final String name;
        public final double distanceSq;

        Nearby(UUID id, String name, double distanceSq) {
            this.id = id;
            this.name = name;
            this.distanceSq = distanceSq;
        }

        @Override
        public UUID id() {
            return this.id;
        }

        @Override
        public String name() {
            return this.name;
        }
    }
}

