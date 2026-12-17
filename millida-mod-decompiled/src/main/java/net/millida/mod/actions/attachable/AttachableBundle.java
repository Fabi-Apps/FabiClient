/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.class_2960
 */
package net.millida.mod.actions.attachable;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import net.millida.mod.actions.attachable.TextureMeshes;
import net.millida.mod.actions.bedrock.EntityBundle;
import net.millida.mod.actions.molang.Molang;
import net.millida.mod.actions.molang.MolangExpr;
import net.minecraft.class_2960;

public final class AttachableBundle {
    public final class_2960 id;
    public final String identifier;
    public final EntityBundle bundle;
    public final MolangExpr parentSetup;
    public final Map<class_2960, Map<String, MolangExpr>> bindings;
    public final Map<class_2960, TextureMeshes.Spec> textureMeshes;
    public final Map<String, Integer> itemAux;
    public final String auxVariable;

    private AttachableBundle(class_2960 id, JsonObject root) {
        this.id = id;
        this.identifier = root.has("identifier") ? root.get("identifier").getAsString() : id.toString();
        this.bundle = EntityBundle.parse("attachable:" + this.identifier, root, id.toString());
        JsonObject scripts = root.has("scripts") && root.get("scripts").isJsonObject() ? root.getAsJsonObject("scripts") : new JsonObject();
        this.parentSetup = Molang.compile(scripts.get("parent_setup"), null);
        LinkedHashMap binds = new LinkedHashMap();
        JsonObject b = root.has("bone_bindings") && root.get("bone_bindings").isJsonObject() ? root.getAsJsonObject("bone_bindings") : new JsonObject();
        for (Map.Entry e : b.entrySet()) {
            class_2960 model = class_2960.method_12829((String)((String)e.getKey()));
            if (model == null || !((JsonElement)e.getValue()).isJsonObject()) continue;
            LinkedHashMap<String, MolangExpr> bones = new LinkedHashMap<String, MolangExpr>();
            for (Map.Entry bone : ((JsonElement)e.getValue()).getAsJsonObject().entrySet()) {
                MolangExpr expr = Molang.compile((JsonElement)bone.getValue(), null);
                if (expr == null) continue;
                bones.put(((String)bone.getKey()).toLowerCase(Locale.ROOT), expr);
            }
            binds.put(model, Collections.unmodifiableMap(bones));
        }
        this.bindings = Collections.unmodifiableMap(binds);
        this.textureMeshes = TextureMeshes.parse(root.get("texture_meshes"));
        LinkedHashMap<String, Integer> aux = new LinkedHashMap<String, Integer>();
        if (root.has("item_aux") && root.get("item_aux").isJsonObject()) {
            for (Map.Entry ex : root.getAsJsonObject("item_aux").entrySet()) {
                aux.put((String)ex.getKey(), ((JsonElement)ex.getValue()).getAsInt());
            }
        }
        this.itemAux = Collections.unmodifiableMap(aux);
        this.auxVariable = root.has("aux_variable") ? root.get("aux_variable").getAsString() : null;
    }

    static AttachableBundle parse(class_2960 id, JsonObject root) {
        return new AttachableBundle(id, root);
    }

    public boolean wornOnly() {
        for (Map<String, MolangExpr> b : this.bindings.values()) {
            if (b.isEmpty()) continue;
            return false;
        }
        return true;
    }

    public boolean drawable() {
        return !this.bundle.geometry.isEmpty() && !this.bundle.renderControllers.isEmpty();
    }

    public String toString() {
        return "AttachableBundle[" + this.identifier + "]";
    }
}

