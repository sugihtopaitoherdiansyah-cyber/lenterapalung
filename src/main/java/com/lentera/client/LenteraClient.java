package com.lentera.client;

import com.lentera.LenteraMod;
import com.lentera.SeverPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;

public class LenteraClient implements ClientModInitializer {
    public static final EntityModelLayer ABYSS_LAYER = new EntityModelLayer(LenteraMod.id("abyss"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(ABYSS_LAYER, AbyssModel::getTexturedModelData);
        EntityRendererRegistry.register(LenteraMod.ABYSS, AbyssRenderer::new);
        EntityRendererRegistry.register(LenteraMod.SEVERED_PART, SeveredPartRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(SeverPayload.ID,
                (payload, context) -> SeveredState.set(payload.entityId(), payload.mask()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> SeveredState.clear());
    }
}
