package com.illuminatijoe.ultrastellas.api.rockets;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class RocketEntity extends Entity {
    public enum State { IDLE, COUNTDOWN, ASCENDING };

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(RocketEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DATA_COUNTDOWN =
            SynchedEntityData.defineId(RocketEntity.class, EntityDataSerializers.INT);

    private final RocketType rocketType;
    private Vec3 launchPos = Vec3.ZERO;

    public RocketEntity(EntityType<? extends RocketEntity> entityType, Level level, RocketType rocketType) {
        super(entityType, level);
        this.rocketType = rocketType;
        this.blocksBuilding = true;
    }

    public RocketType getRocketType() {
        return rocketType;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(DATA_STATE, State.IDLE.ordinal());
        entityData.define(DATA_COUNTDOWN, 0);
    }

    public State getState() {
        return State.values()[entityData.get(DATA_STATE)];
    }

    private void setState(State state) {
        entityData.set(DATA_STATE, state.ordinal());
    }

    public int getCountdown() {
        return entityData.get(DATA_COUNTDOWN);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag pCompound) {

    }

    @Override
    protected void addAdditionalSaveData(CompoundTag pCompound) {

    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void tick() {
        super.tick();

        switch (getState()) {
            case IDLE -> tickIdle();
            case COUNTDOWN -> tickCountdown();
            case ASCENDING -> tickAscending();
        }

        if (level().isClientSide && getState() != State.IDLE) spawnExhaust();
    }

    private void tickIdle() {
        noPhysics = false;

        if (!level().isClientSide && getFirstPassenger() instanceof ServerPlayer player && player.zza > 0.5f) {
            startCountdown();
            return;
        }

        if (!onGround() || getDeltaMovement().lengthSqr() > 1.0e-7) {
            setDeltaMovement(getDeltaMovement().add(0.0, -0.04, 0.0));
            move(MoverType.SELF, getDeltaMovement());
            if (onGround()) setDeltaMovement(Vec3.ZERO);
        }
    }

    private void startCountdown() {
        launchPos = position();
        entityData.set(DATA_COUNTDOWN, rocketType.countdownTicks());
        setState(State.COUNTDOWN);
    }

    private void tickCountdown() {
        if (level().isClientSide) return;

        if (!(getFirstPassenger() instanceof ServerPlayer player)) {
            setState(State.IDLE);
            return;
        }

        int left = getCountdown() - 1;
        entityData.set(DATA_COUNTDOWN, left);
        if (left % 20 == 0 && left > 0)
            player.displayClientMessage(Component.literal("Launch in " + (left / 20)), true);
        if (left <= 0) setState(State.ASCENDING);
    }

    private void tickAscending() {
        noPhysics = true;
        double speed = Math.min(rocketType.maxSpeed(), getDeltaMovement().y + rocketType.acceleration());
        setDeltaMovement(0.0, speed, 0.0);
        move(MoverType.SELF, getDeltaMovement());

        if (!level().isClientSide && getY() >= level().getMaxBuildHeight() + rocketType.altitude()) {
            onReachSpace(getFirstPassenger() instanceof ServerPlayer player ? player : null);
        }
    }

    protected void onReachSpace(@Nullable ServerPlayer player) {
        if (player != null) {
            // open menu
        }
        returnToPad(player);
    }

    private void returnToPad(@Nullable ServerPlayer player) {
        ejectPassengers();
        noPhysics = false;
        setDeltaMovement(Vec3.ZERO);
        setPos(launchPos.x, launchPos.y, launchPos.z);
        setState(State.IDLE);

        if (player != null && level() instanceof ServerLevel serverLevel) {
            player.teleportTo(serverLevel, launchPos.x + getBbWidth(), launchPos.y, launchPos.z,
                    player.getYRot(), player.getXRot());
        }
    }

    private void spawnExhaust() {
        boolean ascending = getState() == State.ASCENDING;
        int count = ascending ? 6 : 2;
        for (int i = 0; i < count; i++) {
            double x = getX() + (random.nextDouble() - 0.5) * 1.2;
            double z = getZ() + (random.nextDouble() - 0.5) * 1.2;
            level().addParticle(ParticleTypes.FLAME, x, getY() - 1.3, z, 0.0, ascending ? -0.4 : -0.1, 0.0);
            level().addParticle(ParticleTypes.LARGE_SMOKE, x, getY() - 1.3, z, 0.0, ascending ? -0.2 : -0.05, 0.0);
        }
    }

    @Override
    public @NotNull InteractionResult interact(Player player, @NotNull InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!level().isClientSide) {
            return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source) || !(source.getEntity() instanceof Player player)) {
            return false;
        }
        if (level().isClientSide || isRemoved() || getState() != State.IDLE) {
            return true;
        }
        if (!player.getAbilities().instabuild) {
            spawnAtLocation(new ItemStack(rocketType.item()));
        }
        discard();
        return true;
    }

    @Override
    public ItemStack getPickedResult(HitResult target) {
        return new ItemStack(rocketType.item());
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty();
    }

    @Override
    public double getPassengersRidingOffset() {
        return rocketType.seatHeight();
    }
}
