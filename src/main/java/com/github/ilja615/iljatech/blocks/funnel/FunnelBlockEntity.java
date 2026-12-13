package com.github.ilja615.iljatech.blocks.funnel;

import com.github.ilja615.iljatech.blocks.pipe.PipeBlock;
import com.github.ilja615.iljatech.init.ModBlockEntityTypes;
import com.github.ilja615.iljatech.util.FluidTransferHandling;
import com.github.ilja615.iljatech.util.TickableBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;

public class FunnelBlockEntity  extends BlockEntity implements TickableBlockEntity {
    private int ticks = 0;
    private final static int MAX_N_ITER = 100;

    public FunnelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.FUNNEL, pos, state);
    }

    private final SingleFluidStorage fluidStorage = SingleFluidStorage.withFixedCapacity(
            FluidConstants.BUCKET * 16,
            this::update);

    @Override
    public void tick() {
        if (ticks++ > 20) {
            ticks = 0;
            // Check if there is water or fluid tank above
            BlockPos abovePos = worldPosition.above();
            boolean isFluidPresent = false;
            if (level.getFluidState(abovePos).is(Fluids.WATER) || level.getBlockState(abovePos).is(Blocks.WATER_CAULDRON))
                isFluidPresent = true;

            Storage<FluidVariant> source = FluidStorage.SIDED.find(level, abovePos, Direction.DOWN);
            if (source != null)
                for (StorageView<FluidVariant> view : source) {
                    if (!view.isResourceBlank()) {
                        isFluidPresent = true;
                        break;
                    }
                }

            if (!isFluidPresent || source == null)
                return;

            BlockPos.MutableBlockPos nextPos = new BlockPos.MutableBlockPos();
            Direction thisDirection = Direction.DOWN;
            nextPos.set(worldPosition.relative(thisDirection));
            int niter = 0;

            // Pipe liquid transfer
            float hydrostaticPressure = 0.3f;
            while (niter < MAX_N_ITER && hydrostaticPressure > 0.0f) {
                BlockState nextState = level.getBlockState(nextPos);
                if (!(nextState.getBlock() instanceof PipeBlock))
                    break;

                ArrayList<Direction> connections = PipeBlock.getConnections(nextState);
                Collections.shuffle(connections); // For now it uses randomness.
                for (Direction pipeDir : connections) {
                    if (pipeDir.getOpposite() == thisDirection)
                        continue;
                    else {
                        nextPos.move(pipeDir);
                        thisDirection = pipeDir;
                        break;
                    }
                }

                if (thisDirection == Direction.DOWN)
                    hydrostaticPressure += 0.1f; // Roughly 0.1 bar per meter of water
                else if (thisDirection == Direction.UP)
                    hydrostaticPressure -= 0.1f;
                else
                    hydrostaticPressure -= 0.01f;

                niter++;
            }
            System.out.println(nextPos);
            if (hydrostaticPressure <= 0.0f || niter >= MAX_N_ITER)
                return;

            Storage<FluidVariant> destination = FluidStorage.SIDED.find(level, nextPos, thisDirection.getOpposite());
            boolean transferred = false;
            if (destination != null)
                transferred = FluidTransferHandling.transferFluid(source, destination, 8100) > 0;
            if (!transferred) // as second option it tries cauldron
                transferred = FluidTransferHandling.transferToCauldron(level, source, nextPos);

            if (transferred) {
                ticks = 0;
                update();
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

    public SingleFluidStorage getFluidTankProvider(Direction direction) {
        return this.fluidStorage;
    }

    public SingleFluidStorage getFluidStorage() {
        return this.fluidStorage;
    }


    private void update() {
        setChanged();
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }
}
