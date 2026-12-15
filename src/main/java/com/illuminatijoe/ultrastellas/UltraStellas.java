package com.illuminatijoe.ultrastellas;

import com.illuminatijoe.ultrastellas.data.UltraStellasFluids;
import com.illuminatijoe.ultrastellas.data.blocks.UltraStellasBlocks;
import com.illuminatijoe.ultrastellas.data.planets.AlphaCentauriPlanets;
import com.illuminatijoe.ultrastellas.data.rockets.Rockets;
import com.illuminatijoe.ultrastellas.data.planets.SolarSystemPlanets;
import com.illuminatijoe.ultrastellas.network.ModNetwork;
import com.tterrag.registrate.Registrate;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(UltraStellas.MOD_ID)
public class UltraStellas {
    public static final String MOD_ID = "ultrastellas";
    public static final NonNullSupplier<Registrate> REGISTRATE = NonNullSupplier.lazy(() -> Registrate.create(MOD_ID));

    public UltraStellas(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        REGISTRATE.get();

        ModNetwork.init();

        UltraStellasBlocks.init();
        UltraStellasFluids.init();
        SolarSystemPlanets.init();
        AlphaCentauriPlanets.init();
        Rockets.init();
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {

        }
    }
}
