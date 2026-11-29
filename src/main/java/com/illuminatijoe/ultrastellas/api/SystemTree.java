package com.illuminatijoe.ultrastellas.api;

import com.illuminatijoe.ultrastellas.api.planets.Planet;

import java.util.Comparator;
import java.util.List;

public final class SystemTree {

    private SystemTree() {}

    public static List<Planet> planets(StarSystem system) {
        return PlanetRegistry.all().stream()
                .filter(p -> p.orbit().system().equals(system.id()) && p.orbit().parent() == null)
                .sorted(Comparator.comparingDouble(p -> p.orbit().distance()))
                .toList();
    }

    public static List<Planet> moons(Planet planet) {
        return PlanetRegistry.all().stream()
                .filter(p -> planet.id().equals(p.orbit().parent()))
                .sorted(Comparator.comparingDouble(p -> p.orbit().distance()))
                .toList();
    }

    public static void validate() {
        for (Planet p : PlanetRegistry.all()) {
            Planet.Orbit o = p.orbit();

            if (StarSystem.get(o.system()).isEmpty()) {
                throw new IllegalStateException(p.id() + " refers to unknown star system " + o.system());
            }
            if (o.parent() != null) {
                Planet parent = PlanetRegistry.get(o.parent()).orElseThrow(() ->
                        new IllegalStateException(p.id() + " is a moon of unknown planet " + o.parent()));
                if (!parent.orbit().system().equals(o.system())) {
                    throw new IllegalStateException(p.id() + " is in a different system than its parent " + parent.id());
                }
                if (parent.orbit().parent() != null) {
                    throw new IllegalStateException(p.id() + ": moons of moons are not supported");
                }
            }
        }
    }
}