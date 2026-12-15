package com.illuminatijoe.ultrastellas.api.rockets;

import com.illuminatijoe.ultrastellas.client.RocketRenderer;
import com.tterrag.registrate.Registrate;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import javax.annotation.Nullable;

public final class RocketBuilder {
    final Registrate registrate;
    final String name;
    final ResourceLocation id;

    int tier = 1;
    int fuelCapacity = 4000;
    float width = 3.0f;
    float height = 8.0f;
    @Nullable ResourceLocation model;
    float modelScale = 1.f;
    double seatHeight = 1.5;
    float maxSpeed = 1.5f;
    float acceleration = 0.03f;
    int countdownTicks = 100;
    int altitude = 100;
    @Nullable String displayName;
    private String tooltip = null;

    private RocketBuilder(Registrate registrate, String name) {
        this.registrate = registrate;
        this.name = name;
        this.id = ResourceLocation.fromNamespaceAndPath(registrate.getModid(), name);
    }

    public static RocketBuilder create(Registrate registrate, String name) {
        return new RocketBuilder(registrate, name);
    }

    public RocketBuilder displayName(String displayName) { this.displayName = displayName; return this; }
    public RocketBuilder tier(int tier) { this.tier = tier; return this; }
    public RocketBuilder fuelCapacity(int fuelCapacity) { this.fuelCapacity = fuelCapacity; return this; }
    public RocketBuilder width(float width) { this.width = width; return this; }
    public RocketBuilder height(float height) { this.height = height; return this; }
    public RocketBuilder model(ResourceLocation model) { this.model = model; return this; }
    public RocketBuilder modelScale(float scale) { this.modelScale = scale; return this; }
    public RocketBuilder seatHeight(double seatHeight) { this.seatHeight = seatHeight; return this; }
    public RocketBuilder maxSpeed(float maxSpeed) { this.maxSpeed = maxSpeed; return this; }
    public RocketBuilder acceleration(float acceleration) { this.acceleration = acceleration; return this; }
    public RocketBuilder countdownTicks(int countdownTicks) { this.countdownTicks = countdownTicks; return this; }
    public RocketBuilder altitude(int altitude) { this.altitude = altitude; return this; }
    public RocketBuilder tooltip(String tooltip) { this.tooltip = tooltip; return this; }

    public RocketType register() {
        ResourceLocation modelId = model != null ?
                model :
                ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "item/" + name);
        RocketType type = new RocketType(this, modelId);

        var entityBuilder = registrate.<RocketEntity>entity(name, (entityType, level) ->
                new RocketEntity(entityType, level, type), MobCategory.MISC)
                .properties(p -> p.sized(width, height)
                        .clientTrackingRange(10)
                        .updateInterval(1)
                        .fireImmune())
                .renderer(() -> RocketRenderer::new);

        if (displayName != null) entityBuilder.lang(displayName);
        RegistryEntry<EntityType<RocketEntity>> entity = entityBuilder.register();

        var itemBuilder = registrate.item(name, props -> new RocketItem(props, type))
                .properties(p -> p.stacksTo(1))
                .model(NonNullBiConsumer.noop());
        if (displayName != null) itemBuilder.lang(displayName);
        RegistryEntry<RocketItem> item = itemBuilder.register();

        if (tooltip != null) {
            registrate.addRawLang("item." + id.getNamespace() + "." + name + ".tooltip", tooltip);
        }

        type.bind(entity::get, item::get);
        RocketRegistry.register(type);
        return type;
    }

}
