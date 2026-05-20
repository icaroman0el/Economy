package com.seuservidor.economy.gui;

import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.market.MarketListing;
import com.seuservidor.economy.market.MarketResult;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class MarketGui {
    private static final int ROWS = 6;
    private static final int SIZE = ROWS * 9;

    private MarketGui() {
    }

    public static void open(ServerPlayerEntity player) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inventory, ignored) -> new Handler(syncId, player),
                Text.literal("Player Market")
        ));
    }

    private static final class Handler extends GenericContainerScreenHandler {
        private final ServerPlayerEntity player;
        private final SimpleInventory inventory;
        private List<MarketListing> listings;

        private Handler(int syncId, ServerPlayerEntity player) {
            this(syncId, player, new SimpleInventory(SIZE));
        }

        private Handler(int syncId, ServerPlayerEntity player, SimpleInventory inventory) {
            super(ScreenHandlerType.GENERIC_9X6, syncId, player.getInventory(), inventory, ROWS);
            this.player = player;
            this.inventory = inventory;
            refresh();
        }

        @Override
        public void onSlotClick(int slotIndex, int button, SlotActionType actionType, net.minecraft.entity.player.PlayerEntity playerEntity) {
            if (slotIndex >= 0 && slotIndex < SIZE) {
                handleMarketClick(slotIndex);
                return;
            }
            super.onSlotClick(slotIndex, button, actionType, playerEntity);
        }

        @Override
        public ItemStack quickMove(net.minecraft.entity.player.PlayerEntity player, int slot) {
            return ItemStack.EMPTY;
        }

        private void handleMarketClick(int slotIndex) {
            if (slotIndex >= listings.size()) {
                return;
            }
            MarketListing listing = listings.get(slotIndex);
            MarketResult result = listing.sellerUuid().equals(player.getUuid())
                    ? EconomyMod.getMarket(player.getServer()).cancel(player, listing.id())
                    : EconomyMod.getMarket(player.getServer()).buy(player, listing.id());
            if (!result.success()) {
                player.sendMessage(Texts.message(result.messageKey(), Map.of("id", Long.toString(listing.id()))), false);
            } else if (listing.sellerUuid().equals(player.getUuid())) {
                player.sendMessage(Texts.message("market.cancelled", Map.of("id", Long.toString(listing.id()))), false);
            } else {
                player.sendMessage(Texts.message("market.bought", Map.of(
                        "item", listing.stack().getName().getString() + " x" + listing.stack().getCount(),
                        "price", MoneyFormatter.format(listing.price())
                )), false);
            }
            refresh();
        }

        private void refresh() {
            inventory.clear();
            listings = new ArrayList<>(EconomyMod.getMarket(player.getServer()).listings());
            if (listings.isEmpty()) {
                inventory.setStack(22, GuiItems.button(Items.BARRIER, "No listings", List.of(
                        GuiItems.line("Hold an item and use /market sell <price>", Formatting.GRAY)
                ), false));
                sendContentUpdates();
                return;
            }
            for (int slot = 0; slot < listings.size() && slot < SIZE; slot++) {
                MarketListing listing = listings.get(slot);
                ItemStack icon = listing.stack().copy();
                List<Text> lore = List.of(
                        GuiItems.line("Price: " + listing.price() + " " + EconomyMod.economyConfig().currencyName, Formatting.GOLD),
                        GuiItems.line("Seller: " + listing.sellerName(), Formatting.GRAY),
                        GuiItems.line("Listing #" + listing.id(), Formatting.DARK_GRAY),
                        GuiItems.line(listing.sellerUuid().equals(player.getUuid()) ? "Click to cancel" : "Click to buy", Formatting.YELLOW)
                );
                icon.setCount(Math.min(icon.getCount(), icon.getMaxCount()));
                GuiItems.applyNameAndLore(icon, listing.stack().getName().getString(), lore, false);
                inventory.setStack(slot, icon);
            }
            sendContentUpdates();
        }
    }
}
