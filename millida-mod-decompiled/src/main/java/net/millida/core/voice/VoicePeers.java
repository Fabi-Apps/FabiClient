/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import net.millida.core.voice.VoiceHooks;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class VoicePeers {
    public static final int MAX = 24;
    private static final Status HOOKS = new Status(){

        @Override
        public boolean hasVoice(UUID player) {
            return VoiceHooks.hasVoice(player);
        }

        @Override
        public boolean isSpeaking(UUID player) {
            return VoiceHooks.isSpeaking(player);
        }
    };

    private VoicePeers() {
    }

    public static <P extends Peer> List<P> visible(List<P> all, UUID self) {
        return VoicePeers.visible(all, self, HOOKS);
    }

    public static <P extends Peer> List<P> visible(List<P> all, UUID self, Status status) {
        List<P> out = new ArrayList<P>();
        if (all == null) {
            return out;
        }
        HashSet<UUID> seen = new HashSet<UUID>();
        for (P peer : all) {
            String name;
            UUID id = peer == null ? null : peer.id();
            String string = name = peer == null ? null : peer.name();
            if (id == null || id.equals(self) || name == null || name.trim().isEmpty() || !seen.add(id) || !status.hasVoice(id) && !status.isSpeaking(id)) continue;
            out.add(peer);
        }
        Collections.sort(out, new Comparator<P>(){

            @Override
            public int compare(P left, P right) {
                int byName = left.name().compareToIgnoreCase(right.name());
                return byName != 0 ? byName : left.id().compareTo(right.id());
            }
        });
        return out.size() > 24 ? new ArrayList<P>(out.subList(0, 24)) : out;
    }

    public static interface Status {
        public boolean hasVoice(UUID var1);

        public boolean isSpeaking(UUID var1);
    }

    public static interface Peer {
        public UUID id();

        public String name();
    }
}

