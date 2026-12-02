package com.illuminatijoe.ultrastellas.network;

import com.illuminatijoe.ultrastellas.UltraStellas;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(UltraStellas.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private ModNetwork() {}

    public static void init() {
        int id = 0;

        CHANNEL.messageBuilder(OpenDestinationPacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(OpenDestinationPacket::encode)
                .decoder(OpenDestinationPacket::decode)
                .consumerMainThread(OpenDestinationPacket::handle)
                .add();

        CHANNEL.messageBuilder(RocketChoicePacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RocketChoicePacket::encode)
                .decoder(RocketChoicePacket::decode)
                .consumerMainThread(RocketChoicePacket::handle)
                .add();

        CHANNEL.messageBuilder(RocketDescendPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RocketDescendPacket::encode)
                .decoder(RocketDescendPacket::decode)
                .consumerMainThread(RocketDescendPacket::handle)
                .add();

        CHANNEL.messageBuilder(TeleportDestinationPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(TeleportDestinationPacket::encode)
                .decoder(TeleportDestinationPacket::decode)
                .consumerMainThread(TeleportDestinationPacket::handle)
                .add();
    }
}
