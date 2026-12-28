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
    private final ModelPart root, head, jaw, leftArm, rightArm, leftLeg, rightLeg;

    public WendigoModel(ModelPart root) {
        this.root = root;
        head = root.getChild("head");
        jaw = head.getChild("jaw");
        leftArm = root.getChild("left_arm");
        rightArm = root.getChild("right_arm");
        leftLeg = root.getChild("left_leg");
        rightLeg = root.getChild("right_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(208, 21).addBox(-3, -6, -5, 6, 6, 6)
                .texOffs(50, 48).addBox(-4, -6, -6, 3, 1, 2)
                .texOffs(50, 48).addBox(1, -6, -6, 3, 1, 2)
                .texOffs(102, 37).addBox(-2, -2, -11, 4, 3, 6)
                .texOffs(214, 37).addBox(-1, -1, -16, 2, 2, 5)
                .texOffs(10, 48).addBox(-2, 1, -10, 1, 4, 1)
                .texOffs(10, 48).addBox(1, 1, -10, 1, 4, 1)
                .texOffs(46, 48).addBox(-1, 1, -15, 1, 2, 1)
                .texOffs(46, 48).addBox(0, 1, -13, 1, 2, 1)
                .texOffs(148, 21).addBox(-4, -2, -1, 8, 7, 6)
                .texOffs(86, 0).addBox(-5, -3, 0, 10, 12, 6),
                PartPose.offsetAndRotation(0f, -19f, -7f, 0f, 0f, 0f));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
                .texOffs(36, 37).addBox(-2, 0, -9, 4, 1, 9)
                .texOffs(36, 48).addBox(-1, 0, -12, 2, 1, 3)
                .texOffs(32, 48).addBox(-2, -3, -8, 1, 3, 1)
                .texOffs(32, 48).addBox(1, -3, -8, 1, 3, 1)
                .texOffs(46, 48).addBox(-1, -2, -12, 1, 2, 1)
                .texOffs(46, 48).addBox(0, -2, -10, 1, 2, 1),
                PartPose.offsetAndRotation(0f, 2f, -3f, 0.55f, 0f, 0f));
        PartDefinition r_antler = head.addOrReplaceChild("r_antler", CubeListBuilder.create()
                .texOffs(96, 21).addBox(-1, -11, -1, 2, 11, 2),
                PartPose.offsetAndRotation(-2f, -6f, -1f, -0.35f, 0f, -0.9f));
        PartDefinition r_tineA = r_antler.addOrReplaceChild("r_tineA", CubeListBuilder.create()
                .texOffs(92, 37).addBox(0, -8, 0, 1, 8, 1),
                PartPose.offsetAndRotation(0f, -4f, 0f, 1.2f, 0f, 0f));
        PartDefinition r_tineE = r_antler.addOrReplaceChild("r_tineE", CubeListBuilder.create()
                .texOffs(188, 37).addBox(0, -7, 0, 1, 7, 1),
                PartPose.offsetAndRotation(0f, -8f, 0f, 0f, 0f, 1.1f));
        PartDefinition r_beam = r_antler.addOrReplaceChild("r_beam", CubeListBuilder.create()
                .texOffs(80, 21).addBox(-1, -12, -1, 2, 12, 2),
                PartPose.offsetAndRotation(0f, -11f, 0f, 0.25f, 0f, 0.75f));
        PartDefinition r_tineB = r_beam.addOrReplaceChild("r_tineB", CubeListBuilder.create()
                .texOffs(32, 37).addBox(0, -9, 0, 1, 9, 1),
                PartPose.offsetAndRotation(0f, -3f, 0f, 0.3f, 0f, -1.0f));
        PartDefinition r_tineC = r_beam.addOrReplaceChild("r_tineC", CubeListBuilder.create()
                .texOffs(188, 37).addBox(0, -7, 0, 1, 7, 1),
                PartPose.offsetAndRotation(0f, -12f, 0f, 0.5f, 0f, 0.7f));
        PartDefinition r_tineD = r_beam.addOrReplaceChild("r_tineD", CubeListBuilder.create()
                .texOffs(188, 37).addBox(0, -7, 0, 1, 7, 1),
                PartPose.offsetAndRotation(0f, -8f, 0f, -0.7f, 0f, -0.4f));
        PartDefinition l_antler = head.addOrReplaceChild("l_antler", CubeListBuilder.create()
                .texOffs(96, 21).addBox(-1, -11, -1, 2, 11, 2),
                PartPose.offsetAndRotation(2f, -6f, -1f, -0.35f, 0f, 0.9f));
        PartDefinition l_tineA = l_antler.addOrReplaceChild("l_tineA", CubeListBuilder.create()
                .texOffs(92, 37).addBox(0, -8, 0, 1, 8, 1),
                PartPose.offsetAndRotation(0f, -4f, 0f, 1.2f, 0f, 0f));
        PartDefinition l_tineE = l_antler.addOrReplaceChild("l_tineE", CubeListBuilder.create()
                .texOffs(188, 37).addBox(0, -7, 0, 1, 7, 1),
                PartPose.offsetAndRotation(0f, -8f, 0f, 0f, 0f, -1.1f));
        PartDefinition l_beam = l_antler.addOrReplaceChild("l_beam", CubeListBuilder.create()
                .texOffs(80, 21).addBox(-1, -12, -1, 2, 12, 2),
                PartPose.offsetAndRotation(0f, -11f, 0f, 0.25f, 0f, -0.75f));
        PartDefinition l_tineB = l_beam.addOrReplaceChild("l_tineB", CubeListBuilder.create()
                .texOffs(32, 37).addBox(0, -9, 0, 1, 9, 1),
                PartPose.offsetAndRotation(0f, -3f, 0f, 0.3f, 0f, 1.0f));
        PartDefinition l_tineC = l_beam.addOrReplaceChild("l_tineC", CubeListBuilder.create()
                .texOffs(188, 37).addBox(0, -7, 0, 1, 7, 1),
                PartPose.offsetAndRotation(0f, -12f, 0f, 0.5f, 0f, -0.7f));
        PartDefinition l_tineD = l_beam.addOrReplaceChild("l_tineD", CubeListBuilder.create()
                .texOffs(188, 37).addBox(0, -7, 0, 1, 7, 1),
                PartPose.offsetAndRotation(0f, -8f, 0f, -0.7f, 0f, 0.4f));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 37).addBox(-5, -3, -3, 10, 5, 6)
                .texOffs(24, 21).addBox(-6, -3, -4, 12, 8, 8)
                .texOffs(88, 21).addBox(-1, -14, 0, 2, 12, 2)
                .texOffs(118, 0).addBox(-8, -21, -4, 16, 9, 9)
                .texOffs(16, 0).addBox(-9, -22, -5, 18, 9, 11)
                .texOffs(96, 37).addBox(-1, -13, -4, 2, 8, 1)
                .texOffs(60, 48).addBox(-6, -13, -4, 5, 1, 1)
                .texOffs(60, 48).addBox(1, -13, -4, 5, 1, 1)
                .texOffs(240, 37).addBox(-6, -13, -3, 1, 1, 5)
                .texOffs(240, 37).addBox(5, -13, -3, 1, 1, 5)
                .texOffs(60, 48).addBox(-6, -10, -4, 5, 1, 1)
                .texOffs(60, 48).addBox(1, -10, -4, 5, 1, 1)
                .texOffs(240, 37).addBox(-6, -10, -3, 1, 1, 5)
                .texOffs(240, 37).addBox(5, -10, -3, 1, 1, 5)
                .texOffs(60, 48).addBox(-6, -7, -4, 5, 1, 1)
                .texOffs(60, 48).addBox(1, -7, -4, 5, 1, 1)
                .texOffs(240, 37).addBox(-6, -7, -3, 1, 1, 5)
                .texOffs(240, 37).addBox(5, -7, -3, 1, 1, 5)
                .texOffs(26, 48).addBox(0, -18, 3, 1, 2, 2)
                .texOffs(26, 48).addBox(0, -14, 3, 1, 2, 2)
                .texOffs(26, 48).addBox(0, -10, 2, 1, 2, 2)
                .texOffs(26, 48).addBox(0, -6, 2, 1, 2, 2)
                .texOffs(228, 37).addBox(-2, -11, -2, 4, 5, 2)
                .texOffs(192, 37).addBox(-1, -6, -3, 1, 7, 1)
                .texOffs(210, 37).addBox(1, -8, -3, 1, 6, 1)
                .texOffs(0, 48).addBox(0, -19, 4, 1, 1, 4)
                .texOffs(0, 48).addBox(0, -15, 4, 1, 1, 4)
                .texOffs(0, 48).addBox(0, -11, 3, 1, 1, 4)
                .texOffs(62, 37).addBox(-7, -13, 3, 14, 9, 1)
                .texOffs(166, 37).addBox(-5, 0, -2, 10, 8, 1),
                PartPose.offsetAndRotation(0f, 2f, 0f, 0.3f, 0f, 0f));
        PartDefinition right_arm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(184, 21).addBox(-3, -3, -3, 6, 6, 6)
                .texOffs(196, 0).addBox(-4, -4, -4, 8, 9, 8)
                .texOffs(0, 0).addBox(-2, 0, -2, 4, 17, 4)
                .texOffs(0, 21).addBox(-3, 1, -3, 6, 10, 6),
                PartPose.offsetAndRotation(-11f, -15f, -5f, 0f, 0f, 0.16f));
        PartDefinition right_fore = right_arm.addOrReplaceChild("right_fore", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-2, 0, -2, 3, 15, 3)
                .texOffs(144, 37).addBox(-3, 13, -3, 6, 4, 5)
                .texOffs(104, 21).addBox(-3, 0, -3, 5, 8, 5)
                .texOffs(196, 37).addBox(-1, 0, 2, 1, 1, 6)
                .texOffs(0, 48).addBox(-1, 4, 2, 1, 1, 4),
                PartPose.offsetAndRotation(0f, 16f, 0f, -0.5f, 0f, 0f));
        PartDefinition right_claw0 = right_fore.addOrReplaceChild("right_claw0", CubeListBuilder.create()
                .texOffs(176, 21).addBox(-1, 0, -1, 2, 10, 2),
                PartPose.offsetAndRotation(-2f, 16f, -1f, -0.15f, 0f, 0.36f));
        PartDefinition right_tip0 = right_claw0.addOrReplaceChild("right_tip0", CubeListBuilder.create()
                .texOffs(210, 37).addBox(0, 0, 0, 1, 6, 1),
                PartPose.offsetAndRotation(0f, 10f, 0f, -0.8f, 0f, 0f));
        PartDefinition right_claw1 = right_fore.addOrReplaceChild("right_claw1", CubeListBuilder.create()
                .texOffs(176, 21).addBox(-1, 0, -1, 2, 10, 2),
                PartPose.offsetAndRotation(0f, 16f, -1f, -0.15f, 0f, 0.0f));
        PartDefinition right_tip1 = right_claw1.addOrReplaceChild("right_tip1", CubeListBuilder.create()
                .texOffs(210, 37).addBox(0, 0, 0, 1, 6, 1),
                PartPose.offsetAndRotation(0f, 10f, 0f, -0.8f, 0f, 0f));
        PartDefinition right_claw2 = right_fore.addOrReplaceChild("right_claw2", CubeListBuilder.create()
                .texOffs(176, 21).addBox(-1, 0, -1, 2, 10, 2),
                PartPose.offsetAndRotation(2f, 16f, -1f, -0.15f, 0f, -0.36f));
        PartDefinition right_tip2 = right_claw2.addOrReplaceChild("right_tip2", CubeListBuilder.create()
                .texOffs(210, 37).addBox(0, 0, 0, 1, 6, 1),
                PartPose.offsetAndRotation(0f, 10f, 0f, -0.8f, 0f, 0f));
        PartDefinition right_leg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(),
                PartPose.offsetAndRotation(-3f, 2f, 0f, 0f, 0f, 0f));
        PartDefinition right_thigh = right_leg.addOrReplaceChild("right_thigh", CubeListBuilder.create()
                .texOffs(228, 0).addBox(-3, 0, -3, 5, 11, 5)
                .texOffs(168, 0).addBox(-4, 0, -4, 7, 10, 7),
                PartPose.offsetAndRotation(0f, 0f, 0f, -0.45f, 0f, 0f));
        PartDefinition right_shin = right_thigh.addOrReplaceChild("right_shin", CubeListBuilder.create()
                .texOffs(64, 21).addBox(-2, 0, -2, 4, 11, 4)
                .texOffs(124, 21).addBox(-3, 0, -3, 6, 7, 6),
                PartPose.offsetAndRotation(0f, 11f, 0f, 1.05f, 0f, 0f));
        PartDefinition right_foot = right_shin.addOrReplaceChild("right_foot", CubeListBuilder.create()
                .texOffs(14, 48).addBox(-2, 0, -2, 3, 2, 3)
                .texOffs(122, 37).addBox(-3, 1, -4, 5, 3, 6),
                PartPose.offsetAndRotation(0f, 11f, 0f, -0.95f, 0f, 0f));
        PartDefinition left_arm = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(184, 21).addBox(-3, -3, -3, 6, 6, 6)
                .texOffs(196, 0).addBox(-4, -4, -4, 8, 9, 8)
                .texOffs(0, 0).addBox(-2, 0, -2, 4, 17, 4)
                .texOffs(0, 21).addBox(-3, 1, -3, 6, 10, 6),
                PartPose.offsetAndRotation(11f, -15f, -5f, 0f, 0f, -0.16f));
        PartDefinition left_fore = left_arm.addOrReplaceChild("left_fore", CubeListBuilder.create()
                .texOffs(74, 0).addBox(-2, 0, -2, 3, 15, 3)
                .texOffs(144, 37).addBox(-3, 13, -3, 6, 4, 5)
                .texOffs(104, 21).addBox(-3, 0, -3, 5, 8, 5)
                .texOffs(196, 37).addBox(-1, 0, 2, 1, 1, 6)
                .texOffs(0, 48).addBox(-1, 4, 2, 1, 1, 4),
                PartPose.offsetAndRotation(0f, 16f, 0f, -0.5f, 0f, 0f));
        PartDefinition left_claw0 = left_fore.addOrReplaceChild("left_claw0", CubeListBuilder.create()
                .texOffs(176, 21).addBox(-1, 0, -1, 2, 10, 2),
                PartPose.offsetAndRotation(-2f, 16f, -1f, -0.15f, 0f, 0.36f));
        PartDefinition left_tip0 = left_claw0.addOrReplaceChild("left_tip0", CubeListBuilder.create()
                .texOffs(210, 37).addBox(0, 0, 0, 1, 6, 1),
                PartPose.offsetAndRotation(0f, 10f, 0f, -0.8f, 0f, 0f));
        PartDefinition left_claw1 = left_fore.addOrReplaceChild("left_claw1", CubeListBuilder.create()
                .texOffs(176, 21).addBox(-1, 0, -1, 2, 10, 2),
                PartPose.offsetAndRotation(0f, 16f, -1f, -0.15f, 0f, 0.0f));
        PartDefinition left_tip1 = left_claw1.addOrReplaceChild("left_tip1", CubeListBuilder.create()
                .texOffs(210, 37).addBox(0, 0, 0, 1, 6, 1),
                PartPose.offsetAndRotation(0f, 10f, 0f, -0.8f, 0f, 0f));
        PartDefinition left_claw2 = left_fore.addOrReplaceChild("left_claw2", CubeListBuilder.create()
                .texOffs(176, 21).addBox(-1, 0, -1, 2, 10, 2),
                PartPose.offsetAndRotation(2f, 16f, -1f, -0.15f, 0f, -0.36f));
        PartDefinition left_tip2 = left_claw2.addOrReplaceChild("left_tip2", CubeListBuilder.create()
                .texOffs(210, 37).addBox(0, 0, 0, 1, 6, 1),
                PartPose.offsetAndRotation(0f, 10f, 0f, -0.8f, 0f, 0f));
        PartDefinition left_leg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(),
                PartPose.offsetAndRotation(3f, 2f, 0f, 0f, 0f, 0f));
        PartDefinition left_thigh = left_leg.addOrReplaceChild("left_thigh", CubeListBuilder.create()
                .texOffs(228, 0).addBox(-3, 0, -3, 5, 11, 5)
                .texOffs(168, 0).addBox(-4, 0, -4, 7, 10, 7),
                PartPose.offsetAndRotation(0f, 0f, 0f, -0.45f, 0f, 0f));
        PartDefinition left_shin = left_thigh.addOrReplaceChild("left_shin", CubeListBuilder.create()
                .texOffs(64, 21).addBox(-2, 0, -2, 4, 11, 4)
                .texOffs(124, 21).addBox(-3, 0, -3, 6, 7, 6),
                PartPose.offsetAndRotation(0f, 11f, 0f, 1.05f, 0f, 0f));
        PartDefinition left_foot = left_shin.addOrReplaceChild("left_foot", CubeListBuilder.create()
                .texOffs(14, 48).addBox(-2, 0, -2, 3, 2, 3)
                .texOffs(122, 37).addBox(-3, 1, -4, 5, 3, 6),
                PartPose.offsetAndRotation(0f, 11f, 0f, -0.95f, 0f, 0f));
        return LayerDefinition.create(mesh, 256, 256);
    }

    @Override public ModelPart root() { return root; }

    @Override
    public void setupAnim(Wendigo entity, float swing, float amount, float age, float yaw, float pitch) {
        head.yRot = yaw * Mth.DEG_TO_RAD;
        head.xRot = pitch * Mth.DEG_TO_RAD;
        float step = Mth.cos(swing * 0.6f) * amount;
        rightLeg.xRot = step;
        leftLeg.xRot = -step;
        head.zRot = age % 70 < 8 ? Mth.sin(age * 2.5f) * 0.35f : 0.12f; // sudden twitch
        jaw.xRot = 0.55f + Mth.sin(age * 0.1f) * 0.1f + Mth.sin(attackTime * Mth.PI) * 0.7f;
        float breathe = Mth.sin(age * 0.08f) * 0.05f;
        float strike = Mth.sin(attackTime * Mth.PI) * 1.8f;
        rightArm.xRot = -step - strike;
        leftArm.xRot = step - strike;
        rightArm.zRot = 0.16f + breathe;
        leftArm.zRot = -0.16f - breathe;
    }
}
