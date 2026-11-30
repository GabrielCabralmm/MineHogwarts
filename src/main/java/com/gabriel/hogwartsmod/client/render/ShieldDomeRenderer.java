package com.gabriel.hogwartsmod.client.render;

import com.gabriel.hogwartsmod.HogwartsMod;
import com.gabriel.hogwartsmod.entity.ShieldDomeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class ShieldDomeRenderer extends EntityRenderer<ShieldDomeEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(HogwartsMod.MOD_ID, "textures/entity/protego_maxima.png");
    private static final int RINGS = 12;
    private static final int SEGMENTS = 32;

    public ShieldDomeRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(ShieldDomeEntity dome, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = dome.tickCount + partialTick;
        float grow = Mth.clamp(age / 8f, 0f, 1f);
        float fade = Mth.clamp((dome.getLife() - partialTick) / 20f, 0f, 1f);
        float r = dome.getRadius() * (0.2f + 0.8f * (1 - (1 - grow) * (1 - grow)));
        float alpha = 0.55f * fade * (0.85f + 0.15f * Mth.sin(age * 0.15f));
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
        pose.pushPose();
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        float scroll = age * 0.004f;
        for (int i = 0; i < RINGS; i++) {
            float b0 = (float) (Math.PI / 2 * i / RINGS);
            float b1 = (float) (Math.PI / 2 * (i + 1) / RINGS);
            for (int j = 0; j < SEGMENTS; j++) {
                float a0 = (float) (Math.PI * 2 * j / SEGMENTS);
                float a1 = (float) (Math.PI * 2 * (j + 1) / SEGMENTS);
                float u0 = j / (float) SEGMENTS * 4f + scroll, u1 = (j + 1) / (float) SEGMENTS * 4f + scroll;
                float v0 = i / (float) RINGS, v1 = (i + 1) / (float) RINGS;
                vertex(vc, m, n, r, a0, b0, u0, v0, alpha);
                vertex(vc, m, n, r, a0, b1, u0, v1, alpha);
                vertex(vc, m, n, r, a1, b1, u1, v1, alpha);
                vertex(vc, m, n, r, a1, b0, u1, v0, alpha);
                vertex(vc, m, n, r, a1, b0, u1, v0, alpha);
                vertex(vc, m, n, r, a1, b1, u1, v1, alpha);
                vertex(vc, m, n, r, a0, b1, u0, v1, alpha);
                vertex(vc, m, n, r, a0, b0, u0, v0, alpha);
            }
        }
        pose.popPose();
        super.render(dome, yaw, partialTick, pose, buffers, light);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, Matrix3f n, float r, float a, float b, float u, float v, float alpha) {
        float x = Mth.cos(a) * Mth.cos(b), y = Mth.sin(b), z = Mth.sin(a) * Mth.cos(b);
        vc.vertex(m, x * r, y * r, z * r).color(0.62f, 0.82f, 1f, alpha).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT).normal(n, x, y, z).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(ShieldDomeEntity dome) {
        return TEXTURE;
    }
}
