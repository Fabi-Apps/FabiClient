package net.millida.vendor.webp.lossless;

import java.awt.image.Raster;
import java.awt.image.WritableRaster;

final class ColorTransform implements Transform {
   private final Raster data;
   private final byte bits;

   public ColorTransform(Raster raster, byte bits) {
      this.data = raster;
      this.bits = bits;
   }

   @Override
   public void applyInverse(WritableRaster raster) {
      int width = raster.getWidth();
      int height = raster.getHeight();
      byte[] rgba = new byte[4];

      for (int y = 0; y < height; y++) {
         for (int x = 0; x < width; x++) {
            this.data.getDataElements(x >> this.bits, y >> this.bits, rgba);
            ColorTransform.ColorTransformElement trans = new ColorTransform.ColorTransformElement(rgba);
            raster.getDataElements(x, y, rgba);
            trans.inverseTransform(rgba);
            raster.setDataElements(x, y, rgba);
         }
      }
   }

   private static void colorTransform(int red, int blue, int green, ColorTransform.ColorTransformElement trans, int[] newRedBlue) {
      int tmp_red = red + colorTransformDelta((byte)trans.green_to_red, (byte)green);
      int tmp_blue = blue + colorTransformDelta((byte)trans.green_to_blue, (byte)green);
      tmp_blue += colorTransformDelta((byte)trans.red_to_blue, (byte)red);
      newRedBlue[0] = tmp_red & 0xFF;
      newRedBlue[1] = tmp_blue & 0xFF;
   }

   private static byte colorTransformDelta(byte t, byte c) {
      return (byte)(t * c >> 5);
   }

   private static final class ColorTransformElement {
      final int green_to_red;
      final int green_to_blue;
      final int red_to_blue;

      ColorTransformElement(byte[] rgba) {
         this.green_to_red = rgba[2];
         this.green_to_blue = rgba[1];
         this.red_to_blue = rgba[0];
      }

      private void inverseTransform(byte[] rgb) {
         int tmp_red = rgb[0];
         int tmp_blue = rgb[2];
         tmp_red += ColorTransform.colorTransformDelta((byte)this.green_to_red, rgb[1]);
         tmp_blue += ColorTransform.colorTransformDelta((byte)this.green_to_blue, rgb[1]);
         tmp_blue += ColorTransform.colorTransformDelta((byte)this.red_to_blue, (byte)tmp_red);
         rgb[0] = (byte)(tmp_red & 0xFF);
         rgb[2] = (byte)(tmp_blue & 0xFF);
      }
   }
}
