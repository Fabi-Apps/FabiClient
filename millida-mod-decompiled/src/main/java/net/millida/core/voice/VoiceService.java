/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import net.millida.core.identity.SessionProof;
import net.millida.core.voice.MicGate;
import net.millida.core.voice.VoiceController;
import net.millida.core.voice.VoiceGroup;
import net.millida.core.voice.VoicePeers;
import net.millida.core.voice.VoiceSettings;
import net.millida.core.voice.VoiceState;
import net.millida.core.voice.VoiceWorld;
import net.millida.core.voice.audio.AudioDevices;
import net.millida.core.voice.audio.AudioLines;
import net.millida.core.voice.audio.MicCapture;
import net.millida.core.voice.audio.Playback;
import net.millida.core.voice.net.VoiceLink;
import net.millida.core.voice.session.SvcHandshake;
import net.millida.core.voice.session.TicketSource;
import net.millida.core.voice.session.VoiceSession;
import net.millida.core.voice.wire.VoicePacket;

public final class VoiceService
implements VoiceController.Sink {
    static final long ROSTER_FORGET_MILLIS = 5000L;
    static final long SAVE_DELAY_MILLIS = 500L;
    public static final String REASON_MIC_SILENT = "mic_silent";
    private final VoiceSettings settings;
    private final String gameVersion;
    private final Runnable persist;
    private final VoiceController controller;
    private final AudioLines lines;
    private final VoiceController.Clock clock;
    private final MicGate gate = new MicGate();
    private long saveAt;
    private String openedInput;
    private String openedOutput;
    private volatile VoiceWorld world;
    private volatile VoiceLink link;
    private volatile MicCapture mic;
    private volatile Playback playback;
    private volatile boolean pushToTalkDown;
    private volatile boolean whisperDown;
    private volatile boolean deafened;
    private volatile double[] listener;
    private volatile float yaw;
    private final Map<UUID, double[]> positions = new ConcurrentHashMap<UUID, double[]>();
    private final Map<UUID, Long> rosterSeen = new ConcurrentHashMap<UUID, Long>();
    private final Map<UUID, Boolean> rosterDisabled = new ConcurrentHashMap<UUID, Boolean>();
    private final Map<UUID, VoiceGroup> groups = new ConcurrentHashMap<UUID, VoiceGroup>();
    private final Map<UUID, UUID> playerGroups = new ConcurrentHashMap<UUID, UUID>();
    private final Map<UUID, String> playerNames = new ConcurrentHashMap<UUID, String>();
    private volatile UUID ownGroup;
    private volatile boolean groupPasswordWrong;

    public VoiceService(VoiceSettings settings, String gameVersion, VoiceController.TokenCheck token, TicketSource tickets, SessionProof proofs, Executor background, Runnable persist) {
        this(settings, gameVersion, token, tickets, proofs, background, persist, VoiceLink.UDP);
    }

    VoiceService(VoiceSettings settings, String gameVersion, VoiceController.TokenCheck token, TicketSource tickets, SessionProof proofs, Executor background, Runnable persist, VoiceLink.Factory links) {
        this(settings, gameVersion, token, tickets, proofs, background, persist, links, AudioLines.SYSTEM, new VoiceController.Clock(){

            @Override
            public long millis() {
                return System.currentTimeMillis();
            }
        });
    }

    VoiceService(VoiceSettings settings, String gameVersion, VoiceController.TokenCheck token, TicketSource tickets, SessionProof proofs, Executor background, Runnable persist, VoiceLink.Factory links, AudioLines lines, VoiceController.Clock clock) {
        this.settings = settings;
        this.gameVersion = gameVersion;
        this.persist = persist;
        this.lines = lines;
        this.clock = clock;
        this.controller = new VoiceController(settings, new VoiceController.VoiceWorldSource(){

            @Override
            public VoiceWorld world() {
                return VoiceService.this.world;
            }
        }, gameVersion, token, tickets, proofs, background, links, this, clock);
    }

    public void world(VoiceWorld value) {
        this.world = value;
    }

    public VoiceSettings settings() {
        return this.settings;
    }

    public String gameVersion() {
        return this.gameVersion;
    }

    public List<String> incomingChannels() {
        return SvcHandshake.incomingChannels(this.gameVersion);
    }

    public void join() {
        this.clearRoster();
        this.clearGroups();
        this.controller.join();
    }

    public void leave() {
        this.controller.leave();
        this.clearRoster();
        this.clearGroups();
        this.pushToTalkDown = false;
        this.whisperDown = false;
        this.gate.reset();
        this.flushSettings(true);
    }

    public void tick() {
        this.flushSettings(false);
        this.controller.tick();
        VoiceWorld current = this.world;
        Playback speakers = this.playback;
        if (current == null || speakers == null) {
            return;
        }
        this.listener = new double[]{current.x(), current.y(), current.z()};
        this.yaw = current.yaw();
        List<UUID> senders = speakers.senders();
        this.positions.keySet().retainAll(senders);
        for (UUID sender : senders) {
            double[] position = current.positionOf(sender);
            if (position == null) {
                this.positions.remove(sender);
                continue;
            }
            this.positions.put(sender, (double[])position.clone());
        }
        this.forgetStaleRoster(System.currentTimeMillis());
    }

    public void pluginMessage(String channel, byte[] data) {
        this.controller.pluginMessage(channel, data);
    }

    public boolean incompatibleNotice(String serverVersion) {
        return this.controller.incompatibleNotice(serverVersion);
    }

    public void pushToTalk(boolean down) {
        this.pushToTalkDown = down;
        this.gate.key(this.pushToTalkDown || this.whisperDown, this.clock.millis());
    }

    public void whisper(boolean down) {
        this.whisperDown = down;
        this.gate.key(this.pushToTalkDown || this.whisperDown, this.clock.millis());
    }

    public void toggleMute() {
        this.settings.micMuted(!this.settings.micMuted());
        this.settingsChanged();
    }

    public void toggleDeafen() {
        this.deafened = !this.deafened;
        Playback speakers = this.playback;
        if (this.deafened && speakers != null) {
            speakers.clear();
        }
        this.controller.voiceDisabledChanged();
    }

    public boolean micMuted() {
        return this.settings.micMuted();
    }

    public boolean deafened() {
        return this.deafened;
    }

    public VoiceState state() {
        return this.controller.state();
    }

    public String reason() {
        String cause = this.controller.reason();
        VoiceState now = this.controller.state();
        if (cause.isEmpty() && (now == VoiceState.SVC || now == VoiceState.MILLIDA) && this.microphoneSilent()) {
            return REASON_MIC_SILENT;
        }
        return cause;
    }

    public String reasonText() {
        return this.controller.reasonText();
    }

    public boolean pushToTalkHeld() {
        return this.pushToTalkDown && this.settings.pushToTalk() && (this.state() == VoiceState.SVC || this.state() == VoiceState.MILLIDA);
    }

    public boolean talking() {
        MicCapture capture = this.mic;
        return capture != null && capture.talking();
    }

    public boolean microphoneFailed() {
        MicCapture capture = this.mic;
        return capture != null && capture.failed();
    }

    public boolean speakerFailed() {
        Playback speakers = this.playback;
        return speakers != null && speakers.failed();
    }

    public boolean microphoneSilent() {
        MicCapture capture = this.mic;
        return capture != null && capture.silent();
    }

    public boolean groupsAvailable() {
        return this.controller.groupsAvailable();
    }

    public List<VoiceGroup> groups() {
        if (!this.groupsAvailable()) {
            return Collections.emptyList();
        }
        UUID mine = this.ownGroup;
        ArrayList<VoiceGroup> out = new ArrayList<VoiceGroup>();
        for (VoiceGroup group : this.groups.values()) {
            if (group.hidden && !group.id.equals(mine)) continue;
            out.add(group);
        }
        Collections.sort(out, new Comparator<VoiceGroup>(){

            @Override
            public int compare(VoiceGroup left, VoiceGroup right) {
                int byName = left.name.compareToIgnoreCase(right.name);
                return byName != 0 ? byName : left.id.compareTo(right.id);
            }
        });
        return out;
    }

    public VoiceGroup currentGroup() {
        UUID mine = this.ownGroup;
        return mine == null || !this.groupsAvailable() ? null : this.groups.get(mine);
    }

    public List<String> groupMembers(UUID group) {
        ArrayList<String> out = new ArrayList<String>();
        if (group == null) {
            return out;
        }
        for (Map.Entry<UUID, UUID> entry : this.playerGroups.entrySet()) {
            if (!group.equals(entry.getValue())) continue;
            String name = this.playerNames.get(entry.getKey());
            out.add(name == null || name.isEmpty() ? entry.getKey().toString() : name);
        }
        Collections.sort(out, String.CASE_INSENSITIVE_ORDER);
        return out;
    }

    public boolean groupPasswordWrong() {
        return this.groupPasswordWrong;
    }

    public boolean createGroup(String name, String password, int type) {
        this.groupPasswordWrong = false;
        return this.controller.createGroup(name, password, type);
    }

    public boolean joinGroup(UUID group, String password) {
        this.groupPasswordWrong = false;
        return this.controller.joinGroup(group, password);
    }

    public boolean leaveGroup() {
        this.groupPasswordWrong = false;
        return this.controller.leaveGroup();
    }

    public double microphoneLevelDb() {
        this.gate.meter(this.clock.millis());
        MicCapture capture = this.mic;
        return capture == null ? -127.0 : capture.levelDb();
    }

    public long pingMillis() {
        VoiceLink current = this.link;
        return current == null ? -1L : current.roundTripMillis();
    }

    public boolean speaking(UUID player) {
        Playback speakers = this.playback;
        if (player == null) {
            return false;
        }
        VoiceWorld current = this.world;
        if (current != null && player.equals(current.localPlayerUuid())) {
            return this.talking();
        }
        return speakers != null && speakers.speaking(player, System.currentTimeMillis());
    }

    public List<String> partySpeakers() {
        VoiceSession current = this.controller.session();
        Playback speakers = this.playback;
        ArrayList<String> out = new ArrayList<String>();
        if (current == null || speakers == null || current.partyNames().isEmpty()) {
            return out;
        }
        long now = System.currentTimeMillis();
        for (UUID sender : speakers.senders()) {
            String name = current.partyNames().get(sender);
            if (name == null || !speakers.speaking(sender, now)) continue;
            out.add(name);
        }
        return out;
    }

    public List<VoicePeers.Peer> partyMembers() {
        VoiceSession current = this.controller.session();
        ArrayList<VoicePeers.Peer> out = new ArrayList<VoicePeers.Peer>();
        if (current == null) {
            return out;
        }
        VoiceWorld here = this.world;
        String self = here == null ? null : here.localPlayerName();
        for (Map.Entry<UUID, String> entry : current.partyNames().entrySet()) {
            final UUID id = entry.getKey();
            final String name = entry.getValue();
            if (id == null || name == null || name.trim().isEmpty() || name.equalsIgnoreCase(self)) continue;
            out.add(new VoicePeers.Peer(){

                @Override
                public UUID id() {
                    return id;
                }

                @Override
                public String name() {
                    return name;
                }
            });
        }
        Collections.sort(out, new Comparator<VoicePeers.Peer>(){

            @Override
            public int compare(VoicePeers.Peer left, VoicePeers.Peer right) {
                return left.name().compareToIgnoreCase(right.name());
            }
        });
        return out;
    }

    public boolean hasVoice(UUID player) {
        VoiceState now = this.controller.state();
        if (player == null || now != VoiceState.SVC && now != VoiceState.MILLIDA) {
            return false;
        }
        VoiceWorld current = this.world;
        if (current != null && player.equals(current.localPlayerUuid())) {
            return true;
        }
        return this.rosterSeen.containsKey(player);
    }

    public boolean voiceDisabled(UUID player) {
        Boolean disabled = player == null ? null : this.rosterDisabled.get(player);
        return disabled != null && disabled != false;
    }

    public List<String> inputDevices() {
        return AudioDevices.inputs();
    }

    public List<String> outputDevices() {
        return AudioDevices.outputs();
    }

    public void settingsChanged() {
        Playback speakers;
        String input = this.settings.inputDevice();
        String output = this.settings.outputDevice();
        MicCapture capture = this.mic;
        if (capture != null && !input.equals(this.openedInput)) {
            capture.reopen();
        }
        if ((speakers = this.playback) != null && !output.equals(this.openedOutput)) {
            speakers.reopen();
        }
        this.openedInput = input;
        this.openedOutput = output;
        this.saveAt = this.clock.millis() + 500L;
    }

    private void flushSettings(boolean now) {
        if (this.saveAt != 0L && (now || this.clock.millis() >= this.saveAt)) {
            this.saveAt = 0L;
            this.persist.run();
        }
    }

    @Override
    public void connected(VoiceSession established, VoiceLink current) {
        this.stopAudio();
        this.link = current;
        this.openedInput = this.settings.inputDevice();
        this.openedOutput = this.settings.outputDevice();
        Playback speakers = new Playback(new PlaybackControl(), this.lines);
        MicCapture capture = new MicCapture(new MicControl(), this.lines);
        capture.configure(established.codec, established.maxOpusBytes());
        this.playback = speakers;
        this.mic = capture;
        speakers.start();
        capture.start();
    }

    @Override
    public void disconnected() {
        this.stopAudio();
        this.link = null;
        this.clearRoster();
    }

    private void stopAudio() {
        MicCapture capture = this.mic;
        this.mic = null;
        if (capture != null) {
            capture.stop();
        }
        Playback speakers = this.playback;
        this.playback = null;
        if (speakers != null) {
            speakers.stop();
        }
        this.positions.clear();
    }

    @Override
    public void sound(VoicePacket.Sound sound) {
        Playback speakers = this.playback;
        if (speakers != null && !this.deafened) {
            speakers.accept(sound);
        }
    }

    @Override
    public void roster(VoicePacket.Roster roster) {
        long now = System.currentTimeMillis();
        for (VoicePacket.Roster.Entry entry : roster.entries) {
            this.rosterSeen.put(entry.player, now);
            this.rosterDisabled.put(entry.player, entry.disabled);
        }
    }

    @Override
    public void svcStates(List<SvcHandshake.PlayerState> states, boolean replace) {
        if (replace) {
            this.clearRoster();
            this.playerGroups.clear();
            this.playerNames.clear();
        }
        UUID self = this.localPlayer();
        for (SvcHandshake.PlayerState state : states) {
            if (state.disconnected) {
                this.rosterSeen.remove(state.player);
                this.rosterDisabled.remove(state.player);
            } else {
                this.rosterSeen.put(state.player, Long.MAX_VALUE);
                this.rosterDisabled.put(state.player, state.disabled);
            }
            this.playerNames.put(state.player, state.name == null ? "" : state.name);
            if (state.group == null) {
                this.playerGroups.remove(state.player);
            } else {
                this.playerGroups.put(state.player, state.group);
            }
            if (!state.player.equals(self)) continue;
            this.ownGroup = state.group;
        }
    }

    @Override
    public void svcStateRemoved(UUID player) {
        this.rosterSeen.remove(player);
        this.rosterDisabled.remove(player);
        this.playerGroups.remove(player);
        this.playerNames.remove(player);
    }

    @Override
    public void groupAdded(VoiceGroup group) {
        this.groups.put(group.id, group);
    }

    @Override
    public void groupRemoved(UUID group) {
        this.groups.remove(group);
    }

    @Override
    public void groupJoined(UUID group, boolean wrongPassword) {
        if (wrongPassword) {
            this.groupPasswordWrong = true;
            return;
        }
        this.groupPasswordWrong = false;
        this.ownGroup = group;
    }

    private UUID localPlayer() {
        VoiceWorld current = this.world;
        return current == null ? null : current.localPlayerUuid();
    }

    @Override
    public boolean voiceDisabled() {
        return this.deafened;
    }

    private void forgetStaleRoster(long now) {
        for (Map.Entry<UUID, Long> entry : this.rosterSeen.entrySet()) {
            if (now - entry.getValue() <= 5000L || entry.getValue() == Long.MAX_VALUE) continue;
            this.rosterSeen.remove(entry.getKey());
            this.rosterDisabled.remove(entry.getKey());
        }
    }

    private void clearRoster() {
        this.rosterSeen.clear();
        this.rosterDisabled.clear();
    }

    private void clearGroups() {
        this.groups.clear();
        this.playerGroups.clear();
        this.playerNames.clear();
        this.ownGroup = null;
        this.groupPasswordWrong = false;
    }

    private final class PlaybackControl
    implements Playback.Control {
        private PlaybackControl() {
        }

        @Override
        public String device() {
            return VoiceService.this.settings.outputDevice();
        }

        @Override
        public boolean deafened() {
            return VoiceService.this.deafened;
        }

        @Override
        public float master() {
            return VoiceService.this.settings.masterVolume();
        }

        @Override
        public float volumeOf(UUID sender) {
            return VoiceService.this.settings.muted(sender) ? 0.0f : VoiceService.this.settings.playerVolume(sender);
        }

        @Override
        public double[] listener() {
            return VoiceService.this.listener;
        }

        @Override
        public float yaw() {
            return VoiceService.this.yaw;
        }

        @Override
        public double[] positionOf(UUID sender) {
            return sender == null ? null : (double[])VoiceService.this.positions.get(sender);
        }
    }

    private final class MicControl
    implements MicCapture.Control {
        private MicControl() {
        }

        @Override
        public boolean lineWanted() {
            return VoiceService.this.gate.open(VoiceService.this.clock.millis(), VoiceService.this.settings.onboarded(), VoiceService.this.settings.pushToTalk(), VoiceService.this.settings.micMuted(), VoiceService.this.deafened);
        }

        @Override
        public boolean meterVisible() {
            return VoiceService.this.gate.meterVisible(VoiceService.this.clock.millis());
        }

        @Override
        public boolean transmitAllowed() {
            VoiceLink current = VoiceService.this.link;
            return current != null && current.ready() && !VoiceService.this.settings.micMuted() && !VoiceService.this.deafened;
        }

        @Override
        public boolean pushToTalk() {
            return VoiceService.this.settings.pushToTalk();
        }

        @Override
        public boolean keyDown() {
            return VoiceService.this.pushToTalkDown || VoiceService.this.whisperDown;
        }

        @Override
        public boolean whispering() {
            return VoiceService.this.whisperDown;
        }

        @Override
        public double threshold() {
            return VoiceService.this.settings.vadThreshold();
        }

        @Override
        public float gain() {
            return VoiceService.this.settings.micGain();
        }

        @Override
        public boolean denoise() {
            return VoiceService.this.settings.denoise();
        }

        @Override
        public boolean agc() {
            return VoiceService.this.settings.agc();
        }

        @Override
        public String device() {
            return VoiceService.this.settings.inputDevice();
        }

        @Override
        public void send(byte[] opus, long sequence, boolean whispering) {
            VoiceLink current = VoiceService.this.link;
            if (current != null) {
                current.send(new VoicePacket.Mic(opus, sequence, whispering));
            }
        }
    }
}

