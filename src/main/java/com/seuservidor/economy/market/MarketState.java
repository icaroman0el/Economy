package com.seuservidor.economy.market;

import com.seuservidor.economy.EconomyMod;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class MarketState extends PersistentState {
    private static final String STATE_ID = EconomyMod.MOD_ID + "_market";
    private static final Type<MarketState> TYPE = new Type<>(MarketState::new, MarketState::fromNbt, null);

    private final List<MarketListing> listings = new ArrayList<>();
    private long nextListingId = 1L;

    public static MarketState get(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(TYPE, STATE_ID);
    }

    private static MarketState fromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        MarketState state = new MarketState();
        state.nextListingId = Math.max(1L, nbt.getLong("nextListingId"));
        NbtList listingData = nbt.getList("listings", NbtElement.COMPOUND_TYPE);
        for (int index = 0; index < listingData.size(); index++) {
            NbtCompound value = listingData.getCompound(index);
            try {
                Optional<ItemStack> stack = ItemStack.fromNbt(registryLookup, value.get("stack"));
                if (stack.isEmpty() || stack.get().isEmpty()) {
                    continue;
                }
                state.listings.add(new MarketListing(
                        value.getLong("id"),
                        UUID.fromString(value.getString("sellerUuid")),
                        value.getString("sellerName"),
                        stack.get(),
                        value.getLong("price"),
                        value.getLong("createdAt")
                ));
            } catch (Exception exception) {
                EconomyMod.LOGGER.warn("Ignoring invalid market listing {}", index, exception);
            }
        }
        return state;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        nbt.putLong("nextListingId", nextListingId);
        NbtList listingData = new NbtList();
        for (MarketListing listing : listings) {
            NbtCompound value = new NbtCompound();
            value.putLong("id", listing.id());
            value.putString("sellerUuid", listing.sellerUuid().toString());
            value.putString("sellerName", listing.sellerName());
            value.put("stack", listing.stack().encode(registryLookup));
            value.putLong("price", listing.price());
            value.putLong("createdAt", listing.createdAt());
            listingData.add(value);
        }
        nbt.put("listings", listingData);
        return nbt;
    }

    public List<MarketListing> listings() {
        return listings.stream()
                .sorted(Comparator.comparingLong(MarketListing::createdAt))
                .toList();
    }

    public long countBySeller(UUID sellerUuid) {
        return listings.stream().filter(listing -> listing.sellerUuid().equals(sellerUuid)).count();
    }

    public MarketListing add(UUID sellerUuid, String sellerName, ItemStack stack, long price) {
        MarketListing listing = new MarketListing(nextListingId++, sellerUuid, sellerName, stack.copy(), price, System.currentTimeMillis());
        listings.add(listing);
        markDirty();
        return listing;
    }

    public Optional<MarketListing> find(long id) {
        return listings.stream().filter(listing -> listing.id() == id).findFirst();
    }

    public boolean remove(long id) {
        boolean removed = listings.removeIf(listing -> listing.id() == id);
        if (removed) {
            markDirty();
        }
        return removed;
    }
}
