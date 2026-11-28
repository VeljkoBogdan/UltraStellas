package com.illuminatijoe.ultrastellas.data.planets;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.PlanetRegistry;
import com.illuminatijoe.ultrastellas.api.planets.Planet;
import com.illuminatijoe.ultrastellas.api.planets.PlanetBiome;
import com.illuminatijoe.ultrastellas.api.planets.PlanetBuilder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class SolarSystemPlanets {
    public static Planet MARS;
    public static Planet NEPTUNE;

    private SolarSystemPlanets() {}

    public static void init() {
        MARS = PlanetBuilder.create(UltraStellas.MOD_ID, "mars")
                .gravity(0.38f).temperature(-60).breathable(false)
                .sky(0xc9a27a).fog(0xb07a5a)
                .noOceans()
                .stratum(Planet.MAX_Y, Blocks.RED_SANDSTONE.defaultBlockState())
                .biome("rust_plains", b -> b
                        .temperature(0.8f)
                        .surface(Blocks.RED_SAND.defaultBlockState(), Blocks.RED_SANDSTONE.defaultBlockState())
                        .carver("minecraft:cave")
                        .climate(PlanetBiome.ClimateRange.any()))
                .register();

        NEPTUNE = PlanetBuilder.create(UltraStellas.MOD_ID, "neptune")
                .gravity(0.9f).temperature(-30).breathable(false)
                .sky(0x0a1030).fog(0x1a2a55)
                .terrain(Planet.TerrainPreset.AMPLIFIED)
                .noOceans()
                .stratum(Planet.MAX_Y, Blocks.BLUE_ICE.defaultBlockState())
                .biome("ice_sheet", b -> b
                        .temperature(-0.8f)
                        .surface(Blocks.SNOW_BLOCK.defaultBlockState(), Blocks.PACKED_ICE.defaultBlockState())
                        .carver("minecraft:cave"))
                .biome("frozen_craters", b -> b
                        .temperature(-0.5F)
                        .surface(Blocks.PACKED_ICE.defaultBlockState(), Blocks.BLUE_ICE.defaultBlockState())
                        .carver("minecraft:cave"))
                .register();
    }
}
