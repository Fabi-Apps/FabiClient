package net.millida.mod;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import org.lwjgl.BufferUtils;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;

/** Sets the Minecraft GLFW window icon and uses the same icon for Windows taskbar. */
public final class FabiClientWindowIcon {
    private FabiClientWindowIcon() {}

    public static void apply(long handle) {
        try (InputStream in = FabiClientWindowIcon.class.getResourceAsStream("/assets/millida/icon.png")) {
            if (in == null) return;
            BufferedImage source = ImageIO.read(in);
            if (source == null) return;

            BufferedImage image = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
            image.getGraphics().drawImage(source, 0, 0, null);

            int width = image.getWidth();
            int height = image.getHeight();
            IntBuffer pixels = BufferUtils.createIntBuffer(width * height);
            int[] rgb = new int[width * height];
            image.getRGB(0, 0, width, height, rgb, 0, width);
            pixels.put(rgb);
            pixels.flip();

            ByteBuffer nativePixels = BufferUtils.createByteBuffer(width * height * 4);
            for (int argb : rgb) {
                nativePixels.put((byte) ((argb >>> 16) & 0xff));
                nativePixels.put((byte) ((argb >>> 8) & 0xff));
                nativePixels.put((byte) (argb & 0xff));
                nativePixels.put((byte) ((argb >>> 24) & 0xff));
            }
            nativePixels.flip();

            GLFWImage.Buffer icons = GLFWImage.create(1);
            GLFWImage icon = icons.get(0);
            icon.set(width, height, nativePixels);
            GLFW.glfwSetWindowIcon(handle, icons);
        } catch (Throwable ignored) {
        }
    }
}
