package com.github.ilja615.iljatech.clientutil;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.FastColor;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

public class Draw {

    public static void drawQuad(VertexConsumer vertexConsumer, PoseStack.Pose entry, float x1, float y1, float z1, float x2, float y2, float z2, float minU, float minV, float maxU, float maxV, int light, int overlay, float shade, int nx, int ny, int nz) {
        drawQuad(vertexConsumer, entry, x1, y1, z1, x1, y2, z1, x2, y2, z2, x2, y1, z2, minU, minV, maxU, maxV, light, overlay, shade, nx, ny, nz);
    }

    public static void drawQuad(VertexConsumer vertexConsumer, PoseStack.Pose entry,
                                 float x1, float y1, float z1,
                                 float x2, float y2, float z2,
                                 float x3, float y3, float z3,
                                 float x4, float y4, float z4,
                                 float minU, float minV, float maxU, float maxV, int light, int overlay, float shade,
                                 float nx, float ny, float nz) {

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            ByteBuffer byteBuffer = memoryStack.malloc(DefaultVertexFormat.BLOCK.getVertexSize());
            IntBuffer intBuffer = byteBuffer.asIntBuffer();

            float r = byteBuffer.get(12) & 255;
            float s = byteBuffer.get(13) & 255;
            float t = byteBuffer.get(14) & 255;
            float u = r * shade;
            float v = s * shade;
            float w = t * shade;

            int x = FastColor.ARGB32.color(255, (int) u, (int) v, (int) w);

            vertexConsumer.addVertex(entry, x1, y1, z1)
                    .setColor(x)
                    .setUv(minU, minV)
                    .setLight(light)
                    .setOverlay(overlay)
                    .setNormal(nx, ny, nz);

            vertexConsumer.addVertex(entry, x2, y2, z2)
                    .setColor(x)
                    .setUv(minU, maxV)
                    .setLight(light)
                    .setOverlay(overlay)
                    .setNormal(nx, ny, nz);

            vertexConsumer.addVertex(entry, x3, y3, z3)
                    .setColor(x)
                    .setUv(maxU, maxV)
                    .setLight(light)
                    .setOverlay(overlay)
                    .setNormal(nx, ny, nz);

            vertexConsumer.addVertex(entry, x4, y4, z4)
                    .setColor(x)
                    .setUv(maxU, minV)
                    .setLight(light)
                    .setOverlay(overlay)
                    .setNormal(nx, ny, nz);
        }
    }

    public static void drawColoredQuad(VertexConsumer vertexConsumer, PoseStack.Pose entry, float x1, float y1, float z1, float x2, float y2, float z2, float minU, float minV, float maxU, float maxV, int light, int overlay, int color, int nx, int ny, int nz) {
        drawColoredQuad(vertexConsumer, entry, x1, y1, z1, x1, y2, z1, x2, y2, z2, x2, y1, z2, minU, minV, maxU, maxV, light, overlay, color, nx, ny, nz);
    }

    public static void drawColoredQuad(VertexConsumer vertexConsumer, PoseStack.Pose entry,
                                float x1, float y1, float z1,
                                float x2, float y2, float z2,
                                float x3, float y3, float z3,
                                float x4, float y4, float z4,
                                float minU, float minV, float maxU, float maxV, int light, int overlay, int color,
                                float nx, float ny, float nz) {

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {

            vertexConsumer.addVertex(entry, x1, y1, z1)
                    .setColor(color)
                    .setUv(minU, minV)
                    .setLight(light)
                    .setOverlay(overlay)
                    .setNormal(nx, ny, nz);

            vertexConsumer.addVertex(entry, x2, y2, z2)
                    .setColor(color)
                    .setUv(minU, maxV)
                    .setLight(light)
                    .setOverlay(overlay)
                    .setNormal(nx, ny, nz);

            vertexConsumer.addVertex(entry, x3, y3, z3)
                    .setColor(color)
                    .setUv(maxU, maxV)
                    .setLight(light)
                    .setOverlay(overlay)
                    .setNormal(nx, ny, nz);

            vertexConsumer.addVertex(entry, x4, y4, z4)
                    .setColor(color)
                    .setUv(maxU, minV)
                    .setLight(light)
                    .setOverlay(overlay)
                    .setNormal(nx, ny, nz);
        }
    }
}
