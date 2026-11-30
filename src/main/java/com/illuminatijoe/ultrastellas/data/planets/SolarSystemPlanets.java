package com.illuminatijoe.ultrastellas.data.planets;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.StarSystem;
import com.illuminatijoe.ultrastellas.api.planets.Planet;
import com.illuminatijoe.ultrastellas.api.planets.PlanetBiome;
import com.illuminatijoe.ultrastellas.api.planets.PlanetBuilder;
import com.illuminatijoe.ultrastellas.data.blocks.UltraStellasBlocks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

import static com.illuminatijoe.ultrastellas.data.blocks.UltraStellasBlocks.*;

public final class SolarSystemPlanets {
    public static final ResourceLocation sol = StarSystem.register(UltraStellas.MOD_ID, "sol",
            0xFFFFD27F, 7f).id();

    public static Planet MERCURY;
    public static Planet VENUS;
    public static Planet MARS;
    public static Planet JUPITER;
    public static Planet SATURN;
    public static Planet URANUS;
    public static Planet NEPTUNE;

    private SolarSystemPlanets() {}

    public static void init() {
        MERCURY = PlanetBuilder.create(UltraStellas.MOD_ID, "mercury")
                .tier(1)
                .system(sol).orbit(1f, 90f, 40f).mapStyle(0x75674d, 3.3f)
                .gravity(1.3f).temperature(80).breathable(false)
                .sky(0x635748).fog(0x544f49)
                .noOceans()
                .noClouds()
                .noVanillaSky()
                .sun(ResourceLocation.parse("minecraft:textures/environment/sun.png"),
                        80f, 15f, 8f, 0xFFFFFFFF)
                .stratum(Planet.MAX_Y, MERCURY_STONE::getDefaultState)
                .biome("impact_basins", b -> b
                        .temperature(0.9f)
                        .surface(MERCURY_DUST::getDefaultState, MERCURY_STONE::getDefaultState)
                        .carver("minecraft:cave")
                        .climate(PlanetBiome.ClimateRange.any()))
                .register();

        VENUS = PlanetBuilder.create(UltraStellas.MOD_ID, "venus")
                .tier(1)
                .system(sol).orbit(2f, 90f, 25f).mapStyle(0x695c34, 2.4f)
                .gravity(1.1f).temperature(50).breathable(false)
                .sky(0x8f8871).fog(0x635d49)
                .noOceans()
                .noClouds()
                .noVanillaSky()
                .sun(ResourceLocation.parse("minecraft:textures/environment/sun.png"),
                        60f, 15f, 8f, 0xFFFFFFFF)
                .stratum(Planet.MAX_Y, VENUS_STONE::getDefaultState)
                .biome("venus_surface", b -> b
                        .temperature(0.9f)
                        .surface(VENUS_SAND::getDefaultState, VENUS_STONE::getDefaultState)
                        .carver("minecraft:cave")
                        .climate(PlanetBiome.ClimateRange.any()))
                .register();

        MARS = PlanetBuilder.create(UltraStellas.MOD_ID, "mars")
                .tier(1)
                .system(sol).orbit(3f, 90f, 120f).mapStyle(0xC1440E, 2.6f)
                .gravity(0.38f).temperature(-60).breathable(false)
                .sky(0xc9a27a).fog(0xb07a5a)
                .noOceans()
                .noClouds()
                .noVanillaSky()
                .sun(ResourceLocation.parse("minecraft:textures/environment/sun.png"),
                        45f, 0f, 5f, 0xFFFFFFFF)
                .stratum(Planet.MAX_Y, Blocks.RED_SANDSTONE::defaultBlockState)
                .biome("rust_plains", b -> b
                        .temperature(0.8f)
                        .surface(Blocks.RED_SAND::defaultBlockState, Blocks.RED_SANDSTONE::defaultBlockState)
                        .carver("minecraft:cave")
                        .climate(PlanetBiome.ClimateRange.any()))
                .register();

        JUPITER = PlanetBuilder.create(UltraStellas.MOD_ID, "jupiter")
                .tier(2)
                .system(sol).orbit(6f, 200f, 90f).mapStyle(0x803d2d, 5f)
                .gravity(1.5f).temperature(60).breathable(false)
                .sky(0x9c8041).fog(0x96762c)
                .noOceans()
                .noClouds()
                .noVanillaSky()
                .sun(ResourceLocation.parse("minecraft:textures/environment/sun.png"),
                        25f, 0f, 2f, 0xFFFFFFFF)
                .stratum(Planet.MAX_Y, Blocks.RED_TERRACOTTA::defaultBlockState)
                .biome("jupiter_surface", b -> b
                        .temperature(0.8f)
                        .surface(Blocks.RED_CONCRETE_POWDER::defaultBlockState, Blocks.RED_TERRACOTTA::defaultBlockState)
                        .carver("minecraft:cave")
                        .climate(PlanetBiome.ClimateRange.any()))
                .register();

        SATURN = PlanetBuilder.create(UltraStellas.MOD_ID, "saturn")
                .tier(2)
                .system(sol).orbit(7f, 250f, 280f).mapStyle(0x7d802d, 5.2f)
                .gravity(1.5f).temperature(60).breathable(false)
                .sky(0x9ba838).fog(0x6d7a49)
                .noOceans()
                .noClouds()
                .noVanillaSky()
                .sun(ResourceLocation.parse("minecraft:textures/environment/sun.png"),
                        20f, 0f, 18f, 0xFFFFFFFF)
                .stratum(Planet.MAX_Y, Blocks.YELLOW_TERRACOTTA::defaultBlockState)
                .biome("saturn_surface", b -> b
                        .temperature(0.8f)
                        .surface(Blocks.YELLOW_CONCRETE_POWDER::defaultBlockState, Blocks.YELLOW_TERRACOTTA::defaultBlockState)
                        .carver("minecraft:cave")
                        .climate(PlanetBiome.ClimateRange.any()))
                .register();

        URANUS = PlanetBuilder.create(UltraStellas.MOD_ID, "uranus")
                .tier(3)
                .system(sol).orbit(8f, 340f, 330f).mapStyle(0x31c8d6, 1.8f)
                .gravity(1.5f).temperature(60).breathable(false)
                .sky(0xc5e0e0).fog(0xc5e0e0)
                .noOceans()
                .noClouds()
                .noVanillaSky()
                .sun(ResourceLocation.parse("minecraft:textures/environment/sun.png"),
                        15f, 0f, 12f, 0xFFFFFFFF)
                .stratum(Planet.MAX_Y, Blocks.PACKED_ICE::defaultBlockState)
                .biome("uranus_surface", b -> b
                        .temperature(0.8f)
                        .surface(Blocks.ICE::defaultBlockState, Blocks.ICE::defaultBlockState)
                        .carver("minecraft:cave")
                        .climate(PlanetBiome.ClimateRange.any()))
                .register();

        NEPTUNE = PlanetBuilder.create(UltraStellas.MOD_ID, "neptune")
                .tier(3)
                .system(sol).orbit(9f, 400f, 50f).mapStyle(0x18208f, 1.9f)
                .gravity(0.9f).temperature(-30).breathable(false)
                .sky(0x0a1030).fog(0x1a2a55)
                .terrain(Planet.TerrainPreset.AMPLIFIED)
                .noOceans()
                .noClouds()
                .noVanillaSky()
                .stratum(Planet.MAX_Y, Blocks.BLUE_ICE::defaultBlockState)
                .sun(ResourceLocation.parse("minecraft:textures/environment/sun.png"),
                        10f, 0f, 26f, 0xFFFFFFFF)
                .biome("ice_sheet", b -> b
                        .temperature(-0.8f)
                        .surface(Blocks.SNOW_BLOCK::defaultBlockState, Blocks.PACKED_ICE::defaultBlockState)
                        .carver("minecraft:cave"))
                .biome("frozen_craters", b -> b
                        .temperature(-0.5F)
                        .surface(Blocks.PACKED_ICE::defaultBlockState, Blocks.BLUE_ICE::defaultBlockState)
                        .carver("minecraft:cave"))
                .register();
    }
}
