package com.illuminatijoe.ultrastellas.api;

import com.illuminatijoe.ultrastellas.api.planets.Planet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.*;

public final class PlanetRegistry {
    public static final Map<ResourceLocation, Planet> PLANETS = new LinkedHashMap<>();

    private PlanetRegistry() {}

    public static Planet register(Planet planet) {
        if (PLANETS.putIfAbsent(planet.id(), planet) != null) {
            throw new IllegalStateException("Planet with id: '" + planet.id() + "' is already registered!");
        }
        return planet;
    }

    public static Optional<Planet> get(ResourceLocation id) {
        return Optional.ofNullable(PLANETS.get(id));
    }

    public static Optional<Planet> byLevel(ResourceKey<Level> level) {
        return get(level.location());
    }

    public static Collection<Planet> all() {
        return Collections.unmodifiableCollection(PLANETS.values());
    }
}
