/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.millida.core.animation.AnimationClip;
import net.millida.core.animation.AnimationCodec;
import net.millida.core.hud.visual.fx.kill.KillModel;
import net.millida.core.model.GeometryCodec;
import net.millida.core.model.GeometryMesh;
import net.millida.core.model.GeometryModel;
import net.millida.core.model.MeshBuilder;
import net.millida.core.model.MeshPose;
import net.millida.core.skin.PngImage;

public final class KillModels {
    public static final String SHARK = "shark";
    public static final String TENTACLE = "tentacle";
    public static final String STORM_CLOUD = "storm_cloud";
    public static final String FIRE_SCYTHE = "fire_scythe";
    public static final String ICE_CRYSTAL = "ice_crystal";
    public static final String ICE_SWORD = "ice_sword";
    public static final String SOUL_CRYSTAL = "soul_crystal";
    public static final String ICE_BLOCK = "ice_block";
    public static final String VOID_ORB = "void_orb";
    public static final String CAGE = "cage";
    public static final String FOLDER = "kill/";
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final Set<String> KNOWN = new HashSet<String>(Arrays.asList("shark", "tentacle", "storm_cloud", "fire_scythe", "ice_crystal", "ice_sword", "soul_crystal", "ice_block", "void_orb", "cage"));
    private static final Map<String, KillModel> CACHE = new HashMap<String, KillModel>();
    private static final Set<String> MISSING = new HashSet<String>();
    private static volatile Source source;

    private KillModels() {
    }

    public static void source(Source reader) {
        source = reader;
    }

    static synchronized KillModel get(String name) {
        KillModel made;
        KillModel known = CACHE.get(name);
        if (known != null || MISSING.contains(name) || !KNOWN.contains(name)) {
            return known;
        }
        Source reader = source;
        if (reader == null) {
            return null;
        }
        try {
            made = KillModels.load(name, reader);
        }
        catch (RuntimeException broken) {
            made = null;
        }
        if (made == null) {
            MISSING.add(name);
            return null;
        }
        CACHE.put(name, made);
        return made;
    }

    static KillModel load(String name, Source reader) {
        byte[] geometryBytes = reader.read(FOLDER + name + ".geo.json");
        byte[] textureBytes = reader.read(FOLDER + name + ".png");
        if (geometryBytes == null || textureBytes == null) {
            return null;
        }
        GeometryModel geometry = GeometryCodec.parseSingle(new String(geometryBytes, UTF8));
        PngImage image = PngImage.read(textureBytes);
        if (geometry == null || image == null) {
            return null;
        }
        GeometryMesh mesh = MeshBuilder.build(geometry);
        if (mesh.quadCount() <= 0) {
            return null;
        }
        byte[] animationBytes = reader.read(FOLDER + name + ".animation.json");
        Map<String, AnimationClip> clips = animationBytes == null ? Collections.emptyMap() : AnimationCodec.parse(new String(animationBytes, UTF8));
        return new KillModel(name, new MeshPose(mesh), clips, image.width(), image.height(), image.pixels());
    }

    public static synchronized void forget() {
        CACHE.clear();
        MISSING.clear();
    }

    public static interface Source {
        public byte[] read(String var1);
    }
}

