package com.seuservidor.economy.shop;

import com.seuservidor.economy.api.EconomyService;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.api.TransactionType;
import com.seuservidor.economy.util.ItemStackCodec;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ShopService {
    private final EconomyService economyService;
    private final ShopRegistry shopRegistry;

    public ShopService(EconomyService economyService, ShopRegistry shopRegistry) {
        this.economyService = economyService;
        this.shopRegistry = shopRegistry;
    }

    public ShopPurchaseResult buy(ServerPlayerEntity player, ShopEntry entry, int quantity) {
        if (!entry.canBuy()) {
            return ShopPurchaseResult.failure("shop.buy_disabled", 0L, 0L);
        }
        if (quantity < 1 || quantity > shopRegistry.maxTransactionQuantity()) {
            return ShopPurchaseResult.failure("error.invalid_amount", 0L, 0L);
        }

        Item item = ItemStackCodec.resolveItem(entry.itemId()).orElse(null);
        if (item == null) {
            return ShopPurchaseResult.failure("shop.invalid_item", 0L, 0L);
        }

        long price = multiplyPrice(entry.buyPrice(), quantity);
        if (price < 0) {
            return ShopPurchaseResult.failure("error.overflow", 0L, economyService.getBalance(player.getUuid(), player.getName().getString()));
        }
        if (!ItemStackCodec.hasSpace(player.getInventory(), item, quantity)) {
            return ShopPurchaseResult.failure("shop.inventory_full", price, economyService.getBalance(player.getUuid(), player.getName().getString()));
        }

        TransactionResult withdraw = economyService.withdraw(player.getUuid(), player.getName().getString(), price, TransactionType.SHOP_BUY);
        if (!withdraw.success()) {
            return ShopPurchaseResult.failure(withdraw.messageKey(), price, withdraw.resultingBalance());
        }

        ItemStack stack = new ItemStack(item, quantity);
        if (!player.getInventory().insertStack(stack)) {
            economyService.deposit(player.getUuid(), player.getName().getString(), price, TransactionType.SHOP_SELL);
            return ShopPurchaseResult.failure("shop.inventory_full", price, economyService.getBalance(player.getUuid(), player.getName().getString()));
        }

        player.getInventory().markDirty();
        return ShopPurchaseResult.success("shop.buy_success", price, withdraw.resultingBalance());
    }

    public ShopPurchaseResult sell(ServerPlayerEntity player, ShopEntry entry, int quantity) {
        if (!entry.canSell()) {
            return ShopPurchaseResult.failure("shop.sell_disabled", 0L, 0L);
        }
        if (quantity < 1 || quantity > shopRegistry.maxTransactionQuantity()) {
            return ShopPurchaseResult.failure("error.invalid_amount", 0L, 0L);
        }

        Item item = ItemStackCodec.resolveItem(entry.itemId()).orElse(null);
        if (item == null) {
            return ShopPurchaseResult.failure("shop.invalid_item", 0L, 0L);
        }
        if (ItemStackCodec.count(player.getInventory(), item) < quantity) {
            return ShopPurchaseResult.failure("shop.not_enough_items", 0L, economyService.getBalance(player.getUuid(), player.getName().getString()));
        }

        long price = multiplyPrice(entry.sellPrice(), quantity);
        if (price < 0) {
            return ShopPurchaseResult.failure("error.overflow", 0L, economyService.getBalance(player.getUuid(), player.getName().getString()));
        }

        TransactionResult deposit = economyService.deposit(player.getUuid(), player.getName().getString(), price, TransactionType.SHOP_SELL);
        if (!deposit.success()) {
            return ShopPurchaseResult.failure(deposit.messageKey(), price, deposit.resultingBalance());
        }

        int removed = ItemStackCodec.remove(player.getInventory(), item, quantity);
        if (removed != quantity) {
            economyService.withdraw(player.getUuid(), player.getName().getString(), price, TransactionType.SHOP_BUY);
            return ShopPurchaseResult.failure("shop.not_enough_items", price, economyService.getBalance(player.getUuid(), player.getName().getString()));
        }

        player.getInventory().markDirty();
        return ShopPurchaseResult.success("shop.sell_success", price, deposit.resultingBalance());
    }

    private long multiplyPrice(long unitPrice, int quantity) {
        if (unitPrice <= 0 || quantity <= 0 || Long.MAX_VALUE / unitPrice < quantity) {
            return -1L;
        }
        return unitPrice * quantity;
    }
}
