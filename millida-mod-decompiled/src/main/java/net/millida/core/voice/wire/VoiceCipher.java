/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.wire;

import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class VoiceCipher {
    public static final int GCM_IV_BYTES = 12;
    public static final int GCM_TAG_BITS = 128;
    public static final int CBC_IV_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final ThreadLocal<Cipher> GCM = new ThreadLocal();
    private static final ThreadLocal<Cipher> CBC = new ThreadLocal();
    private final byte[] key;
    private final boolean gcm;
    private final SecretKeySpec spec;

    private VoiceCipher(byte[] key, boolean gcm) {
        if (key == null || key.length != 16 && key.length != 32) {
            throw new IllegalArgumentException("voice secret must be 16 or 32 bytes");
        }
        this.key = (byte[])key.clone();
        this.gcm = gcm;
        this.spec = new SecretKeySpec(this.key, "AES");
    }

    public static VoiceCipher gcm(byte[] key) {
        return new VoiceCipher(key, true);
    }

    public static VoiceCipher cbc(byte[] key) {
        return new VoiceCipher(key, false);
    }

    public byte[] key() {
        return (byte[])this.key.clone();
    }

    public boolean isGcm() {
        return this.gcm;
    }

    public byte[] encrypt(byte[] plain) throws GeneralSecurityException {
        byte[] iv = new byte[this.gcm ? 12 : 16];
        RANDOM.nextBytes(iv);
        Cipher cipher = VoiceCipher.instance(this.gcm);
        if (this.gcm) {
            cipher.init(1, (Key)this.spec, new GCMParameterSpec(128, iv));
        } else {
            cipher.init(1, (Key)this.spec, new IvParameterSpec(iv));
        }
        byte[] sealed = cipher.doFinal(plain);
        byte[] out = new byte[iv.length + sealed.length];
        System.arraycopy(iv, 0, out, 0, iv.length);
        System.arraycopy(sealed, 0, out, iv.length, sealed.length);
        return out;
    }

    public byte[] decrypt(byte[] payload) throws GeneralSecurityException {
        int ivBytes;
        int n = ivBytes = this.gcm ? 12 : 16;
        if (payload == null || payload.length <= ivBytes) {
            throw new GeneralSecurityException("payload shorter than its IV");
        }
        byte[] iv = Arrays.copyOfRange(payload, 0, ivBytes);
        Cipher cipher = VoiceCipher.instance(this.gcm);
        if (this.gcm) {
            cipher.init(2, (Key)this.spec, new GCMParameterSpec(128, iv));
        } else {
            cipher.init(2, (Key)this.spec, new IvParameterSpec(iv));
        }
        return cipher.doFinal(payload, ivBytes, payload.length - ivBytes);
    }

    static Cipher instance(boolean gcm) throws GeneralSecurityException {
        ThreadLocal<Cipher> slot = gcm ? GCM : CBC;
        Cipher cipher = slot.get();
        if (cipher == null) {
            cipher = Cipher.getInstance(gcm ? "AES/GCM/NoPadding" : "AES/CBC/PKCS5Padding");
            slot.set(cipher);
        }
        return cipher;
    }
}

