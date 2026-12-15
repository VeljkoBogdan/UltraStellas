package com.illuminatijoe.ultrastellas.data;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.ForgeFlowingFluid;

public final class UltraStellasFluids {
    public static final FluidEntry<ForgeFlowingFluid.Flowing> ROCKET_FUEL = UltraStellas.REGISTRATE.get().fluid(
            "rocket_fuel",
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/rocket_fuel_still"),
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "block/rocket_fuel_flow"))
            .lang("Rocket Fuel")
            .properties(p -> p
                    .viscosity(2000)
                    .density(1400))
            .fluidProperties(p -> p
                    .levelDecreasePerBlock(1)
                    .slopeFindDistance(5)
                    .tickRate(7)
                    .explosionResistance(0f))
            .source(ForgeFlowingFluid.Source::new)
            .tag(UltraStellasTags.ROCKET_FUEL)
            .bucket()
                .lang("Bucket of Rocket Fuel")
                .build()
            .block()
                .build()
            .register();

    public static void init() {}
}
