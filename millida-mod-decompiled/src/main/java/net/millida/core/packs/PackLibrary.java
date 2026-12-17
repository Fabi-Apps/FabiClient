/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.packs;

import java.io.File;
import java.util.List;

public interface PackLibrary {
    public String rename(Item var1, String var2);

    public String delete(Item var1);

    public List<Item> available();

    public List<Item> selected();

    public File folder();

    public int resourceFormat();

    public String replaced(Item var1, String var2);

    public String added(String var1);

    public void openFolder();

    public void done();

    public void classic();

    public static interface Item {
        public String id();

        public String title();

        public String description();

        public Object icon();

        public boolean selected();

        public boolean compatible();

        public boolean fixed();

        public boolean canMoveUp();

        public boolean canMoveDown();

        public void toggle();

        public void moveUp();

        public void moveDown();

        public boolean file();
    }
}

