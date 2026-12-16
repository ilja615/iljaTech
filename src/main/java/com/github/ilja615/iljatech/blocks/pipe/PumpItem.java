package com.github.ilja615.iljatech.blocks.pipe;

import com.github.ilja615.iljatech.init.ModBlocks;
import com.github.ilja615.iljatech.init.ModItems;
import com.github.ilja615.iljatech.util.DirectionUtil;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class PumpItem extends Item  implements FabricItem {

    private static final Map<Block, Block> PUMP_MAP;
    static {
        Map<Block, Block> aMap = new HashMap<>();
        aMap.put(ModBlocks.WOODEN_PIPE, ModBlocks.WOODEN_PIPE_PUMPS);
        aMap.put(ModBlocks.TERRACOTTA_PIPE, ModBlocks.TERRACOTTA_PIPE_PUMPS);
        aMap.put(ModBlocks.STEEL_PIPE, ModBlocks.STEEL_PIPE_PUMPS);
        PUMP_MAP = Collections.unmodifiableMap(aMap);
    }

    public PumpItem(Properties settings) {
        super(settings);
    }

    public static Item getPumpItem(PumpBlock.PumpType type) {
        return switch (type) {
            case TIN -> ModItems.TIN_PUMP;
            default -> throw new IllegalArgumentException("Missing pump item for " + type);
        };
    }
    public static PumpBlock.PumpType getPumpType(Item item) {
        if (item == ModItems.TIN_PUMP) {
            return PumpBlock.PumpType.TIN;
        }
        throw new IllegalArgumentException("Missing pump type for " + item);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos blockPos = ctx.getClickedPos();
        BlockState state = ctx.getLevel().getBlockState(blockPos);
        Direction face = ctx.getClickedFace();

        if (!PipeBlock.isPipe(state))
            return super.useOn(ctx);

        Direction connection = DirectionUtil.getClosestDirection(face, ctx.getClickLocation(), blockPos, false);

        BooleanProperty property = PumpBlock.getFaceProperty(connection);
        EnumProperty<PumpBlock.PumpType> property2 = PumpBlock.getFacePumpProperty(connection);

        if (!level.isClientSide) {
            BlockState newState = state;
            // Turn it into corresponding pump
            if (!(state.getBlock() instanceof PumpBlock)) {
                if (!PUMP_MAP.containsKey(state.getBlock())) {
                    System.out.println("error in iljaTech. pipe block key for pump map is missing: "+ state.getBlock());
                    return super.useOn(ctx);
                }
                newState = PUMP_MAP.get(state.getBlock()).defaultBlockState();
                // Make sure the pump has all the connections that the pipe had
                for (Direction d : PipeBlock.getConnections(state)) {
                    newState = newState.setValue(PipeBlock.getFaceProperty(d), true);
                }
            }
            level.setBlock(blockPos, newState.setValue(property, true).setValue(property2, getPumpType(this)), Block.UPDATE_ALL);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
