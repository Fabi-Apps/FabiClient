/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class EntryList {
    private final int width;
    private final List<String[]> rows;

    EntryList(int width, List<String[]> rows) {
        this.width = width;
        this.rows = Collections.unmodifiableList(new ArrayList<String[]>(rows));
    }

    static EntryList empty(int width) {
        return new EntryList(width, Collections.emptyList());
    }

    public int width() {
        return this.width;
    }

    public int size() {
        return this.rows.size();
    }

    public boolean isEmpty() {
        return this.rows.isEmpty();
    }

    public String get(int row, int field) {
        if (row < 0 || row >= this.rows.size() || field < 0 || field >= this.width) {
            return "";
        }
        return this.rows.get(row)[field];
    }

    public EntryList with(int row, int field, String value) {
        if (row < 0 || row >= this.rows.size() || field < 0 || field >= this.width) {
            return this;
        }
        ArrayList<String[]> copy = new ArrayList<String[]>(this.rows);
        String[] changed = (String[])((String[])copy.get(row)).clone();
        changed[field] = value == null ? "" : value;
        copy.set(row, changed);
        return new EntryList(this.width, copy);
    }

    public EntryList added() {
        ArrayList<String[]> copy = new ArrayList<String[]>(this.rows);
        Object[] blank = new String[this.width];
        Arrays.fill(blank, "");
        copy.add((String[])blank);
        return new EntryList(this.width, copy);
    }

    public EntryList removed(int row) {
        if (row < 0 || row >= this.rows.size()) {
            return this;
        }
        ArrayList<String[]> copy = new ArrayList<String[]>(this.rows);
        copy.remove(row);
        return new EntryList(this.width, copy);
    }

    List<String[]> rows() {
        return this.rows;
    }

    public boolean equals(Object other) {
        if (!(other instanceof EntryList)) {
            return false;
        }
        EntryList list = (EntryList)other;
        if (list.width != this.width || list.rows.size() != this.rows.size()) {
            return false;
        }
        for (int i = 0; i < this.rows.size(); ++i) {
            if (Arrays.equals(this.rows.get(i), list.rows.get(i))) continue;
            return false;
        }
        return true;
    }

    public int hashCode() {
        int hash = this.width;
        for (Object[] objectArray : this.rows) {
            hash = hash * 31 + Arrays.hashCode(objectArray);
        }
        return hash;
    }
}

