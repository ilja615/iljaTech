package com.github.ilja615.iljatech.init;

import com.github.ilja615.iljatech.IljaTech;
import com.github.ilja615.iljatech.blocks.bellows.BellowsBlockEntity;
import com.github.ilja615.iljatech.blocks.carpentry.CarpentryBlockEntity;
import com.github.ilja615.iljatech.blocks.cokeoven.CokeOvenBlockEntity;
import com.github.ilja615.iljatech.blocks.conveyorbelt.ConveyorBeltBlockEntity;
import com.github.ilja615.iljatech.blocks.firebox.FireboxBlockEntity;
import com.github.ilja615.iljatech.blocks.foundry.FoundryBlockEntity;
import com.github.ilja615.iljatech.blocks.hatch.FluidHatchBlockEntity;
import com.github.ilja615.iljatech.blocks.hatch.ItemHatchBlockEntity;
import com.github.ilja615.iljatech.blocks.mechanical_arm.MechanicalArmBlockEntity;
import com.github.ilja615.iljatech.blocks.pipe.PumpBlockEntity;
import com.github.ilja615.iljatech.blocks.pulverizermill.PulverizerMillBlockEntity;
import com.github.ilja615.iljatech.blocks.rollermill.RollerMillBlockEntity;
import com.github.ilja615.iljatech.blocks.sifter.RubbleBlockEntity;
import com.github.ilja615.iljatech.blocks.sifter.SifterBlockEntity;
import com.github.ilja615.iljatech.blocks.simpletank.SimpleTankBlockEntity;
import com.github.ilja615.iljatech.blocks.spinningframe.SpinningFrameBlockEntity;
import com.github.ilja615.iljatech.blocks.sprinklernozzle.SprinklerNozzleBlockEntity;
import com.github.ilja615.iljatech.blocks.squeezer.SqueezerBlockEntity;
import com.github.ilja615.iljatech.blocks.turbine.TurbineBlockEntity;
import com.github.ilja615.iljatech.blocks.windmill.WindmillBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntityTypes {
    public static final BlockEntityType<RollerMillBlockEntity> ROLLER_MILL = register("roller_mill",
            FabricBlockEntityTypeBuilder.create(RollerMillBlockEntity::new, ModBlocks.ROLLER_MILL).build());
    public static final BlockEntityType<TurbineBlockEntity> TURBINE = register("turbine",
            FabricBlockEntityTypeBuilder.create(TurbineBlockEntity::new, ModBlocks.TURBINE).build());
    public static final BlockEntityType<BellowsBlockEntity> BELLOWS = register("bellows",
            FabricBlockEntityTypeBuilder.create(BellowsBlockEntity::new, ModBlocks.BELLOWS).build());
    public static final BlockEntityType<FireboxBlockEntity> FIREBOX = register("firebox",
            FabricBlockEntityTypeBuilder.create(FireboxBlockEntity::new, ModBlocks.FIREBOX).build());
    public static final BlockEntityType<FoundryBlockEntity> FOUNDRY = register("foundry",
            FabricBlockEntityTypeBuilder.create(FoundryBlockEntity::new, ModBlocks.FOUNDRY).build());
    public static final BlockEntityType<CokeOvenBlockEntity> COKE_OVEN = register("coke_oven",
            FabricBlockEntityTypeBuilder.create(CokeOvenBlockEntity::new, ModBlocks.COKE_OVEN).build());
    public static final BlockEntityType<ItemHatchBlockEntity> ITEM_HATCH = register("item_hatch",
            FabricBlockEntityTypeBuilder.create(ItemHatchBlockEntity::new, ModBlocks.ITEM_HATCH).build());
    public static final BlockEntityType<WindmillBlockEntity> WINDMILL = register("windmill",
            FabricBlockEntityTypeBuilder.create(WindmillBlockEntity::new, ModBlocks.WINDMILL).build());
    public static final BlockEntityType<ConveyorBeltBlockEntity> CONVEYOR_BELT = register("conveyor_belt",
            FabricBlockEntityTypeBuilder.create(ConveyorBeltBlockEntity::new, ModBlocks.CONVEYOR_BELT).build());
    public static final BlockEntityType<PulverizerMillBlockEntity> PULVERIZER_MILL = register("pulverizer_mill",
            FabricBlockEntityTypeBuilder.create(PulverizerMillBlockEntity::new, ModBlocks.PULVERIZER_MILL).build());
    public static final BlockEntityType<SqueezerBlockEntity> SQUEEZER = register("squeezer",
            FabricBlockEntityTypeBuilder.create(SqueezerBlockEntity::new, ModBlocks.SQUEEZER).build());
    public static final BlockEntityType<SpinningFrameBlockEntity> SPINNING_FRAME = register("spinning_frame",
            FabricBlockEntityTypeBuilder.create(SpinningFrameBlockEntity::new, ModBlocks.SPINNING_FRAME).build());
    public static final BlockEntityType<CarpentryBlockEntity> CARPENTRY = register("carpentry",
            FabricBlockEntityTypeBuilder.create(CarpentryBlockEntity::new, ModBlocks.CARPENTRY).build());
    public static final BlockEntityType<SifterBlockEntity> SIFTER = register("sifter",
            FabricBlockEntityTypeBuilder.create(SifterBlockEntity::new, ModBlocks.SIFTER).build());
    public static final BlockEntityType<RubbleBlockEntity> RUBBLE = register("rubble",
            FabricBlockEntityTypeBuilder.create(RubbleBlockEntity::new, ModBlocks.RUBBLE).build());
    public static final BlockEntityType<MechanicalArmBlockEntity> MECHANICAL_ARM = register("mechanical_arm",
            FabricBlockEntityTypeBuilder.create(MechanicalArmBlockEntity::new, ModBlocks.MECHANICAL_ARM).build());
    public static final BlockEntityType<SimpleTankBlockEntity> SIMPLE_TANK = register("simple_tank",
            FabricBlockEntityTypeBuilder.create(SimpleTankBlockEntity::new, ModBlocks.GLASS_TANK).build());
    public static final BlockEntityType<PumpBlockEntity> PUMP = register("pump",
            FabricBlockEntityTypeBuilder.create(PumpBlockEntity::new, ModBlocks.WOODEN_PIPE_PUMPS, ModBlocks.TERRACOTTA_PIPE_PUMPS, ModBlocks.STEEL_PIPE_PUMPS).build());
    public static final BlockEntityType<FluidHatchBlockEntity> FLUID_HATCH = register("fluid_hatch",
            FabricBlockEntityTypeBuilder.create(FluidHatchBlockEntity::new, ModBlocks.FLUID_HATCH).build());
    public static final BlockEntityType<SprinklerNozzleBlockEntity> SPRINKLER_NOZZLE = register("sprinkler_nozzle",
            FabricBlockEntityTypeBuilder.create(SprinklerNozzleBlockEntity::new, ModBlocks.SPRINKLER_NOZZLE).build());

    public static void registerStorages() {
        ItemStorage.SIDED.registerForBlockEntity(RollerMillBlockEntity::getInventoryProvider, ModBlockEntityTypes.ROLLER_MILL);
        ItemStorage.SIDED.registerForBlockEntity(FireboxBlockEntity::getInventoryProvider, ModBlockEntityTypes.FIREBOX);
        ItemStorage.SIDED.registerForBlockEntity(FoundryBlockEntity::getInventoryProvider, ModBlockEntityTypes.FOUNDRY);
        ItemStorage.SIDED.registerForBlockEntity(CokeOvenBlockEntity::getInventoryProvider, ModBlockEntityTypes.COKE_OVEN);
        ItemStorage.SIDED.registerForBlockEntity(ItemHatchBlockEntity::getInventoryProvider, ModBlockEntityTypes.ITEM_HATCH);
        ItemStorage.SIDED.registerForBlockEntity(PulverizerMillBlockEntity::getInventoryProvider, ModBlockEntityTypes.PULVERIZER_MILL);
        ItemStorage.SIDED.registerForBlockEntity(SqueezerBlockEntity::getInventoryProvider, ModBlockEntityTypes.SQUEEZER);
        ItemStorage.SIDED.registerForBlockEntity(SpinningFrameBlockEntity::getInventoryProvider, ModBlockEntityTypes.SPINNING_FRAME);
        ItemStorage.SIDED.registerForBlockEntity(CarpentryBlockEntity::getInventoryProvider, ModBlockEntityTypes.CARPENTRY);
        ItemStorage.SIDED.registerForBlockEntity(MechanicalArmBlockEntity::getInventoryProvider, ModBlockEntityTypes.MECHANICAL_ARM);
        ItemStorage.SIDED.registerForBlockEntity(SimpleTankBlockEntity::getInventoryProvider, ModBlockEntityTypes.SIMPLE_TANK);
        ItemStorage.SIDED.registerForBlockEntity(FluidHatchBlockEntity::getInventoryProvider, ModBlockEntityTypes.FLUID_HATCH);

        FluidStorage.SIDED.registerForBlockEntity(CokeOvenBlockEntity::getFluidTankProvider, ModBlockEntityTypes.COKE_OVEN);
        FluidStorage.SIDED.registerForBlockEntity(SqueezerBlockEntity::getFluidTankProvider, ModBlockEntityTypes.SQUEEZER);
        FluidStorage.SIDED.registerForBlockEntity(CarpentryBlockEntity::getFluidTankProvider, ModBlockEntityTypes.CARPENTRY);
        FluidStorage.SIDED.registerForBlockEntity(SimpleTankBlockEntity::getFluidTankProvider, ModBlockEntityTypes.SIMPLE_TANK);
        FluidStorage.SIDED.registerForBlockEntity(FluidHatchBlockEntity::getFluidTankProvider, ModBlockEntityTypes.FLUID_HATCH);
        FluidStorage.SIDED.registerForBlockEntity(SprinklerNozzleBlockEntity::getFluidTankProvider, ModBlockEntityTypes.SPRINKLER_NOZZLE);
    }

    public static <T extends BlockEntity> BlockEntityType<T> register(String name, BlockEntityType<T> type) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(IljaTech.MOD_ID, name), type);
    }

    public static void load() {}
}
