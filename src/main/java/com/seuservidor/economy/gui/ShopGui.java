package com.seuservidor.economy.gui;

import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.shop.ShopEntry;
import com.seuservidor.economy.shop.ShopPurchaseResult;
import com.seuservidor.economy.util.ItemStackCodec;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public final class ShopGui {
    private static final int ROWS = 3;
    private static final int SIZE = ROWS * 9;

    private ShopGui() {
    }

    public static void open(ServerPlayerEntity player) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inventory, ignored) -> new Handler(syncId, player),
                Text.literal("Market Listings")
        ));
    }

    private static final class Handler extends GenericContainerScreenHandler {
        private final ServerPlayerEntity player;
        private final SimpleInventory inventory;
        private final List<ShopEntry> entries;

        private Handler(int syncId, ServerPlayerEntity player) {
            this(syncId, player, new SimpleInventory(SIZE), validEntries());
        }

        private Handler(int syncId, ServerPlayerEntity player, SimpleInventory inventory, List<ShopEntry> entries) {
            super(ScreenHandlerType.GENERIC_9X3, syncId, player.getInventory(), inventory, ROWS);
            this.player = player;
            this.inventory = inventory;
            this.entries = entries;
            refresh();
        }

        @Override
        public void onSlotClick(int slotIndex, int button, SlotActionType actionType, net.minecraft.entity.player.PlayerEntity playerEntity) {
            if (slotIndex >= 0 && slotIndex < SIZE) {
                handleShopClick(slotIndex, button, actionType);
                return;
            }
            super.onSlotClick(slotIndex, button, actionType, playerEntity);
        }

        @Override
        public ItemStack quickMove(net.minecraft.entity.player.PlayerEntity player, int slot) {
            return ItemStack.EMPTY;
        }

        private void handleShopClick(int slotIndex, int button, SlotActionType actionType) {
            if (slotIndex >= entries.size()) {
                return;
            }

            ShopEntry entry = entries.get(slotIndex);
            boolean sell = actionType == SlotActionType.QUICK_MOVE;
            int quantity = button == 1 && !sell ? Math.min(16, EconomyMod.shopRegistry().maxTransactionQuantity()) : 1;
            ShopPurchaseResult result = sell
                    ? EconomyMod.getShop(player.getServer()).sell(player, entry, quantity)
                    : EconomyMod.getShop(player.getServer()).buy(player, entry, quantity);

            if (!result.success()) {
                player.sendMessage(Texts.message(result.messageKey(), java.util.Map.of("id", entry.id())), false);
            } else {
                Item item = ItemStackCodec.resolveItem(entry.itemId()).orElse(null);
                String itemName = item == null ? entry.itemId() : Registries.ITEM.getId(item).toString();
                player.sendMessage(Texts.message(result.messageKey(), java.util.Map.of(
                        "quantity", Integer.toString(quantity),
                        "item", itemName,
                        "price", MoneyFormatter.format(result.price()),
                        "balance", MoneyFormatter.format(result.resultingBalance())
                )), false);
                if (sell) {
                    EconomyMod.getQuests(player.getServer()).onShopSell(player, entry, quantity);
                }
            }
            refresh();
        }

        private void refresh() {
            inventory.clear();
            for (int slot = 0; slot < entries.size() && slot < SIZE; slot++) {
                ShopEntry entry = entries.get(slot);
                Item item = ItemStackCodec.resolveItem(entry.itemId()).orElse(null);
                if (item == null) {
                    continue;
                }
                List<Text> lore = List.of(
                        GuiItems.line("Buy: " + (entry.canBuy() ? entry.buyPrice() + " " + EconomyMod.economyConfig().currencyName : "-"), Formatting.GOLD),
                        GuiItems.line("Sell: " + (entry.canSell() ? entry.sellPrice() + " " + EconomyMod.economyConfig().currencyName : "-"), Formatting.GREEN),
                        GuiItems.line("Left click: buy 1", Formatting.YELLOW),
                        GuiItems.line("Right click: buy 16", Formatting.YELLOW),
                        GuiItems.line("Shift-click: sell 1", Formatting.GRAY)
                );
                inventory.setStack(slot, GuiItems.button(item, entry.id(), lore, false));
            }
            sendContentUpdates();
        }
    }

    private static List<ShopEntry> validEntries() {
        List<ShopEntry> entries = new ArrayList<>();
        for (ShopEntry entry : EconomyMod.shopRegistry().entries()) {
            if (ItemStackCodec.resolveItem(entry.itemId()).isPresent()) {
                entries.add(entry);
            }
        }
        return entries;
    }
}
