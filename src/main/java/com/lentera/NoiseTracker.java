package com.lentera;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Menghitung seberapa "berisik" tiap pemain. Yang paling berisik diburu. */
public final class NoiseTracker {
    private static final float MAX = 200f;
    private static final float HUNT_THRESHOLD = 20f;

    private static final Map<UUID, Float> NOISE = new ConcurrentHashMap<>();
    private static final Map<UUID, Vec3d> LAST_POS = new ConcurrentHashMap<>();

    public static void add(UUID player, float amount) {
        NOISE.merge(player, amount, (a, b) -> Math.min(MAX, a + b));
    }

    public static void tick(MinecraftServer server) {
        NOISE.replaceAll((id, value) -> value * 0.985f);
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            Vec3d last = LAST_POS.put(player.getUuid(), player.getPos());
            if (last != null && last.squaredDistanceTo(player.getPos()) > 0.0025 && !player.isSneaking()) {
                add(player.getUuid(), player.isSprinting() ? 2.0f : 1.0f);
            }
            if (player.handSwinging) add(player.getUuid(), 1.5f);
        }
    }

    public static ServerPlayerEntity loudestNear(ServerWorld world, Vec3d pos, double range) {
        ServerPlayerEntity best = null;
        float bestNoise = HUNT_THRESHOLD;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
            if (player.getPos().squaredDistanceTo(pos) > range * range) continue;
            float noise = NOISE.getOrDefault(player.getUuid(), 0f);
            if (noise > bestNoise) {
                best = player;
                bestNoise = noise;
            }
        }
        return best;
    }

    public static void clear() {
        NOISE.clear();
        LAST_POS.clear();
    }
}
