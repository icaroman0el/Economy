package com.seuservidor.economy.market;

import com.seuservidor.economy.api.EconomyService;
import com.seuservidor.economy.api.TransactionResult;
import com.seuservidor.economy.api.TransactionType;
import com.seuservidor.economy.config.MarketConfig;
import com.seuservidor.economy.util.ItemStackCodec;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.List;
import java.util.Optional;

public final class MarketService {
    private final EconomyService economyService;
    private final MarketConfig config;
    private final MarketState state;

    public MarketService(EconomyService economyService, MarketConfig config, MarketState state) {
        this.economyService = economyService;
        this.config = config;
        this.state = state;
    }

    public boolean enabled() {
        return config.enabled;
    }

    public List<MarketListing> listings() {
        return state.listings();
    }

    public Optional<MarketListing> find(long id) {
        return state.find(id);
    }

    public MarketResult sellHeldItem(ServerPlayerEntity seller, long price) {
        if (!enabled()) {
            return MarketResult.failure("market.disabled");
        }
        if (price <= 0 || price > config.maxListingPrice) {
            return MarketResult.failure("market.bad_price");
        }
        if (state.countBySeller(seller.getUuid()) >= config.maxListingsPerPlayer) {
            return MarketResult.failure("market.limit");
        }
        ItemStack held = seller.getMainHandStack();
        if (held.isEmpty()) {
            return MarketResult.failure("market.no_item");
        }
        if (config.listingFee > 0) {
            TransactionResult fee = economyService.withdraw(seller.getUuid(), seller.getName().getString(), config.listingFee, TransactionType.MARKET_FEE);
            if (!fee.success()) {
                return MarketResult.failure(fee.messageKey());
            }
        }

        ItemStack listed = held.copy();
        seller.getInventory().setStack(seller.getInventory().selectedSlot, ItemStack.EMPTY);
        seller.getInventory().markDirty();
        MarketListing listing = state.add(seller.getUuid(), seller.getName().getString(), listed, price);
        return MarketResult.success("market.listed", listing.id());
    }

    public MarketResult cancel(ServerPlayerEntity seller, long listingId) {
        MarketListing listing = state.find(listingId).orElse(null);
        if (listing == null) {
            return MarketResult.failure("market.unknown");
        }
        if (!listing.sellerUuid().equals(seller.getUuid())) {
            return MarketResult.failure("market.unknown");
        }
        if (!ItemStackCodec.hasSpaceForStack(seller.getInventory(), listing.stack())) {
            return MarketResult.failure("market.inventory_full");
        }
        if (!seller.getInventory().insertStack(listing.stack().copy())) {
            return MarketResult.failure("market.inventory_full");
        }
        state.remove(listingId);
        seller.getInventory().markDirty();
        return MarketResult.success("market.cancelled", listingId);
    }

    public MarketResult buy(ServerPlayerEntity buyer, long listingId) {
        MarketListing listing = state.find(listingId).orElse(null);
        if (listing == null) {
            return MarketResult.failure("market.unknown");
        }
        if (listing.sellerUuid().equals(buyer.getUuid())) {
            return MarketResult.failure("market.own_listing");
        }
        if (!ItemStackCodec.hasSpaceForStack(buyer.getInventory(), listing.stack())) {
            return MarketResult.failure("market.inventory_full");
        }

        TransactionResult withdraw = economyService.withdraw(buyer.getUuid(), buyer.getName().getString(), listing.price(), TransactionType.MARKET_BUY);
        if (!withdraw.success()) {
            return MarketResult.failure(withdraw.messageKey());
        }
        TransactionResult deposit = economyService.deposit(listing.sellerUuid(), listing.sellerName(), listing.price(), TransactionType.MARKET_SELL);
        if (!deposit.success()) {
            economyService.deposit(buyer.getUuid(), buyer.getName().getString(), listing.price(), TransactionType.MARKET_SELL);
            return MarketResult.failure(deposit.messageKey());
        }
        if (!buyer.getInventory().insertStack(listing.stack().copy())) {
            economyService.deposit(buyer.getUuid(), buyer.getName().getString(), listing.price(), TransactionType.MARKET_SELL);
            economyService.withdraw(listing.sellerUuid(), listing.sellerName(), listing.price(), TransactionType.MARKET_BUY);
            return MarketResult.failure("market.inventory_full");
        }

        state.remove(listingId);
        buyer.getInventory().markDirty();
        return MarketResult.success("market.bought", listingId);
    }
}
