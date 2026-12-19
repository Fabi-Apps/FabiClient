/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.millida.core.combat.CombatFeed;
import net.millida.core.platform.ModLogger;
import net.millida.core.sound.UiSounds;
import net.millida.core.voice.MicCheck;
import net.millida.core.voice.VoiceConnectionCue;
import net.millida.core.voice.VoiceGroup;
import net.millida.core.voice.VoiceLog;
import net.millida.core.voice.VoiceOnboarding;
import net.millida.core.voice.VoiceOwner;
import net.millida.core.voice.VoiceParty;
import net.millida.core.voice.VoicePeers;
import net.millida.core.voice.VoiceService;
import net.millida.core.voice.VoiceSettings;
import net.millida.core.voice.VoiceState;
import net.millida.core.voice.VoiceWorld;
import net.millida.core.voice.session.SvcHandshake;

public final class VoiceHooks {
    public static final String GLUE_CLASS = "net.millida.mod.voice.VoiceGlue";
    private static volatile VoiceService service;
    private static volatile VoiceWorld world;
    private static volatile Joined joined;
    private static volatile boolean simpleVoiceChat;
    private static volatile VoiceOwner owner;
    private static volatile boolean simpleVoiceChatPaused;
    private static volatile boolean broken;
    private static final VoiceOnboarding ONBOARDING;
    private static final VoiceConnectionCue CONNECTION;
    static final String SIMPLE_VOICE_CHAT_CLASS = "de.maxhenkel.voicechat.Voicechat";
    public static final String KEY_TALK = "key.millida.voice_talk";
    public static final String KEY_WHISPER = "key.millida.voice_whisper";
    public static final String KEY_MUTE = "key.millida.voice_mute";
    public static final String KEY_DEAFEN = "key.millida.voice_deafen";
    public static final String KEY_MUTE_PLAYER = "key.millida.voice_mute_player";
    public static final String KEY_SETTINGS = "key.millida.voice_settings";
    private static volatile Screen screen;

    private VoiceHooks() {
    }

    public static void onJoined(Joined listener) {
        joined = listener;
    }

    public static void load(ModLogger logger) {
        VoiceLog.use(logger);
        simpleVoiceChat = VoiceHooks.classPresent(VoiceHooks.class.getClassLoader(), SIMPLE_VOICE_CHAT_CLASS);
        try {
            Class.forName(GLUE_CLASS).getMethod("install", new Class[0]).invoke(null, new Object[0]);
        }
        catch (ReflectiveOperationException absent) {
            logger.debug("Voice chat is not available on this game version");
        }
        catch (LinkageError absent) {
            logger.debug("Voice chat is not available on this game version");
        }
        if (owner == VoiceOwner.SVC) {
            logger.info("Simple Voice Chat is installed and cannot be paused on this game version, FabiClient voice chat stays off");
        } else if (owner == VoiceOwner.MILLIDA_OVER_SVC) {
            logger.info("Simple Voice Chat is installed, FabiClient voice chat pauses it on servers and talks over its channels");
        }
    }

    static boolean classPresent(ClassLoader loader, String name) {
        try {
            Class.forName(name, false, loader);
            return true;
        }
        catch (ClassNotFoundException absent) {
            return false;
        }
        catch (LinkageError absent) {
            return false;
        }
    }

    public static void install(VoiceService value, VoiceWorld installed) {
        world = installed;
        owner = VoiceOwner.of(simpleVoiceChat, simpleVoiceChat && VoiceHooks.pausable(installed));
        if (owner == VoiceOwner.SVC) {
            return;
        }
        value.world(installed);
        service = value;
    }

    private static boolean pausable(VoiceWorld installed) {
        try {
            return installed.pausesSimpleVoiceChat();
        }
        catch (RuntimeException unusable) {
            VoiceLog.once("simple voice chat check", unusable);
            return false;
        }
        catch (LinkageError unusable) {
            VoiceLog.once("simple voice chat check", unusable);
            return false;
        }
    }

    public static boolean overSimpleVoiceChat() {
        return owner == VoiceOwner.MILLIDA_OVER_SVC && service != null;
    }

    public static boolean yieldedToSimpleVoiceChat() {
        return owner == VoiceOwner.SVC;
    }

    public static boolean pauseSimpleVoiceChat() {
        boolean paused;
        VoiceService current = service;
        simpleVoiceChatPaused = paused = current != null && owner.pausesSimpleVoiceChat(current.settings().enabled(), VoiceHooks.serverAddress());
        return paused;
    }

    public static boolean simpleVoiceChatPaused() {
        return simpleVoiceChatPaused;
    }

    public static String serverAddress() {
        VoiceWorld current = world;
        if (current == null) {
            return null;
        }
        try {
            return current.serverAddress();
        }
        catch (RuntimeException unavailable) {
            return null;
        }
    }

    public static boolean available() {
        return service != null;
    }

    public static VoiceService service() {
        return service;
    }

    public static void onJoin() {
        CombatFeed.reset();
        VoiceHooks.announceJoin();
        broken = false;
        VoiceHooks.pauseSimpleVoiceChat();
        VoiceService current = service;
        if (current != null) {
            try {
                current.join();
            }
            catch (Throwable failure) {
                VoiceHooks.fail("join", failure);
            }
        }
    }

    static void fail(String where, Throwable failure) {
        VoiceLog.once("hook " + where, failure);
        broken = true;
        VoiceService current = service;
        if (current == null) {
            return;
        }
        try {
            current.leave();
        }
        catch (Throwable alsoBroken) {
            VoiceLog.once("hook shutdown", alsoBroken);
        }
    }

    private static VoiceService live() {
        return broken ? null : service;
    }

    static void announceJoin() {
        VoiceWorld current = world;
        Joined listener = joined;
        if (current == null || listener == null) {
            return;
        }
        try {
            listener.joined(current);
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    public static void onLeave() {
        simpleVoiceChatPaused = false;
        VoiceService current = service;
        if (current != null) {
            try {
                current.leave();
            }
            catch (Throwable failure) {
                VoiceHooks.fail("leave", failure);
            }
            CONNECTION.forget();
        }
    }

    public static void tick() {
        VoiceService current = VoiceHooks.live();
        if (current != null) {
            try {
                current.tick();
            }
            catch (Throwable failure) {
                VoiceHooks.fail("tick", failure);
                return;
            }
            CONNECTION.observe(VoiceConnectionCue.connected(current.state()));
        }
    }

    public static void onPluginMessage(String channel, byte[] data) {
        VoiceService current = VoiceHooks.live();
        if (current != null) {
            try {
                current.pluginMessage(channel, data);
            }
            catch (Throwable failure) {
                VoiceHooks.fail("plugin message", failure);
            }
        }
    }

    public static boolean onIncompatibleNotice(String serverVersion) {
        VoiceService current = VoiceHooks.live();
        if (current == null) {
            return false;
        }
        try {
            return current.incompatibleNotice(serverVersion);
        }
        catch (Throwable failure) {
            VoiceHooks.fail("notice", failure);
            return false;
        }
    }

    public static List<String> incomingChannels() {
        VoiceService current = service;
        return current == null || !owner.registersChannels() ? Collections.emptyList() : current.incomingChannels();
    }

    public static List<String> outgoingChannels() {
        VoiceService current = service;
        return current == null || !owner.registersChannels() ? Collections.emptyList() : SvcHandshake.outgoingChannels(current.gameVersion());
    }

    public static void pushToTalk(boolean down) {
        VoiceService current = VoiceHooks.live();
        if (current != null) {
            try {
                current.pushToTalk(down);
            }
            catch (Throwable failure) {
                VoiceHooks.fail("push to talk", failure);
            }
        }
    }

    public static void whisper(boolean down) {
        VoiceService current = VoiceHooks.live();
        if (current != null) {
            try {
                current.whisper(down);
            }
            catch (Throwable failure) {
                VoiceHooks.fail("whisper", failure);
            }
        }
    }

    public static void toggleMute() {
        VoiceService current = VoiceHooks.live();
        if (current != null) {
            try {
                current.toggleMute();
            }
            catch (Throwable failure) {
                VoiceHooks.fail("mute", failure);
                return;
            }
            UiSounds.voiceMuted(current.micMuted());
        }
    }

    public static void toggleDeafen() {
        VoiceService current = VoiceHooks.live();
        if (current != null) {
            try {
                current.toggleDeafen();
            }
            catch (Throwable failure) {
                VoiceHooks.fail("deafen", failure);
                return;
            }
            UiSounds.voiceMuted(current.deafened());
        }
    }

    public static VoiceState state() {
        VoiceService current = service;
        return current == null ? VoiceState.DISABLED : current.state();
    }

    public static String reason() {
        VoiceService current = service;
        return current == null ? "unsupported" : current.reason();
    }

    public static String reasonText() {
        VoiceService current = service;
        return current == null ? null : current.reasonText();
    }

    public static boolean pushToTalkHeld() {
        VoiceService current = service;
        return current != null && current.pushToTalkHeld();
    }

    public static boolean isTalking() {
        VoiceService current = service;
        return current != null && current.talking();
    }

    public static boolean isSpeaking(UUID player) {
        VoiceService current = service;
        return current != null && current.speaking(player);
    }

    public static List<String> partySpeakers() {
        VoiceService current = service;
        return current == null ? Collections.emptyList() : current.partySpeakers();
    }

    public static boolean partyAvailable() {
        return VoiceParty.fromEnvironment() != null;
    }

    public static List<VoicePeers.Peer> partyMembers() {
        VoiceService current = service;
        return current == null ? Collections.emptyList() : current.partyMembers();
    }

    public static void screen(Screen value) {
        screen = value;
    }

    public static Screen screen() {
        return screen;
    }

    public static boolean hasVoice(UUID player) {
        VoiceService current = service;
        return current != null && current.hasVoice(player);
    }

    public static boolean isVoiceDisabled(UUID player) {
        VoiceService current = service;
        return current != null && current.voiceDisabled(player);
    }

    public static boolean isMicMuted() {
        VoiceService current = service;
        return current != null && current.micMuted();
    }

    public static boolean isDeafened() {
        VoiceService current = service;
        return current != null && current.deafened();
    }

    public static boolean microphoneFailed() {
        VoiceService current = service;
        return current != null && current.microphoneFailed();
    }

    public static boolean speakerFailed() {
        VoiceService current = service;
        return current != null && current.speakerFailed();
    }

    public static boolean microphoneSilent() {
        VoiceService current = service;
        return current != null && current.microphoneSilent();
    }

    public static String microphoneSilentHintKey() {
        return VoiceHooks.microphoneSilentHintKey(System.getProperty("os.name", ""));
    }

    static String microphoneSilentHintKey(String osName) {
        String os;
        String string = os = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
        if (os.contains("mac") || os.contains("darwin")) {
            return "millida.voice.mic_silent.macos";
        }
        if (os.contains("win")) {
            return "millida.voice.mic_silent.windows";
        }
        return "millida.voice.mic_silent.other";
    }

    public static boolean groupsAvailable() {
        VoiceService current = service;
        return current != null && current.groupsAvailable();
    }

    public static List<VoiceGroup> groups() {
        VoiceService current = service;
        return current == null ? Collections.emptyList() : current.groups();
    }

    public static VoiceGroup currentGroup() {
        VoiceService current = service;
        return current == null ? null : current.currentGroup();
    }

    public static List<String> groupMembers(UUID group) {
        VoiceService current = service;
        return current == null ? Collections.emptyList() : current.groupMembers(group);
    }

    public static boolean groupPasswordWrong() {
        VoiceService current = service;
        return current != null && current.groupPasswordWrong();
    }

    public static boolean joinGroup(UUID group, String password) {
        VoiceService current = service;
        return current != null && current.joinGroup(group, password);
    }

    public static boolean createGroup(String name, String password, int type) {
        VoiceService current = service;
        return current != null && current.createGroup(name, password, type);
    }

    public static boolean leaveGroup() {
        VoiceService current = service;
        return current != null && current.leaveGroup();
    }

    public static double microphoneLevelDb() {
        VoiceService current = service;
        return current == null ? -127.0 : current.microphoneLevelDb();
    }

    public static long pingMillis() {
        VoiceService current = service;
        return current == null ? -1L : current.pingMillis();
    }

    public static VoiceSettings settings() {
        VoiceService current = service;
        return current == null ? null : current.settings();
    }

    public static boolean setupHint() {
        VoiceService current = service;
        return current != null && ONBOARDING.hint(current.state(), current.settings().onboarded(), System.currentTimeMillis());
    }

    public static void setupHintSeen() {
        ONBOARDING.dismiss();
    }

    public static boolean toggleMutePlayer(UUID player) {
        VoiceSettings current = VoiceHooks.settings();
        if (current == null || player == null) {
            return false;
        }
        boolean muted = !current.muted(player);
        current.muted(player, muted);
        VoiceHooks.settingsChanged();
        return muted;
    }

    public static void settingsChanged() {
        VoiceService current = service;
        if (current != null) {
            try {
                current.settingsChanged();
            }
            catch (Throwable failure) {
                VoiceHooks.fail("settings", failure);
            }
        }
    }

    public static List<String> inputDevices() {
        VoiceService current = service;
        return current == null ? Collections.emptyList() : current.inputDevices();
    }

    public static List<String> outputDevices() {
        VoiceService current = service;
        return current == null ? Collections.emptyList() : current.outputDevices();
    }

    static {
        owner = VoiceOwner.MILLIDA;
        ONBOARDING = new VoiceOnboarding();
        CONNECTION = new VoiceConnectionCue();
    }

    public static interface Joined {
        public void joined(VoiceWorld var1);
    }

    public static interface Screen {
        public List<? extends VoicePeers.Peer> nearby();

        public String keyName(String var1, String var2);

        public boolean rebind(String var1, int var2);

        public String reason();

        public String fix();

        public String micSilentHint();

        public String checkVerdict(MicCheck.Verdict var1);
    }
}

