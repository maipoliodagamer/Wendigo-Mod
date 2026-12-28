package dev.hollow.client;

import dev.hollow.HollowMod;
import dev.hollow.Wendigo;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;

public class WendigoModel extends HierarchicalModel<Wendigo> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(HollowMod.id("wendigo"), "main");
    private final ModelPart root, head, leftArm, rightArm, leftLeg, rightLeg;

    public WendigoModel(ModelPart root) {
        this.root = root;
        head = root.getChild("head");
        leftArm = root.getChild("left_arm");
        rightArm = root.getChild("right_arm");
        leftLeg = root.getChild("left_leg");
        rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8)
                .texOffs(0, 16).addBox(-2, -4, -8, 4, 3, 4), PartPose.offset(0, -8, 0));
        for (int side : new int[] {-1, 1}) {
            head.addOrReplaceChild("antler" + side, CubeListBuilder.create()
                    .texOffs(32, 0).addBox(-0.5f, -10, -0.5f, 1, 10, 1)
                    .texOffs(36, 0).addBox(-0.5f, -10, -3.5f, 1, 1, 3)
                    .texOffs(40, 0).addBox(side < 0 ? -5 : 0, -6, -0.5f, 5, 1, 1),
                    PartPose.offsetAndRotation(side * 3, -7, 0, 0, 0, side * 0.5f));
        }
        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-4, -14, -2, 8, 14, 4), PartPose.offset(0, 6, 0));
        for (int side : new int[] {-1, 1}) {
            String name = side < 0 ? "right" : "left";
            root.addOrReplaceChild(name + "_arm", CubeListBuilder.create()
                    .texOffs(24, 24).addBox(-1, 0, -1, 2, 20, 2), PartPose.offset(side * 5, -6, 0));
            root.addOrReplaceChild(name + "_leg", CubeListBuilder.create()
                    .texOffs(32, 24).addBox(-1.5f, 0, -1.5f, 3, 18, 3), PartPose.offset(side * 2, 6, 0));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(Wendigo entity, float swing, float amount, float age, float yaw, float pitch) {
        head.yRot = yaw * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD;
        float step = Mth.cos(swing * 0.6f) * amount;
        rightLeg.xRot = step;
        leftLeg.xRot = -step;
        float breathe = Mth.sin(age * 0.08f) * 0.05f;
        float strike = Mth.sin(attackTime * Mth.PI) * 1.8f;
        rightArm.xRot = -step - strike;
        leftArm.xRot = step - strike;
        rightArm.zRot = 0.08f + breathe;
        leftArm.zRot = -0.08f - breathe;
    }
}
