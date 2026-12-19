package net.millida.vendor.rnnoise;

final class Pitch {
   private static final int[] SECOND_CHECK = new int[]{0, 0, 3, 2, 3, 2, 5, 2, 3, 2, 3, 2, 5, 2, 3, 2};
   private final float[] xLp4;
   private final float[] yLp4;
   private final float[] xcorr;
   private final float[] yyLookup;
   private final float[] ac = new float[5];
   private final float[] lpc = new float[4];
   private final float[] lpc2 = new float[5];
   private final int[] bestPitch = new int[2];
   private final float[] dual = new float[2];

   Pitch(int frameSize, int maxPeriod, int maxPitch) {
      this.xLp4 = new float[frameSize >> 2];
      this.yLp4 = new float[frameSize + maxPitch >> 2];
      this.xcorr = new float[maxPitch >> 1];
      this.yyLookup = new float[maxPeriod / 2 + 1];
   }

   void downsample(float[] x, float[] xLp, int len) {
      int half = len >> 1;

      for (int i = 1; i < half; i++) {
         xLp[i] = 0.5F * (0.5F * (x[2 * i - 1] + x[2 * i + 1]) + x[2 * i]);
      }

      xLp[0] = 0.5F * (0.5F * x[1] + x[0]);
      autocorr(xLp, this.ac, 4, half);
      this.ac[0] = this.ac[0] * 1.0001F;

      for (int i = 1; i <= 4; i++) {
         this.ac[i] = this.ac[i] - this.ac[i] * (0.008F * i) * (0.008F * i);
      }

      lpc(this.lpc, this.ac, 4);
      float tmp = 1.0F;

      for (int i = 0; i < 4; i++) {
         tmp = 0.9F * tmp;
         this.lpc[i] = this.lpc[i] * tmp;
      }

      float c1 = 0.8F;
      this.lpc2[0] = this.lpc[0] + 0.8F;
      this.lpc2[1] = this.lpc[1] + c1 * this.lpc[0];
      this.lpc2[2] = this.lpc[2] + c1 * this.lpc[1];
      this.lpc2[3] = this.lpc[3] + c1 * this.lpc[2];
      this.lpc2[4] = c1 * this.lpc[3];
      fir5(xLp, this.lpc2, half);
   }

   private static void fir5(float[] x, float[] num, int n) {
      float num0 = num[0];
      float num1 = num[1];
      float num2 = num[2];
      float num3 = num[3];
      float num4 = num[4];
      float mem0 = 0.0F;
      float mem1 = 0.0F;
      float mem2 = 0.0F;
      float mem3 = 0.0F;
      float mem4 = 0.0F;

      for (int i = 0; i < n; i++) {
         float sum = x[i];
         sum += num0 * mem0;
         sum += num1 * mem1;
         sum += num2 * mem2;
         sum += num3 * mem3;
         sum += num4 * mem4;
         mem4 = mem3;
         mem3 = mem2;
         mem2 = mem1;
         mem1 = mem0;
         mem0 = x[i];
         x[i] = sum;
      }
   }

   private static void autocorr(float[] x, float[] ac, int lag, int n) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: iload 3
      // 01: iload 2
      // 02: isub
      // 03: istore 4
      // 05: bipush 0
      // 06: istore 5
      // 08: iload 5
      // 0a: iload 2
      // 0b: if_icmpgt 22
      // 0e: aload 1
      // 0f: iload 5
      // 11: aload 0
      // 12: bipush 0
      // 13: aload 0
      // 14: iload 5
      // 16: iload 4
      // 18: invokestatic net/millida/vendor/rnnoise/Pitch.innerProduct ([FI[FII)F
      // 1b: fastore
      // 1c: iinc 5 1
      // 1f: goto 08
      // 22: bipush 0
      // 23: istore 5
      // 25: iload 5
      // 27: iload 2
      // 28: if_icmpgt 61
      // 2b: fconst_0
      // 2c: fstore 6
      // 2e: iload 5
      // 30: iload 4
      // 32: iadd
      // 33: istore 7
      // 35: iload 7
      // 37: iload 3
      // 38: if_icmpge 52
      // 3b: fload 6
      // 3d: aload 0
      // 3e: iload 7
      // 40: faload
      // 41: aload 0
      // 42: iload 7
      // 44: iload 5
      // 46: isub
      // 47: faload
      // 48: fmul
      // 49: fadd
      // 4a: fstore 6
      // 4c: iinc 7 1
      // 4f: goto 35
      // 52: aload 1
      // 53: iload 5
      // 55: dup2
      // 56: faload
      // 57: fload 6
      // 59: fadd
      // 5a: fastore
      // 5b: iinc 5 1
      // 5e: goto 25
      // 61: return
   }

   private static void lpc(float[] lpc, float[] ac, int p) {
      float error = ac[0];

      for (int i = 0; i < p; i++) {
         lpc[i] = 0.0F;
      }

      if (ac[0] != 0.0F) {
         for (int i = 0; i < p; i++) {
            float rr = 0.0F;

            for (int j = 0; j < i; j++) {
               rr += lpc[j] * ac[i - j];
            }

            rr += ac[i + 1];
            float r = -rr / error;
            lpc[i] = r;

            for (int j = 0; j < i + 1 >> 1; j++) {
               float tmp1 = lpc[j];
               float tmp2 = lpc[i - 1 - j];
               lpc[j] = tmp1 + r * tmp2;
               lpc[i - 1 - j] = tmp2 + r * tmp1;
            }

            error -= r * r * error;
            if (error < 0.001F * ac[0]) {
               break;
            }
         }
      }
   }

   static float innerProduct(float[] x, int xo, float[] y, int yo, int n) {
      float xy = 0.0F;

      for (int i = 0; i < n; i++) {
         xy += x[xo + i] * y[yo + i];
      }

      return xy;
   }

   private void dualInnerProduct(float[] x, int xo, int y1, int y2, int n) {
      float xy1 = 0.0F;
      float xy2 = 0.0F;

      for (int i = 0; i < n; i++) {
         xy1 += x[xo + i] * x[y1 + i];
         xy2 += x[xo + i] * x[y2 + i];
      }

      this.dual[0] = xy1;
      this.dual[1] = xy2;
   }

   private void findBestPitch(float[] xcorr, float[] y, int yo, int len, int maxPitch) {
      float syy = 1.0F;
      float bestNum0 = -1.0F;
      float bestNum1 = -1.0F;
      float bestDen0 = 0.0F;
      float bestDen1 = 0.0F;
      this.bestPitch[0] = 0;
      this.bestPitch[1] = 1;

      for (int j = 0; j < len; j++) {
         syy += y[yo + j] * y[yo + j];
      }

      for (int i = 0; i < maxPitch; i++) {
         if (xcorr[i] > 0.0F) {
            float xcorr16 = xcorr[i];
            xcorr16 *= 1.0E-12F;
            float num = xcorr16 * xcorr16;
            if (num * bestDen1 > bestNum1 * syy) {
               if (num * bestDen0 > bestNum0 * syy) {
                  bestNum1 = bestNum0;
                  bestDen1 = bestDen0;
                  this.bestPitch[1] = this.bestPitch[0];
                  bestNum0 = num;
                  bestDen0 = syy;
                  this.bestPitch[0] = i;
               } else {
                  bestNum1 = num;
                  bestDen1 = syy;
                  this.bestPitch[1] = i;
               }
            }
         }

         syy += y[yo + i + len] * y[yo + i + len] - y[yo + i] * y[yo + i];
         syy = 1.0F > syy ? 1.0F : syy;
      }
   }

   int search(float[] buf, int xo, int yo, int len, int maxPitch) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: iload 4
      // 002: iload 5
      // 004: iadd
      // 005: istore 6
      // 007: bipush 0
      // 008: istore 7
      // 00a: iload 7
      // 00c: iload 4
      // 00e: bipush 2
      // 00f: ishr
      // 010: if_icmpge 028
      // 013: aload 0
      // 014: getfield net/millida/vendor/rnnoise/Pitch.xLp4 [F
      // 017: iload 7
      // 019: aload 1
      // 01a: iload 2
      // 01b: bipush 2
      // 01c: iload 7
      // 01e: imul
      // 01f: iadd
      // 020: faload
      // 021: fastore
      // 022: iinc 7 1
      // 025: goto 00a
      // 028: bipush 0
      // 029: istore 7
      // 02b: iload 7
      // 02d: iload 6
      // 02f: bipush 2
      // 030: ishr
      // 031: if_icmpge 049
      // 034: aload 0
      // 035: getfield net/millida/vendor/rnnoise/Pitch.yLp4 [F
      // 038: iload 7
      // 03a: aload 1
      // 03b: iload 3
      // 03c: bipush 2
      // 03d: iload 7
      // 03f: imul
      // 040: iadd
      // 041: faload
      // 042: fastore
      // 043: iinc 7 1
      // 046: goto 02b
      // 049: bipush 0
      // 04a: istore 7
      // 04c: iload 7
      // 04e: iload 5
      // 050: bipush 2
      // 051: ishr
      // 052: if_icmpge 074
      // 055: aload 0
      // 056: getfield net/millida/vendor/rnnoise/Pitch.xcorr [F
      // 059: iload 7
      // 05b: aload 0
      // 05c: getfield net/millida/vendor/rnnoise/Pitch.xLp4 [F
      // 05f: bipush 0
      // 060: aload 0
      // 061: getfield net/millida/vendor/rnnoise/Pitch.yLp4 [F
      // 064: iload 7
      // 066: iload 4
      // 068: bipush 2
      // 069: ishr
      // 06a: invokestatic net/millida/vendor/rnnoise/Pitch.innerProduct ([FI[FII)F
      // 06d: fastore
      // 06e: iinc 7 1
      // 071: goto 04c
      // 074: aload 0
      // 075: aload 0
      // 076: getfield net/millida/vendor/rnnoise/Pitch.xcorr [F
      // 079: aload 0
      // 07a: getfield net/millida/vendor/rnnoise/Pitch.yLp4 [F
      // 07d: bipush 0
      // 07e: iload 4
      // 080: bipush 2
      // 081: ishr
      // 082: iload 5
      // 084: bipush 2
      // 085: ishr
      // 086: invokespecial net/millida/vendor/rnnoise/Pitch.findBestPitch ([F[FIII)V
      // 089: aload 0
      // 08a: getfield net/millida/vendor/rnnoise/Pitch.bestPitch [I
      // 08d: bipush 0
      // 08e: iaload
      // 08f: istore 7
      // 091: aload 0
      // 092: getfield net/millida/vendor/rnnoise/Pitch.bestPitch [I
      // 095: bipush 1
      // 096: iaload
      // 097: istore 8
      // 099: bipush 0
      // 09a: istore 9
      // 09c: iload 9
      // 09e: iload 5
      // 0a0: bipush 1
      // 0a1: ishr
      // 0a2: if_icmpge 0f8
      // 0a5: aload 0
      // 0a6: getfield net/millida/vendor/rnnoise/Pitch.xcorr [F
      // 0a9: iload 9
      // 0ab: fconst_0
      // 0ac: fastore
      // 0ad: iload 9
      // 0af: bipush 2
      // 0b0: iload 7
      // 0b2: imul
      // 0b3: isub
      // 0b4: invokestatic java/lang/Math.abs (I)I
      // 0b7: bipush 2
      // 0b8: if_icmple 0cc
      // 0bb: iload 9
      // 0bd: bipush 2
      // 0be: iload 8
      // 0c0: imul
      // 0c1: isub
      // 0c2: invokestatic java/lang/Math.abs (I)I
      // 0c5: bipush 2
      // 0c6: if_icmple 0cc
      // 0c9: goto 0f2
      // 0cc: aload 1
      // 0cd: iload 2
      // 0ce: aload 1
      // 0cf: iload 3
      // 0d0: iload 9
      // 0d2: iadd
      // 0d3: iload 4
      // 0d5: bipush 1
      // 0d6: ishr
      // 0d7: invokestatic net/millida/vendor/rnnoise/Pitch.innerProduct ([FI[FII)F
      // 0da: fstore 10
      // 0dc: aload 0
      // 0dd: getfield net/millida/vendor/rnnoise/Pitch.xcorr [F
      // 0e0: iload 9
      // 0e2: ldc -1.0
      // 0e4: fload 10
      // 0e6: fcmpl
      // 0e7: ifle 0ef
      // 0ea: ldc -1.0
      // 0ec: goto 0f1
      // 0ef: fload 10
      // 0f1: fastore
      // 0f2: iinc 9 1
      // 0f5: goto 09c
      // 0f8: aload 0
      // 0f9: aload 0
      // 0fa: getfield net/millida/vendor/rnnoise/Pitch.xcorr [F
      // 0fd: aload 1
      // 0fe: iload 3
      // 0ff: iload 4
      // 101: bipush 1
      // 102: ishr
      // 103: iload 5
      // 105: bipush 1
      // 106: ishr
      // 107: invokespecial net/millida/vendor/rnnoise/Pitch.findBestPitch ([F[FIII)V
      // 10a: aload 0
      // 10b: getfield net/millida/vendor/rnnoise/Pitch.bestPitch [I
      // 10e: bipush 0
      // 10f: iaload
      // 110: ifle 181
      // 113: aload 0
      // 114: getfield net/millida/vendor/rnnoise/Pitch.bestPitch [I
      // 117: bipush 0
      // 118: iaload
      // 119: iload 5
      // 11b: bipush 1
      // 11c: ishr
      // 11d: bipush 1
      // 11e: isub
      // 11f: if_icmpge 181
      // 122: aload 0
      // 123: getfield net/millida/vendor/rnnoise/Pitch.xcorr [F
      // 126: aload 0
      // 127: getfield net/millida/vendor/rnnoise/Pitch.bestPitch [I
      // 12a: bipush 0
      // 12b: iaload
      // 12c: bipush 1
      // 12d: isub
      // 12e: faload
      // 12f: fstore 10
      // 131: aload 0
      // 132: getfield net/millida/vendor/rnnoise/Pitch.xcorr [F
      // 135: aload 0
      // 136: getfield net/millida/vendor/rnnoise/Pitch.bestPitch [I
      // 139: bipush 0
      // 13a: iaload
      // 13b: faload
      // 13c: fstore 11
      // 13e: aload 0
      // 13f: getfield net/millida/vendor/rnnoise/Pitch.xcorr [F
      // 142: aload 0
      // 143: getfield net/millida/vendor/rnnoise/Pitch.bestPitch [I
      // 146: bipush 0
      // 147: iaload
      // 148: bipush 1
      // 149: iadd
      // 14a: faload
      // 14b: fstore 12
      // 14d: fload 12
      // 14f: fload 10
      // 151: fsub
      // 152: ldc 0.7
      // 154: fload 11
      // 156: fload 10
      // 158: fsub
      // 159: fmul
      // 15a: fcmpl
      // 15b: ifle 164
      // 15e: bipush 1
      // 15f: istore 9
      // 161: goto 17e
      // 164: fload 10
      // 166: fload 12
      // 168: fsub
      // 169: ldc 0.7
      // 16b: fload 11
      // 16d: fload 12
      // 16f: fsub
      // 170: fmul
      // 171: fcmpl
      // 172: ifle 17b
      // 175: bipush -1
      // 176: istore 9
      // 178: goto 17e
      // 17b: bipush 0
      // 17c: istore 9
      // 17e: goto 184
      // 181: bipush 0
      // 182: istore 9
      // 184: bipush 2
      // 185: aload 0
      // 186: getfield net/millida/vendor/rnnoise/Pitch.bestPitch [I
      // 189: bipush 0
      // 18a: iaload
      // 18b: imul
      // 18c: iload 9
      // 18e: isub
      // 18f: ireturn
   }

   private static float pitchGain(float xy, float xx, float yy) {
      return (float)(xy / Math.sqrt(1.0F + xx * yy));
   }

   float removeDoubling(float[] x, int maxPeriod, int minPeriod, int n, int[] period, int prevPeriod, float prevGain) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: iload 3
      // 001: istore 8
      // 003: iload 2
      // 004: bipush 2
      // 005: idiv
      // 006: istore 2
      // 007: iload 3
      // 008: bipush 2
      // 009: idiv
      // 00a: istore 3
      // 00b: aload 5
      // 00d: bipush 0
      // 00e: iaload
      // 00f: bipush 2
      // 010: idiv
      // 011: istore 9
      // 013: iload 6
      // 015: bipush 2
      // 016: idiv
      // 017: istore 6
      // 019: iload 4
      // 01b: bipush 2
      // 01c: idiv
      // 01d: istore 4
      // 01f: iload 2
      // 020: istore 10
      // 022: iload 9
      // 024: iload 2
      // 025: if_icmplt 02d
      // 028: iload 2
      // 029: bipush 1
      // 02a: isub
      // 02b: istore 9
      // 02d: iload 9
      // 02f: istore 11
      // 031: aload 0
      // 032: aload 1
      // 033: iload 10
      // 035: iload 10
      // 037: iload 10
      // 039: iload 9
      // 03b: isub
      // 03c: iload 4
      // 03e: invokespecial net/millida/vendor/rnnoise/Pitch.dualInnerProduct ([FIIII)V
      // 041: aload 0
      // 042: getfield net/millida/vendor/rnnoise/Pitch.dual [F
      // 045: bipush 0
      // 046: faload
      // 047: fstore 12
      // 049: aload 0
      // 04a: getfield net/millida/vendor/rnnoise/Pitch.dual [F
      // 04d: bipush 1
      // 04e: faload
      // 04f: fstore 13
      // 051: aload 0
      // 052: getfield net/millida/vendor/rnnoise/Pitch.yyLookup [F
      // 055: bipush 0
      // 056: fload 12
      // 058: fastore
      // 059: fload 12
      // 05b: fstore 14
      // 05d: bipush 1
      // 05e: istore 15
      // 060: iload 15
      // 062: iload 2
      // 063: if_icmpgt 0aa
      // 066: fload 14
      // 068: aload 1
      // 069: iload 10
      // 06b: iload 15
      // 06d: isub
      // 06e: faload
      // 06f: aload 1
      // 070: iload 10
      // 072: iload 15
      // 074: isub
      // 075: faload
      // 076: fmul
      // 077: fadd
      // 078: aload 1
      // 079: iload 10
      // 07b: iload 4
      // 07d: iadd
      // 07e: iload 15
      // 080: isub
      // 081: faload
      // 082: aload 1
      // 083: iload 10
      // 085: iload 4
      // 087: iadd
      // 088: iload 15
      // 08a: isub
      // 08b: faload
      // 08c: fmul
      // 08d: fsub
      // 08e: fstore 14
      // 090: aload 0
      // 091: getfield net/millida/vendor/rnnoise/Pitch.yyLookup [F
      // 094: iload 15
      // 096: fconst_0
      // 097: fload 14
      // 099: fcmpl
      // 09a: ifle 0a1
      // 09d: fconst_0
      // 09e: goto 0a3
      // 0a1: fload 14
      // 0a3: fastore
      // 0a4: iinc 15 1
      // 0a7: goto 060
      // 0aa: aload 0
      // 0ab: getfield net/millida/vendor/rnnoise/Pitch.yyLookup [F
      // 0ae: iload 9
      // 0b0: faload
      // 0b1: fstore 14
      // 0b3: fload 13
      // 0b5: fstore 15
      // 0b7: fload 14
      // 0b9: fstore 16
      // 0bb: fload 13
      // 0bd: fload 12
      // 0bf: fload 14
      // 0c1: invokestatic net/millida/vendor/rnnoise/Pitch.pitchGain (FFF)F
      // 0c4: fstore 17
      // 0c6: fload 17
      // 0c8: fstore 18
      // 0ca: bipush 2
      // 0cb: istore 19
      // 0cd: iload 19
      // 0cf: bipush 15
      // 0d1: if_icmpgt 1f8
      // 0d4: bipush 2
      // 0d5: iload 9
      // 0d7: imul
      // 0d8: iload 19
      // 0da: iadd
      // 0db: bipush 2
      // 0dc: iload 19
      // 0de: imul
      // 0df: idiv
      // 0e0: istore 20
      // 0e2: iload 20
      // 0e4: iload 3
      // 0e5: if_icmpge 0eb
      // 0e8: goto 1f8
      // 0eb: iload 19
      // 0ed: bipush 2
      // 0ee: if_icmpne 109
      // 0f1: iload 20
      // 0f3: iload 9
      // 0f5: iadd
      // 0f6: iload 2
      // 0f7: if_icmple 0ff
      // 0fa: iload 9
      // 0fc: goto 104
      // 0ff: iload 9
      // 101: iload 20
      // 103: iadd
      // 104: istore 21
      // 106: goto 11e
      // 109: bipush 2
      // 10a: getstatic net/millida/vendor/rnnoise/Pitch.SECOND_CHECK [I
      // 10d: iload 19
      // 10f: iaload
      // 110: imul
      // 111: iload 9
      // 113: imul
      // 114: iload 19
      // 116: iadd
      // 117: bipush 2
      // 118: iload 19
      // 11a: imul
      // 11b: idiv
      // 11c: istore 21
      // 11e: aload 0
      // 11f: aload 1
      // 120: iload 10
      // 122: iload 10
      // 124: iload 20
      // 126: isub
      // 127: iload 10
      // 129: iload 21
      // 12b: isub
      // 12c: iload 4
      // 12e: invokespecial net/millida/vendor/rnnoise/Pitch.dualInnerProduct ([FIIII)V
      // 131: ldc 0.5
      // 133: aload 0
      // 134: getfield net/millida/vendor/rnnoise/Pitch.dual [F
      // 137: bipush 0
      // 138: faload
      // 139: aload 0
      // 13a: getfield net/millida/vendor/rnnoise/Pitch.dual [F
      // 13d: bipush 1
      // 13e: faload
      // 13f: fadd
      // 140: fmul
      // 141: fstore 13
      // 143: ldc 0.5
      // 145: aload 0
      // 146: getfield net/millida/vendor/rnnoise/Pitch.yyLookup [F
      // 149: iload 20
      // 14b: faload
      // 14c: aload 0
      // 14d: getfield net/millida/vendor/rnnoise/Pitch.yyLookup [F
      // 150: iload 21
      // 152: faload
      // 153: fadd
      // 154: fmul
      // 155: fstore 14
      // 157: fload 13
      // 159: fload 12
      // 15b: fload 14
      // 15d: invokestatic net/millida/vendor/rnnoise/Pitch.pitchGain (FFF)F
      // 160: fstore 22
      // 162: iload 20
      // 164: iload 6
      // 166: isub
      // 167: invokestatic java/lang/Math.abs (I)I
      // 16a: bipush 1
      // 16b: if_icmpgt 175
      // 16e: fload 7
      // 170: fstore 23
      // 172: goto 19a
      // 175: iload 20
      // 177: iload 6
      // 179: isub
      // 17a: invokestatic java/lang/Math.abs (I)I
      // 17d: bipush 2
      // 17e: if_icmpgt 197
      // 181: bipush 5
      // 182: iload 19
      // 184: imul
      // 185: iload 19
      // 187: imul
      // 188: iload 9
      // 18a: if_icmpge 197
      // 18d: ldc 0.5
      // 18f: fload 7
      // 191: fmul
      // 192: fstore 23
      // 194: goto 19a
      // 197: fconst_0
      // 198: fstore 23
      // 19a: ldc 0.3
      // 19c: ldc 0.7
      // 19e: fload 17
      // 1a0: fmul
      // 1a1: fload 23
      // 1a3: fsub
      // 1a4: invokestatic net/millida/vendor/rnnoise/Pitch.max (FF)F
      // 1a7: fstore 24
      // 1a9: iload 20
      // 1ab: bipush 3
      // 1ac: iload 3
      // 1ad: imul
      // 1ae: if_icmpge 1c3
      // 1b1: ldc 0.4
      // 1b3: ldc 0.85
      // 1b5: fload 17
      // 1b7: fmul
      // 1b8: fload 23
      // 1ba: fsub
      // 1bb: invokestatic net/millida/vendor/rnnoise/Pitch.max (FF)F
      // 1be: fstore 24
      // 1c0: goto 1da
      // 1c3: iload 20
      // 1c5: bipush 2
      // 1c6: iload 3
      // 1c7: imul
      // 1c8: if_icmpge 1da
      // 1cb: ldc 0.5
      // 1cd: ldc 0.9
      // 1cf: fload 17
      // 1d1: fmul
      // 1d2: fload 23
      // 1d4: fsub
      // 1d5: invokestatic net/millida/vendor/rnnoise/Pitch.max (FF)F
      // 1d8: fstore 24
      // 1da: fload 22
      // 1dc: fload 24
      // 1de: fcmpl
      // 1df: ifle 1f2
      // 1e2: fload 13
      // 1e4: fstore 15
      // 1e6: fload 14
      // 1e8: fstore 16
      // 1ea: iload 20
      // 1ec: istore 11
      // 1ee: fload 22
      // 1f0: fstore 18
      // 1f2: iinc 19 1
      // 1f5: goto 0cd
      // 1f8: fconst_0
      // 1f9: fload 15
      // 1fb: fcmpl
      // 1fc: ifle 203
      // 1ff: fconst_0
      // 200: goto 205
      // 203: fload 15
      // 205: fstore 15
      // 207: fload 16
      // 209: fload 15
      // 20b: fcmpg
      // 20c: ifgt 215
      // 20f: fconst_1
      // 210: fstore 19
      // 212: goto 21e
      // 215: fload 15
      // 217: fload 16
      // 219: fconst_1
      // 21a: fadd
      // 21b: fdiv
      // 21c: fstore 19
      // 21e: aload 1
      // 21f: iload 10
      // 221: aload 1
      // 222: iload 10
      // 224: iload 11
      // 226: bipush 1
      // 227: isub
      // 228: isub
      // 229: iload 4
      // 22b: invokestatic net/millida/vendor/rnnoise/Pitch.innerProduct ([FI[FII)F
      // 22e: fstore 20
      // 230: aload 1
      // 231: iload 10
      // 233: aload 1
      // 234: iload 10
      // 236: iload 11
      // 238: isub
      // 239: iload 4
      // 23b: invokestatic net/millida/vendor/rnnoise/Pitch.innerProduct ([FI[FII)F
      // 23e: fstore 21
      // 240: aload 1
      // 241: iload 10
      // 243: aload 1
      // 244: iload 10
      // 246: iload 11
      // 248: bipush 1
      // 249: iadd
      // 24a: isub
      // 24b: iload 4
      // 24d: invokestatic net/millida/vendor/rnnoise/Pitch.innerProduct ([FI[FII)F
      // 250: fstore 22
      // 252: fload 22
      // 254: fload 20
      // 256: fsub
      // 257: ldc 0.7
      // 259: fload 21
      // 25b: fload 20
      // 25d: fsub
      // 25e: fmul
      // 25f: fcmpl
      // 260: ifle 269
      // 263: bipush 1
      // 264: istore 23
      // 266: goto 283
      // 269: fload 20
      // 26b: fload 22
      // 26d: fsub
      // 26e: ldc 0.7
      // 270: fload 21
      // 272: fload 22
      // 274: fsub
      // 275: fmul
      // 276: fcmpl
      // 277: ifle 280
      // 27a: bipush -1
      // 27b: istore 23
      // 27d: goto 283
      // 280: bipush 0
      // 281: istore 23
      // 283: fload 19
      // 285: fload 18
      // 287: fcmpl
      // 288: ifle 28f
      // 28b: fload 18
      // 28d: fstore 19
      // 28f: bipush 2
      // 290: iload 11
      // 292: imul
      // 293: iload 23
      // 295: iadd
      // 296: istore 24
      // 298: aload 5
      // 29a: bipush 0
      // 29b: iload 24
      // 29d: iload 8
      // 29f: if_icmpge 2a7
      // 2a2: iload 8
      // 2a4: goto 2a9
      // 2a7: iload 24
      // 2a9: iastore
      // 2aa: fload 19
      // 2ac: freturn
   }

   private static float max(float a, float b) {
      return a > b ? a : b;
   }
}
