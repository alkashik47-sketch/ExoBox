package com.example.examplemod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class ExoBoxRenderer extends EntityRenderer<ExoBoxEntity> {

    private final ExoBoxModel<ExoBoxEntity> model;

    public ExoBoxRenderer(EntityRendererProvider.Context context) {
        super(context);

        this.model = new ExoBoxModel<>(
                context.bakeLayer(ExoBoxModel.LAYER_LOCATION)
        );
    }
    @Override
    public void render(
            ExoBoxEntity entity,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        poseStack.pushPose();

        poseStack.mulPose(
                Axis.YP.rotationDegrees(180.0F - entityYaw)
        );
        poseStack.scale(-1.0F, -1.0F, 1.0F);

        poseStack.mulPose(
                Axis.YP.rotationDegrees(180.0F)
        );
        poseStack.translate(0.0D, -1.0D, 0.0D);

        model.setupAnim(
                entity,
                0.0F,
                0.0F,
                entity.tickCount + partialTicks,
                0.0F,
                0.0F
        );

        float frame = entity.assemblyFrame(partialTicks);
        if (frame < ExoBoxEntity.ASSEMBLY_TICKS) {
            NanoFrame.draw(poseStack, buffer, packedLight, frame);
        }

        VertexConsumer vertexConsumer = buffer.getBuffer(
                RenderType.entityCutout(getTextureLocation(entity))
        );

        if (frame < ExoBoxEntity.ASSEMBLY_TICKS) {
            model.renderAssembly(poseStack, vertexConsumer, packedLight,
                    OverlayTexture.NO_OVERLAY, frame);
        } else {
            model.renderToBuffer(
                    poseStack,
                    vertexConsumer,
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    1.0F, 1.0F, 1.0F, 1.0F
            );
        }

        poseStack.popPose();

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(ExoBoxEntity entity) {
        return new ResourceLocation(
                ExampleMod.MODID,
                "textures/entity/exo_box.png"
        );
    }
}