package com.illuminatijoe.ultrastellas.data.planets;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.StarSystem;
import com.illuminatijoe.ultrastellas.api.planets.Planet;
import net.minecraft.resources.ResourceLocation;

public final class TauCetiPlanets {
    public static final ResourceLocation TAU_CETI = StarSystem.register(UltraStellas.MOD_ID, "tau_ceti",
            0xFFEFD27F, 6f).id();

    public static Planet TAU_CETI_G;
    public static Planet TAU_CETI_H;
    public static Planet TAU_CETI_E;
    public static Planet TAU_CETI_F;

    private TauCetiPlanets() {}

    public static void init() {

    }
}
