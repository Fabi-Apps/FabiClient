package net.millida.vendor.webp;

public final class YCbCrConverter {
   private static final int SCALEBITS = 16;
   private static final int MAXJSAMPLE = 255;
   private static final int CENTERJSAMPLE = 128;
   private static final int ONE_HALF = 32768;

   public static void convertYCbCr2RGB(byte[] yCbCr, byte[] rgb, double[] coefficients, double[] referenceBW, int offset) {
      double y;
      double cb;
      double cr;
      if (referenceBW == null) {
         y = yCbCr[offset] & 255;
         cb = (yCbCr[offset + 1] & 255) - 128;
         cr = (yCbCr[offset + 2] & 255) - 128;
      } else {
         y = ((yCbCr[offset] & 255) - referenceBW[0]) * 255.0 / (referenceBW[1] - referenceBW[0]);
         cb = ((yCbCr[offset + 1] & 255) - referenceBW[2]) * 127.0 / (referenceBW[3] - referenceBW[2]);
         cr = ((yCbCr[offset + 2] & 255) - referenceBW[4]) * 127.0 / (referenceBW[5] - referenceBW[4]);
      }

      double lumaRed = coefficients[0];
      double lumaGreen = coefficients[1];
      double lumaBlue = coefficients[2];
      int red = (int)Math.round(cr * (2.0 - 2.0 * lumaRed) + y);
      int blue = (int)Math.round(cb * (2.0 - 2.0 * lumaBlue) + y);
      int green = (int)Math.round((y - lumaRed * red - lumaBlue * blue) / lumaGreen);
      rgb[offset] = clamp(red);
      rgb[offset + 2] = clamp(blue);
      rgb[offset + 1] = clamp(green);
   }

   public static void convertJPEGYCbCr2RGB(byte[] yCbCr, byte[] rgb, int offset) {
      int y = yCbCr[offset] & 255;
      int cb = yCbCr[offset + 1] & 255;
      int cr = yCbCr[offset + 2] & 255;
      rgb[offset] = clamp(y + YCbCrConverter.JPEG.Cr_R_LUT[cr]);
      rgb[offset + 1] = clamp(y + (YCbCrConverter.JPEG.Cb_G_LUT[cb] + YCbCrConverter.JPEG.Cr_G_LUT[cr] >> 16));
      rgb[offset + 2] = clamp(y + YCbCrConverter.JPEG.Cb_B_LUT[cb]);
   }

   public static void convertRec601YCbCr2RGB(byte[] yCbCr, byte[] rgb, int offset) {
      int y = yCbCr[offset] & 255;
      int cb = yCbCr[offset + 1] & 255;
      int cr = yCbCr[offset + 2] & 255;
      rgb[offset] = clamp(YCbCrConverter.ITU_R_601.Y_LUT[y] + YCbCrConverter.ITU_R_601.Cr_R_LUT[cr]);
      rgb[offset + 1] = clamp(YCbCrConverter.ITU_R_601.Y_LUT[y] + (YCbCrConverter.ITU_R_601.Cr_G_LUT[cr] + YCbCrConverter.ITU_R_601.Cb_G_LUT[cb] >> 16));
      rgb[offset + 2] = clamp(YCbCrConverter.ITU_R_601.Y_LUT[y] + YCbCrConverter.ITU_R_601.Cb_B_LUT[cb]);
   }

   private static byte clamp(int val) {
      return (byte)Math.max(0, Math.min(255, val));
   }

   private static final class ITU_R_601 {
      private static final int[] Cr_R_LUT = new int[256];
      private static final int[] Cb_B_LUT = new int[256];
      private static final int[] Cr_G_LUT = new int[256];
      private static final int[] Cb_G_LUT = new int[256];
      private static final int[] Y_LUT = new int[256];

      private static void buildYCCtoRGBtable() {
         int i = 0;

         for (int x = -128; i <= 255; x++) {
            Cr_R_LUT[i] = 104597 * x + 32768 >> 16;
            Cb_B_LUT[i] = 132201 * x + 32768 >> 16;
            Cr_G_LUT[i] = -53279 * x;
            Cb_G_LUT[i] = -25674 * x + 32768;
            Y_LUT[i] = 76309 * (i - 16) + 32768 >> 16;
            i++;
         }
      }

      static {
         buildYCCtoRGBtable();
      }
   }

   private static final class JPEG {
      private static final int[] Cr_R_LUT = new int[256];
      private static final int[] Cb_B_LUT = new int[256];
      private static final int[] Cr_G_LUT = new int[256];
      private static final int[] Cb_G_LUT = new int[256];

      private static void buildYCCtoRGBtable() {
         int i = 0;

         for (int x = -128; i <= 255; x++) {
            Cr_R_LUT[i] = (int)(91881.972 * x + 32768.0) >> 16;
            Cb_B_LUT[i] = (int)(116130.292 * x + 32768.0) >> 16;
            Cr_G_LUT[i] = -46802 * x;
            Cb_G_LUT[i] = -22554 * x + 32768;
            i++;
         }
      }

      static {
         buildYCCtoRGBtable();
      }
   }
}
