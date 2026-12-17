/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1304
 */
package net.millida.mod.actions.attachable;

import java.util.Locale;
import net.millida.mod.actions.attachable.Attachables;
import net.millida.mod.actions.molang.AttachableContext;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangQueries;
import net.minecraft.class_1304;

public final class AttachableQueries {
    private AttachableQueries() {
    }

    public static void install() {
        MolangQueries.simple("is_attached", c -> c.attachable != null && !c.attachable.parentSetup() ? 1.0 : 0.0);
        MolangQueries.simple("is_attached_to_entity", c -> c.attachable != null && !c.attachable.parentSetup() ? 1.0 : 0.0);
        MolangQueries.simple("is_first_person", c -> (c.attachable != null ? !c.attachable.firstPerson() : !c.firstPerson) ? 0.0 : 1.0);
        MolangQueries.register("is_owner_identifier_any", a -> c -> {
            AttachableContext ac = c.attachable;
            if (ac == null) {
                return 0.0;
            }
            for (String s : MolangQueries.strings(a, 0, c)) {
                Object id;
                Object object = id = s.contains(":") ? s : "minecraft:" + s;
                if (!((String)id).toLowerCase(Locale.ROOT).equals(ac.ownerIdentifier())) continue;
                return 1.0;
            }
            return 0.0;
        });
        MolangQueries.register("armor_damage_slot", a -> c -> {
            if (c.entity != null && a.length != 0) {
                class_1304 s = switch ((int)a[0].eval(c)) {
                    case 0 -> class_1304.field_6169;
                    case 1 -> class_1304.field_6174;
                    case 2 -> class_1304.field_6172;
                    case 3 -> class_1304.field_6166;
                    default -> class_1304.field_48824;
                };
                return c.entity.method_6118(s).method_7919();
            }
            return 0.0;
        });
        MolangQueries.registerString("item_slot_to_bone_name", a -> new MolangQueries.Bound(){

            @Override
            public double eval(MolangContext c) {
                return 0.0;
            }

            @Override
            public Object value(MolangContext c) {
                String slot = a.length > 0 ? MolangQueries.string(a[0], c) : "";
                return Attachables.slotBone(c.actor == null ? null : c.actor.method_5864(), slot.toLowerCase(Locale.ROOT));
            }
        });
    }
}

