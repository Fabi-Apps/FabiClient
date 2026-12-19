package net.dimaskama.mcef.api;

import java.util.concurrent.CompletableFuture;

import org.cef.browser.CefBrowser;

import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;

/**
 * STUB de compilación — NO se empaqueta en el jar final.
 *
 * Sustituye al mod externo MCEF (net.dimaskama.mcef) durante la compilación.
 * En ejecución, el mod real de MCEF debe estar presente (los mixins que lo
 * usan son opcionales según MixinWatch.OPTIONAL).
 */
public interface MCEFApi {

    static CompletableFuture<MCEFApi> getInstanceFuture() {
        CompletableFuture<MCEFApi> future = new CompletableFuture<>();
        future.completeExceptionally(new IllegalStateException("MCEFApi stub"));
        return future;
    }

    static Initialization initialize() {
        throw new IllegalStateException("MCEFApi stub");
    }

    MCEFBrowser createBrowser(String url, boolean transparent);

    final class Initialization {
        public enum Stage {
            PENDING, DOWNLOADING, INITIALIZING, DONE, FAILED
        }

        public Stage getStage() {
            return Stage.FAILED;
        }

        public float getPercentage() {
            return 0.0f;
        }
    }
}
