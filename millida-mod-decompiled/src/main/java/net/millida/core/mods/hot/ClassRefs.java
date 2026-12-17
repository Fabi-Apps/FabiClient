/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods.hot;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class ClassRefs {
    static final String MIXIN = "Lorg/spongepowered/asm/mixin/Mixin;";
    private static final int MAGIC = -889275714;
    public final String name;
    public final Set<String> classes;
    public final Set<String> methods;
    public final Set<String> fields;
    public final boolean mixin;
    public final List<String> mixinTargets;

    private ClassRefs(String name, Set<String> classes, Set<String> methods, Set<String> fields, boolean mixin, List<String> mixinTargets) {
        this.name = name;
        this.classes = Collections.unmodifiableSet(classes);
        this.methods = Collections.unmodifiableSet(methods);
        this.fields = Collections.unmodifiableSet(fields);
        this.mixin = mixin;
        this.mixinTargets = Collections.unmodifiableList(mixinTargets);
    }

    public static ClassRefs read(byte[] data) throws IOException {
        if (data == null) {
            throw new IOException("no class data");
        }
        try {
            return new Reader(data).read();
        }
        catch (RuntimeException malformed) {
            throw new IOException("malformed class file", malformed);
        }
    }

    public boolean callsMethod(String owner, String methodName) {
        return this.methods.contains(owner + "." + methodName);
    }

    public boolean readsField(String owner, String fieldName) {
        return this.fields.contains(owner + "." + fieldName);
    }

    static String binaryName(String raw) {
        String name = raw.trim();
        if (name.startsWith("L") && name.endsWith(";")) {
            name = name.substring(1, name.length() - 1);
        }
        return name.replace('/', '.');
    }

    private static final class Reader {
        private final DataInputStream in;
        private Object[] pool;
        private int[] tags;

        Reader(byte[] data) {
            this.in = new DataInputStream(new ByteArrayInputStream(data));
        }

        ClassRefs read() throws IOException {
            if (this.in.readInt() != -889275714) {
                throw new IOException("not a class file");
            }
            this.in.readUnsignedShort();
            this.in.readUnsignedShort();
            this.readPool();
            this.in.readUnsignedShort();
            String self = this.className(this.in.readUnsignedShort());
            this.in.readUnsignedShort();
            int interfaces = this.in.readUnsignedShort();
            for (int i = 0; i < interfaces; ++i) {
                this.in.readUnsignedShort();
            }
            this.skipMembers();
            this.skipMembers();
            LinkedHashSet<String> classes = new LinkedHashSet<String>();
            LinkedHashSet<String> methods = new LinkedHashSet<String>();
            LinkedHashSet<String> fields = new LinkedHashSet<String>();
            this.collect(classes, methods, fields);
            ArrayList<String> targets = new ArrayList<String>();
            boolean mixin = false;
            int attributes = this.in.readUnsignedShort();
            for (int i = 0; i < attributes; ++i) {
                String attribute = this.utf(this.in.readUnsignedShort());
                int length = this.in.readInt();
                if ("RuntimeInvisibleAnnotations".equals(attribute) || "RuntimeVisibleAnnotations".equals(attribute)) {
                    int count = this.in.readUnsignedShort();
                    for (int a = 0; a < count; ++a) {
                        mixin |= this.annotation(targets);
                    }
                    continue;
                }
                this.skip(length);
            }
            return new ClassRefs(self, classes, methods, fields, mixin, targets);
        }

        private void readPool() throws IOException {
            int count = this.in.readUnsignedShort();
            this.pool = new Object[count];
            this.tags = new int[count];
            block8: for (int index = 1; index < count; ++index) {
                int tag;
                this.tags[index] = tag = this.in.readUnsignedByte();
                switch (tag) {
                    case 1: {
                        this.pool[index] = this.in.readUTF();
                        continue block8;
                    }
                    case 3: 
                    case 4: {
                        this.in.readInt();
                        continue block8;
                    }
                    case 5: 
                    case 6: {
                        this.in.readLong();
                        ++index;
                        continue block8;
                    }
                    case 7: 
                    case 8: 
                    case 16: 
                    case 19: 
                    case 20: {
                        this.pool[index] = new int[]{this.in.readUnsignedShort()};
                        continue block8;
                    }
                    case 9: 
                    case 10: 
                    case 11: 
                    case 12: 
                    case 17: 
                    case 18: {
                        this.pool[index] = new int[]{this.in.readUnsignedShort(), this.in.readUnsignedShort()};
                        continue block8;
                    }
                    case 15: {
                        this.in.readUnsignedByte();
                        this.in.readUnsignedShort();
                        continue block8;
                    }
                    default: {
                        throw new IOException("unknown constant pool tag " + tag);
                    }
                }
            }
        }

        private void collect(Set<String> classes, Set<String> methods, Set<String> fields) throws IOException {
            for (int index = 1; index < this.pool.length; ++index) {
                int tag = this.tags[index];
                if (tag == 7) {
                    String name = this.className(index);
                    if (name == null) continue;
                    classes.add(name);
                    continue;
                }
                if (tag != 9 && tag != 10 && tag != 11) continue;
                int[] ref = (int[])this.pool[index];
                String owner = this.className(ref[0]);
                int[] nameAndType = (int[])this.pool[ref[1]];
                String member = owner + "." + this.utf(nameAndType[0]);
                if (tag == 9) {
                    fields.add(member);
                    continue;
                }
                methods.add(member);
            }
        }

        private String className(int index) throws IOException {
            int dims;
            if (index == 0) {
                return null;
            }
            if (this.tags[index] != 7) {
                throw new IOException("constant " + index + " is not a class");
            }
            String raw = this.utf(((int[])this.pool[index])[0]);
            for (dims = 0; dims < raw.length() && raw.charAt(dims) == '['; ++dims) {
            }
            if (dims == 0) {
                return raw;
            }
            String element = raw.substring(dims);
            return element.startsWith("L") && element.endsWith(";") ? element.substring(1, element.length() - 1) : null;
        }

        private String utf(int index) throws IOException {
            if (index <= 0 || index >= this.pool.length || this.tags[index] != 1) {
                throw new IOException("constant " + index + " is not a string");
            }
            return (String)this.pool[index];
        }

        private void skipMembers() throws IOException {
            int count = this.in.readUnsignedShort();
            for (int i = 0; i < count; ++i) {
                this.in.readUnsignedShort();
                this.in.readUnsignedShort();
                this.in.readUnsignedShort();
                int attributes = this.in.readUnsignedShort();
                for (int a = 0; a < attributes; ++a) {
                    this.in.readUnsignedShort();
                    this.skip(this.in.readInt());
                }
            }
        }

        private void skip(int length) throws IOException {
            if (length < 0) {
                throw new IOException("negative attribute length");
            }
            this.in.readFully(new byte[length]);
        }

        private boolean annotation(List<String> targets) throws IOException {
            String type = this.utf(this.in.readUnsignedShort());
            boolean mixin = ClassRefs.MIXIN.equals(type);
            int pairs = this.in.readUnsignedShort();
            for (int i = 0; i < pairs; ++i) {
                String element = this.utf(this.in.readUnsignedShort());
                boolean wanted = mixin && ("value".equals(element) || "targets".equals(element));
                this.value(wanted ? targets : null);
            }
            return mixin;
        }

        private void value(List<String> targets) throws IOException {
            int tag = this.in.readUnsignedByte();
            switch (tag) {
                case 66: 
                case 67: 
                case 68: 
                case 70: 
                case 73: 
                case 74: 
                case 83: 
                case 90: {
                    this.in.readUnsignedShort();
                    break;
                }
                case 99: 
                case 115: {
                    String text = this.utf(this.in.readUnsignedShort());
                    if (targets == null) break;
                    targets.add(ClassRefs.binaryName(text));
                    break;
                }
                case 101: {
                    this.in.readUnsignedShort();
                    this.in.readUnsignedShort();
                    break;
                }
                case 64: {
                    this.annotation(new ArrayList<String>());
                    break;
                }
                case 91: {
                    int count = this.in.readUnsignedShort();
                    for (int i = 0; i < count; ++i) {
                        this.value(targets);
                    }
                    break;
                }
                default: {
                    throw new IOException("unknown element value tag " + (char)tag);
                }
            }
        }
    }
}

