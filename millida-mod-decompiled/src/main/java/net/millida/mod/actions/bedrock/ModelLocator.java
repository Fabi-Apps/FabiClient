/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  software.bernie.geckolib.cache.model.GeoBone
 */
package net.millida.mod.actions.bedrock;

import software.bernie.geckolib.cache.model.GeoBone;

public record ModelLocator(GeoBone parent, String name, float offsetX, float offsetY, float offsetZ, float rotX, float rotY, float rotZ) {
}

