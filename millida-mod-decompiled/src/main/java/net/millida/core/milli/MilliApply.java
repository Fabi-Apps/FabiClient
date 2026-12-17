/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.milli;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.millida.core.milli.MilliChange;

public final class MilliApply {
    private MilliApply() {
    }

    public static boolean idle(MilliChange change, Target target) {
        if (change.type == MilliChange.Type.ACT) {
            return false;
        }
        Object now = target.read(change);
        return now != null && now.equals(change.to);
    }

    public static Applied apply(List<MilliChange> picked, Target target) {
        ArrayList<Entry> done = new ArrayList<Entry>();
        ArrayList<String> failed = new ArrayList<String>();
        for (MilliChange change : picked) {
            if (change.type == MilliChange.Type.ACT) {
                try {
                    done.add(new Entry(change, null, target.perform(change)));
                }
                catch (RuntimeException broken) {
                    failed.add(change.target() + ": " + broken.getMessage());
                }
                continue;
            }
            Object before = target.read(change);
            target.write(change, change.to);
            done.add(new Entry(change, before, null));
        }
        target.saved();
        return new Applied(done, failed);
    }

    public static void revert(Applied applied, Target target) {
        for (int i = applied.entries.size() - 1; i >= 0; --i) {
            Entry entry = applied.entries.get(i);
            if (entry.change.type == MilliChange.Type.ACT) {
                if (entry.undo == null) continue;
                entry.undo.run();
                continue;
            }
            target.write(entry.change, entry.before);
        }
        target.saved();
    }

    public static interface Target {
        public Object read(MilliChange var1);

        public void write(MilliChange var1, Object var2);

        public Runnable perform(MilliChange var1);

        public void saved();
    }

    public static final class Entry {
        public final MilliChange change;
        final Object before;
        final Runnable undo;

        Entry(MilliChange change, Object before, Runnable undo) {
            this.change = change;
            this.before = before;
            this.undo = undo;
        }
    }

    public static final class Applied {
        public final List<Entry> entries;
        public final List<String> failed;

        Applied(List<Entry> entries, List<String> failed) {
            this.entries = Collections.unmodifiableList(entries);
            this.failed = Collections.unmodifiableList(failed);
        }

        public int count() {
            return this.entries.size();
        }

        public boolean lasting() {
            for (Entry entry : this.entries) {
                if (entry.change.type != MilliChange.Type.ACT || entry.undo != null) continue;
                return true;
            }
            return false;
        }
    }
}

