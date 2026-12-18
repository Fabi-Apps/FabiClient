/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.chat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.text.SafeText;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class FriendRelay {
    public static final int MAX_TEXT = 256;
    private final Map<String, Long> seen = new HashMap<String, Long>();
    private final Set<String> asking = new HashSet<String>();
    private boolean primed;
    private long generation;

    public void tick(final FriendsFeed feed, Out out, final String attachmentText) {
        ArrayList<Peer> peers = new ArrayList<Peer>();
        for (FriendsCodec.Friend friend : feed.friends()) {
            peers.add(new Peer(friend.userId, friend.nickname, friend.lastMessageAt));
        }
        this.tick(feed.loaded(), peers, new Fetch(){

            @Override
            public void latest(String userId, final Done done) {
                feed.peek(userId, new FriendsFeed.Peeked(){

                    @Override
                    public void peeked(List<FriendsCodec.Message> messages) {
                        done.done(messages == null ? null : FriendRelay.notes(messages, attachmentText));
                    }
                });
            }
        }, out);
    }

    static List<Note> notes(List<FriendsCodec.Message> messages, String attachmentText) {
        ArrayList<Note> out = new ArrayList<Note>(messages.size());
        for (FriendsCodec.Message message : messages) {
            if (message.deleted) continue;
            String text = message.text == null || message.text.trim().isEmpty() ? attachmentText : message.text;
            out.add(new Note(message.mine, text, message.ts));
        }
        return out;
    }

    public void tick(boolean loaded, List<Peer> peers, Fetch fetch, final Out out) {
        if (!loaded) {
            if (this.primed) {
                this.primed = false;
                this.seen.clear();
                this.asking.clear();
                ++this.generation;
            }
            return;
        }
        if (!this.primed) {
            this.primed = true;
            for (Peer peer : peers) {
                this.seen.put(peer.userId, peer.lastMessageAt);
            }
            return;
        }
        for (final Peer peer : peers) {
            Long known = this.seen.get(peer.userId);
            if (known == null) {
                this.seen.put(peer.userId, peer.lastMessageAt);
                continue;
            }
            if (peer.lastMessageAt <= known || this.asking.contains(peer.userId)) continue;
            final long since = known;
            final long asked = this.generation;
            this.asking.add(peer.userId);
            fetch.latest(peer.userId, new Done(){

                @Override
                public void done(List<Note> notes) {
                    if (asked != FriendRelay.this.generation) {
                        return;
                    }
                    FriendRelay.this.asking.remove(peer.userId);
                    long newest = Math.max(since, peer.lastMessageAt);
                    for (Note note : notes == null ? Collections.<Note>emptyList() : notes) {
                        String text;
                        newest = Math.max(newest, note.ts);
                        if (note.mine || note.ts <= since || (text = SafeText.clean(note.text, 256)).isEmpty()) continue;
                        out.message(peer.userId, SafeText.clean(peer.nick, 32), text);
                    }
                    FriendRelay.this.seen.put(peer.userId, newest);
                }
            });
        }
    }

    public static final class Peer {
        final String userId;
        final String nick;
        final long lastMessageAt;

        public Peer(String userId, String nick, long lastMessageAt) {
            this.userId = userId;
            this.nick = nick;
            this.lastMessageAt = lastMessageAt;
        }
    }

    public static interface Fetch {
        public void latest(String var1, Done var2);
    }

    public static interface Out {
        public void message(String var1, String var2, String var3);
    }

    public static final class Note {
        final boolean mine;
        final String text;
        final long ts;

        public Note(boolean mine, String text, long ts) {
            this.mine = mine;
            this.text = text;
            this.ts = ts;
        }
    }

    public static interface Done {
        public void done(List<Note> var1);
    }
}

