package com.seuservidor.economy.gui;

import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.keys.CrateDefinition;
import com.seuservidor.economy.keys.CrateOpenResult;
import com.seuservidor.economy.keys.CrateReward;
import com.seuservidor.economy.util.ItemStackCodec;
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
import java.util.Map;

public final class CrateGui {
    private static final int ROWS = 3;
    private static final int SIZE = ROWS * 9;

    private CrateGui() {
    }

    public static void open(ServerPlayerEntity player) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inventory, ignored) -> new Handler(syncId, player),
                Text.literal("Crates")
        ));
    }

    private static final class Handler extends GenericContainerScreenHandler {
        private final ServerPlayerEntity player;
        private final SimpleInventory inventory;
        private final List<CrateDefinition> crates;

        private Handler(int syncId, ServerPlayerEntity player) {
            this(syncId, player, new SimpleInventory(SIZE), new ArrayList<>(EconomyMod.getCrates(player.getServer()).crates()));
        }

        private Handler(int syncId, ServerPlayerEntity player, SimpleInventory inventory, List<CrateDefinition> crates) {
            super(ScreenHandlerType.GENERIC_9X3, syncId, player.getInventory(), inventory, ROWS);
            this.player = player;
            this.inventory = inventory;
            this.crates = crates;
            refresh();
        }

        @Override
        public void onSlotClick(int slotIndex, int button, SlotActionType actionType, net.minecraft.entity.player.PlayerEntity playerEntity) {
            if (slotIndex >= 0 && slotIndex < SIZE) {
                openCrate(slotIndex);
                return;
            }
            super.onSlotClick(slotIndex, button, actionType, playerEntity);
        }

        @Override
        public ItemStack quickMove(net.minecraft.entity.player.PlayerEntity player, int slot) {
            return ItemStack.EMPTY;
        }

        private void openCrate(int slotIndex) {
            if (slotIndex >= crates.size()) {
                return;
            }
            CrateDefinition crate = crates.get(slotIndex);
            CrateOpenResult result = EconomyMod.getCrates(player.getServer()).open(player, crate);
            if (!result.success()) {
                player.sendMessage(Texts.message(result.messageKey(), Map.of("id", crate.id(), "key", crate.keyId())), false);
            } else {
                player.sendMessage(Texts.message("crate.opened", Map.of(
                        "crate", crate.title(),
                        "reward", result.reward().title()
                )), false);
            }
            refresh();
        }

        private void refresh() {
            inventory.clear();
            for (int slot = 0; slot < crates.size() && slot < SIZE; slot++) {
                CrateDefinition crate = crates.get(slot);
                int keys = EconomyMod.getKeys(player.getServer()).get(player.getUuid(), crate.keyId());
                List<Text> lore = new ArrayList<>();
                lore.add(GuiItems.line("Key: " + crate.keyId() + " x" + keys, keys > 0 ? Formatting.GREEN : Formatting.RED));
                lore.add(GuiItems.line("Click to open", Formatting.YELLOW));
                lore.add(GuiItems.line("Rewards:", Formatting.GOLD));
                for (CrateReward reward : crate.rewards()) {
                    lore.add(GuiItems.line("- " + reward.title() + " (" + reward.weight() + ")", Formatting.GRAY));
                }
                inventory.setStack(slot, GuiItems.button(iconFor(crate), crate.title(), lore, keys > 0));
            }
            sendContentUpdates();
        }

        private Item iconFor(CrateDefinition crate) {
            return ItemStackCodec.resolveItem(crate.iconItemId())
                    .or(() -> ItemStackCodec.resolveItem(EconomyMod.keysConfig().defaultCrateIconItemId))
                    .orElse(Items.CHEST);
        }
    }
}
