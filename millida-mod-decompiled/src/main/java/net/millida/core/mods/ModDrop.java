/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods;

import java.io.File;
import java.io.IOException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipFile;
import net.millida.core.mods.ModChanges;

public final class ModDrop {
    static final String[] METADATA = new String[]{"fabric.mod.json", "quilt.mod.json", "META-INF/mods.toml", "META-INF/neoforge.mods.toml", "mcmod.info"};

    private ModDrop() {
    }

    public static List<File> mods(List<File> dropped) {
        ArrayList<File> out = new ArrayList<File>();
        if (dropped == null) {
            return out;
        }
        for (File file : dropped) {
            if (!ModDrop.valid(file) || out.contains(file)) continue;
            out.add(file);
        }
        return out;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static boolean valid(File file) {
        if (file == null) return false;
        if (!file.isFile()) return false;
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".jar")) return false;
        if (!ModChanges.validName(file.getName())) {
            return false;
        }
        try (ZipFile zip = new ZipFile(file);){
            for (String name : METADATA) {
                if (zip.getEntry(name) == null) continue;
                boolean bl = true;
                return bl;
            }
            boolean bl = false;
            return bl;
        }
        catch (IOException | RuntimeException unreadable) {
            return false;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Result copy(List<File> mods, File folder) {
        ArrayList<String> copied = new ArrayList<String>();
        ArrayList<String> failed = new ArrayList<String>();
        if (!folder.isDirectory() && !folder.mkdirs()) {
            for (File mod : mods) {
                failed.add(mod.getName());
            }
            return new Result(copied, failed);
        }
        for (File mod : mods) {
            String name = mod.getName();
            File target = new File(folder, name);
            File disabled = new File(folder, name + ".disabled");
            if (!ModDrop.valid(mod) || target.exists() || disabled.exists()) {
                failed.add(name);
                continue;
            }
            File part = new File(folder, name + ".part");
            try {
                Files.copy(mod.toPath(), part.toPath(), StandardCopyOption.REPLACE_EXISTING);
                Files.move(part.toPath(), target.toPath(), new CopyOption[0]);
                copied.add(name);
            }
            catch (IOException | RuntimeException failure) {
                failed.add(name);
            }
            finally {
                if (!part.exists() || part.delete()) continue;
                part.deleteOnExit();
            }
        }
        return new Result(copied, failed);
    }

    public static final class Result {
        public final List<String> copied;
        public final List<String> failed;

        Result(List<String> copied, List<String> failed) {
            this.copied = Collections.unmodifiableList(copied);
            this.failed = Collections.unmodifiableList(failed);
        }
    }
}

