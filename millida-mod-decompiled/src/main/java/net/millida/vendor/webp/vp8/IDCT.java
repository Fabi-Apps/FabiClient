package net.millida.vendor.webp.vp8;

final class IDCT {
   private static final int cospi8sqrt2minus1 = 20091;
   private static final int sinpi8sqrt2 = 35468;

   public static int[][] idct4x4llm(int[] input) {
      int[] output = new int[16];
      int i = 0;

      for (int offset = 0; i < 4; i++) {
         int a1 = input[offset] + input[offset + 8];
         int b1 = input[offset] - input[offset + 8];
         int temp1 = input[offset + 4] * 35468 >> 16;
         int temp2 = input[offset + 12] + (input[offset + 12] * 20091 >> 16);
         int c1 = temp1 - temp2;
         temp1 = input[offset + 4] + (input[offset + 4] * 20091 >> 16);
         temp2 = input[offset + 12] * 35468 >> 16;
         int d1 = temp1 + temp2;
         output[offset] = a1 + d1;
         output[offset + 12] = a1 - d1;
         output[offset + 4] = b1 + c1;
         output[offset + 8] = b1 - c1;
         offset++;
      }

      i = 0;
      int[][] diff = new int[4][4];
      int ix = 0;

      for (int offset = 0; ix < 4; ix++) {
         int a1 = output[offset * 4] + output[offset * 4 + 2];
         int b1 = output[offset * 4] - output[offset * 4 + 2];
         int temp1 = output[offset * 4 + 1] * 35468 >> 16;
         int temp2 = output[offset * 4 + 3] + (output[offset * 4 + 3] * 20091 >> 16);
         int c1 = temp1 - temp2;
         temp1 = output[offset * 4 + 1] + (output[offset * 4 + 1] * 20091 >> 16);
         temp2 = output[offset * 4 + 3] * 35468 >> 16;
         int d1 = temp1 + temp2;
         output[offset * 4] = a1 + d1 + 4 >> 3;
         output[offset * 4 + 3] = a1 - d1 + 4 >> 3;
         output[offset * 4 + 1] = b1 + c1 + 4 >> 3;
         output[offset * 4 + 2] = b1 - c1 + 4 >> 3;
         diff[0][i] = a1 + d1 + 4 >> 3;
         diff[3][i] = a1 - d1 + 4 >> 3;
         diff[1][i] = b1 + c1 + 4 >> 3;
         diff[2][i] = b1 - c1 + 4 >> 3;
         offset++;
         i++;
      }

      return diff;
   }

   public static int[][] iwalsh4x4(int[] input) {
      int[] output = new int[16];
      int[][] diff = new int[4][4];
      int i = 0;

      for (int offset = 0; i < 4; i++) {
         int a1 = input[offset] + input[offset + 12];
         int b1 = input[offset + 4] + input[offset + 8];
         int c1 = input[offset + 4] - input[offset + 8];
         int d1 = input[offset] - input[offset + 12];
         output[offset] = a1 + b1;
         output[offset + 4] = c1 + d1;
         output[offset + 8] = a1 - b1;
         output[offset + 12] = d1 - c1;
         offset++;
      }

      i = 0;

      for (int offset = 0; i < 4; i++) {
         int a1 = output[offset] + output[offset + 3];
         int b1 = output[offset + 1] + output[offset + 2];
         int c1 = output[offset + 1] - output[offset + 2];
         int d1 = output[offset] - output[offset + 3];
         int a2 = a1 + b1;
         int b2 = c1 + d1;
         int c2 = a1 - b1;
         int d2 = d1 - c1;
         output[offset] = a2 + 3 >> 3;
         output[offset + 1] = b2 + 3 >> 3;
         output[offset + 2] = c2 + 3 >> 3;
         output[offset + 3] = d2 + 3 >> 3;
         diff[0][i] = a2 + 3 >> 3;
         diff[1][i] = b2 + 3 >> 3;
         diff[2][i] = c2 + 3 >> 3;
         diff[3][i] = d2 + 3 >> 3;
         offset += 4;
      }

      return diff;
   }
}
