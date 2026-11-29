package com.illuminatijoe.ultrastellas.api.rockets;

import net.minecraft.resources.ResourceLocation;

import java.util.*;

public final class RocketRegistry {
    private static final Map<ResourceLocation, RocketType> TYPES = new LinkedHashMap<>();

    private RocketRegistry() {}

    static void register(RocketType type) {
        if (TYPES.putIfAbsent(type.id(), type) != null) {
            throw new IllegalStateException("Rocket already registered: " + type.id());
        }
    }

    public static Optional<RocketType> get(ResourceLocation id) {
        return Optional.ofNullable(TYPES.get(id));
    }

    public static Collection<RocketType> all() {
        return Collections.unmodifiableCollection(TYPES.values());
    }
}
