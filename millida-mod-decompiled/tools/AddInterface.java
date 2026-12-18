import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * AddInterface — añade una interfaz a una clase dentro de un jar (parche de
 * "interface injection" para compilar contra APIs que la inyectan en runtime,
 * como GeckoLib 5 con los render states de Minecraft).
 *
 * Uso: java AddInterface <in.jar> <out.jar> <clase-interna> <interfaz-interna>
 */
public class AddInterface {
    public static void main(String[] args) throws Exception {
        String inJar = args[0];
        String outJar = args[1];
        String cls = args[2];
        String iface = args[3];
        try (ZipFile zf = new ZipFile(inJar);
             ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(outJar))) {
            var en = zf.entries();
            byte[] buf = new byte[65536];
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                zos.putNextEntry(new ZipEntry(e.getName()));
                if (e.getName().equals(cls + ".class")) {
                    byte[] bytes = zf.getInputStream(e).readAllBytes();
                    ClassReader cr = new ClassReader(bytes);
                    ClassWriter cw = new ClassWriter(cr, 0);
                    ClassVisitor cv = new ClassVisitor(Opcodes.ASM9, cw) {
                        @Override
                        public void visit(int version, int access, String name, String signature,
                                          String superName, String[] interfaces) {
                            boolean has = false;
                            for (String i : interfaces) {
                                if (i.equals(iface)) has = true;
                            }
                            String[] out = interfaces;
                            if (!has) {
                                out = new String[interfaces.length + 1];
                                System.arraycopy(interfaces, 0, out, 0, interfaces.length);
                                out[interfaces.length] = iface;
                            }
                            super.visit(version, access, name, signature, superName, out);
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
        System.out.println(">> interfaz " + iface + " añadida a " + cls);
    }
}
