/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package net.millida.mod.actions;

import net.minecraft.class_2960;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ActionsCommon {
    public static final String NAMESPACE = "ans";
    public static final Logger LOGGER = LoggerFactory.getLogger((String)"FabiClient Actions");

    private ActionsCommon() {
    }

    public static class_2960 id(String path) {
        return class_2960.method_60655((String)NAMESPACE, (String)path);
    }
}

