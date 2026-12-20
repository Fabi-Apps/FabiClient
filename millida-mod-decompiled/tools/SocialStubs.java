import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * SocialStubs — genera clases stub (cuerpos vacíos, return por defecto) para las
 * clases sociales eliminadas que aún son referenciadas por clases conservadas.
 *
 * Uso: java SocialStubs <origin.jar> <refs.txt> <out-dir> <report.txt>
 *   refs.txt: nombres internos (net/millida/...) de clases sociales referenciadas
 *
 * Reglas:
 *  - clase normal  → stub clase: mismo super/interfaces/campos/firmas, cuerpos vacíos
 *  - interfaz      → stub interfaz (métodos abstractos)
 *  - anotación     → stub anotación (interfaz + ACC_ANNOTATION)
 *  - enum          → stub clase (sin flag ENUM); values() devuelve array vacío,
 *                    valueOf devuelve null
 *  - <clinit>      → nunca se emite
 *  - bytecode: V1_8 (52) para cargar en cualquier JVM soportada
 *  - closure: si el super/interfaz de un stub también es social, se stubbea también
 *  - <init>: llama al constructor REAL del super con su descriptor (findSuperCtor);
 *    llamarlo con la firma del constructor del stub lanzaba NoSuchMethodError, y la
 *    ruta «super desconocido» no apilaba el receptor (ALOAD 0) y no verificaba.
 */
public class SocialStubs {

    private static final Set<String> done = new HashSet<>();
    private static final Map<String, byte[]> originClasses = new HashMap<>();
    private static final List<String> report = new ArrayList<>();
    private static Path outDir;

    public static void main(String[] args) throws IOException {
        Path jar = Paths.get(args[0]);
        Path refs = Paths.get(args[1]);
        Path socialList = Paths.get(args[2]);
        outDir = Paths.get(args[3]);
        Path reportPath = Paths.get(args[4]);
        Files.createDirectories(outDir);

        // 1. leer clases del origin
        try (ZipInputStream zin = new ZipInputStream(Files.newInputStream(jar), StandardCharsets.UTF_8)) {
            ZipEntry e;
            while ((e = zin.getNextEntry()) != null) {
                String n = e.getName();
                if (n.endsWith(".class") && !n.startsWith("META-INF/")) {
                    originClasses.put(n.substring(0, n.length() - 6), zin.readAllBytes());
                }
            }
        }
        // conjunto social: SOLO eso se stubbea (los supers conservados no)
        Set<String> socialSet = new HashSet<>();
        for (String line : Files.readAllLines(socialList, StandardCharsets.UTF_8)) {
            line = line.trim();
            if (!line.isEmpty()) socialSet.add(line);
        }

        // 2. cola inicial = refs sociales que existen en el origin
        List<String> queue = new ArrayList<>();
        for (String line : Files.readAllLines(refs, StandardCharsets.UTF_8)) {
            line = line.trim();
            if (!line.isEmpty() && socialSet.contains(line)
                    && originClasses.containsKey(line) && done.add(line)) {
                queue.add(line);
            }
        }

        // 3. closure: SOLO supers/interfaces SOCIALES de lo stubbeado
        Set<String> processed = new HashSet<>();
        while (!queue.isEmpty()) {
            String name = queue.remove(queue.size() - 1);
            if (!processed.add(name)) continue;
            byte[] data = originClasses.get(name);
            if (data == null) continue;
            ClassReader cr = new ClassReader(data);
            String superName = cr.getSuperName();
            String[] itfs = cr.getInterfaces();
            if (superName != null && superName.startsWith("net/millida/")
                    && socialSet.contains(superName)
                    && originClasses.containsKey(superName) && done.add(superName)) {
                queue.add(superName);
            }
            for (String itf : itfs) {
                if (itf.startsWith("net/millida/") && socialSet.contains(itf)
                        && originClasses.containsKey(itf) && done.add(itf)) {
                    queue.add(itf);
                }
            }
            emitStub(name, cr, socialSet);
        }

        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(reportPath, StandardCharsets.UTF_8))) {
            for (String r : report) w.println(r);
        }
        System.out.println("stubs generados: " + (report.size() - 1));
        for (String r : report) System.out.println("  " + r);
    }

    private static void emitStub(String name, ClassReader cr, Set<String> socialSet) throws IOException {
        int access = cr.getAccess();
        boolean isInterface = (access & Opcodes.ACC_INTERFACE) != 0;
        boolean isAnnotation = (access & Opcodes.ACC_ANNOTATION) != 0;
        boolean isEnum = (access & Opcodes.ACC_ENUM) != 0;
        String kind = isAnnotation ? "anotacion" : isInterface ? "interfaz" : isEnum ? "enum" : "clase";

        org.objectweb.asm.tree.ClassNode cn = new org.objectweb.asm.tree.ClassNode();
        cr.accept(cn, 0);
        SUPER_OF.put(name, cn.superName);

        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_FRAMES | ClassWriter.COMPUTE_MAXS) {
            @Override
            protected String getCommonSuperClass(String type1, String type2) {
                try {
                    return super.getCommonSuperClass(type1, type2);
                } catch (Throwable t) {
                    return "java/lang/Object";
                }
            }
        };
        int stubAccess = Opcodes.ACC_PUBLIC;
        if (isInterface) stubAccess |= Opcodes.ACC_INTERFACE | Opcodes.ACC_ABSTRACT;
        if (isAnnotation) stubAccess |= Opcodes.ACC_ANNOTATION;
        if (!isInterface) stubAccess |= Opcodes.ACC_SUPER;
        cw.visit(Opcodes.V1_8, stubAccess, name, null, cn.superName,
                cn.interfaces == null ? null : cn.interfaces.toArray(new String[0]));
        cw.visitSource("SocialStub", null);

        // anotaciones de clase (p. ej. @ModuleInfo en subclases de HudModule)
        copyClassAnnotations(cn.visibleAnnotations, true, cw, socialSet);
        copyClassAnnotations(cn.invisibleAnnotations, false, cw, socialSet);

        // campos: mismos accesos (sin final para permitir defaults)
        if (cn.fields != null) {
            for (org.objectweb.asm.tree.FieldNode f : cn.fields) {
                int fa = f.access & ~Opcodes.ACC_FINAL;
                cw.visitField(fa, f.name, f.desc, f.signature, null).visitEnd();
            }
        }

        // métodos: todos menos <clinit>
        if (cn.methods != null) {
            for (org.objectweb.asm.tree.MethodNode m : cn.methods) {
                if (m.name.equals("<clinit>")) continue;
                int ma = m.access;
                String[] ex = m.exceptions == null ? null : m.exceptions.toArray(new String[0]);
                if (isInterface && (ma & Opcodes.ACC_STATIC) == 0) {
                    // interfaz: métodos de instancia abstractos
                    ma = (ma & ~(Opcodes.ACC_FINAL | Opcodes.ACC_SYNCHRONIZED | Opcodes.ACC_NATIVE))
                            | Opcodes.ACC_ABSTRACT;
                    MethodVisitor mv = cw.visitMethod(ma, m.name, m.desc, m.signature, ex);
                    mv.visitEnd();
                    continue;
                }
                ma = ma & ~(Opcodes.ACC_ABSTRACT | Opcodes.ACC_NATIVE | Opcodes.ACC_SYNCHRONIZED);
                MethodVisitor mv = cw.visitMethod(ma, m.name, m.desc, m.signature, ex);
                emitDefaultBody(cw, mv, name, m.name, m.desc, m.access);
                mv.visitMaxs(0, 0);
                mv.visitEnd();
            }
        }

        cw.visitEnd();
        Path out = outDir.resolve(name + ".class");
        Files.createDirectories(out.getParent());
        Files.write(out, cw.toByteArray());
        report.add(kind + "\t" + name);
    }

    private static void copyClassAnnotations(List<org.objectweb.asm.tree.AnnotationNode> list,
                                             boolean visible, ClassWriter cw, Set<String> socialSet) {
        if (list == null) return;
        for (org.objectweb.asm.tree.AnnotationNode an : list) {
            if (annotationSafe(an, socialSet)) {
                an.accept(cw.visitAnnotation(an.desc, visible));
            }
        }
    }

    private static boolean annotationSafe(org.objectweb.asm.tree.AnnotationNode an, Set<String> socialSet) {
        if (an == null || !descriptorSafe(an.desc, socialSet)) return false;
        if (an.values == null) return true;
        for (int i = 1; i < an.values.size(); i += 2) {
            if (!annotationValueSafe(an.values.get(i), socialSet)) return false;
        }
        return true;
    }

    private static boolean annotationValueSafe(Object val, Set<String> socialSet) {
        if (val instanceof org.objectweb.asm.Type) {
            return descriptorSafe(((org.objectweb.asm.Type) val).getDescriptor(), socialSet);
        }
        if (val instanceof String[]) {
            String[] e = (String[]) val;
            return e.length == 0 || descriptorSafe(e[0], socialSet);
        }
        if (val instanceof org.objectweb.asm.tree.AnnotationNode) {
            return annotationSafe((org.objectweb.asm.tree.AnnotationNode) val, socialSet);
        }
        if (val instanceof List<?>) {
            for (Object item : (List<?>) val) {
                if (!annotationValueSafe(item, socialSet)) return false;
            }
        }
        return true;
    }

    private static boolean descriptorSafe(String desc, Set<String> socialSet) {
        if (desc == null) return true;
        if (desc.startsWith("L") && desc.endsWith(";")) {
            String internal = desc.substring(1, desc.length() - 1);
            return !socialSet.contains(internal) || done.contains(internal);
        }
        if (desc.startsWith("[")) {
            return descriptorSafe(desc.substring(1), socialSet);
        }
        return true;
    }

    private static void emitDefaultBody(ClassWriter cw, MethodVisitor mv, String owner,
                                        String mname, String desc, int origAccess) {
        boolean isCtor = mname.equals("<init>");
        org.objectweb.asm.Type[] args = org.objectweb.asm.Type.getArgumentTypes(desc);
        org.objectweb.asm.Type ret = org.objectweb.asm.Type.getReturnType(desc);
        if (isCtor) {
            // Constructor del SUPER real (findSuperCtor): llamar al <init> del super con la firma del
            // propio constructor del stub lanzaba NoSuchMethodError cuando ambas firmas no coincidían.
            // El receptor (ALOAD 0) se apila SIEMPRE: sin él, la ruta «super desconocido» no verificaba.
            String superName = SUPER_OF.get(owner);
            String target = superName == null || "java/lang/Object".equals(superName) ? "java/lang/Object" : superName;
            String superCtor = findSuperCtor(superName, args);
            mv.visitVarInsn(Opcodes.ALOAD, 0);
            org.objectweb.asm.Type[] superArgs = org.objectweb.asm.Type.getArgumentTypes(superCtor);
            for (org.objectweb.asm.Type t : superArgs) {
                pushDefault(mv, t);
            }
            mv.visitMethodInsn(Opcodes.INVOKESPECIAL, target, "<init>", superCtor, false);
            mv.visitInsn(Opcodes.RETURN);
            return;
        }
        // values() de enum → array vacío del tipo propio
        if (mname.equals("values") && desc.equals("()[L" + owner + ";")) {
            mv.visitLdcInsn(0);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, owner);
            mv.visitInsn(Opcodes.ARETURN);
            return;
        }
        pushDefault(mv, ret);
        mv.visitInsn(ret.getOpcode(Opcodes.IRETURN));
    }

    /**
     * Descriptor del <init> del super con el que el stub puede enlazar:
     *  - super ausente u Object → "()V" (siempre existe);
     *  - java/lang/Enum → "(Ljava/lang/String;I)V" (la firma que conserva el stub del enum);
     *  - super de origin.jar → el constructor con el MISMO número de argumentos que el del stub;
     *    si no hay ninguno de igual aridad, el primer <init> del super; si no hay ninguno, "()V".
     * Los cuerpos por defecto solo necesitan un <init> REAL del super: la aridad es una
     * coincidencia simple, suficiente para que el enlace no muera con NoSuchMethodError.
     */
    private static String findSuperCtor(String superName, org.objectweb.asm.Type[] args) {
        if (superName == null || "java/lang/Object".equals(superName)) return "()V";
        if ("java/lang/Enum".equals(superName)) return "(Ljava/lang/String;I)V";
        byte[] data = originClasses.get(superName);
        if (data == null) return "()V";
        String first = null;
        for (org.objectweb.asm.tree.MethodNode m : readMethods(new ClassReader(data))) {
            if (!m.name.equals("<init>")) continue;
            if (first == null) first = m.desc;
            int ctorArgs = org.objectweb.asm.Type.getArgumentTypes(m.desc).length;
            if (ctorArgs == args.length) return m.desc;
        }
        return first != null ? first : "()V";
    }

    private static String sigOf(org.objectweb.asm.Type[] args) {
        StringBuilder sb = new StringBuilder("(");
        for (org.objectweb.asm.Type t : args) sb.append(t.getDescriptor());
        sb.append(")V");
        return sb.toString();
    }

    private static void pushDefault(MethodVisitor mv, org.objectweb.asm.Type t) {
        switch (t.getSort()) {
            case org.objectweb.asm.Type.VOID: break;
            case org.objectweb.asm.Type.BOOLEAN:
            case org.objectweb.asm.Type.BYTE:
            case org.objectweb.asm.Type.SHORT:
            case org.objectweb.asm.Type.CHAR:
            case org.objectweb.asm.Type.INT:
                mv.visitInsn(Opcodes.ICONST_0); break;
            case org.objectweb.asm.Type.LONG: mv.visitInsn(Opcodes.LCONST_0); break;
            case org.objectweb.asm.Type.FLOAT: mv.visitInsn(Opcodes.FCONST_0); break;
            case org.objectweb.asm.Type.DOUBLE: mv.visitInsn(Opcodes.DCONST_0); break;
            default: mv.visitInsn(Opcodes.ACONST_NULL); break;
        }
    }

    private static final Map<String, String> SUPER_OF = new HashMap<>();

    private static List<org.objectweb.asm.tree.FieldNode> readFields(ClassReader cr) {
        List<org.objectweb.asm.tree.FieldNode> out = new ArrayList<>();
        ClassReader r = new ClassReader(cr.b);
        r.accept(new org.objectweb.asm.ClassVisitor(Opcodes.ASM9) {
            @Override
            public org.objectweb.asm.FieldVisitor visitField(int access, String name, String desc,
                                                             String signature, Object value) {
                out.add(new org.objectweb.asm.tree.FieldNode(access, name, desc, signature, value));
                return null;
            }
            @Override
            public void visit(int version, int access, String name, String sig, String sup, String[] itf) {
                SUPER_OF.put(name, sup);
            }
        }, ClassReader.SKIP_CODE);
        return out;
    }

    private static List<org.objectweb.asm.tree.MethodNode> readMethods(ClassReader cr) {
        List<org.objectweb.asm.tree.MethodNode> out = new ArrayList<>();
        ClassReader r = new ClassReader(cr.b);
        r.accept(new org.objectweb.asm.ClassVisitor(Opcodes.ASM9) {
            @Override
            public org.objectweb.asm.MethodVisitor visitMethod(int access, String name, String desc,
                                                               String signature, String[] exceptions) {
                org.objectweb.asm.tree.MethodNode mn = new org.objectweb.asm.tree.MethodNode(access, name, desc,
                        signature, exceptions);
                out.add(mn);
                return mn;
            }
        }, 0);
        return out;
    }
}
