package com.lentera;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.ai.control.BodyControl;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public class AbyssEntity extends MobEntity {
    private enum State { CRUISE, DIVE, RETREAT }

    private static final TrackedData<Boolean> ATTACKING =
            DataTracker.registerData(AbyssEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private final ServerBossBar bossBar = new ServerBossBar(
            Text.translatable("entity.lentera_palung.abyss"), BossBar.Color.BLUE, BossBar.Style.PROGRESS);

    private State state = State.CRUISE;
    private int stateTicks = 0;
    private float heading;
    private Vec3d home;

    public AbyssEntity(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
        this.experiencePoints = 500;
    }

    public static DefaultAttributeContainer.Builder createAbyssAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 300.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 9.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 128.0);
    }

    public static boolean isNight(World world) {
        long time = world.getTimeOfDay() % 24000L;
        return time >= 13000L && time < 23000L;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(ATTACKING, false);
    }

    public boolean isDiving() {
        return this.dataTracker.get(ATTACKING);
    }

    @Override
    protected BodyControl createBodyControl() {
        return new BodyControl(this) {
            @Override
            public void tick() {
                // Arah badan diatur sendiri.
            }
        };
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (!this.getWorld().isClient) {
            this.setYaw(this.heading);
            this.setBodyYaw(this.heading);
            this.setHeadYaw(this.heading);
        }
    }

    @Override
    public void travel(Vec3d movementInput) {
        this.move(MovementType.SELF, this.getVelocity());
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        ServerWorld world = (ServerWorld) this.getWorld();

        if (this.home == null) {
            this.home = this.getPos();
            this.heading = this.getYaw();
        }

        // Matahari terbit: makhluk ini kembali ke laut.
        if (!isNight(world)) {
            world.spawnParticles(ParticleTypes.CLOUD, getX(), getY() + 2, getZ(), 200, 4, 2, 4, 0.05);
            this.bossBar.clearPlayers();
            this.discard();
            return;
        }

        this.bossBar.setPercent(this.getHealth() / this.getMaxHealth());
        this.stateTicks++;

        ServerPlayerEntity prey = NoiseTracker.loudestNear(world, this.getPos(), 128.0);
        if (prey == null) {
            setState(State.CRUISE);
            double angle = this.age * 0.008;
            steer(this.home.add(Math.cos(angle) * 30, 8, Math.sin(angle) * 30), 0.25);
            return;
        }

        switch (this.state) {
            case CRUISE -> {
                double angle = this.age * 0.02;
                steer(prey.getPos().add(Math.cos(angle) * 22, 12, Math.sin(angle) * 22), 0.55);
                if (this.stateTicks > 100) {
                    setState(State.DIVE);
                    world.playSound(null, prey.getBlockPos(), SoundEvents.ENTITY_WARDEN_ROAR,
                            SoundCategory.HOSTILE, 4.0f, 0.6f);
                }
            }
            case DIVE -> {
                Vec3d forward = forward();
                Vec3d mouth = this.getPos().add(forward.multiply(5.0)).add(0, 2.0, 0);
                Vec3d preyCenter = prey.getPos().add(0, 1.0, 0);
                steer(prey.getPos().subtract(forward.multiply(4.0)).add(0, -1.0, 0), 0.85);

                if (mouth.squaredDistanceTo(preyCenter) < 16.0) {
                    bite(prey);
                    setState(State.RETREAT);
                } else if (this.stateTicks > 140) {
                    setState(State.RETREAT);
                }
            }
            case RETREAT -> {
                steer(this.getPos().add(forward().multiply(15)).add(0, 8, 0), 0.5);
                if (this.stateTicks > 60) setState(State.CRUISE);
            }
        }
    }

    private void setState(State next) {
        if (this.state != next) {
            this.state = next;
            this.stateTicks = 0;
            this.dataTracker.set(ATTACKING, next == State.DIVE);
        }
    }

    private Vec3d forward() {
        float rad = this.heading * MathHelper.RADIANS_PER_DEGREE;
        return new Vec3d(-MathHelper.sin(rad), 0, MathHelper.cos(rad));
    }

    private void steer(Vec3d goal, double speed) {
        Vec3d delta = goal.subtract(this.getPos());
        Vec3d desired = delta.lengthSquared() > 1.0 ? delta.normalize().multiply(speed) : Vec3d.ZERO;
        this.setVelocity(this.getVelocity().lerp(desired, 0.08));
        if (delta.x * delta.x + delta.z * delta.z > 4.0) {
            float wanted = (float) (MathHelper.atan2(delta.z, delta.x) * MathHelper.DEGREES_PER_RADIAN) - 90.0f;
            this.heading = MathHelper.stepUnwrappedAngleTowards(this.heading, wanted, 4.0f);
        }
    }

    private void bite(ServerPlayerEntity prey) {
        float damage = (float) this.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        if (prey.damage(this.getDamageSources().mobAttack(this), damage)) {
            Dismemberment.sever(prey);
            this.playSound(SoundEvents.ENTITY_RAVAGER_ATTACK, 3.0f, 0.5f);
        }
    }

    @Override
    public void checkDespawn() {
        // Tidak hilang karena jarak, hanya karena pagi atau mode Peaceful.
        if (this.getWorld().getDifficulty() == Difficulty.PEACEFUL) this.discard();
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return this.getBoundingBox().expand(14.0);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    public boolean handleFallDamage(float fallDistance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }
}
