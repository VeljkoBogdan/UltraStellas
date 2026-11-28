package com.illuminatijoe.ultrastellas.api;

import net.minecraft.resources.ResourceLocation;

import java.util.*;

public record StarSystem(ResourceLocation id, int argb, float radius) {
    public static final Map<ResourceLocation, StarSystem> SYSTEMS = new LinkedHashMap<>();

    public static StarSystem register(String modId, String name, int argb, float radius) {
        return register(ResourceLocation.fromNamespaceAndPath(modId, name), argb, radius);
    }

    public static StarSystem register(ResourceLocation id, int argb, float radius) {
        StarSystem system = new StarSystem(id, argb, radius);
        if (SYSTEMS.putIfAbsent(id, system) != null) {
            throw new IllegalStateException("Star system already registered: '" + id + "'");
        }
        return system;
    }

    public static Optional<StarSystem> get(ResourceLocation id) {
        return Optional.ofNullable(SYSTEMS.get(id));
    }

    public static Collection<StarSystem> all() {
        return Collections.unmodifiableCollection(SYSTEMS.values());
    }

    public String translationKey() {
        return "system." + id.getNamespace() + "." + id.getPath();
    }
}
