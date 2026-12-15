package com.illuminatijoe.ultrastellas.api.rockets;

import com.illuminatijoe.ultrastellas.api.PlanetRegistry;
import com.illuminatijoe.ultrastellas.api.planets.Planet;
import com.illuminatijoe.ultrastellas.data.UltraStellasTags;
import com.illuminatijoe.ultrastellas.network.ModNetwork;
import com.illuminatijoe.ultrastellas.network.OpenDestinationPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.SoundAction;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.wrapper.PlayerInvWrapper;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

public class RocketEntity extends Entity {
    public enum State { IDLE, COUNTDOWN, ASCENDING, ORBIT, DESCENDING }

    private static final EntityDataAccessor<Integer> DATA_STATE =
            SynchedEntityData.defineId(RocketEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DATA_COUNTDOWN =
            SynchedEntityData.defineId(RocketEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DATA_FUEL =
            SynchedEntityData.defineId(RocketEntity.class, EntityDataSerializers.INT);

    private final RocketType rocketType;
    private final FluidTank tank;
    private final LazyOptional<IFluidHandler> fluidCap;
    private Vec3 launchPos = Vec3.ZERO;
    @Nullable private UUID pilotId;
    private boolean awaitingDestination;
    private boolean forceEject;

    public RocketEntity(EntityType<? extends RocketEntity> entityType, Level level, RocketType rocketType) {
        super(entityType, level);
        this.rocketType = rocketType;

        this.tank = new FluidTank(rocketType.getFuelCapacity(), fluidStack -> fluidStack
                .getFluid().is(UltraStellasTags.ROCKET_FUEL)) {
            @Override
            protected void onContentsChanged() {
                RocketEntity.this.entityData.set(DATA_FUEL, getFluidAmount());
            }

            @Override
            public @NotNull FluidStack drain(int maxDrain, FluidAction action) { return FluidStack.EMPTY; }
            @Override
            public @NotNull FluidStack drain(FluidStack resource, FluidAction action) { return FluidStack.EMPTY; }
        };
        this.fluidCap = LazyOptional.of(() -> tank);

        this.blocksBuilding = true;
    }

    public RocketType getRocketType() {
        return rocketType;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(DATA_STATE, State.IDLE.ordinal());
        entityData.define(DATA_COUNTDOWN, 0);
        entityData.define(DATA_FUEL, 0);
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
    protected void readAdditionalSaveData(CompoundTag tag) {
        setState(State.values()[Mth.clamp(tag.getInt("state"), 0, State.values().length - 1)]);
        launchPos = new Vec3(tag.getDouble("launch_x"), tag.getDouble("launch_y"),
                tag.getDouble("launch_z"));
        pilotId = tag.hasUUID("pilot") ? tag.getUUID("pilot") : null;
        awaitingDestination = tag.getBoolean("awaiting_destination");
        tank.readFromNBT(tag.getCompound("fuel"));
        entityData.set(DATA_FUEL, tank.getFluidAmount());
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("state", getState().ordinal());
        tag.putDouble("launch_x", launchPos.x);
        tag.putDouble("launch_y", launchPos.y);
        tag.putDouble("launch_z", launchPos.z);
        if (pilotId != null) tag.putUUID("pilot", pilotId);
        tag.putBoolean("awaiting_destination", awaitingDestination);
        tag.put("fuel", tank.writeToNBT(new CompoundTag()));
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
            case ORBIT -> tickOrbit();
            case DESCENDING -> tickDescending();
        }

        State state = getState();
        if (level().isClientSide) {
            if (state == State.ASCENDING) spawnExhaust();
            if (state == State.DESCENDING || state == State.COUNTDOWN) spawnExhaustSide();
        }
    }

    private void tickIdle() {
        noPhysics = false;

        if (!level().isClientSide && getFirstPassenger() instanceof ServerPlayer player && player.zza > 0.5f) {
            if (isFueled()) {
                startCountdown(player);
                return;
            }
            if (tickCount % 20 == 0) {
                player.displayClientMessage(Component.literal(
                        "Not enough fuel: " + getFuel() + " / " + rocketType.getFuelCapacity() + "mb"),
                        true);
            }
        }

        if (!onGround() || getDeltaMovement().lengthSqr() > 1.0e-7) {
            setDeltaMovement(getDeltaMovement().add(0.0, -0.04, 0.0));
            move(MoverType.SELF, getDeltaMovement());
            if (onGround()) setDeltaMovement(Vec3.ZERO);
        }
    }

    private void startCountdown(ServerPlayer pilot) {
        launchPos = position();
        pilotId = pilot.getUUID();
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
        if (left <= 0) {
            consumeFuel(getRequiredFuel());
            setState(State.ASCENDING);
        }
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

    private void tickOrbit() {
        noPhysics = true;
        setDeltaMovement(Vec3.ZERO);
        if (pilotLeft()) rescuePilot();
    }

    private void tickDescending() {
        noPhysics = false;
        int groundY = level().getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ());
        double target = Mth.clamp((getY() - groundY) * 0.06, 0.15, Math.min(1.0, rocketType.maxSpeed()));
        double speed = Math.min(target, -getDeltaMovement().y + rocketType.acceleration());
        setDeltaMovement(0.0, -speed, 0.0);
        move(MoverType.SELF, getDeltaMovement());

        if (onGround()) {
            setDeltaMovement(Vec3.ZERO);
            setState(State.IDLE);
        }
    }

    protected void onReachSpace(@Nullable ServerPlayer player) {
        if (player == null) {
            returnToPad(null);
            return;
        }
        awaitingDestination = true;
        setState(State.ORBIT);
        setDeltaMovement(Vec3.ZERO);
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new OpenDestinationPacket(getId(), rocketType.tier()));
    }

    public void handleChoice(ServerPlayer player, @Nullable ResourceLocation planetId) {
        if (getState() != State.ORBIT || !awaitingDestination || getFirstPassenger() != player) return;
        if (planetId == null) { returnToPad(player); return; }

        Optional<Planet> planet = PlanetRegistry.get(planetId);
        if (planet.isEmpty() || !rocketType.canReach(planet.get().tier())) return;

        travelTo(player, planet.get());
    }

    protected void travelTo(ServerPlayer player, Planet planet) {
        ServerLevel target = player.server.getLevel(planet.levelKey());
        if (target == null) return;

        awaitingDestination = false;
        forceEjectPassengers();

        double y = target.getMaxBuildHeight() + 20;
        Vec3 arrival = new Vec3(launchPos.x, y, launchPos.z);

        Entity moved = changeDimension(target, new ITeleporter() {
            @Override
            public @NotNull PortalInfo getPortalInfo(Entity entity, ServerLevel destWorld,
                                                     Function<ServerLevel, PortalInfo> defaultPortalInfo) {
                return new PortalInfo(arrival, Vec3.ZERO, entity.getYRot(), 0f);
            }

            @Override
            public boolean isVanilla() {
                return false;
            }
        });

        if (moved instanceof RocketEntity newRocket) {
            player.teleportTo(target, arrival.x, arrival.y, arrival.z, player.getYRot(), 0f);
            player.startRiding(newRocket, true);
            player.displayClientMessage(Component.literal("Press Space to descend"), true);
        }
    }

    private boolean pilotLeft() {
        if (level().isClientSide || pilotId == null) return false;
        return !(getFirstPassenger() instanceof ServerPlayer player && player.getUUID().equals(pilotId));
    }

    private void rescuePilot() {
        ServerPlayer pilot = null;
        if (pilotId != null && level().getServer() != null) {
            pilot = level().getServer().getPlayerList().getPlayer(pilotId);
        }
        returnToPad(pilot);
    }

    private void returnToPad(@Nullable ServerPlayer player) {
        awaitingDestination = false;
        forceEjectPassengers();
        noPhysics = false;
        setDeltaMovement(Vec3.ZERO);
        setPos(launchPos.x, launchPos.y, launchPos.z);
        setState(State.IDLE);

        if (player != null && level() instanceof ServerLevel serverLevel) {
            player.teleportTo(serverLevel, launchPos.x + getBbWidth(), launchPos.y, launchPos.z,
                    player.getYRot(), player.getXRot());
        }
    }

    public void handleDescent(ServerPlayer player) {
        if (getState() != State.ORBIT || awaitingDestination || getFirstPassenger() != player) return;
        setDeltaMovement(Vec3.ZERO);
        setState(State.DESCENDING);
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

    private void spawnExhaustSide() {
        for (int i = 0; i < 6; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double distance = 1.6 + random.nextDouble() * 1.6; // outside the hull, up to 3.2 blocks out
            double dx = Math.cos(angle) * distance;
            double dz = Math.sin(angle) * distance;
            level().addParticle(ParticleTypes.CLOUD,
                    getX() + dx, getY() + 0.2, getZ() + dz,
                    dx * 0.03, 0.0, dz * 0.03);
        }
    }

    @Override
    @SuppressWarnings("DataFlowIssue")
    public @NotNull InteractionResult interact(Player player, @NotNull InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.isEmpty() && FluidUtil.getFluidHandler(held).isPresent()) {
            if (!level().isClientSide && getState() == State.IDLE) {
                FluidActionResult result = FluidUtil.tryEmptyContainerAndStow(
                        held, tank, new PlayerInvWrapper(player.getInventory()), Integer.MAX_VALUE, player, true
                );

                if (result.isSuccess()) {
                    player.setItemInHand(hand, result.getResult());
                }
            }
            if (level().isClientSide) {
                FluidStack fluid = FluidUtil.getFluidContained(held).orElse(FluidStack.EMPTY);
                if (fluid != FluidStack.EMPTY && !fluid.isEmpty())
                    playSound(fluid.getFluid().getFluidType().getSound(SoundActions.BUCKET_EMPTY));
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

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
            ItemStack stack = new ItemStack(rocketType.item());
            if (!tank.isEmpty()) stack.getOrCreateTag().put("fuel", saveFuel());
            spawnAtLocation(stack);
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

    public boolean canRiderLeave() {
        boolean creative = false;
        if (getFirstPassenger() != null && getFirstPassenger() instanceof ServerPlayer player)
            creative = player.getAbilities().instabuild;
        return forceEject ||
                creative ||
                isRemoved() ||
                ((getState() == State.IDLE || getState() == State.COUNTDOWN) && onGround());
    }

    private void forceEjectPassengers() {
        forceEject = true;
        try {
            if (!(getFirstPassenger() instanceof ServerPlayer player)) return;
            markSafe(player);
            ejectPassengers();
        } finally {
            forceEject = false;
        }
    }

    public static void markSafe(Entity entity) {
        entity.getPersistentData().putLong("ultrastellas_safe_until", entity.level().getGameTime() + 40);
    }

    @Override
    public @NotNull Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        double distance = getBbWidth() / 2.0 + passenger.getBbWidth() / 2.0 + 0.6;

        for (int i = 0; i < 4; i++) {
            double angle = Math.toRadians(getYRot() - 90.0 + 90.0 * i);
            double x = getX() - Math.sin(angle) * distance;
            double z = getZ() + Math.cos(angle) * distance;

            BlockPos pos = BlockPos.containing(x, getY(), z);
            Vec3 spot = DismountHelper.findSafeDismountLocation(passenger.getType(), level(), pos, false);
            if (spot != null) {
                return spot;
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    public int getFuel() {
        return entityData.get(DATA_FUEL);
    }

    public boolean isFueled() {
        return getFuel() >= getRequiredFuel();
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER) return fluidCap.cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidCap.invalidate();
    }

    public int getRequiredFuel() {
        return Math.floorDiv(rocketType.getFuelCapacity(), 2);
    }

    public CompoundTag saveFuel() {
        return tank.getFluid().writeToNBT(new CompoundTag());
    }

    public void loadFuel(CompoundTag tag) {
        FluidStack fuel = FluidStack.loadFluidStackFromNBT(tag);
        if (fuel.getAmount() > rocketType.getFuelCapacity()) {
            fuel.setAmount(rocketType.getFuelCapacity()); // if fuel capacity is reduced
        }
        tank.setFluid(fuel);
        entityData.set(DATA_FUEL, tank.getFluidAmount());
    }

    private void consumeFuel(int amount) {
        FluidStack left = tank.getFluid().copy();
        left.shrink(amount);
        tank.setFluid(left);
        entityData.set(DATA_FUEL, tank.getFluidAmount());
    }
}
