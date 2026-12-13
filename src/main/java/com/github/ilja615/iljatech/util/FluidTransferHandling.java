package com.github.ilja615.iljatech.util;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

public class FluidTransferHandling {
    public static long transferFluid(Storage<FluidVariant> source, Storage<FluidVariant> destination, long maxAmount) {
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

    public static boolean transferToCauldron(Level level, Storage<FluidVariant> source, BlockPos pos) {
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
}
