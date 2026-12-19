package net.millida.vendor.webp.vp8;

final class LoopFilter {
   private static int clamp(int value) {
      return Math.max(Math.min(value, 127), -128);
   }

   private static int common_adjust(boolean use_outer_taps, Segment seg) {
      int p1 = u2s(seg.P1);
      int p0 = u2s(seg.P0);
      int q0 = u2s(seg.Q0);
      int q1 = u2s(seg.Q1);
      int a = clamp((use_outer_taps ? clamp(p1 - q1) : 0) + 3 * (q0 - p0));
      int b = clamp(a + 3) >> 3;
      a = clamp(a + 4) >> 3;
      seg.Q0 = s2u(q0 - a);
      seg.P0 = s2u(p0 + b);
      return a;
   }

   private static boolean filter_yes(int I, int E, int p3, int p2, int p1, int p0, int q0, int q1, int q2, int q3) {
      return Math.abs(p0 - q0) * 2 + Math.abs(p1 - q1) / 2 <= E
         && Math.abs(p3 - p2) <= I
         && Math.abs(p2 - p1) <= I
         && Math.abs(p1 - p0) <= I
         && Math.abs(q3 - q2) <= I
         && Math.abs(q2 - q1) <= I
         && Math.abs(q1 - q0) <= I;
   }

   private static Segment getSegH(SubBlock rsb, SubBlock lsb, int a) {
      Segment seg = new Segment();
      int[][] rdest = rsb.getDest();
      int[][] ldest = lsb.getDest();
      seg.P0 = ldest[3][a];
      seg.P1 = ldest[2][a];
      seg.P2 = ldest[1][a];
      seg.P3 = ldest[0][a];
      seg.Q0 = rdest[0][a];
      seg.Q1 = rdest[1][a];
      seg.Q2 = rdest[2][a];
      seg.Q3 = rdest[3][a];
      return seg;
   }

   private static Segment getSegV(SubBlock bsb, SubBlock tsb, int a) {
      Segment seg = new Segment();
      int[][] bdest = bsb.getDest();
      int[][] tdest = tsb.getDest();
      seg.P0 = tdest[a][3];
      seg.P1 = tdest[a][2];
      seg.P2 = tdest[a][1];
      seg.P3 = tdest[a][0];
      seg.Q0 = bdest[a][0];
      seg.Q1 = bdest[a][1];
      seg.Q2 = bdest[a][2];
      seg.Q3 = bdest[a][3];
      return seg;
   }

   private static boolean hev(int threshold, int p1, int p0, int q0, int q1) {
      return Math.abs(p1 - p0) > threshold || Math.abs(q1 - q0) > threshold;
   }

   static void loopFilterBlock(MacroBlock cmb, MacroBlock lmb, MacroBlock tmb, int frameType, boolean simpleFilter, int sharpness) {
      if (simpleFilter) {
         loopFilterSimpleBlock(cmb, lmb, tmb, sharpness);
      } else {
         loopFilterUVBlock(cmb, lmb, tmb, sharpness, frameType);
         loopFilterYBlock(cmb, lmb, tmb, sharpness, frameType);
      }
   }

   static void loopFilterSimpleBlock(MacroBlock cmb, MacroBlock lmb, MacroBlock tmb, int sharpnessLevel) {
      int loop_filter_level = cmb.getFilterLevel();
      if (loop_filter_level != 0) {
         int interior_limit = cmb.getFilterLevel();
         if (sharpnessLevel > 0) {
            interior_limit >>= sharpnessLevel > 4 ? 2 : 1;
            if (interior_limit > 9 - sharpnessLevel) {
               interior_limit = 9 - sharpnessLevel;
            }
         }

         if (interior_limit == 0) {
            interior_limit = 1;
         }

         int sub_bedge_limit = loop_filter_level * 2 + interior_limit;
         if (sub_bedge_limit < 1) {
            sub_bedge_limit = 1;
         }

         int mbedge_limit = sub_bedge_limit + 4;
         if (lmb != null) {
            for (int b = 0; b < 4; b++) {
               SubBlock rsb = cmb.getSubBlock(SubBlock.Plane.Y1, 0, b);
               SubBlock lsb = lmb.getSubBlock(SubBlock.Plane.Y1, 3, b);

               for (int a = 0; a < 4; a++) {
                  Segment seg = getSegH(rsb, lsb, a);
                  simple_segment(mbedge_limit, seg);
                  setSegH(rsb, lsb, seg, a);
               }
            }
         }

         if (!cmb.isSkip_inner_lf()) {
            for (int a = 1; a < 4; a++) {
               for (int b = 0; b < 4; b++) {
                  SubBlock lsb = cmb.getSubBlock(SubBlock.Plane.Y1, a - 1, b);
                  SubBlock rsb = cmb.getSubBlock(SubBlock.Plane.Y1, a, b);

                  for (int c = 0; c < 4; c++) {
                     Segment seg = getSegH(rsb, lsb, c);
                     simple_segment(sub_bedge_limit, seg);
                     setSegH(rsb, lsb, seg, c);
                  }
               }
            }
         }

         if (tmb != null) {
            for (int b = 0; b < 4; b++) {
               SubBlock tsb = tmb.getSubBlock(SubBlock.Plane.Y1, b, 3);
               SubBlock bsb = cmb.getSubBlock(SubBlock.Plane.Y1, b, 0);

               for (int a = 0; a < 4; a++) {
                  Segment seg = getSegV(bsb, tsb, a);
                  simple_segment(mbedge_limit, seg);
                  setSegV(bsb, tsb, seg, a);
               }
            }
         }

         if (!cmb.isSkip_inner_lf()) {
            for (int a = 1; a < 4; a++) {
               for (int b = 0; b < 4; b++) {
                  SubBlock tsb = cmb.getSubBlock(SubBlock.Plane.Y1, b, a - 1);
                  SubBlock bsb = cmb.getSubBlock(SubBlock.Plane.Y1, b, a);

                  for (int c = 0; c < 4; c++) {
                     Segment seg = getSegV(bsb, tsb, c);
                     simple_segment(sub_bedge_limit, seg);
                     setSegV(bsb, tsb, seg, c);
                  }
               }
            }
         }
      }
   }

   static void loopFilterUVBlock(MacroBlock cmb, MacroBlock lmb, MacroBlock tmb, int sharpnessLevel, int frameType) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: aload 0
      // 001: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getFilterLevel ()I
      // 004: istore 5
      // 006: iload 5
      // 008: ifeq 319
      // 00b: aload 0
      // 00c: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getFilterLevel ()I
      // 00f: istore 6
      // 011: iload 3
      // 012: ifle 033
      // 015: iload 6
      // 017: iload 3
      // 018: bipush 4
      // 019: if_icmple 020
      // 01c: bipush 2
      // 01d: goto 021
      // 020: bipush 1
      // 021: ishr
      // 022: istore 6
      // 024: iload 6
      // 026: bipush 9
      // 028: iload 3
      // 029: isub
      // 02a: if_icmple 033
      // 02d: bipush 9
      // 02f: iload 3
      // 030: isub
      // 031: istore 6
      // 033: iload 6
      // 035: ifne 03b
      // 038: bipush 1
      // 039: istore 6
      // 03b: bipush 0
      // 03c: istore 7
      // 03e: iload 4
      // 040: ifne 05d
      // 043: iload 5
      // 045: bipush 40
      // 047: if_icmplt 050
      // 04a: bipush 2
      // 04b: istore 7
      // 04d: goto 081
      // 050: iload 5
      // 052: bipush 15
      // 054: if_icmplt 081
      // 057: bipush 1
      // 058: istore 7
      // 05a: goto 081
      // 05d: iload 5
      // 05f: bipush 40
      // 061: if_icmplt 06a
      // 064: bipush 3
      // 065: istore 7
      // 067: goto 081
      // 06a: iload 5
      // 06c: bipush 20
      // 06e: if_icmplt 077
      // 071: bipush 2
      // 072: istore 7
      // 074: goto 081
      // 077: iload 5
      // 079: bipush 15
      // 07b: if_icmplt 081
      // 07e: bipush 1
      // 07f: istore 7
      // 081: iload 5
      // 083: bipush 2
      // 084: iadd
      // 085: bipush 2
      // 086: imul
      // 087: iload 6
      // 089: iadd
      // 08a: istore 8
      // 08c: iload 5
      // 08e: bipush 2
      // 08f: imul
      // 090: iload 6
      // 092: iadd
      // 093: istore 9
      // 095: aload 1
      // 096: ifnull 129
      // 099: bipush 0
      // 09a: istore 10
      // 09c: iload 10
      // 09e: bipush 2
      // 09f: if_icmpge 129
      // 0a2: aload 0
      // 0a3: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.U Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 0a6: bipush 0
      // 0a7: iload 10
      // 0a9: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0ac: astore 11
      // 0ae: aload 1
      // 0af: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.U Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 0b2: bipush 1
      // 0b3: iload 10
      // 0b5: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0b8: astore 12
      // 0ba: aload 0
      // 0bb: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.V Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 0be: bipush 0
      // 0bf: iload 10
      // 0c1: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0c4: astore 13
      // 0c6: aload 1
      // 0c7: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.V Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 0ca: bipush 1
      // 0cb: iload 10
      // 0cd: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0d0: astore 14
      // 0d2: bipush 0
      // 0d3: istore 15
      // 0d5: iload 15
      // 0d7: bipush 4
      // 0d8: if_icmpge 123
      // 0db: aload 11
      // 0dd: aload 12
      // 0df: iload 15
      // 0e1: invokestatic net/millida/vendor/webp/vp8/LoopFilter.getSegH (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;I)Lnet/millida/vendor/webp/vp8/Segment;
      // 0e4: astore 16
      // 0e6: iload 7
      // 0e8: iload 6
      // 0ea: iload 8
      // 0ec: aload 16
      // 0ee: invokestatic net/millida/vendor/webp/vp8/LoopFilter.MBfilter (IIILnet/millida/vendor/webp/vp8/Segment;)V
      // 0f1: aload 11
      // 0f3: aload 12
      // 0f5: aload 16
      // 0f7: iload 15
      // 0f9: invokestatic net/millida/vendor/webp/vp8/LoopFilter.setSegH (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/Segment;I)V
      // 0fc: aload 13
      // 0fe: aload 14
      // 100: iload 15
      // 102: invokestatic net/millida/vendor/webp/vp8/LoopFilter.getSegH (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;I)Lnet/millida/vendor/webp/vp8/Segment;
      // 105: astore 16
      // 107: iload 7
      // 109: iload 6
      // 10b: iload 8
      // 10d: aload 16
      // 10f: invokestatic net/millida/vendor/webp/vp8/LoopFilter.MBfilter (IIILnet/millida/vendor/webp/vp8/Segment;)V
      // 112: aload 13
      // 114: aload 14
      // 116: aload 16
      // 118: iload 15
      // 11a: invokestatic net/millida/vendor/webp/vp8/LoopFilter.setSegH (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/Segment;I)V
      // 11d: iinc 15 1
      // 120: goto 0d5
      // 123: iinc 10 1
      // 126: goto 09c
      // 129: aload 0
      // 12a: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.isSkip_inner_lf ()Z
      // 12d: ifne 1d7
      // 130: bipush 1
      // 131: istore 10
      // 133: iload 10
      // 135: bipush 2
      // 136: if_icmpge 1d7
      // 139: bipush 0
      // 13a: istore 11
      // 13c: iload 11
      // 13e: bipush 2
      // 13f: if_icmpge 1d1
      // 142: aload 0
      // 143: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.U Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 146: iload 10
      // 148: bipush 1
      // 149: isub
      // 14a: iload 11
      // 14c: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 14f: astore 12
      // 151: aload 0
      // 152: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.U Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 155: iload 10
      // 157: iload 11
      // 159: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 15c: astore 13
      // 15e: aload 0
      // 15f: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.V Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 162: iload 10
      // 164: bipush 1
      // 165: isub
      // 166: iload 11
      // 168: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 16b: astore 14
      // 16d: aload 0
      // 16e: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.V Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 171: iload 10
      // 173: iload 11
      // 175: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 178: astore 15
      // 17a: bipush 0
      // 17b: istore 16
      // 17d: iload 16
      // 17f: bipush 4
      // 180: if_icmpge 1cb
      // 183: aload 13
      // 185: aload 12
      // 187: iload 16
      // 189: invokestatic net/millida/vendor/webp/vp8/LoopFilter.getSegH (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;I)Lnet/millida/vendor/webp/vp8/Segment;
      // 18c: astore 17
      // 18e: iload 7
      // 190: iload 6
      // 192: iload 9
      // 194: aload 17
      // 196: invokestatic net/millida/vendor/webp/vp8/LoopFilter.subblock_filter (IIILnet/millida/vendor/webp/vp8/Segment;)V
      // 199: aload 13
      // 19b: aload 12
      // 19d: aload 17
      // 19f: iload 16
      // 1a1: invokestatic net/millida/vendor/webp/vp8/LoopFilter.setSegH (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/Segment;I)V
      // 1a4: aload 15
      // 1a6: aload 14
      // 1a8: iload 16
      // 1aa: invokestatic net/millida/vendor/webp/vp8/LoopFilter.getSegH (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;I)Lnet/millida/vendor/webp/vp8/Segment;
      // 1ad: astore 17
      // 1af: iload 7
      // 1b1: iload 6
      // 1b3: iload 9
      // 1b5: aload 17
      // 1b7: invokestatic net/millida/vendor/webp/vp8/LoopFilter.subblock_filter (IIILnet/millida/vendor/webp/vp8/Segment;)V
      // 1ba: aload 15
      // 1bc: aload 14
      // 1be: aload 17
      // 1c0: iload 16
      // 1c2: invokestatic net/millida/vendor/webp/vp8/LoopFilter.setSegH (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/Segment;I)V
      // 1c5: iinc 16 1
      // 1c8: goto 17d
      // 1cb: iinc 11 1
      // 1ce: goto 13c
      // 1d1: iinc 10 1
      // 1d4: goto 133
      // 1d7: aload 2
      // 1d8: ifnull 26b
      // 1db: bipush 0
      // 1dc: istore 10
      // 1de: iload 10
      // 1e0: bipush 2
      // 1e1: if_icmpge 26b
      // 1e4: aload 2
      // 1e5: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.U Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 1e8: iload 10
      // 1ea: bipush 1
      // 1eb: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 1ee: astore 11
      // 1f0: aload 0
      // 1f1: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.U Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 1f4: iload 10
      // 1f6: bipush 0
      // 1f7: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 1fa: astore 12
      // 1fc: aload 2
      // 1fd: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.V Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 200: iload 10
      // 202: bipush 1
      // 203: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 206: astore 13
      // 208: aload 0
      // 209: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.V Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 20c: iload 10
      // 20e: bipush 0
      // 20f: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 212: astore 14
      // 214: bipush 0
      // 215: istore 15
      // 217: iload 15
      // 219: bipush 4
      // 21a: if_icmpge 265
      // 21d: aload 12
      // 21f: aload 11
      // 221: iload 15
      // 223: invokestatic net/millida/vendor/webp/vp8/LoopFilter.getSegV (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;I)Lnet/millida/vendor/webp/vp8/Segment;
      // 226: astore 16
      // 228: iload 7
      // 22a: iload 6
      // 22c: iload 8
      // 22e: aload 16
      // 230: invokestatic net/millida/vendor/webp/vp8/LoopFilter.MBfilter (IIILnet/millida/vendor/webp/vp8/Segment;)V
      // 233: aload 12
      // 235: aload 11
      // 237: aload 16
      // 239: iload 15
      // 23b: invokestatic net/millida/vendor/webp/vp8/LoopFilter.setSegV (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/Segment;I)V
      // 23e: aload 14
      // 240: aload 13
      // 242: iload 15
      // 244: invokestatic net/millida/vendor/webp/vp8/LoopFilter.getSegV (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;I)Lnet/millida/vendor/webp/vp8/Segment;
      // 247: astore 16
      // 249: iload 7
      // 24b: iload 6
      // 24d: iload 8
      // 24f: aload 16
      // 251: invokestatic net/millida/vendor/webp/vp8/LoopFilter.MBfilter (IIILnet/millida/vendor/webp/vp8/Segment;)V
      // 254: aload 14
      // 256: aload 13
      // 258: aload 16
      // 25a: iload 15
      // 25c: invokestatic net/millida/vendor/webp/vp8/LoopFilter.setSegV (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/Segment;I)V
      // 25f: iinc 15 1
      // 262: goto 217
      // 265: iinc 10 1
      // 268: goto 1de
      // 26b: aload 0
      // 26c: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.isSkip_inner_lf ()Z
      // 26f: ifne 319
      // 272: bipush 1
      // 273: istore 10
      // 275: iload 10
      // 277: bipush 2
      // 278: if_icmpge 319
      // 27b: bipush 0
      // 27c: istore 11
      // 27e: iload 11
      // 280: bipush 2
      // 281: if_icmpge 313
      // 284: aload 0
      // 285: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.U Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 288: iload 11
      // 28a: iload 10
      // 28c: bipush 1
      // 28d: isub
      // 28e: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 291: astore 12
      // 293: aload 0
      // 294: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.U Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 297: iload 11
      // 299: iload 10
      // 29b: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 29e: astore 13
      // 2a0: aload 0
      // 2a1: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.V Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 2a4: iload 11
      // 2a6: iload 10
      // 2a8: bipush 1
      // 2a9: isub
      // 2aa: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 2ad: astore 14
      // 2af: aload 0
      // 2b0: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.V Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 2b3: iload 11
      // 2b5: iload 10
      // 2b7: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 2ba: astore 15
      // 2bc: bipush 0
      // 2bd: istore 16
      // 2bf: iload 16
      // 2c1: bipush 4
      // 2c2: if_icmpge 30d
      // 2c5: aload 13
      // 2c7: aload 12
      // 2c9: iload 16
      // 2cb: invokestatic net/millida/vendor/webp/vp8/LoopFilter.getSegV (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;I)Lnet/millida/vendor/webp/vp8/Segment;
      // 2ce: astore 17
      // 2d0: iload 7
      // 2d2: iload 6
      // 2d4: iload 9
      // 2d6: aload 17
      // 2d8: invokestatic net/millida/vendor/webp/vp8/LoopFilter.subblock_filter (IIILnet/millida/vendor/webp/vp8/Segment;)V
      // 2db: aload 13
      // 2dd: aload 12
      // 2df: aload 17
      // 2e1: iload 16
      // 2e3: invokestatic net/millida/vendor/webp/vp8/LoopFilter.setSegV (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/Segment;I)V
      // 2e6: aload 15
      // 2e8: aload 14
      // 2ea: iload 16
      // 2ec: invokestatic net/millida/vendor/webp/vp8/LoopFilter.getSegV (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;I)Lnet/millida/vendor/webp/vp8/Segment;
      // 2ef: astore 17
      // 2f1: iload 7
      // 2f3: iload 6
      // 2f5: iload 9
      // 2f7: aload 17
      // 2f9: invokestatic net/millida/vendor/webp/vp8/LoopFilter.subblock_filter (IIILnet/millida/vendor/webp/vp8/Segment;)V
      // 2fc: aload 15
      // 2fe: aload 14
      // 300: aload 17
      // 302: iload 16
      // 304: invokestatic net/millida/vendor/webp/vp8/LoopFilter.setSegV (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/Segment;I)V
      // 307: iinc 16 1
      // 30a: goto 2bf
      // 30d: iinc 11 1
      // 310: goto 27e
      // 313: iinc 10 1
      // 316: goto 275
      // 319: return
   }

   static void loopFilterYBlock(MacroBlock cmb, MacroBlock lmb, MacroBlock tmb, int sharpnessLevel, int frameType) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: aload 0
      // 001: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getFilterLevel ()I
      // 004: istore 5
      // 006: iload 5
      // 008: ifeq 22d
      // 00b: aload 0
      // 00c: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getFilterLevel ()I
      // 00f: istore 6
      // 011: iload 3
      // 012: ifle 033
      // 015: iload 6
      // 017: iload 3
      // 018: bipush 4
      // 019: if_icmple 020
      // 01c: bipush 2
      // 01d: goto 021
      // 020: bipush 1
      // 021: ishr
      // 022: istore 6
      // 024: iload 6
      // 026: bipush 9
      // 028: iload 3
      // 029: isub
      // 02a: if_icmple 033
      // 02d: bipush 9
      // 02f: iload 3
      // 030: isub
      // 031: istore 6
      // 033: iload 6
      // 035: ifne 03b
      // 038: bipush 1
      // 039: istore 6
      // 03b: bipush 0
      // 03c: istore 7
      // 03e: iload 4
      // 040: ifne 05d
      // 043: iload 5
      // 045: bipush 40
      // 047: if_icmplt 050
      // 04a: bipush 2
      // 04b: istore 7
      // 04d: goto 081
      // 050: iload 5
      // 052: bipush 15
      // 054: if_icmplt 081
      // 057: bipush 1
      // 058: istore 7
      // 05a: goto 081
      // 05d: iload 5
      // 05f: bipush 40
      // 061: if_icmplt 06a
      // 064: bipush 3
      // 065: istore 7
      // 067: goto 081
      // 06a: iload 5
      // 06c: bipush 20
      // 06e: if_icmplt 077
      // 071: bipush 2
      // 072: istore 7
      // 074: goto 081
      // 077: iload 5
      // 079: bipush 15
      // 07b: if_icmplt 081
      // 07e: bipush 1
      // 07f: istore 7
      // 081: iload 5
      // 083: bipush 2
      // 084: iadd
      // 085: bipush 2
      // 086: imul
      // 087: iload 6
      // 089: iadd
      // 08a: istore 8
      // 08c: iload 5
      // 08e: bipush 2
      // 08f: imul
      // 090: iload 6
      // 092: iadd
      // 093: istore 9
      // 095: aload 1
      // 096: ifnull 0f0
      // 099: bipush 0
      // 09a: istore 10
      // 09c: iload 10
      // 09e: bipush 4
      // 09f: if_icmpge 0f0
      // 0a2: aload 0
      // 0a3: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 0a6: bipush 0
      // 0a7: iload 10
      // 0a9: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0ac: astore 11
      // 0ae: aload 1
      // 0af: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 0b2: bipush 3
      // 0b3: iload 10
      // 0b5: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0b8: astore 12
      // 0ba: bipush 0
      // 0bb: istore 13
      // 0bd: iload 13
      // 0bf: bipush 4
      // 0c0: if_icmpge 0ea
      // 0c3: aload 11
      // 0c5: aload 12
      // 0c7: iload 13
      // 0c9: invokestatic net/millida/vendor/webp/vp8/LoopFilter.getSegH (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;I)Lnet/millida/vendor/webp/vp8/Segment;
      // 0cc: astore 14
      // 0ce: iload 7
      // 0d0: iload 6
      // 0d2: iload 8
      // 0d4: aload 14
      // 0d6: invokestatic net/millida/vendor/webp/vp8/LoopFilter.MBfilter (IIILnet/millida/vendor/webp/vp8/Segment;)V
      // 0d9: aload 11
      // 0db: aload 12
      // 0dd: aload 14
      // 0df: iload 13
      // 0e1: invokestatic net/millida/vendor/webp/vp8/LoopFilter.setSegH (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/Segment;I)V
      // 0e4: iinc 13 1
      // 0e7: goto 0bd
      // 0ea: iinc 10 1
      // 0ed: goto 09c
      // 0f0: aload 0
      // 0f1: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.isSkip_inner_lf ()Z
      // 0f4: ifne 161
      // 0f7: bipush 1
      // 0f8: istore 10
      // 0fa: iload 10
      // 0fc: bipush 4
      // 0fd: if_icmpge 161
      // 100: bipush 0
      // 101: istore 11
      // 103: iload 11
      // 105: bipush 4
      // 106: if_icmpge 15b
      // 109: aload 0
      // 10a: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 10d: iload 10
      // 10f: bipush 1
      // 110: isub
      // 111: iload 11
      // 113: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 116: astore 12
      // 118: aload 0
      // 119: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 11c: iload 10
      // 11e: iload 11
      // 120: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 123: astore 13
      // 125: bipush 0
      // 126: istore 14
      // 128: iload 14
      // 12a: bipush 4
      // 12b: if_icmpge 155
      // 12e: aload 13
      // 130: aload 12
      // 132: iload 14
      // 134: invokestatic net/millida/vendor/webp/vp8/LoopFilter.getSegH (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;I)Lnet/millida/vendor/webp/vp8/Segment;
      // 137: astore 15
      // 139: iload 7
      // 13b: iload 6
      // 13d: iload 9
      // 13f: aload 15
      // 141: invokestatic net/millida/vendor/webp/vp8/LoopFilter.subblock_filter (IIILnet/millida/vendor/webp/vp8/Segment;)V
      // 144: aload 13
      // 146: aload 12
      // 148: aload 15
      // 14a: iload 14
      // 14c: invokestatic net/millida/vendor/webp/vp8/LoopFilter.setSegH (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/Segment;I)V
      // 14f: iinc 14 1
      // 152: goto 128
      // 155: iinc 11 1
      // 158: goto 103
      // 15b: iinc 10 1
      // 15e: goto 0fa
      // 161: aload 2
      // 162: ifnull 1bc
      // 165: bipush 0
      // 166: istore 10
      // 168: iload 10
      // 16a: bipush 4
      // 16b: if_icmpge 1bc
      // 16e: aload 2
      // 16f: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 172: iload 10
      // 174: bipush 3
      // 175: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 178: astore 11
      // 17a: aload 0
      // 17b: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 17e: iload 10
      // 180: bipush 0
      // 181: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 184: astore 12
      // 186: bipush 0
      // 187: istore 13
      // 189: iload 13
      // 18b: bipush 4
      // 18c: if_icmpge 1b6
      // 18f: aload 12
      // 191: aload 11
      // 193: iload 13
      // 195: invokestatic net/millida/vendor/webp/vp8/LoopFilter.getSegV (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;I)Lnet/millida/vendor/webp/vp8/Segment;
      // 198: astore 14
      // 19a: iload 7
      // 19c: iload 6
      // 19e: iload 8
      // 1a0: aload 14
      // 1a2: invokestatic net/millida/vendor/webp/vp8/LoopFilter.MBfilter (IIILnet/millida/vendor/webp/vp8/Segment;)V
      // 1a5: aload 12
      // 1a7: aload 11
      // 1a9: aload 14
      // 1ab: iload 13
      // 1ad: invokestatic net/millida/vendor/webp/vp8/LoopFilter.setSegV (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/Segment;I)V
      // 1b0: iinc 13 1
      // 1b3: goto 189
      // 1b6: iinc 10 1
      // 1b9: goto 168
      // 1bc: aload 0
      // 1bd: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.isSkip_inner_lf ()Z
      // 1c0: ifne 22d
      // 1c3: bipush 1
      // 1c4: istore 10
      // 1c6: iload 10
      // 1c8: bipush 4
      // 1c9: if_icmpge 22d
      // 1cc: bipush 0
      // 1cd: istore 11
      // 1cf: iload 11
      // 1d1: bipush 4
      // 1d2: if_icmpge 227
      // 1d5: aload 0
      // 1d6: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 1d9: iload 11
      // 1db: iload 10
      // 1dd: bipush 1
      // 1de: isub
      // 1df: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 1e2: astore 12
      // 1e4: aload 0
      // 1e5: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 1e8: iload 11
      // 1ea: iload 10
      // 1ec: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 1ef: astore 13
      // 1f1: bipush 0
      // 1f2: istore 14
      // 1f4: iload 14
      // 1f6: bipush 4
      // 1f7: if_icmpge 221
      // 1fa: aload 13
      // 1fc: aload 12
      // 1fe: iload 14
      // 200: invokestatic net/millida/vendor/webp/vp8/LoopFilter.getSegV (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;I)Lnet/millida/vendor/webp/vp8/Segment;
      // 203: astore 15
      // 205: iload 7
      // 207: iload 6
      // 209: iload 9
      // 20b: aload 15
      // 20d: invokestatic net/millida/vendor/webp/vp8/LoopFilter.subblock_filter (IIILnet/millida/vendor/webp/vp8/Segment;)V
      // 210: aload 13
      // 212: aload 12
      // 214: aload 15
      // 216: iload 14
      // 218: invokestatic net/millida/vendor/webp/vp8/LoopFilter.setSegV (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/Segment;I)V
      // 21b: iinc 14 1
      // 21e: goto 1f4
      // 221: iinc 11 1
      // 224: goto 1cf
      // 227: iinc 10 1
      // 22a: goto 1c6
      // 22d: return
   }

   private static void MBfilter(int hev_threshold, int interior_limit, int edge_limit, Segment seg) {
      int p3 = u2s(seg.P3);
      int p2 = u2s(seg.P2);
      int p1 = u2s(seg.P1);
      int p0 = u2s(seg.P0);
      int q0 = u2s(seg.Q0);
      int q1 = u2s(seg.Q1);
      int q2 = u2s(seg.Q2);
      int q3 = u2s(seg.Q3);
      if (filter_yes(interior_limit, edge_limit, q3, q2, q1, q0, p0, p1, p2, p3)) {
         if (!hev(hev_threshold, p1, p0, q0, q1)) {
            int w = clamp(clamp(p1 - q1) + 3 * (q0 - p0));
            int a = 27 * w + 63 >> 7;
            seg.Q0 = s2u(q0 - a);
            seg.P0 = s2u(p0 + a);
            a = 18 * w + 63 >> 7;
            seg.Q1 = s2u(q1 - a);
            seg.P1 = s2u(p1 + a);
            a = 9 * w + 63 >> 7;
            seg.Q2 = s2u(q2 - a);
            seg.P2 = s2u(p2 + a);
         } else {
            common_adjust(true, seg);
         }
      }
   }

   private static int s2u(int v) {
      return clamp(v) + 128;
   }

   private static void setSegH(SubBlock rsb, SubBlock lsb, Segment seg, int a) {
      int[][] rdest = rsb.getDest();
      int[][] ldest = lsb.getDest();
      ldest[3][a] = seg.P0;
      ldest[2][a] = seg.P1;
      ldest[1][a] = seg.P2;
      ldest[0][a] = seg.P3;
      rdest[0][a] = seg.Q0;
      rdest[1][a] = seg.Q1;
      rdest[2][a] = seg.Q2;
      rdest[3][a] = seg.Q3;
   }

   private static void setSegV(SubBlock bsb, SubBlock tsb, Segment seg, int a) {
      int[][] bdest = bsb.getDest();
      int[][] tdest = tsb.getDest();
      tdest[a][3] = seg.P0;
      tdest[a][2] = seg.P1;
      tdest[a][1] = seg.P2;
      tdest[a][0] = seg.P3;
      bdest[a][0] = seg.Q0;
      bdest[a][1] = seg.Q1;
      bdest[a][2] = seg.Q2;
      bdest[a][3] = seg.Q3;
   }

   private static void simple_segment(int edge_limit, Segment seg) {
      if (Math.abs(seg.P0 - seg.Q0) * 2 + Math.abs(seg.P1 - seg.Q1) / 2 <= edge_limit) {
         common_adjust(true, seg);
      }
   }

   private static void subblock_filter(int hev_threshold, int interior_limit, int edge_limit, Segment seg) {
      int p3 = u2s(seg.P3);
      int p2 = u2s(seg.P2);
      int p1 = u2s(seg.P1);
      int p0 = u2s(seg.P0);
      int q0 = u2s(seg.Q0);
      int q1 = u2s(seg.Q1);
      int q2 = u2s(seg.Q2);
      int q3 = u2s(seg.Q3);
      if (filter_yes(interior_limit, edge_limit, q3, q2, q1, q0, p0, p1, p2, p3)) {
         boolean hv = hev(hev_threshold, p1, p0, q0, q1);
         int a = common_adjust(hv, seg) + 1 >> 1;
         if (!hv) {
            seg.Q1 = s2u(q1 - a);
            seg.P1 = s2u(p1 + a);
         }
      }
   }

   private static int u2s(int v) {
      return v - 128;
   }
}
