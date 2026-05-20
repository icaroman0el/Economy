package com.seuservidor.economy.config;

public final class ServicesConfig {
    public boolean enabled = true;
    public ServiceEntry healParty = new ServiceEntry(true, 50L, "cobblemon:potion", "Curar time");
    public ServiceEntry viewIvs = new ServiceEntry(true, 25L, "minecraft:spyglass", "Visualizar IVs");
    public ServiceEntry viewEvs = new ServiceEntry(true, 25L, "minecraft:compass", "Visualizar EVs");

    public static ServicesConfig defaults() {
        return new ServicesConfig();
    }

    public void sanitize() {
        healParty = sanitizeEntry(healParty, new ServiceEntry(true, 50L, "cobblemon:potion", "Curar time"));
        viewIvs = sanitizeEntry(viewIvs, new ServiceEntry(true, 25L, "minecraft:spyglass", "Visualizar IVs"));
        viewEvs = sanitizeEntry(viewEvs, new ServiceEntry(true, 25L, "minecraft:compass", "Visualizar EVs"));
    }

    private ServiceEntry sanitizeEntry(ServiceEntry entry, ServiceEntry fallback) {
        ServiceEntry current = entry == null ? fallback : entry;
        current.price = Math.max(0L, current.price);
        if (current.iconItemId == null || current.iconItemId.isBlank()) {
            current.iconItemId = fallback.iconItemId;
        }
        if (current.title == null || current.title.isBlank()) {
            current.title = fallback.title;
        }
        return current;
    }

    public static final class ServiceEntry {
        public boolean enabled;
        public long price;
        public String iconItemId;
        public String title;

        public ServiceEntry() {
        }

        private ServiceEntry(boolean enabled, long price, String iconItemId, String title) {
            this.enabled = enabled;
            this.price = price;
            this.iconItemId = iconItemId;
            this.title = title;
        }
    }
}
