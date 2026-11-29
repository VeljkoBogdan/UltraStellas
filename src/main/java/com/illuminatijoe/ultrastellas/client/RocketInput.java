package com.illuminatijoe.ultrastellas.client;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.rockets.RocketEntity;
import com.illuminatijoe.ultrastellas.network.ModNetwork;
import com.illuminatijoe.ultrastellas.network.RocketDescendPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UltraStellas.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class RocketInput {
    private static boolean wasDown;

    private RocketInput() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;

        boolean down = player != null
                && minecraft.screen == null
                && player.getVehicle() instanceof RocketEntity rocket
                && rocket.getState() == RocketEntity.State.ORBIT
                && minecraft.options.keyJump.isDown();

        if (down && !wasDown) {
            ModNetwork.CHANNEL.sendToServer(new RocketDescendPacket(player.getVehicle().getId()));
        }
        wasDown = down;
    }
}
