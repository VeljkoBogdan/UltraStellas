package com.illuminatijoe.ultrastellas.client;

import com.illuminatijoe.ultrastellas.UltraStellas;
import com.illuminatijoe.ultrastellas.api.PlanetRegistry;
import com.illuminatijoe.ultrastellas.api.planets.Planet;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.Optional;

public final class PlanetSkyClient {
    private PlanetSkyClient() {}

    public static final class PlanetSkyEffects extends DimensionSpecialEffects {
        public PlanetSkyEffects(Planet.SkySettings sky) {
            super(sky.cloudHeight(), true,
                    sky.vanillaSky() ? SkyType.NORMAL : SkyType.NONE, false, false);
        }

        @Override
        public Vec3 getBrightnessDependentFogColor(Vec3 pFogColor, float pBrightness) {
            return pFogColor.multiply(pBrightness * 0.94f + 0.06f,
                    pBrightness * 0.94f + 0.06f, pBrightness * 0.91f + 0.09f);
        }

        @Override
        public boolean isFoggyAt(int pX, int pY) {
            return false;
        }
    }

    @Mod.EventBusSubscriber(modid = UltraStellas.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModEvents {
        @SubscribeEvent
        public static void registerEffects(RegisterDimensionSpecialEffectsEvent event) {
            for (Planet planet : PlanetRegistry.all()) {
                if (planet.sky().isCustom()) {
                    event.register(planet.id(), new PlanetSkyEffects(planet.sky()));
                }
            }
        }
    }

    @Mod.EventBusSubscriber(modid = UltraStellas.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class ForgeEvents {
        @SubscribeEvent
        public static void onRenderLevel(RenderLevelStageEvent event) {
            if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;

            ClientLevel level = Minecraft.getInstance().level;
            if (level == null) return;

            Optional<Planet> planet = PlanetRegistry.byLevel(level.dimension());
            if (planet.isEmpty() || planet.get().sky().suns().isEmpty()) return;

            float timeOfDay = level.getTimeOfDay(event.getPartialTick());
            PoseStack poseStack = event.getPoseStack();

            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(
                    GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                    GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);

            for (var sun : planet.get().sky().suns()) {
                poseStack.pushPose();
                poseStack.mulPose(Axis.YP.rotationDegrees(-90.f));
                poseStack.mulPose(Axis.ZP.rotationDegrees(sun.tiltDeg()));
                poseStack.mulPose(Axis.XP.rotationDegrees(timeOfDay * 360.0f + sun.phaseDeg()));
                Matrix4f mat4 = poseStack.last().pose();

                float s = sun.size();
                float a = (sun.argb() >>> 24 & 0xFF) / 255.0F;
                float r = (sun.argb() >> 16 & 0xFF) / 255.0F;
                float g = (sun.argb() >> 8 & 0xFF) / 255.0F;
                float b = (sun.argb() & 0xFF) / 255.0F;

                RenderSystem.setShaderTexture(0, sun.texture());
                BufferBuilder buffer = Tesselator.getInstance().getBuilder();
                buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
                buffer.vertex(mat4, -s, 100.0F, -s).uv(0.0F, 0.0F).color(r, g, b, a).endVertex();
                buffer.vertex(mat4, s, 100.0F, -s).uv(1.0F, 0.0F).color(r, g, b, a).endVertex();
                buffer.vertex(mat4, s, 100.0F, s).uv(1.0F, 1.0F).color(r, g, b, a).endVertex();
                buffer.vertex(mat4, -s, 100.0F, s).uv(0.0F, 1.0F).color(r, g, b, a).endVertex();
                BufferUploader.drawWithShader(buffer.end());

                poseStack.popPose();
            }

            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }
}
