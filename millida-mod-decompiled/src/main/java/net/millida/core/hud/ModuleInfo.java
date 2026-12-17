/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;

@Retention(value=RetentionPolicy.RUNTIME)
@Target(value={ElementType.TYPE})
public @interface ModuleInfo {
    public String id();

    public String name();

    public String description() default "";

    public HudCategory category();

    public HudGroup group();

    public int glfwKey() default 0;

    public boolean holdKey() default false;

    public boolean enabled() default false;

    public boolean premium() default false;

    public boolean cosmetic() default false;

    public String capability() default "";

    public Anchor[] at() default {};

    public int x() default 0;

    public int y() default 0;
}

