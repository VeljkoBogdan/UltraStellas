package com.illuminatijoe.ultrastellas.client.ui;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.factory.ClientGUI;
import brachy.modularui.screen.CustomModularScreen;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.ListWidget;
import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.PlanetRegistry;
import com.illuminatijoe.ultrastellas.api.StarSystem;
import com.illuminatijoe.ultrastellas.api.SystemTree;
import com.illuminatijoe.ultrastellas.api.planets.Planet;
import com.illuminatijoe.ultrastellas.api.planets.PlanetBiome;
import com.illuminatijoe.ultrastellas.network.ModNetwork;
import com.illuminatijoe.ultrastellas.network.RocketChoicePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class PlanetMapScreen extends CustomModularScreen {
    private static final int LIST_WIDTH = 104;
    private static final int DESCRIPTION_WIDTH = 124;
    private static final int PAD = 4;
    private static final int TOP = 18;

    private int rocketId = -1;
    private int rocketTier;
    private boolean choiceMade;

    public static final class Selection {
        public StarSystem system;
        public Planet body;
    }
    private Selection selection;

    public PlanetMapScreen() {
        super(UltraStellas.MOD_ID);
    }

    public static void open() {
        ClientGUI.open(new PlanetMapScreen());
    }

    public static void openForRocket(int rocketId, int rocketTier) {
        PlanetMapScreen screen = new PlanetMapScreen();
        screen.rocketId = rocketId;
        screen.rocketTier = rocketTier;
        ClientGUI.open(screen);
    }

    @Override
    public @NotNull ModularPanel<?> buildUI(ModularGuiContext context) {
        selection = new Selection();
        selection.system = StarSystem.all().stream().findFirst().orElse(null);

        ModularPanel<?> panel = ModularPanel.defaultPanel("star_map");
        panel.widthRel(0.9F).heightRel(0.9F);

        panel.child(Text.str("Star Map").asWidget().left(PAD + 2).top(6));
        panel.child(buildList());
        panel.child(buildMap());
        panel.child(buildDescription());
        return panel;
    }

    private IWidget buildList() {
        ListWidget<IWidget, ?> list = new ListWidget<>();
        list.left(PAD).top(TOP).bottom(PAD).width(LIST_WIDTH);

        for (StarSystem system : StarSystem.all()) {
            list.child(entry(systemName(system), 0, () -> {
                selection.system = system;
                selection.body = null;
            }));
            for (Planet planet : SystemTree.planets(system)) {
                list.child(entry(bodyName(planet), 1, () -> selectBody(planet)));
                for (Planet moon : SystemTree.moons(planet)) {
                    list.child(entry(bodyName(moon), 2, () -> selectBody(moon)));
                }
            }
        }
        return list;
    }

    private ButtonWidget<?> entry(String label, int depth, Runnable onClick) {
        return entry(() -> label, depth, onClick);
    }

    private ButtonWidget<?> entry(Supplier<String> label, int depth, Runnable onClick) {
        return new ButtonWidget<>()
                .widthRel(1F)
                .coverChildrenHeight(14)
                .child(Text.dynamic(() -> Text.str(label.get())).asWidget()
                        .color(0xFFFFFFFF)
                        .shadow(true)
                        .left(4 + depth * 8)
                        .right(4)
                        .marginTop(3)
                        .marginBottom(3))
                .onMousePressed((context, button) -> {
                    onClick.run();
                    return true;
                });
    }

    private void selectBody(Planet planet) {
        selection.system = StarSystem.get(planet.orbit().system()).orElse(selection.system);
        selection.body = planet;
    }

    private IWidget buildMap() {
        SystemMapWidget map = new SystemMapWidget(selection);
        map.left(LIST_WIDTH + PAD * 2)
                .right(DESCRIPTION_WIDTH + PAD * 2)
                .top(TOP)
                .bottom(PAD);
        return map;
    }

    private IWidget buildDescription() {
        ListWidget<IWidget, ?> box = new ListWidget<>();
        box.right(PAD).top(TOP).bottom(PAD).width(DESCRIPTION_WIDTH);

        for (int i = 0; i < 5; i++) {
            int row = i;
            box.child(text(() -> statLine(row), 2));
        }
        box.child(text(this::biomesLine, 8));
        box.child(text(this::descriptionText, 2));

        if (rocketId >= 0) box.child(entry(this::travelLabel, 1, this::travel));

        return box;
    }

    private void travel() {
        Planet planet = selection.body;
        if (planet == null || planet.tier() > rocketTier || planet.tier() <= -1) return;
        choiceMade = true;
        ModNetwork.CHANNEL.sendToServer(new RocketChoicePacket(rocketId, planet.id()));
        Minecraft.getInstance().setScreen(null);
    }

    @Override
    public void onClose() {
        super.onClose();
        if (rocketId >= 0 && !choiceMade) {
            ModNetwork.CHANNEL.sendToServer(new RocketChoicePacket(rocketId, null));
        }
    }

    private IWidget text(Supplier<String> content, int gapAbove) {
        return Text.dynamic(() -> Text.str(content.get())).asWidget()
                .left(PAD)
                .right(PAD + 4)
                .marginTop(gapAbove);
    }

    private String travelLabel() {
        Planet planet = selection.body;
        if (planet == null) return "Select a planet";
        if (planet.tier() == -1) return "Planet has no surface";
        if (planet.tier() > rocketTier) return "Needs tier " + planet.tier();
        return "Travel to " + bodyName(planet);
    }

    private String statLine(int row) {
        Planet planet = selection.body;
        if (planet != null) {
            return switch (row) {
                case 0 -> bodyName(planet);
                case 1 -> String.format(Locale.ROOT, "Gravity: %.2f g", planet.physics().gravity());
                case 2 -> "Temperature: " + planet.physics().surfaceTempC() + " \u00B0C";
                case 3 -> "Atmosphere: " + (planet.physics().breathable() ? "Breathable" : "Unbreathable");
                case 4 -> orbitLine(planet);
                default -> "";
            };
        }

        StarSystem system = selection.system;
        if (system == null) {
            return row == 0 ? "No star systems" : "";
        }
        return switch (row) {
            case 0 -> systemName(system);
            case 1 -> "Planets: " + SystemTree.planets(system).size();
            case 2 -> "Click a body for details";
            default -> "";
        };
    }

    private String orbitLine(Planet planet) {
        Planet.Orbit orbit = planet.orbit();
        if (orbit.parent() != null) {
            return "Moon of " + PlanetRegistry.get(orbit.parent()).map(PlanetMapScreen::bodyName).orElse("?");
        }
        return "Orbits " + StarSystem.get(orbit.system()).map(PlanetMapScreen::systemName).orElse("?");
    }

    private String biomesLine() {
        Planet planet = selection.body;
        if (planet == null) return "";
        return "Biomes: " + planet.biomes().stream()
                .map(PlanetBiome::name)
                .map(PlanetMapScreen::prettify)
                .collect(Collectors.joining(", "));
    }

    private String descriptionText() {
        Planet planet = selection.body;
        if (planet == null) return "";
        return translateOr(planet.translationKey() + ".description", "");
    }

    static String bodyName(Planet planet) {
        return translateOr(planet.translationKey(), prettify(planet.id().getPath()));
    }

    static String systemName(StarSystem system) {
        return translateOr(system.translationKey(), prettify(system.id().getPath()));
    }

    private static String translateOr(String key, String fallback) {
        return I18n.exists(key) ? I18n.get(key) : fallback;
    }

    private static String prettify(String path) {
        StringBuilder out = new StringBuilder();
        for (String part : path.split("_")) {
            if (part.isEmpty()) continue;
            if (!out.isEmpty()) out.append(' ');
            out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return out.toString();
    }
}