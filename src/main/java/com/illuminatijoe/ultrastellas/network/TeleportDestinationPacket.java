package com.illuminatijoe.ultrastellas.network;

import com.illuminatijoe.ultrastellas.api.rockets.RocketEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.network.NetworkEvent;
import org.joml.Vector3f;

import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

public record TeleportDestinationPacket(int rocketId, ResourceLocation planetId) {

    public static void encode(TeleportDestinationPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.rocketId);
        buf.writeResourceLocation(packet.planetId);
    }

    public static TeleportDestinationPacket decode(FriendlyByteBuf buf) {
        return new TeleportDestinationPacket(buf.readVarInt(), buf.readResourceLocation());
    }

    public static void handle(TeleportDestinationPacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null && player.level().getEntity(packet.rocketId) instanceof RocketEntity rocket) {
                rocket.handleChoice(player, packet.planetId);
            }
        });

        ctx.get().setPacketHandled(true);
    }
}
