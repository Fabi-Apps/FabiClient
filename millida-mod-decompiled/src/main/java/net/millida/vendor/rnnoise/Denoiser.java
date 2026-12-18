package net.millida.vendor.rnnoise;

/**
 * STUB empaquetado del vendido RNNoise (librería C sin port Java disponible).
 *
 * process() devuelve 0.5f (probabilidad de voz neutra) para que el pipeline
 * de voz cargue y funcione sin supresión de ruido real.
 */
public final class Denoiser {

    public Denoiser() {
    }

    public float process(float[] input, int inputOffset, float[] output, int outputOffset) {
        return 0.5f;
    }

    public void reset() {
    }
}
