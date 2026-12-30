package com.github.ilja615.iljatech.blocks.sprinklernozzle;

import com.github.ilja615.iljatech.init.ModBlockEntityTypes;
import com.github.ilja615.iljatech.particles.FluidDropParticleOptions;
import com.github.ilja615.iljatech.util.TickableBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class SprinklerNozzleBlockEntity extends BlockEntity implements TickableBlockEntity {
    public SprinklerNozzleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.SPRINKLER_NOZZLE, pos, state);
    }

    private final SingleFluidStorage fluidStorage = SingleFluidStorage.withFixedCapacity(
            FluidConstants.BUCKET,
            this::update);

    @Override
    public void tick() {
        Direction thisDirection = getBlockState().getValue(SprinklerNozzleBlock.FACING);
        BlockPos facingPos = getBlockPos().relative(thisDirection);

        if (level.getBlockState(facingPos).isAir()) {
            if (!level.isClientSide) {
                double px = thisDirection.getAxis() == Direction.Axis.X ? getBlockPos().getX() + 0.5d + 0.0625d * thisDirection.getStepX() : getBlockPos().getX() + level.random.nextFloat() * 0.5f + 0.25f;
                double py = thisDirection.getAxis() == Direction.Axis.Y ? getBlockPos().getY() + 0.5d + 0.0625d * thisDirection.getStepY() : getBlockPos().getY() + level.random.nextFloat() * 0.5f + 0.25f;
                double pz = thisDirection.getAxis() == Direction.Axis.Z ? getBlockPos().getZ() + 0.5d + 0.0625d * thisDirection.getStepZ() : getBlockPos().getZ() + level.random.nextFloat() * 0.5f + 0.25f;
                double speed = 0.2d;
                double vx = thisDirection.getStepX() * speed;
                double vy = thisDirection.getStepY() * speed;
                double vz = thisDirection.getStepZ() * speed;
                Fluid fluid = fluidStorage.variant.getFluid();
                long fluidAmount = fluidStorage.getAmount();
                if (fluidAmount <= 0 || fluid == Fluids.EMPTY)
                    return;
                FluidDropParticleOptions options = FluidDropParticleOptions.of(fluid, ResourceLocation.fromNamespaceAndPath("iljatech", "drop"));
                ((ServerLevel) level).sendParticles(options, px, py, pz, 0, vx, vy, vz, 1);
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        super.loadAdditional(nbt, registryLookup);

        if (nbt.contains("FluidTank", Tag.TAG_COMPOUND))
            this.fluidStorage.readNbt(nbt.getCompound("FluidTank"), registryLookup);
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        super.saveAdditional(nbt, registryLookup);

        var fluidNbt = new CompoundTag();
        this.fluidStorage.writeNbt(fluidNbt, registryLookup);
        nbt.put("FluidTank", fluidNbt);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registryLookup) {
        var nbt = super.getUpdateTag(registryLookup);
        saveAdditional(nbt, registryLookup);
        return nbt;
    }

    private void update() {
        setChanged();
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    public SingleFluidStorage getFluidTankProvider(Direction direction) {
        return this.fluidStorage;
    }

    public SingleFluidStorage getFluidStorage() {
        return this.fluidStorage;
    }


}
