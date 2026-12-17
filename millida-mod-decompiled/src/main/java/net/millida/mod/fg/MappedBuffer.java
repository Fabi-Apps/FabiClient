/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import java.nio.ByteBuffer;

public interface MappedBuffer
extends AutoCloseable {
    public ByteBuffer data();

    @Override
    public void close();
}

