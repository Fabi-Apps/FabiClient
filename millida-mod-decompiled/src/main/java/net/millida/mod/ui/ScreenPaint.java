/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_1309
 *  net.minecraft.class_1799
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_5348
 *  net.minecraft.class_640
 *  net.minecraft.class_7532
 *  net.minecraft.class_8685
 */
package net.millida.mod.ui;

import net.millida.core.hud.HudCanvas;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudItemKinds;
import net.millida.mod.hud.HudItems;
import net.millida.mod.hud.HudTextures;
import net.millida.mod.ui.GuiBatch;
import net.millida.mod.ui.GuiBlit;
import net.millida.mod.ui.HudEffectSprite;
import net.millida.mod.ui.Paint;
import net.millida.mod.ui.PlayerPreview;
import net.millida.mod.ui.PoseScale;
import net.minecraft.class_124;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5348;
import net.minecraft.class_640;
import net.minecraft.class_7532;
import net.minecraft.class_8685;

final class ScreenPaint
implements Paint,
HudCanvas {
    private final GuiBatch batch = new GuiBatch();
    private class_332 graphics;
    private class_327 font;

    ScreenPaint() {
    }

    ScreenPaint bind(class_332 graphics, class_327 font) {
        this.flush();
        this.graphics = graphics;
        this.font = font;
        return this;
    }

    @Override
    public void fill(int left, int top, int right, int bottom, int argb) {
        if (right > left && bottom > top) {
            this.batch.fill(this.graphics, left, top, right, bottom, argb);
        }
    }

    void flush() {
        if (this.graphics != null) {
            this.batch.flush(this.graphics);
        }
    }

    @Override
    public void text(String text, int x, int y, int argb, int scale, boolean bold) {
        this.flush();
        PoseScale.push(this.graphics);
        PoseScale.translate(this.graphics, x, y);
        PoseScale.scale(this.graphics, scale);
        if (bold) {
            this.graphics.method_51439(this.font, (class_2561)class_2561.method_43470((String)text).method_27692(class_124.field_1067), 0, 0, argb, false);
        } else {
            this.graphics.method_51433(this.font, text, 0, 0, argb, false);
        }
        PoseScale.pop(this.graphics);
    }

    @Override
    public int width(String text, boolean bold) {
        return bold ? this.font.method_27525((class_5348)class_2561.method_43470((String)text).method_27692(class_124.field_1067)) : this.font.method_1727(text);
    }

    @Override
    public boolean image(Object texture, int x, int y, int width, int height) {
        return this.batch.image(this.graphics, texture, x, y, width, height);
    }

    @Override
    public boolean imageTinted(Object texture, int x, int y, int width, int height, int argb) {
        return this.batch.tinted(this.graphics, texture, x, y, width, height, argb);
    }

    @Override
    public Object texture(String path) {
        return Compat.id("millida", path);
    }

    @Override
    public void openLink(String url) {
        GuiBlit.open(url);
    }

    @Override
    public void text(String text, int x, int y, int argb) {
        this.flush();
        this.graphics.method_51433(this.font, text, x, y, argb, false);
    }

    @Override
    public int textWidth(String text) {
        return this.font.method_1727(text);
    }

    @Override
    public void push() {
        PoseScale.push(this.graphics);
    }

    @Override
    public void translate(float x, float y) {
        PoseScale.translate(this.graphics, x, y);
    }

    @Override
    public void scale(float factor) {
        PoseScale.scale(this.graphics, factor);
    }

    @Override
    public void pop() {
        PoseScale.pop(this.graphics);
    }

    @Override
    public boolean item(Object stack, int x, int y) {
        if (!(stack instanceof class_1799)) {
            return false;
        }
        this.flush();
        this.graphics.method_51427((class_1799)stack, x, y);
        return true;
    }

    @Override
    public Object itemStack(String resourceId) {
        return HudItemKinds.stack(resourceId);
    }

    @Override
    public boolean face(Object skin, int x, int y, int size) {
        if (!(skin instanceof class_640) || size <= 0) {
            return false;
        }
        this.flush();
        class_7532.method_52722((class_332)this.graphics, (class_8685)HudItems.skin((class_640)skin), (int)x, (int)y, (int)size);
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public boolean entityHead(Object entity, int x, int y, int size) {
        if (!(entity instanceof class_1309) || size <= 0) {
            return false;
        }
        int[] box = PoseScale.screen(this.graphics, x, y, x + size, y + size);
        if (box == null || box[2] <= box[0] || box[3] <= box[1]) {
            return false;
        }
        this.flush();
        PoseScale.push(this.graphics);
        try {
            PoseScale.flatten(this.graphics);
            PlayerPreview.head(this.graphics, box[0], box[1], box[2], box[3], (class_1309)entity);
        }
        finally {
            PoseScale.pop(this.graphics);
        }
        return true;
    }

    @Override
    public boolean blur(int left, int top, int right, int bottom) {
        return false;
    }

    @Override
    public int guiScale() {
        return class_310.method_1551().method_22683().method_4495();
    }

    @Override
    public Object texture(String key, int width, int height, int[] argb) {
        this.flush();
        return HudTextures.upload(width, height, argb);
    }

    @Override
    public boolean image(Object texture, int x, int y, int width, int height, int argb) {
        return this.batch.tinted(this.graphics, texture, x, y, width, height, argb);
    }

    @Override
    public boolean imageRegion(Object texture, int x, int y, int width, int height, int textureWidth, int textureHeight, int u, int v, int regionWidth, int regionHeight, int argb) {
        return this.batch.region(this.graphics, texture, x, y, width, height, textureWidth, textureHeight, u, v, regionWidth, regionHeight, argb);
    }

    @Override
    public boolean textureUpdate(Object texture, String key, int width, int height, int[] argb) {
        this.flush();
        return HudTextures.update(texture, width, height, argb);
    }

    @Override
    public void clip(int left, int top, int right, int bottom) {
        this.flush();
        this.graphics.method_44379(left, top, right, bottom);
    }

    @Override
    public void unclip() {
        this.flush();
        this.graphics.method_44380();
    }

    @Override
    public boolean effectIcon(String effectId, int x, int y, int size) {
        if (this.graphics == null || effectId == null || !effectId.matches("[a-z0-9_]+") || size <= 0) {
            return false;
        }
        this.flush();
        return HudEffectSprite.draw(this.graphics, effectId, x, y, size);
    }
}

