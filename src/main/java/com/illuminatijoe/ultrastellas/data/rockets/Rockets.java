package com.illuminatijoe.ultrastellas.data.rockets;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.rockets.RocketBuilder;
import com.illuminatijoe.ultrastellas.api.rockets.RocketType;

public final class Rockets {

    public static RocketType T3;

    private Rockets() {}

    public static void init() {
        T3 = RocketBuilder.create(UltraStellas.REGISTRATE.get(), "tier3_rocket")
                .displayName("Tier 3 Rocket")
                .tier(3)
                .width(3.6f)
                .height(8.0f)
                .seatHeight(2.5)
                .maxSpeed(1.5f)
                .acceleration(0.03f)
                .countdownTicks(200)
                .register();
    }
}
