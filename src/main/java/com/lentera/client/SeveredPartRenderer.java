package com.lentera.client;

import com.lentera.Dismemberment;
import com.lentera.SeveredPartEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

import java.util.UUID;

public class SeveredPartRenderer extends EntityRenderer<SeveredPartEntity> {
    private final ModelPart player;

    public SeveredPartRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.player = context.getPart(EntityModelLayers.PLAYER);
    }

    @Override
    public void render(SeveredPartEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        String name = switch (entity.getPart()) {
            case Dismemberment.HEAD -> "head";
            case Dismemberment.RIGHT_ARM -> "right_arm";
            case Dismemberment.LEFT_LEG -> "left_leg";
            case Dismemberment.RIGHT_LEG -> "right_leg";
            default -> "left_arm";
        };
        ModelPart part = this.player.getChild(name);
        part.setPivot(0, 0, 0);

        matrices.push();
        matrices.translate(0.0, 0.2, 0.0);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-entity.getYaw()));
        float spin = entity.isOnGround() ? 90f : (entity.age + tickDelta) * 25f;
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(spin));
        matrices.scale(-1f, -1f, 1f);

        VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(getTexture(entity)));
        part.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(SeveredPartEntity entity) {
        UUID owner = entity.getOwnerUuid().orElse(new UUID(0, 0));
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getNetworkHandler() != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(owner);
            if (entry != null) return entry.getSkinTextures().texture();
        }
        return DefaultSkinHelper.getSkinTextures(owner).texture();
    }
}
