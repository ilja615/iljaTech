package com.github.ilja615.iljatech.renderer;

import com.github.ilja615.iljatech.blocks.simpletank.SimpleTankBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import static com.github.ilja615.iljatech.clientutil.Draw.drawColoredQuad;

public class SimpleTankRenderer  implements BlockEntityRenderer<SimpleTankBlockEntity> {

    private final BlockEntityRendererProvider.Context context;

    public SimpleTankRenderer(BlockEntityRendererProvider.Context ctx) {
        context = ctx;
    }

    @Override
    public void render(SimpleTankBlockEntity entity, float tickDelta, PoseStack matrices, MultiBufferSource multiBufferSource, int light, int overlay) {
        Level world = entity.getLevel();
        if (world == null) {
            return;
        }

        BlockPos blockPos = entity.getBlockPos();
        boolean bl2 = Minecraft.useAmbientOcclusion();

        SingleFluidStorage fluidTank = entity.getFluidStorage();
        if (fluidTank.isResourceBlank() || fluidTank.amount <= 0)
            return;

        FluidVariant fluidVariant = fluidTank.getResource();
        long amount = fluidTank.getAmount();
        long capacity = fluidTank.getCapacity();
        float height = Math.clamp((float) amount / capacity, 0, 1);

        int color = FluidVariantRendering.getColor(fluidVariant, entity.getLevel(), blockPos);
//        int a = (color >> 24) & 0xFF;
//        int r = (color >> 16) & 0xFF;
//        int g = (color >> 8) & 0xFF;
//        int b = color & 0xFF;
        TextureAtlasSprite sprite = FluidVariantRendering.getSprites(fluidVariant)[0];

        matrices.pushPose();
        RenderType layer = ItemBlockRenderTypes.getRenderLayer(fluidVariant.getFluid().defaultFluidState());
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(layer);
        PoseStack.Pose entry = matrices.last();

        float minU = sprite.getU(0.0f);
        float maxU = sprite.getU(1.0f);
        float minV = sprite.getV(0.0f);
        float midV = sprite.getV(height);
        float maxV = sprite.getV(1.0f);

//        int newLight = 15728880;

        // front face
//        newLight = LevelRenderer.getLightColor(world, entity.getBlockState(), entity.getBlockPos().south());
//        float f = world.getShade(Direction.SOUTH, true);
//        int shadedColor = (a << 24) | ((int) (r * f) << 16) | ((int) (g * f) << 8) | (int) (b * f);
        drawColoredQuad(vertexConsumer, entry, 0f, 0.0f, 0.001f, 1f, height, 0.001f, minU, minV, maxU, midV, light, overlay, color, 0, 0, 1);

        // back face
//        newLight = LevelRenderer.getLightColor(world, entity.getBlockState(), entity.getBlockPos().north());
//        f = world.getShade(Direction.NORTH, true);
//        shadedColor = (a << 24) | ((int) (r * f) << 16) | ((int) (g * f) << 8) | (int) (b * f);
        drawColoredQuad(vertexConsumer, entry, 1f, 0.0f, 0.999f, 0f, height, 0.999f,  minU, minV, maxU, midV, light, overlay, color, 0, 0, -1);

        // left face
//        newLight = LevelRenderer.getLightColor(world, entity.getBlockState(), entity.getBlockPos().west());
//        f = world.getShade(Direction.WEST, true);
//        shadedColor = (a << 24) | ((int) (r * f) << 16) | ((int) (g * f) << 8) | (int) (b * f);
        drawColoredQuad(vertexConsumer, entry, 0.001f, 0.0f, 1f, 0.001f, height, 0f,  minU, minV, maxU, midV, light, overlay, color, -1, 0, 0);

        // right face
//        newLight = LevelRenderer.getLightColor(world, entity.getBlockState(), entity.getBlockPos().east());
//        f = world.getShade(Direction.EAST, true);
//        shadedColor = (a << 24) | ((int) (r * f) << 16) | ((int) (g * f) << 8) | (int) (b * f);
        drawColoredQuad(vertexConsumer, entry, 0.999f, 0.0f, 0f, 0.999f, height, 1f,  minU, minV, maxU, midV, light, overlay, color, 1, 0, 0);

        // top face
//        newLight = LevelRenderer.getLightColor(world, entity.getBlockState(), entity.getBlockPos().above());
//        f = world.getShade(Direction.UP, true);
//        shadedColor = (a << 24) | ((int) (r * f) << 16) | ((int) (g * f) << 8) | (int) (b * f);
        drawColoredQuad(vertexConsumer, entry, 0f, height, 0f, 0f, height, 1f, 1f, height, 1f, 1f, height, 0f,  minU, minV, maxU, maxV, light, overlay, color, 0, 1, 0);

        matrices.popPose();
    }
}