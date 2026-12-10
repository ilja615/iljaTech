package com.github.ilja615.iljatech.blocks.funnel;

import com.github.ilja615.iljatech.blocks.pipe.PipeShape;
import com.github.ilja615.iljatech.init.ModBlockEntityTypes;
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
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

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

    }
    /*@Override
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
                if (!(level.getBlockState(nextPos).getBlock() instanceof PipeBlock))
                    break;
                PipeShape pipeShape = level.getBlockState(nextPos).getValue(OldPipeBlock.PIPE_SHAPE);
                Direction pipeDir1 = pipeShape.getDirection1();
                Direction pipeDir2 = pipeShape.getDirection2();
                if (pipeDir1.getOpposite() == thisDirection) {
                    nextPos.move(pipeDir2);
                    thisDirection = pipeDir2;
                } else {
                    nextPos.move(pipeDir1);
                    thisDirection = pipeDir1;
                }
                if (thisDirection == Direction.DOWN)
                    hydrostaticPressure += 0.1f; // Roughly 0.1 bar per meter of water
                else if (thisDirection == Direction.UP)
                    hydrostaticPressure -= 0.1f;
                else
                    hydrostaticPressure -= 0.01f;

                niter++;
            }
            if (hydrostaticPressure <= 0.0f || niter >= MAX_N_ITER)
                return;

            Storage<FluidVariant> destination = FluidStorage.SIDED.find(level, nextPos, thisDirection.getOpposite());
            boolean transferred = false;
            if (destination != null)
                transferred = transferFluid(source, destination, 8100) > 0;
            if (!transferred) // as second option it tries cauldron
                transferred = transferToCauldron(source, nextPos);

            if (transferred) {
                ticks = 0;
                update();
            }
        }
    }*/

    private long transferFluid(Storage<FluidVariant> source, Storage<FluidVariant> destination, long maxAmount) {
        if (source == null || destination == null)
            return 0;

        for (StorageView<FluidVariant> view : source) {
            if (view.isResourceBlank())
                continue;

            FluidVariant fluid = view.getResource();
            long amount = Math.min(view.getAmount(), maxAmount);

            // how much can the destination accept
            long accepted = 0;
            try (Transaction simulation = Transaction.openOuter()) {
                accepted = destination.insert(fluid, amount, simulation);
            }
            if (accepted <= 0)
                continue;

            // Actually try to transfer the fluid
            try (Transaction transaction = Transaction.openOuter()) {
                long extracted = source.extract(fluid, accepted, transaction);
                if (extracted <= 0)
                    continue;
                long inserted = destination.insert(fluid, extracted, transaction);
                if (inserted == extracted) {
                    transaction.commit();
                    return inserted;
                }
            }
        }
        return 0;
    }

    private boolean transferToCauldron(Storage<FluidVariant> source, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        boolean emptyCauldron = state.is(Blocks.CAULDRON);
        boolean waterCauldron = state.is(Blocks.WATER_CAULDRON);

        // determine the cauldron's current capacity.
        if (!emptyCauldron && !waterCauldron)
            return false;
        int waterFillLevel = waterCauldron ? state.getValue(LayeredCauldronBlock.LEVEL) : 0;

        if (waterCauldron && waterFillLevel >= LayeredCauldronBlock.MAX_FILL_LEVEL)
            return false;

        for (StorageView<FluidVariant> view : source) {
            if (view.isResourceBlank())
                continue;

            FluidVariant fluid = view.getResource();

            boolean isWater = fluid.isOf(Fluids.WATER);
            boolean isLava = fluid.isOf(Fluids.LAVA);

            if (!isWater && !isLava) // only supports these 2 fluids
                continue;

            if (isLava && !emptyCauldron) // lava requires empty cauldron
                continue;

            long transferAmount = isWater ? 27000 : 81000;

            if (view.getAmount() < transferAmount)
                continue;

            // Simulate extraction
            long simulatedAmount;
            try (Transaction simulation = Transaction.openOuter()) {
                simulatedAmount = source.extract(fluid, transferAmount, simulation);
            }

            if (simulatedAmount != transferAmount)
                continue;

            // if successful: actually transfer and  also update cauldron
            try (Transaction transaction = Transaction.openOuter()) {
                long extracted = source.extract(fluid, transferAmount, transaction);

                if (extracted != transferAmount)
                    continue;

                transaction.commit();
            }

            if (isLava)
                level.setBlockAndUpdate(pos, Blocks.LAVA_CAULDRON.defaultBlockState());
            else
                level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL,waterFillLevel + 1));

            return true;
        }
        return false;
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
