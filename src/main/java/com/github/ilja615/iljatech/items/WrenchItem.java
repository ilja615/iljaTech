package com.github.ilja615.iljatech.items;

import com.github.ilja615.iljatech.IljaTech;
import com.github.ilja615.iljatech.blocks.pipe.PipeBlock;
import com.github.ilja615.iljatech.blocks.pipe.PumpBlock;
import com.github.ilja615.iljatech.blocks.pipe.PumpItem;
import com.github.ilja615.iljatech.init.ModEffects;
import com.github.ilja615.iljatech.init.ModItems;
import com.github.ilja615.iljatech.init.ModSounds;
import com.github.ilja615.iljatech.util.DirectionUtil;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class WrenchItem extends Item implements FabricItem {

    public WrenchItem(Properties settings) {
        super(settings);
    }

    @Override
    public boolean hasCraftingRemainingItem() {
        return true;
    }

    @Override
    public ItemStack getRecipeRemainder(ItemStack stack) {
        if (stack.getDamageValue() < stack.getMaxDamage() - 1) {
            ItemStack moreDamaged = stack.copy();
            moreDamaged.setDamageValue(stack.getDamageValue() + 1);
            return moreDamaged;
        }
        return ItemStack. EMPTY;
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos blockPos = ctx.getClickedPos();
        BlockState state = ctx.getLevel().getBlockState(blockPos);
        Direction face = ctx.getClickedFace();

        if (state.getBlock() instanceof PumpBlock)
            return useOnPump(ctx);
        
        if (PipeBlock.isPipe(state))
            return useOnPipe(ctx);

        return super.useOn(ctx);
    }

    public @NotNull InteractionResult useOnPipe(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos blockPos = ctx.getClickedPos();
        BlockState state = ctx.getLevel().getBlockState(blockPos);
        Direction connection = DirectionUtil.getClosestDirection(ctx.getClickedFace(), ctx.getClickLocation(), blockPos, false);

        BooleanProperty property = PipeBlock.getFaceProperty(connection);

        if (!level.isClientSide) {
            BlockPos neighborPos = blockPos.relative(connection);
            BlockState neighborState = ctx.getLevel().getBlockState(neighborPos);
            if (PipeBlock.isPipe(neighborState)) {
                BooleanProperty oppositeProperty = PipeBlock.getFaceProperty(connection.getOpposite());
                // Toggle also the neighbor if opposing connections were equal (both connected or both disconnected)
                if (neighborState.getValue(oppositeProperty) == state.getValue(property))
                    level.setBlock(neighborPos, neighborState.setValue(oppositeProperty, !neighborState.getValue(oppositeProperty)), Block.UPDATE_ALL);
            }
            // Toggle
            level.setBlock(blockPos, state.setValue(property, !state.getValue(property)), Block.UPDATE_ALL);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public @NotNull InteractionResult useOnPump(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos blockPos = ctx.getClickedPos();
        BlockState state = ctx.getLevel().getBlockState(blockPos);
        Direction connection = DirectionUtil.getClosestDirection(ctx.getClickedFace(), ctx.getClickLocation(), blockPos, false);

        BooleanProperty property = PumpBlock.getFaceProperty(connection);
        EnumProperty<PumpBlock.PumpType> property2 = PumpBlock.getFacePumpProperty(connection);

        PumpBlock.PumpType type = state.getValue(property2);

        if (!level.isClientSide) {
            if (type.equals(PumpBlock.PumpType.NONE)) {
                BlockPos neighborPos = blockPos.relative(connection);
                BlockState neighborState = ctx.getLevel().getBlockState(neighborPos);
                if (PipeBlock.isPipe(neighborState)) {
                    BooleanProperty oppositeProperty = PipeBlock.getFaceProperty(connection.getOpposite());
                    // Toggle also the neighbor if opposing connections were equal (both connected or both disconnected)
                    if (neighborState.getValue(oppositeProperty) == state.getValue(property))
                        level.setBlock(neighborPos, neighborState.setValue(oppositeProperty, !neighborState.getValue(oppositeProperty)), Block.UPDATE_ALL);
                }
                // Toggle
                level.setBlock(blockPos, state.setValue(property, !state.getValue(property)), Block.UPDATE_ALL);
            } else if (ctx.getPlayer().isShiftKeyDown()) {
                // Remove connection and also pump
                // TODO: if there are no more PUMP connections it should become a pipe again
                level.setBlock(blockPos, state.setValue(property, false).setValue(property2, PumpBlock.PumpType.NONE), Block.UPDATE_ALL);
                level.addFreshEntity(new ItemEntity(level, blockPos.getX() + 0.5d, blockPos.getY() + 0.5d, blockPos.getZ() + 0.5d,
                        new ItemStack(PumpItem.getPumpItem(type), 1)));
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
