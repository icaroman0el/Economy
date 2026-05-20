package com.seuservidor.economy.gui;

import com.cobblemon.mod.common.item.PokemonItem;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.cobblemon.CobblemonIntegration;
import com.seuservidor.economy.cobblemon.PokemonMarketActions;
import com.seuservidor.economy.cobblemon.PokemonMarketListing;
import com.seuservidor.economy.cobblemon.PokemonMarketState;
import com.seuservidor.economy.util.MoneyFormatter;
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

public final class PokemonMarketGui {
    private static final int ROWS = 6;
    private static final int SIZE = ROWS * 9;
    private static final int PAGE_SIZE = 45;

    private PokemonMarketGui() {
    }

    public static void open(ServerPlayerEntity player) {
        open(player, 0);
    }

    private static void open(ServerPlayerEntity player, int page) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inventory, ignored) -> new Handler(syncId, player, page),
                Text.literal("Pokemon Market")
        ));
    }

    private static final class Handler extends GenericContainerScreenHandler {
        private final ServerPlayerEntity player;
        private final SimpleInventory inventory;
        private final int page;
        private List<PokemonMarketListing> listings = List.of();

        private Handler(int syncId, ServerPlayerEntity player, int page) {
            super(ScreenHandlerType.GENERIC_9X6, syncId, player.getInventory(), new SimpleInventory(SIZE), ROWS);
            this.player = player;
            this.inventory = (SimpleInventory) getSlot(0).inventory;
            this.page = Math.max(0, page);
            refresh();
        }

        @Override
        public void onSlotClick(int slotIndex, int button, SlotActionType actionType, net.minecraft.entity.player.PlayerEntity playerEntity) {
            if (slotIndex >= 0 && slotIndex < PAGE_SIZE) {
                int index = page * PAGE_SIZE + slotIndex;
                if (index >= listings.size()) {
                    return;
                }
                PokemonMarketListing listing = listings.get(index);
                if (actionType == SlotActionType.QUICK_MOVE || button == 1) {
                    CobblemonIntegration.pokemonMarketPreview(player, listing.id());
                } else if (listing.sellerUuid().equals(player.getUuid())) {
                    CobblemonIntegration.pokemonMarketCancel(player, listing.id());
                    refresh();
                } else {
                    CobblemonIntegration.pokemonMarketBuy(player, listing.id());
                    refresh();
                }
                return;
            }
            if (slotIndex == 45 && page > 0) {
                open(player, page - 1);
                return;
            }
            if (slotIndex == 53 && (page + 1) * PAGE_SIZE < listings.size()) {
                open(player, page + 1);
                return;
            }
            if (slotIndex >= 0 && slotIndex < SIZE) {
                return;
            }
            super.onSlotClick(slotIndex, button, actionType, playerEntity);
        }

        @Override
        public ItemStack quickMove(net.minecraft.entity.player.PlayerEntity player, int slot) {
            return ItemStack.EMPTY;
        }

        private void refresh() {
            inventory.clear();
            listings = new ArrayList<>(PokemonMarketState.get(player.getServer()).listings());
            if (listings.isEmpty()) {
                inventory.setStack(22, GuiItems.button(Items.BARRIER, "No Pokemon listings", List.of(
                        GuiItems.line("Use /pmarket sell <slot> <price>", Formatting.GRAY)
                ), false));
                sendContentUpdates();
                return;
            }

            int start = page * PAGE_SIZE;
            for (int slot = 0; slot < PAGE_SIZE; slot++) {
                int index = start + slot;
                if (index >= listings.size()) {
                    break;
                }
                PokemonMarketListing listing = listings.get(index);
                inventory.setStack(slot, listingIcon(listing));
            }

            if (page > 0) {
                inventory.setStack(45, GuiItems.button(Items.ARROW, "Previous Page", List.of(GuiItems.line("Page " + page, Formatting.YELLOW)), false));
            }
            if ((page + 1) * PAGE_SIZE < listings.size()) {
                inventory.setStack(53, GuiItems.button(Items.ARROW, "Next Page", List.of(GuiItems.line("Page " + (page + 2), Formatting.YELLOW)), false));
            }
            inventory.setStack(49, GuiItems.button(Items.BOOK, "Pokemon Market", List.of(
                    GuiItems.line("Left click: buy/cancel", Formatting.YELLOW),
                    GuiItems.line("Right click or shift-click: preview", Formatting.AQUA),
                    GuiItems.line("Listings: " + listings.size(), Formatting.GRAY)
            ), false));
            sendContentUpdates();
        }

        private ItemStack listingIcon(PokemonMarketListing listing) {
            List<Text> lore = new ArrayList<>();
            lore.add(GuiItems.line("Price: " + MoneyFormatter.format(listing.price()) + " " + EconomyMod.economyConfig().currencyName, Formatting.GOLD));
            lore.add(GuiItems.line("Seller: " + listing.sellerName(), Formatting.GRAY));
            lore.add(GuiItems.line("Listing #" + listing.id(), Formatting.DARK_GRAY));
            lore.add(GuiItems.line("Right click: preview", Formatting.AQUA));
            lore.add(GuiItems.line(listing.sellerUuid().equals(player.getUuid()) ? "Left click: cancel" : "Left click: buy", Formatting.YELLOW));
            String title = (listing.shiny() ? "Shiny " : "") + listing.speciesName() + " Lv." + listing.level();
            Pokemon pokemon = PokemonMarketActions.deserialize(player, listing);
            if (pokemon != null) {
                ItemStack stack = PokemonItem.from(pokemon);
                GuiItems.applyNameAndLore(stack, title, lore, listing.shiny());
                return stack;
            }
            return GuiItems.button(listing.shiny() ? Items.NETHER_STAR : Items.PAPER, title, lore, listing.shiny());
        }
    }
}
