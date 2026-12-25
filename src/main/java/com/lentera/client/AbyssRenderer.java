package com.lentera.client;

import com.lentera.AbyssEntity;
import com.lentera.LenteraMod;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.EyesFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class AbyssRenderer extends MobEntityRenderer<AbyssEntity, AbyssModel> {
    private static final Identifier TEXTURE = LenteraMod.id("textures/entity/abyss.png");
    private static final RenderLayer GLOW = RenderLayer.getEyes(LenteraMod.id("textures/entity/abyss_glow.png"));

    public AbyssRenderer(EntityRendererFactory.Context context) {
        super(context, new AbyssModel(context.getPart(LenteraClient.ABYSS_LAYER)), 5.0f);
        this.addFeature(new EyesFeatureRenderer<AbyssEntity, AbyssModel>(this) {
            @Override
            public RenderLayer getEyesTexture() {
                return GLOW;
            }
        });
    }

    @Override
    protected void scale(AbyssEntity entity, MatrixStack matrices, float amount) {
        matrices.scale(1.5f, 1.5f, 1.5f);
    }

    @Override
    public Identifier getTexture(AbyssEntity entity) {
        return TEXTURE;
    }
}
