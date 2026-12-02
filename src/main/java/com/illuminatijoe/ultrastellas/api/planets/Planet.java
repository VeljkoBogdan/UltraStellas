package com.illuminatijoe.ultrastellas.api.planets;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;

import javax.annotation.Nullable;
import java.util.List;
import java.util.OptionalLong;

public record Planet(
        ResourceLocation id,
        Physics physics,
        DimensionSettings dimension,
        TerrainSettings terrain,
        SkySettings sky,
        List<PlanetBiome> biomes,
        Orbit orbit,
        int tier,
        @Nullable ResourceLocation existingDimension
) {

    public static final float DEFAULT_CLOUD_HEIGHT = 192.0f;
    public static final int MIN_Y = -64;
    public static final int MAX_Y = 384;

    public Planet {
        biomes = List.copyOf(biomes);
    }

    public record Physics(float gravity, int surfaceTempC, boolean breathable) {}

    public record DimensionSettings(
            OptionalLong fixedTime,
            boolean hasSkyLight,
            boolean hasCeiling,
            boolean ultraWarm,
            boolean natural,
            double coordinateScale,
            boolean bedWorks,
            boolean respawnAnchorWorks,
            float ambientLight,
            boolean piglinSafe,
            boolean hasRaids,
            ResourceLocation effects
    ) {}

    public enum TerrainPreset {
        OVERWORLD,
        LARGE,
        AMPLIFIED
    }

    public record Stratum(int belowY, java.util.function.Supplier<BlockState> block) {}

    public record TerrainSettings(
            TerrainPreset preset,
            BlockState defaultBlock,
            BlockState defaultFluid,
            int seaLevel,
            boolean aquifers,
            boolean oreVeins,
            List<Stratum> strata
    ) {}

    public record Sun(ResourceLocation texture, float size, float phaseDeg, float tiltDeg, int argb) {}

    public record SkySettings(boolean vanillaSky, float cloudHeight, List<Sun> suns) {
        public boolean isCustom() {
            return !vanillaSky || cloudHeight != DEFAULT_CLOUD_HEIGHT || !suns.isEmpty();
        }
    }

    public record Orbit(ResourceLocation system, @Nullable ResourceLocation parent, float distance, float periodSeconds,
                        float startDeg, int argb, float radius) {}

    public boolean isExisting() {
        return existingDimension != null;
    }

    public ResourceKey<DimensionType> dimensionTypeKey() {
        return ResourceKey.create(Registries.DIMENSION_TYPE, id);
    }

    public ResourceKey<LevelStem> stemKey() {
        return ResourceKey.create(Registries.LEVEL_STEM, id);
    }

    public ResourceKey<Level> levelKey() {
        return ResourceKey.create(Registries.DIMENSION, existingDimension != null ? existingDimension : id);
    }

    public ResourceKey<NoiseGeneratorSettings> noiseKey() {
        return ResourceKey.create(Registries.NOISE_SETTINGS, id);
    }

    public ResourceKey<Biome> biomeKey(PlanetBiome biome) {
        return ResourceKey.create(Registries.BIOME,
                ResourceLocation.fromNamespaceAndPath(id.getNamespace(), id.getPath() + "_" + biome.name()));
    }

    public String translationKey() {
        return "planet." + id.getNamespace() + "." + id.getPath();
    }
}
