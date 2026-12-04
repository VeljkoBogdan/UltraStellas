package com.illuminatijoe.ultrastellas.data.planets;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.StarSystem;
import com.illuminatijoe.ultrastellas.api.planets.Planet;
import net.minecraft.resources.ResourceLocation;

public final class BarnardStarPlanets {
    public static final ResourceLocation BARNARD_STAR = StarSystem.register(UltraStellas.MOD_ID, "barnard_star",
            0xFFABAB7F, 3f).id();

    public static Planet BARNARD_D;
    public static Planet BARNARD_B;
    public static Planet BARNARD_C;
    public static Planet BARNARD_E;

    private BarnardStarPlanets() {}

    public static void init() {
        
    }
}
