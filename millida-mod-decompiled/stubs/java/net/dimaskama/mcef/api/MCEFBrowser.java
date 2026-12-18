package net.dimaskama.mcef.api;

import org.cef.browser.CefBrowser;

import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;

/**
 * STUB de compilación — NO se empaqueta en el jar final (ver MCEFApi).
 */
public interface MCEFBrowser {

    CefBrowser getCefBrowser();

    GpuTexture getTexture();

    GpuTextureView getTextureView();

    void resize(int width, int height);

    void setFocus(boolean focused);

    void onMouseScrolled(int x, int y, double amount);

    void close();

    boolean doClose();
}
