package com.illuminatijoe.ultrastellas.client;

import com.illuminatijoe.ultrastellas.api.rockets.RocketEntity;
import com.illuminatijoe.ultrastellas.api.rockets.RocketType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("deprecation")
public class RocketRenderer extends EntityRenderer<RocketEntity> {

    public RocketRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.5f;
    }

    @Override
    public void render(RocketEntity rocket, float yaw, float tick, PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight) {
        RocketType type = rocket.getRocketType();
        BakedModel model = Minecraft.getInstance().getModelManager().getModel(type.model());

        poseStack.pushPose();

        if (rocket.getState() == RocketEntity.State.COUNTDOWN) {
            float t = rocket.tickCount + tick;
            poseStack.translate(Math.sin(t * 2.7) * 0.03, 0.0, Math.cos(t * 3.3) * 0.03);
        }

        poseStack.mulPose(Axis.YP.rotationDegrees(-yaw));
        float scale = type.modelScale();
        poseStack.scale(scale, scale, scale);
        // poseStack.translate(-0.5, 0.0, -0.5);

        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
        Minecraft.getInstance().getItemRenderer().renderModelLists(model, ItemStack.EMPTY, packedLight,
                OverlayTexture.NO_OVERLAY, poseStack, consumer);

        poseStack.popPose();
        super.render(rocket, yaw, tick, poseStack, buffer, packedLight);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull RocketEntity rocket) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
