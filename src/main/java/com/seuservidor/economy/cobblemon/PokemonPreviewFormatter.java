package com.seuservidor.economy.cobblemon;

import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.PokemonStats;
import com.seuservidor.economy.config.PokemonDisplayConfig;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class PokemonPreviewFormatter {
    private static final List<Stats> DISPLAY_STATS = List.of(
            Stats.HP,
            Stats.ATTACK,
            Stats.DEFENCE,
            Stats.SPECIAL_ATTACK,
            Stats.SPECIAL_DEFENCE,
            Stats.SPEED
    );

    private PokemonPreviewFormatter() {
    }

    public static List<Text> format(Pokemon pokemon, PokemonDisplayConfig config) {
        List<Text> lines = new ArrayList<>();
        PokemonDisplayConfig.Fields fields = config.fields;

        String name = fields.species ? pokemon.getSpecies().getTranslatedName().getString() : "Pokemon";
        if (fields.shiny && pokemon.getShiny()) {
            name = "Shiny " + name;
        }
        if (fields.level) {
            name = name + " Lv." + pokemon.getLevel();
        }
        lines.add(Text.literal(name).formatted(pokemon.getShiny() ? Formatting.GOLD : Formatting.AQUA));

        if (fields.gender) {
            lines.add(field("Genero", titleCase(pokemon.getGender().asString())));
        }
        if (fields.form) {
            lines.add(field("Forma", friendlyName(pokemon.getForm().getName())));
        }
        if (fields.nature) {
            lines.add(field("Nature", translatedOrFriendly(pokemon.getEffectiveNature().getDisplayName())));
        }
        if (fields.ability) {
            lines.add(field("Habilidade", translatedOrFriendly(pokemon.getAbility().getDisplayName())));
        }
        if (fields.size) {
            lines.add(field("Tamanho", String.format(java.util.Locale.ROOT, "%.2fx", pokemon.getScaleModifier())));
        }
        if (fields.caughtBall && pokemon.getCaughtBall() != null) {
            lines.add(field("Poke Ball", pokemon.getCaughtBall().stack(1).getName()));
        }
        if (fields.ivs) {
            lines.add(field("IVs", compactStats(pokemon.getIvs())));
        }
        if (fields.evs) {
            lines.add(field("EVs", compactStats(pokemon.getEvs())));
        }

        return lines;
    }

    private static Text field(String label, String value) {
        return field(label, Text.literal(value == null || value.isBlank() ? "-" : value).formatted(Formatting.WHITE));
    }

    private static Text field(String label, Text value) {
        return Text.literal(label + ": ").formatted(Formatting.GRAY)
                .append(value.copy().formatted(Formatting.WHITE));
    }

    private static String compactStats(PokemonStats stats) {
        return "HP " + stats.getOrDefault(Stats.HP)
                + " / Atk " + stats.getOrDefault(Stats.ATTACK)
                + " / Def " + stats.getOrDefault(Stats.DEFENCE)
                + " / SpA " + stats.getOrDefault(Stats.SPECIAL_ATTACK)
                + " / SpD " + stats.getOrDefault(Stats.SPECIAL_DEFENCE)
                + " / Spe " + stats.getOrDefault(Stats.SPEED);
    }

    private static Text translatedOrFriendly(String value) {
        if (value == null || value.isBlank()) {
            return Text.literal("-");
        }
        if (value.startsWith("cobblemon.")) {
            return Text.translatable(value);
        }
        return Text.literal(friendlyName(value));
    }

    private static String friendlyName(String value) {
        if (value == null || value.isBlank()) {
            return "-";
        }

        String cleaned = value;
        if (cleaned.startsWith("cobblemon.")) {
            int lastDot = cleaned.lastIndexOf('.');
            cleaned = lastDot >= 0 ? cleaned.substring(lastDot + 1) : cleaned;
        } else if (cleaned.contains(":")) {
            cleaned = cleaned.substring(cleaned.indexOf(':') + 1);
        }
        return titleCase(cleaned);
    }

    private static String titleCase(String value) {
        if (value == null || value.isBlank()) {
            return "-";
        }

        String[] parts = value.toLowerCase(Locale.ROOT)
                .replace('-', '_')
                .split("_+");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                builder.append(part.substring(1));
            }
        }
        return builder.isEmpty() ? value : builder.toString();
    }
}
