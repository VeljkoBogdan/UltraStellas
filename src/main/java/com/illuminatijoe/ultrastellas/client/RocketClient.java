package com.illuminatijoe.ultrastellas.client;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.rockets.RocketRegistry;
import com.illuminatijoe.ultrastellas.api.rockets.RocketType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UltraStellas.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class RocketClient {
    private RocketClient() {}

    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        for (var type : RocketRegistry.all()) {
            event.register(type.model());
        }
    }
}
