package com.lentera;

import com.mojang.datafixers.util.Pair;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.TypeFilter;
import net.minecraft.world.Difficulty;
import net.minecraft.world.biome.Biome;

/** Memunculkan satu monster per malam di laut dekat pemain. */
public final class NightSpawner {
    private static final int WARNING_TICKS = 20 * 15;

    private static long lastSpawnNight = -1;
    private static BlockPos pending;
    private static int countdown;

    public static void tick(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        if (world.getDifficulty() == Difficulty.PEACEFUL || !AbyssEntity.isNight(world)) {
            pending = null;
            return;
        }
        if (pending != null) {
            if (--countdown <= 0) spawn(world);
            return;
        }
        if (server.getTicks() % 100 != 0) return;

        long night = world.getTimeOfDay() / 24000L;
        if (night == lastSpawnNight) return;
        if (!world.getEntitiesByType(TypeFilter.instanceOf(AbyssEntity.class), e -> true).isEmpty()) return;

        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.isSpectator() || player.isCreative()) continue;

            Pair<BlockPos, RegistryEntry<Biome>> ocean = world.locateBiome(
                    biome -> biome.isIn(BiomeTags.IS_OCEAN) || biome.isIn(BiomeTags.IS_DEEP_OCEAN),
                    player.getBlockPos(), 128, 16, 64);
            if (ocean == null) continue;

            pending = ocean.getFirst();
            countdown = WARNING_TICKS;
            for (ServerPlayerEntity listener : world.getPlayers()) {
                listener.playSoundToPlayer(LenteraMod.ROAR, SoundCategory.HOSTILE, 1.0f, 1.0f);
                listener.sendMessage(Text.translatable("message.lentera_palung.rise"), true);
            }
            return;
        }
    }

    private static void spawn(ServerWorld world) {
        BlockPos pos = pending;
        pending = null;
        AbyssEntity abyss = LenteraMod.ABYSS.create(world);
        if (abyss == null) return;

        abyss.refreshPositionAndAngles(pos.getX(), world.getSeaLevel() - 3, pos.getZ(),
                world.getRandom().nextFloat() * 360f, 0f);
        if (world.spawnEntity(abyss)) lastSpawnNight = world.getTimeOfDay() / 24000L;
    }

    public static void clear() {
        lastSpawnNight = -1;
        pending = null;
    }
}
