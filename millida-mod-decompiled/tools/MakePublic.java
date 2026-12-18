import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

import java.io.FileOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * MakePublic — marca una clase (p.ej. un tipo anidado de MC) como pública en un
 * jar, solo para compilar: tipos que aparecen en firmas de lambdas/callbacks de
 * APIs de Minecraft pero que vanilla mantiene con acceso restringido.
 *
 * Uso: java MakePublic <in.jar> <out.jar> <clase-interna>
 */
public class MakePublic {
    public static void main(String[] args) throws Exception {
        String inJar = args[0];
        String outJar = args[1];
        String cls = args[2];
        int dollar = cls.indexOf('$');
        String outerCls = dollar > 0 ? cls.substring(0, dollar) : null;
        try (ZipFile zf = new ZipFile(inJar);
             ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(outJar))) {
            var en = zf.entries();
            byte[] buf = new byte[65536];
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                zos.putNextEntry(new ZipEntry(e.getName()));
                if (e.getName().equals(cls + ".class") || (outerCls != null && e.getName().equals(outerCls + ".class"))) {
                    boolean isTarget = e.getName().equals(cls + ".class");
                    byte[] bytes = zf.getInputStream(e).readAllBytes();
                    ClassReader cr = new ClassReader(bytes);
                    ClassWriter cw = new ClassWriter(cr, 0);
                    ClassVisitor cv = new ClassVisitor(Opcodes.ASM9, cw) {
                        @Override
                        public void visit(int version, int access, String name, String signature,
                                          String superName, String[] interfaces) {
                            int next = isTarget ? ((access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED)) | Opcodes.ACC_PUBLIC) : access;
                            super.visit(version, next, name, signature, superName, interfaces);
                        }

                        @Override
                        public void visitInnerClass(String name, String outerName, String innerName, int access) {
                            int next = name.equals(cls) ? ((access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED)) | Opcodes.ACC_PUBLIC) : access;
                            super.visitInnerClass(name, outerName, innerName, next);
                        }
                    };
                    cr.accept(cv, 0);
                    zos.write(cw.toByteArray());
                } else {
                    try (var in = zf.getInputStream(e)) {
                        int n;
                        while ((n = in.read(buf)) > 0) zos.write(buf, 0, n);
                    }
                }
                zos.closeEntry();
            }
        }
        System.out.println(">> clase " + cls + " marcada como pública (compile-only)");
    }
}
