package com.illuminatijoe.ultrastellas.client;

import com.illuminatijoe.ultrastellas.client.ui.PlanetMapScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientPackets {

    private ClientPackets() {}

    public static void openDestination(int rocketId, int rocketTier) {
        PlanetMapScreen.openForRocket(rocketId, rocketTier);
    }
}
