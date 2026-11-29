package com.illuminatijoe.ultrastellas.network;

import com.illuminatijoe.ultrastellas.api.rockets.RocketEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import javax.annotation.Nullable;
import java.util.function.Supplier;

public record RocketChoicePacket(int rocketId, @Nullable ResourceLocation planetId) {

    public static void encode(RocketChoicePacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.rocketId);
        buf.writeBoolean(packet.planetId != null);
        if (packet.planetId != null) {
            buf.writeResourceLocation(packet.planetId);
        }
    }

    public static RocketChoicePacket decode(FriendlyByteBuf buf) {
        int rocketId = buf.readVarInt();
        ResourceLocation planetId = buf.readBoolean() ? buf.readResourceLocation() : null;

        return new RocketChoicePacket(rocketId, planetId);
    }

    public static void handle(RocketChoicePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        if (sender == null) return;

        Entity entity = sender.level().getEntity(packet.rocketId);
        if (entity instanceof RocketEntity rocket) {
            rocket.handleChoice(sender, packet.planetId);
        }
    }
}
