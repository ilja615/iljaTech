package com.github.ilja615.iljatech.blocks.pipe;

import com.github.ilja615.iljatech.init.ModBlockEntityTypes;
import com.github.ilja615.iljatech.util.TickableBlockEntity;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class PumpBlock extends PipeBlock implements EntityBlock {

    public static final EnumProperty<PumpType> PUMP_DOWN = EnumProperty.create("pump_down", PumpType.class);
    public static final EnumProperty<PumpType> PUMP_UP = EnumProperty.create("pump_up", PumpType.class);
    public static final EnumProperty<PumpType> PUMP_NORTH = EnumProperty.create("pump_north", PumpType.class);
    public static final EnumProperty<PumpType> PUMP_EAST = EnumProperty.create("pump_east", PumpType.class);
    public static final EnumProperty<PumpType> PUMP_SOUTH = EnumProperty.create("pump_south", PumpType.class);
    public static final EnumProperty<PumpType> PUMP_WEST = EnumProperty.create("pump_west", PumpType.class);

    public static final Map<Direction, EnumProperty<PumpType>> PUMP_PROPERTY_BY_DIRECTION = ImmutableMap.copyOf(Util.make(Maps.newEnumMap(Direction.class), enumMap -> {
        enumMap.put(Direction.NORTH, PUMP_NORTH);
        enumMap.put(Direction.EAST, PUMP_EAST);
        enumMap.put(Direction.SOUTH, PUMP_SOUTH);
        enumMap.put(Direction.WEST, PUMP_WEST);
        enumMap.put(Direction.UP, PUMP_UP);
        enumMap.put(Direction.DOWN, PUMP_DOWN);
    }));

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return ModBlockEntityTypes.PUMP.create(blockPos, blockState);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return TickableBlockEntity.getTicker(world);
    }

    public PumpBlock(Properties settings) {
        super(settings);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(DOWN, false)
                .setValue(UP, false)
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .setValue(PUMP_DOWN, PumpType.NONE)
                .setValue(PUMP_UP, PumpType.NONE)
                .setValue(PUMP_NORTH, PumpType.NONE)
                .setValue(PUMP_EAST, PumpType.NONE)
                .setValue(PUMP_SOUTH, PumpType.NONE)
                .setValue(PUMP_WEST, PumpType.NONE)
        );
    }

    public enum PumpType implements StringRepresentable {
        NONE("none"),
        TIN("tin");

        private final String name;

        private PumpType(final String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DOWN, UP, NORTH, EAST, SOUTH, WEST, PUMP_DOWN, PUMP_UP, PUMP_NORTH, PUMP_EAST, PUMP_SOUTH, PUMP_WEST);
    }

    public static EnumProperty<PumpType> getFacePumpProperty(Direction direction) {
        return (EnumProperty<PumpType>) PUMP_PROPERTY_BY_DIRECTION.get(direction);
    }

    public static Map<PumpType, Integer> getPumpCounts(BlockState state) {
        Map<PumpType, Integer> counts = new EnumMap<>(PumpType.class);

        for (Direction direction : Direction.values()) {
            PumpType type = state.getValue(getFacePumpProperty(direction));

            if (type != PumpType.NONE)
                counts.merge(type, 1, Integer::sum);
        }

        return counts;
    }
}
