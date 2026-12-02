package com.illuminatijoe.ultrastellas.client.ui;

import brachy.modularui.api.widget.Interactable;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.theme.WidgetThemeEntry;
import brachy.modularui.widget.Widget;
import com.illuminatijoe.ultrastellas.api.StarSystem;
import com.illuminatijoe.ultrastellas.api.SystemTree;
import com.illuminatijoe.ultrastellas.api.planets.Planet;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public class SystemMapWidget extends Widget<SystemMapWidget> implements Interactable {
    private static final int BACKGROUND = 0xFF05070D;
    private static final int RING_COLOR = 0x55FFFFFF;
    private static final int SELECTION_COLOR = 0xFFFFFF55;

    private record Ring(float cx, float cy, float r) {}
    private record Placed(Planet planet, float x, float y, float r) {}
    private record Frame(List<Ring> rings, List<Placed> bodies, float cx, float cy, float starRadius) {
        static final Frame EMPTY = new Frame(List.of(), List.of(), 0, 0, 0);
    }
    private final PlanetMapScreen.Selection selection;
    private Frame lastFrame = Frame.EMPTY;
    private StarSystem cachedSystem;
    private List<Planet> cachedPlanets = List.of();
    private Map<ResourceLocation, List<Planet>> cachedMoons = Map.of();

    public SystemMapWidget(PlanetMapScreen.Selection selection) {
        this.selection = selection;
    }

    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        int w = getArea().width;
        int h = getArea().height;

        MapPainter painter = new MapPainter(context.getGraphics());
        painter.rect(0, 0, w, h, BACKGROUND);
        drawStarfield(painter, w, h);

        StarSystem system = selection.system;
        if (system == null) {
            lastFrame = Frame.EMPTY;
            return;
        }

        Frame frame = layout(system, w, h);
        lastFrame = frame;

        for (Ring ring : frame.rings()) {
            painter.ring(ring.cx(), ring.cy(), ring.r(), RING_COLOR);
        }

        painter.disc(frame.cx(), frame.cy(), system.radius() * 1.7F, withAlpha(system.argb(), 0x33));
        painter.disc(frame.cx(), frame.cy(), system.radius(), system.argb());

        for (Placed body : frame.bodies()) {
            Planet.Orbit orbit = body.planet().orbit();
            painter.disc(body.x(), body.y(), orbit.radius(), orbit.argb());
            if (selection.body != null && Objects.equals(selection.body.id(), body.planet().id())) {
                painter.ring(body.x(), body.y(), orbit.radius() + 3F, SELECTION_COLOR);
            }
        }

        painter.flush();
    }

    private static void drawStarfield(MapPainter painter, int w, int h) {
        Random random = new Random(42);
        for (int i = 0; i < 60; i++) {
            int x = random.nextInt(Math.max(1, w));
            int y = random.nextInt(Math.max(1, h));
            int alpha = 0x30 + random.nextInt(0x40);
            painter.dot(x, y, (alpha << 24) | 0xFFFFFF);
        }
    }

    private static int withAlpha(int argb, int alpha) {
        return (argb & 0x00FFFFFF) | (alpha << 24);
    }

    private Frame layout(StarSystem system, int w, int h) {
        if (cachedSystem != system) {
            rebuildCache(system);
        }

        float cx = w / 2F;
        float cy = h / 2F;
        float half = Math.min(w, h) / 2F - 3F;

        boolean anyMoons = cachedMoons.values().stream().anyMatch(list -> !list.isEmpty());
        float inner = system.radius() + 12F;
        float outer = Math.max(inner + 4F, half - (anyMoons ? 26F : 2F));

        float minDistance = Float.MAX_VALUE;
        float maxDistance = -Float.MAX_VALUE;
        for (Planet planet : cachedPlanets) {
            minDistance = Math.min(minDistance, planet.orbit().distance());
            maxDistance = Math.max(maxDistance, planet.orbit().distance());
        }

        double seconds = Util.getMillis() / 1000.0;
        List<Ring> rings = new ArrayList<>();
        List<Placed> bodies = new ArrayList<>();

        for (Planet planet : cachedPlanets) {
            Planet.Orbit orbit = planet.orbit();
            float orbitRadius = maxDistance > minDistance
                    ? inner + (orbit.distance() - minDistance) / (maxDistance - minDistance) * (outer - inner)
                    : (inner + outer) / 2F;

            rings.add(new Ring(cx, cy, orbitRadius));
            float[] position = positionOnOrbit(cx, cy, orbitRadius, orbit, seconds);
            bodies.add(new Placed(planet, position[0], position[1], orbit.radius()));

            List<Planet> moons = cachedMoons.getOrDefault(planet.id(), List.of());
            for (int i = 0; i < moons.size(); i++) {
                Planet moon = moons.get(i);
                float moonRadius = orbit.radius() + 5F + i * 5F;
                rings.add(new Ring(position[0], position[1], moonRadius));
                float[] moonPosition = positionOnOrbit(position[0], position[1], moonRadius, moon.orbit(), seconds);
                bodies.add(new Placed(moon, moonPosition[0], moonPosition[1], moon.orbit().radius()));
            }
        }

        return new Frame(rings, bodies, cx, cy, system.radius());
    }

    private static float[] positionOnOrbit(float cx, float cy, float radius, Planet.Orbit orbit, double seconds) {
        double turns = orbit.periodSeconds() > 0 ? seconds / orbit.periodSeconds() : 0.0;
        double angle = Math.toRadians(orbit.startDeg()) + turns * Math.PI * 2.0;
        return new float[] {
                cx + (float) (Math.cos(angle) * radius),
                cy + (float) (Math.sin(angle) * radius)
        };
    }

    private void rebuildCache(StarSystem system) {
        cachedSystem = system;
        cachedPlanets = SystemTree.planets(system);
        Map<ResourceLocation, List<Planet>> moons = new HashMap<>();
        for (Planet planet : cachedPlanets) {
            moons.put(planet.id(), SystemTree.moons(planet));
        }
        cachedMoons = moons;
    }

    @Override
    public @NotNull Interactable.Result onMousePressed(int mouseButton) {
        if (mouseButton != 0 || selection.system == null) {
            return Interactable.Result.IGNORE;
        }

        float mouseX = getContext().getMouseX();
        float mouseY = getContext().getMouseY();

        Placed best = null;
        float bestDistance = Float.MAX_VALUE;
        for (Placed body : lastFrame.bodies()) {
            float distance = distance(mouseX, mouseY, body.x(), body.y());
            if (distance <= Math.max(body.r() + 3F, 5F) && distance < bestDistance) {
                best = body;
                bestDistance = distance;
            }
        }

        if (best != null) {
            selection.body = best.planet();
            return Interactable.Result.SUCCESS;
        }

        if (distance(mouseX, mouseY, lastFrame.cx(), lastFrame.cy()) <= lastFrame.starRadius() + 3F) {
            selection.body = null;
            return Interactable.Result.SUCCESS;
        }
        return Interactable.Result.IGNORE;
    }

    private static float distance(float x0, float y0, float x1, float y1) {
        float dx = x0 - x1;
        float dy = y0 - y1;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
}