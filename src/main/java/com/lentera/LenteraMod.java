package com.lentera;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.world.GameRules;

public class LenteraMod implements ModInitializer {
    public static final String MOD_ID = "lentera_palung";

    public static final EntityType<AbyssEntity> ABYSS = Registry.register(
            Registries.ENTITY_TYPE, id("abyss"),
            EntityType.Builder.<AbyssEntity>create(AbyssEntity::new, SpawnGroup.MONSTER)
                    .dimensions(7.0f, 5.0f)
                    .maxTrackingRange(12)
                    .build("abyss"));

    public static final EntityType<SeveredPartEntity> SEVERED_PART = Registry.register(
            Registries.ENTITY_TYPE, id("severed_part"),
            EntityType.Builder.<SeveredPartEntity>create(SeveredPartEntity::new, SpawnGroup.MISC)
                    .dimensions(0.4f, 0.4f)
                    .maxTrackingRange(6)
                    .disableSaving()
                    .build("severed_part"));

    public static final Item SPAWN_EGG = Registry.register(
            Registries.ITEM, id("abyss_spawn_egg"),
            new SpawnEggItem(ABYSS, 0x0B2B36, 0x3FF5E0, new Item.Settings()));

    public static final SoundEvent ROAR = Registry.register(
            Registries.SOUND_EVENT, id("roar"), SoundEvent.of(id("roar")));

    public static final GameRules.Key<GameRules.BooleanRule> SEVER_RULE = GameRuleRegistry.register(
            "lenteraPotongTubuh", GameRules.Category.MOBS, GameRuleFactory.createBooleanRule(true));

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(ABYSS, AbyssEntity.createAbyssAttributes());
        PayloadTypeRegistry.playS2C().register(SeverPayload.ID, SeverPayload.CODEC);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(entries -> entries.add(SPAWN_EGG));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            NoiseTracker.tick(server);
            Dismemberment.tick(server);
            NightSpawner.tick(server);
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            // Pindah dimensi (alive) tetap membawa luka, mati lalu respawn akan pulih.
            if (!alive) Dismemberment.restore(newPlayer);
        });

        EntityTrackingEvents.START_TRACKING.register((entity, watcher) -> {
            if (entity instanceof ServerPlayerEntity target) Dismemberment.sync(target, watcher);
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            NoiseTracker.clear();
            Dismemberment.clear();
            NightSpawner.clear();
        });
    }
}
