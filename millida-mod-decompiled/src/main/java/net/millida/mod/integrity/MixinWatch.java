/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.objectweb.asm.ClassReader
 *  org.objectweb.asm.ClassVisitor
 *  org.objectweb.asm.tree.ClassNode
 *  org.objectweb.asm.tree.FieldNode
 *  org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin
 *  org.spongepowered.asm.mixin.extensibility.IMixinInfo
 *  org.spongepowered.asm.service.MixinService
 */
package net.millida.mod.integrity;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.millida.core.integrity.ForeignPatches;
import net.millida.mod.compat.VersionGate;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

public final class MixinWatch
implements IMixinConfigPlugin {
    private static final String[][] OPTIONAL = new String[][]{{"HubPickMixin", null}, {"HubMcefModernMixin", "net/dimaskama/mcef/impl/MCEFApiImpl.class"}, {"HubMcefDragMixin", "org/cef/browser/CustomCefBrowserOsr.class"}, {"HubMcefFocusMixin", "net/dimaskama/mcef/impl/MCEFApiImpl.class"}, {"HubCinemaMcefMixin", "com/cinemamod/mcef/CefUtil.class"}, {"HubCinemaDownloadMixin", "com/cinemamod/mcef/MCEFDownloader.class"}, {"HubCinemaBrowserMixin", "com/cinemamod/mcef/MCEFBrowser.class"}};
    private String mixinPackage = "";

    public void onLoad(String mixinPackage) {
        this.mixinPackage = mixinPackage == null ? "" : mixinPackage;
    }

    public String getRefMapperConfig() {
        return null;
    }

    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!VersionGate.apply(mixinClassName)) {
            return false;
        }
        if (!mixinClassName.equals("net.millida.mod.mixin.HudWetWorldMixin")) {
            return true;
        }
        return MixinWatch.constantTrue("net/millida/mod/hud/HudWetTargets.class", "SUPPORTED");
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static boolean constantTrue(String resource, String field) {
        FieldNode candidate;
        ClassNode node = new ClassNode();
        try (InputStream stream = MixinService.getService().getResourceAsStream(resource);){
            if (stream == null) {
                boolean bl = false;
                return bl;
            }
            new ClassReader(MixinWatch.readAll(stream)).accept((ClassVisitor)node, 3);
        }
        catch (IOException | RuntimeException unreadable) {
            return false;
        }
        Iterator iterator = node.fields.iterator();
        do {
            if (!iterator.hasNext()) return false;
            candidate = (FieldNode)iterator.next();
        } while (!field.equals(candidate.name));
        return Integer.valueOf(1).equals(candidate.value);
    }

    private static byte[] readAll(InputStream stream) throws IOException {
        int read;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        while ((read = stream.read(buffer)) > 0) {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
        ForeignPatches.record(otherTargets);
    }

    public List<String> getMixins() {
        ArrayList<String> present = new ArrayList<String>();
        for (String[] optional : OPTIONAL) {
            String mixin = this.mixinPackage.replace('.', '/') + "/" + optional[0] + ".class";
            if (!MixinWatch.shipped(mixin) || optional[1] != null && !MixinWatch.shipped(optional[1])) continue;
            present.add(optional[0]);
        }
        return present.isEmpty() ? null : present;
    }

    private static boolean shipped(String resource) {
        InputStream stream;
        try {
            stream = MixinService.getService().getResourceAsStream(resource);
        }
        catch (RuntimeException unavailable) {
            return false;
        }
        if (stream == null) {
            return false;
        }
        try {
            stream.close();
        }
        catch (IOException ignored) {
            return true;
        }
        return true;
    }

    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}

