package com.illuminatijoe.ultrastellas.client;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.rockets.RocketEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = UltraStellas.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RocketDismount {

    @SubscribeEvent
    public static void onDismount(EntityMountEvent event) {
        if (event.isMounting()) return;
        if (event.getLevel().isClientSide) return;
        if (!(event.getEntityBeingMounted() instanceof RocketEntity rocket)) return;
        if (!(event.getEntityMounting() instanceof ServerPlayer player)) return;
        if (rocket.canRiderLeave()) return;

        event.setCanceled(true);
        player.displayClientMessage(Component.literal("You can't leave while the rocket is flying!"), true);
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        boolean riding = entity.getVehicle() instanceof RocketEntity;
        boolean grace = entity.getPersistentData().getLong("ultrastellas_safe_until") >
                entity.level().getGameTime();
        if (riding || grace) {
            event.setCanceled(true);
        }
    }
}
