package com.illuminatijoe.ultrastellas.api.rockets;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public final class RocketType {
    private final ResourceLocation id;
    private final int tier;
    private final float width;
    private final float height;
    private final ResourceLocation model;
    private final float modelScale;
    private final double seatHeight;
    private final float maxSpeed;
    private final float acceleration;
    private final int countdownTicks;
    private final int altitude;
    private final int fuelCapacity;

    private Supplier<EntityType<RocketEntity>> entityType;
    private Supplier<? extends Item> item;

    RocketType(RocketBuilder b, ResourceLocation model) {
        this.id = b.id;
        this.tier = b.tier;
        this.width = b.width;
        this.height = b.height;
        this.model = model;
        this.modelScale = b.modelScale;
        this.seatHeight = b.seatHeight;
        this.maxSpeed = b.maxSpeed;
        this.acceleration = b.acceleration;
        this.countdownTicks = b.countdownTicks;
        this.altitude = b.altitude;
        this.fuelCapacity = b.fuelCapacity;
    }

    void bind(Supplier<EntityType<RocketEntity>> entityType, Supplier<? extends Item> item) {
        this.entityType = entityType;
        this.item = item;
    }

    public ResourceLocation id() { return id; }
    public int tier() { return tier; }
    public float width() { return width; }
    public float height() { return height; }
    public ResourceLocation model() { return model; }
    public float modelScale() { return modelScale; }
    public double seatHeight() { return seatHeight; }
    public float maxSpeed() { return maxSpeed; }
    public float acceleration() { return acceleration; }
    public int countdownTicks() { return countdownTicks; }
    public int altitude() { return altitude; }
    public EntityType<RocketEntity> entityType() { return entityType.get(); }
    public Item item() { return item.get(); }
    public boolean canReach(int planetTier) {
        return tier >= planetTier && planetTier != -1;
    }

    public int getFuelCapacity() {
        return fuelCapacity;
    }
}
