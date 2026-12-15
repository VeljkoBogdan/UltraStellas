package com.illuminatijoe.ultrastellas.data.rockets;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.rockets.RocketBuilder;
import com.illuminatijoe.ultrastellas.api.rockets.RocketType;

public final class Rockets {

    public static RocketType T1;
    public static RocketType T2;
//    public static RocketType T3;
//    public static RocketType T4;
//    public static RocketType T5;
//    public static RocketType T6;

    private Rockets() {}

    public static void init() {
        T1 = RocketBuilder.create(UltraStellas.REGISTRATE.get(), "tier_1_rocket")
                .displayName("Minecraft 1")
                .tooltip("Tier 1 Rocket")
                .tier(1)
                .fuelCapacity(4000)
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
                .fuelCapacity(8000)
                .width(2f)
                .height(12f)
                .modelScale(1.75f)
                .seatHeight(5)
                .maxSpeed(1.25f)
                .acceleration(0.025f)
                .countdownTicks(100)
                .register();

//        T3 = RocketBuilder.create(UltraStellas.REGISTRATE.get(), "tier_3_rocket")
//                .displayName("Globe 5")
//                .tooltip("Tier 3 Rocket")
//                .tier(3)
//                .width(2f)
//                .height(15f)
//                .modelScale(1.5f)
//                .seatHeight(7)
//                .maxSpeed(1.5f)
//                .acceleration(0.03f)
//                .countdownTicks(100)
//                .register();
//
//        T4 = RocketBuilder.create(UltraStellas.REGISTRATE.get(), "tier_4_rocket")
//                .displayName("Distant Walk 5")
//                .tooltip("Tier 4 Rocket")
//                .tier(4)
//                .width(2f)
//                .height(18f)
//                .modelScale(1.5f)
//                .seatHeight(8)
//                .maxSpeed(1.75f)
//                .acceleration(0.04f)
//                .countdownTicks(100)
//                .register();
//
//        T5 = RocketBuilder.create(UltraStellas.REGISTRATE.get(), "tier_5_rocket")
//                .displayName("Space Launch System")
//                .tooltip("Tier 5 Rocket")
//                .tier(5)
//                .width(2f)
//                .height(22f)
//                .modelScale(1.5f)
//                .seatHeight(12)
//                .maxSpeed(2.25f)
//                .acceleration(0.05f)
//                .countdownTicks(100)
//                .register();
//
//        T6 = RocketBuilder.create(UltraStellas.REGISTRATE.get(), "tier_6_rocket")
//                .displayName("Jupiter V")
//                .tooltip("Tier 6 Rocket")
//                .tier(6)
//                .width(3f)
//                .height(26f)
//                .modelScale(1.5f)
//                .seatHeight(16)
//                .maxSpeed(3f)
//                .acceleration(0.07f)
//                .countdownTicks(100)
//                .register();
    }
}
