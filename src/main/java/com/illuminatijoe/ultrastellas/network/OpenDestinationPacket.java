package com.illuminatijoe.ultrastellas.network;

import com.illuminatijoe.ultrastellas.client.ClientPackets;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record OpenDestinationPacket(int rocketId, int rocketTier) {

    public static void encode(OpenDestinationPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.rocketId);
        buf.writeVarInt(packet.rocketTier);
    }

    public static OpenDestinationPacket decode(FriendlyByteBuf buf) {
        return new OpenDestinationPacket(buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(OpenDestinationPacket packet, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                ClientPackets.openDestination(packet.rocketId, packet.rocketTier));
    }
}
