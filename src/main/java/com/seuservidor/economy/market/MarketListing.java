package com.seuservidor.economy.market;

import net.minecraft.item.ItemStack;

import java.util.UUID;

public record MarketListing(long id, UUID sellerUuid, String sellerName, ItemStack stack, long price, long createdAt) {
}
