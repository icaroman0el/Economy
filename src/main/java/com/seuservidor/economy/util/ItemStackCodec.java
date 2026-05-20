package com.seuservidor.economy.util;

import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.Optional;

public final class ItemStackCodec {
    private ItemStackCodec() {
    }

    public static Optional<Item> resolveItem(String itemId) {
        Identifier identifier = Identifier.tryParse(itemId);
        if (identifier == null) {
            return Optional.empty();
        }
        return Registries.ITEM.getOrEmpty(identifier);
    }

    public static boolean hasSpace(PlayerInventory inventory, Item item, int quantity) {
        int remaining = quantity;
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack current = inventory.getStack(slot);
            if (current.isEmpty()) {
                remaining -= new ItemStack(item).getMaxCount();
            } else if (current.isOf(item)) {
                remaining -= Math.max(0, current.getMaxCount() - current.getCount());
            }
            if (remaining <= 0) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasSpaceForStack(PlayerInventory inventory, ItemStack stack) {
        int remaining = stack.getCount();
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack current = inventory.getStack(slot);
            if (current.isEmpty()) {
                remaining -= stack.getMaxCount();
            } else if (ItemStack.areItemsAndComponentsEqual(current, stack)) {
                remaining -= Math.max(0, current.getMaxCount() - current.getCount());
            }
            if (remaining <= 0) {
                return true;
            }
        }
        return false;
    }

    public static int count(PlayerInventory inventory, Item item) {
        int total = 0;
        for (int slot = 0; slot < inventory.size(); slot++) {
            ItemStack current = inventory.getStack(slot);
            if (current.isOf(item)) {
                total += current.getCount();
            }
        }
        return total;
    }

    public static int remove(PlayerInventory inventory, Item item, int quantity) {
        int remaining = quantity;
        int removed = 0;
        for (int slot = 0; slot < inventory.size() && remaining > 0; slot++) {
            ItemStack current = inventory.getStack(slot);
            if (!current.isOf(item)) {
                continue;
            }

            int toRemove = Math.min(remaining, current.getCount());
            current.decrement(toRemove);
            removed += toRemove;
            remaining -= toRemove;
            if (current.isEmpty()) {
                inventory.setStack(slot, ItemStack.EMPTY);
            }
        }
        return removed;
    }
}
