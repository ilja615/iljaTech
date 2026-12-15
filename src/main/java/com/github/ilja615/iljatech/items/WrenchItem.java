package com.github.ilja615.iljatech.items;

import com.github.ilja615.iljatech.IljaTech;
import com.github.ilja615.iljatech.blocks.pipe.PipeBlock;
import com.github.ilja615.iljatech.init.ModEffects;
import com.github.ilja615.iljatech.init.ModItems;
import com.github.ilja615.iljatech.init.ModSounds;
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

        if (!PipeBlock.isPipe(state))
            return super.useOn(ctx);

        Supplier<Direction> connection = () -> {
        if (face.getAxis() == Direction.Axis.Y) {
            if (ctx.getClickLocation().x() - blockPos.getX()> 0.75D) return Direction.EAST;
            if (ctx.getClickLocation().x() - blockPos.getX()< 0.25D) return Direction.WEST;
            if (ctx.getClickLocation().z() - blockPos.getZ()> 0.75D) return Direction.SOUTH;
            if (ctx.getClickLocation().z() - blockPos.getZ()< 0.25D) return Direction.NORTH;
        }

        if (face.getAxis() == Direction.Axis.X) {
            if (ctx.getClickLocation().y() - blockPos.getY()> 0.75D) return Direction.UP;
            if (ctx.getClickLocation().y() - blockPos.getY()< 0.25D) return Direction.DOWN;
            if (ctx.getClickLocation().z() - blockPos.getZ()> 0.75D) return Direction.SOUTH;
            if (ctx.getClickLocation().z() - blockPos.getZ()< 0.25D) return Direction.NORTH;
        }

        if (face.getAxis() == Direction.Axis.Z) {
            if (ctx.getClickLocation().y() - blockPos.getY()> 0.75D) return Direction.UP;
            if (ctx.getClickLocation().y() - blockPos.getY()< 0.25D) return Direction.DOWN;
            if (ctx.getClickLocation().x() - blockPos.getX()> 0.75D) return Direction.EAST;
            if (ctx.getClickLocation().x() - blockPos.getX()< 0.25D) return Direction.WEST;
        }
        // In case clicked on "middle" of face:
        return ctx.getClickedFace();
        };

        BooleanProperty property = PipeBlock.getFaceProperty(connection.get());

        if (!level.isClientSide) {
            BlockPos neighborPos = blockPos.relative(connection.get());
            BlockState neighborState = ctx.getLevel().getBlockState(neighborPos);
            if (PipeBlock.isPipe(neighborState)) {
                BooleanProperty oppositeProperty = PipeBlock.getFaceProperty(connection.get().getOpposite());
                // Toggle also the neighbor if opposing connections were equal (both connected or both disconnected)
                if (neighborState.getValue(oppositeProperty) == state.getValue(property))
                    level.setBlock(neighborPos, neighborState.setValue(oppositeProperty, !neighborState.getValue(oppositeProperty)), Block.UPDATE_ALL);
            }
            // Toggle
            level.setBlock(blockPos, state.setValue(property, !state.getValue(property)), Block.UPDATE_ALL);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
