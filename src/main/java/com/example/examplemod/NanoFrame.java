package com.example.examplemod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Temporary self-assembling framework, built from model-space cuboids.
 * All dimensions are in the same 1/16-block units as ExoBoxModel.
 * No new model-layer registration is required.
 */
final class NanoFrame {
    private static final RenderType TYPE = RenderType.entityCutout(
            new ResourceLocation(ExampleMod.MODID, "textures/entity/nano.png"));

    // Bake a standard unit cuboid through the Minecraft 1.20.1 builder API.
    private static final ModelPart UNIT = createUnit();

    private static ModelPart createUnit() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("unit",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-0.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F,
                                new CubeDeformation(0.0F)),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16).bakeRoot().getChild("unit");
    }

    private NanoFrame() {}

    static float ease(float value) {
        float t = Mth.clamp(value, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private static float progress(float t, float start, float end) {
        return ease((t - start) / (end - start));
    }

    static void draw(PoseStack pose, MultiBufferSource buffers, int packedLight, float t) {
        if (t <= 0.0F || t >= 15.0F) {
            return;
        }
        VertexConsumer consumer = buffers.getBuffer(TYPE);

        // A small luminous nucleus seeds the structure under the seat.
        float core = progress(t, 0.0F, 1.8F) * (1.0F - progress(t, 5.5F, 8.0F));
        float pulse = 0.9F + 0.1F * Mth.sin(t * 2.0F);
        box(pose, consumer, 0.0F, 19.0F, 0.0F,
                2.3F * core * pulse, 2.3F * core * pulse, 2.3F * core * pulse,
                0.38F, 0.92F, 1.0F, LightTexture.FULL_BRIGHT);
        box(pose, consumer, 0.0F, 19.0F, 0.0F,
                2.8F * core, 0.36F * core, 2.8F * core,
                0.55F, 0.72F, 0.82F, packedLight);

        // The material spreads outwards along the base, then up the back.
        float fadeBase = 1.0F - progress(t, 7.5F, 10.5F);
        float fadeArms = 1.0F - progress(t, 10.5F, 13.5F);
        float fadeBack = 1.0F - progress(t, 12.0F, 15.0F);
        beam(pose, consumer, packedLight, t, 0.8F, 2.6F, fadeBase,
                0, 19, 0, 0, 15, 0);

        for (int side : new int[]{-1, 1}) {
            float x = side * 4.6F;
            float ax = side * 6.5F;
            beam(pose, consumer, packedLight, t, 2.0F, 4.5F, fadeBase,
                    0, 15, 0, x, 15, 0);
            beam(pose, consumer, packedLight, t, 3.8F, 6.0F, fadeBase,
                    x, 15, 0, x, 15, -4.5F);
            beam(pose, consumer, packedLight, t, 3.8F, 6.0F, fadeBase,
                    x, 15, 0, x, 15, 5.4F);
            beam(pose, consumer, packedLight, t, 4.6F, 6.8F, fadeBase,
                    x, 15, 5.4F, 0, 15, 5.4F);

            // Armrest supports and upper rails.
            beam(pose, consumer, packedLight, t, 4.5F, 6.5F, fadeArms,
                    x, 15, 0, ax, 15, 0);
            beam(pose, consumer, packedLight, t, 6.2F, 8.5F, fadeArms,
                    ax, 15, 0, ax, 9.5F, 0);
            beam(pose, consumer, packedLight, t, 7.7F, 10.2F, fadeArms,
                    ax, 9.5F, 0, ax, 9.5F, 4.5F);
            beam(pose, consumer, packedLight, t, 7.7F, 10.2F, fadeArms,
                    ax, 9.5F, 0, ax, 9.5F, -3.1F);

            // Backrest spine: vertical rails, then the crosspiece at the top.
            beam(pose, consumer, packedLight, t, 5.5F, 11.5F, fadeBack,
                    x, 15, -4.5F, x, -6.0F, -4.5F);
            beam(pose, consumer, packedLight, t, 11.0F, 12.6F, fadeBack,
                    x, -6.0F, -4.5F, 0, -6.0F, -4.5F);
        }
    }

    private static void beam(PoseStack pose, VertexConsumer consumer, int light,
                             float time, float start, float end, float fade,
                             float x, float y, float z, float toX, float toY, float toZ) {
        if (time <= start || fade <= 0.0F) {
            return;
        }
        float k = progress(time, start, end);
        float thickness = 0.62F * fade;
        float dx = (toX - x) * k;
        float dy = (toY - y) * k;
        float dz = (toZ - z) * k;

        // Metallic rail with a luminous moving growth front.
        box(pose, consumer, x + dx / 2.0F, y + dy / 2.0F, z + dz / 2.0F,
                Math.abs(dx) + thickness, Math.abs(dy) + thickness, Math.abs(dz) + thickness,
                0.31F, 0.43F, 0.51F, light);
        if (k < 1.0F && k > 0.02F) {
            float tip = 1.05F * fade;
            box(pose, consumer, x + dx, y + dy, z + dz,
                    tip, tip, tip, 0.42F, 0.95F, 1.0F, LightTexture.FULL_BRIGHT);
            // Small advancing sparks on the growth front, in model space.
            for (int i = 1; i <= 2; i++) {
                float tail = Math.max(0.0F, k - i * 0.10F);
                float spark = (0.25F + 0.12F * (2 - i)) * fade;
                float wiggle = Mth.sin(time * 4.0F + i * 2.0F) * 0.42F;
                box(pose, consumer,
                        x + (toX - x) * tail + wiggle,
                        y + (toY - y) * tail,
                        z + (toZ - z) * tail + (i == 1 ? 0.42F : -0.42F),
                        spark, spark, spark, 0.20F, 0.73F, 1.0F, LightTexture.FULL_BRIGHT);
            }
        }
    }

    private static void box(PoseStack pose, VertexConsumer consumer,
                            float x, float y, float z, float a, float b, float c,
                            float red, float green, float blue, int light) {
        if (Math.min(a, Math.min(b, c)) < 0.001F) {
            return;
        }
        pose.pushPose();
        try {
            pose.translate(x / 16.0F, y / 16.0F, z / 16.0F);
            pose.scale(a, b, c);
            UNIT.render(pose, consumer, light, OverlayTexture.NO_OVERLAY, red, green, blue, 1.0F);
        } finally {
            pose.popPose();
        }
    }

    /**
     * Extend the actual textured geometry from the frame, along selected axes.
     * This keeps the original meshes and UVs. All transform changes are temporary.
     */
    static void materialize(ModelPart part, PoseStack pose, VertexConsumer consumer,
                            int light, int overlay, float t, float start, float duration,
                            float x, float y, float z,
                            boolean growX, boolean growY, boolean growZ) {
        float k = ease((t - start) / duration);
        if (k < 0.002F) {
            return;
        }
        if (k >= 1.0F) {
            part.render(pose, consumer, light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
            return;
        }
        pose.pushPose();
        try {
            pose.translate(x / 16.0F, y / 16.0F, z / 16.0F);
            float extension = Math.max(0.025F, k);
            pose.scale(growX ? extension : 1.0F,
                    growY ? extension : 1.0F, growZ ? extension : 1.0F);
            pose.translate(-x / 16.0F, -y / 16.0F, -z / 16.0F);
            // Temporary cool tint that vanishes as each shell section locks into place.
            float metal = 0.50F + 0.50F * k;
            part.render(pose, consumer, light, overlay,
                    metal, 0.82F + 0.18F * k, 1.0F, 1.0F);
        } finally {
            pose.popPose();
        }
    }
}
