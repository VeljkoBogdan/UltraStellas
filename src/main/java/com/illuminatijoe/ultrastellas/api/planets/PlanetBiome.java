package com.illuminatijoe.ultrastellas.api.planets;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Supplier;
import java.util.regex.Pattern;

public record PlanetBiome(
        String name,
        float temperature,
        float downfall,
        boolean precipitation,
        Colors colors,
        Supplier<BlockState> surfaceBlock,
        Supplier<BlockState> fillerBlock,
        @Nullable ClimateRange climate,
        Map<GenerationStep.Decoration, List<ResourceKey<PlacedFeature>>> features,
        List<ResourceKey<ConfiguredWorldCarver<?>>> carvers,
        List<SpawnEntry> spawns
) {
    private static final Pattern NAME = Pattern.compile("[a-z0-9_]+");

    public PlanetBiome {
        if (!NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Biome name must match '[a-z0-9_]+': " + name);
        }
    }

    public PlanetBiome withClimate(ClimateRange range) {
        return new PlanetBiome(name, temperature, downfall, precipitation, colors, surfaceBlock, fillerBlock, range,
                features, carvers, spawns);
    }

    public record Colors(int sky, int fog, int water, int waterFog, OptionalInt grass, OptionalInt foliage) {}
    public record SpawnEntry(MobCategory category, EntityType<?> type, int weight, int min, int max) {}
    public record ClimateRange(Span temperature, Span humidity, Span continentalness, Span erosion, Span weirdness, float offset) {
        public record Span(float min, float max) {
            public static final Span ALL = new Span(-1.0f, 1.0f);

            public Span {
                if (min > max) throw new IllegalArgumentException("Span min is larger than max");
            }
        }

        public static ClimateRange any() {
            return new ClimateRange(Span.ALL, Span.ALL, Span.ALL, Span.ALL, Span.ALL, 0.0f);
        }

        public ClimateRange withTemperature(float min, float max) {
            return new ClimateRange(new Span(min, max), humidity, continentalness, erosion, weirdness, offset);
        }

        public ClimateRange withHumidity(float min, float max) {
            return new ClimateRange(temperature, new Span(min, max), continentalness, erosion, weirdness, offset);
        }

        public ClimateRange withContinentalness(float min, float max) {
            return new ClimateRange(temperature, humidity, new Span(min, max), erosion, weirdness, offset);
        }

        public ClimateRange withErosion(float min, float max) {
            return new ClimateRange(temperature, humidity, continentalness, new Span(min, max), weirdness, offset);
        }

        public ClimateRange withWeirdness(float min, float max) {
            return new ClimateRange(temperature, humidity, continentalness, erosion, new Span(min, max), offset);
        }
    }

    public static Builder builder(String name) {
        return new Builder(name);
    }

    public static final class Builder {
        private final String name;
        private float temperature = 0.5F;
        private float downfall = 0.0F;
        private boolean precipitation = false;
        private Integer sky, fog, water, waterFog, grass, foliage;
        private Supplier<BlockState> surface = Blocks.GRASS_BLOCK::defaultBlockState;
        private Supplier<BlockState> filler = Blocks.DIRT::defaultBlockState;
        private ClimateRange climate;
        private final Map<GenerationStep.Decoration, List<ResourceKey<PlacedFeature>>> features =
                new EnumMap<>(GenerationStep.Decoration.class);
        private final List<ResourceKey<ConfiguredWorldCarver<?>>> carvers = new ArrayList<>();
        private final List<SpawnEntry> spawns = new ArrayList<>();

        private Builder(String name) {
            this.name = name;
        }

        public Builder temperature(float t) { this.temperature = t; return this; }
        public Builder downfall(float d) { this.downfall = d; return this; }
        public Builder precipitation(boolean p) { this.precipitation = p; return this; }

        public Builder sky(int rgb) { this.sky = rgb; return this; }
        public Builder fog(int rgb) { this.fog = rgb; return this; }
        public Builder water(int rgb) { this.water = rgb; return this; }
        public Builder waterFog(int rgb) { this.waterFog = rgb; return this; }
        public Builder grass(int rgb) { this.grass = rgb; return this; }
        public Builder foliage(int rgb) { this.foliage = rgb; return this; }

        public Builder surface(Supplier<BlockState> top, Supplier<BlockState> filler) {
            this.surface = top;
            this.filler = filler;
            return this;
        }

        public Builder climate(ClimateRange range) { this.climate = range; return this; }

        public Builder feature(GenerationStep.Decoration step, ResourceKey<PlacedFeature> key) {
            features.computeIfAbsent(step, s -> new ArrayList<>()).add(key);
            return this;
        }

        public Builder feature(GenerationStep.Decoration step, String placedFeatureId) {
            return feature(step, ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.parse(placedFeatureId)));
        }

        public Builder carver(ResourceKey<ConfiguredWorldCarver<?>> key) {
            carvers.add(key);
            return this;
        }

        public Builder carver(String carverId) {
            return carver(ResourceKey.create(Registries.CONFIGURED_CARVER, ResourceLocation.parse(carverId)));
        }

        public Builder spawn(MobCategory category, EntityType<?> type, int weight, int min, int max) {
            spawns.add(new SpawnEntry(category, type, weight, min, max));
            return this;
        }

        PlanetBiome build(Colors defaults) {
            Colors colors = new Colors(
                    sky != null ? sky : defaults.sky(),
                    fog != null ? fog : defaults.fog(),
                    water != null ? water : defaults.water(),
                    waterFog != null ? waterFog : defaults.waterFog(),
                    grass != null ? OptionalInt.of(grass) : defaults.grass(),
                    foliage != null ? OptionalInt.of(foliage) : defaults.foliage());

            Map<GenerationStep.Decoration, List<ResourceKey<PlacedFeature>>> featureCopy = new EnumMap<>(GenerationStep.Decoration.class);
            features.forEach((k, v) -> featureCopy.put(k, List.copyOf(v)));

            return new PlanetBiome(name, temperature, downfall, precipitation, colors,
                    surface, filler, climate, featureCopy, List.copyOf(carvers), List.copyOf(spawns));
        }
    }
}
