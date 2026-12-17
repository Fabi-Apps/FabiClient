/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.web;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.millida.core.hud.HudCanvas;
import net.millida.core.web.WebCursor;

public interface WebEngine {
    public Stage stage();

    public float progress();

    public long downloadBytes();

    public String failure();

    public void install();

    public Page open(String var1);

    default public void warm() {
    }

    default public void cool() {
    }

    public static final class Certificate {
        public final boolean valid;
        public final String subject;
        public final String issuer;
        public final long validUntil;

        public Certificate(boolean valid, String subject, String issuer, long validUntil) {
            this.valid = valid;
            this.subject = subject == null ? "" : subject;
            this.issuer = issuer == null ? "" : issuer;
            this.validUntil = validUntil;
        }
    }

    public static final class Menu {
        public static final String BACK = "back";
        public static final String FORWARD = "forward";
        public static final String RELOAD = "reload";
        public static final String OPEN_LINK = "open_link";
        public static final String COPY_LINK = "copy_link";
        public static final String OPEN_IMAGE = "open_image";
        public static final String COPY_IMAGE = "copy_image";
        public static final String CUT = "cut";
        public static final String COPY = "copy";
        public static final String PASTE = "paste";
        public static final String SELECT_ALL = "select_all";
        public final float x;
        public final float y;
        public final String link;
        public final String image;
        public final List<Item> items;

        public Menu(float x, float y, String link, String image, List<Item> items) {
            this.x = x;
            this.y = y;
            this.link = link == null ? "" : link;
            this.image = image == null ? "" : image;
            this.items = Collections.unmodifiableList(new ArrayList<Item>(items));
        }

        public static final class Item {
            public final String command;
            public final boolean enabled;
            public final boolean groupStart;

            public Item(String command, boolean enabled, boolean groupStart) {
                this.command = command;
                this.enabled = enabled;
                this.groupStart = groupStart;
            }
        }
    }

    public static interface Page {
        public void load(String var1);

        public void back();

        public void forward();

        public void reload();

        public void stop();

        public boolean canBack();

        public boolean canForward();

        public String url();

        public String title();

        public boolean loading();

        public boolean draw(HudCanvas var1, float var2, float var3, float var4, float var5);

        public void mouseMoved(float var1, float var2);

        public void mouse(float var1, float var2, int var3, boolean var4);

        default public void mouseLeft() {
        }

        default public WebCursor cursor() {
            return WebCursor.ARROW;
        }

        public void scroll(float var1, float var2, double var3);

        public void key(int var1, boolean var2);

        public void type(char var1);

        public void focus(boolean var1);

        public Certificate certificate();

        public int cookies();

        public void clearSiteData();

        public String askedPermission();

        public String popupTarget();

        public boolean relays(String var1);

        public void answer(String var1, boolean var2);

        default public Menu menu() {
            return null;
        }

        default public void edit(String command) {
        }

        public void close();
    }

    public static enum Stage {
        MISSING,
        INSTALLING,
        RESTART,
        READY,
        FAILED;

    }
}

