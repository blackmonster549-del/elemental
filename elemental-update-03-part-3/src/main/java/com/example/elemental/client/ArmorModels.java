package com.example.elemental.client;

import com.example.elemental.Element;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/** Объёмные детали брони: рога, кристаллы, крылья, наплечники */
public class ArmorModels {
    private static void box(PartDefinition parent, String name, float x, float y, float z,
            float w, float h, float d, PartPose pose) {
        parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(32, 0).addBox(x, y, z, w, h, d), pose);
    }

    public static HumanoidModel<LivingEntity> create(Element element, EquipmentSlot slot) {
        float grow = slot == EquipmentSlot.LEGS ? 0.5F : 1.0F;
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(grow), 0.0F);
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition head = root.getChild("head");
        PartDefinition body = root.getChild("body");
        PartDefinition rightArm = root.getChild("right_arm");
        PartDefinition leftArm = root.getChild("left_arm");
        if (slot == EquipmentSlot.HEAD) {
            for (int side = -1; side <= 1; side += 2) {
                String n = side < 0 ? "r" : "l";
                switch (element) {
                    case FIRE -> {
                        box(head, "horn" + n, -1, -5, -1, 2, 5, 2,
                                PartPose.offsetAndRotation(side * 5.0F, -7, -1, 0, 0, side * 0.6F));
                        box(head, "tip" + n, -0.5F, -4, -0.5F, 1, 4, 1,
                                PartPose.offsetAndRotation(side * 8.0F, -11, -1, 0, 0, side * 0.2F));
                    }
                    case ICE -> {
                        box(head, "shard" + n, -1, -4, -1, 2, 4, 2,
                                PartPose.offsetAndRotation(side * 3.5F, -8.5F, -3, 0, 0, side * 0.35F));
                        box(head, "back" + n, -1, -5, -1, 2, 5, 2,
                                PartPose.offsetAndRotation(side * 3.0F, -8.5F, 3, -0.3F, 0, side * 0.25F));
                    }
                    case LIGHTNING -> {
                        for (int i = 0; i < 3; i++) {
                            box(head, "wing" + n + i, -0.5F, -1, 0, 1, 2, 7 - i,
                                    PartPose.offsetAndRotation(side * 5.5F, -6.0F + i * 2, -1, 0.55F - i * 0.25F, 0, 0));
                        }
                    }
                    default -> box(head, "crest" + n, -1, -3, -1, 2, 3, 2,
                            PartPose.offsetAndRotation(side * 5.0F, -7, -1, 0, 0, side * 0.25F));
                }
            }
            if (element == Element.ICE) box(head, "crown", -1, -5, -1, 2, 5, 2, PartPose.offset(0, -8.5F, -4));
            if (element != Element.ICE) box(head, "crest", -0.5F, -2, -4, 1, 2, 8, PartPose.offset(0, -8.5F, 0));
        }
        if (slot == EquipmentSlot.CHEST) {
            box(rightArm, "pauldron", -4.5F, -4, -3, 6, 4, 6, PartPose.ZERO);
            box(leftArm, "pauldron", -1.5F, -4, -3, 6, 4, 6, PartPose.ZERO);
            box(body, "core", -2, 2, -4, 4, 4, 1, PartPose.ZERO);
            if (element != Element.LIGHTNING) {
                float h = element == Element.FIRE ? 3 : 5;
                box(rightArm, "spike", -1, -h, -1, 2, h, 2,
                        PartPose.offsetAndRotation(-2.5F, -4, 0, 0, 0, -0.45F));
                box(leftArm, "spike", -1, -h, -1, 2, h, 2,
                        PartPose.offsetAndRotation(2.5F, -4, 0, 0, 0, 0.45F));
            } else {
                box(rightArm, "plate", -6, -2, -3, 2, 5, 6, PartPose.ZERO);
                box(leftArm, "plate", 4, -2, -3, 2, 5, 6, PartPose.ZERO);
            }
        }
        if (slot == EquipmentSlot.LEGS) {
            box(body, "buckle", -2, 9, -3.5F, 4, 3, 1, PartPose.ZERO);
            box(root.getChild("right_leg"), "knee", -1.5F, 4, -3.5F, 3, 3, 1, PartPose.ZERO);
            box(root.getChild("left_leg"), "knee", -1.5F, 4, -3.5F, 3, 3, 1, PartPose.ZERO);
        }
        if (slot == EquipmentSlot.FEET) {
            box(root.getChild("right_leg"), "cuff", -3, 7, -3, 6, 2, 6, PartPose.ZERO);
            box(root.getChild("left_leg"), "cuff", -3, 7, -3, 6, 2, 6, PartPose.ZERO);
        }
        return new HumanoidModel<>(LayerDefinition.create(mesh, 64, 32).bakeRoot());
    }
}
