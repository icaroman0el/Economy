package com.seuservidor.economy.gui;

import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.quest.QuestDefinition;
import com.seuservidor.economy.quest.QuestProgress;
import com.seuservidor.economy.quest.QuestResult;
import com.seuservidor.economy.quest.QuestReward;
import com.seuservidor.economy.shop.ShopEntry;
import com.seuservidor.economy.util.ItemStackCodec;
import com.seuservidor.economy.util.MoneyFormatter;
import com.seuservidor.economy.util.Texts;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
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

public final class QuestGui {
    private static final int ROWS = 3;
    private static final int SIZE = ROWS * 9;

    private QuestGui() {
    }

    public static void open(ServerPlayerEntity player) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inventory, ignored) -> new Handler(syncId, player),
                Text.literal("Quests")
        ));
    }

    private static final class Handler extends GenericContainerScreenHandler {
        private final ServerPlayerEntity player;
        private final SimpleInventory inventory;
        private final List<QuestDefinition> quests;

        private Handler(int syncId, ServerPlayerEntity player) {
            this(syncId, player, new SimpleInventory(SIZE), new ArrayList<>(EconomyMod.getQuests(player.getServer()).quests()));
        }

        private Handler(int syncId, ServerPlayerEntity player, SimpleInventory inventory, List<QuestDefinition> quests) {
            super(ScreenHandlerType.GENERIC_9X3, syncId, player.getInventory(), inventory, ROWS);
            this.player = player;
            this.inventory = inventory;
            this.quests = quests;
            refresh();
        }

        @Override
        public void onSlotClick(int slotIndex, int button, SlotActionType actionType, net.minecraft.entity.player.PlayerEntity playerEntity) {
            if (slotIndex >= 0 && slotIndex < SIZE) {
                handleQuestClick(slotIndex);
                return;
            }
            super.onSlotClick(slotIndex, button, actionType, playerEntity);
        }

        @Override
        public ItemStack quickMove(net.minecraft.entity.player.PlayerEntity player, int slot) {
            return ItemStack.EMPTY;
        }

        private void handleQuestClick(int slotIndex) {
            if (slotIndex >= quests.size()) {
                return;
            }
            QuestDefinition quest = quests.get(slotIndex);
            QuestResult result = EconomyMod.getQuests(player.getServer()).claim(player, quest);
            if (!result.success()) {
                player.sendMessage(Texts.message(result.messageKey(), java.util.Map.of("id", quest.id())), false);
            } else {
                player.sendMessage(Texts.message(result.messageKey(), java.util.Map.of(
                        "title", quest.title(),
                        "balance", MoneyFormatter.format(result.resultingBalance())
                )), false);
            }
            refresh();
        }

        private void refresh() {
            inventory.clear();
            for (int slot = 0; slot < quests.size() && slot < SIZE; slot++) {
                QuestDefinition quest = quests.get(slot);
                QuestProgress progress = EconomyMod.getQuests(player.getServer()).progress(player.getUuid(), quest);
                QuestReward reward = quest.reward();
                Item icon = iconFor(quest);
                String itemReward = reward != null && reward.hasItemReward()
                        ? reward.itemCount() + "x " + reward.itemId()
                        : "-";
                String coins = reward == null ? "0" : MoneyFormatter.format(Math.max(0L, reward.coins()));
                List<Text> lore = List.of(
                        GuiItems.line("Progress: " + progress.progress() + "/" + progress.goal(), progress.complete() ? Formatting.GREEN : Formatting.YELLOW),
                        GuiItems.line("Coins: " + coins + " " + EconomyMod.economyConfig().currencyName, Formatting.GOLD),
                        GuiItems.line("Items: " + itemReward, Formatting.AQUA),
                        GuiItems.line(progress.claimed() ? "Already claimed" : progress.complete() ? "Click to claim" : "Keep going", progress.claimed() ? Formatting.GRAY : Formatting.YELLOW)
                );
                inventory.setStack(slot, GuiItems.button(icon, quest.title(), lore, progress.complete() && !progress.claimed()));
            }
            sendContentUpdates();
        }

        private Item iconFor(QuestDefinition quest) {
            if ("SHOP_SELL".equalsIgnoreCase(quest.objectiveType())) {
                ShopEntry entry = EconomyMod.shopRegistry().get(quest.target()).orElse(null);
                if (entry != null) {
                    return ItemStackCodec.resolveItem(entry.itemId()).orElse(Items.PAPER);
                }
            }
            return Items.BOOK;
        }
    }
}
