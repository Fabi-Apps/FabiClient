/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map.diorama;

import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UTFDataFormatException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.zip.GZIPOutputStream;
import java.util.zip.ZipException;
import net.millida.core.hud.map.diorama.DioramaCapture;
import net.millida.core.hud.map.diorama.DioramaChunk;

public final class DioramaStore {
    public static final String FOLDER = "diorama-cache";
    static final String SUFFIX = ".mdc";
    static final int MAGIC = 1296319281;
    static final int VERSION = 1;
    static final int MAX_CHUNKS = 512;
    static final int MAX_REGIONS = 1024;
    static final long MAX_FILE_BYTES = 0x400000L;
    static final long MAX_UNPACKED_BYTES = 0x1000000L;
    static final int MAX_COORDINATE = 0x400000;
    static final int MIN_Y = -4096;
    static final int MAX_Y = 4096;
    private static volatile Path root;

    private DioramaStore() {
    }

    static Path root() {
        return root;
    }

    public static void root(Path folder) {
        root = folder;
    }

    static Path file(Path folder, String place, int regionX, int regionZ) {
        if (folder == null || place == null || place.isEmpty()) {
            return null;
        }
        return folder.resolve(DioramaStore.digest(place)).resolve("r." + regionX + "." + regionZ + SUFFIX);
    }

    static Path file(String place, int regionX, int regionZ) {
        return DioramaStore.file(root, place, regionX, regionZ);
    }

    static void merge(Path file, String[] names, boolean[] opaque, List<DioramaChunk> fresh) throws IOException {
        Stored old = DioramaStore.read(file);
        ArrayList<String> mergedNames = new ArrayList<String>(Arrays.asList(names));
        ArrayList<Boolean> mergedOpaque = new ArrayList<Boolean>();
        for (boolean each : opaque) {
            mergedOpaque.add(each);
        }
        ArrayList<DioramaChunk> chunks = new ArrayList<DioramaChunk>(fresh);
        if (old != null) {
            HashSet<Long> taken = new HashSet<Long>();
            for (DioramaChunk chunk : fresh) {
                taken.add(DioramaCapture.key(chunk.chunkX, chunk.chunkZ));
            }
            HashMap<String, Integer> index = new HashMap<String, Integer>();
            for (int i = 0; i < mergedNames.size(); ++i) {
                index.put((String)mergedNames.get(i), i);
            }
            int[] remap = new int[old.names.length];
            for (int i = 1; i < remap.length; ++i) {
                Integer known = (Integer)index.get(old.names[i]);
                if (known == null) {
                    known = mergedNames.size();
                    mergedNames.add(old.names[i]);
                    mergedOpaque.add(old.opaque[i]);
                    index.put(old.names[i], known);
                }
                remap[i] = known;
            }
            for (DioramaChunk chunk : old.chunks) {
                if (taken.contains(DioramaCapture.key(chunk.chunkX, chunk.chunkZ))) continue;
                short[][] columns = new short[chunk.columns.length][];
                for (int c = 0; c < columns.length; ++c) {
                    columns[c] = new short[chunk.columns[c].length];
                    for (int i = 0; i < columns[c].length; ++i) {
                        columns[c][i] = (short)remap[chunk.columns[c][i]];
                    }
                }
                chunks.add(new DioramaChunk(chunk.chunkX, chunk.chunkZ, chunk.low, chunk.top, columns));
            }
        }
        if (mergedNames.size() > 8192) {
            DioramaStore.write(file, names, opaque, fresh);
            return;
        }
        boolean[] solid = new boolean[mergedOpaque.size()];
        for (int i = 0; i < solid.length; ++i) {
            solid[i] = (Boolean)mergedOpaque.get(i);
        }
        DioramaStore.write(file, mergedNames.toArray(new String[0]), solid, chunks);
    }

    static void prune(Path folder, int keep) throws IOException {
        if (folder == null || !Files.isDirectory(folder, new LinkOption[0])) {
            return;
        }
        ArrayList<Path> files = new ArrayList<Path>();
        try (DirectoryStream<Path> each = Files.newDirectoryStream(folder, "*.mdc");){
            for (Path path : each) {
                files.add(path);
            }
        }
        if (files.size() <= keep) {
            return;
        }
        final HashMap<Path, Long> times = new HashMap<Path, Long>();
        for (Path path : files) {
            times.put(path, Files.getLastModifiedTime(path, new LinkOption[0]).toMillis());
        }
        Collections.sort(files, new Comparator<Path>(){

            @Override
            public int compare(Path a, Path b) {
                return Long.compare((Long)times.get(b), (Long)times.get(a));
            }
        });
        for (int i = keep; i < files.size(); ++i) {
            Files.deleteIfExists((Path)files.get(i));
        }
    }

    static void write(Path file, String[] names, boolean[] opaque, List<DioramaChunk> chunks) throws IOException {
        Files.createDirectories(file.getParent(), new FileAttribute[0]);
        Path partial = file.resolveSibling(file.getFileName() + ".part");
        try {
            DioramaStore.pack(partial, names, opaque, chunks);
            DioramaStore.move(partial, file);
        }
        catch (IOException | RuntimeException failure) {
            Files.deleteIfExists(partial);
            throw failure;
        }
    }

    private static void pack(Path partial, String[] names, boolean[] opaque, List<DioramaChunk> chunks) throws IOException {
        try (OutputStream raw = Files.newOutputStream(partial, new OpenOption[0]);
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new GZIPOutputStream(raw)));){
            out.writeInt(1296319281);
            out.writeInt(1);
            out.writeInt(names.length);
            for (int i = 0; i < names.length; ++i) {
                out.writeUTF(names[i]);
                out.writeBoolean(opaque[i]);
            }
            int count = Math.min(512, chunks.size());
            out.writeInt(count);
            for (int c = 0; c < count; ++c) {
                DioramaChunk chunk = chunks.get(c);
                out.writeInt(chunk.chunkX);
                out.writeInt(chunk.chunkZ);
                for (int i = 0; i < chunk.top.length; ++i) {
                    short[] column;
                    out.writeInt(chunk.top[i]);
                    if (chunk.top[i] == Integer.MIN_VALUE) continue;
                    out.writeInt(chunk.low[i]);
                    for (short id : column = chunk.columns[i]) {
                        out.writeShort(id);
                    }
                }
            }
        }
    }

    private static void move(Path partial, Path file) throws IOException {
        try {
            Files.move(partial, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (AtomicMoveNotSupportedException plain) {
            Files.move(partial, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    static Stored read(Path file) throws IOException {
        if (file == null || !Files.isRegularFile(file, new LinkOption[0]) || Files.size(file) > 0x400000L) {
            return null;
        }
        try {
            return DioramaStore.unpack(file);
        }
        catch (EOFException | UTFDataFormatException | ZipException malformed) {
            return null;
        }
    }

    /*
     * Exception decompiling
     */
    private static Stored unpack(Path file) throws IOException {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [5[TRYBLOCK]], but top level block is 26[FORLOOP]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    static String digest(String place) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(place.getBytes(StandardCharsets.UTF_8));
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < 16; ++i) {
                out.append(String.format("%02x", hash[i] & 0xFF));
            }
            return out.toString();
        }
        catch (NoSuchAlgorithmException missing) {
            throw new IllegalStateException("SHA-256 is part of every Java runtime", missing);
        }
    }

    static final class Stored {
        final String[] names;
        final boolean[] opaque;
        final List<DioramaChunk> chunks;

        Stored(String[] names, boolean[] opaque, List<DioramaChunk> chunks) {
            this.names = names;
            this.opaque = opaque;
            this.chunks = chunks;
        }
    }

    private static final class Capped
    extends FilterInputStream {
        private long left = 0x1000000L;

        Capped(InputStream in) {
            super(in);
        }

        @Override
        public int read() throws IOException {
            if (this.left <= 0L) {
                throw new IOException("Diorama cache unpacks past its limit");
            }
            int value = super.read();
            if (value >= 0) {
                --this.left;
            }
            return value;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            if (this.left <= 0L) {
                throw new IOException("Diorama cache unpacks past its limit");
            }
            int read = super.read(buffer, offset, (int)Math.min((long)length, this.left));
            if (read > 0) {
                this.left -= (long)read;
            }
            return read;
        }
    }
}

