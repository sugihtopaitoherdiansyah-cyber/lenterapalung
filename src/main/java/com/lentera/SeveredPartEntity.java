package com.lentera;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.world.World;
import org.joml.Vector3f;

import java.util.Optional;
import java.util.UUID;

public class SeveredPartEntity extends Entity {
    private static final TrackedData<Optional<UUID>> OWNER =
            DataTracker.registerData(SeveredPartEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<Integer> PART =
            DataTracker.registerData(SeveredPartEntity.class, TrackedDataHandlerRegistry.INTEGER);

    public SeveredPartEntity(EntityType<?> type, World world) {
        super(type, world);
    }

    public void setPart(UUID owner, int part) {
        this.dataTracker.set(OWNER, Optional.of(owner));
        this.dataTracker.set(PART, part);
    }

    public Optional<UUID> getOwnerUuid() {
        return this.dataTracker.get(OWNER);
    }

    public int getPart() {
        return this.dataTracker.get(PART);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(OWNER, Optional.empty());
        builder.add(PART, Dismemberment.LEFT_ARM);
    }

    @Override
    public void tick() {
        super.tick();
        this.setVelocity(this.getVelocity().add(0, -0.04, 0));
        this.move(MovementType.SELF, this.getVelocity());
        this.setVelocity(this.getVelocity().multiply(this.isOnGround() ? 0.6 : 0.98));

        if (this.getWorld().isClient && this.age < 60) {
            this.getWorld().addParticle(new DustParticleEffect(new Vector3f(0.6f, 0f, 0f), 1.2f),
                    getX(), getY() + 0.2, getZ(), 0, 0, 0);
        }
        if (!this.getWorld().isClient && this.age > 600) this.discard();
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
