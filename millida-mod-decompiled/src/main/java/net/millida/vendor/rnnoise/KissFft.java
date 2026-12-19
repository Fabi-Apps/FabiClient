package net.millida.vendor.rnnoise;

final class KissFft {
   private static final int MAX_FACTORS = 8;
   final int nfft;
   private final float scale;
   private final int[] factors = new int[16];
   private final int[] fstride = new int[9];
   private final int stages;
   private final int[] bitrev;
   private final float[] twr;
   private final float[] twi;

   KissFft(int nfft) {
      this.nfft = nfft;
      this.scale = 1.0F / nfft;
      this.twr = new float[nfft];
      this.twi = new float[nfft];
      double pi = Math.PI;

      for (int i = 0; i < nfft; i++) {
         double phase = -2.0 * pi / nfft * i;
         this.twr[i] = (float)Math.cos(phase);
         this.twi[i] = (float)Math.sin(phase);
      }

      if (!factor(nfft, this.factors)) {
         throw new IllegalArgumentException("fft size " + nfft + " has a prime factor above 5");
      } else {
         this.bitrev = new int[nfft];
         this.computeBitrev(0, 0, 1, 1, 0);
         this.fstride[0] = 1;
         int count = 0;

         int m;
         do {
            int p = this.factors[2 * count];
            m = this.factors[2 * count + 1];
            this.fstride[count + 1] = this.fstride[count] * p;
            count++;
         } while (m != 1);

         this.stages = count;
      }
   }

   void forward(float[] inR, float[] inI, float[] outR, float[] outI) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: bipush 0
      // 01: istore 5
      // 03: iload 5
      // 05: aload 0
      // 06: getfield net/millida/vendor/rnnoise/KissFft.nfft I
      // 09: if_icmpge 37
      // 0c: aload 3
      // 0d: aload 0
      // 0e: getfield net/millida/vendor/rnnoise/KissFft.bitrev [I
      // 11: iload 5
      // 13: iaload
      // 14: aload 0
      // 15: getfield net/millida/vendor/rnnoise/KissFft.scale F
      // 18: aload 1
      // 19: iload 5
      // 1b: faload
      // 1c: fmul
      // 1d: fastore
      // 1e: aload 4
      // 20: aload 0
      // 21: getfield net/millida/vendor/rnnoise/KissFft.bitrev [I
      // 24: iload 5
      // 26: iaload
      // 27: aload 0
      // 28: getfield net/millida/vendor/rnnoise/KissFft.scale F
      // 2b: aload 2
      // 2c: iload 5
      // 2e: faload
      // 2f: fmul
      // 30: fastore
      // 31: iinc 5 1
      // 34: goto 03
      // 37: aload 0
      // 38: getfield net/millida/vendor/rnnoise/KissFft.factors [I
      // 3b: bipush 2
      // 3c: aload 0
      // 3d: getfield net/millida/vendor/rnnoise/KissFft.stages I
      // 40: imul
      // 41: bipush 1
      // 42: isub
      // 43: iaload
      // 44: istore 5
      // 46: aload 0
      // 47: getfield net/millida/vendor/rnnoise/KissFft.stages I
      // 4a: bipush 1
      // 4b: isub
      // 4c: istore 6
      // 4e: iload 6
      // 50: iflt f9
      // 53: iload 6
      // 55: ifeq 66
      // 58: aload 0
      // 59: getfield net/millida/vendor/rnnoise/KissFft.factors [I
      // 5c: bipush 2
      // 5d: iload 6
      // 5f: imul
      // 60: bipush 1
      // 61: isub
      // 62: iaload
      // 63: goto 67
      // 66: bipush 1
      // 67: istore 7
      // 69: aload 0
      // 6a: getfield net/millida/vendor/rnnoise/KissFft.factors [I
      // 6d: bipush 2
      // 6e: iload 6
      // 70: imul
      // 71: iaload
      // 72: tableswitch 100 2 4 26 72 44
      // 8c: aload 3
      // 8d: aload 4
      // 8f: iload 5
      // 91: aload 0
      // 92: getfield net/millida/vendor/rnnoise/KissFft.fstride [I
      // 95: iload 6
      // 97: iaload
      // 98: invokestatic net/millida/vendor/rnnoise/KissFft.bfly2 ([F[FII)V
      // 9b: goto ef
      // 9e: aload 0
      // 9f: aload 3
      // a0: aload 4
      // a2: aload 0
      // a3: getfield net/millida/vendor/rnnoise/KissFft.fstride [I
      // a6: iload 6
      // a8: iaload
      // a9: iload 5
      // ab: aload 0
      // ac: getfield net/millida/vendor/rnnoise/KissFft.fstride [I
      // af: iload 6
      // b1: iaload
      // b2: iload 7
      // b4: invokespecial net/millida/vendor/rnnoise/KissFft.bfly4 ([F[FIIII)V
      // b7: goto ef
      // ba: aload 0
      // bb: aload 3
      // bc: aload 4
      // be: aload 0
      // bf: getfield net/millida/vendor/rnnoise/KissFft.fstride [I
      // c2: iload 6
      // c4: iaload
      // c5: iload 5
      // c7: aload 0
      // c8: getfield net/millida/vendor/rnnoise/KissFft.fstride [I
      // cb: iload 6
      // cd: iaload
      // ce: iload 7
      // d0: invokespecial net/millida/vendor/rnnoise/KissFft.bfly3 ([F[FIIII)V
      // d3: goto ef
      // d6: aload 0
      // d7: aload 3
      // d8: aload 4
      // da: aload 0
      // db: getfield net/millida/vendor/rnnoise/KissFft.fstride [I
      // de: iload 6
      // e0: iaload
      // e1: iload 5
      // e3: aload 0
      // e4: getfield net/millida/vendor/rnnoise/KissFft.fstride [I
      // e7: iload 6
      // e9: iaload
      // ea: iload 7
      // ec: invokespecial net/millida/vendor/rnnoise/KissFft.bfly5 ([F[FIIII)V
      // ef: iload 7
      // f1: istore 5
      // f3: iinc 6 -1
      // f6: goto 4e
      // f9: return
   }

   private void computeBitrev(int fout, int f, int stride, int inStride, int factor) {
      int p = this.factors[factor];
      int m = this.factors[factor + 1];
      if (m == 1) {
         for (int j = 0; j < p; j++) {
            this.bitrev[f] = fout + j;
            f += stride * inStride;
         }
      } else {
         for (int j = 0; j < p; j++) {
            this.computeBitrev(fout, f, stride * p, inStride, factor + 2);
            f += stride * inStride;
            fout += m;
         }
      }
   }

   private static boolean factor(int n, int[] facbuf) {
      int p = 4;
      int stages = 0;
      int nbak = n;

      while (true) {
         while (n % p == 0) {
            n /= p;
            if (p > 5) {
               return false;
            }

            facbuf[2 * stages] = p;
            if (p == 2 && stages > 1) {
               facbuf[2 * stages] = 4;
               facbuf[2] = 2;
            }

            stages++;
            if (n <= 1) {
               n = nbak;

               for (int i = 0; i < stages / 2; i++) {
                  int tmp = facbuf[2 * i];
                  facbuf[2 * i] = facbuf[2 * (stages - i - 1)];
                  facbuf[2 * (stages - i - 1)] = tmp;
               }

               for (int i = 0; i < stages; i++) {
                  n /= facbuf[2 * i];
                  facbuf[2 * i + 1] = n;
               }

               return true;
            }
         }

         switch (p) {
            case 2:
               p = 3;
               break;
            case 4:
               p = 2;
               break;
            default:
               p += 2;
         }

         if (p > 32000 || (long)p * p > n) {
            p = n;
         }
      }
   }

   private static void bfly2(float[] r, float[] im, int m, int n) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: iload 2
      // 001: bipush 1
      // 002: if_icmpne 057
      // 005: bipush 0
      // 006: istore 4
      // 008: bipush 0
      // 009: istore 5
      // 00b: iload 5
      // 00d: iload 3
      // 00e: if_icmpge 056
      // 011: aload 0
      // 012: iload 4
      // 014: bipush 1
      // 015: iadd
      // 016: faload
      // 017: fstore 6
      // 019: aload 1
      // 01a: iload 4
      // 01c: bipush 1
      // 01d: iadd
      // 01e: faload
      // 01f: fstore 7
      // 021: aload 0
      // 022: iload 4
      // 024: bipush 1
      // 025: iadd
      // 026: aload 0
      // 027: iload 4
      // 029: faload
      // 02a: fload 6
      // 02c: fsub
      // 02d: fastore
      // 02e: aload 1
      // 02f: iload 4
      // 031: bipush 1
      // 032: iadd
      // 033: aload 1
      // 034: iload 4
      // 036: faload
      // 037: fload 7
      // 039: fsub
      // 03a: fastore
      // 03b: aload 0
      // 03c: iload 4
      // 03e: dup2
      // 03f: faload
      // 040: fload 6
      // 042: fadd
      // 043: fastore
      // 044: aload 1
      // 045: iload 4
      // 047: dup2
      // 048: faload
      // 049: fload 7
      // 04b: fadd
      // 04c: fastore
      // 04d: iinc 4 2
      // 050: iinc 5 1
      // 053: goto 00b
      // 056: return
      // 057: ldc 0.70710677
      // 059: fstore 4
      // 05b: bipush 0
      // 05c: istore 5
      // 05e: bipush 0
      // 05f: istore 6
      // 061: iload 6
      // 063: iload 3
      // 064: if_icmpge 1a0
      // 067: iload 5
      // 069: bipush 4
      // 06a: iadd
      // 06b: istore 7
      // 06d: aload 0
      // 06e: iload 7
      // 070: faload
      // 071: fstore 8
      // 073: aload 1
      // 074: iload 7
      // 076: faload
      // 077: fstore 9
      // 079: aload 0
      // 07a: iload 7
      // 07c: aload 0
      // 07d: iload 5
      // 07f: faload
      // 080: fload 8
      // 082: fsub
      // 083: fastore
      // 084: aload 1
      // 085: iload 7
      // 087: aload 1
      // 088: iload 5
      // 08a: faload
      // 08b: fload 9
      // 08d: fsub
      // 08e: fastore
      // 08f: aload 0
      // 090: iload 5
      // 092: dup2
      // 093: faload
      // 094: fload 8
      // 096: fadd
      // 097: fastore
      // 098: aload 1
      // 099: iload 5
      // 09b: dup2
      // 09c: faload
      // 09d: fload 9
      // 09f: fadd
      // 0a0: fastore
      // 0a1: aload 0
      // 0a2: iload 7
      // 0a4: bipush 1
      // 0a5: iadd
      // 0a6: faload
      // 0a7: aload 1
      // 0a8: iload 7
      // 0aa: bipush 1
      // 0ab: iadd
      // 0ac: faload
      // 0ad: fadd
      // 0ae: fload 4
      // 0b0: fmul
      // 0b1: fstore 8
      // 0b3: aload 1
      // 0b4: iload 7
      // 0b6: bipush 1
      // 0b7: iadd
      // 0b8: faload
      // 0b9: aload 0
      // 0ba: iload 7
      // 0bc: bipush 1
      // 0bd: iadd
      // 0be: faload
      // 0bf: fsub
      // 0c0: fload 4
      // 0c2: fmul
      // 0c3: fstore 9
      // 0c5: aload 0
      // 0c6: iload 7
      // 0c8: bipush 1
      // 0c9: iadd
      // 0ca: aload 0
      // 0cb: iload 5
      // 0cd: bipush 1
      // 0ce: iadd
      // 0cf: faload
      // 0d0: fload 8
      // 0d2: fsub
      // 0d3: fastore
      // 0d4: aload 1
      // 0d5: iload 7
      // 0d7: bipush 1
      // 0d8: iadd
      // 0d9: aload 1
      // 0da: iload 5
      // 0dc: bipush 1
      // 0dd: iadd
      // 0de: faload
      // 0df: fload 9
      // 0e1: fsub
      // 0e2: fastore
      // 0e3: aload 0
      // 0e4: iload 5
      // 0e6: bipush 1
      // 0e7: iadd
      // 0e8: dup2
      // 0e9: faload
      // 0ea: fload 8
      // 0ec: fadd
      // 0ed: fastore
      // 0ee: aload 1
      // 0ef: iload 5
      // 0f1: bipush 1
      // 0f2: iadd
      // 0f3: dup2
      // 0f4: faload
      // 0f5: fload 9
      // 0f7: fadd
      // 0f8: fastore
      // 0f9: aload 1
      // 0fa: iload 7
      // 0fc: bipush 2
      // 0fd: iadd
      // 0fe: faload
      // 0ff: fstore 8
      // 101: aload 0
      // 102: iload 7
      // 104: bipush 2
      // 105: iadd
      // 106: faload
      // 107: fneg
      // 108: fstore 9
      // 10a: aload 0
      // 10b: iload 7
      // 10d: bipush 2
      // 10e: iadd
      // 10f: aload 0
      // 110: iload 5
      // 112: bipush 2
      // 113: iadd
      // 114: faload
      // 115: fload 8
      // 117: fsub
      // 118: fastore
      // 119: aload 1
      // 11a: iload 7
      // 11c: bipush 2
      // 11d: iadd
      // 11e: aload 1
      // 11f: iload 5
      // 121: bipush 2
      // 122: iadd
      // 123: faload
      // 124: fload 9
      // 126: fsub
      // 127: fastore
      // 128: aload 0
      // 129: iload 5
      // 12b: bipush 2
      // 12c: iadd
      // 12d: dup2
      // 12e: faload
      // 12f: fload 8
      // 131: fadd
      // 132: fastore
      // 133: aload 1
      // 134: iload 5
      // 136: bipush 2
      // 137: iadd
      // 138: dup2
      // 139: faload
      // 13a: fload 9
      // 13c: fadd
      // 13d: fastore
      // 13e: aload 1
      // 13f: iload 7
      // 141: bipush 3
      // 142: iadd
      // 143: faload
      // 144: aload 0
      // 145: iload 7
      // 147: bipush 3
      // 148: iadd
      // 149: faload
      // 14a: fsub
      // 14b: fload 4
      // 14d: fmul
      // 14e: fstore 8
      // 150: aload 1
      // 151: iload 7
      // 153: bipush 3
      // 154: iadd
      // 155: faload
      // 156: aload 0
      // 157: iload 7
      // 159: bipush 3
      // 15a: iadd
      // 15b: faload
      // 15c: fadd
      // 15d: fneg
      // 15e: fload 4
      // 160: fmul
      // 161: fstore 9
      // 163: aload 0
      // 164: iload 7
      // 166: bipush 3
      // 167: iadd
      // 168: aload 0
      // 169: iload 5
      // 16b: bipush 3
      // 16c: iadd
      // 16d: faload
      // 16e: fload 8
      // 170: fsub
      // 171: fastore
      // 172: aload 1
      // 173: iload 7
      // 175: bipush 3
      // 176: iadd
      // 177: aload 1
      // 178: iload 5
      // 17a: bipush 3
      // 17b: iadd
      // 17c: faload
      // 17d: fload 9
      // 17f: fsub
      // 180: fastore
      // 181: aload 0
      // 182: iload 5
      // 184: bipush 3
      // 185: iadd
      // 186: dup2
      // 187: faload
      // 188: fload 8
      // 18a: fadd
      // 18b: fastore
      // 18c: aload 1
      // 18d: iload 5
      // 18f: bipush 3
      // 190: iadd
      // 191: dup2
      // 192: faload
      // 193: fload 9
      // 195: fadd
      // 196: fastore
      // 197: iinc 5 8
      // 19a: iinc 6 1
      // 19d: goto 061
      // 1a0: return
   }

   private void bfly4(float[] r, float[] im, int stride, int m, int n, int mm) {
      if (m == 1) {
         int f = 0;

         for (int i = 0; i < n; i++) {
            float s0r = r[f] - r[f + 2];
            float s0i = im[f] - im[f + 2];
            r[f] += r[f + 2];
            im[f] += im[f + 2];
            float s1r = r[f + 1] + r[f + 3];
            float s1i = im[f + 1] + im[f + 3];
            r[f + 2] = r[f] - s1r;
            im[f + 2] = im[f] - s1i;
            r[f] += s1r;
            im[f] += s1i;
            s1r = r[f + 1] - r[f + 3];
            s1i = im[f + 1] - im[f + 3];
            r[f + 1] = s0r + s1i;
            im[f + 1] = s0i - s1r;
            r[f + 3] = s0r - s1i;
            im[f + 3] = s0i + s1r;
            f += 4;
         }
      } else {
         int m2 = 2 * m;
         int m3 = 3 * m;

         for (int i = 0; i < n; i++) {
            int f = i * mm;
            int tw1 = 0;
            int tw2 = 0;
            int tw3 = 0;

            for (int j = 0; j < m; j++) {
               float s0r = r[f + m] * this.twr[tw1] - im[f + m] * this.twi[tw1];
               float s0i = r[f + m] * this.twi[tw1] + im[f + m] * this.twr[tw1];
               float s1r = r[f + m2] * this.twr[tw2] - im[f + m2] * this.twi[tw2];
               float s1i = r[f + m2] * this.twi[tw2] + im[f + m2] * this.twr[tw2];
               float s2r = r[f + m3] * this.twr[tw3] - im[f + m3] * this.twi[tw3];
               float s2i = r[f + m3] * this.twi[tw3] + im[f + m3] * this.twr[tw3];
               float s5r = r[f] - s1r;
               float s5i = im[f] - s1i;
               r[f] += s1r;
               im[f] += s1i;
               float s3r = s0r + s2r;
               float s3i = s0i + s2i;
               float s4r = s0r - s2r;
               float s4i = s0i - s2i;
               r[f + m2] = r[f] - s3r;
               im[f + m2] = im[f] - s3i;
               tw1 += stride;
               tw2 += stride * 2;
               tw3 += stride * 3;
               r[f] += s3r;
               im[f] += s3i;
               r[f + m] = s5r + s4i;
               im[f + m] = s5i - s4r;
               r[f + m3] = s5r - s4i;
               im[f + m3] = s5i + s4r;
               f++;
            }
         }
      }
   }

   private void bfly3(float[] r, float[] im, int stride, int m, int n, int mm) {
      int m2 = 2 * m;
      float epi3i = this.twi[stride * m];

      for (int i = 0; i < n; i++) {
         int f = i * mm;
         int tw1 = 0;
         int tw2 = 0;
         int k = m;

         do {
            float s1r = r[f + m] * this.twr[tw1] - im[f + m] * this.twi[tw1];
            float s1i = r[f + m] * this.twi[tw1] + im[f + m] * this.twr[tw1];
            float s2r = r[f + m2] * this.twr[tw2] - im[f + m2] * this.twi[tw2];
            float s2i = r[f + m2] * this.twi[tw2] + im[f + m2] * this.twr[tw2];
            float s3r = s1r + s2r;
            float s3i = s1i + s2i;
            float s0r = s1r - s2r;
            float s0i = s1i - s2i;
            tw1 += stride;
            tw2 += stride * 2;
            r[f + m] = r[f] - s3r * 0.5F;
            im[f + m] = im[f] - s3i * 0.5F;
            s0r *= epi3i;
            s0i *= epi3i;
            r[f] += s3r;
            im[f] += s3i;
            r[f + m2] = r[f + m] + s0i;
            im[f + m2] = im[f + m] - s0r;
            r[f + m] = r[f + m] - s0i;
            im[f + m] = im[f + m] + s0r;
            f++;
         } while (--k == 0);
      }
   }

   private void bfly5(float[] r, float[] im, int stride, int m, int n, int mm) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: aload 0
      // 001: getfield net/millida/vendor/rnnoise/KissFft.twr [F
      // 004: iload 3
      // 005: iload 4
      // 007: imul
      // 008: faload
      // 009: fstore 7
      // 00b: aload 0
      // 00c: getfield net/millida/vendor/rnnoise/KissFft.twi [F
      // 00f: iload 3
      // 010: iload 4
      // 012: imul
      // 013: faload
      // 014: fstore 8
      // 016: aload 0
      // 017: getfield net/millida/vendor/rnnoise/KissFft.twr [F
      // 01a: iload 3
      // 01b: bipush 2
      // 01c: imul
      // 01d: iload 4
      // 01f: imul
      // 020: faload
      // 021: fstore 9
      // 023: aload 0
      // 024: getfield net/millida/vendor/rnnoise/KissFft.twi [F
      // 027: iload 3
      // 028: bipush 2
      // 029: imul
      // 02a: iload 4
      // 02c: imul
      // 02d: faload
      // 02e: fstore 10
      // 030: bipush 0
      // 031: istore 11
      // 033: iload 11
      // 035: iload 5
      // 037: if_icmpge 29b
      // 03a: iload 11
      // 03c: iload 6
      // 03e: imul
      // 03f: istore 12
      // 041: iload 12
      // 043: iload 4
      // 045: iadd
      // 046: istore 13
      // 048: iload 12
      // 04a: bipush 2
      // 04b: iload 4
      // 04d: imul
      // 04e: iadd
      // 04f: istore 14
      // 051: iload 12
      // 053: bipush 3
      // 054: iload 4
      // 056: imul
      // 057: iadd
      // 058: istore 15
      // 05a: iload 12
      // 05c: bipush 4
      // 05d: iload 4
      // 05f: imul
      // 060: iadd
      // 061: istore 16
      // 063: bipush 0
      // 064: istore 17
      // 066: iload 17
      // 068: iload 4
      // 06a: if_icmpge 295
      // 06d: aload 1
      // 06e: iload 12
      // 070: faload
      // 071: fstore 18
      // 073: aload 2
      // 074: iload 12
      // 076: faload
      // 077: fstore 19
      // 079: iload 17
      // 07b: iload 3
      // 07c: imul
      // 07d: istore 20
      // 07f: bipush 2
      // 080: iload 17
      // 082: imul
      // 083: iload 3
      // 084: imul
      // 085: istore 21
      // 087: bipush 3
      // 088: iload 17
      // 08a: imul
      // 08b: iload 3
      // 08c: imul
      // 08d: istore 22
      // 08f: bipush 4
      // 090: iload 17
      // 092: imul
      // 093: iload 3
      // 094: imul
      // 095: istore 23
      // 097: aload 1
      // 098: iload 13
      // 09a: faload
      // 09b: aload 0
      // 09c: getfield net/millida/vendor/rnnoise/KissFft.twr [F
      // 09f: iload 20
      // 0a1: faload
      // 0a2: fmul
      // 0a3: aload 2
      // 0a4: iload 13
      // 0a6: faload
      // 0a7: aload 0
      // 0a8: getfield net/millida/vendor/rnnoise/KissFft.twi [F
      // 0ab: iload 20
      // 0ad: faload
      // 0ae: fmul
      // 0af: fsub
      // 0b0: fstore 24
      // 0b2: aload 1
      // 0b3: iload 13
      // 0b5: faload
      // 0b6: aload 0
      // 0b7: getfield net/millida/vendor/rnnoise/KissFft.twi [F
      // 0ba: iload 20
      // 0bc: faload
      // 0bd: fmul
      // 0be: aload 2
      // 0bf: iload 13
      // 0c1: faload
      // 0c2: aload 0
      // 0c3: getfield net/millida/vendor/rnnoise/KissFft.twr [F
      // 0c6: iload 20
      // 0c8: faload
      // 0c9: fmul
      // 0ca: fadd
      // 0cb: fstore 25
      // 0cd: aload 1
      // 0ce: iload 14
      // 0d0: faload
      // 0d1: aload 0
      // 0d2: getfield net/millida/vendor/rnnoise/KissFft.twr [F
      // 0d5: iload 21
      // 0d7: faload
      // 0d8: fmul
      // 0d9: aload 2
      // 0da: iload 14
      // 0dc: faload
      // 0dd: aload 0
      // 0de: getfield net/millida/vendor/rnnoise/KissFft.twi [F
      // 0e1: iload 21
      // 0e3: faload
      // 0e4: fmul
      // 0e5: fsub
      // 0e6: fstore 26
      // 0e8: aload 1
      // 0e9: iload 14
      // 0eb: faload
      // 0ec: aload 0
      // 0ed: getfield net/millida/vendor/rnnoise/KissFft.twi [F
      // 0f0: iload 21
      // 0f2: faload
      // 0f3: fmul
      // 0f4: aload 2
      // 0f5: iload 14
      // 0f7: faload
      // 0f8: aload 0
      // 0f9: getfield net/millida/vendor/rnnoise/KissFft.twr [F
      // 0fc: iload 21
      // 0fe: faload
      // 0ff: fmul
      // 100: fadd
      // 101: fstore 27
      // 103: aload 1
      // 104: iload 15
      // 106: faload
      // 107: aload 0
      // 108: getfield net/millida/vendor/rnnoise/KissFft.twr [F
      // 10b: iload 22
      // 10d: faload
      // 10e: fmul
      // 10f: aload 2
      // 110: iload 15
      // 112: faload
      // 113: aload 0
      // 114: getfield net/millida/vendor/rnnoise/KissFft.twi [F
      // 117: iload 22
      // 119: faload
      // 11a: fmul
      // 11b: fsub
      // 11c: fstore 28
      // 11e: aload 1
      // 11f: iload 15
      // 121: faload
      // 122: aload 0
      // 123: getfield net/millida/vendor/rnnoise/KissFft.twi [F
      // 126: iload 22
      // 128: faload
      // 129: fmul
      // 12a: aload 2
      // 12b: iload 15
      // 12d: faload
      // 12e: aload 0
      // 12f: getfield net/millida/vendor/rnnoise/KissFft.twr [F
      // 132: iload 22
      // 134: faload
      // 135: fmul
      // 136: fadd
      // 137: fstore 29
      // 139: aload 1
      // 13a: iload 16
      // 13c: faload
      // 13d: aload 0
      // 13e: getfield net/millida/vendor/rnnoise/KissFft.twr [F
      // 141: iload 23
      // 143: faload
      // 144: fmul
      // 145: aload 2
      // 146: iload 16
      // 148: faload
      // 149: aload 0
      // 14a: getfield net/millida/vendor/rnnoise/KissFft.twi [F
      // 14d: iload 23
      // 14f: faload
      // 150: fmul
      // 151: fsub
      // 152: fstore 30
      // 154: aload 1
      // 155: iload 16
      // 157: faload
      // 158: aload 0
      // 159: getfield net/millida/vendor/rnnoise/KissFft.twi [F
      // 15c: iload 23
      // 15e: faload
      // 15f: fmul
      // 160: aload 2
      // 161: iload 16
      // 163: faload
      // 164: aload 0
      // 165: getfield net/millida/vendor/rnnoise/KissFft.twr [F
      // 168: iload 23
      // 16a: faload
      // 16b: fmul
      // 16c: fadd
      // 16d: fstore 31
      // 16f: fload 24
      // 171: fload 30
      // 173: fadd
      // 174: fstore 32
      // 176: fload 25
      // 178: fload 31
      // 17a: fadd
      // 17b: fstore 33
      // 17d: fload 24
      // 17f: fload 30
      // 181: fsub
      // 182: fstore 34
      // 184: fload 25
      // 186: fload 31
      // 188: fsub
      // 189: fstore 35
      // 18b: fload 26
      // 18d: fload 28
      // 18f: fadd
      // 190: fstore 36
      // 192: fload 27
      // 194: fload 29
      // 196: fadd
      // 197: fstore 37
      // 199: fload 26
      // 19b: fload 28
      // 19d: fsub
      // 19e: fstore 38
      // 1a0: fload 27
      // 1a2: fload 29
      // 1a4: fsub
      // 1a5: fstore 39
      // 1a7: aload 1
      // 1a8: iload 12
      // 1aa: aload 1
      // 1ab: iload 12
      // 1ad: faload
      // 1ae: fload 32
      // 1b0: fload 36
      // 1b2: fadd
      // 1b3: fadd
      // 1b4: fastore
      // 1b5: aload 2
      // 1b6: iload 12
      // 1b8: aload 2
      // 1b9: iload 12
      // 1bb: faload
      // 1bc: fload 33
      // 1be: fload 37
      // 1c0: fadd
      // 1c1: fadd
      // 1c2: fastore
      // 1c3: fload 18
      // 1c5: fload 32
      // 1c7: fload 7
      // 1c9: fmul
      // 1ca: fload 36
      // 1cc: fload 9
      // 1ce: fmul
      // 1cf: fadd
      // 1d0: fadd
      // 1d1: fstore 40
      // 1d3: fload 19
      // 1d5: fload 33
      // 1d7: fload 7
      // 1d9: fmul
      // 1da: fload 37
      // 1dc: fload 9
      // 1de: fmul
      // 1df: fadd
      // 1e0: fadd
      // 1e1: fstore 41
      // 1e3: fload 35
      // 1e5: fload 8
      // 1e7: fmul
      // 1e8: fload 39
      // 1ea: fload 10
      // 1ec: fmul
      // 1ed: fadd
      // 1ee: fstore 42
      // 1f0: fload 34
      // 1f2: fload 8
      // 1f4: fmul
      // 1f5: fload 38
      // 1f7: fload 10
      // 1f9: fmul
      // 1fa: fadd
      // 1fb: fneg
      // 1fc: fstore 43
      // 1fe: aload 1
      // 1ff: iload 13
      // 201: fload 40
      // 203: fload 42
      // 205: fsub
      // 206: fastore
      // 207: aload 2
      // 208: iload 13
      // 20a: fload 41
      // 20c: fload 43
      // 20e: fsub
      // 20f: fastore
      // 210: aload 1
      // 211: iload 16
      // 213: fload 40
      // 215: fload 42
      // 217: fadd
      // 218: fastore
      // 219: aload 2
      // 21a: iload 16
      // 21c: fload 41
      // 21e: fload 43
      // 220: fadd
      // 221: fastore
      // 222: fload 18
      // 224: fload 32
      // 226: fload 9
      // 228: fmul
      // 229: fload 36
      // 22b: fload 7
      // 22d: fmul
      // 22e: fadd
      // 22f: fadd
      // 230: fstore 44
      // 232: fload 19
      // 234: fload 33
      // 236: fload 9
      // 238: fmul
      // 239: fload 37
      // 23b: fload 7
      // 23d: fmul
      // 23e: fadd
      // 23f: fadd
      // 240: fstore 45
      // 242: fload 39
      // 244: fload 8
      // 246: fmul
      // 247: fload 35
      // 249: fload 10
      // 24b: fmul
      // 24c: fsub
      // 24d: fstore 46
      // 24f: fload 34
      // 251: fload 10
      // 253: fmul
      // 254: fload 38
      // 256: fload 8
      // 258: fmul
      // 259: fsub
      // 25a: fstore 47
      // 25c: aload 1
      // 25d: iload 14
      // 25f: fload 44
      // 261: fload 46
      // 263: fadd
      // 264: fastore
      // 265: aload 2
      // 266: iload 14
      // 268: fload 45
      // 26a: fload 47
      // 26c: fadd
      // 26d: fastore
      // 26e: aload 1
      // 26f: iload 15
      // 271: fload 44
      // 273: fload 46
      // 275: fsub
      // 276: fastore
      // 277: aload 2
      // 278: iload 15
      // 27a: fload 45
      // 27c: fload 47
      // 27e: fsub
      // 27f: fastore
      // 280: iinc 12 1
      // 283: iinc 13 1
      // 286: iinc 14 1
      // 289: iinc 15 1
      // 28c: iinc 16 1
      // 28f: iinc 17 1
      // 292: goto 066
      // 295: iinc 11 1
      // 298: goto 033
      // 29b: return
   }
}
