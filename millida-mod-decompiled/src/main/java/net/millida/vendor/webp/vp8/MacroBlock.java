package net.millida.vendor.webp.vp8;

import java.io.IOException;

final class MacroBlock {
   private int filterLevel;
   private final boolean keepDebugInfo;
   private int segmentId;
   private int skipCoeff;
   private boolean skipInnerLoopFilter;
   final SubBlock[][] uSubBlocks;
   private int uVFilterLevel;
   private int uvMode;
   final SubBlock[][] vSubBlocks;
   private final int x;
   private final int y;
   final SubBlock y2SubBlock;
   private int yMode;
   final SubBlock[][] ySubBlocks;

   MacroBlock(int x, int y, boolean keepDebugInfo) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: aload 0
      // 001: invokespecial java/lang/Object.<init> ()V
      // 004: aload 0
      // 005: iload 1
      // 006: bipush 1
      // 007: isub
      // 008: putfield net/millida/vendor/webp/vp8/MacroBlock.x I
      // 00b: aload 0
      // 00c: iload 2
      // 00d: bipush 1
      // 00e: isub
      // 00f: putfield net/millida/vendor/webp/vp8/MacroBlock.y I
      // 012: aload 0
      // 013: iload 3
      // 014: putfield net/millida/vendor/webp/vp8/MacroBlock.keepDebugInfo Z
      // 017: aload 0
      // 018: bipush 4
      // 019: bipush 4
      // 01a: multianewarray 42 2
      // 01e: putfield net/millida/vendor/webp/vp8/MacroBlock.ySubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 021: aload 0
      // 022: bipush 2
      // 023: bipush 2
      // 024: multianewarray 42 2
      // 028: putfield net/millida/vendor/webp/vp8/MacroBlock.uSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 02b: aload 0
      // 02c: bipush 2
      // 02d: bipush 2
      // 02e: multianewarray 42 2
      // 032: putfield net/millida/vendor/webp/vp8/MacroBlock.vSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 035: bipush 0
      // 036: istore 6
      // 038: iload 6
      // 03a: bipush 4
      // 03b: if_icmpge 098
      // 03e: bipush 0
      // 03f: istore 7
      // 041: iload 7
      // 043: bipush 4
      // 044: if_icmpge 092
      // 047: aconst_null
      // 048: astore 5
      // 04a: aconst_null
      // 04b: astore 4
      // 04d: iload 7
      // 04f: ifle 060
      // 052: aload 0
      // 053: getfield net/millida/vendor/webp/vp8/MacroBlock.ySubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 056: iload 7
      // 058: bipush 1
      // 059: isub
      // 05a: aaload
      // 05b: iload 6
      // 05d: aaload
      // 05e: astore 5
      // 060: iload 6
      // 062: ifle 073
      // 065: aload 0
      // 066: getfield net/millida/vendor/webp/vp8/MacroBlock.ySubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 069: iload 7
      // 06b: aaload
      // 06c: iload 6
      // 06e: bipush 1
      // 06f: isub
      // 070: aaload
      // 071: astore 4
      // 073: aload 0
      // 074: getfield net/millida/vendor/webp/vp8/MacroBlock.ySubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 077: iload 7
      // 079: aaload
      // 07a: iload 6
      // 07c: new net/millida/vendor/webp/vp8/SubBlock
      // 07f: dup
      // 080: aload 0
      // 081: aload 4
      // 083: aload 5
      // 085: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 088: invokespecial net/millida/vendor/webp/vp8/SubBlock.<init> (Lnet/millida/vendor/webp/vp8/MacroBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)V
      // 08b: aastore
      // 08c: iinc 7 1
      // 08f: goto 041
      // 092: iinc 6 1
      // 095: goto 038
      // 098: bipush 0
      // 099: istore 6
      // 09b: iload 6
      // 09d: bipush 2
      // 09e: if_icmpge 0fb
      // 0a1: bipush 0
      // 0a2: istore 7
      // 0a4: iload 7
      // 0a6: bipush 2
      // 0a7: if_icmpge 0f5
      // 0aa: aconst_null
      // 0ab: astore 5
      // 0ad: aconst_null
      // 0ae: astore 4
      // 0b0: iload 7
      // 0b2: ifle 0c3
      // 0b5: aload 0
      // 0b6: getfield net/millida/vendor/webp/vp8/MacroBlock.uSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0b9: iload 7
      // 0bb: bipush 1
      // 0bc: isub
      // 0bd: aaload
      // 0be: iload 6
      // 0c0: aaload
      // 0c1: astore 5
      // 0c3: iload 6
      // 0c5: ifle 0d6
      // 0c8: aload 0
      // 0c9: getfield net/millida/vendor/webp/vp8/MacroBlock.uSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0cc: iload 7
      // 0ce: aaload
      // 0cf: iload 6
      // 0d1: bipush 1
      // 0d2: isub
      // 0d3: aaload
      // 0d4: astore 4
      // 0d6: aload 0
      // 0d7: getfield net/millida/vendor/webp/vp8/MacroBlock.uSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0da: iload 7
      // 0dc: aaload
      // 0dd: iload 6
      // 0df: new net/millida/vendor/webp/vp8/SubBlock
      // 0e2: dup
      // 0e3: aload 0
      // 0e4: aload 4
      // 0e6: aload 5
      // 0e8: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.U Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 0eb: invokespecial net/millida/vendor/webp/vp8/SubBlock.<init> (Lnet/millida/vendor/webp/vp8/MacroBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)V
      // 0ee: aastore
      // 0ef: iinc 7 1
      // 0f2: goto 0a4
      // 0f5: iinc 6 1
      // 0f8: goto 09b
      // 0fb: bipush 0
      // 0fc: istore 6
      // 0fe: iload 6
      // 100: bipush 2
      // 101: if_icmpge 15e
      // 104: bipush 0
      // 105: istore 7
      // 107: iload 7
      // 109: bipush 2
      // 10a: if_icmpge 158
      // 10d: aconst_null
      // 10e: astore 5
      // 110: aconst_null
      // 111: astore 4
      // 113: iload 7
      // 115: ifle 126
      // 118: aload 0
      // 119: getfield net/millida/vendor/webp/vp8/MacroBlock.vSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 11c: iload 7
      // 11e: bipush 1
      // 11f: isub
      // 120: aaload
      // 121: iload 6
      // 123: aaload
      // 124: astore 5
      // 126: iload 6
      // 128: ifle 139
      // 12b: aload 0
      // 12c: getfield net/millida/vendor/webp/vp8/MacroBlock.vSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 12f: iload 7
      // 131: aaload
      // 132: iload 6
      // 134: bipush 1
      // 135: isub
      // 136: aaload
      // 137: astore 4
      // 139: aload 0
      // 13a: getfield net/millida/vendor/webp/vp8/MacroBlock.vSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 13d: iload 7
      // 13f: aaload
      // 140: iload 6
      // 142: new net/millida/vendor/webp/vp8/SubBlock
      // 145: dup
      // 146: aload 0
      // 147: aload 4
      // 149: aload 5
      // 14b: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.V Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 14e: invokespecial net/millida/vendor/webp/vp8/SubBlock.<init> (Lnet/millida/vendor/webp/vp8/MacroBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)V
      // 151: aastore
      // 152: iinc 7 1
      // 155: goto 107
      // 158: iinc 6 1
      // 15b: goto 0fe
      // 15e: aload 0
      // 15f: new net/millida/vendor/webp/vp8/SubBlock
      // 162: dup
      // 163: aload 0
      // 164: aconst_null
      // 165: aconst_null
      // 166: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y2 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 169: invokespecial net/millida/vendor/webp/vp8/SubBlock.<init> (Lnet/millida/vendor/webp/vp8/MacroBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)V
      // 16c: putfield net/millida/vendor/webp/vp8/MacroBlock.y2SubBlock Lnet/millida/vendor/webp/vp8/SubBlock;
      // 16f: return
   }

   public void decodeMacroBlock(VP8Frame frame) throws IOException {
      if (this.getSkipCoeff() > 0) {
         if (this.getYMode() != 4) {
            this.skipInnerLoopFilter = true;
         }
      } else {
         this.decodeMacroBlockTokens(frame, this.getYMode() != 4);
      }
   }

   private void decodeMacroBlockTokens(VP8Frame frame, boolean withY2) throws IOException {
      if (withY2) {
         this.skipInnerLoopFilter = this.decodePlaneTokens(frame, 1, SubBlock.Plane.Y2, false);
      }

      this.skipInnerLoopFilter = this.skipInnerLoopFilter | this.decodePlaneTokens(frame, 4, SubBlock.Plane.Y1, withY2);
      this.skipInnerLoopFilter = this.skipInnerLoopFilter | this.decodePlaneTokens(frame, 2, SubBlock.Plane.U, false);
      this.skipInnerLoopFilter = this.skipInnerLoopFilter | this.decodePlaneTokens(frame, 2, SubBlock.Plane.V, false);
      this.skipInnerLoopFilter = !this.skipInnerLoopFilter;
   }

   private boolean decodePlaneTokens(VP8Frame frame, int dimentions, SubBlock.Plane plane, boolean withY2) throws IOException {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: aload 0
      // 01: astore 5
      // 03: bipush 0
      // 04: istore 6
      // 06: bipush 0
      // 07: istore 7
      // 09: iload 7
      // 0b: iload 2
      // 0c: if_icmpge 90
      // 0f: bipush 0
      // 10: istore 8
      // 12: iload 8
      // 14: iload 2
      // 15: if_icmpge 8a
      // 18: bipush 0
      // 19: istore 9
      // 1b: bipush 0
      // 1c: istore 10
      // 1e: bipush 0
      // 1f: istore 11
      // 21: aload 5
      // 23: aload 3
      // 24: iload 8
      // 26: iload 7
      // 28: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 2b: astore 12
      // 2d: aload 1
      // 2e: aload 12
      // 30: aload 3
      // 31: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getLeftSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 34: astore 13
      // 36: aload 1
      // 37: aload 12
      // 39: aload 3
      // 3a: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getAboveSubBlock (Lnet/millida/vendor/webp/vp8/SubBlock;Lnet/millida/vendor/webp/vp8/SubBlock$Plane;)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 3d: astore 14
      // 3f: aload 13
      // 41: invokevirtual net/millida/vendor/webp/vp8/SubBlock.hasNoZeroToken ()Z
      // 44: ifeq 4a
      // 47: bipush 1
      // 48: istore 9
      // 4a: iload 11
      // 4c: iload 9
      // 4e: iadd
      // 4f: istore 11
      // 51: aload 14
      // 53: invokevirtual net/millida/vendor/webp/vp8/SubBlock.hasNoZeroToken ()Z
      // 56: ifeq 5c
      // 59: bipush 1
      // 5a: istore 10
      // 5c: iload 11
      // 5e: iload 10
      // 60: iadd
      // 61: istore 11
      // 63: aload 12
      // 65: aload 1
      // 66: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getTokenBoolDecoder ()Lnet/millida/vendor/webp/vp8/BoolDecoder;
      // 69: aload 1
      // 6a: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getCoefProbs ()[[[[I
      // 6d: iload 11
      // 6f: aload 3
      // 70: iload 4
      // 72: invokestatic net/millida/vendor/webp/vp8/SubBlock.planeToType (Lnet/millida/vendor/webp/vp8/SubBlock$Plane;Z)I
      // 75: iload 4
      // 77: invokevirtual net/millida/vendor/webp/vp8/SubBlock.decodeSubBlock (Lnet/millida/vendor/webp/vp8/BoolDecoder;[[[[IIIZ)V
      // 7a: iload 6
      // 7c: aload 12
      // 7e: invokevirtual net/millida/vendor/webp/vp8/SubBlock.hasNoZeroToken ()Z
      // 81: ior
      // 82: istore 6
      // 84: iinc 8 1
      // 87: goto 12
      // 8a: iinc 7 1
      // 8d: goto 09
      // 90: iload 6
      // 92: ireturn
   }

   public void dequantMacroBlock(VP8Frame frame) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: aload 0
      // 001: astore 2
      // 002: aload 2
      // 003: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getYMode ()I
      // 006: bipush 4
      // 007: if_icmpeq 0f8
      // 00a: aload 2
      // 00b: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getY2SubBlock ()Lnet/millida/vendor/webp/vp8/SubBlock;
      // 00e: astore 3
      // 00f: aload 1
      // 010: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getSegmentQuants ()Lnet/millida/vendor/webp/vp8/SegmentQuants;
      // 013: invokevirtual net/millida/vendor/webp/vp8/SegmentQuants.getSegQuants ()[Lnet/millida/vendor/webp/vp8/SegmentQuant;
      // 016: aload 0
      // 017: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSegmentId ()I
      // 01a: aaload
      // 01b: invokevirtual net/millida/vendor/webp/vp8/SegmentQuant.getY2ac_delta_q ()I
      // 01e: istore 4
      // 020: aload 1
      // 021: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getSegmentQuants ()Lnet/millida/vendor/webp/vp8/SegmentQuants;
      // 024: invokevirtual net/millida/vendor/webp/vp8/SegmentQuants.getSegQuants ()[Lnet/millida/vendor/webp/vp8/SegmentQuant;
      // 027: aload 0
      // 028: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getSegmentId ()I
      // 02b: aaload
      // 02c: invokevirtual net/millida/vendor/webp/vp8/SegmentQuant.getY2dc ()I
      // 02f: istore 5
      // 031: bipush 16
      // 033: newarray 10
      // 035: astore 6
      // 037: aload 6
      // 039: bipush 0
      // 03a: aload 3
      // 03b: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getTokens ()[I
      // 03e: bipush 0
      // 03f: iaload
      // 040: iload 5
      // 042: imul
      // 043: iastore
      // 044: bipush 1
      // 045: istore 7
      // 047: iload 7
      // 049: bipush 16
      // 04b: if_icmpge 063
      // 04e: aload 6
      // 050: iload 7
      // 052: aload 3
      // 053: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getTokens ()[I
      // 056: iload 7
      // 058: iaload
      // 059: iload 4
      // 05b: imul
      // 05c: iastore
      // 05d: iinc 7 1
      // 060: goto 047
      // 063: aload 3
      // 064: aload 6
      // 066: invokestatic net/millida/vendor/webp/vp8/IDCT.iwalsh4x4 ([I)[[I
      // 069: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setDiff ([[I)V
      // 06c: bipush 0
      // 06d: istore 7
      // 06f: iload 7
      // 071: bipush 4
      // 072: if_icmpge 0a7
      // 075: bipush 0
      // 076: istore 8
      // 078: iload 8
      // 07a: bipush 4
      // 07b: if_icmpge 0a1
      // 07e: aload 2
      // 07f: iload 8
      // 081: iload 7
      // 083: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getYSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 086: astore 9
      // 088: aload 9
      // 08a: aload 1
      // 08b: aload 3
      // 08c: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDiff ()[[I
      // 08f: iload 8
      // 091: aaload
      // 092: iload 7
      // 094: iaload
      // 095: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer;
      // 098: invokevirtual net/millida/vendor/webp/vp8/SubBlock.dequantSubBlock (Lnet/millida/vendor/webp/vp8/VP8Frame;Ljava/lang/Integer;)V
      // 09b: iinc 8 1
      // 09e: goto 078
      // 0a1: iinc 7 1
      // 0a4: goto 06f
      // 0a7: aload 2
      // 0a8: aload 1
      // 0a9: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.predictY (Lnet/millida/vendor/webp/vp8/VP8Frame;)V
      // 0ac: aload 2
      // 0ad: aload 1
      // 0ae: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.predictUV (Lnet/millida/vendor/webp/vp8/VP8Frame;)V
      // 0b1: bipush 0
      // 0b2: istore 7
      // 0b4: iload 7
      // 0b6: bipush 2
      // 0b7: if_icmpge 0f1
      // 0ba: bipush 0
      // 0bb: istore 8
      // 0bd: iload 8
      // 0bf: bipush 2
      // 0c0: if_icmpge 0eb
      // 0c3: aload 2
      // 0c4: iload 8
      // 0c6: iload 7
      // 0c8: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getUSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0cb: astore 9
      // 0cd: aload 9
      // 0cf: aload 1
      // 0d0: aconst_null
      // 0d1: invokevirtual net/millida/vendor/webp/vp8/SubBlock.dequantSubBlock (Lnet/millida/vendor/webp/vp8/VP8Frame;Ljava/lang/Integer;)V
      // 0d4: aload 2
      // 0d5: iload 7
      // 0d7: iload 8
      // 0d9: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getVSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0dc: astore 9
      // 0de: aload 9
      // 0e0: aload 1
      // 0e1: aconst_null
      // 0e2: invokevirtual net/millida/vendor/webp/vp8/SubBlock.dequantSubBlock (Lnet/millida/vendor/webp/vp8/VP8Frame;Ljava/lang/Integer;)V
      // 0e5: iinc 8 1
      // 0e8: goto 0bd
      // 0eb: iinc 7 1
      // 0ee: goto 0b4
      // 0f1: aload 2
      // 0f2: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.recon_mb ()V
      // 0f5: goto 196
      // 0f8: bipush 0
      // 0f9: istore 3
      // 0fa: iload 3
      // 0fb: bipush 4
      // 0fc: if_icmpge 12f
      // 0ff: bipush 0
      // 100: istore 4
      // 102: iload 4
      // 104: bipush 4
      // 105: if_icmpge 129
      // 108: aload 2
      // 109: iload 4
      // 10b: iload 3
      // 10c: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getYSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 10f: astore 5
      // 111: aload 5
      // 113: aload 1
      // 114: aconst_null
      // 115: invokevirtual net/millida/vendor/webp/vp8/SubBlock.dequantSubBlock (Lnet/millida/vendor/webp/vp8/VP8Frame;Ljava/lang/Integer;)V
      // 118: aload 5
      // 11a: aload 1
      // 11b: invokevirtual net/millida/vendor/webp/vp8/SubBlock.predict (Lnet/millida/vendor/webp/vp8/VP8Frame;)V
      // 11e: aload 5
      // 120: invokevirtual net/millida/vendor/webp/vp8/SubBlock.reconstruct ()V
      // 123: iinc 4 1
      // 126: goto 102
      // 129: iinc 3 1
      // 12c: goto 0fa
      // 12f: aload 2
      // 130: aload 1
      // 131: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.predictUV (Lnet/millida/vendor/webp/vp8/VP8Frame;)V
      // 134: bipush 0
      // 135: istore 3
      // 136: iload 3
      // 137: bipush 2
      // 138: if_icmpge 165
      // 13b: bipush 0
      // 13c: istore 4
      // 13e: iload 4
      // 140: bipush 2
      // 141: if_icmpge 15f
      // 144: aload 2
      // 145: iload 4
      // 147: iload 3
      // 148: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getUSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 14b: astore 5
      // 14d: aload 5
      // 14f: aload 1
      // 150: aconst_null
      // 151: invokevirtual net/millida/vendor/webp/vp8/SubBlock.dequantSubBlock (Lnet/millida/vendor/webp/vp8/VP8Frame;Ljava/lang/Integer;)V
      // 154: aload 5
      // 156: invokevirtual net/millida/vendor/webp/vp8/SubBlock.reconstruct ()V
      // 159: iinc 4 1
      // 15c: goto 13e
      // 15f: iinc 3 1
      // 162: goto 136
      // 165: bipush 0
      // 166: istore 3
      // 167: iload 3
      // 168: bipush 2
      // 169: if_icmpge 196
      // 16c: bipush 0
      // 16d: istore 4
      // 16f: iload 4
      // 171: bipush 2
      // 172: if_icmpge 190
      // 175: aload 2
      // 176: iload 4
      // 178: iload 3
      // 179: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getVSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 17c: astore 5
      // 17e: aload 5
      // 180: aload 1
      // 181: aconst_null
      // 182: invokevirtual net/millida/vendor/webp/vp8/SubBlock.dequantSubBlock (Lnet/millida/vendor/webp/vp8/VP8Frame;Ljava/lang/Integer;)V
      // 185: aload 5
      // 187: invokevirtual net/millida/vendor/webp/vp8/SubBlock.reconstruct ()V
      // 18a: iinc 4 1
      // 18d: goto 16f
      // 190: iinc 3 1
      // 193: goto 167
      // 196: return
   }

   public void drawDebug() {
      for (int j = 0; j < 4; j++) {
         for (int i = 0; i < 4; i++) {
            SubBlock sb = this.ySubBlocks[i][0];
            sb.drawDebugH();
            sb = this.ySubBlocks[0][j];
            sb.drawDebugV();
         }
      }
   }

   public String getDebugString() {
      String r = " YMode: " + Globals.getModeAsString(this.yMode);
      r = r + "\n UVMode: " + Globals.getModeAsString(this.uvMode);
      r = r + "\n SegmentID: " + this.segmentId;
      r = r + "\n Filter Level: " + this.filterLevel;
      r = r + "\n UV Filter Level: " + this.uVFilterLevel;
      return r + "\n Skip Coeff: " + this.skipCoeff;
   }

   public int getFilterLevel() {
      return this.filterLevel;
   }

   public SubBlock getBottomSubBlock(int x, SubBlock.Plane plane) {
      switch (plane) {
         case Y1:
            return this.ySubBlocks[x][3];
         case U:
            return this.uSubBlocks[x][1];
         case V:
            return this.vSubBlocks[x][1];
         case Y2:
            return this.y2SubBlock;
         default:
            throw new IllegalArgumentException("Bad plane: " + plane);
      }
   }

   public SubBlock getLeftSubBlock(int y, SubBlock.Plane plane) {
      switch (plane) {
         case Y1:
            return this.ySubBlocks[0][y];
         case U:
            return this.uSubBlocks[0][y];
         case V:
            return this.vSubBlocks[0][y];
         case Y2:
            return this.y2SubBlock;
         default:
            throw new IllegalArgumentException("Bad plane: " + plane);
      }
   }

   public SubBlock getRightSubBlock(int y, SubBlock.Plane plane) {
      switch (plane) {
         case Y1:
            return this.ySubBlocks[3][y];
         case U:
            return this.uSubBlocks[1][y];
         case V:
            return this.vSubBlocks[1][y];
         case Y2:
            return this.y2SubBlock;
         default:
            throw new IllegalArgumentException("Bad plane: " + plane);
      }
   }

   public int getSkipCoeff() {
      return this.skipCoeff;
   }

   public SubBlock getSubBlock(SubBlock.Plane plane, int i, int j) {
      switch (plane) {
         case Y1:
            return this.getYSubBlock(i, j);
         case U:
            return this.getUSubBlock(i, j);
         case V:
            return this.getVSubBlock(i, j);
         case Y2:
            return this.getY2SubBlock();
         default:
            throw new IllegalArgumentException("Bad plane: " + plane);
      }
   }

   public int getSubblockX(SubBlock sb) {
      if (sb.getPlane() == SubBlock.Plane.Y1) {
         for (int y = 0; y < 4; y++) {
            for (int x = 0; x < 4; x++) {
               if (this.ySubBlocks[x][y] == sb) {
                  return x;
               }
            }
         }
      } else if (sb.getPlane() == SubBlock.Plane.U) {
         for (int y = 0; y < 2; y++) {
            for (int xx = 0; xx < 2; xx++) {
               if (this.uSubBlocks[xx][y] == sb) {
                  return xx;
               }
            }
         }
      } else if (sb.getPlane() == SubBlock.Plane.V) {
         for (int y = 0; y < 2; y++) {
            for (int xxx = 0; xxx < 2; xxx++) {
               if (this.vSubBlocks[xxx][y] == sb) {
                  return xxx;
               }
            }
         }
      } else if (sb.getPlane() == SubBlock.Plane.Y2) {
         return 0;
      }

      return -100;
   }

   public int getSubblockY(SubBlock sb) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: aload 1
      // 01: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPlane ()Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 04: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y1 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 07: if_acmpne 35
      // 0a: bipush 0
      // 0b: istore 2
      // 0c: iload 2
      // 0d: bipush 4
      // 0e: if_icmpge 32
      // 11: bipush 0
      // 12: istore 3
      // 13: iload 3
      // 14: bipush 4
      // 15: if_icmpge 2c
      // 18: aload 0
      // 19: getfield net/millida/vendor/webp/vp8/MacroBlock.ySubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 1c: iload 3
      // 1d: aaload
      // 1e: iload 2
      // 1f: aaload
      // 20: aload 1
      // 21: if_acmpne 26
      // 24: iload 2
      // 25: ireturn
      // 26: iinc 3 1
      // 29: goto 13
      // 2c: iinc 2 1
      // 2f: goto 0c
      // 32: goto ab
      // 35: aload 1
      // 36: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPlane ()Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 39: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.U Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 3c: if_acmpne 6a
      // 3f: bipush 0
      // 40: istore 2
      // 41: iload 2
      // 42: bipush 2
      // 43: if_icmpge 67
      // 46: bipush 0
      // 47: istore 3
      // 48: iload 3
      // 49: bipush 2
      // 4a: if_icmpge 61
      // 4d: aload 0
      // 4e: getfield net/millida/vendor/webp/vp8/MacroBlock.uSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 51: iload 3
      // 52: aaload
      // 53: iload 2
      // 54: aaload
      // 55: aload 1
      // 56: if_acmpne 5b
      // 59: iload 2
      // 5a: ireturn
      // 5b: iinc 3 1
      // 5e: goto 48
      // 61: iinc 2 1
      // 64: goto 41
      // 67: goto ab
      // 6a: aload 1
      // 6b: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPlane ()Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 6e: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.V Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // 71: if_acmpne 9f
      // 74: bipush 0
      // 75: istore 2
      // 76: iload 2
      // 77: bipush 2
      // 78: if_icmpge 9c
      // 7b: bipush 0
      // 7c: istore 3
      // 7d: iload 3
      // 7e: bipush 2
      // 7f: if_icmpge 96
      // 82: aload 0
      // 83: getfield net/millida/vendor/webp/vp8/MacroBlock.vSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 86: iload 3
      // 87: aaload
      // 88: iload 2
      // 89: aaload
      // 8a: aload 1
      // 8b: if_acmpne 90
      // 8e: iload 2
      // 8f: ireturn
      // 90: iinc 3 1
      // 93: goto 7d
      // 96: iinc 2 1
      // 99: goto 76
      // 9c: goto ab
      // 9f: aload 1
      // a0: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPlane ()Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // a3: getstatic net/millida/vendor/webp/vp8/SubBlock$Plane.Y2 Lnet/millida/vendor/webp/vp8/SubBlock$Plane;
      // a6: if_acmpne ab
      // a9: bipush 0
      // aa: ireturn
      // ab: bipush -100
      // ad: ireturn
   }

   public SubBlock getUSubBlock(int i, int j) {
      return this.uSubBlocks[i][j];
   }

   public int getUVFilterLevel() {
      return this.uVFilterLevel;
   }

   public int getUvMode() {
      return this.uvMode;
   }

   public SubBlock getVSubBlock(int i, int j) {
      return this.vSubBlocks[i][j];
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public SubBlock getY2SubBlock() {
      return this.y2SubBlock;
   }

   public int getYMode() {
      return this.yMode;
   }

   public SubBlock getYSubBlock(int i, int j) {
      return this.ySubBlocks[i][j];
   }

   public boolean isKeepDebugInfo() {
      return this.keepDebugInfo;
   }

   public boolean isSkip_inner_lf() {
      return this.skipInnerLoopFilter;
   }

   public void predictUV(VP8Frame frame) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: aload 1
      // 001: aload 0
      // 002: getfield net/millida/vendor/webp/vp8/MacroBlock.x I
      // 005: aload 0
      // 006: getfield net/millida/vendor/webp/vp8/MacroBlock.y I
      // 009: bipush 1
      // 00a: isub
      // 00b: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 00e: astore 2
      // 00f: aload 1
      // 010: aload 0
      // 011: getfield net/millida/vendor/webp/vp8/MacroBlock.x I
      // 014: bipush 1
      // 015: isub
      // 016: aload 0
      // 017: getfield net/millida/vendor/webp/vp8/MacroBlock.y I
      // 01a: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 01d: astore 3
      // 01e: aload 0
      // 01f: getfield net/millida/vendor/webp/vp8/MacroBlock.uvMode I
      // 022: tableswitch 1219 0 3 30 465 677 889
      // 040: bipush 0
      // 041: istore 4
      // 043: bipush 0
      // 044: istore 5
      // 046: bipush 0
      // 047: istore 6
      // 049: bipush 0
      // 04a: istore 7
      // 04c: aload 0
      // 04d: getfield net/millida/vendor/webp/vp8/MacroBlock.x I
      // 050: ifle 056
      // 053: bipush 1
      // 054: istore 5
      // 056: aload 0
      // 057: getfield net/millida/vendor/webp/vp8/MacroBlock.y I
      // 05a: ifle 060
      // 05d: bipush 1
      // 05e: istore 4
      // 060: iload 4
      // 062: ifne 06a
      // 065: iload 5
      // 067: ifeq 142
      // 06a: iload 4
      // 06c: ifeq 0bd
      // 06f: bipush 0
      // 070: istore 10
      // 072: iload 10
      // 074: bipush 2
      // 075: if_icmpge 0bd
      // 078: aload 2
      // 079: iload 10
      // 07b: bipush 1
      // 07c: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getUSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 07f: astore 11
      // 081: aload 2
      // 082: iload 10
      // 084: bipush 1
      // 085: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getVSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 088: astore 12
      // 08a: bipush 0
      // 08b: istore 13
      // 08d: iload 13
      // 08f: bipush 4
      // 090: if_icmpge 0b7
      // 093: iload 6
      // 095: aload 11
      // 097: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 09a: iload 13
      // 09c: aaload
      // 09d: bipush 3
      // 09e: iaload
      // 09f: iadd
      // 0a0: istore 6
      // 0a2: iload 7
      // 0a4: aload 12
      // 0a6: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 0a9: iload 13
      // 0ab: aaload
      // 0ac: bipush 3
      // 0ad: iaload
      // 0ae: iadd
      // 0af: istore 7
      // 0b1: iinc 13 1
      // 0b4: goto 08d
      // 0b7: iinc 10 1
      // 0ba: goto 072
      // 0bd: iload 5
      // 0bf: ifeq 110
      // 0c2: bipush 0
      // 0c3: istore 10
      // 0c5: iload 10
      // 0c7: bipush 2
      // 0c8: if_icmpge 110
      // 0cb: aload 3
      // 0cc: bipush 1
      // 0cd: iload 10
      // 0cf: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getUSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0d2: astore 11
      // 0d4: aload 3
      // 0d5: bipush 1
      // 0d6: iload 10
      // 0d8: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getVSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0db: astore 12
      // 0dd: bipush 0
      // 0de: istore 13
      // 0e0: iload 13
      // 0e2: bipush 4
      // 0e3: if_icmpge 10a
      // 0e6: iload 6
      // 0e8: aload 11
      // 0ea: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 0ed: bipush 3
      // 0ee: aaload
      // 0ef: iload 13
      // 0f1: iaload
      // 0f2: iadd
      // 0f3: istore 6
      // 0f5: iload 7
      // 0f7: aload 12
      // 0f9: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 0fc: bipush 3
      // 0fd: aaload
      // 0fe: iload 13
      // 100: iaload
      // 101: iadd
      // 102: istore 7
      // 104: iinc 13 1
      // 107: goto 0e0
      // 10a: iinc 10 1
      // 10d: goto 0c5
      // 110: bipush 2
      // 111: istore 10
      // 113: iload 4
      // 115: ifeq 11b
      // 118: iinc 10 1
      // 11b: iload 5
      // 11d: ifeq 123
      // 120: iinc 10 1
      // 123: iload 6
      // 125: bipush 1
      // 126: iload 10
      // 128: bipush 1
      // 129: isub
      // 12a: ishl
      // 12b: iadd
      // 12c: iload 10
      // 12e: ishr
      // 12f: istore 8
      // 131: iload 7
      // 133: bipush 1
      // 134: iload 10
      // 136: bipush 1
      // 137: isub
      // 138: ishl
      // 139: iadd
      // 13a: iload 10
      // 13c: ishr
      // 13d: istore 9
      // 13f: goto 14c
      // 142: sipush 128
      // 145: istore 8
      // 147: sipush 128
      // 14a: istore 9
      // 14c: bipush 4
      // 14d: bipush 4
      // 14e: multianewarray 318 2
      // 152: astore 10
      // 154: bipush 0
      // 155: istore 11
      // 157: iload 11
      // 159: bipush 4
      // 15a: if_icmpge 17c
      // 15d: bipush 0
      // 15e: istore 12
      // 160: iload 12
      // 162: bipush 4
      // 163: if_icmpge 176
      // 166: aload 10
      // 168: iload 12
      // 16a: aaload
      // 16b: iload 11
      // 16d: iload 8
      // 16f: iastore
      // 170: iinc 12 1
      // 173: goto 160
      // 176: iinc 11 1
      // 179: goto 157
      // 17c: bipush 4
      // 17d: bipush 4
      // 17e: multianewarray 318 2
      // 182: astore 11
      // 184: bipush 0
      // 185: istore 12
      // 187: iload 12
      // 189: bipush 4
      // 18a: if_icmpge 1ac
      // 18d: bipush 0
      // 18e: istore 13
      // 190: iload 13
      // 192: bipush 4
      // 193: if_icmpge 1a6
      // 196: aload 11
      // 198: iload 13
      // 19a: aaload
      // 19b: iload 12
      // 19d: iload 9
      // 19f: iastore
      // 1a0: iinc 13 1
      // 1a3: goto 190
      // 1a6: iinc 12 1
      // 1a9: goto 187
      // 1ac: bipush 0
      // 1ad: istore 12
      // 1af: iload 12
      // 1b1: bipush 2
      // 1b2: if_icmpge 1f0
      // 1b5: bipush 0
      // 1b6: istore 13
      // 1b8: iload 13
      // 1ba: bipush 2
      // 1bb: if_icmpge 1ea
      // 1be: aload 0
      // 1bf: getfield net/millida/vendor/webp/vp8/MacroBlock.uSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 1c2: iload 13
      // 1c4: aaload
      // 1c5: iload 12
      // 1c7: aaload
      // 1c8: astore 14
      // 1ca: aload 0
      // 1cb: getfield net/millida/vendor/webp/vp8/MacroBlock.vSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 1ce: iload 13
      // 1d0: aaload
      // 1d1: iload 12
      // 1d3: aaload
      // 1d4: astore 15
      // 1d6: aload 14
      // 1d8: aload 10
      // 1da: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setPredict ([[I)V
      // 1dd: aload 15
      // 1df: aload 11
      // 1e1: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setPredict ([[I)V
      // 1e4: iinc 13 1
      // 1e7: goto 1b8
      // 1ea: iinc 12 1
      // 1ed: goto 1af
      // 1f0: goto 504
      // 1f3: bipush 2
      // 1f4: anewarray 9
      // 1f7: astore 12
      // 1f9: bipush 2
      // 1fa: anewarray 9
      // 1fd: astore 13
      // 1ff: bipush 0
      // 200: istore 14
      // 202: iload 14
      // 204: bipush 2
      // 205: if_icmpge 226
      // 208: aload 12
      // 20a: iload 14
      // 20c: aload 2
      // 20d: iload 14
      // 20f: bipush 1
      // 210: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getUSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 213: aastore
      // 214: aload 13
      // 216: iload 14
      // 218: aload 2
      // 219: iload 14
      // 21b: bipush 1
      // 21c: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getVSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 21f: aastore
      // 220: iinc 14 1
      // 223: goto 202
      // 226: bipush 0
      // 227: istore 14
      // 229: iload 14
      // 22b: bipush 2
      // 22c: if_icmpge 2c4
      // 22f: bipush 0
      // 230: istore 15
      // 232: iload 15
      // 234: bipush 2
      // 235: if_icmpge 2be
      // 238: aload 0
      // 239: getfield net/millida/vendor/webp/vp8/MacroBlock.uSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 23c: iload 14
      // 23e: aaload
      // 23f: iload 15
      // 241: aaload
      // 242: astore 16
      // 244: aload 0
      // 245: getfield net/millida/vendor/webp/vp8/MacroBlock.vSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 248: iload 14
      // 24a: aaload
      // 24b: iload 15
      // 24d: aaload
      // 24e: astore 17
      // 250: bipush 4
      // 251: bipush 4
      // 252: multianewarray 318 2
      // 256: astore 18
      // 258: bipush 4
      // 259: bipush 4
      // 25a: multianewarray 318 2
      // 25e: astore 19
      // 260: bipush 0
      // 261: istore 20
      // 263: iload 20
      // 265: bipush 4
      // 266: if_icmpge 2aa
      // 269: bipush 0
      // 26a: istore 21
      // 26c: iload 21
      // 26e: bipush 4
      // 26f: if_icmpge 2a4
      // 272: aload 18
      // 274: iload 20
      // 276: aaload
      // 277: iload 21
      // 279: aload 12
      // 27b: iload 14
      // 27d: aaload
      // 27e: bipush 1
      // 27f: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMacroBlockPredict (I)[[I
      // 282: iload 20
      // 284: aaload
      // 285: bipush 3
      // 286: iaload
      // 287: iastore
      // 288: aload 19
      // 28a: iload 20
      // 28c: aaload
      // 28d: iload 21
      // 28f: aload 13
      // 291: iload 14
      // 293: aaload
      // 294: bipush 1
      // 295: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMacroBlockPredict (I)[[I
      // 298: iload 20
      // 29a: aaload
      // 29b: bipush 3
      // 29c: iaload
      // 29d: iastore
      // 29e: iinc 21 1
      // 2a1: goto 26c
      // 2a4: iinc 20 1
      // 2a7: goto 263
      // 2aa: aload 16
      // 2ac: aload 18
      // 2ae: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setPredict ([[I)V
      // 2b1: aload 17
      // 2b3: aload 19
      // 2b5: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setPredict ([[I)V
      // 2b8: iinc 15 1
      // 2bb: goto 232
      // 2be: iinc 14 1
      // 2c1: goto 229
      // 2c4: goto 504
      // 2c7: bipush 2
      // 2c8: anewarray 9
      // 2cb: astore 14
      // 2cd: bipush 2
      // 2ce: anewarray 9
      // 2d1: astore 15
      // 2d3: bipush 0
      // 2d4: istore 16
      // 2d6: iload 16
      // 2d8: bipush 2
      // 2d9: if_icmpge 2fa
      // 2dc: aload 14
      // 2de: iload 16
      // 2e0: aload 3
      // 2e1: bipush 1
      // 2e2: iload 16
      // 2e4: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getUSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 2e7: aastore
      // 2e8: aload 15
      // 2ea: iload 16
      // 2ec: aload 3
      // 2ed: bipush 1
      // 2ee: iload 16
      // 2f0: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getVSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 2f3: aastore
      // 2f4: iinc 16 1
      // 2f7: goto 2d6
      // 2fa: bipush 0
      // 2fb: istore 16
      // 2fd: iload 16
      // 2ff: bipush 2
      // 300: if_icmpge 398
      // 303: bipush 0
      // 304: istore 17
      // 306: iload 17
      // 308: bipush 2
      // 309: if_icmpge 392
      // 30c: aload 0
      // 30d: getfield net/millida/vendor/webp/vp8/MacroBlock.uSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 310: iload 17
      // 312: aaload
      // 313: iload 16
      // 315: aaload
      // 316: astore 18
      // 318: aload 0
      // 319: getfield net/millida/vendor/webp/vp8/MacroBlock.vSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 31c: iload 17
      // 31e: aaload
      // 31f: iload 16
      // 321: aaload
      // 322: astore 19
      // 324: bipush 4
      // 325: bipush 4
      // 326: multianewarray 318 2
      // 32a: astore 20
      // 32c: bipush 4
      // 32d: bipush 4
      // 32e: multianewarray 318 2
      // 332: astore 21
      // 334: bipush 0
      // 335: istore 22
      // 337: iload 22
      // 339: bipush 4
      // 33a: if_icmpge 37e
      // 33d: bipush 0
      // 33e: istore 23
      // 340: iload 23
      // 342: bipush 4
      // 343: if_icmpge 378
      // 346: aload 20
      // 348: iload 23
      // 34a: aaload
      // 34b: iload 22
      // 34d: aload 14
      // 34f: iload 16
      // 351: aaload
      // 352: bipush 2
      // 353: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMacroBlockPredict (I)[[I
      // 356: bipush 3
      // 357: aaload
      // 358: iload 22
      // 35a: iaload
      // 35b: iastore
      // 35c: aload 21
      // 35e: iload 23
      // 360: aaload
      // 361: iload 22
      // 363: aload 15
      // 365: iload 16
      // 367: aaload
      // 368: bipush 2
      // 369: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getMacroBlockPredict (I)[[I
      // 36c: bipush 3
      // 36d: aaload
      // 36e: iload 22
      // 370: iaload
      // 371: iastore
      // 372: iinc 23 1
      // 375: goto 340
      // 378: iinc 22 1
      // 37b: goto 337
      // 37e: aload 18
      // 380: aload 20
      // 382: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setPredict ([[I)V
      // 385: aload 19
      // 387: aload 21
      // 389: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setPredict ([[I)V
      // 38c: iinc 17 1
      // 38f: goto 306
      // 392: iinc 16 1
      // 395: goto 2fd
      // 398: goto 504
      // 39b: aload 1
      // 39c: aload 0
      // 39d: getfield net/millida/vendor/webp/vp8/MacroBlock.x I
      // 3a0: bipush 1
      // 3a1: isub
      // 3a2: aload 0
      // 3a3: getfield net/millida/vendor/webp/vp8/MacroBlock.y I
      // 3a6: bipush 1
      // 3a7: isub
      // 3a8: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 3ab: astore 16
      // 3ad: aload 16
      // 3af: bipush 1
      // 3b0: bipush 1
      // 3b1: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getUSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 3b4: astore 17
      // 3b6: aload 17
      // 3b8: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 3bb: bipush 3
      // 3bc: aaload
      // 3bd: bipush 3
      // 3be: iaload
      // 3bf: istore 18
      // 3c1: aload 16
      // 3c3: bipush 1
      // 3c4: bipush 1
      // 3c5: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getVSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 3c8: astore 19
      // 3ca: aload 19
      // 3cc: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 3cf: bipush 3
      // 3d0: aaload
      // 3d1: bipush 3
      // 3d2: iaload
      // 3d3: istore 20
      // 3d5: bipush 2
      // 3d6: anewarray 9
      // 3d9: astore 12
      // 3db: bipush 2
      // 3dc: anewarray 9
      // 3df: astore 14
      // 3e1: bipush 2
      // 3e2: anewarray 9
      // 3e5: astore 13
      // 3e7: bipush 2
      // 3e8: anewarray 9
      // 3eb: astore 15
      // 3ed: bipush 0
      // 3ee: istore 21
      // 3f0: iload 21
      // 3f2: bipush 2
      // 3f3: if_icmpge 42c
      // 3f6: aload 12
      // 3f8: iload 21
      // 3fa: aload 2
      // 3fb: iload 21
      // 3fd: bipush 1
      // 3fe: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getUSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 401: aastore
      // 402: aload 14
      // 404: iload 21
      // 406: aload 3
      // 407: bipush 1
      // 408: iload 21
      // 40a: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getUSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 40d: aastore
      // 40e: aload 13
      // 410: iload 21
      // 412: aload 2
      // 413: iload 21
      // 415: bipush 1
      // 416: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getVSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 419: aastore
      // 41a: aload 15
      // 41c: iload 21
      // 41e: aload 3
      // 41f: bipush 1
      // 420: iload 21
      // 422: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getVSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 425: aastore
      // 426: iinc 21 1
      // 429: goto 3f0
      // 42c: bipush 0
      // 42d: istore 21
      // 42f: iload 21
      // 431: bipush 2
      // 432: if_icmpge 4e2
      // 435: bipush 0
      // 436: istore 22
      // 438: iload 22
      // 43a: bipush 4
      // 43b: if_icmpge 4dc
      // 43e: bipush 0
      // 43f: istore 23
      // 441: iload 23
      // 443: bipush 2
      // 444: if_icmpge 4d6
      // 447: bipush 0
      // 448: istore 24
      // 44a: iload 24
      // 44c: bipush 4
      // 44d: if_icmpge 4d0
      // 450: aload 14
      // 452: iload 21
      // 454: aaload
      // 455: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 458: bipush 3
      // 459: aaload
      // 45a: iload 22
      // 45c: iaload
      // 45d: aload 12
      // 45f: iload 23
      // 461: aaload
      // 462: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 465: iload 24
      // 467: aaload
      // 468: bipush 3
      // 469: iaload
      // 46a: iadd
      // 46b: iload 18
      // 46d: isub
      // 46e: istore 25
      // 470: iload 25
      // 472: sipush 255
      // 475: invokestatic net/millida/vendor/webp/vp8/Globals.clamp (II)I
      // 478: istore 25
      // 47a: aload 0
      // 47b: getfield net/millida/vendor/webp/vp8/MacroBlock.uSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 47e: iload 23
      // 480: aaload
      // 481: iload 21
      // 483: aaload
      // 484: iload 24
      // 486: iload 22
      // 488: iload 25
      // 48a: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setPixel (III)V
      // 48d: aload 15
      // 48f: iload 21
      // 491: aaload
      // 492: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 495: bipush 3
      // 496: aaload
      // 497: iload 22
      // 499: iaload
      // 49a: aload 13
      // 49c: iload 23
      // 49e: aaload
      // 49f: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 4a2: iload 24
      // 4a4: aaload
      // 4a5: bipush 3
      // 4a6: iaload
      // 4a7: iadd
      // 4a8: iload 20
      // 4aa: isub
      // 4ab: istore 26
      // 4ad: iload 26
      // 4af: sipush 255
      // 4b2: invokestatic net/millida/vendor/webp/vp8/Globals.clamp (II)I
      // 4b5: istore 26
      // 4b7: aload 0
      // 4b8: getfield net/millida/vendor/webp/vp8/MacroBlock.vSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 4bb: iload 23
      // 4bd: aaload
      // 4be: iload 21
      // 4c0: aaload
      // 4c1: iload 24
      // 4c3: iload 22
      // 4c5: iload 26
      // 4c7: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setPixel (III)V
      // 4ca: iinc 24 1
      // 4cd: goto 44a
      // 4d0: iinc 23 1
      // 4d3: goto 441
      // 4d6: iinc 22 1
      // 4d9: goto 438
      // 4dc: iinc 21 1
      // 4df: goto 42f
      // 4e2: goto 504
      // 4e5: new java/lang/AssertionError
      // 4e8: dup
      // 4e9: new java/lang/StringBuilder
      // 4ec: dup
      // 4ed: invokespecial java/lang/StringBuilder.<init> ()V
      // 4f0: ldc_w "TODO predict_mb_uv: "
      // 4f3: invokevirtual java/lang/StringBuilder.append (Ljava/lang/String;)Ljava/lang/StringBuilder;
      // 4f6: aload 0
      // 4f7: getfield net/millida/vendor/webp/vp8/MacroBlock.yMode I
      // 4fa: invokevirtual java/lang/StringBuilder.append (I)Ljava/lang/StringBuilder;
      // 4fd: invokevirtual java/lang/StringBuilder.toString ()Ljava/lang/String;
      // 500: invokespecial java/lang/AssertionError.<init> (Ljava/lang/Object;)V
      // 503: athrow
      // 504: return
   }

   public void predictY(VP8Frame frame) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: aload 1
      // 001: aload 0
      // 002: getfield net/millida/vendor/webp/vp8/MacroBlock.x I
      // 005: aload 0
      // 006: getfield net/millida/vendor/webp/vp8/MacroBlock.y I
      // 009: bipush 1
      // 00a: isub
      // 00b: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 00e: astore 2
      // 00f: aload 1
      // 010: aload 0
      // 011: getfield net/millida/vendor/webp/vp8/MacroBlock.x I
      // 014: bipush 1
      // 015: isub
      // 016: aload 0
      // 017: getfield net/millida/vendor/webp/vp8/MacroBlock.y I
      // 01a: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 01d: astore 3
      // 01e: aload 0
      // 01f: getfield net/millida/vendor/webp/vp8/MacroBlock.yMode I
      // 022: tableswitch 844 0 3 30 328 474 620
      // 040: bipush 0
      // 041: istore 4
      // 043: bipush 0
      // 044: istore 5
      // 046: bipush 0
      // 047: istore 6
      // 049: aload 0
      // 04a: getfield net/millida/vendor/webp/vp8/MacroBlock.x I
      // 04d: ifle 053
      // 050: bipush 1
      // 051: istore 5
      // 053: aload 0
      // 054: getfield net/millida/vendor/webp/vp8/MacroBlock.y I
      // 057: ifle 05d
      // 05a: bipush 1
      // 05b: istore 4
      // 05d: iload 4
      // 05f: ifne 067
      // 062: iload 5
      // 064: ifeq 101
      // 067: iload 4
      // 069: ifeq 0a2
      // 06c: bipush 0
      // 06d: istore 8
      // 06f: iload 8
      // 071: bipush 4
      // 072: if_icmpge 0a2
      // 075: aload 2
      // 076: iload 8
      // 078: bipush 3
      // 079: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getYSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 07c: astore 9
      // 07e: bipush 0
      // 07f: istore 10
      // 081: iload 10
      // 083: bipush 4
      // 084: if_icmpge 09c
      // 087: iload 6
      // 089: aload 9
      // 08b: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 08e: iload 10
      // 090: aaload
      // 091: bipush 3
      // 092: iaload
      // 093: iadd
      // 094: istore 6
      // 096: iinc 10 1
      // 099: goto 081
      // 09c: iinc 8 1
      // 09f: goto 06f
      // 0a2: iload 5
      // 0a4: ifeq 0dd
      // 0a7: bipush 0
      // 0a8: istore 8
      // 0aa: iload 8
      // 0ac: bipush 4
      // 0ad: if_icmpge 0dd
      // 0b0: aload 3
      // 0b1: bipush 3
      // 0b2: iload 8
      // 0b4: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getYSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 0b7: astore 9
      // 0b9: bipush 0
      // 0ba: istore 10
      // 0bc: iload 10
      // 0be: bipush 4
      // 0bf: if_icmpge 0d7
      // 0c2: iload 6
      // 0c4: aload 9
      // 0c6: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 0c9: bipush 3
      // 0ca: aaload
      // 0cb: iload 10
      // 0cd: iaload
      // 0ce: iadd
      // 0cf: istore 6
      // 0d1: iinc 10 1
      // 0d4: goto 0bc
      // 0d7: iinc 8 1
      // 0da: goto 0aa
      // 0dd: bipush 3
      // 0de: istore 8
      // 0e0: iload 4
      // 0e2: ifeq 0e8
      // 0e5: iinc 8 1
      // 0e8: iload 5
      // 0ea: ifeq 0f0
      // 0ed: iinc 8 1
      // 0f0: iload 6
      // 0f2: bipush 1
      // 0f3: iload 8
      // 0f5: bipush 1
      // 0f6: isub
      // 0f7: ishl
      // 0f8: iadd
      // 0f9: iload 8
      // 0fb: ishr
      // 0fc: istore 7
      // 0fe: goto 106
      // 101: sipush 128
      // 104: istore 7
      // 106: bipush 4
      // 107: bipush 4
      // 108: multianewarray 318 2
      // 10c: astore 8
      // 10e: bipush 0
      // 10f: istore 9
      // 111: iload 9
      // 113: bipush 4
      // 114: if_icmpge 136
      // 117: bipush 0
      // 118: istore 10
      // 11a: iload 10
      // 11c: bipush 4
      // 11d: if_icmpge 130
      // 120: aload 8
      // 122: iload 10
      // 124: aaload
      // 125: iload 9
      // 127: iload 7
      // 129: iastore
      // 12a: iinc 10 1
      // 12d: goto 11a
      // 130: iinc 9 1
      // 133: goto 111
      // 136: bipush 0
      // 137: istore 9
      // 139: iload 9
      // 13b: bipush 4
      // 13c: if_icmpge 167
      // 13f: bipush 0
      // 140: istore 10
      // 142: iload 10
      // 144: bipush 4
      // 145: if_icmpge 161
      // 148: aload 0
      // 149: getfield net/millida/vendor/webp/vp8/MacroBlock.ySubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 14c: iload 10
      // 14e: aaload
      // 14f: iload 9
      // 151: aaload
      // 152: astore 11
      // 154: aload 11
      // 156: aload 8
      // 158: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setPredict ([[I)V
      // 15b: iinc 10 1
      // 15e: goto 142
      // 161: iinc 9 1
      // 164: goto 139
      // 167: goto 38f
      // 16a: bipush 4
      // 16b: anewarray 9
      // 16e: astore 9
      // 170: bipush 0
      // 171: istore 10
      // 173: iload 10
      // 175: bipush 4
      // 176: if_icmpge 18b
      // 179: aload 9
      // 17b: iload 10
      // 17d: aload 2
      // 17e: iload 10
      // 180: bipush 3
      // 181: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getYSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 184: aastore
      // 185: iinc 10 1
      // 188: goto 173
      // 18b: bipush 0
      // 18c: istore 10
      // 18e: iload 10
      // 190: bipush 4
      // 191: if_icmpge 1f9
      // 194: bipush 0
      // 195: istore 11
      // 197: iload 11
      // 199: bipush 4
      // 19a: if_icmpge 1f3
      // 19d: aload 0
      // 19e: getfield net/millida/vendor/webp/vp8/MacroBlock.ySubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 1a1: iload 11
      // 1a3: aaload
      // 1a4: iload 10
      // 1a6: aaload
      // 1a7: astore 12
      // 1a9: bipush 4
      // 1aa: bipush 4
      // 1ab: multianewarray 318 2
      // 1af: astore 13
      // 1b1: bipush 0
      // 1b2: istore 14
      // 1b4: iload 14
      // 1b6: bipush 4
      // 1b7: if_icmpge 1e6
      // 1ba: bipush 0
      // 1bb: istore 15
      // 1bd: iload 15
      // 1bf: bipush 4
      // 1c0: if_icmpge 1e0
      // 1c3: aload 13
      // 1c5: iload 15
      // 1c7: aaload
      // 1c8: iload 14
      // 1ca: aload 9
      // 1cc: iload 11
      // 1ce: aaload
      // 1cf: bipush 2
      // 1d0: bipush 0
      // 1d1: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 1d4: iload 15
      // 1d6: aaload
      // 1d7: bipush 3
      // 1d8: iaload
      // 1d9: iastore
      // 1da: iinc 15 1
      // 1dd: goto 1bd
      // 1e0: iinc 14 1
      // 1e3: goto 1b4
      // 1e6: aload 12
      // 1e8: aload 13
      // 1ea: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setPredict ([[I)V
      // 1ed: iinc 11 1
      // 1f0: goto 197
      // 1f3: iinc 10 1
      // 1f6: goto 18e
      // 1f9: goto 38f
      // 1fc: bipush 4
      // 1fd: anewarray 9
      // 200: astore 10
      // 202: bipush 0
      // 203: istore 11
      // 205: iload 11
      // 207: bipush 4
      // 208: if_icmpge 21d
      // 20b: aload 10
      // 20d: iload 11
      // 20f: aload 3
      // 210: bipush 3
      // 211: iload 11
      // 213: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getYSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 216: aastore
      // 217: iinc 11 1
      // 21a: goto 205
      // 21d: bipush 0
      // 21e: istore 11
      // 220: iload 11
      // 222: bipush 4
      // 223: if_icmpge 28b
      // 226: bipush 0
      // 227: istore 12
      // 229: iload 12
      // 22b: bipush 4
      // 22c: if_icmpge 285
      // 22f: aload 0
      // 230: getfield net/millida/vendor/webp/vp8/MacroBlock.ySubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 233: iload 12
      // 235: aaload
      // 236: iload 11
      // 238: aaload
      // 239: astore 13
      // 23b: bipush 4
      // 23c: bipush 4
      // 23d: multianewarray 318 2
      // 241: astore 14
      // 243: bipush 0
      // 244: istore 15
      // 246: iload 15
      // 248: bipush 4
      // 249: if_icmpge 278
      // 24c: bipush 0
      // 24d: istore 16
      // 24f: iload 16
      // 251: bipush 4
      // 252: if_icmpge 272
      // 255: aload 14
      // 257: iload 16
      // 259: aaload
      // 25a: iload 15
      // 25c: aload 10
      // 25e: iload 11
      // 260: aaload
      // 261: bipush 0
      // 262: bipush 1
      // 263: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getPredict (IZ)[[I
      // 266: bipush 3
      // 267: aaload
      // 268: iload 15
      // 26a: iaload
      // 26b: iastore
      // 26c: iinc 16 1
      // 26f: goto 24f
      // 272: iinc 15 1
      // 275: goto 246
      // 278: aload 13
      // 27a: aload 14
      // 27c: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setPredict ([[I)V
      // 27f: iinc 12 1
      // 282: goto 229
      // 285: iinc 11 1
      // 288: goto 220
      // 28b: goto 38f
      // 28e: aload 1
      // 28f: aload 0
      // 290: getfield net/millida/vendor/webp/vp8/MacroBlock.x I
      // 293: bipush 1
      // 294: isub
      // 295: aload 0
      // 296: getfield net/millida/vendor/webp/vp8/MacroBlock.y I
      // 299: bipush 1
      // 29a: isub
      // 29b: invokevirtual net/millida/vendor/webp/vp8/VP8Frame.getMacroBlock (II)Lnet/millida/vendor/webp/vp8/MacroBlock;
      // 29e: astore 11
      // 2a0: aload 11
      // 2a2: bipush 3
      // 2a3: bipush 3
      // 2a4: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getYSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 2a7: astore 12
      // 2a9: aload 12
      // 2ab: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 2ae: bipush 3
      // 2af: aaload
      // 2b0: bipush 3
      // 2b1: iaload
      // 2b2: istore 13
      // 2b4: bipush 4
      // 2b5: anewarray 9
      // 2b8: astore 9
      // 2ba: bipush 4
      // 2bb: anewarray 9
      // 2be: astore 10
      // 2c0: bipush 0
      // 2c1: istore 14
      // 2c3: iload 14
      // 2c5: bipush 4
      // 2c6: if_icmpge 2db
      // 2c9: aload 9
      // 2cb: iload 14
      // 2cd: aload 2
      // 2ce: iload 14
      // 2d0: bipush 3
      // 2d1: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getYSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 2d4: aastore
      // 2d5: iinc 14 1
      // 2d8: goto 2c3
      // 2db: bipush 0
      // 2dc: istore 14
      // 2de: iload 14
      // 2e0: bipush 4
      // 2e1: if_icmpge 2f6
      // 2e4: aload 10
      // 2e6: iload 14
      // 2e8: aload 3
      // 2e9: bipush 3
      // 2ea: iload 14
      // 2ec: invokevirtual net/millida/vendor/webp/vp8/MacroBlock.getYSubBlock (II)Lnet/millida/vendor/webp/vp8/SubBlock;
      // 2ef: aastore
      // 2f0: iinc 14 1
      // 2f3: goto 2de
      // 2f6: bipush 0
      // 2f7: istore 14
      // 2f9: iload 14
      // 2fb: bipush 4
      // 2fc: if_icmpge 36b
      // 2ff: bipush 0
      // 300: istore 15
      // 302: iload 15
      // 304: bipush 4
      // 305: if_icmpge 365
      // 308: bipush 0
      // 309: istore 16
      // 30b: iload 16
      // 30d: bipush 4
      // 30e: if_icmpge 35f
      // 311: bipush 0
      // 312: istore 17
      // 314: iload 17
      // 316: bipush 4
      // 317: if_icmpge 359
      // 31a: aload 10
      // 31c: iload 14
      // 31e: aaload
      // 31f: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 322: bipush 3
      // 323: aaload
      // 324: iload 15
      // 326: iaload
      // 327: aload 9
      // 329: iload 16
      // 32b: aaload
      // 32c: invokevirtual net/millida/vendor/webp/vp8/SubBlock.getDest ()[[I
      // 32f: iload 17
      // 331: aaload
      // 332: bipush 3
      // 333: iaload
      // 334: iadd
      // 335: iload 13
      // 337: isub
      // 338: istore 18
      // 33a: aload 0
      // 33b: getfield net/millida/vendor/webp/vp8/MacroBlock.ySubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 33e: iload 16
      // 340: aaload
      // 341: iload 14
      // 343: aaload
      // 344: iload 17
      // 346: iload 15
      // 348: iload 18
      // 34a: sipush 255
      // 34d: invokestatic net/millida/vendor/webp/vp8/Globals.clamp (II)I
      // 350: invokevirtual net/millida/vendor/webp/vp8/SubBlock.setPixel (III)V
      // 353: iinc 17 1
      // 356: goto 314
      // 359: iinc 16 1
      // 35c: goto 30b
      // 35f: iinc 15 1
      // 362: goto 302
      // 365: iinc 14 1
      // 368: goto 2f9
      // 36b: goto 38f
      // 36e: getstatic java/lang/System.out Ljava/io/PrintStream;
      // 371: new java/lang/StringBuilder
      // 374: dup
      // 375: invokespecial java/lang/StringBuilder.<init> ()V
      // 378: ldc_w "TODO predict_mb_y: "
      // 37b: invokevirtual java/lang/StringBuilder.append (Ljava/lang/String;)Ljava/lang/StringBuilder;
      // 37e: aload 0
      // 37f: getfield net/millida/vendor/webp/vp8/MacroBlock.yMode I
      // 382: invokevirtual java/lang/StringBuilder.append (I)Ljava/lang/StringBuilder;
      // 385: invokevirtual java/lang/StringBuilder.toString ()Ljava/lang/String;
      // 388: invokevirtual java/io/PrintStream.println (Ljava/lang/String;)V
      // 38b: bipush 0
      // 38c: invokestatic java/lang/System.exit (I)V
      // 38f: return
   }

   public void recon_mb() {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 00: bipush 0
      // 01: istore 1
      // 02: iload 1
      // 03: bipush 4
      // 04: if_icmpge 27
      // 07: bipush 0
      // 08: istore 2
      // 09: iload 2
      // 0a: bipush 4
      // 0b: if_icmpge 21
      // 0e: aload 0
      // 0f: getfield net/millida/vendor/webp/vp8/MacroBlock.ySubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 12: iload 2
      // 13: aaload
      // 14: iload 1
      // 15: aaload
      // 16: astore 3
      // 17: aload 3
      // 18: invokevirtual net/millida/vendor/webp/vp8/SubBlock.reconstruct ()V
      // 1b: iinc 2 1
      // 1e: goto 09
      // 21: iinc 1 1
      // 24: goto 02
      // 27: bipush 0
      // 28: istore 1
      // 29: iload 1
      // 2a: bipush 2
      // 2b: if_icmpge 4e
      // 2e: bipush 0
      // 2f: istore 2
      // 30: iload 2
      // 31: bipush 2
      // 32: if_icmpge 48
      // 35: aload 0
      // 36: getfield net/millida/vendor/webp/vp8/MacroBlock.uSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 39: iload 2
      // 3a: aaload
      // 3b: iload 1
      // 3c: aaload
      // 3d: astore 3
      // 3e: aload 3
      // 3f: invokevirtual net/millida/vendor/webp/vp8/SubBlock.reconstruct ()V
      // 42: iinc 2 1
      // 45: goto 30
      // 48: iinc 1 1
      // 4b: goto 29
      // 4e: bipush 0
      // 4f: istore 1
      // 50: iload 1
      // 51: bipush 2
      // 52: if_icmpge 75
      // 55: bipush 0
      // 56: istore 2
      // 57: iload 2
      // 58: bipush 2
      // 59: if_icmpge 6f
      // 5c: aload 0
      // 5d: getfield net/millida/vendor/webp/vp8/MacroBlock.vSubBlocks [[Lnet/millida/vendor/webp/vp8/SubBlock;
      // 60: iload 2
      // 61: aaload
      // 62: iload 1
      // 63: aaload
      // 64: astore 3
      // 65: aload 3
      // 66: invokevirtual net/millida/vendor/webp/vp8/SubBlock.reconstruct ()V
      // 69: iinc 2 1
      // 6c: goto 57
      // 6f: iinc 1 1
      // 72: goto 50
      // 75: return
   }

   public void setFilterLevel(int value) {
      this.filterLevel = value;
   }

   public void setSegmentId(int value) {
      this.segmentId = value;
   }

   public void setSkipCoeff(int mbSkipCoeff) {
      this.skipCoeff = mbSkipCoeff;
   }

   public void setUVFilterLevel(int value) {
      this.uVFilterLevel = value;
   }

   public void setUvMode(int mode) {
      this.uvMode = mode;
   }

   public void setYMode(int yMode) {
      this.yMode = yMode;
   }

   @Override
   public String toString() {
      return "x: " + this.x + "y: " + this.y;
   }

   public int getSegmentId() {
      return this.segmentId;
   }
}
