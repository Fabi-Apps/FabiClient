package net.millida.core.hud.view;

import java.util.Arrays;

final class Mpeg1 {
   private static final int PICTURE = 0;
   private static final int SLICE_FIRST = 1;
   private static final int SLICE_LAST = 175;
   private static final int USER_DATA = 178;
   private static final int SEQUENCE = 179;
   private static final int EXTENSION = 181;
   private static final int INTRA = 1;
   private static final int PREDICTIVE = 2;
   private static final double[] RATES = new double[]{0.0, 23.976, 24.0, 25.0, 29.97, 30.0, 50.0, 59.94, 60.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0};
   static final int MAX_SIDE = 2048;
   private final byte[] bytes;
   private int index;
   private boolean broken;
   private int width;
   private int height;
   private double fps;
   private int mbWidth;
   private int mbSize;
   private int codedWidth;
   private int halfWidth;
   private byte[] currentY;
   private byte[] currentCr;
   private byte[] currentCb;
   private byte[] forwardY;
   private byte[] forwardCr;
   private byte[] forwardCb;
   private int[] intraQuant = Mpeg1Tables.DEFAULT_INTRA_QUANT_MATRIX;
   private int[] nonIntraQuant = Mpeg1Tables.DEFAULT_NON_INTRA_QUANT_MATRIX;
   private final int[] customIntra = new int[64];
   private final int[] customNonIntra = new int[64];
   private final int[] blockData = new int[64];
   private int pictureType;
   private boolean fullPelForward;
   private int forwardRSize;
   private int forwardF;
   private int quantizerScale;
   private boolean sliceBegin;
   private int macroblockAddress;
   private int mbRow;
   private int mbCol;
   private boolean macroblockIntra;
   private boolean macroblockMotFw;
   private int motionFwH;
   private int motionFwV;
   private int motionFwHPrev;
   private int motionFwVPrev;
   private int dcPredictorY;
   private int dcPredictorCr;
   private int dcPredictorCb;

   private Mpeg1(byte[] bytes) {
      this.bytes = bytes;
   }

   static Mpeg1 open(byte[] bytes) {
      if (bytes != null && bytes.length >= 16) {
         Mpeg1 video = new Mpeg1(bytes);

         try {
            while (true) {
               int code = video.nextStartCode();
               if (code == 179 || code == -1) {
                  if (code == -1 || !video.sequenceHeader()) {
                     return null;
                  }
                  break;
               }
            }
         } catch (RuntimeException var3) {
            return null;
         }

         video.index = 0;
         return video;
      } else {
         return null;
      }
   }

   int width() {
      return this.width;
   }

   int height() {
      return this.height;
   }

   double fps() {
      return this.fps;
   }

   void restart() {
      this.index = 0;
   }

   boolean next(int[] argb) {
      if (this.broken) {
         return false;
      } else {
         try {
            while (true) {
               int code = this.nextStartCode();
               if (code == -1) {
                  return false;
               }

               if (code == 179) {
                  if (!this.sequenceHeader()) {
                     this.broken = true;
                     return false;
                  }
               } else if (code == 0 && this.picture(argb)) {
                  return true;
               }
            }
         } catch (RuntimeException var3) {
            this.broken = true;
            return false;
         }
      }
   }

   private boolean sequenceHeader() {
      int newWidth = this.read(12);
      int newHeight = this.read(12);
      this.skip(4);
      this.fps = RATES[this.read(4)];
      this.skip(30);
      if (newWidth >= 1 && newHeight >= 1 && newWidth <= 2048 && newHeight <= 2048 && !(this.fps <= 0.0)) {
         if (newWidth != this.width || newHeight != this.height) {
            this.width = newWidth;
            this.height = newHeight;
            this.mbWidth = this.width + 15 >> 4;
            int mbHeight = this.height + 15 >> 4;
            this.mbSize = this.mbWidth * mbHeight;
            this.codedWidth = this.mbWidth << 4;
            this.halfWidth = this.mbWidth << 3;
            int codedSize = this.codedWidth * (mbHeight << 4);
            this.currentY = new byte[codedSize];
            this.currentCr = new byte[codedSize >> 2];
            this.currentCb = new byte[codedSize >> 2];
            this.forwardY = new byte[codedSize];
            this.forwardCr = new byte[codedSize >> 2];
            this.forwardCb = new byte[codedSize >> 2];
         }

         this.intraQuant = Mpeg1Tables.DEFAULT_INTRA_QUANT_MATRIX;
         this.nonIntraQuant = Mpeg1Tables.DEFAULT_NON_INTRA_QUANT_MATRIX;
         if (this.read(1) == 1) {
            for (int i = 0; i < 64; i++) {
               this.customIntra[Mpeg1Tables.ZIG_ZAG[i]] = this.read(8);
            }

            this.intraQuant = this.customIntra;
         }

         if (this.read(1) == 1) {
            for (int i = 0; i < 64; i++) {
               this.customNonIntra[Mpeg1Tables.ZIG_ZAG[i]] = this.read(8);
            }

            this.nonIntraQuant = this.customNonIntra;
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean picture(int[] argb) {
      this.skip(10);
      this.pictureType = this.read(3);
      this.skip(16);
      if (this.pictureType != 1 && this.pictureType != 2) {
         return false;
      } else {
         if (this.pictureType == 2) {
            this.fullPelForward = this.read(1) == 1;
            int forwardFCode = this.read(3);
            if (forwardFCode == 0) {
               return false;
            }

            this.forwardRSize = forwardFCode - 1;
            this.forwardF = 1 << this.forwardRSize;
         }

         int code;
         do {
            code = this.nextStartCode();
         } while (code == 181 || code == 178);

         while (code >= 1 && code <= 175) {
            this.slice(code & 0xFF);
            code = this.nextStartCode();
         }

         if (code != -1) {
            this.index = Math.max(0, this.index - 32);
         }

         if (argb != null) {
            this.colours(argb);
         }

         byte[] y = this.forwardY;
         byte[] cr = this.forwardCr;
         byte[] cb = this.forwardCb;
         this.forwardY = this.currentY;
         this.forwardCr = this.currentCr;
         this.forwardCb = this.currentCb;
         this.currentY = y;
         this.currentCr = cr;
         this.currentCb = cb;
         return true;
      }
   }

   private void slice(int slice) {
      this.sliceBegin = true;
      this.macroblockAddress = (slice - 1) * this.mbWidth - 1;
      this.motionFwH = this.motionFwHPrev = 0;
      this.motionFwV = this.motionFwVPrev = 0;
      this.dcPredictorY = 128;
      this.dcPredictorCr = 128;
      this.dcPredictorCb = 128;
      this.quantizerScale = this.read(5);

      while (this.read(1) == 1) {
         this.skip(8);
      }

      do {
         this.macroblock();
      } while (!this.nextBytesAreStartCode());
   }

   private void macroblock() {
      int increment = 0;
      int t = this.huffman(Mpeg1Tables.MACROBLOCK_ADDRESS_INCREMENT);

      while (t == 34) {
         t = this.huffman(Mpeg1Tables.MACROBLOCK_ADDRESS_INCREMENT);
      }

      while (t == 35) {
         increment += 33;
         t = this.huffman(Mpeg1Tables.MACROBLOCK_ADDRESS_INCREMENT);
      }

      increment += t;
      if (this.sliceBegin) {
         this.sliceBegin = false;
         this.macroblockAddress += increment;
      } else {
         if (this.macroblockAddress + increment >= this.mbSize) {
            return;
         }

         if (increment > 1) {
            this.dcPredictorY = 128;
            this.dcPredictorCr = 128;
            this.dcPredictorCb = 128;
            if (this.pictureType == 2) {
               this.motionFwH = this.motionFwHPrev = 0;
               this.motionFwV = this.motionFwVPrev = 0;
            }
         }

         while (increment > 1) {
            this.macroblockAddress++;
            this.mbRow = this.macroblockAddress / this.mbWidth;
            this.mbCol = this.macroblockAddress % this.mbWidth;
            this.copyMacroblock(this.motionFwH, this.motionFwV);
            increment--;
         }

         this.macroblockAddress++;
      }

      this.mbRow = this.macroblockAddress / this.mbWidth;
      this.mbCol = this.macroblockAddress % this.mbWidth;
      int type = this.huffman(this.pictureType == 1 ? Mpeg1Tables.MACROBLOCK_TYPE_INTRA : Mpeg1Tables.MACROBLOCK_TYPE_PREDICTIVE);
      this.macroblockIntra = (type & 1) != 0;
      this.macroblockMotFw = (type & 8) != 0;
      if ((type & 16) != 0) {
         this.quantizerScale = this.read(5);
      }

      if (this.macroblockIntra) {
         this.motionFwH = this.motionFwHPrev = 0;
         this.motionFwV = this.motionFwVPrev = 0;
      } else {
         this.dcPredictorY = 128;
         this.dcPredictorCr = 128;
         this.dcPredictorCb = 128;
         this.motionVectors();
         this.copyMacroblock(this.motionFwH, this.motionFwV);
      }

      int cbp = (type & 2) != 0 ? this.huffman(Mpeg1Tables.CODE_BLOCK_PATTERN) : (this.macroblockIntra ? 63 : 0);
      int block = 0;

      for (int mask = 32; block < 6; block++) {
         if ((cbp & mask) != 0) {
            this.block(block);
         }

         mask >>= 1;
      }
   }

   private void motionVectors() {
      if (this.macroblockMotFw) {
         this.motionFwHPrev = this.vector(this.motionFwHPrev);
         this.motionFwH = this.fullPelForward ? this.motionFwHPrev << 1 : this.motionFwHPrev;
         this.motionFwVPrev = this.vector(this.motionFwVPrev);
         this.motionFwV = this.fullPelForward ? this.motionFwVPrev << 1 : this.motionFwVPrev;
      } else if (this.pictureType == 2) {
         this.motionFwH = this.motionFwHPrev = 0;
         this.motionFwV = this.motionFwVPrev = 0;
      }
   }

   private int vector(int previous) {
      int code = this.huffman(Mpeg1Tables.MOTION);
      int d;
      if (code != 0 && this.forwardF != 1) {
         int r = this.read(this.forwardRSize);
         d = (Math.abs(code) - 1 << this.forwardRSize) + r + 1;
         if (code < 0) {
            d = -d;
         }
      } else {
         d = code;
      }

      int value = previous + d;
      if (value > (this.forwardF << 4) - 1) {
         value -= this.forwardF << 5;
      } else if (value < -this.forwardF << 4) {
         value += this.forwardF << 5;
      }

      return value;
   }

   private void copyMacroblock(int motionH, int motionV) {
      int width = this.codedWidth;
      int src = ((this.mbRow << 4) + (motionV >> 1)) * width + (this.mbCol << 4) + (motionH >> 1);
      int dest = (this.mbRow << 4) * width + (this.mbCol << 4);
      predict(this.forwardY, this.currentY, src, dest, width, 16, (motionH & 1) == 1, (motionV & 1) == 1);
      int ch = motionH / 2;
      int cv = motionV / 2;
      width = this.halfWidth;
      src = ((this.mbRow << 3) + (cv >> 1)) * width + (this.mbCol << 3) + (ch >> 1);
      dest = (this.mbRow << 3) * width + (this.mbCol << 3);
      predict(this.forwardCr, this.currentCr, src, dest, width, 8, (ch & 1) == 1, (cv & 1) == 1);
      predict(this.forwardCb, this.currentCb, src, dest, width, 8, (ch & 1) == 1, (cv & 1) == 1);
   }

   private static void predict(byte[] s, byte[] d, int src, int dest, int width, int size, boolean oddH, boolean oddV) {
      int row = 0;

      while (row < size) {
         if (oddH && oddV) {
            for (int x = 0; x < size; x++) {
               int a = src + x;
               d[dest + x] = (byte)((s[a] & 255) + (s[a + 1] & 255) + (s[a + width] & 255) + (s[a + width + 1] & 255) + 2 >> 2);
            }
         } else if (oddH) {
            for (int x = 0; x < size; x++) {
               int a = src + x;
               d[dest + x] = (byte)((s[a] & 255) + (s[a + 1] & 255) + 1 >> 1);
            }
         } else if (oddV) {
            for (int x = 0; x < size; x++) {
               int a = src + x;
               d[dest + x] = (byte)((s[a] & 255) + (s[a + width] & 255) + 1 >> 1);
            }
         } else {
            System.arraycopy(s, src, d, dest, size);
         }

         row++;
         src += width;
         dest += width;
      }
   }

   private void block(int block) {
      int n = 0;
      int[] data = this.blockData;
      int[] quantMatrix;
      if (this.macroblockIntra) {
         int predictor;
         int dctSize;
         if (block < 4) {
            predictor = this.dcPredictorY;
            dctSize = this.huffman(Mpeg1Tables.DCT_DC_SIZE_LUMINANCE);
         } else {
            predictor = block == 4 ? this.dcPredictorCr : this.dcPredictorCb;
            dctSize = this.huffman(Mpeg1Tables.DCT_DC_SIZE_CHROMINANCE);
         }

         if (dctSize > 0) {
            int differential = this.read(dctSize);
            if ((differential & 1 << dctSize - 1) != 0) {
               data[0] = predictor + differential;
            } else {
               data[0] = predictor + (-1 << dctSize | differential + 1);
            }
         } else {
            data[0] = predictor;
         }

         if (block < 4) {
            this.dcPredictorY = data[0];
         } else if (block == 4) {
            this.dcPredictorCr = data[0];
         } else {
            this.dcPredictorCb = data[0];
         }

         data[0] <<= 8;
         quantMatrix = this.intraQuant;
         n = 1;
      } else {
         quantMatrix = this.nonIntraQuant;
      }

      while (true) {
         int coeff = this.huffman(Mpeg1Tables.DCT_COEFF);
         if (coeff == 1 && n > 0 && this.read(1) == 0) {
            byte[] dest;
            int at;
            if (block < 4) {
               dest = this.currentY;
               coeff = this.codedWidth - 8;
               at = this.mbRow * this.codedWidth + this.mbCol << 4;
               if ((block & 1) != 0) {
                  at += 8;
               }

               if ((block & 2) != 0) {
                  at += this.codedWidth << 3;
               }
            } else {
               dest = block == 4 ? this.currentCb : this.currentCr;
               coeff = (this.codedWidth >> 1) - 8;
               at = (this.mbRow * this.codedWidth << 2) + (this.mbCol << 3);
            }

            if (n == 1) {
               int value = data[0] + 128 >> 8;
               data[0] = 0;

               for (int row = 0; row < 8; at += coeff + 8) {
                  for (int x = 0; x < 8; x++) {
                     dest[at + x] = clamp(this.macroblockIntra ? value : (dest[at + x] & 255) + value);
                  }

                  row++;
               }
            } else {
               idct(data);

               for (int i = 0; i < 64; at += coeff + 8) {
                  for (int x = 0; x < 8; x++) {
                     dest[at + x] = clamp(this.macroblockIntra ? data[i + x] : (dest[at + x] & 255) + data[i + x]);
                  }

                  i += 8;
               }

               Arrays.fill(data, 0);
            }

            return;
         }

         int run;
         int level;
         if (coeff == 65535) {
            run = this.read(6);
            level = this.read(8);
            if (level == 0) {
               level = this.read(8);
            } else if (level == 128) {
               level = this.read(8) - 256;
            } else if (level > 128) {
               level -= 256;
            }
         } else {
            run = coeff >> 8;
            level = coeff & 0xFF;
            if (this.read(1) == 1) {
               level = -level;
            }
         }

         n += run;
         int dezigZagged = Mpeg1Tables.ZIG_ZAG[n];
         n++;
         level <<= 1;
         if (!this.macroblockIntra) {
            level += level < 0 ? -1 : 1;
         }

         level = level * this.quantizerScale * quantMatrix[dezigZagged] >> 4;
         if ((level & 1) == 0) {
            level -= level > 0 ? 1 : -1;
         }

         if (level > 2047) {
            level = 2047;
         } else if (level < -2048) {
            level = -2048;
         }

         data[dezigZagged] = level * Mpeg1Tables.PREMULTIPLIER_MATRIX[dezigZagged];
      }
   }

   private static byte clamp(int value) {
      return (byte)(value < 0 ? 0 : (value > 255 ? 255 : value));
   }

   private static void idct(int[] block) {
      for (int i = 0; i < 8; i++) {
         int b1 = block[32 + i];
         int b3 = block[16 + i] + block[48 + i];
         int b4 = block[40 + i] - block[24 + i];
         int tmp1 = block[8 + i] + block[56 + i];
         int tmp2 = block[24 + i] + block[40 + i];
         int b6 = block[8 + i] - block[56 + i];
         int b7 = tmp1 + tmp2;
         int m0 = block[i];
         int x4 = (b6 * 473 - b4 * 196 + 128 >> 8) - b7;
         int x0 = x4 - ((tmp1 - tmp2) * 362 + 128 >> 8);
         int x1 = m0 - b1;
         int x2 = ((block[16 + i] - block[48 + i]) * 362 + 128 >> 8) - b3;
         int x3 = m0 + b1;
         int y3 = x1 + x2;
         int y4 = x3 + b3;
         int y5 = x1 - x2;
         int y6 = x3 - b3;
         int y7 = -x0 - (b4 * 473 + b6 * 196 + 128 >> 8);
         block[i] = b7 + y4;
         block[8 + i] = x4 + y3;
         block[16 + i] = y5 - x0;
         block[24 + i] = y6 - y7;
         block[32 + i] = y6 + y7;
         block[40 + i] = x0 + y5;
         block[48 + i] = y3 - x4;
         block[56 + i] = y4 - b7;
      }

      for (int i = 0; i < 64; i += 8) {
         int b1 = block[4 + i];
         int b3 = block[2 + i] + block[6 + i];
         int b4 = block[5 + i] - block[3 + i];
         int tmp1 = block[1 + i] + block[7 + i];
         int tmp2 = block[3 + i] + block[5 + i];
         int b6 = block[1 + i] - block[7 + i];
         int b7 = tmp1 + tmp2;
         int m0 = block[i];
         int x4 = (b6 * 473 - b4 * 196 + 128 >> 8) - b7;
         int x0 = x4 - ((tmp1 - tmp2) * 362 + 128 >> 8);
         int x1 = m0 - b1;
         int x2 = ((block[2 + i] - block[6 + i]) * 362 + 128 >> 8) - b3;
         int x3 = m0 + b1;
         int y3 = x1 + x2;
         int y4 = x3 + b3;
         int y5 = x1 - x2;
         int y6 = x3 - b3;
         int y7 = -x0 - (b4 * 473 + b6 * 196 + 128 >> 8);
         block[i] = b7 + y4 + 128 >> 8;
         block[1 + i] = x4 + y3 + 128 >> 8;
         block[2 + i] = y5 - x0 + 128 >> 8;
         block[3 + i] = y6 - y7 + 128 >> 8;
         block[4 + i] = y6 + y7 + 128 >> 8;
         block[5 + i] = x0 + y5 + 128 >> 8;
         block[6 + i] = y3 - x4 + 128 >> 8;
         block[7 + i] = y4 - b7 + 128 >> 8;
      }
   }

   private void colours(int[] out) {
      int w = this.width;

      for (int y = 0; y < this.height; y++) {
         int yi = y * this.codedWidth;
         int ci = (y >> 1) * this.halfWidth;
         int o = y * w;

         for (int x = 0; x < w; x++) {
            int lum = ((this.currentY[yi + x] & 255) - 16) * 298 + 128;
            int cb = (this.currentCb[ci + (x >> 1)] & 255) - 128;
            int cr = (this.currentCr[ci + (x >> 1)] & 255) - 128;
            int r = lum + 409 * cr >> 8;
            int g = lum - 100 * cb - 208 * cr >> 8;
            int b = lum + 516 * cb >> 8;
            out[o + x] = 0xFF000000 | (r < 0 ? 0 : (r > 255 ? 255 : r)) << 16 | (g < 0 ? 0 : (g > 255 ? 255 : g)) << 8 | (b < 0 ? 0 : (b > 255 ? 255 : b));
         }
      }
   }

   private int huffman(int[] table) {
      int state = 0;

      do {
         state = table[state + this.read(1)];
      } while (state >= 0 && table[state] != 0);

      return table[state + 2];
   }

   private int nextStartCode() {
      int length = this.bytes.length;

      for (int i = this.index + 7 >> 3; i + 3 < length; i++) {
         if (this.bytes[i] == 0 && this.bytes[i + 1] == 0 && this.bytes[i + 2] == 1) {
            this.index = i + 4 << 3;
            return this.bytes[i + 3] & 0xFF;
         }
      }

      this.index = length << 3;
      return -1;
   }

   private boolean nextBytesAreStartCode() {
      int i = this.index + 7 >> 3;
      return i + 2 >= this.bytes.length || this.bytes[i] == 0 && this.bytes[i + 1] == 0 && this.bytes[i + 2] == 1;
   }

   private int read(int count) {
      int value = 0;
      int offset = this.index;
      int length = this.bytes.length;

      while (count > 0) {
         int current = offset >> 3 < length ? this.bytes[offset >> 3] & 255 : 0;
         int remaining = 8 - (offset & 7);
         int take = remaining < count ? remaining : count;
         int shift = remaining - take;
         int mask = 255 >> 8 - take;
         value = value << take | current >> shift & mask;
         offset += take;
         count -= take;
      }

      this.index = offset;
      return value;
   }

   private void skip(int count) {
      this.index += count;
   }
}
