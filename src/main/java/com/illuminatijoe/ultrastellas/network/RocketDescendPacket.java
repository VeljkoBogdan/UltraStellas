package com.illuminatijoe.ultrastellas.network;

import com.illuminatijoe.ultrastellas.api.rockets.RocketEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record RocketDescendPacket(int rocketId) {

    public static void encode(RocketDescendPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.rocketId);
    }

    public static RocketDescendPacket decode(FriendlyByteBuf buf) {
        return new RocketDescendPacket(buf.readVarInt());
    }

    public static void handle(RocketDescendPacket packet, Supplier<NetworkEvent.Context> context) {
        ServerPlayer sender = context.get().getSender();
        if (sender == null) return;

        Entity entity = sender.level().getEntity(packet.rocketId);
        if (entity instanceof RocketEntity rocket) {
            rocket.handleDescent(sender);
        }
    }
}
