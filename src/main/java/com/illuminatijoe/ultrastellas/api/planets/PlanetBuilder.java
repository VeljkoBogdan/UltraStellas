package com.illuminatijoe.ultrastellas.api.planets;

import com.illuminatijoe.ultrastellas.api.PlanetRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class PlanetBuilder {

    private final ResourceLocation id;

    // physics
    private float gravity = 1.0F;
    private int temperatureC = 15;
    private boolean breathable = true;

    // dimension type
    private OptionalLong fixedTime = OptionalLong.empty();
    private boolean hasSkyLight = true;
    private boolean natural = true;
    private double coordinateScale = 1.0;
    private boolean bedWorks = false;
    private boolean respawnAnchorWorks = false;
    private float ambientLight = 0.0F;
    private boolean piglinSafe = false;
    private boolean hasRaids = false;
    private ResourceLocation effects = BuiltinDimensionTypes.OVERWORLD_EFFECTS;

    // default biome colors
    private int sky = 0x78A7FF;
    private int fog = 0xC0D8FF;
    private int water = 0x3F76E4;
    private int waterFog = 0x050533;
    private OptionalInt grass = OptionalInt.empty();
    private OptionalInt foliage = OptionalInt.empty();

    // terrain
    private Planet.TerrainPreset preset = Planet.TerrainPreset.OVERWORLD;
    private BlockState defaultBlock = Blocks.STONE.defaultBlockState();
    private BlockState defaultFluid = Blocks.WATER.defaultBlockState();
    private int seaLevel = 63;
    private boolean aquifers = false;
    private boolean oreVeins = false;
    private List<Planet.Stratum> strata = new ArrayList<>();

    // sky
    private boolean vanillaSky = true;
    private float cloudHeight = Planet.DEFAULT_CLOUD_HEIGHT;
    private final List<Planet.Sun> suns = new ArrayList<>();

    // biomes
    private final List<PlanetBiome.Builder> biomes = new ArrayList<>();
    private final List<String> biomeNames = new ArrayList<>();

    // orbit
    private ResourceLocation system;
    private ResourceLocation parent;
    private float orbitDistance = 1f;
    private float orbitPeriod = 60f;
    private float orbitStart = 0f;
    private int mapColor = 0xFFAAAAAA;
    private float mapRadius = 3f;

    // tier
    private int tier = 1;

    // existing
    private ResourceLocation existingDimension = null;

    private PlanetBuilder(ResourceLocation id) {
        this.id = id;
    }

    public static PlanetBuilder create(ResourceLocation id) {
        return new PlanetBuilder(id);
    }

    public static PlanetBuilder create(String modId, String name) {
        return new PlanetBuilder(ResourceLocation.fromNamespaceAndPath(modId, name));
    }

    /** Relative to Earth */
    public PlanetBuilder gravity(float g) { this.gravity = g; return this; }
    public PlanetBuilder temperature(int celsius) { this.temperatureC = celsius; return this; }
    public PlanetBuilder breathable(boolean b) { this.breathable = b; return this; }
    public PlanetBuilder fixedTime(long ticks) { this.fixedTime = OptionalLong.of(ticks); return this; }
    public PlanetBuilder hasSkyLight(boolean b) { this.hasSkyLight = b; return this; }
    public PlanetBuilder natural(boolean b) { this.natural = b; return this; }
    public PlanetBuilder coordinateScale(double s) { this.coordinateScale = s; return this; }
    public PlanetBuilder bedWorks(boolean b) { this.bedWorks = b; return this; }
    public PlanetBuilder respawnAnchorWorks(boolean b) { this.respawnAnchorWorks = b; return this; }
    public PlanetBuilder ambientLight(float a) { this.ambientLight = a; return this; }
    public PlanetBuilder piglinSafe(boolean b) { this.piglinSafe = b; return this; }
    public PlanetBuilder hasRaids(boolean b) { this.hasRaids = b; return this; }
    public PlanetBuilder effects(ResourceLocation id) { this.effects = id; return this; }
    public PlanetBuilder sky(int rgb) { this.sky = rgb; return this; }
    public PlanetBuilder fog(int rgb) { this.fog = rgb; return this; }
    public PlanetBuilder water(int rgb) { this.water = rgb; return this; }
    public PlanetBuilder waterFog(int rgb) { this.waterFog = rgb; return this; }
    public PlanetBuilder grass(int rgb) { this.grass = OptionalInt.of(rgb); return this; }
    public PlanetBuilder foliage(int rgb) { this.foliage = OptionalInt.of(rgb); return this; }
    public PlanetBuilder terrain(Planet.TerrainPreset preset) { this.preset = preset; return this; }
    public PlanetBuilder defaultBlock(BlockState state) { this.defaultBlock = state; return this; }
    public PlanetBuilder system(ResourceLocation id) { this.system = id; return this; }
    public PlanetBuilder moonOf(ResourceLocation id) { this.parent = id; return this; }
    public PlanetBuilder tier(int tier) { this.tier = tier; return this; }
    public PlanetBuilder existingDimension(ResourceLocation existingDimension) {
        this.existingDimension = existingDimension;
        return this;
    }
    public PlanetBuilder defaultFluid(BlockState state, int seaLevel) {
        this.defaultFluid = state;
        this.seaLevel = seaLevel;
        return this;
    }

    public PlanetBuilder noOceans() {
        this.defaultFluid = Blocks.AIR.defaultBlockState();
        this.seaLevel = Planet.MIN_Y;
        return this;
    }

    public PlanetBuilder aquifers(boolean b) { this.aquifers = b; return this; }
    public PlanetBuilder oreVeins(boolean b) { this.oreVeins = b; return this; }

    public PlanetBuilder biome(String name, Consumer<PlanetBiome.Builder> config) {
        PlanetBiome.Builder b = PlanetBiome.builder(name);
        config.accept(b);
        biomes.add(b);
        biomeNames.add(name);
        return this;
    }

    public PlanetBuilder stratum(int belowY, Supplier<BlockState> block) {
        strata.add(new Planet.Stratum(belowY, block));
        return this;
    }

    public PlanetBuilder noClouds() {
        this.cloudHeight = Float.NaN;
        return this;
    }

    public PlanetBuilder cloudHeight(float y) {
        this.cloudHeight = y;
        return this;
    }

    public PlanetBuilder noVanillaSky() {
        this.vanillaSky = false;
        return this;
    }

    public PlanetBuilder sun(ResourceLocation texture, float size, float phaseDeg, float tiltDeg, int argb) {
        suns.add(new Planet.Sun(texture, size, phaseDeg, tiltDeg, argb));
        return this;
    }

    public PlanetBuilder orbit(float distance, float periodSeconds, float startDeg) {
        this.orbitDistance = distance;
        this.orbitPeriod = periodSeconds;
        this.orbitStart = startDeg;
        return this;
    }

    public PlanetBuilder mapStyle(int rgb, float radius) {
        this.mapColor = 0xFF000000 | rgb;
        this.mapRadius = radius;
        return this;
    }

    public Planet build() {
        if (existingDimension == null && biomes.isEmpty()) {
            throw new IllegalStateException("Planet " + id + " needs at least one biome");
        }
        if (new HashSet<>(biomeNames).size() != biomeNames.size()) {
            throw new IllegalStateException("Planet " + id + " has duplicate biome names: " + biomeNames);
        }

        Planet.Orbit orbit = new Planet.Orbit(system, parent, orbitDistance, orbitPeriod, orbitStart, mapColor, mapRadius);
        if (orbit.system() == null) throw new IllegalStateException("System: '" + system + "' does not exist!");

        Planet.SkySettings skySettings = new Planet.SkySettings(vanillaSky, cloudHeight, List.copyOf(suns));
        ResourceLocation fx = skySettings.isCustom() ? id : effects;

        PlanetBiome.Colors defaults = new PlanetBiome.Colors(sky, fog, water, waterFog, grass, foliage);
        List<PlanetBiome> built = new ArrayList<>();
        for (PlanetBiome.Builder b : biomes) {
            built.add(b.build(defaults));
        }

        if (built.size() > 1) {
            long withClimate = built.stream().filter(b -> b.climate() != null).count();
            if (withClimate == 0) {
                spreadAlongTemperature(built);
            } else if (withClimate != built.size()) {
                throw new IllegalStateException("Planet " + id
                        + ": either give every biome a climate range or none");
            }
        }

        return new Planet(
                id,
                new Planet.Physics(gravity, temperatureC, breathable),
                new Planet.DimensionSettings(fixedTime, hasSkyLight, false, false, natural, coordinateScale,
                        bedWorks, respawnAnchorWorks, ambientLight, piglinSafe, hasRaids, fx),
                new Planet.TerrainSettings(preset, defaultBlock, defaultFluid, seaLevel, aquifers, oreVeins, strata),
                new Planet.SkySettings(vanillaSky, cloudHeight, suns),
                built,
                new Planet.Orbit(system, parent, orbitDistance, orbitPeriod, orbitStart, mapColor, mapRadius),
                tier,
                existingDimension);
    }

    public Planet register() {
        return PlanetRegistry.register(build());
    }

    private static void spreadAlongTemperature(List<PlanetBiome> list) {
        int n = list.size();
        float width = 2.0F / n;
        for (int i = 0; i < n; i++) {
            float min = -1.0F + i * width;
            float max = (i == n - 1) ? 1.0F : min + width;
            list.set(i, list.get(i).withClimate(PlanetBiome.ClimateRange.any().withTemperature(min, max)));
        }
    }
}
