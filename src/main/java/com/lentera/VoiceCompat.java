package com.lentera;

import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import net.minecraft.server.network.ServerPlayerEntity;

/** Hanya dimuat kalau mod Simple Voice Chat terpasang. */
public class VoiceCompat implements VoicechatPlugin {
    @Override
    public String getPluginId() {
        return LenteraMod.MOD_ID;
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(MicrophonePacketEvent.class, this::onMicrophone);
    }

    private void onMicrophone(MicrophonePacketEvent event) {
        VoicechatConnection connection = event.getSenderConnection();
        if (connection == null) return;
        if (event.getPacket().getOpusEncodedData().length == 0) return;
        if (connection.getPlayer().getPlayer() instanceof ServerPlayerEntity player) {
            // Berbisik jauh lebih aman daripada bicara normal.
            NoiseTracker.add(player.getUuid(), event.getPacket().isWhispering() ? 0.2f : 3.0f);
        }
    }
}
