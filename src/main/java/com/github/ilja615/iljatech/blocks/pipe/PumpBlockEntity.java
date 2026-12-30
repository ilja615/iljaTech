package com.github.ilja615.iljatech.blocks.pipe;

import com.github.ilja615.iljatech.init.ModBlockEntityTypes;
import com.github.ilja615.iljatech.util.FluidTransferHandling;
import com.github.ilja615.iljatech.util.TickableBlockEntity;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;

public class PumpBlockEntity extends BlockEntity implements TickableBlockEntity {
    private int ticks = 0;
    private final static int MAX_N_ITER = 100;

    public PumpBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntityTypes.PUMP, pos, state);
    }

    @Override
    public void tick() {
        if (ticks++ > 10) {
            ticks = 0;
            for (Direction face : Direction.values()) {
                if (this.getBlockState().getValue(PumpBlock.getFacePumpProperty(face)).equals(PumpBlock.PumpType.NONE))
                    continue;

                // Check if there is water or fluid tank at block where the pump is coming from
                BlockPos sourcePos = worldPosition.relative(face);
                boolean isFluidPresent = false;
                if (level.getFluidState(sourcePos).is(Fluids.WATER) || level.getBlockState(sourcePos).is(Blocks.WATER_CAULDRON))
                    isFluidPresent = true;

                Storage<FluidVariant> source = FluidStorage.SIDED.find(level, sourcePos, Direction.DOWN);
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
                Direction thisDirection = face.getOpposite();
                nextPos.set(worldPosition);
                int niter = 0;

                // Pipe liquid transfer
                while (niter < MAX_N_ITER) {
                    BlockState nextState = level.getBlockState(nextPos);
                    if (!(nextState.getBlock() instanceof PipeBlock))
                        break;

                    ArrayList<Direction> connections = PipeBlock.getConnections(nextState);
                    Collections.shuffle(connections); // For now it uses randomness.
                    // TODO: make it continue to another direction if one is not possible
                    for (Direction pipeDir : connections) {
                        if (pipeDir.getOpposite() == thisDirection)
                            continue;
                        else {
                            nextPos.move(pipeDir);
                            thisDirection = pipeDir;
                            break;
                        }
                    }

                    niter++;
                }
                if (niter >= MAX_N_ITER)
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
    }


    @Override
    protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        super.loadAdditional(nbt, registryLookup);
    }

    @Override
    protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        super.saveAdditional(nbt, registryLookup);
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
}
