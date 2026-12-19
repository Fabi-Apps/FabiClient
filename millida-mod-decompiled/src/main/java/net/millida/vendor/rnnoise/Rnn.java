/*
 * Decompiled with CFR 0.152.
 */
package net.millida.vendor.rnnoise;

import java.util.Arrays;
import net.millida.vendor.rnnoise.RnnoiseWeights;

final class Rnn {
    static final int INPUT_SIZE = 42;
    static final int BANDS = 22;
    private static final int TANH = 0;
    private static final int SIGMOID = 1;
    private static final int RELU = 2;
    private static final int MAX_NEURONS = 128;
    private static final float WEIGHTS_SCALE = 0.00390625f;
    private static final float[] TANSIG = new float[]{0.0f, 0.039979f, 0.07983f, 0.119427f, 0.158649f, 0.197375f, 0.235496f, 0.272905f, 0.309507f, 0.345214f, 0.379949f, 0.413644f, 0.446244f, 0.4777f, 0.507977f, 0.53705f, 0.5649f, 0.591519f, 0.616909f, 0.641077f, 0.664037f, 0.685809f, 0.706419f, 0.725897f, 0.744277f, 0.761594f, 0.777888f, 0.793199f, 0.807569f, 0.82104f, 0.833655f, 0.845456f, 0.856485f, 0.866784f, 0.876393f, 0.885352f, 0.893698f, 0.901468f, 0.908698f, 0.91542f, 0.921669f, 0.927473f, 0.932862f, 0.937863f, 0.942503f, 0.946806f, 0.950795f, 0.954492f, 0.957917f, 0.96109f, 0.964028f, 0.966747f, 0.969265f, 0.971594f, 0.973749f, 0.975743f, 0.977587f, 0.979293f, 0.980869f, 0.982327f, 0.983675f, 0.984921f, 0.986072f, 0.987136f, 0.988119f, 0.989027f, 0.989867f, 0.990642f, 0.991359f, 0.99202f, 0.992631f, 0.993196f, 0.993718f, 0.994199f, 0.994644f, 0.995055f, 0.995434f, 0.995784f, 0.996108f, 0.996407f, 0.996682f, 0.996937f, 0.997172f, 0.997389f, 0.99759f, 0.997775f, 0.997946f, 0.998104f, 0.998249f, 0.998384f, 0.998508f, 0.998623f, 0.998728f, 0.998826f, 0.998916f, 0.999f, 0.999076f, 0.999147f, 0.999213f, 0.999273f, 0.999329f, 0.999381f, 0.999428f, 0.999472f, 0.999513f, 0.99955f, 0.999585f, 0.999617f, 0.999646f, 0.999673f, 0.999699f, 0.999722f, 0.999743f, 0.999763f, 0.999781f, 0.999798f, 0.999813f, 0.999828f, 0.999841f, 0.999853f, 0.999865f, 0.999875f, 0.999885f, 0.999893f, 0.999902f, 0.999909f, 0.999916f, 0.999923f, 0.999929f, 0.999934f, 0.999939f, 0.999944f, 0.999948f, 0.999952f, 0.999956f, 0.999959f, 0.999962f, 0.999965f, 0.999968f, 0.99997f, 0.999973f, 0.999975f, 0.999977f, 0.999978f, 0.99998f, 0.999982f, 0.999983f, 0.999984f, 0.999986f, 0.999987f, 0.999988f, 0.999989f, 0.99999f, 0.99999f, 0.999991f, 0.999992f, 0.999992f, 0.999993f, 0.999994f, 0.999994f, 0.999994f, 0.999995f, 0.999995f, 0.999996f, 0.999996f, 0.999996f, 0.999997f, 0.999997f, 0.999997f, 0.999997f, 0.999997f, 0.999998f, 0.999998f, 0.999998f, 0.999998f, 0.999998f, 0.999998f, 0.999999f, 0.999999f, 0.999999f, 0.999999f, 0.999999f, 0.999999f, 0.999999f, 0.999999f, 0.999999f, 0.999999f, 0.999999f, 0.999999f, 0.999999f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f};
    private final Model model = Holder.MODEL;
    private final float[] vadState;
    private final float[] noiseState;
    private final float[] denoiseState;
    private final float[] denseOut;
    private final float[] noiseInput;
    private final float[] denoiseInput;
    private final float[] vadOut;
    private final float[] z;
    private final float[] r;
    private final float[] h;

    Rnn() {
        this.vadState = new float[this.model.vadGru.neurons];
        this.noiseState = new float[this.model.noiseGru.neurons];
        this.denoiseState = new float[this.model.denoiseGru.neurons];
        this.denseOut = new float[128];
        this.noiseInput = new float[384];
        this.denoiseInput = new float[384];
        this.vadOut = new float[1];
        this.z = new float[128];
        this.r = new float[128];
        this.h = new float[128];
    }

    float compute(float[] gains, float[] features) {
        Rnn.compute(this.model.inputDense, this.denseOut, features);
        this.compute(this.model.vadGru, this.vadState, this.denseOut);
        Rnn.compute(this.model.vadOutput, this.vadOut, this.vadState);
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
        Rnn.compute(this.model.denoiseOutput, gains, this.denoiseState);
        return this.vadOut[0];
    }

    void reset() {
        Arrays.fill(this.vadState, 0.0f);
        Arrays.fill(this.noiseState, 0.0f);
        Arrays.fill(this.denoiseState, 0.0f);
    }

    private static void compute(Dense layer, float[] output, float[] input) {
        int m = layer.inputs;
        float[] w = layer.weights;
        for (int i = 0; i < layer.neurons; ++i) {
            float sum = layer.bias[i];
            int row = i * m;
            for (int j = 0; j < m; ++j) {
                sum += w[row + j] * input[j];
            }
            output[i] = Rnn.activate(layer.activation, 0.00390625f * sum);
        }
    }

    private void compute(Gru gru, float[] state, float[] input) {
        int j;
        int recRow;
        int inRow;
        float sum;
        int i;
        int m = gru.inputs;
        int n = gru.neurons;
        float[] wi = gru.input;
        float[] wr = gru.recurrent;
        for (i = 0; i < n; ++i) {
            sum = gru.bias[i];
            inRow = i * m;
            recRow = i * n;
            for (j = 0; j < m; ++j) {
                sum += wi[inRow + j] * input[j];
            }
            for (j = 0; j < n; ++j) {
                sum += wr[recRow + j] * state[j];
            }
            this.z[i] = Rnn.sigmoid(0.00390625f * sum);
        }
        for (i = 0; i < n; ++i) {
            sum = gru.bias[n + i];
            inRow = (n + i) * m;
            recRow = (n + i) * n;
            for (j = 0; j < m; ++j) {
                sum += wi[inRow + j] * input[j];
            }
            for (j = 0; j < n; ++j) {
                sum += wr[recRow + j] * state[j];
            }
            this.r[i] = Rnn.sigmoid(0.00390625f * sum);
        }
        for (i = 0; i < n; ++i) {
            sum = gru.bias[2 * n + i];
            inRow = (2 * n + i) * m;
            recRow = (2 * n + i) * n;
            for (j = 0; j < m; ++j) {
                sum += wi[inRow + j] * input[j];
            }
            for (j = 0; j < n; ++j) {
                sum += wr[recRow + j] * state[j] * this.r[j];
            }
            sum = Rnn.activate(gru.activation, 0.00390625f * sum);
            this.h[i] = this.z[i] * state[i] + (1.0f - this.z[i]) * sum;
        }
        System.arraycopy(this.h, 0, state, 0, n);
    }

    private static float activate(int activation, float x) {
        if (activation == 1) {
            return Rnn.sigmoid(x);
        }
        if (activation == 0) {
            return Rnn.tansig(x);
        }
        return x < 0.0f ? 0.0f : x;
    }

    static float tansig(float x) {
        if (!(x < 8.0f)) {
            return 1.0f;
        }
        if (!(x > -8.0f)) {
            return -1.0f;
        }
        if (x != x) {
            return 0.0f;
        }
        float sign = 1.0f;
        if (x < 0.0f) {
            x = -x;
            sign = -1.0f;
        }
        int i = (int)Math.floor(0.5f + 25.0f * x);
        float y = TANSIG[i];
        float dy = 1.0f - y * y;
        y += (x -= 0.04f * (float)i) * dy * (1.0f - y * x);
        return sign * y;
    }

    static float sigmoid(float x) {
        return (float)(0.5 + 0.5 * (double)Rnn.tansig((float)(0.5 * (double)x)));
    }

    private static final class Holder {
        static final Model MODEL = new Model(RnnoiseWeights.load());

        private Holder() {
        }
    }

    private static final class Model {
        final Dense inputDense;
        final Gru vadGru;
        final Gru noiseGru;
        final Gru denoiseGru;
        final Dense denoiseOutput;
        final Dense vadOutput;

        Model(byte[] w) {
            this.inputDense = new Dense(w, 1008, 0, 42, 24, 0);
            this.vadGru = new Gru(w, 4488, 1032, 2760, 24, 24, 2);
            this.noiseGru = new Gru(w, 24432, 4560, 17520, 90, 48, 2);
            this.denoiseGru = new Gru(w, 85056, 24576, 57408, 114, 96, 2);
            this.denoiseOutput = new Dense(w, 87456, 85344, 96, 22, 1);
            this.vadOutput = new Dense(w, 87502, 87478, 24, 1, 1);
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
            for (int row = 0; row < rows; ++row) {
                int j;
                this.bias[row] = all[biasAt + row];
                for (j = 0; j < inputs; ++j) {
                    this.input[row * inputs + j] = all[inputAt + j * rows + row];
                }
                for (j = 0; j < neurons; ++j) {
                    this.recurrent[row * neurons + j] = all[recurrentAt + j * rows + row];
                }
            }
        }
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
            for (int i = 0; i < neurons; ++i) {
                this.bias[i] = all[biasAt + i];
                for (int j = 0; j < inputs; ++j) {
                    this.weights[i * inputs + j] = all[weightsAt + j * neurons + i];
                }
            }
        }
    }
}

