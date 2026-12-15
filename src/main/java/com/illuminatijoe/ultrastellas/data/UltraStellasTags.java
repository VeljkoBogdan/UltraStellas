package com.illuminatijoe.ultrastellas.data;

import com.illuminatijoe.ultrastellas.UltraStellas;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

public final class UltraStellasTags {
    public static final TagKey<Fluid> ROCKET_FUEL = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(
            UltraStellas.MOD_ID, "rocket_fuel"));
}
