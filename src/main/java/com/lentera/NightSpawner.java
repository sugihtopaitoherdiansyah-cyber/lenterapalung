package com.lentera;

import com.mojang.datafixers.util.Pair;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.TypeFilter;
import net.minecraft.world.Difficulty;
import net.minecraft.world.biome.Biome;

/** Memunculkan satu monster per malam di laut dekat pemain. */
public final class NightSpawner {
    private static long lastSpawnNight = -1;

    public static void tick(MinecraftServer server) {
        if (server.getTicks() % 100 != 0) return;

        ServerWorld world = server.getOverworld();
        if (world.getDifficulty() == Difficulty.PEACEFUL || !AbyssEntity.isNight(world)) return;

        long night = world.getTimeOfDay() / 24000L;
        if (night == lastSpawnNight) return;
        if (!world.getEntitiesByType(TypeFilter.instanceOf(AbyssEntity.class), e -> true).isEmpty()) return;

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || player.isCreative()) continue;

            Pair<BlockPos, RegistryEntry<Biome>> ocean = world.locateBiome(
                    biome -> biome.isIn(BiomeTags.IS_OCEAN) || biome.isIn(BiomeTags.IS_DEEP_OCEAN),
                    player.getBlockPos(), 128, 16, 64);
            if (ocean == null) continue;

            AbyssEntity abyss = LenteraMod.ABYSS.create(world);
            if (abyss == null) return;

            BlockPos pos = ocean.getFirst();
            Random random = world.getRandom();
            abyss.refreshPositionAndAngles(pos.getX(), world.getSeaLevel() - 4, pos.getZ(),
                    random.nextFloat() * 360f, 0f);
            if (world.spawnEntity(abyss)) {
                lastSpawnNight = night;
                world.getPlayers().forEach(p ->
                        p.sendMessage(Text.translatable("message.lentera_palung.rise"), true));
            }
            return;
        }
    }

    public static void clear() {
        lastSpawnNight = -1;
    }
}
