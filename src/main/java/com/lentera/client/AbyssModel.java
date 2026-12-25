package com.lentera.client;

import com.lentera.AbyssEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.util.math.MathHelper;

public class AbyssModel extends SinglePartEntityModel<AbyssEntity> {
    private final ModelPart root;
    private final ModelPart jaw;
    private final ModelPart lure;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart tail3;
    private final ModelPart leftFin;
    private final ModelPart rightFin;
    private final ModelPart leftRearFin;
    private final ModelPart rightRearFin;

    public AbyssModel(ModelPart root) {
        this.root = root;
        ModelPart head = root.getChild("head");
        this.jaw = head.getChild("jaw");
        this.lure = head.getChild("lure");
        this.tail1 = root.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        this.tail3 = this.tail2.getChild("tail3");
        this.leftFin = root.getChild("left_fin");
        this.rightFin = root.getChild("right_fin");
        this.leftRearFin = root.getChild("left_rear_fin");
        this.rightRearFin = root.getChild("right_rear_fin");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        root.addChild("body", ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-20, -16, -24, 40, 32, 48)
                        .uv(180, 0).cuboid(-1, -32, -14, 2, 16, 28),
                ModelTransform.NONE);

        // Kepala. Bagian bercahaya memakai UV di y >= 200.
        ModelPartBuilder skull = ModelPartBuilder.create()
                .uv(0, 84).cuboid(-22, -20, -38, 44, 24, 38)
                .uv(240, 0).cuboid(-20, -28, -16, 4, 8, 4)
                .uv(240, 0).cuboid(16, -28, -16, 4, 8, 4)
                .uv(0, 200).cuboid(-23, -12, -32, 1, 6, 6)
                .uv(0, 200).cuboid(22, -12, -32, 1, 6, 6)
                .uv(0, 200).cuboid(-23, -10, -22, 1, 4, 4)
                .uv(0, 200).cuboid(22, -10, -22, 1, 4, 4);
        for (int x = -20; x <= 17; x += 7) {
            skull.uv(260, 0).cuboid(x, 4, -37, 3, 6, 2);
        }
        ModelPartData head = root.addChild("head", skull, ModelTransform.pivot(0, 0, -24));

        ModelPartBuilder jaw = ModelPartBuilder.create()
                .uv(0, 146).cuboid(-20, 0, -36, 40, 10, 36);
        for (int x = -17; x <= 14; x += 7) {
            jaw.uv(260, 0).cuboid(x, -6, -35, 3, 6, 2);
        }
        head.addChild("jaw", jaw, ModelTransform.pivot(0, 8, 0));

        head.addChild("lure", ModelPartBuilder.create()
                        .uv(280, 0).cuboid(-1, -28, -1, 2, 28, 2)
                        .uv(32, 200).cuboid(-5, -36, -5, 10, 10, 10),
                ModelTransform.of(0, -20, -28, 0.7f, 0, 0));

        ModelPartData tail1 = root.addChild("tail1", ModelPartBuilder.create()
                        .uv(170, 84).cuboid(-14, -12, 0, 28, 24, 32),
                ModelTransform.pivot(0, 0, 24));
        ModelPartData tail2 = tail1.addChild("tail2", ModelPartBuilder.create()
                        .uv(294, 84).cuboid(-9, -8, 0, 18, 16, 28),
                ModelTransform.pivot(0, 0, 32));
        tail2.addChild("tail3", ModelPartBuilder.create()
                        .uv(390, 84).cuboid(-5, -5, 0, 10, 10, 24)
                        .uv(170, 146).cuboid(-22, -1, 18, 44, 2, 18),
                ModelTransform.pivot(0, 0, 28));

        root.addChild("left_fin", ModelPartBuilder.create()
                        .uv(300, 146).cuboid(0, -2, -10, 36, 3, 22),
                ModelTransform.pivot(20, 8, -10));
        root.addChild("right_fin", ModelPartBuilder.create()
                        .uv(300, 146).cuboid(-36, -2, -10, 36, 3, 22),
                ModelTransform.pivot(-20, 8, -10));
        root.addChild("left_rear_fin", ModelPartBuilder.create()
                        .uv(300, 172).cuboid(0, -1, -6, 22, 2, 14),
                ModelTransform.pivot(20, 8, 18));
        root.addChild("right_rear_fin", ModelPartBuilder.create()
                        .uv(300, 172).cuboid(-22, -1, -6, 22, 2, 14),
                ModelTransform.pivot(-20, 8, 18));

        return TexturedModelData.of(data, 512, 256);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(AbyssEntity entity, float limbAngle, float limbDistance,
                          float age, float headYaw, float headPitch) {
        float swim = age * 0.12f;
        // Ekor bergoyang pelan saat diam, lebar saat bergerak.
        float moving = MathHelper.clamp(limbDistance, 0.0f, 1.0f);
        float beat = age * 0.22f;
        float sway = 0.08f + 0.35f * moving;
        this.tail1.yaw = MathHelper.sin(beat) * sway;
        this.tail2.yaw = MathHelper.sin(beat - 1.0f) * sway * 1.3f;
        this.tail3.yaw = MathHelper.sin(beat - 2.0f) * sway * 1.6f;
        this.leftFin.roll = MathHelper.sin(swim) * 0.35f;
        this.rightFin.roll = -this.leftFin.roll;
        this.leftRearFin.roll = MathHelper.sin(swim - 1.2f) * 0.3f;
        this.rightRearFin.roll = -this.leftRearFin.roll;
        this.lure.pitch = 0.7f + MathHelper.sin(age * 0.07f) * 0.15f;
        this.jaw.pitch = entity.isDiving() ? 0.75f : 0.12f + MathHelper.sin(age * 0.08f) * 0.06f;
    }
}
