package com.illuminatijoe.ultrastellas.data.rockets;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.rockets.RocketBuilder;
import com.illuminatijoe.ultrastellas.api.rockets.RocketType;

public final class Rockets {

    public static RocketType T1, T2;

    private Rockets() {}

    public static void init() {
        T1 = RocketBuilder.create(UltraStellas.REGISTRATE.get(), "tier_1_rocket")
                .displayName("Minecraft 1")
                .tooltip("Tier 1 Rocket")
                .tier(1)
                .width(2f)
                .height(8f)
                .modelScale(2f)
                .seatHeight(3)
                .maxSpeed(1f)
                .acceleration(0.01f)
                .countdownTicks(100)
                .register();

        T2 = RocketBuilder.create(UltraStellas.REGISTRATE.get(), "tier_2_rocket")
                .displayName("Positron M")
                .tooltip("Tier 2 Rocket")
                .tier(2)
                .width(2f)
                .height(12f)
                .modelScale(1.75f)
                .seatHeight(5)
                .maxSpeed(1.25f)
                .acceleration(0.025f)
                .countdownTicks(100)
                .register();
    }
}
