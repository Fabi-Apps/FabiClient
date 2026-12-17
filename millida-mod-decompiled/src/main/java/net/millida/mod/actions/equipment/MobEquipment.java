/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11677
 *  net.minecraft.class_1299
 *  net.minecraft.class_5601
 */
package net.millida.mod.actions.equipment;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_11677;
import net.minecraft.class_1299;
import net.minecraft.class_5601;

public final class MobEquipment {
    public static final MobEquipment DEFAULT = new Builder().build();
    private static final Map<class_1299<?>, MobEquipment> BY_TYPE = new ConcurrentHashMap();
    public final String rightItemBone;
    public final String leftItemBone;
    public final String headBone;
    public final String bodyBone;
    public final String rightArmBone;
    public final String leftArmBone;
    public final String rightLegBone;
    public final String leftLegBone;
    public final class_11677<class_5601> armor;
    public final class_11677<class_5601> babyArmor;
    public final boolean headItems;
    public final float itemScale;
    public final boolean mainHandRight;

    private MobEquipment(Builder b) {
        this.rightItemBone = b.rightItem;
        this.leftItemBone = b.leftItem;
        this.headBone = b.head;
        this.bodyBone = b.body;
        this.rightArmBone = b.rightArm;
        this.leftArmBone = b.leftArm;
        this.rightLegBone = b.rightLeg;
        this.leftLegBone = b.leftLeg;
        this.armor = b.armor;
        this.babyArmor = b.babyArmor;
        this.headItems = b.headItems;
        this.itemScale = b.itemScale;
        this.mainHandRight = b.mainHandRight;
    }

    public static MobEquipment get(class_1299<?> type) {
        return BY_TYPE.getOrDefault(type, DEFAULT);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static void humanoid(class_1299<?> type, class_11677<class_5601> armor, class_11677<class_5601> babyArmor) {
        MobEquipment.builder().armor(armor, babyArmor).register(type);
    }

    public static final class Builder {
        private String rightItem = "rightitem";
        private String leftItem = "leftitem";
        private String head = "head";
        private String body = "body";
        private String rightArm = "rightarm";
        private String leftArm = "leftarm";
        private String rightLeg = "rightleg";
        private String leftLeg = "leftleg";
        private class_11677<class_5601> armor;
        private class_11677<class_5601> babyArmor;
        private boolean headItems;
        private float itemScale = 1.0f;
        private boolean mainHandRight;

        public Builder hands(String right, String left) {
            this.rightItem = right;
            this.leftItem = left;
            return this;
        }

        public Builder bodyBones(String head, String body, String rightArm, String leftArm, String rightLeg, String leftLeg) {
            this.head = head;
            this.body = body;
            this.rightArm = rightArm;
            this.leftArm = leftArm;
            this.rightLeg = rightLeg;
            this.leftLeg = leftLeg;
            return this;
        }

        public Builder armor(class_11677<class_5601> adult, class_11677<class_5601> baby) {
            this.armor = adult;
            this.babyArmor = baby;
            this.headItems = true;
            return this;
        }

        public Builder headItems(boolean enabled) {
            this.headItems = enabled;
            return this;
        }

        public Builder itemScale(float scale) {
            this.itemScale = scale;
            return this;
        }

        public Builder mainHandAlwaysRight() {
            this.mainHandRight = true;
            return this;
        }

        public MobEquipment build() {
            return new MobEquipment(this);
        }

        public MobEquipment register(class_1299<?> type) {
            MobEquipment e = this.build();
            BY_TYPE.put(type, e);
            return e;
        }
    }
}

