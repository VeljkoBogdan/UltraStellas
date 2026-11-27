package com.illuminatijoe.ultrastellas.datagen;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.PlanetRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = UltraStellas.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {
    private DataGenerators() {}

    public static void init() {}

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        System.out.println("[UltraStellas]: gather data, planets = " + PlanetRegistry.all().size() +
                ", includeServer = " + event.includeServer());

        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        // planets already have to be registered before this point!
        // best to register planets in mod constructor
        generator.addProvider(event.includeServer(), PlanetDatapackProvider.create(output, lookup,
                PlanetRegistry.all(), UltraStellas.MOD_ID));
    }
}
