package com.seuservidor.economy.config;

public final class PokemonDisplayConfig {
    public boolean enabled = true;
    public long price = 0L;
    public int cooldownSeconds = 10;
    public String audience = "nearby";
    public double nearbyRadius = 48.0D;
    public Fields fields = new Fields();

    public static PokemonDisplayConfig defaults() {
        return new PokemonDisplayConfig();
    }

    public void sanitize() {
        price = Math.max(0L, price);
        cooldownSeconds = Math.max(0, cooldownSeconds);
        if (audience == null || audience.isBlank()) {
            audience = "nearby";
        }
        if (!audience.equalsIgnoreCase("self") && !audience.equalsIgnoreCase("nearby") && !audience.equalsIgnoreCase("global")) {
            audience = "nearby";
        }
        if (nearbyRadius < 1.0D) {
            nearbyRadius = 1.0D;
        }
        if (fields == null) {
            fields = new Fields();
        }
    }

    public static final class Fields {
        public boolean species = true;
        public boolean level = true;
        public boolean shiny = true;
        public boolean nature = true;
        public boolean ability = true;
        public boolean gender = true;
        public boolean form = true;
        public boolean ivs = false;
        public boolean evs = false;
        public boolean size = true;
        public boolean caughtBall = true;
    }
}
