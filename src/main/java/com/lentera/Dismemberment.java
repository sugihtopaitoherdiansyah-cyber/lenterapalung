package com.lentera;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class Dismemberment {
    public static final int HEAD = 1;
    public static final int LEFT_ARM = 2;
    public static final int RIGHT_ARM = 4;
    public static final int LEFT_LEG = 8;
    public static final int RIGHT_LEG = 16;
    private static final int[] LIMBS = {LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG};
    private static final int REGROW_TICKS = 20 * 90;

    private static final class Wound {
        int mask;
        int timer;
    }

    private static final Map<UUID, Wound> WOUNDS = new HashMap<>();

    /** Dipanggil setelah gigitan mengenai pemain. */
    public static void sever(ServerPlayerEntity player) {
        if (!player.getServerWorld().getGameRules().getBoolean(LenteraMod.SEVER_RULE)) return;

        Wound wound = WOUNDS.computeIfAbsent(player.getUuid(), id -> new Wound());
        List<Integer> remaining = new ArrayList<>();
        for (int limb : LIMBS) {
            if ((wound.mask & limb) == 0) remaining.add(limb);
        }

        if (!player.isAlive()) {
            // Gigitan mematikan: semua bagian terlepas.
            remaining.add(HEAD);
            for (int part : remaining) detach(player, wound, part);
        } else if (!remaining.isEmpty()) {
            detach(player, wound, remaining.get(player.getRandom().nextInt(remaining.size())));
        }
        wound.timer = REGROW_TICKS;
        broadcast(player, wound.mask);
    }

    private static void detach(ServerPlayerEntity player, Wound wound, int part) {
        wound.mask |= part;
        ServerWorld world = player.getServerWorld();
        SeveredPartEntity piece = LenteraMod.SEVERED_PART.create(world);
        if (piece == null) return;
        piece.setPart(player.getUuid(), part);
        piece.refreshPositionAndAngles(player.getX(), player.getY() + 1.0, player.getZ(),
                player.getRandom().nextFloat() * 360f, 0f);
        piece.setVelocity(new Vec3d(
                (player.getRandom().nextDouble() - 0.5) * 0.6,
                0.3 + player.getRandom().nextDouble() * 0.3,
                (player.getRandom().nextDouble() - 0.5) * 0.6));
        world.spawnEntity(piece);
    }

    public static void tick(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            Wound wound = WOUNDS.get(player.getUuid());
            if (wound == null || !player.isAlive()) continue;

            if (--wound.timer <= 0) {
                restore(player);
                continue;
            }
            if (server.getTicks() % 20 != 0) continue;

            int arms = Integer.bitCount(wound.mask & (LEFT_ARM | RIGHT_ARM));
            int legs = Integer.bitCount(wound.mask & (LEFT_LEG | RIGHT_LEG));
            if (arms > 0) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.MINING_FATIGUE, 40, arms - 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 40, arms - 1));
            }
            if (legs > 0) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, legs));
            }
        }
    }

    public static void restore(ServerPlayerEntity player) {
        WOUNDS.remove(player.getUuid());
        broadcast(player, 0);
    }

    public static void sync(ServerPlayerEntity target, ServerPlayerEntity watcher) {
        Wound wound = WOUNDS.get(target.getUuid());
        if (wound != null) ServerPlayNetworking.send(watcher, new SeverPayload(target.getId(), wound.mask));
    }

    private static void broadcast(ServerPlayerEntity player, int mask) {
        SeverPayload payload = new SeverPayload(player.getId(), mask);
        ServerPlayNetworking.send(player, payload);
        for (ServerPlayerEntity watcher : PlayerLookup.tracking(player)) {
            if (watcher != player) ServerPlayNetworking.send(watcher, payload);
        }
    }

    public static void clear() {
        WOUNDS.clear();
    }
}
