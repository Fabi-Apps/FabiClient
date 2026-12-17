/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.actions.molang;

import net.millida.mod.actions.molang.MolangActorRef;

public record AttachableContext(String itemSlot, MolangActorRef owner, String ownerIdentifier, boolean firstPerson, boolean parentSetup) {
    public Object value(String name) {
        return switch (name) {
            case "item_slot" -> this.itemSlot;
            case "owning_entity" -> this.owner;
            case "is_first_person" -> this.firstPerson ? 1.0 : 0.0;
            default -> null;
        };
    }
}

