package com.seuservidor.economy.gui;

import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.keys.CrateDefinition;
import com.seuservidor.economy.keys.CrateOpenResult;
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
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class KeyGui {
    private static final int ROWS = 3;
    private static final int SIZE = ROWS * 9;

    private KeyGui() {
    }

    public static void open(ServerPlayerEntity player) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inventory, ignored) -> new Handler(syncId, player),
                Text.literal("Keyring")
        ));
    }

    private static final class Handler extends GenericContainerScreenHandler {
        private final ServerPlayerEntity player;
        private final SimpleInventory inventory;
        private final List<String> keyIds;

        private Handler(int syncId, ServerPlayerEntity player) {
            this(syncId, player, new SimpleInventory(SIZE), sortedKeys(player));
        }

        private Handler(int syncId, ServerPlayerEntity player, SimpleInventory inventory, List<String> keyIds) {
            super(ScreenHandlerType.GENERIC_9X3, syncId, player.getInventory(), inventory, ROWS);
            this.player = player;
            this.inventory = inventory;
            this.keyIds = keyIds;
            refresh();
        }

        @Override
        public void onSlotClick(int slotIndex, int button, SlotActionType actionType, net.minecraft.entity.player.PlayerEntity playerEntity) {
            if (slotIndex >= 0 && slotIndex < SIZE) {
                openFirstMatchingCrate(slotIndex);
                return;
            }
            super.onSlotClick(slotIndex, button, actionType, playerEntity);
        }

        @Override
        public ItemStack quickMove(net.minecraft.entity.player.PlayerEntity player, int slot) {
            return ItemStack.EMPTY;
        }

        private void openFirstMatchingCrate(int slotIndex) {
            if (slotIndex >= keyIds.size()) {
                return;
            }
            String keyId = keyIds.get(slotIndex);
            CrateDefinition crate = EconomyMod.getCrates(player.getServer()).crates().stream()
                    .filter(candidate -> candidate.keyId().equals(keyId))
                    .findFirst()
                    .orElse(null);
            if (crate == null) {
                return;
            }

            CrateOpenResult result = EconomyMod.getCrates(player.getServer()).open(player, crate);
            if (!result.success()) {
                player.sendMessage(Texts.message(result.messageKey(), Map.of("id", crate.id(), "key", crate.keyId())), false);
            } else {
                player.sendMessage(Texts.message("crate.opened", Map.of(
                        "crate", crate.title(),
                        "reward", result.reward().title()
                )), false);
            }

            keyIds.clear();
            keyIds.addAll(sortedKeys(player));
            refresh();
        }

        private void refresh() {
            inventory.clear();
            if (keyIds.isEmpty()) {
                inventory.setStack(13, GuiItems.button(resolveIcon(EconomyMod.keysConfig().emptyKeyringIconItemId, Items.BARRIER), "No keys", List.of(
                        GuiItems.line("Complete quests or ask an admin", Formatting.GRAY)
                ), false));
                sendContentUpdates();
                return;
            }

            for (int slot = 0; slot < keyIds.size() && slot < SIZE; slot++) {
                String keyId = keyIds.get(slot);
                int amount = EconomyMod.getKeys(player.getServer()).get(player.getUuid(), keyId);
                List<String> crateNames = EconomyMod.getCrates(player.getServer()).crates().stream()
                        .filter(crate -> crate.keyId().equals(keyId))
                        .map(CrateDefinition::title)
                        .toList();
                List<Text> lore = new ArrayList<>();
                lore.add(GuiItems.line("Amount: " + amount, amount > 0 ? Formatting.GREEN : Formatting.RED));
                lore.add(GuiItems.line("Crates: " + (crateNames.isEmpty() ? "-" : String.join(", ", crateNames)), Formatting.GOLD));
                lore.add(GuiItems.line("Click to open matching crate", Formatting.YELLOW));
                inventory.setStack(slot, GuiItems.button(resolveIcon(iconForKey(keyId), Items.TRIPWIRE_HOOK), keyId + " key", lore, amount > 0));
            }
            sendContentUpdates();
        }

        private String iconForKey(String keyId) {
            return EconomyMod.getCrates(player.getServer()).crates().stream()
                    .filter(crate -> crate.keyId().equals(keyId))
                    .map(CrateDefinition::iconItemId)
                    .filter(icon -> icon != null && !icon.isBlank())
                    .findFirst()
                    .orElse(EconomyMod.keysConfig().defaultKeyIconItemId);
        }

        private Item resolveIcon(String itemId, Item fallback) {
            return ItemStackCodec.resolveItem(itemId)
                    .or(() -> ItemStackCodec.resolveItem(EconomyMod.keysConfig().defaultKeyIconItemId))
                    .orElse(fallback);
        }
    }

    private static List<String> sortedKeys(ServerPlayerEntity player) {
        return EconomyMod.getKeys(player.getServer()).keys(player.getUuid()).entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .map(Map.Entry::getKey)
                .sorted(Comparator.naturalOrder())
                .toList();
    }
}
