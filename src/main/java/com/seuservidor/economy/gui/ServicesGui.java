package com.seuservidor.economy.gui;

import com.cobblemon.mod.common.pokemon.Pokemon;
import com.seuservidor.economy.EconomyMod;
import com.seuservidor.economy.cobblemon.PokemonServiceActions;
import com.seuservidor.economy.config.ServicesConfig;
import com.seuservidor.economy.util.ItemStackCodec;
import com.seuservidor.economy.util.MoneyFormatter;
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

public final class ServicesGui {
    private static final int ROWS = 3;
    private static final int SIZE = ROWS * 9;

    public enum Mode {
        IVS,
        EVS
    }

    private ServicesGui() {
    }

    public static void open(ServerPlayerEntity player) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inventory, ignored) -> new MainHandler(syncId, player),
                Text.literal("Pokemon Services")
        ));
    }

    public static void openPokemonSelect(ServerPlayerEntity player, Mode mode) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inventory, ignored) -> new PokemonSelectHandler(syncId, player, mode),
                Text.literal(mode == Mode.IVS ? "Select Pokemon - IVs" : "Select Pokemon - EVs")
        ));
    }

    private static final class MainHandler extends GenericContainerScreenHandler {
        private final ServerPlayerEntity player;
        private final SimpleInventory inventory;

        private MainHandler(int syncId, ServerPlayerEntity player) {
            super(ScreenHandlerType.GENERIC_9X3, syncId, player.getInventory(), new SimpleInventory(SIZE), ROWS);
            this.player = player;
            this.inventory = (SimpleInventory) getSlot(0).inventory;
            refresh();
        }

        @Override
        public void onSlotClick(int slotIndex, int button, SlotActionType actionType, net.minecraft.entity.player.PlayerEntity playerEntity) {
            if (slotIndex >= 0 && slotIndex < SIZE) {
                if (slotIndex == 11) {
                    PokemonServiceActions.healParty(player);
                    refresh();
                } else if (slotIndex == 13) {
                    openPokemonSelect(player, Mode.IVS);
                } else if (slotIndex == 15) {
                    openPokemonSelect(player, Mode.EVS);
                }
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
            inventory.setStack(11, serviceButton(EconomyMod.servicesConfig().healParty, "Heal Party", List.of("Restores every Pokemon in your party.")));
            inventory.setStack(13, serviceButton(EconomyMod.servicesConfig().viewIvs, "View IVs", List.of("Choose one party Pokemon.", "Stats are sent in chat.")));
            inventory.setStack(15, serviceButton(EconomyMod.servicesConfig().viewEvs, "View EVs", List.of("Choose one party Pokemon.", "Stats are sent in chat.")));
            sendContentUpdates();
        }
    }

    private static final class PokemonSelectHandler extends GenericContainerScreenHandler {
        private final ServerPlayerEntity player;
        private final SimpleInventory inventory;
        private final Mode mode;

        private PokemonSelectHandler(int syncId, ServerPlayerEntity player, Mode mode) {
            super(ScreenHandlerType.GENERIC_9X3, syncId, player.getInventory(), new SimpleInventory(SIZE), ROWS);
            this.player = player;
            this.inventory = (SimpleInventory) getSlot(0).inventory;
            this.mode = mode;
            refresh();
        }

        @Override
        public void onSlotClick(int slotIndex, int button, SlotActionType actionType, net.minecraft.entity.player.PlayerEntity playerEntity) {
            if (slotIndex >= 10 && slotIndex <= 15) {
                int partySlot = slotIndex - 10;
                if (mode == Mode.IVS) {
                    PokemonServiceActions.viewIvs(player, partySlot);
                } else {
                    PokemonServiceActions.viewEvs(player, partySlot);
                }
                return;
            }
            if (slotIndex == 22) {
                open(player);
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
            ServicesConfig.ServiceEntry service = mode == Mode.IVS ? EconomyMod.servicesConfig().viewIvs : EconomyMod.servicesConfig().viewEvs;
            for (int slot = 0; slot < 6; slot++) {
                Pokemon pokemon = PokemonServiceActions.partyPokemon(player, slot);
                ItemStack button;
                if (pokemon == null) {
                    button = GuiItems.button(Items.GRAY_STAINED_GLASS_PANE, "Empty Slot", List.of(GuiItems.line("No Pokemon here.", Formatting.GRAY)), false);
                } else {
                    List<Text> lore = new ArrayList<>();
                    lore.add(GuiItems.line("Level: " + pokemon.getLevel(), Formatting.GRAY));
                    lore.add(GuiItems.line("Price: " + MoneyFormatter.format(service.price) + " " + EconomyMod.economyConfig().currencyName, Formatting.GOLD));
                    lore.add(GuiItems.line("Click to view.", Formatting.YELLOW));
                    button = GuiItems.button(Items.PAPER, pokemon.getSpecies().getTranslatedName().getString(), lore, pokemon.getShiny());
                }
                inventory.setStack(10 + slot, button);
            }
            inventory.setStack(22, GuiItems.button(Items.ARROW, "Back", List.of(GuiItems.line("Return to services.", Formatting.YELLOW)), false));
            sendContentUpdates();
        }
    }

    private static ItemStack serviceButton(ServicesConfig.ServiceEntry service, String fallbackTitle, List<String> description) {
        boolean enabled = service != null && service.enabled;
        Item item = enabled ? ItemStackCodec.resolveItem(service.iconItemId).orElse(Items.BARRIER) : Items.BARRIER;
        String title = service != null && service.title != null && !service.title.isBlank() ? service.title : fallbackTitle;
        List<Text> lore = new ArrayList<>();
        if (!enabled) {
            lore.add(GuiItems.line("Disabled in config.", Formatting.RED));
        } else {
            lore.add(GuiItems.line("Price: " + MoneyFormatter.format(service.price) + " " + EconomyMod.economyConfig().currencyName, Formatting.GOLD));
        }
        for (String line : description) {
            lore.add(GuiItems.line(line, Formatting.GRAY));
        }
        return GuiItems.button(item, title, lore, enabled);
    }
}
