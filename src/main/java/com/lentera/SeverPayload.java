package com.lentera;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record SeverPayload(int entityId, int mask) implements CustomPayload {
    public static final CustomPayload.Id<SeverPayload> ID = new CustomPayload.Id<>(LenteraMod.id("sever"));

    public static final PacketCodec<RegistryByteBuf, SeverPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, SeverPayload::entityId,
            PacketCodecs.VAR_INT, SeverPayload::mask,
            SeverPayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
