package com.illuminatijoe.ultrastellas.data.planets;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.StarSystem;
import com.illuminatijoe.ultrastellas.api.planets.Planet;
import com.illuminatijoe.ultrastellas.api.planets.PlanetBiome;
import com.illuminatijoe.ultrastellas.api.planets.PlanetBuilder;
import net.minecraft.resources.ResourceLocation;

import static com.illuminatijoe.ultrastellas.data.blocks.UltraStellasBlocks.MERCURY_DUST;
import static com.illuminatijoe.ultrastellas.data.blocks.UltraStellasBlocks.MERCURY_STONE;

public final class AlphaCentauriPlanets {
    public static final ResourceLocation ALPHA_CENTAURI = StarSystem.register(UltraStellas.MOD_ID, "alpha_centauri",
            0xFFE6D27F, 6f).id();

    public static Planet PROXIMA_B;
    public static Planet PROXIMA_D;

    private AlphaCentauriPlanets() {}

    public static void init() {
        PROXIMA_B = PlanetBuilder.create(UltraStellas.MOD_ID, "proxima_b")
                .tier(4)
                .system(ALPHA_CENTAURI).orbit(5f, 280f, 75f)
                .mapStyle(0xc79a5f, 2.7f)
                .gravity(1.15f).temperature(-39).breathable(false)
                .sky(0xe6b77a).fog(0x75634b)
                .noOceans()
                .noClouds()
                .noVanillaSky()
                .sun(ResourceLocation.parse("ultrastellas:textures/environment/alpha_centauri.png"),
                        60f, 15f, 35f, 0xFFFFFFFF)
                .stratum(Planet.MAX_Y, MERCURY_STONE::getDefaultState)
                .biome("impact_basins", b -> b
                        .temperature(0.9f)
                        .surface(MERCURY_DUST::getDefaultState, MERCURY_STONE::getDefaultState)
                        .carver("minecraft:cave")
                        .climate(PlanetBiome.ClimateRange.any()))
                .register();

        PROXIMA_D = PlanetBuilder.create(UltraStellas.MOD_ID, "proxima_d")
                .tier(4)
                .system(ALPHA_CENTAURI).orbit(2f, 90f, 30f)
                .mapStyle(0x4f6631, 2.7f)
                .gravity(0.5f).temperature(87).breathable(false)
                .sky(0x4f6631).fog(0x334a16)
                .noOceans()
                .noClouds()
                .noVanillaSky()
                .sun(ResourceLocation.parse("ultrastellas:textures/environment/alpha_centauri.png"),
                        80f, 0f, 15f, 0xFFFFFFFF)
                .stratum(Planet.MAX_Y, MERCURY_STONE::getDefaultState)
                .biome("impact_basins", b -> b
                        .temperature(0.9f)
                        .surface(MERCURY_DUST::getDefaultState, MERCURY_STONE::getDefaultState)
                        .carver("minecraft:cave")
                        .climate(PlanetBiome.ClimateRange.any()))
                .register();
    }
}
