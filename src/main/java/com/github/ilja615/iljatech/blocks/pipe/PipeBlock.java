package com.github.ilja615.iljatech.blocks.pipe;

import com.github.ilja615.iljatech.init.ModItems;
import com.github.ilja615.iljatech.items.WrenchItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class PipeBlock extends Block
{
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;

    protected static final Map<Direction, VoxelShape> OUTLINE_SHAPES;

    static {
        Map<Direction, VoxelShape> tempMap = new EnumMap<>(Direction.class);

        tempMap.put(Direction.UP, Block.box(3.0d, 13.0d, 3.0d, 13.0d, 16.0d, 13.0d));
        tempMap.put(Direction.DOWN, Block.box(3.0d, 0.0d, 3.0d, 13.0d, 3.0d, 13.0d));
        tempMap.put(Direction.WEST, Block.box(0.0d, 3.0d, 3.0d, 3.0d, 13.0d, 13.0d));
        tempMap.put(Direction.EAST, Block.box(13.0d, 3.0d, 3.0d, 16.0d, 13.0d, 13.0d));
        tempMap.put(Direction.NORTH, Block.box(3.0d, 3.0d, 0.0d, 13.0d, 13.0d, 3.0d));
        tempMap.put(Direction.SOUTH, Block.box(3.0d, 3.0d, 13.0d, 13.0d, 13.0d, 16.0d));

        OUTLINE_SHAPES = Collections.unmodifiableMap(tempMap);
    }
    protected static final VoxelShape CORE_AABB = Block.box(3.0d, 3.0d, 3.0d, 13.0d, 13.0d, 13.0d);


    public PipeBlock(Properties settings)
    {
        super(settings);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(DOWN, false)
                .setValue(UP, false)
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                );
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        if (ctx.isHoldingItem(ModItems.BRONZE_WRENCH))
            return Shapes.block();

        VoxelShape voxelShape = CORE_AABB;

        for (Direction direction : Direction.values()) {
            if (hasFace(state, direction)) {
                voxelShape = Shapes.or(voxelShape, OUTLINE_SHAPES.get(direction));
            }
        }

        return voxelShape;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        VoxelShape voxelShape = CORE_AABB;

        for (Direction direction : Direction.values()) {
            if (hasFace(state, direction)) {
                voxelShape = Shapes.or(voxelShape, (VoxelShape)OUTLINE_SHAPES.get(direction));
            }
        }

        return voxelShape.isEmpty() ? Shapes.block() : voxelShape;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction direction = ctx.getClickedFace().getOpposite();
        BlockPos targetPos = ctx.getClickedPos().relative(direction);
        BlockState state = this.defaultBlockState();

        if (isPipe(ctx.getLevel().getBlockState(targetPos)))
            state = state.setValue(getFaceProperty(direction), true);

        return state;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (level.isClientSide)
            return;

        for (Direction direction : Direction.values()) {
            if (!hasFace(state, direction))
                continue;

            BlockPos neighborPos = pos.relative(direction);
            BlockState neighborState = level.getBlockState(neighborPos);

            if (isPipe(neighborState)) {
                // cause neighbor to also connect
                BooleanProperty property = getFaceProperty(direction.getOpposite());
                level.setBlockAndUpdate(neighborPos, neighborState.setValue(property, true));
            }
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, block, neighborPos, movedByPiston);

        if (level.isClientSide)
            return;

        for (Direction direction : Direction.values()) {
            if (!pos.relative(direction).equals(neighborPos))
                continue;

            if (hasFace(state, direction)) {
                BlockState neighborState = level.getBlockState(neighborPos);
                // ToDo: it should also not disconnect if the new neightbor has a fluid container
                if (isPipe(neighborState) && PipeBlock.hasFace(neighborState, direction.getOpposite()))
                    break;

                BooleanProperty property = getFaceProperty(direction);

                // disconnect
                if (state.getBlock() instanceof PumpBlock) {
                    EnumProperty<PumpBlock.PumpType> property2 = PumpBlock.getFacePumpProperty(direction);
                    PumpBlock.PumpType type = state.getValue(property2);

                    // TODO: if there are no more PUMP connections it should become a pipe again
                    level.setBlock(pos, state.setValue(property, false).setValue(property2, PumpBlock.PumpType.NONE), Block.UPDATE_ALL);
                    level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d,
                            new ItemStack(PumpItem.getPumpItem(type), 1)));
                } else
                    level.setBlockAndUpdate(pos, state.setValue(property, false));
            }
            break;
        }
    }

    public static boolean isPipe(BlockState state) {
        return state.getBlock() instanceof PipeBlock;
    }

    public static boolean hasFace(BlockState blockState, Direction direction) {
        BooleanProperty booleanProperty = getFaceProperty(direction);
        return blockState.hasProperty(booleanProperty) && (Boolean)blockState.getValue(booleanProperty);
    }

    public static ArrayList<Direction> getConnections(BlockState blockState) {
        ArrayList<Direction> connections = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            if (hasFace(blockState, direction)) {
                connections.add(direction);
            }
        }
        return connections;
    }

    public static BooleanProperty getFaceProperty(Direction direction) {
        return (BooleanProperty) net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(direction);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DOWN, UP, NORTH, EAST, SOUTH, WEST);
    }
}