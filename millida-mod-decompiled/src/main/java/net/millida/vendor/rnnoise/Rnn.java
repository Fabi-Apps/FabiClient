package net.millida.vendor.rnnoise;

import java.util.Arrays;

final class Rnn {
   static final int INPUT_SIZE = 42;
   static final int BANDS = 22;
   private static final int TANH = 0;
   private static final int SIGMOID = 1;
   private static final int RELU = 2;
   private static final int MAX_NEURONS = 128;
   private static final float WEIGHTS_SCALE = 0.00390625F;
   private static final float[] TANSIG = new float[]{
      0.0F,
      0.039979F,
      0.07983F,
      0.119427F,
      0.158649F,
      0.197375F,
      0.235496F,
      0.272905F,
      0.309507F,
      0.345214F,
      0.379949F,
      0.413644F,
      0.446244F,
      0.4777F,
      0.507977F,
      0.53705F,
      0.5649F,
      0.591519F,
      0.616909F,
      0.641077F,
      0.664037F,
      0.685809F,
      0.706419F,
      0.725897F,
      0.744277F,
      0.761594F,
      0.777888F,
      0.793199F,
      0.807569F,
      0.82104F,
      0.833655F,
      0.845456F,
      0.856485F,
      0.866784F,
      0.876393F,
      0.885352F,
      0.893698F,
      0.901468F,
      0.908698F,
      0.91542F,
      0.921669F,
      0.927473F,
      0.932862F,
      0.937863F,
      0.942503F,
      0.946806F,
      0.950795F,
      0.954492F,
      0.957917F,
      0.96109F,
      0.964028F,
      0.966747F,
      0.969265F,
      0.971594F,
      0.973749F,
      0.975743F,
      0.977587F,
      0.979293F,
      0.980869F,
      0.982327F,
      0.983675F,
      0.984921F,
      0.986072F,
      0.987136F,
      0.988119F,
      0.989027F,
      0.989867F,
      0.990642F,
      0.991359F,
      0.99202F,
      0.992631F,
      0.993196F,
      0.993718F,
      0.994199F,
      0.994644F,
      0.995055F,
      0.995434F,
      0.995784F,
      0.996108F,
      0.996407F,
      0.996682F,
      0.996937F,
      0.997172F,
      0.997389F,
      0.99759F,
      0.997775F,
      0.997946F,
      0.998104F,
      0.998249F,
      0.998384F,
      0.998508F,
      0.998623F,
      0.998728F,
      0.998826F,
      0.998916F,
      0.999F,
      0.999076F,
      0.999147F,
      0.999213F,
      0.999273F,
      0.999329F,
      0.999381F,
      0.999428F,
      0.999472F,
      0.999513F,
      0.99955F,
      0.999585F,
      0.999617F,
      0.999646F,
      0.999673F,
      0.999699F,
      0.999722F,
      0.999743F,
      0.999763F,
      0.999781F,
      0.999798F,
      0.999813F,
      0.999828F,
      0.999841F,
      0.999853F,
      0.999865F,
      0.999875F,
      0.999885F,
      0.999893F,
      0.999902F,
      0.999909F,
      0.999916F,
      0.999923F,
      0.999929F,
      0.999934F,
      0.999939F,
      0.999944F,
      0.999948F,
      0.999952F,
      0.999956F,
      0.999959F,
      0.999962F,
      0.999965F,
      0.999968F,
      0.99997F,
      0.999973F,
      0.999975F,
      0.999977F,
      0.999978F,
      0.99998F,
      0.999982F,
      0.999983F,
      0.999984F,
      0.999986F,
      0.999987F,
      0.999988F,
      0.999989F,
      0.99999F,
      0.99999F,
      0.999991F,
      0.999992F,
      0.999992F,
      0.999993F,
      0.999994F,
      0.999994F,
      0.999994F,
      0.999995F,
      0.999995F,
      0.999996F,
      0.999996F,
      0.999996F,
      0.999997F,
      0.999997F,
      0.999997F,
      0.999997F,
      0.999997F,
      0.999998F,
      0.999998F,
      0.999998F,
      0.999998F,
      0.999998F,
      0.999998F,
      0.999999F,
      0.999999F,
      0.999999F,
      0.999999F,
      0.999999F,
      0.999999F,
      0.999999F,
      0.999999F,
      0.999999F,
      0.999999F,
      0.999999F,
      0.999999F,
      0.999999F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F,
      1.0F
   };
   private final Rnn.Model model = Rnn.Holder.MODEL;
   private final float[] vadState = new float[this.model.vadGru.neurons];
   private final float[] noiseState = new float[this.model.noiseGru.neurons];
   private final float[] denoiseState = new float[this.model.denoiseGru.neurons];
   private final float[] denseOut = new float[128];
   private final float[] noiseInput = new float[384];
   private final float[] denoiseInput = new float[384];
   private final float[] vadOut = new float[1];
   private final float[] z = new float[128];
   private final float[] r = new float[128];
   private final float[] h = new float[128];

   float compute(float[] gains, float[] features) {
      compute(this.model.inputDense, this.denseOut, features);
      this.compute(this.model.vadGru, this.vadState, this.denseOut);
      compute(this.model.vadOutput, this.vadOut, this.vadState);
      int dense = this.model.inputDense.neurons;
      int vad = this.model.vadGru.neurons;
      int noise = this.model.noiseGru.neurons;
      System.arraycopy(this.denseOut, 0, this.noiseInput, 0, dense);
      System.arraycopy(this.vadState, 0, this.noiseInput, dense, vad);
      System.arraycopy(features, 0, this.noiseInput, dense + vad, 42);
      this.compute(this.model.noiseGru, this.noiseState, this.noiseInput);
      System.arraycopy(this.vadState, 0, this.denoiseInput, 0, vad);
      System.arraycopy(this.noiseState, 0, this.denoiseInput, vad, noise);
      System.arraycopy(features, 0, this.denoiseInput, vad + noise, 42);
      this.compute(this.model.denoiseGru, this.denoiseState, this.denoiseInput);
      compute(this.model.denoiseOutput, gains, this.denoiseState);
      return this.vadOut[0];
   }

   void reset() {
      Arrays.fill(this.vadState, 0.0F);
      Arrays.fill(this.noiseState, 0.0F);
      Arrays.fill(this.denoiseState, 0.0F);
   }

   private static void compute(Rnn.Dense layer, float[] output, float[] input) {
      int m = layer.inputs;
      float[] w = layer.weights;

      for (int i = 0; i < layer.neurons; i++) {
         float sum = layer.bias[i];
         int row = i * m;

         for (int j = 0; j < m; j++) {
            sum += w[row + j] * input[j];
         }

         output[i] = activate(layer.activation, 0.00390625F * sum);
      }
   }

   private void compute(Rnn.Gru gru, float[] state, float[] input) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      //
      // Bytecode:
      // 000: aload 1
      // 001: getfield net/millida/vendor/rnnoise/Rnn$Gru.inputs I
      // 004: istore 4
      // 006: aload 1
      // 007: getfield net/millida/vendor/rnnoise/Rnn$Gru.neurons I
      // 00a: istore 5
      // 00c: aload 1
      // 00d: getfield net/millida/vendor/rnnoise/Rnn$Gru.input [F
      // 010: astore 6
      // 012: aload 1
      // 013: getfield net/millida/vendor/rnnoise/Rnn$Gru.recurrent [F
      // 016: astore 7
      // 018: bipush 0
      // 019: istore 8
      // 01b: iload 8
      // 01d: iload 5
      // 01f: if_icmpge 092
      // 022: aload 1
      // 023: getfield net/millida/vendor/rnnoise/Rnn$Gru.bias [F
      // 026: iload 8
      // 028: faload
      // 029: fstore 9
      // 02b: iload 8
      // 02d: iload 4
      // 02f: imul
      // 030: istore 10
      // 032: iload 8
      // 034: iload 5
      // 036: imul
      // 037: istore 11
      // 039: bipush 0
      // 03a: istore 12
      // 03c: iload 12
      // 03e: iload 4
      // 040: if_icmpge 05b
      // 043: fload 9
      // 045: aload 6
      // 047: iload 10
      // 049: iload 12
      // 04b: iadd
      // 04c: faload
      // 04d: aload 3
      // 04e: iload 12
      // 050: faload
      // 051: fmul
      // 052: fadd
      // 053: fstore 9
      // 055: iinc 12 1
      // 058: goto 03c
      // 05b: bipush 0
      // 05c: istore 12
      // 05e: iload 12
      // 060: iload 5
      // 062: if_icmpge 07d
      // 065: fload 9
      // 067: aload 7
      // 069: iload 11
      // 06b: iload 12
      // 06d: iadd
      // 06e: faload
      // 06f: aload 2
      // 070: iload 12
      // 072: faload
      // 073: fmul
      // 074: fadd
      // 075: fstore 9
      // 077: iinc 12 1
      // 07a: goto 05e
      // 07d: aload 0
      // 07e: getfield net/millida/vendor/rnnoise/Rnn.z [F
      // 081: iload 8
      // 083: ldc 0.00390625
      // 085: fload 9
      // 087: fmul
      // 088: invokestatic net/millida/vendor/rnnoise/Rnn.sigmoid (F)F
      // 08b: fastore
      // 08c: iinc 8 1
      // 08f: goto 01b
      // 092: bipush 0
      // 093: istore 8
      // 095: iload 8
      // 097: iload 5
      // 099: if_icmpge 115
      // 09c: aload 1
      // 09d: getfield net/millida/vendor/rnnoise/Rnn$Gru.bias [F
      // 0a0: iload 5
      // 0a2: iload 8
      // 0a4: iadd
      // 0a5: faload
      // 0a6: fstore 9
      // 0a8: iload 5
      // 0aa: iload 8
      // 0ac: iadd
      // 0ad: iload 4
      // 0af: imul
      // 0b0: istore 10
      // 0b2: iload 5
      // 0b4: iload 8
      // 0b6: iadd
      // 0b7: iload 5
      // 0b9: imul
      // 0ba: istore 11
      // 0bc: bipush 0
      // 0bd: istore 12
      // 0bf: iload 12
      // 0c1: iload 4
      // 0c3: if_icmpge 0de
      // 0c6: fload 9
      // 0c8: aload 6
      // 0ca: iload 10
      // 0cc: iload 12
      // 0ce: iadd
      // 0cf: faload
      // 0d0: aload 3
      // 0d1: iload 12
      // 0d3: faload
      // 0d4: fmul
      // 0d5: fadd
      // 0d6: fstore 9
      // 0d8: iinc 12 1
      // 0db: goto 0bf
      // 0de: bipush 0
      // 0df: istore 12
      // 0e1: iload 12
      // 0e3: iload 5
      // 0e5: if_icmpge 100
      // 0e8: fload 9
      // 0ea: aload 7
      // 0ec: iload 11
      // 0ee: iload 12
      // 0f0: iadd
      // 0f1: faload
      // 0f2: aload 2
      // 0f3: iload 12
      // 0f5: faload
      // 0f6: fmul
      // 0f7: fadd
      // 0f8: fstore 9
      // 0fa: iinc 12 1
      // 0fd: goto 0e1
      // 100: aload 0
      // 101: getfield net/millida/vendor/rnnoise/Rnn.r [F
      // 104: iload 8
      // 106: ldc 0.00390625
      // 108: fload 9
      // 10a: fmul
      // 10b: invokestatic net/millida/vendor/rnnoise/Rnn.sigmoid (F)F
      // 10e: fastore
      // 10f: iinc 8 1
      // 112: goto 095
      // 115: bipush 0
      // 116: istore 8
      // 118: iload 8
      // 11a: iload 5
      // 11c: if_icmpge 1c5
      // 11f: aload 1
      // 120: getfield net/millida/vendor/rnnoise/Rnn$Gru.bias [F
      // 123: bipush 2
      // 124: iload 5
      // 126: imul
      // 127: iload 8
      // 129: iadd
      // 12a: faload
      // 12b: fstore 9
      // 12d: bipush 2
      // 12e: iload 5
      // 130: imul
      // 131: iload 8
      // 133: iadd
      // 134: iload 4
      // 136: imul
      // 137: istore 10
      // 139: bipush 2
      // 13a: iload 5
      // 13c: imul
      // 13d: iload 8
      // 13f: iadd
      // 140: iload 5
      // 142: imul
      // 143: istore 11
      // 145: bipush 0
      // 146: istore 12
      // 148: iload 12
      // 14a: iload 4
      // 14c: if_icmpge 167
      // 14f: fload 9
      // 151: aload 6
      // 153: iload 10
      // 155: iload 12
      // 157: iadd
      // 158: faload
      // 159: aload 3
      // 15a: iload 12
      // 15c: faload
      // 15d: fmul
      // 15e: fadd
      // 15f: fstore 9
      // 161: iinc 12 1
      // 164: goto 148
      // 167: bipush 0
      // 168: istore 12
      // 16a: iload 12
      // 16c: iload 5
      // 16e: if_icmpge 191
      // 171: fload 9
      // 173: aload 7
      // 175: iload 11
      // 177: iload 12
      // 179: iadd
      // 17a: faload
      // 17b: aload 2
      // 17c: iload 12
      // 17e: faload
      // 17f: fmul
      // 180: aload 0
      // 181: getfield net/millida/vendor/rnnoise/Rnn.r [F
      // 184: iload 12
      // 186: faload
      // 187: fmul
      // 188: fadd
      // 189: fstore 9
      // 18b: iinc 12 1
      // 18e: goto 16a
      // 191: aload 1
      // 192: getfield net/millida/vendor/rnnoise/Rnn$Gru.activation I
      // 195: ldc 0.00390625
      // 197: fload 9
      // 199: fmul
      // 19a: invokestatic net/millida/vendor/rnnoise/Rnn.activate (IF)F
      // 19d: fstore 9
      // 19f: aload 0
      // 1a0: getfield net/millida/vendor/rnnoise/Rnn.h [F
      // 1a3: iload 8
      // 1a5: aload 0
      // 1a6: getfield net/millida/vendor/rnnoise/Rnn.z [F
      // 1a9: iload 8
      // 1ab: faload
      // 1ac: aload 2
      // 1ad: iload 8
      // 1af: faload
      // 1b0: fmul
      // 1b1: fconst_1
      // 1b2: aload 0
      // 1b3: getfield net/millida/vendor/rnnoise/Rnn.z [F
      // 1b6: iload 8
      // 1b8: faload
      // 1b9: fsub
      // 1ba: fload 9
      // 1bc: fmul
      // 1bd: fadd
      // 1be: fastore
      // 1bf: iinc 8 1
      // 1c2: goto 118
      // 1c5: aload 0
      // 1c6: getfield net/millida/vendor/rnnoise/Rnn.h [F
      // 1c9: bipush 0
      // 1ca: aload 2
      // 1cb: bipush 0
      // 1cc: iload 5
      // 1ce: invokestatic java/lang/System.arraycopy (Ljava/lang/Object;ILjava/lang/Object;II)V
      // 1d1: return
   }

   private static float activate(int activation, float x) {
      if (activation == 1) {
         return sigmoid(x);
      } else if (activation == 0) {
         return tansig(x);
      } else {
         return x < 0.0F ? 0.0F : x;
      }
   }

   static float tansig(float x) {
      if (!(x < 8.0F)) {
         return 1.0F;
      } else if (!(x > -8.0F)) {
         return -1.0F;
      } else if (x != x) {
         return 0.0F;
      } else {
         float sign = 1.0F;
         if (x < 0.0F) {
            x = -x;
            sign = -1.0F;
         }

         int i = (int)Math.floor(0.5F + 25.0F * x);
         x -= 0.04F * i;
         float y = TANSIG[i];
         float dy = 1.0F - y * y;
         y += x * dy * (1.0F - y * x);
         return sign * y;
      }
   }

   static float sigmoid(float x) {
      return (float)(0.5 + 0.5 * tansig((float)(0.5 * x)));
   }

   private static final class Dense {
      final float[] bias;
      final float[] weights;
      final int inputs;
      final int neurons;
      final int activation;

      Dense(byte[] all, int biasAt, int weightsAt, int inputs, int neurons, int activation) {
         this.inputs = inputs;
         this.neurons = neurons;
         this.activation = activation;
         this.bias = new float[neurons];
         this.weights = new float[inputs * neurons];

         for (int i = 0; i < neurons; i++) {
            this.bias[i] = all[biasAt + i];

            for (int j = 0; j < inputs; j++) {
               this.weights[i * inputs + j] = all[weightsAt + j * neurons + i];
            }
         }
      }
   }

   private static final class Gru {
      final float[] bias;
      final float[] input;
      final float[] recurrent;
      final int inputs;
      final int neurons;
      final int activation;

      Gru(byte[] all, int biasAt, int inputAt, int recurrentAt, int inputs, int neurons, int activation) {
         this.inputs = inputs;
         this.neurons = neurons;
         this.activation = activation;
         int rows = 3 * neurons;
         this.bias = new float[rows];
         this.input = new float[rows * inputs];
         this.recurrent = new float[rows * neurons];

         for (int row = 0; row < rows; row++) {
            this.bias[row] = all[biasAt + row];

            for (int j = 0; j < inputs; j++) {
               this.input[row * inputs + j] = all[inputAt + j * rows + row];
            }

            for (int j = 0; j < neurons; j++) {
               this.recurrent[row * neurons + j] = all[recurrentAt + j * rows + row];
            }
         }
      }
   }

   private static final class Holder {
      static final Rnn.Model MODEL = new Rnn.Model(RnnoiseWeights.load());
   }

   private static final class Model {
      final Rnn.Dense inputDense;
      final Rnn.Gru vadGru;
      final Rnn.Gru noiseGru;
      final Rnn.Gru denoiseGru;
      final Rnn.Dense denoiseOutput;
      final Rnn.Dense vadOutput;

      Model(byte[] w) {
         // $VF: Couldn't be decompiled
         // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
         //
         // Bytecode:
         // 00: aload 0
         // 01: invokespecial java/lang/Object.<init> ()V
         // 04: aload 0
         // 05: new net/millida/vendor/rnnoise/Rnn$Dense
         // 08: dup
         // 09: aload 1
         // 0a: sipush 1008
         // 0d: bipush 0
         // 0e: bipush 42
         // 10: bipush 24
         // 12: bipush 0
         // 13: invokespecial net/millida/vendor/rnnoise/Rnn$Dense.<init> ([BIIIII)V
         // 16: putfield net/millida/vendor/rnnoise/Rnn$Model.inputDense Lnet/millida/vendor/rnnoise/Rnn$Dense;
         // 19: aload 0
         // 1a: new net/millida/vendor/rnnoise/Rnn$Gru
         // 1d: dup
         // 1e: aload 1
         // 1f: sipush 4488
         // 22: sipush 1032
         // 25: sipush 2760
         // 28: bipush 24
         // 2a: bipush 24
         // 2c: bipush 2
         // 2d: invokespecial net/millida/vendor/rnnoise/Rnn$Gru.<init> ([BIIIIII)V
         // 30: putfield net/millida/vendor/rnnoise/Rnn$Model.vadGru Lnet/millida/vendor/rnnoise/Rnn$Gru;
         // 33: aload 0
         // 34: new net/millida/vendor/rnnoise/Rnn$Gru
         // 37: dup
         // 38: aload 1
         // 39: sipush 24432
         // 3c: sipush 4560
         // 3f: sipush 17520
         // 42: bipush 90
         // 44: bipush 48
         // 46: bipush 2
         // 47: invokespecial net/millida/vendor/rnnoise/Rnn$Gru.<init> ([BIIIIII)V
         // 4a: putfield net/millida/vendor/rnnoise/Rnn$Model.noiseGru Lnet/millida/vendor/rnnoise/Rnn$Gru;
         // 4d: aload 0
         // 4e: new net/millida/vendor/rnnoise/Rnn$Gru
         // 51: dup
         // 52: aload 1
         // 53: ldc 85056
         // 55: sipush 24576
         // 58: ldc 57408
         // 5a: bipush 114
         // 5c: bipush 96
         // 5e: bipush 2
         // 5f: invokespecial net/millida/vendor/rnnoise/Rnn$Gru.<init> ([BIIIIII)V
         // 62: putfield net/millida/vendor/rnnoise/Rnn$Model.denoiseGru Lnet/millida/vendor/rnnoise/Rnn$Gru;
         // 65: aload 0
         // 66: new net/millida/vendor/rnnoise/Rnn$Dense
         // 69: dup
         // 6a: aload 1
         // 6b: ldc 87456
         // 6d: ldc 85344
         // 6f: bipush 96
         // 71: bipush 22
         // 73: bipush 1
         // 74: invokespecial net/millida/vendor/rnnoise/Rnn$Dense.<init> ([BIIIII)V
         // 77: putfield net/millida/vendor/rnnoise/Rnn$Model.denoiseOutput Lnet/millida/vendor/rnnoise/Rnn$Dense;
         // 7a: aload 0
         // 7b: new net/millida/vendor/rnnoise/Rnn$Dense
         // 7e: dup
         // 7f: aload 1
         // 80: ldc 87502
         // 82: ldc 87478
         // 84: bipush 24
         // 86: bipush 1
         // 87: bipush 1
         // 88: invokespecial net/millida/vendor/rnnoise/Rnn$Dense.<init> ([BIIIII)V
         // 8b: putfield net/millida/vendor/rnnoise/Rnn$Model.vadOutput Lnet/millida/vendor/rnnoise/Rnn$Dense;
         // 8e: return
      }
   }
}
