package com.github.ilja615.iljatech.blocks.simpletank;

import com.github.ilja615.iljatech.init.ModBlocks;
import com.github.ilja615.iljatech.init.ModScreenHandlerTypes;
import com.github.ilja615.iljatech.networking.BlockPosPayload;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SimpleTankScreenHandler extends AbstractContainerMenu {
    private final SimpleTankBlockEntity blockEntity;
    private final ContainerLevelAccess context;
    private final SimpleContainer inventory;


    // Client Constructor
    public SimpleTankScreenHandler(int syncId, Inventory playerInventory, BlockPosPayload payload) {
        this(syncId, playerInventory, (SimpleTankBlockEntity) playerInventory.player.level().getBlockEntity(payload.pos()), new SimpleContainer(1));
    }

    // Main Constructor - (Directly called from server)
    public SimpleTankScreenHandler(int syncId, Inventory playerInventory, SimpleTankBlockEntity blockEntity, SimpleContainer inventory) {
        super(ModScreenHandlerTypes.SIMPLE_TANK, syncId);

        this.blockEntity = blockEntity;
        this.context = ContainerLevelAccess.create(this.blockEntity.getLevel(), this.blockEntity.getBlockPos());
        this.inventory = inventory;

        addSlot(new Slot(inventory, 0, 80, 20) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return blockEntity.isValid(stack, 0);
            }
        });

        addPlayerInventory(playerInventory);
        addPlayerHotbar(playerInventory);
    }

    private void addPlayerInventory(Inventory playerInv) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(playerInv, 9 + (column + (row * 9)), 8 + (column * 18), 51 + (row * 18)));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInv) {
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(playerInv, column, 8 + (column * 18), 109));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.context, player, ModBlocks.GLASS_TANK);
    }

    public SimpleTankBlockEntity getBlockEntity() {
        return this.blockEntity;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        switch (id) {
            case 0 -> {this.inventory.setChanged(); return true;}
            default -> {
                return false;
            }
        }
    }

    @Override
    public void clicked(int slotIndex, int button, ClickType actionType, Player player) {
        ItemStack cursorStack = this.getCarried();
        if (slotIndex == 0) {
            Storage<FluidVariant> itemFluidStorage = ContainerItemContext.ofPlayerCursor(player, this).find(FluidStorage.ITEM);
            if (itemFluidStorage != null) {
                if (button == 0) {
                    // Left click is try add fluid into slot
                    itemFluidStorage.iterator().forEachRemaining(fluidVariantStorageView -> {
                        if (fluidVariantStorageView.getAmount() > 0.0f) {
                            long acceptedAmount = 0;
                            long transferredAmount = 0;
                            try(Transaction transaction = Transaction.openOuter()) {
                                acceptedAmount = this.blockEntity.getFluidStorage().insert(fluidVariantStorageView.getResource(), fluidVariantStorageView.getAmount(), transaction);
                                System.out.println(acceptedAmount);
                                if (acceptedAmount > 0.0f) {
                                    transferredAmount = itemFluidStorage.extract(fluidVariantStorageView.getResource(), acceptedAmount, transaction);
                                    System.out.println(transferredAmount);
                                    if (transferredAmount == acceptedAmount) {
                                        transaction.commit();
                                        this.inventory.setChanged();
                                        this.blockEntity.update();
                                    }
                                }
                            }
                        }
                    });
                } else if (button == 1 && this.blockEntity.getFluidStorage().getAmount() > 0.0f) {
                    // Right click is try retreive fluid from slot
                    long acceptedAmount = 0;
                    long transferredAmount = 0;
                    try(Transaction transaction = Transaction.openOuter()) {
                        acceptedAmount = itemFluidStorage.insert(this.blockEntity.getFluidStorage().variant, FluidConstants.BUCKET, transaction);
                        System.out.println(acceptedAmount);
                        if (acceptedAmount > 0.0f) {
                            transferredAmount = this.blockEntity.getFluidStorage().extract(this.blockEntity.getFluidStorage().variant, acceptedAmount, transaction);
                            System.out.println(transferredAmount);
                            if (transferredAmount == acceptedAmount) {
                                transaction.commit();
                                this.inventory.setChanged();
                                this.blockEntity.update();
                            }
                        }
                    }
                }
            }
        } else {
            super.clicked(slotIndex, button, actionType, player);
        }
    }

}