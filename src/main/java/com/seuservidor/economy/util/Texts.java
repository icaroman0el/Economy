package com.seuservidor.economy.util;

import com.seuservidor.economy.EconomyMod;
import net.minecraft.text.Text;

import java.util.Map;

public final class Texts {
    private Texts() {
    }

    public static Text message(String key, Map<String, String> placeholders) {
        String value = EconomyMod.messagesConfig().get(key);
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            value = value.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        value = value.replace("{currency}", EconomyMod.economyConfig().currencyName);
        return Text.literal(value.replace('&', '§'));
    }

    public static Text message(String key) {
        return message(key, Map.of());
    }
}
