package com.github.ilja615.iljatech.particles;

import com.github.ilja615.iljatech.init.ModParticles;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class FluidDropParticle extends Particle {

    private final TextureAtlasSprite fluidSprite;

    protected FluidDropParticle(ClientLevel level, double x, double y, double z, double velocityX, double velocityY, double velocityZ, Fluid fluid) {
        super(level, x, y, z, velocityX, velocityY, velocityZ);

        this.lifetime = 60;
        this.gravity = 0.8F;
        this.friction = 0.98F;
        this.alpha = 1.0F;

        FluidRenderHandler handler = FluidRenderHandlerRegistry.INSTANCE.get(fluid);

        if (handler == null) {
            this.remove();
            this.fluidSprite = null;
            return;
        }

        BlockPos pos = BlockPos.containing(x, y, z);
        FluidState state = fluid.defaultFluidState();

        this.fluidSprite = handler.getFluidSprites(level, pos, state)[0];

        int color = handler.getFluidColor(level, pos, state);

        this.setColor(
                ((color >> 16) & 255) / 255F,
                ((color >> 8) & 255) / 255F,
                (color & 255) / 255F
        );
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.TERRAIN_SHEET;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        if (fluidSprite == null) return;
        Quaternionf quaternion = camera.rotation();
        Vec3 cameraPos = camera.getPosition();
        float x = (float) (Mth.lerp(partialTicks, this.xo, this.x) - cameraPos.x);
        float y = (float) (Mth.lerp(partialTicks, this.yo, this.y) - cameraPos.y);
        float z = (float) (Mth.lerp(partialTicks, this.zo, this.z) - cameraPos.z);
        renderQuad(buffer, quaternion, x, y, z, partialTicks);
    }

    private void renderQuad(VertexConsumer buffer, Quaternionf quaternion, float x, float y, float z, float partialTicks) {
        float size = 0.5f;
        float u0 = fluidSprite.getU0();
        float u1 = fluidSprite.getU1();
        float v0 = fluidSprite.getV0();
        float v1 = fluidSprite.getV1();
        int light = this.getLightColor(partialTicks);
        vertex(buffer, quaternion, x, y, z, -1, -1, size, u1, v1, light);
        vertex(buffer, quaternion, x, y, z, 1, -1, size, u0, v1, light);
        vertex(buffer, quaternion, x, y, z, 1,  1, size, u0, v0, light);
        vertex(buffer, quaternion, x, y, z, -1,  1, size, u1, v0, light);
    }


    private void vertex(VertexConsumer buffer, Quaternionf quaternion, float x, float y, float z, float offsetX, float offsetY, float size, float u, float v, int light) {
        Vector3f pos = new Vector3f(offsetX, offsetY, 0).rotate(quaternion).mul(size).add(x, y, z);
        buffer.addVertex(pos.x(), pos.y(), pos.z())
                .setUv(u, v)
                .setColor(this.rCol, this.gCol, this.bCol, this.alpha)
                .setLight(light);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        this.yd -= 0.04 * this.gravity;

        this.move(this.xd, this.yd, this.zd);

        this.xd *= this.friction;
        this.yd *= this.friction;
        this.zd *= this.friction;

        if (this.onGround) {
            this.xd *= 0.5;
            this.yd *= -0.3;
            this.zd *= 0.5;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleProvider<FluidDropParticleOptions> {
        @Override
        public Particle createParticle(FluidDropParticleOptions options, ClientLevel level, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
            Fluid fluid = BuiltInRegistries.FLUID.get(options.fluidId());
            return new FluidDropParticle(level, x, y, z, velocityX, velocityY, velocityZ, fluid);
        }
    }


}
