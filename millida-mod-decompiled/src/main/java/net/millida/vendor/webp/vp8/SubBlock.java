package net.millida.vendor.webp.vp8;

import java.io.IOException;

final class SubBlock {
   private final SubBlock above;
   private int[][] dest;
   private int[][] diff;
   private boolean hasNoZeroToken;
   private final SubBlock left;
   private final MacroBlock macroBlock;
   private int mode;
   private final SubBlock.Plane plane;
   private int[][] predict;
   private int[] tokens = new int[16];

   SubBlock(MacroBlock macroBlock, SubBlock above, SubBlock left, SubBlock.Plane plane) {
      this.macroBlock = macroBlock;
      this.plane = plane;
      this.above = above;
      this.left = left;
      this.mode = 0;

      for (int z = 0; z < 16; z++) {
         this.tokens[z] = 0;
      }
   }

   public static int planeToType(SubBlock.Plane plane, boolean withY2) {
      switch (plane) {
         case U:
         case V:
            return 2;
         case Y1:
            return withY2 ? 0 : 3;
         case Y2:
            return 1;
         default:
            return -1;
      }
   }

   private int DCTextra(BoolDecoder bc2, int[] p) throws IOException {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: bipush 0
      // 01: istore 3
      // 02: bipush 0
      // 03: istore 4
      // 05: iload 3
      // 06: iload 3
      // 07: aload 1
      // 08: aload 2
      // 09: iload 4
      // 0b: iaload
      // 0c: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readBool (I)I
      // 0f: iadd
      // 10: iadd
      // 11: istore 3
      // 12: iinc 4 1
      // 15: aload 2
      // 16: iload 4
      // 18: iaload
      // 19: ifgt 05
      // 1c: iload 3
      // 1d: ireturn
   }

   public void decodeSubBlock(BoolDecoder bc2, int[][][][] coef_probs, int ilc, int type, boolean withY2) throws IOException {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: aload 0
      // 01: astore 6
      // 03: bipush 0
      // 04: istore 7
      // 06: iload 5
      // 08: ifeq 0e
      // 0b: bipush 1
      // 0c: istore 7
      // 0e: iload 3
      // 0f: istore 8
      // 11: bipush 0
      // 12: istore 9
      // 14: bipush 1
      // 15: istore 10
      // 17: bipush 0
      // 18: istore 11
      // 1a: iload 10
      // 1c: bipush 11
      // 1e: if_icmpeq ac
      // 21: iload 9
      // 23: iload 7
      // 25: iadd
      // 26: bipush 16
      // 28: if_icmpge ac
      // 2b: aload 1
      // 2c: getstatic net/millida/vendor/webp/vp8/Globals.vp8CoefTree [I
      // 2f: aload 2
      // 30: iload 4
      // 32: aaload
      // 33: getstatic net/millida/vendor/webp/vp8/Globals.vp8CoefBands [I
      // 36: iload 9
      // 38: iload 7
      // 3a: iadd
      // 3b: iaload
      // 3c: aaload
      // 3d: iload 8
      // 3f: aaload
      // 40: iload 11
      // 42: ifeq 49
      // 45: bipush 1
      // 46: goto 4a
      // 49: bipush 0
      // 4a: invokevirtual net/millida/vendor/webp/vp8/BoolDecoder.readTree ([I[II)I
      // 4d: istore 10
      // 4f: aload 0
      // 50: aload 1
      // 51: iload 10
      // 53: invokespecial net/millida/vendor/webp/vp8/SubBlock.decodeToken (Lnet/millida/vendor/webp/vp8/BoolDecoder;I)I
      // 56: istore 12
      // 58: bipush 0
      // 59: istore 8
      // 5b: bipush 0
      // 5c: istore 11
      // 5e: iload 12
      // 60: bipush 1
      // 61: if_icmpeq 6a
      // 64: iload 12
      // 66: bipush -1
      // 67: if_icmpne 70
      // 6a: bipush 1
      // 6b: istore 8
      // 6d: goto 8a
      // 70: iload 12
      // 72: bipush 1
      // 73: if_icmpgt 7c
      // 76: iload 12
      // 78: bipush -1
      // 79: if_icmpge 82
      // 7c: bipush 2
      // 7d: istore 8
      // 7f: goto 8a
      // 82: iload 12
      // 84: ifne 8a
      // 87: bipush 1
      // 88: istore 11
      // 8a: aload 6
      // 8c: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getTokens ()[I
      // 8f: astore 13
      // 91: iload 10
      // 93: bipush 11
      // 95: if_icmpeq a6
      // 98: aload 13
      // 9a: getstatic net/millida/vendor/webp/vp8/Globals.vp8defaultZigZag1d [I
      // 9d: iload 9
      // 9f: iload 7
      // a1: iadd
      // a2: iaload
      // a3: iload 12
      // a5: iastore
      // a6: iinc 9 1
      // a9: goto 1a
      // ac: aload 0
      // ad: bipush 0
      // ae: putfield net/millida/vendor/webp/vp8/SubBlock.hasNoZeroToken Z
      // b1: bipush 0
      // b2: istore 12
      // b4: iload 12
      // b6: bipush 16
      // b8: if_icmpge d0
      // bb: aload 0
      // bc: getfield net/millida/vendor/webp/vp8/SubBlock.tokens [I
      // bf: iload 12
      // c1: iaload
      // c2: ifeq ca
      // c5: aload 0
      // c6: bipush 1
      // c7: putfield net/millida/vendor/webp/vp8/SubBlock.hasNoZeroToken Z
      // ca: iinc 12 1
      // cd: goto b4
      // d0: return
   }

   private int decodeToken(BoolDecoder bc2, int v) throws IOException {
      int r = v;
      if (v == 5) {
         r = 5 + this.DCTextra(bc2, Globals.Pcat1);
      }

      if (v == 6) {
         r = 7 + this.DCTextra(bc2, Globals.Pcat2);
      }

      if (v == 7) {
         r = 11 + this.DCTextra(bc2, Globals.Pcat3);
      }

      if (v == 8) {
         r = 19 + this.DCTextra(bc2, Globals.Pcat4);
      }

      if (v == 9) {
         r = 35 + this.DCTextra(bc2, Globals.Pcat5);
      }

      if (v == 10) {
         r = 67 + this.DCTextra(bc2, Globals.Pcat6);
      }

      if (v != 0 && v != 11 && bc2.readBit() > 0) {
         r = -r;
      }

      return r;
   }

   public void dequantSubBlock(VP8Frame frame, Integer Dc) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: aload 0
      // 01: astore 3
      // 02: bipush 16
      // 04: newarray 10
      // 06: astore 4
      // 08: bipush 0
      // 09: istore 5
      // 0b: iload 5
      // 0d: bipush 16
      // 0f: if_icmpge 9c
      // 12: aload 0
      // 13: getfield net/millida/vendor/webp/vp8/SubBlock.plane Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 16: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.U Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 19: if_acmpeq 26
      // 1c: aload 0
      // 1d: getfield net/millida/vendor/webp/vp8/SubBlock.plane Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 20: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.V Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 23: if_acmpne 56
      // 26: aload 1
      // 27: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getSegmentQuants ()Lnet/millida/vendor/webp/vp8/SegmentQuants;
      // 2a: invokevirtual net/millida/vendor/webp/vp8/SegmentQuants.getSegQuants ()[Lnet/millida/vendor/webp/vp8/SegmentQuant;
      // 2d: aload 0
      // 2e: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMacroBlock ()Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 31: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSegmentId ()I
      // 34: aaload
      // 35: invokevirtual net/millida/vendor/webp/vp8/SegmentQuant.getUvac_delta_q ()I
      // 38: istore 6
      // 3a: iload 5
      // 3c: ifne 83
      // 3f: aload 1
      // 40: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getSegmentQuants ()Lnet/millida/vendor/webp/vp8/SegmentQuants;
      // 43: invokevirtual net/millida/vendor/webp/vp8/SegmentQuants.getSegQuants ()[Lnet/millida/vendor/webp/vp8/SegmentQuant;
      // 46: aload 0
      // 47: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMacroBlock ()Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 4a: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSegmentId ()I
      // 4d: aaload
      // 4e: invokevirtual net/millida/vendor/webp/vp8/SegmentQuant.getUvdc_delta_q ()I
      // 51: istore 6
      // 53: goto 83
      // 56: aload 1
      // 57: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getSegmentQuants ()Lnet/millida/vendor/webp/vp8/SegmentQuants;
      // 5a: invokevirtual net/millida/vendor/webp/vp8/SegmentQuants.getSegQuants ()[Lnet/millida/vendor/webp/vp8/SegmentQuant;
      // 5d: aload 0
      // 5e: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMacroBlock ()Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 61: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSegmentId ()I
      // 64: aaload
      // 65: invokevirtual net/millida/vendor/webp/vp8/SegmentQuant.getY1ac ()I
      // 68: istore 6
      // 6a: iload 5
      // 6c: ifne 83
      // 6f: aload 1
      // 70: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getSegmentQuants ()Lnet/millida/vendor/webp/vp8/SegmentQuants;
      // 73: invokevirtual net/millida/vendor/webp/vp8/SegmentQuants.getSegQuants ()[Lnet/millida/vendor/webp/vp8/SegmentQuant;
      // 76: aload 0
      // 77: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMacroBlock ()Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 7a: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSegmentId ()I
      // 7d: aaload
      // 7e: invokevirtual net/millida/vendor/webp/vp8/SegmentQuant.getY1dc ()I
      // 81: istore 6
      // 83: aload 3
      // 84: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getTokens ()[I
      // 87: iload 5
      // 89: iaload
      // 8a: istore 7
      // 8c: aload 4
      // 8e: iload 5
      // 90: iload 7
      // 92: iload 6
      // 94: imul
      // 95: iastore
      // 96: iinc 5 1
      // 99: goto 0b
      // 9c: aload 2
      // 9d: ifnull a8
      // a0: aload 4
      // a2: bipush 0
      // a3: aload 2
      // a4: invokevirtual java/lang/Integer.intValue ()I
      // a7: iastore
      // a8: aload 4
      // aa: invokestatic net/millida/vendor/webp/vp8/IDCT.idct4x4llm ([I)[[I
      // ad: astore 5
      // af: aload 3
      // b0: aload 5
      // b2: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setDiff ([[I)V
      // b5: return
   }

   public void drawDebug() {
      if (this.dest != null) {
         this.dest[0][0] = 128;
         this.dest[1][0] = 128;
         this.dest[2][0] = 128;
         this.dest[3][0] = 128;
         this.dest[0][0] = 128;
         this.dest[0][1] = 128;
         this.dest[0][2] = 128;
         this.dest[0][3] = 128;
      }
   }

   public void drawDebugH() {
      if (this.dest != null) {
         this.dest[0][0] = 0;
         this.dest[1][0] = 0;
         this.dest[2][0] = 0;
         this.dest[3][0] = 0;
      }
   }

   public void drawDebugV() {
      if (this.dest != null) {
         this.dest[0][0] = 0;
         this.dest[0][1] = 0;
         this.dest[0][2] = 0;
         this.dest[0][3] = 0;
      }
   }

   public SubBlock getAbove() {
      return this.above;
   }

   public String getDebugString() {
      String r = "";
      r = r + "  " + this.plane;
      if (this.getMacroBlock().getYMode() == 4 && this.plane == SubBlock.Plane.Y1) {
         r = r + "\n  " + Globals.getSubBlockModeAsString(this.mode);
      }

      return r;
   }

   public int[][] getDest() {
      return this.dest != null ? this.dest : new int[4][4];
   }

   public int[][] getDiff() {
      return this.diff;
   }

   public SubBlock getLeft() {
      return this.left;
   }

   public MacroBlock getMacroBlock() {
      return this.macroBlock;
   }

   public int[][] getMacroBlockPredict(int intra_mode) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: aload 0
      // 01: getfield net/millida/vendor/webp/vp8/SubBlock.dest [[I
      // 04: ifnull 0c
      // 07: aload 0
      // 08: getfield net/millida/vendor/webp/vp8/SubBlock.dest [[I
      // 0b: areturn
      // 0c: bipush 127
      // 0e: istore 2
      // 0f: iload 1
      // 10: bipush 2
      // 11: if_icmpne 18
      // 14: sipush 129
      // 17: istore 2
      // 18: bipush 4
      // 19: bipush 4
      // 1a: multianewarray 240 2
      // 1e: astore 3
      // 1f: bipush 0
      // 20: istore 4
      // 22: iload 4
      // 24: bipush 4
      // 25: if_icmpge 45
      // 28: bipush 0
      // 29: istore 5
      // 2b: iload 5
      // 2d: bipush 4
      // 2e: if_icmpge 3f
      // 31: aload 3
      // 32: iload 5
      // 34: aaload
      // 35: iload 4
      // 37: iload 2
      // 38: iastore
      // 39: iinc 5 1
      // 3c: goto 2b
      // 3f: iinc 4 1
      // 42: goto 22
      // 45: aload 3
      // 46: areturn
   }

   public int getMode() {
      return this.mode;
   }

   public SubBlock.Plane getPlane() {
      return this.plane;
   }

   public int[][] getPredict() {
      return this.predict != null ? this.predict : this.getPredict(0, false);
   }

   public int[][] getPredict(int intra_bmode, boolean left) {
      if (this.dest != null) {
         return this.dest;
      } else if (this.predict != null) {
         return this.predict;
      } else {
         int rv = 127;
         if ((intra_bmode == 1 || intra_bmode == 0 || intra_bmode == 2 || intra_bmode == 3 || intra_bmode == 6 || intra_bmode == 5 || intra_bmode == 8) && left
            )
          {
            rv = 129;
         }

         int[][] r = new int[4][4];

         for (int j = 0; j < 4; j++) {
            for (int i = 0; i < 4; i++) {
               r[i][j] = rv;
            }
         }

         return r;
      }
   }

   int[] getTokens() {
      return this.tokens;
   }

   public boolean hasNoZeroToken() {
      return this.hasNoZeroToken;
   }

   public boolean isDest() {
      return this.dest != null;
   }

   public void predict(VP8Frame frame) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: aload 0
      // 001: astore 2
      // 002: aload 1
      // 003: aload 2
      // 004: aload 2
      // 005: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPlane ()Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 008: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getAboveSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 00b: astore 3
      // 00c: aload 1
      // 00d: aload 2
      // 00e: aload 2
      // 00f: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPlane ()Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 012: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getLeftSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 015: astore 4
      // 017: bipush 4
      // 018: newarray 10
      // 01a: astore 5
      // 01c: bipush 4
      // 01d: newarray 10
      // 01f: astore 6
      // 021: aload 5
      // 023: bipush 0
      // 024: aload 3
      // 025: aload 2
      // 026: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 029: bipush 0
      // 02a: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 02d: bipush 0
      // 02e: aaload
      // 02f: bipush 3
      // 030: iaload
      // 031: iastore
      // 032: aload 5
      // 034: bipush 1
      // 035: aload 3
      // 036: aload 2
      // 037: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 03a: bipush 0
      // 03b: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 03e: bipush 1
      // 03f: aaload
      // 040: bipush 3
      // 041: iaload
      // 042: iastore
      // 043: aload 5
      // 045: bipush 2
      // 046: aload 3
      // 047: aload 2
      // 048: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 04b: bipush 0
      // 04c: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 04f: bipush 2
      // 050: aaload
      // 051: bipush 3
      // 052: iaload
      // 053: iastore
      // 054: aload 5
      // 056: bipush 3
      // 057: aload 3
      // 058: aload 2
      // 059: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 05c: bipush 0
      // 05d: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 060: bipush 3
      // 061: aaload
      // 062: bipush 3
      // 063: iaload
      // 064: iastore
      // 065: aload 6
      // 067: bipush 0
      // 068: aload 4
      // 06a: aload 2
      // 06b: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 06e: bipush 1
      // 06f: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 072: bipush 3
      // 073: aaload
      // 074: bipush 0
      // 075: iaload
      // 076: iastore
      // 077: aload 6
      // 079: bipush 1
      // 07a: aload 4
      // 07c: aload 2
      // 07d: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 080: bipush 1
      // 081: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 084: bipush 3
      // 085: aaload
      // 086: bipush 1
      // 087: iaload
      // 088: iastore
      // 089: aload 6
      // 08b: bipush 2
      // 08c: aload 4
      // 08e: aload 2
      // 08f: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 092: bipush 1
      // 093: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 096: bipush 3
      // 097: aaload
      // 098: bipush 2
      // 099: iaload
      // 09a: iastore
      // 09b: aload 6
      // 09d: bipush 3
      // 09e: aload 4
      // 0a0: aload 2
      // 0a1: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 0a4: bipush 1
      // 0a5: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 0a8: bipush 3
      // 0a9: aaload
      // 0aa: bipush 3
      // 0ab: iaload
      // 0ac: iastore
      // 0ad: aload 1
      // 0ae: aload 3
      // 0af: aload 2
      // 0b0: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPlane ()Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 0b3: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getLeftSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0b6: astore 7
      // 0b8: aload 4
      // 0ba: invokevirtual net/millida/vendor/webp/vp8/SubBlock.isDest ()Z
      // 0bd: ifne 0da
      // 0c0: aload 3
      // 0c1: invokevirtual net/millida/vendor/webp/vp8/SubBlock.isDest ()Z
      // 0c4: ifne 0da
      // 0c7: aload 7
      // 0c9: aload 2
      // 0ca: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 0cd: bipush 0
      // 0ce: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 0d1: bipush 3
      // 0d2: aaload
      // 0d3: bipush 3
      // 0d4: iaload
      // 0d5: istore 8
      // 0d7: goto 104
      // 0da: aload 3
      // 0db: invokevirtual net/millida/vendor/webp/vp8/SubBlock.isDest ()Z
      // 0de: ifne 0f4
      // 0e1: aload 7
      // 0e3: aload 2
      // 0e4: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 0e7: bipush 0
      // 0e8: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 0eb: bipush 3
      // 0ec: aaload
      // 0ed: bipush 3
      // 0ee: iaload
      // 0ef: istore 8
      // 0f1: goto 104
      // 0f4: aload 7
      // 0f6: aload 2
      // 0f7: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 0fa: bipush 1
      // 0fb: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 0fe: bipush 3
      // 0ff: aaload
      // 100: bipush 3
      // 101: iaload
      // 102: istore 8
      // 104: aload 1
      // 105: aload 2
      // 106: aload 2
      // 107: getfield net/millida/vendor/webp/vp8/SubBlock.plane Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 10a: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getAboveRightSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 10d: astore 9
      // 10f: bipush 4
      // 110: newarray 10
      // 112: astore 10
      // 114: aload 10
      // 116: bipush 0
      // 117: aload 9
      // 119: aload 2
      // 11a: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 11d: bipush 0
      // 11e: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 121: bipush 0
      // 122: aaload
      // 123: bipush 3
      // 124: iaload
      // 125: iastore
      // 126: aload 10
      // 128: bipush 1
      // 129: aload 9
      // 12b: aload 2
      // 12c: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 12f: bipush 0
      // 130: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 133: bipush 1
      // 134: aaload
      // 135: bipush 3
      // 136: iaload
      // 137: iastore
      // 138: aload 10
      // 13a: bipush 2
      // 13b: aload 9
      // 13d: aload 2
      // 13e: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 141: bipush 0
      // 142: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 145: bipush 2
      // 146: aaload
      // 147: bipush 3
      // 148: iaload
      // 149: iastore
      // 14a: aload 10
      // 14c: bipush 3
      // 14d: aload 9
      // 14f: aload 2
      // 150: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 153: bipush 0
      // 154: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 157: bipush 3
      // 158: aaload
      // 159: bipush 3
      // 15a: iaload
      // 15b: iastore
      // 15c: bipush 4
      // 15d: bipush 4
      // 15e: multianewarray 240 2
      // 162: astore 11
      // 164: aload 2
      // 165: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // 168: tableswitch 2310 0 9 56 145 225 370 515 763 1096 1463 1740 2099
      // 1a0: bipush 0
      // 1a1: istore 13
      // 1a3: bipush 0
      // 1a4: istore 14
      // 1a6: iload 14
      // 1a8: bipush 4
      // 1a9: if_icmpge 1c6
      // 1ac: iload 13
      // 1ae: aload 5
      // 1b0: iload 14
      // 1b2: iaload
      // 1b3: iadd
      // 1b4: istore 13
      // 1b6: iload 13
      // 1b8: aload 6
      // 1ba: iload 14
      // 1bc: iaload
      // 1bd: iadd
      // 1be: istore 13
      // 1c0: iinc 14 1
      // 1c3: goto 1a6
      // 1c6: iload 13
      // 1c8: bipush 4
      // 1c9: iadd
      // 1ca: bipush 3
      // 1cb: ishr
      // 1cc: istore 13
      // 1ce: bipush 0
      // 1cf: istore 14
      // 1d1: iload 14
      // 1d3: bipush 4
      // 1d4: if_icmpge 1f6
      // 1d7: bipush 0
      // 1d8: istore 15
      // 1da: iload 15
      // 1dc: bipush 4
      // 1dd: if_icmpge 1f0
      // 1e0: aload 11
      // 1e2: iload 15
      // 1e4: aaload
      // 1e5: iload 14
      // 1e7: iload 13
      // 1e9: iastore
      // 1ea: iinc 15 1
      // 1ed: goto 1da
      // 1f0: iinc 14 1
      // 1f3: goto 1d1
      // 1f6: goto a8d
      // 1f9: bipush 0
      // 1fa: istore 14
      // 1fc: iload 14
      // 1fe: bipush 4
      // 1ff: if_icmpge 246
      // 202: bipush 0
      // 203: istore 15
      // 205: iload 15
      // 207: bipush 4
      // 208: if_icmpge 240
      // 20b: aload 5
      // 20d: iload 15
      // 20f: iaload
      // 210: iload 8
      // 212: isub
      // 213: aload 6
      // 215: iload 14
      // 217: iaload
      // 218: iadd
      // 219: istore 16
      // 21b: iload 16
      // 21d: ifge 223
      // 220: bipush 0
      // 221: istore 16
      // 223: iload 16
      // 225: sipush 255
      // 228: if_icmple 230
      // 22b: sipush 255
      // 22e: istore 16
      // 230: aload 11
      // 232: iload 15
      // 234: aaload
      // 235: iload 14
      // 237: iload 16
      // 239: iastore
      // 23a: iinc 15 1
      // 23d: goto 205
      // 240: iinc 14 1
      // 243: goto 1fc
      // 246: goto a8d
      // 249: bipush 4
      // 24a: newarray 10
      // 24c: astore 14
      // 24e: aload 14
      // 250: bipush 0
      // 251: iload 8
      // 253: bipush 2
      // 254: aload 5
      // 256: bipush 0
      // 257: iaload
      // 258: imul
      // 259: iadd
      // 25a: aload 5
      // 25c: bipush 1
      // 25d: iaload
      // 25e: iadd
      // 25f: bipush 2
      // 260: iadd
      // 261: bipush 2
      // 262: ishr
      // 263: iastore
      // 264: aload 14
      // 266: bipush 1
      // 267: aload 5
      // 269: bipush 0
      // 26a: iaload
      // 26b: bipush 2
      // 26c: aload 5
      // 26e: bipush 1
      // 26f: iaload
      // 270: imul
      // 271: iadd
      // 272: aload 5
      // 274: bipush 2
      // 275: iaload
      // 276: iadd
      // 277: bipush 2
      // 278: iadd
      // 279: bipush 2
      // 27a: ishr
      // 27b: iastore
      // 27c: aload 14
      // 27e: bipush 2
      // 27f: aload 5
      // 281: bipush 1
      // 282: iaload
      // 283: bipush 2
      // 284: aload 5
      // 286: bipush 2
      // 287: iaload
      // 288: imul
      // 289: iadd
      // 28a: aload 5
      // 28c: bipush 3
      // 28d: iaload
      // 28e: iadd
      // 28f: bipush 2
      // 290: iadd
      // 291: bipush 2
      // 292: ishr
      // 293: iastore
      // 294: aload 14
      // 296: bipush 3
      // 297: aload 5
      // 299: bipush 2
      // 29a: iaload
      // 29b: bipush 2
      // 29c: aload 5
      // 29e: bipush 3
      // 29f: iaload
      // 2a0: imul
      // 2a1: iadd
      // 2a2: aload 10
      // 2a4: bipush 0
      // 2a5: iaload
      // 2a6: iadd
      // 2a7: bipush 2
      // 2a8: iadd
      // 2a9: bipush 2
      // 2aa: ishr
      // 2ab: iastore
      // 2ac: bipush 0
      // 2ad: istore 15
      // 2af: iload 15
      // 2b1: bipush 4
      // 2b2: if_icmpge 2d7
      // 2b5: bipush 0
      // 2b6: istore 16
      // 2b8: iload 16
      // 2ba: bipush 4
      // 2bb: if_icmpge 2d1
      // 2be: aload 11
      // 2c0: iload 16
      // 2c2: aaload
      // 2c3: iload 15
      // 2c5: aload 14
      // 2c7: iload 16
      // 2c9: iaload
      // 2ca: iastore
      // 2cb: iinc 16 1
      // 2ce: goto 2b8
      // 2d1: iinc 15 1
      // 2d4: goto 2af
      // 2d7: goto a8d
      // 2da: bipush 4
      // 2db: newarray 10
      // 2dd: astore 15
      // 2df: aload 15
      // 2e1: bipush 0
      // 2e2: iload 8
      // 2e4: bipush 2
      // 2e5: aload 6
      // 2e7: bipush 0
      // 2e8: iaload
      // 2e9: imul
      // 2ea: iadd
      // 2eb: aload 6
      // 2ed: bipush 1
      // 2ee: iaload
      // 2ef: iadd
      // 2f0: bipush 2
      // 2f1: iadd
      // 2f2: bipush 2
      // 2f3: ishr
      // 2f4: iastore
      // 2f5: aload 15
      // 2f7: bipush 1
      // 2f8: aload 6
      // 2fa: bipush 0
      // 2fb: iaload
      // 2fc: bipush 2
      // 2fd: aload 6
      // 2ff: bipush 1
      // 300: iaload
      // 301: imul
      // 302: iadd
      // 303: aload 6
      // 305: bipush 2
      // 306: iaload
      // 307: iadd
      // 308: bipush 2
      // 309: iadd
      // 30a: bipush 2
      // 30b: ishr
      // 30c: iastore
      // 30d: aload 15
      // 30f: bipush 2
      // 310: aload 6
      // 312: bipush 1
      // 313: iaload
      // 314: bipush 2
      // 315: aload 6
      // 317: bipush 2
      // 318: iaload
      // 319: imul
      // 31a: iadd
      // 31b: aload 6
      // 31d: bipush 3
      // 31e: iaload
      // 31f: iadd
      // 320: bipush 2
      // 321: iadd
      // 322: bipush 2
      // 323: ishr
      // 324: iastore
      // 325: aload 15
      // 327: bipush 3
      // 328: aload 6
      // 32a: bipush 2
      // 32b: iaload
      // 32c: bipush 2
      // 32d: aload 6
      // 32f: bipush 3
      // 330: iaload
      // 331: imul
      // 332: iadd
      // 333: aload 6
      // 335: bipush 3
      // 336: iaload
      // 337: iadd
      // 338: bipush 2
      // 339: iadd
      // 33a: bipush 2
      // 33b: ishr
      // 33c: iastore
      // 33d: bipush 0
      // 33e: istore 16
      // 340: iload 16
      // 342: bipush 4
      // 343: if_icmpge 368
      // 346: bipush 0
      // 347: istore 17
      // 349: iload 17
      // 34b: bipush 4
      // 34c: if_icmpge 362
      // 34f: aload 11
      // 351: iload 17
      // 353: aaload
      // 354: iload 16
      // 356: aload 15
      // 358: iload 16
      // 35a: iaload
      // 35b: iastore
      // 35c: iinc 17 1
      // 35f: goto 349
      // 362: iinc 16 1
      // 365: goto 340
      // 368: goto a8d
      // 36b: aload 11
      // 36d: bipush 0
      // 36e: aaload
      // 36f: bipush 0
      // 370: aload 5
      // 372: bipush 0
      // 373: iaload
      // 374: aload 5
      // 376: bipush 1
      // 377: iaload
      // 378: bipush 2
      // 379: imul
      // 37a: iadd
      // 37b: aload 5
      // 37d: bipush 2
      // 37e: iaload
      // 37f: iadd
      // 380: bipush 2
      // 381: iadd
      // 382: bipush 2
      // 383: ishr
      // 384: iastore
      // 385: aload 11
      // 387: bipush 1
      // 388: aaload
      // 389: bipush 0
      // 38a: aload 11
      // 38c: bipush 0
      // 38d: aaload
      // 38e: bipush 1
      // 38f: aload 5
      // 391: bipush 1
      // 392: iaload
      // 393: aload 5
      // 395: bipush 2
      // 396: iaload
      // 397: bipush 2
      // 398: imul
      // 399: iadd
      // 39a: aload 5
      // 39c: bipush 3
      // 39d: iaload
      // 39e: iadd
      // 39f: bipush 2
      // 3a0: iadd
      // 3a1: bipush 2
      // 3a2: ishr
      // 3a3: dup_x2
      // 3a4: iastore
      // 3a5: iastore
      // 3a6: aload 11
      // 3a8: bipush 2
      // 3a9: aaload
      // 3aa: bipush 0
      // 3ab: aload 11
      // 3ad: bipush 1
      // 3ae: aaload
      // 3af: bipush 1
      // 3b0: aload 11
      // 3b2: bipush 0
      // 3b3: aaload
      // 3b4: bipush 2
      // 3b5: aload 5
      // 3b7: bipush 2
      // 3b8: iaload
      // 3b9: aload 5
      // 3bb: bipush 3
      // 3bc: iaload
      // 3bd: bipush 2
      // 3be: imul
      // 3bf: iadd
      // 3c0: aload 10
      // 3c2: bipush 0
      // 3c3: iaload
      // 3c4: iadd
      // 3c5: bipush 2
      // 3c6: iadd
      // 3c7: bipush 2
      // 3c8: ishr
      // 3c9: dup_x2
      // 3ca: iastore
      // 3cb: dup_x2
      // 3cc: iastore
      // 3cd: iastore
      // 3ce: aload 11
      // 3d0: bipush 3
      // 3d1: aaload
      // 3d2: bipush 0
      // 3d3: aload 11
      // 3d5: bipush 2
      // 3d6: aaload
      // 3d7: bipush 1
      // 3d8: aload 11
      // 3da: bipush 1
      // 3db: aaload
      // 3dc: bipush 2
      // 3dd: aload 11
      // 3df: bipush 0
      // 3e0: aaload
      // 3e1: bipush 3
      // 3e2: aload 5
      // 3e4: bipush 3
      // 3e5: iaload
      // 3e6: aload 10
      // 3e8: bipush 0
      // 3e9: iaload
      // 3ea: bipush 2
      // 3eb: imul
      // 3ec: iadd
      // 3ed: aload 10
      // 3ef: bipush 1
      // 3f0: iaload
      // 3f1: iadd
      // 3f2: bipush 2
      // 3f3: iadd
      // 3f4: bipush 2
      // 3f5: ishr
      // 3f6: dup_x2
      // 3f7: iastore
      // 3f8: dup_x2
      // 3f9: iastore
      // 3fa: dup_x2
      // 3fb: iastore
      // 3fc: iastore
      // 3fd: aload 11
      // 3ff: bipush 3
      // 400: aaload
      // 401: bipush 1
      // 402: aload 11
      // 404: bipush 2
      // 405: aaload
      // 406: bipush 2
      // 407: aload 11
      // 409: bipush 1
      // 40a: aaload
      // 40b: bipush 3
      // 40c: aload 10
      // 40e: bipush 0
      // 40f: iaload
      // 410: aload 10
      // 412: bipush 1
      // 413: iaload
      // 414: bipush 2
      // 415: imul
      // 416: iadd
      // 417: aload 10
      // 419: bipush 2
      // 41a: iaload
      // 41b: iadd
      // 41c: bipush 2
      // 41d: iadd
      // 41e: bipush 2
      // 41f: ishr
      // 420: dup_x2
      // 421: iastore
      // 422: dup_x2
      // 423: iastore
      // 424: iastore
      // 425: aload 11
      // 427: bipush 3
      // 428: aaload
      // 429: bipush 2
      // 42a: aload 11
      // 42c: bipush 2
      // 42d: aaload
      // 42e: bipush 3
      // 42f: aload 10
      // 431: bipush 1
      // 432: iaload
      // 433: aload 10
      // 435: bipush 2
      // 436: iaload
      // 437: bipush 2
      // 438: imul
      // 439: iadd
      // 43a: aload 10
      // 43c: bipush 3
      // 43d: iaload
      // 43e: iadd
      // 43f: bipush 2
      // 440: iadd
      // 441: bipush 2
      // 442: ishr
      // 443: dup_x2
      // 444: iastore
      // 445: iastore
      // 446: aload 11
      // 448: bipush 3
      // 449: aaload
      // 44a: bipush 3
      // 44b: aload 10
      // 44d: bipush 2
      // 44e: iaload
      // 44f: aload 10
      // 451: bipush 3
      // 452: iaload
      // 453: bipush 2
      // 454: imul
      // 455: iadd
      // 456: aload 10
      // 458: bipush 3
      // 459: iaload
      // 45a: iadd
      // 45b: bipush 2
      // 45c: iadd
      // 45d: bipush 2
      // 45e: ishr
      // 45f: iastore
      // 460: goto a8d
      // 463: bipush 9
      // 465: newarray 10
      // 467: astore 12
      // 469: aload 12
      // 46b: bipush 0
      // 46c: aload 6
      // 46e: bipush 3
      // 46f: iaload
      // 470: iastore
      // 471: aload 12
      // 473: bipush 1
      // 474: aload 6
      // 476: bipush 2
      // 477: iaload
      // 478: iastore
      // 479: aload 12
      // 47b: bipush 2
      // 47c: aload 6
      // 47e: bipush 1
      // 47f: iaload
      // 480: iastore
      // 481: aload 12
      // 483: bipush 3
      // 484: aload 6
      // 486: bipush 0
      // 487: iaload
      // 488: iastore
      // 489: aload 12
      // 48b: bipush 4
      // 48c: iload 8
      // 48e: iastore
      // 48f: aload 12
      // 491: bipush 5
      // 492: aload 5
      // 494: bipush 0
      // 495: iaload
      // 496: iastore
      // 497: aload 12
      // 499: bipush 6
      // 49b: aload 5
      // 49d: bipush 1
      // 49e: iaload
      // 49f: iastore
      // 4a0: aload 12
      // 4a2: bipush 7
      // 4a4: aload 5
      // 4a6: bipush 2
      // 4a7: iaload
      // 4a8: iastore
      // 4a9: aload 12
      // 4ab: bipush 8
      // 4ad: aload 5
      // 4af: bipush 3
      // 4b0: iaload
      // 4b1: iastore
      // 4b2: aload 11
      // 4b4: bipush 0
      // 4b5: aaload
      // 4b6: bipush 3
      // 4b7: aload 12
      // 4b9: bipush 0
      // 4ba: iaload
      // 4bb: aload 12
      // 4bd: bipush 1
      // 4be: iaload
      // 4bf: bipush 2
      // 4c0: imul
      // 4c1: iadd
      // 4c2: aload 12
      // 4c4: bipush 2
      // 4c5: iaload
      // 4c6: iadd
      // 4c7: bipush 2
      // 4c8: iadd
      // 4c9: bipush 2
      // 4ca: ishr
      // 4cb: iastore
      // 4cc: aload 11
      // 4ce: bipush 1
      // 4cf: aaload
      // 4d0: bipush 3
      // 4d1: aload 11
      // 4d3: bipush 0
      // 4d4: aaload
      // 4d5: bipush 2
      // 4d6: aload 12
      // 4d8: bipush 1
      // 4d9: iaload
      // 4da: aload 12
      // 4dc: bipush 2
      // 4dd: iaload
      // 4de: bipush 2
      // 4df: imul
      // 4e0: iadd
      // 4e1: aload 12
      // 4e3: bipush 3
      // 4e4: iaload
      // 4e5: iadd
      // 4e6: bipush 2
      // 4e7: iadd
      // 4e8: bipush 2
      // 4e9: ishr
      // 4ea: dup_x2
      // 4eb: iastore
      // 4ec: iastore
      // 4ed: aload 11
      // 4ef: bipush 2
      // 4f0: aaload
      // 4f1: bipush 3
      // 4f2: aload 11
      // 4f4: bipush 1
      // 4f5: aaload
      // 4f6: bipush 2
      // 4f7: aload 11
      // 4f9: bipush 0
      // 4fa: aaload
      // 4fb: bipush 1
      // 4fc: aload 12
      // 4fe: bipush 2
      // 4ff: iaload
      // 500: aload 12
      // 502: bipush 3
      // 503: iaload
      // 504: bipush 2
      // 505: imul
      // 506: iadd
      // 507: aload 12
      // 509: bipush 4
      // 50a: iaload
      // 50b: iadd
      // 50c: bipush 2
      // 50d: iadd
      // 50e: bipush 2
      // 50f: ishr
      // 510: dup_x2
      // 511: iastore
      // 512: dup_x2
      // 513: iastore
      // 514: iastore
      // 515: aload 11
      // 517: bipush 3
      // 518: aaload
      // 519: bipush 3
      // 51a: aload 11
      // 51c: bipush 2
      // 51d: aaload
      // 51e: bipush 2
      // 51f: aload 11
      // 521: bipush 1
      // 522: aaload
      // 523: bipush 1
      // 524: aload 11
      // 526: bipush 0
      // 527: aaload
      // 528: bipush 0
      // 529: aload 12
      // 52b: bipush 3
      // 52c: iaload
      // 52d: aload 12
      // 52f: bipush 4
      // 530: iaload
      // 531: bipush 2
      // 532: imul
      // 533: iadd
      // 534: aload 12
      // 536: bipush 5
      // 537: iaload
      // 538: iadd
      // 539: bipush 2
      // 53a: iadd
      // 53b: bipush 2
      // 53c: ishr
      // 53d: dup_x2
      // 53e: iastore
      // 53f: dup_x2
      // 540: iastore
      // 541: dup_x2
      // 542: iastore
      // 543: iastore
      // 544: aload 11
      // 546: bipush 3
      // 547: aaload
      // 548: bipush 2
      // 549: aload 11
      // 54b: bipush 2
      // 54c: aaload
      // 54d: bipush 1
      // 54e: aload 11
      // 550: bipush 1
      // 551: aaload
      // 552: bipush 0
      // 553: aload 12
      // 555: bipush 4
      // 556: iaload
      // 557: aload 12
      // 559: bipush 5
      // 55a: iaload
      // 55b: bipush 2
      // 55c: imul
      // 55d: iadd
      // 55e: aload 12
      // 560: bipush 6
      // 562: iaload
      // 563: iadd
      // 564: bipush 2
      // 565: iadd
      // 566: bipush 2
      // 567: ishr
      // 568: dup_x2
      // 569: iastore
      // 56a: dup_x2
      // 56b: iastore
      // 56c: iastore
      // 56d: aload 11
      // 56f: bipush 3
      // 570: aaload
      // 571: bipush 1
      // 572: aload 11
      // 574: bipush 2
      // 575: aaload
      // 576: bipush 0
      // 577: aload 12
      // 579: bipush 5
      // 57a: iaload
      // 57b: aload 12
      // 57d: bipush 6
      // 57f: iaload
      // 580: bipush 2
      // 581: imul
      // 582: iadd
      // 583: aload 12
      // 585: bipush 7
      // 587: iaload
      // 588: iadd
      // 589: bipush 2
      // 58a: iadd
      // 58b: bipush 2
      // 58c: ishr
      // 58d: dup_x2
      // 58e: iastore
      // 58f: iastore
      // 590: aload 11
      // 592: bipush 3
      // 593: aaload
      // 594: bipush 0
      // 595: aload 12
      // 597: bipush 6
      // 599: iaload
      // 59a: aload 12
      // 59c: bipush 7
      // 59e: iaload
      // 59f: bipush 2
      // 5a0: imul
      // 5a1: iadd
      // 5a2: aload 12
      // 5a4: bipush 8
      // 5a6: iaload
      // 5a7: iadd
      // 5a8: bipush 2
      // 5a9: iadd
      // 5aa: bipush 2
      // 5ab: ishr
      // 5ac: iastore
      // 5ad: goto a8d
      // 5b0: bipush 9
      // 5b2: newarray 10
      // 5b4: astore 12
      // 5b6: aload 12
      // 5b8: bipush 0
      // 5b9: aload 6
      // 5bb: bipush 3
      // 5bc: iaload
      // 5bd: iastore
      // 5be: aload 12
      // 5c0: bipush 1
      // 5c1: aload 6
      // 5c3: bipush 2
      // 5c4: iaload
      // 5c5: iastore
      // 5c6: aload 12
      // 5c8: bipush 2
      // 5c9: aload 6
      // 5cb: bipush 1
      // 5cc: iaload
      // 5cd: iastore
      // 5ce: aload 12
      // 5d0: bipush 3
      // 5d1: aload 6
      // 5d3: bipush 0
      // 5d4: iaload
      // 5d5: iastore
      // 5d6: aload 12
      // 5d8: bipush 4
      // 5d9: iload 8
      // 5db: iastore
      // 5dc: aload 12
      // 5de: bipush 5
      // 5df: aload 5
      // 5e1: bipush 0
      // 5e2: iaload
      // 5e3: iastore
      // 5e4: aload 12
      // 5e6: bipush 6
      // 5e8: aload 5
      // 5ea: bipush 1
      // 5eb: iaload
      // 5ec: iastore
      // 5ed: aload 12
      // 5ef: bipush 7
      // 5f1: aload 5
      // 5f3: bipush 2
      // 5f4: iaload
      // 5f5: iastore
      // 5f6: aload 12
      // 5f8: bipush 8
      // 5fa: aload 5
      // 5fc: bipush 3
      // 5fd: iaload
      // 5fe: iastore
      // 5ff: aload 11
      // 601: bipush 0
      // 602: aaload
      // 603: bipush 3
      // 604: aload 12
      // 606: bipush 1
      // 607: iaload
      // 608: aload 12
      // 60a: bipush 2
      // 60b: iaload
      // 60c: bipush 2
      // 60d: imul
      // 60e: iadd
      // 60f: aload 12
      // 611: bipush 3
      // 612: iaload
      // 613: iadd
      // 614: bipush 2
      // 615: iadd
      // 616: bipush 2
      // 617: ishr
      // 618: iastore
      // 619: aload 11
      // 61b: bipush 0
      // 61c: aaload
      // 61d: bipush 2
      // 61e: aload 12
      // 620: bipush 2
      // 621: iaload
      // 622: aload 12
      // 624: bipush 3
      // 625: iaload
      // 626: bipush 2
      // 627: imul
      // 628: iadd
      // 629: aload 12
      // 62b: bipush 4
      // 62c: iaload
      // 62d: iadd
      // 62e: bipush 2
      // 62f: iadd
      // 630: bipush 2
      // 631: ishr
      // 632: iastore
      // 633: aload 11
      // 635: bipush 1
      // 636: aaload
      // 637: bipush 3
      // 638: aload 11
      // 63a: bipush 0
      // 63b: aaload
      // 63c: bipush 1
      // 63d: aload 12
      // 63f: bipush 3
      // 640: iaload
      // 641: aload 12
      // 643: bipush 4
      // 644: iaload
      // 645: bipush 2
      // 646: imul
      // 647: iadd
      // 648: aload 12
      // 64a: bipush 5
      // 64b: iaload
      // 64c: iadd
      // 64d: bipush 2
      // 64e: iadd
      // 64f: bipush 2
      // 650: ishr
      // 651: dup_x2
      // 652: iastore
      // 653: iastore
      // 654: aload 11
      // 656: bipush 1
      // 657: aaload
      // 658: bipush 2
      // 659: aload 11
      // 65b: bipush 0
      // 65c: aaload
      // 65d: bipush 0
      // 65e: aload 12
      // 660: bipush 4
      // 661: iaload
      // 662: aload 12
      // 664: bipush 5
      // 665: iaload
      // 666: iadd
      // 667: bipush 1
      // 668: iadd
      // 669: bipush 1
      // 66a: ishr
      // 66b: dup_x2
      // 66c: iastore
      // 66d: iastore
      // 66e: aload 11
      // 670: bipush 2
      // 671: aaload
      // 672: bipush 3
      // 673: aload 11
      // 675: bipush 1
      // 676: aaload
      // 677: bipush 1
      // 678: aload 12
      // 67a: bipush 4
      // 67b: iaload
      // 67c: aload 12
      // 67e: bipush 5
      // 67f: iaload
      // 680: bipush 2
      // 681: imul
      // 682: iadd
      // 683: aload 12
      // 685: bipush 6
      // 687: iaload
      // 688: iadd
      // 689: bipush 2
      // 68a: iadd
      // 68b: bipush 2
      // 68c: ishr
      // 68d: dup_x2
      // 68e: iastore
      // 68f: iastore
      // 690: aload 11
      // 692: bipush 2
      // 693: aaload
      // 694: bipush 2
      // 695: aload 11
      // 697: bipush 1
      // 698: aaload
      // 699: bipush 0
      // 69a: aload 12
      // 69c: bipush 5
      // 69d: iaload
      // 69e: aload 12
      // 6a0: bipush 6
      // 6a2: iaload
      // 6a3: iadd
      // 6a4: bipush 1
      // 6a5: iadd
      // 6a6: bipush 1
      // 6a7: ishr
      // 6a8: dup_x2
      // 6a9: iastore
      // 6aa: iastore
      // 6ab: aload 11
      // 6ad: bipush 3
      // 6ae: aaload
      // 6af: bipush 3
      // 6b0: aload 11
      // 6b2: bipush 2
      // 6b3: aaload
      // 6b4: bipush 1
      // 6b5: aload 12
      // 6b7: bipush 5
      // 6b8: iaload
      // 6b9: aload 12
      // 6bb: bipush 6
      // 6bd: iaload
      // 6be: bipush 2
      // 6bf: imul
      // 6c0: iadd
      // 6c1: aload 12
      // 6c3: bipush 7
      // 6c5: iaload
      // 6c6: iadd
      // 6c7: bipush 2
      // 6c8: iadd
      // 6c9: bipush 2
      // 6ca: ishr
      // 6cb: dup_x2
      // 6cc: iastore
      // 6cd: iastore
      // 6ce: aload 11
      // 6d0: bipush 3
      // 6d1: aaload
      // 6d2: bipush 2
      // 6d3: aload 11
      // 6d5: bipush 2
      // 6d6: aaload
      // 6d7: bipush 0
      // 6d8: aload 12
      // 6da: bipush 6
      // 6dc: iaload
      // 6dd: aload 12
      // 6df: bipush 7
      // 6e1: iaload
      // 6e2: iadd
      // 6e3: bipush 1
      // 6e4: iadd
      // 6e5: bipush 1
      // 6e6: ishr
      // 6e7: dup_x2
      // 6e8: iastore
      // 6e9: iastore
      // 6ea: aload 11
      // 6ec: bipush 3
      // 6ed: aaload
      // 6ee: bipush 1
      // 6ef: aload 12
      // 6f1: bipush 6
      // 6f3: iaload
      // 6f4: aload 12
      // 6f6: bipush 7
      // 6f8: iaload
      // 6f9: bipush 2
      // 6fa: imul
      // 6fb: iadd
      // 6fc: aload 12
      // 6fe: bipush 8
      // 700: iaload
      // 701: iadd
      // 702: bipush 2
      // 703: iadd
      // 704: bipush 2
      // 705: ishr
      // 706: iastore
      // 707: aload 11
      // 709: bipush 3
      // 70a: aaload
      // 70b: bipush 0
      // 70c: aload 12
      // 70e: bipush 7
      // 710: iaload
      // 711: aload 12
      // 713: bipush 8
      // 715: iaload
      // 716: iadd
      // 717: bipush 1
      // 718: iadd
      // 719: bipush 1
      // 71a: ishr
      // 71b: iastore
      // 71c: goto a8d
      // 71f: aload 11
      // 721: bipush 0
      // 722: aaload
      // 723: bipush 0
      // 724: aload 5
      // 726: bipush 0
      // 727: iaload
      // 728: aload 5
      // 72a: bipush 1
      // 72b: iaload
      // 72c: iadd
      // 72d: bipush 1
      // 72e: iadd
      // 72f: bipush 1
      // 730: ishr
      // 731: iastore
      // 732: aload 11
      // 734: bipush 0
      // 735: aaload
      // 736: bipush 1
      // 737: aload 5
      // 739: bipush 0
      // 73a: iaload
      // 73b: aload 5
      // 73d: bipush 1
      // 73e: iaload
      // 73f: bipush 2
      // 740: imul
      // 741: iadd
      // 742: aload 5
      // 744: bipush 2
      // 745: iaload
      // 746: iadd
      // 747: bipush 2
      // 748: iadd
      // 749: bipush 2
      // 74a: ishr
      // 74b: iastore
      // 74c: aload 11
      // 74e: bipush 0
      // 74f: aaload
      // 750: bipush 2
      // 751: aload 11
      // 753: bipush 1
      // 754: aaload
      // 755: bipush 0
      // 756: aload 5
      // 758: bipush 1
      // 759: iaload
      // 75a: aload 5
      // 75c: bipush 2
      // 75d: iaload
      // 75e: iadd
      // 75f: bipush 1
      // 760: iadd
      // 761: bipush 1
      // 762: ishr
      // 763: dup_x2
      // 764: iastore
      // 765: iastore
      // 766: aload 11
      // 768: bipush 1
      // 769: aaload
      // 76a: bipush 1
      // 76b: aload 11
      // 76d: bipush 0
      // 76e: aaload
      // 76f: bipush 3
      // 770: aload 5
      // 772: bipush 1
      // 773: iaload
      // 774: aload 5
      // 776: bipush 2
      // 777: iaload
      // 778: bipush 2
      // 779: imul
      // 77a: iadd
      // 77b: aload 5
      // 77d: bipush 3
      // 77e: iaload
      // 77f: iadd
      // 780: bipush 2
      // 781: iadd
      // 782: bipush 2
      // 783: ishr
      // 784: dup_x2
      // 785: iastore
      // 786: iastore
      // 787: aload 11
      // 789: bipush 1
      // 78a: aaload
      // 78b: bipush 2
      // 78c: aload 11
      // 78e: bipush 2
      // 78f: aaload
      // 790: bipush 0
      // 791: aload 5
      // 793: bipush 2
      // 794: iaload
      // 795: aload 5
      // 797: bipush 3
      // 798: iaload
      // 799: iadd
      // 79a: bipush 1
      // 79b: iadd
      // 79c: bipush 1
      // 79d: ishr
      // 79e: dup_x2
      // 79f: iastore
      // 7a0: iastore
      // 7a1: aload 11
      // 7a3: bipush 1
      // 7a4: aaload
      // 7a5: bipush 3
      // 7a6: aload 11
      // 7a8: bipush 2
      // 7a9: aaload
      // 7aa: bipush 1
      // 7ab: aload 5
      // 7ad: bipush 2
      // 7ae: iaload
      // 7af: aload 5
      // 7b1: bipush 3
      // 7b2: iaload
      // 7b3: bipush 2
      // 7b4: imul
      // 7b5: iadd
      // 7b6: aload 10
      // 7b8: bipush 0
      // 7b9: iaload
      // 7ba: iadd
      // 7bb: bipush 2
      // 7bc: iadd
      // 7bd: bipush 2
      // 7be: ishr
      // 7bf: dup_x2
      // 7c0: iastore
      // 7c1: iastore
      // 7c2: aload 11
      // 7c4: bipush 3
      // 7c5: aaload
      // 7c6: bipush 0
      // 7c7: aload 11
      // 7c9: bipush 2
      // 7ca: aaload
      // 7cb: bipush 2
      // 7cc: aload 5
      // 7ce: bipush 3
      // 7cf: iaload
      // 7d0: aload 10
      // 7d2: bipush 0
      // 7d3: iaload
      // 7d4: iadd
      // 7d5: bipush 1
      // 7d6: iadd
      // 7d7: bipush 1
      // 7d8: ishr
      // 7d9: dup_x2
      // 7da: iastore
      // 7db: iastore
      // 7dc: aload 11
      // 7de: bipush 3
      // 7df: aaload
      // 7e0: bipush 1
      // 7e1: aload 11
      // 7e3: bipush 2
      // 7e4: aaload
      // 7e5: bipush 3
      // 7e6: aload 5
      // 7e8: bipush 3
      // 7e9: iaload
      // 7ea: aload 10
      // 7ec: bipush 0
      // 7ed: iaload
      // 7ee: bipush 2
      // 7ef: imul
      // 7f0: iadd
      // 7f1: aload 10
      // 7f3: bipush 1
      // 7f4: iaload
      // 7f5: iadd
      // 7f6: bipush 2
      // 7f7: iadd
      // 7f8: bipush 2
      // 7f9: ishr
      // 7fa: dup_x2
      // 7fb: iastore
      // 7fc: iastore
      // 7fd: aload 11
      // 7ff: bipush 3
      // 800: aaload
      // 801: bipush 2
      // 802: aload 10
      // 804: bipush 0
      // 805: iaload
      // 806: aload 10
      // 808: bipush 1
      // 809: iaload
      // 80a: bipush 2
      // 80b: imul
      // 80c: iadd
      // 80d: aload 10
      // 80f: bipush 2
      // 810: iaload
      // 811: iadd
      // 812: bipush 2
      // 813: iadd
      // 814: bipush 2
      // 815: ishr
      // 816: iastore
      // 817: aload 11
      // 819: bipush 3
      // 81a: aaload
      // 81b: bipush 3
      // 81c: aload 10
      // 81e: bipush 1
      // 81f: iaload
      // 820: aload 10
      // 822: bipush 2
      // 823: iaload
      // 824: bipush 2
      // 825: imul
      // 826: iadd
      // 827: aload 10
      // 829: bipush 3
      // 82a: iaload
      // 82b: iadd
      // 82c: bipush 2
      // 82d: iadd
      // 82e: bipush 2
      // 82f: ishr
      // 830: iastore
      // 831: goto a8d
      // 834: bipush 9
      // 836: newarray 10
      // 838: astore 12
      // 83a: aload 12
      // 83c: bipush 0
      // 83d: aload 6
      // 83f: bipush 3
      // 840: iaload
      // 841: iastore
      // 842: aload 12
      // 844: bipush 1
      // 845: aload 6
      // 847: bipush 2
      // 848: iaload
      // 849: iastore
      // 84a: aload 12
      // 84c: bipush 2
      // 84d: aload 6
      // 84f: bipush 1
      // 850: iaload
      // 851: iastore
      // 852: aload 12
      // 854: bipush 3
      // 855: aload 6
      // 857: bipush 0
      // 858: iaload
      // 859: iastore
      // 85a: aload 12
      // 85c: bipush 4
      // 85d: iload 8
      // 85f: iastore
      // 860: aload 12
      // 862: bipush 5
      // 863: aload 5
      // 865: bipush 0
      // 866: iaload
      // 867: iastore
      // 868: aload 12
      // 86a: bipush 6
      // 86c: aload 5
      // 86e: bipush 1
      // 86f: iaload
      // 870: iastore
      // 871: aload 12
      // 873: bipush 7
      // 875: aload 5
      // 877: bipush 2
      // 878: iaload
      // 879: iastore
      // 87a: aload 12
      // 87c: bipush 8
      // 87e: aload 5
      // 880: bipush 3
      // 881: iaload
      // 882: iastore
      // 883: aload 11
      // 885: bipush 0
      // 886: aaload
      // 887: bipush 3
      // 888: aload 12
      // 88a: bipush 0
      // 88b: iaload
      // 88c: aload 12
      // 88e: bipush 1
      // 88f: iaload
      // 890: iadd
      // 891: bipush 1
      // 892: iadd
      // 893: bipush 1
      // 894: ishr
      // 895: iastore
      // 896: aload 11
      // 898: bipush 1
      // 899: aaload
      // 89a: bipush 3
      // 89b: aload 12
      // 89d: bipush 0
      // 89e: iaload
      // 89f: aload 12
      // 8a1: bipush 1
      // 8a2: iaload
      // 8a3: bipush 2
      // 8a4: imul
      // 8a5: iadd
      // 8a6: aload 12
      // 8a8: bipush 2
      // 8a9: iaload
      // 8aa: iadd
      // 8ab: bipush 2
      // 8ac: iadd
      // 8ad: bipush 2
      // 8ae: ishr
      // 8af: iastore
      // 8b0: aload 11
      // 8b2: bipush 0
      // 8b3: aaload
      // 8b4: bipush 2
      // 8b5: aload 11
      // 8b7: bipush 2
      // 8b8: aaload
      // 8b9: bipush 3
      // 8ba: aload 12
      // 8bc: bipush 1
      // 8bd: iaload
      // 8be: aload 12
      // 8c0: bipush 2
      // 8c1: iaload
      // 8c2: iadd
      // 8c3: bipush 1
      // 8c4: iadd
      // 8c5: bipush 1
      // 8c6: ishr
      // 8c7: dup_x2
      // 8c8: iastore
      // 8c9: iastore
      // 8ca: aload 11
      // 8cc: bipush 1
      // 8cd: aaload
      // 8ce: bipush 2
      // 8cf: aload 11
      // 8d1: bipush 3
      // 8d2: aaload
      // 8d3: bipush 3
      // 8d4: aload 12
      // 8d6: bipush 1
      // 8d7: iaload
      // 8d8: aload 12
      // 8da: bipush 2
      // 8db: iaload
      // 8dc: bipush 2
      // 8dd: imul
      // 8de: iadd
      // 8df: aload 12
      // 8e1: bipush 3
      // 8e2: iaload
      // 8e3: iadd
      // 8e4: bipush 2
      // 8e5: iadd
      // 8e6: bipush 2
      // 8e7: ishr
      // 8e8: dup_x2
      // 8e9: iastore
      // 8ea: iastore
      // 8eb: aload 11
      // 8ed: bipush 2
      // 8ee: aaload
      // 8ef: bipush 2
      // 8f0: aload 11
      // 8f2: bipush 0
      // 8f3: aaload
      // 8f4: bipush 1
      // 8f5: aload 12
      // 8f7: bipush 2
      // 8f8: iaload
      // 8f9: aload 12
      // 8fb: bipush 3
      // 8fc: iaload
      // 8fd: iadd
      // 8fe: bipush 1
      // 8ff: iadd
      // 900: bipush 1
      // 901: ishr
      // 902: dup_x2
      // 903: iastore
      // 904: iastore
      // 905: aload 11
      // 907: bipush 3
      // 908: aaload
      // 909: bipush 2
      // 90a: aload 11
      // 90c: bipush 1
      // 90d: aaload
      // 90e: bipush 1
      // 90f: aload 12
      // 911: bipush 2
      // 912: iaload
      // 913: aload 12
      // 915: bipush 3
      // 916: iaload
      // 917: bipush 2
      // 918: imul
      // 919: iadd
      // 91a: aload 12
      // 91c: bipush 4
      // 91d: iaload
      // 91e: iadd
      // 91f: bipush 2
      // 920: iadd
      // 921: bipush 2
      // 922: ishr
      // 923: dup_x2
      // 924: iastore
      // 925: iastore
      // 926: aload 11
      // 928: bipush 2
      // 929: aaload
      // 92a: bipush 1
      // 92b: aload 11
      // 92d: bipush 0
      // 92e: aaload
      // 92f: bipush 0
      // 930: aload 12
      // 932: bipush 3
      // 933: iaload
      // 934: aload 12
      // 936: bipush 4
      // 937: iaload
      // 938: iadd
      // 939: bipush 1
      // 93a: iadd
      // 93b: bipush 1
      // 93c: ishr
      // 93d: dup_x2
      // 93e: iastore
      // 93f: iastore
      // 940: aload 11
      // 942: bipush 3
      // 943: aaload
      // 944: bipush 1
      // 945: aload 11
      // 947: bipush 1
      // 948: aaload
      // 949: bipush 0
      // 94a: aload 12
      // 94c: bipush 3
      // 94d: iaload
      // 94e: aload 12
      // 950: bipush 4
      // 951: iaload
      // 952: bipush 2
      // 953: imul
      // 954: iadd
      // 955: aload 12
      // 957: bipush 5
      // 958: iaload
      // 959: iadd
      // 95a: bipush 2
      // 95b: iadd
      // 95c: bipush 2
      // 95d: ishr
      // 95e: dup_x2
      // 95f: iastore
      // 960: iastore
      // 961: aload 11
      // 963: bipush 2
      // 964: aaload
      // 965: bipush 0
      // 966: aload 12
      // 968: bipush 4
      // 969: iaload
      // 96a: aload 12
      // 96c: bipush 5
      // 96d: iaload
      // 96e: bipush 2
      // 96f: imul
      // 970: iadd
      // 971: aload 12
      // 973: bipush 6
      // 975: iaload
      // 976: iadd
      // 977: bipush 2
      // 978: iadd
      // 979: bipush 2
      // 97a: ishr
      // 97b: iastore
      // 97c: aload 11
      // 97e: bipush 3
      // 97f: aaload
      // 980: bipush 0
      // 981: aload 12
      // 983: bipush 5
      // 984: iaload
      // 985: aload 12
      // 987: bipush 6
      // 989: iaload
      // 98a: bipush 2
      // 98b: imul
      // 98c: iadd
      // 98d: aload 12
      // 98f: bipush 7
      // 991: iaload
      // 992: iadd
      // 993: bipush 2
      // 994: iadd
      // 995: bipush 2
      // 996: ishr
      // 997: iastore
      // 998: goto a8d
      // 99b: aload 11
      // 99d: bipush 0
      // 99e: aaload
      // 99f: bipush 0
      // 9a0: aload 6
      // 9a2: bipush 0
      // 9a3: iaload
      // 9a4: aload 6
      // 9a6: bipush 1
      // 9a7: iaload
      // 9a8: iadd
      // 9a9: bipush 1
      // 9aa: iadd
      // 9ab: bipush 1
      // 9ac: ishr
      // 9ad: iastore
      // 9ae: aload 11
      // 9b0: bipush 1
      // 9b1: aaload
      // 9b2: bipush 0
      // 9b3: aload 6
      // 9b5: bipush 0
      // 9b6: iaload
      // 9b7: aload 6
      // 9b9: bipush 1
      // 9ba: iaload
      // 9bb: bipush 2
      // 9bc: imul
      // 9bd: iadd
      // 9be: aload 6
      // 9c0: bipush 2
      // 9c1: iaload
      // 9c2: iadd
      // 9c3: bipush 2
      // 9c4: iadd
      // 9c5: bipush 2
      // 9c6: ishr
      // 9c7: iastore
      // 9c8: aload 11
      // 9ca: bipush 2
      // 9cb: aaload
      // 9cc: bipush 0
      // 9cd: aload 11
      // 9cf: bipush 0
      // 9d0: aaload
      // 9d1: bipush 1
      // 9d2: aload 6
      // 9d4: bipush 1
      // 9d5: iaload
      // 9d6: aload 6
      // 9d8: bipush 2
      // 9d9: iaload
      // 9da: iadd
      // 9db: bipush 1
      // 9dc: iadd
      // 9dd: bipush 1
      // 9de: ishr
      // 9df: dup_x2
      // 9e0: iastore
      // 9e1: iastore
      // 9e2: aload 11
      // 9e4: bipush 3
      // 9e5: aaload
      // 9e6: bipush 0
      // 9e7: aload 11
      // 9e9: bipush 1
      // 9ea: aaload
      // 9eb: bipush 1
      // 9ec: aload 6
      // 9ee: bipush 1
      // 9ef: iaload
      // 9f0: aload 6
      // 9f2: bipush 2
      // 9f3: iaload
      // 9f4: bipush 2
      // 9f5: imul
      // 9f6: iadd
      // 9f7: aload 6
      // 9f9: bipush 3
      // 9fa: iaload
      // 9fb: iadd
      // 9fc: bipush 2
      // 9fd: iadd
      // 9fe: bipush 2
      // 9ff: ishr
      // a00: dup_x2
      // a01: iastore
      // a02: iastore
      // a03: aload 11
      // a05: bipush 2
      // a06: aaload
      // a07: bipush 1
      // a08: aload 11
      // a0a: bipush 0
      // a0b: aaload
      // a0c: bipush 2
      // a0d: aload 6
      // a0f: bipush 2
      // a10: iaload
      // a11: aload 6
      // a13: bipush 3
      // a14: iaload
      // a15: iadd
      // a16: bipush 1
      // a17: iadd
      // a18: bipush 1
      // a19: ishr
      // a1a: dup_x2
      // a1b: iastore
      // a1c: iastore
      // a1d: aload 11
      // a1f: bipush 3
      // a20: aaload
      // a21: bipush 1
      // a22: aload 11
      // a24: bipush 1
      // a25: aaload
      // a26: bipush 2
      // a27: aload 6
      // a29: bipush 2
      // a2a: iaload
      // a2b: aload 6
      // a2d: bipush 3
      // a2e: iaload
      // a2f: bipush 2
      // a30: imul
      // a31: iadd
      // a32: aload 6
      // a34: bipush 3
      // a35: iaload
      // a36: iadd
      // a37: bipush 2
      // a38: iadd
      // a39: bipush 2
      // a3a: ishr
      // a3b: dup_x2
      // a3c: iastore
      // a3d: iastore
      // a3e: aload 11
      // a40: bipush 2
      // a41: aaload
      // a42: bipush 2
      // a43: aload 11
      // a45: bipush 3
      // a46: aaload
      // a47: bipush 2
      // a48: aload 11
      // a4a: bipush 0
      // a4b: aaload
      // a4c: bipush 3
      // a4d: aload 11
      // a4f: bipush 1
      // a50: aaload
      // a51: bipush 3
      // a52: aload 11
      // a54: bipush 2
      // a55: aaload
      // a56: bipush 3
      // a57: aload 11
      // a59: bipush 3
      // a5a: aaload
      // a5b: bipush 3
      // a5c: aload 6
      // a5e: bipush 3
      // a5f: iaload
      // a60: dup_x2
      // a61: iastore
      // a62: dup_x2
      // a63: iastore
      // a64: dup_x2
      // a65: iastore
      // a66: dup_x2
      // a67: iastore
      // a68: dup_x2
      // a69: iastore
      // a6a: iastore
      // a6b: goto a8d
      // a6e: new java/lang/AssertionError
      // a71: dup
      // a72: new java/lang/StringBuilder
      // a75: dup
      // a76: invokespecial java/lang/StringBuilder.<init> ()V
      // a79: ldc_w "TODO mode: "
      // a7c: invokevirtual java/lang/StringBuilder.append (Ljava/lang/String;)Ljava/lang/StringBuilder;
      // a7f: aload 2
      // a80: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMode ()I
      // a83: invokevirtual java/lang/StringBuilder.append (I)Ljava/lang/StringBuilder;
      // a86: invokevirtual java/lang/StringBuilder.toString ()Ljava/lang/String;
      // a89: invokespecial java/lang/AssertionError.<init> (Ljava/lang/Object;)V
      // a8c: athrow
      // a8d: aload 2
      // a8e: aload 11
      // a90: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setPredict ([[I)V
      // a93: return
   }

   public void reconstruct() {
      int[][] p = this.getPredict(1, false);
      int[][] dest = new int[4][4];
      int[][] diff = this.getDiff();

      for (int r = 0; r < 4; r++) {
         for (int c = 0; c < 4; c++) {
            int a = diff[r][c] + p[r][c];
            if (a < 0) {
               a = 0;
            }

            if (a > 255) {
               a = 255;
            }

            dest[r][c] = a;
         }
      }

      this.setDest(dest);
      if (!this.getMacroBlock().isKeepDebugInfo()) {
         this.diff = null;
         this.predict = null;
         this.tokens = null;
      }
   }

   public void setDest(int[][] dest) {
      this.dest = dest;
   }

   public void setDiff(int[][] diff) {
      this.diff = diff;
   }

   public void setMode(int mode) {
      this.mode = mode;
   }

   public void setPixel(int x, int y, int p) {
      if (this.dest == null) {
         this.dest = new int[4][4];
      }

      this.dest[x][y] = p;
   }

   public void setPredict(int[][] predict) {
      this.predict = predict;
   }

   @Override
   public String toString() {
      String r = "[";

      for (int x = 0; x < 16; x++) {
         r = r + this.tokens[x] + " ";
      }

      return r + "]";
   }

   public static enum Plane {
      U,
      V,
      Y1,
      Y2;
   }
}
