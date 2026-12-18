/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.chat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.chat.ChatTabsGlue;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class ChatListTabs {
    static final int TRACKED = 6000;
    private final ChatTabsGlue glue;
    private final Map<Object, Boolean> seen = new IdentityHashMap<Object, Boolean>();
    private final ArrayDeque<Object> order = new ArrayDeque();
    private boolean watching;

    public ChatListTabs(ChatTabsGlue glue) {
        this.glue = glue;
    }

    public void poll(Chat chat, boolean printed) {
        if (!this.glue.active()) {
            this.watching = false;
            return;
        }
        List<Object> stored = chat.stored();
        if (!this.watching) {
            this.watching = true;
            for (Object message : stored) {
                this.see(message);
            }
            return;
        }
        int fresh = 0;
        while (fresh < stored.size() && !this.seen.containsKey(stored.get(fresh))) {
            ++fresh;
        }
        boolean relayout = false;
        for (int i = fresh - 1; i >= 0; --i) {
            Object replaced;
            Object message = stored.get(i);
            String text = chat.text(message);
            int count = this.glue.arrive(text, printed && i == 0);
            if (count > 1 && (replaced = chat.stacked(message, count)) != null) {
                stored.set(i, replaced);
                message = replaced;
                relayout = true;
            }
            this.see(message);
            relayout |= this.glue.hidden(message, text);
        }
        if (relayout) {
            this.refresh(chat);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void refresh(Chat chat) {
        List<Object> stored = chat.stored();
        ArrayList<Object> all = new ArrayList<Object>(stored);
        ArrayList shown = new ArrayList(all.size());
        for (int i = all.size() - 1; i >= 0; --i) {
            Object message = all.get(i);
            if (this.glue.hidden(message, chat.text(message))) continue;
            shown.add(0, message);
        }
        int scrolled = chat.scrolled();
        stored.clear();
        stored.addAll(shown);
        try {
            chat.relayout();
        }
        finally {
            stored.clear();
            stored.addAll(all);
        }
        if (scrolled > 0) {
            chat.scroll(scrolled);
        }
    }

    private void see(Object message) {
        if (this.seen.put(message, Boolean.TRUE) == null) {
            this.order.addLast(message);
            while (this.order.size() > 6000) {
                this.seen.remove(this.order.removeFirst());
            }
        }
    }

    public static Field field(Class<?> owner, Class<?> type, int ordinal, String ... names) {
        for (String name : names) {
            try {
                Field found = owner.getDeclaredField(name);
                if (!type.isAssignableFrom(found.getType())) continue;
                found.setAccessible(true);
                return found;
            }
            catch (NoSuchFieldException absent) {
                // empty catch block
            }
        }
        int index = 0;
        for (Field each : owner.getDeclaredFields()) {
            if (Modifier.isStatic(each.getModifiers()) || each.getType() != type || index++ != ordinal) continue;
            each.setAccessible(true);
            return each;
        }
        return null;
    }

    public static interface Chat {
        public List<Object> stored();

        public String text(Object var1);

        public Object stacked(Object var1, int var2);

        public void relayout();

        public int scrolled();

        public void scroll(int var1);
    }
}

