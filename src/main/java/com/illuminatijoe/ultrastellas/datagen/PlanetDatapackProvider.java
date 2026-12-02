package com.illuminatijoe.ultrastellas.datagen;

import com.illuminatijoe.ultrastellas.api.planets.Planet;
import com.illuminatijoe.ultrastellas.api.planets.PlanetBiome;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.DimensionTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.world.level.biome.Climate.Parameter.span;

public final class PlanetDatapackProvider {
    private PlanetDatapackProvider() {}

    public static DatapackBuiltinEntriesProvider create(PackOutput output,
                                                        CompletableFuture<HolderLookup.Provider> lookup,
                                                        Collection<Planet> planets,
                                                        String modId) {
        return new DatapackBuiltinEntriesProvider(output, lookup, registrySet(planets), Set.of(modId));
    }

    public static RegistrySetBuilder registrySet(Collection<Planet> planets) {
        List<Planet> list = planets.stream().filter(p -> !p.isExisting()).toList();
        return new RegistrySetBuilder()
                .add(Registries.DIMENSION_TYPE,
                        ctx -> list.forEach(planet -> registerDimensionType(ctx, planet)))
                .add(Registries.BIOME,
                        ctx -> list.forEach(planet -> registerBiomes(ctx, planet)))
                .add(Registries.NOISE_SETTINGS,
                        ctx -> list.forEach(planet -> registerNoise(ctx, planet)))
                .add(Registries.LEVEL_STEM,
                        ctx -> list.forEach(planet -> registerLevel(ctx, planet)));

    }

    public static void registerDimensionType(BootstapContext<DimensionType> ctx, Planet planet) {
        Planet.DimensionSettings settings = planet.dimension();
        ctx.register(planet.dimensionTypeKey(), new DimensionType(
                settings.fixedTime(),
                settings.hasSkyLight(),
                settings.hasCeiling(),
                settings.ultraWarm(),
                settings.natural(),
                settings.coordinateScale(),
                settings.bedWorks(),
                settings.respawnAnchorWorks(),
                Planet.MIN_Y,
                Planet.MAX_Y,
                Planet.MAX_Y,
                BlockTags.INFINIBURN_OVERWORLD,
                settings.effects(),
                settings.ambientLight(),
                new DimensionType.MonsterSettings(
                        settings.piglinSafe(),
                        settings.hasRaids(),
                        UniformInt.of(0, 7),
                        0)
        ));
    }

    public static void registerBiomes(BootstapContext<Biome> ctx, Planet planet) {
        HolderGetter<PlacedFeature> placed = ctx.lookup(Registries.PLACED_FEATURE);
        HolderGetter<ConfiguredWorldCarver<?>> carvers = ctx.lookup(Registries.CONFIGURED_CARVER);

        for (var biome : planet.biomes()) {
            BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(placed, carvers);
            biome.features().forEach((step, keys) ->
                    keys.forEach(key -> generation.addFeature(step, placed.getOrThrow(key))));
            biome.carvers().forEach(key ->
                    generation.addCarver(GenerationStep.Carving.AIR, carvers.getOrThrow(key)));

            MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
            biome.spawns().forEach(action -> spawns.addSpawn(action.category(),
                    new MobSpawnSettings.SpawnerData(action.type(), action.weight(), action.min(), action.max())));

            PlanetBiome.Colors colors = biome.colors();
            BiomeSpecialEffects.Builder effects = new BiomeSpecialEffects.Builder()
                    .skyColor(colors.sky())
                    .fogColor(colors.fog())
                    .waterColor(colors.water())
                    .waterFogColor(colors.waterFog());
            colors.grass().ifPresent(effects::grassColorOverride);
            colors.foliage().ifPresent(effects::foliageColorOverride);

            ctx.register(planet.biomeKey(biome), new Biome.BiomeBuilder()
                    .hasPrecipitation(biome.precipitation())
                    .temperature(biome.temperature())
                    .downfall(biome.downfall())
                    .specialEffects(effects.build())
                    .mobSpawnSettings(spawns.build())
                    .generationSettings(generation.build())
                    .build());
        }
    }

    public static void registerNoise(BootstapContext<NoiseGeneratorSettings> ctx, Planet planet) {
        Planet.TerrainSettings terrain = planet.terrain();

        NoiseGeneratorSettings base = NoiseGeneratorSettings.overworld(ctx,
                terrain.preset() == Planet.TerrainPreset.LARGE,
                terrain.preset() == Planet.TerrainPreset.AMPLIFIED);

        Climate.Parameter all = Climate.Parameter.span(-1.0f, 1.0f);
        Climate.ParameterPoint spawnAnywhere = Climate.parameters(all, all, all, all,
                Climate.Parameter.span(0.0f, 1.0f), all, 0.0f);

        ctx.register(planet.noiseKey(), new NoiseGeneratorSettings(
                base.noiseSettings(),
                terrain.defaultBlock(),
                terrain.defaultFluid(),
                base.noiseRouter(),
                surfaceRule(planet),
                List.of(spawnAnywhere),
                terrain.seaLevel(),
                false,
                terrain.aquifers(),
                terrain.oreVeins(),
                false));
    }

    private static SurfaceRules.RuleSource surfaceRule(Planet planet) {
        List<SurfaceRules.RuleSource> rules = new ArrayList<>();

        rules.add(SurfaceRules.ifTrue(
                SurfaceRules.verticalGradient("bedrock_floor", VerticalAnchor.bottom(), VerticalAnchor.aboveBottom(5)),
                SurfaceRules.state(Blocks.BEDROCK.defaultBlockState())));

        for (var biome : planet.biomes()) {
            rules.add(SurfaceRules.ifTrue(
                    SurfaceRules.isBiome(planet.biomeKey(biome)),
                    SurfaceRules.sequence(
                            SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.state(biome.surfaceBlock().get())),
                            SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, SurfaceRules.state(biome.fillerBlock().get())))));
        }

        planet.terrain().strata().stream()
                .sorted(Comparator.comparingInt(Planet.Stratum::belowY))
                .forEach(stratum -> rules.add(SurfaceRules.ifTrue(
                        SurfaceRules.not(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(stratum.belowY()), 0)),
                        SurfaceRules.state(stratum.block().get())
                )));

        return SurfaceRules.sequence(rules.toArray(SurfaceRules.RuleSource[]::new));
    }

    private static void registerLevel(BootstapContext<LevelStem> ctx, Planet planet) {
        HolderGetter<DimensionType> types = ctx.lookup(Registries.DIMENSION_TYPE);
        HolderGetter<Biome> biomes = ctx.lookup(Registries.BIOME);
        HolderGetter<NoiseGeneratorSettings> noises = ctx.lookup(Registries.NOISE_SETTINGS);

        ctx.register(planet.stemKey(), new LevelStem(
                types.getOrThrow(planet.dimensionTypeKey()),
                new NoiseBasedChunkGenerator(biomeSource(planet, biomes), noises.getOrThrow(planet.noiseKey()))));
    }

    private static BiomeSource biomeSource(Planet planet, HolderGetter<Biome> biomes) {
        if (planet.biomes().size() == 1) {
            return new FixedBiomeSource(biomes.getOrThrow(planet.biomeKey(planet.biomes().get(0))));
        }

        List<Pair<Climate.ParameterPoint, Holder<Biome>>> entries = new ArrayList<>();
        for (var biome : planet.biomes()) {
            PlanetBiome.ClimateRange range = biome.climate();
            Climate.ParameterPoint point = Climate.parameters(
                    span(range.temperature()),
                    span(range.humidity()),
                    span(range.continentalness()),
                    span(range.erosion()),
                    Climate.Parameter.span(0.0f, 1.0f),
                    span(range.weirdness()),
                    range.offset());
            Holder<Biome> holder = biomes.getOrThrow(planet.biomeKey(biome));
            entries.add(Pair.of(point, holder));
        }

        return MultiNoiseBiomeSource.createFromList(new Climate.ParameterList<>(entries));
    }

    private static Climate.Parameter span(PlanetBiome.ClimateRange.Span s) {
        return Climate.Parameter.span(s.min(), s.max());
    }
}
