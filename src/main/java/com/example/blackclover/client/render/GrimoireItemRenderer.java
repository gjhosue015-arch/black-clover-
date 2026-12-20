package com.example.blackclover.client.render;

import com.example.blackclover.grimoire.GrimoireTier;
import com.example.blackclover.item.GrimoireItem;
import com.example.blackclover.client.state.GrimoireClientState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.EntityRenderersEvent;
import org.joml.Matrix4f;

/**
 * Geometry-first bootstrap renderer. Replace the procedural material with authored UV atlas/normal/emissive maps
 * once the art pass is ready. It intentionally draws page block, cover boards, spine, bands and clover relief.
 */
public final class GrimoireItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final GrimoireItemRenderer INSTANCE =
        new GrimoireItemRenderer(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                                 Minecraft.getInstance().getEntityModels());
    private GrimoireItemRenderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet models) {
        super(dispatcher, models);
    }

    @Override public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        if (!(stack.getItem() instanceof GrimoireItem item)) return;
        pose.pushPose();
        pose.scale(0.72f, 0.72f, 0.72f);
        drawBook(pose, buffers, light, item.tier(), overlay, 0.0f);
        pose.popPose();
    }

    public static void renderFloating(PoseStack pose, MultiBufferSource buffers, int light,
            ItemStack stack, LivingEntity entity, float partialTick) {
        if (!(stack.getItem() instanceof GrimoireItem item)) return;
        float time = entity.tickCount + partialTick;
        float bob = (float)Math.sin(time * 0.10f) * 0.055f;
        float yaw = (float)Math.sin(time * 0.035f) * 0.12f;
        pose.pushPose();
        // Player render event pose is rooted at the feet. Position book beside upper torso.
        pose.translate(0.42f, 1.22f + bob, 0.08f);
        pose.mulPose(com.mojang.math.Axis.YP.rotation(yaw));
        pose.mulPose(com.mojang.math.Axis.ZP.rotation((float)Math.sin(time * 0.07f) * 0.10f - 0.18f));
        pose.scale(0.43f, 0.43f, 0.43f);
        float sweep = GrimoireClientState.pageProgress(entity, partialTick);
        drawBook(pose, buffers, light, item.tier(), OverlayTexture.NO_OVERLAY, sweep);
        pose.popPose();
        AuraParticles.emit(entity, item.tier(), partialTick);
    }

    private static void drawBook(PoseStack pose, MultiBufferSource buffers, int light,
                                 GrimoireTier tier, int overlay, float sweep) {
        VertexConsumer vc = buffers.getBuffer(RenderType.entitySolid(
            new ResourceLocation("blackclover", "textures/entity/grimoire_atlas.png")));
        // Main page block: thick 3D volume, not a flat sprite.
        cuboid(pose, vc, -0.47f, -0.34f, -0.075f, 0.47f, 0.34f, 0.075f, 0xE9DFC5, light, overlay);
        // Front/back cover boards and spine.
        cuboid(pose, vc, -0.50f, -0.37f, -0.105f, 0.00f, 0.37f, -0.075f, tier.primary, light, overlay);
        cuboid(pose, vc, 0.00f, -0.37f, -0.105f, 0.50f, 0.37f, -0.075f, tier.primary, light, overlay);
        cuboid(pose, vc, -0.035f, -0.37f, -0.13f, 0.035f, 0.37f, 0.105f, tier.secondary, light, overlay);
        // Raised ornamental frame + central clover medallion.
        cuboid(pose, vc, -0.43f, -0.30f, -0.145f, 0.43f, -0.275f, -0.105f, tier.secondary, light, overlay);
        cuboid(pose, vc, -0.43f, 0.275f, -0.145f, 0.43f, 0.30f, -0.105f, tier.secondary, light, overlay);
        cuboid(pose, vc, -0.43f, -0.275f, -0.145f, -0.405f, 0.275f, -0.105f, tier.secondary, light, overlay);
        cuboid(pose, vc, 0.405f, -0.275f, -0.145f, 0.43f, 0.275f, -0.105f, tier.secondary, light, overlay);
        // Page fan sweep: layered thin sheets rotate during slot re-entry.
        for (int i = 0; i < 5; i++) {
            float angle = (i - 2) * 0.035f + sweep * (i % 2 == 0 ? 0.20f : -0.20f);
            pose.pushPose();
            pose.translate(0.0f, 0.0f, 0.012f + i * 0.002f);
            pose.mulPose(com.mojang.math.Axis.YP.rotation(angle));
            cuboid(pose, vc, -0.44f, -0.31f, 0.0f, 0.44f, 0.31f, 0.004f,
                   0xF5EBD1, light, overlay);
            pose.popPose();
        }
        // Four/five-leaf identity glyph: stylized clover lobes in relief, leaf count is visually encoded.
        int leaves = tier.ordinal() + 1;
        for (int i = 0; i < leaves; i++) {
            float a = (float)(Math.PI * 2 * i / leaves);
            pose.pushPose();
            pose.translate((float)Math.cos(a) * 0.105f, (float)Math.sin(a) * 0.105f, -0.158f);
            pose.mulPose(com.mojang.math.Axis.ZP.rotation(a));
            cuboid(pose, vc, -0.055f, -0.045f, 0, 0.055f, 0.045f, 0.018f,
                   tier.secondary, light, overlay);
            pose.popPose();
        }
        cuboid(pose, vc, -0.018f, -0.018f, -0.165f, 0.018f, 0.018f, 0.02f,
               tier.secondary, light, overlay);
    }

    private static void cuboid(PoseStack pose, VertexConsumer vc, float x0,float y0,float z0,
            float x1,float y1,float z1,int rgb,int light,int overlay) {
        float r=((rgb>>16)&255)/255f, g=((rgb>>8)&255)/255f, b=(rgb&255)/255f;
        Matrix4f m=pose.last().pose();
        face(vc,m,x0,y0,z0,x1,y0,z0,x1,y1,z0,x0,y1,z0,r,g,b,0,0,-1,light,overlay);
        face(vc,m,x1,y0,z1,x0,y0,z1,x0,y1,z1,x1,y1,z1,r,g,b,0,0,1,light,overlay);
        face(vc,m,x0,y0,z1,x0,y0,z0,x0,y1,z0,x0,y1,z1,r,g,b,-1,0,0,light,overlay);
        face(vc,m,x1,y0,z0,x1,y0,z1,x1,y1,z1,x1,y1,z0,r,g,b,1,0,0,light,overlay);
        face(vc,m,x0,y1,z0,x1,y1,z0,x1,y1,z1,x0,y1,z1,r,g,b,0,1,0,light,overlay);
        face(vc,m,x0,y0,z1,x1,y0,z1,x1,y0,z0,x0,y0,z0,r,g,b,0,-1,0,light,overlay);
    }
    private static void face(VertexConsumer v, Matrix4f m, float ax,float ay,float az,float bx,float by,float bz,
            float cx,float cy,float cz,float dx,float dy,float dz,float r,float g,float b,
            float nx,float ny,float nz,int light,int overlay) {
        vertex(v,m,ax,ay,az,r,g,b,nx,ny,nz,light,overlay);
        vertex(v,m,bx,by,bz,r,g,b,nx,ny,nz,light,overlay);
        vertex(v,m,cx,cy,cz,r,g,b,nx,ny,nz,light,overlay);
        vertex(v,m,dx,dy,dz,r,g,b,nx,ny,nz,light,overlay);
    }
    private static void vertex(VertexConsumer v, Matrix4f m,float x,float y,float z,float r,float g,float b,
            float nx,float ny,float nz,int light,int overlay) {
        v.vertex(m,x,y,z).color(r,g,b,1).uv(0,0).overlayCoords(overlay).uv2(light).normal(nx,ny,nz).endVertex();
    }
}
