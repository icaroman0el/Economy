package com.seuservidor.economy.gui;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public final class GuiItems {
    private GuiItems() {
    }

    public static ItemStack button(Item item, String title, List<Text> lore, boolean glint) {
        ItemStack stack = new ItemStack(item);
        applyNameAndLore(stack, title, lore, glint);
        return stack;
    }

    public static void applyNameAndLore(ItemStack stack, String title, List<Text> lore, boolean glint) {
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(title).formatted(Formatting.WHITE));
        stack.set(DataComponentTypes.LORE, new LoreComponent(lore));
        if (glint) {
            stack.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
        }
    }

    public static Text line(String text, Formatting formatting) {
        return Text.literal(text).formatted(formatting);
    }
}
