package com.seuservidor.economy.config;

public final class TeleportConfig {
    public boolean tpaEnabled = true;
    public int tpaRequestExpirySeconds = 60;
    public int tpaCooldownSeconds = 10;
    public long tpaPrice = 0L;
    public boolean tpaAllowCrossDimension = true;
    public boolean rtpEnabled = true;
    public int rtpCooldownSeconds = 36000;
    public int rtpMinRadius = 500;
    public int rtpMaxRadius = 5000;
    public int rtpMaxAttempts = 40;
    public boolean rtpUseWorldSpawnAsCenter = true;
    public boolean rtpOverworldOnly = true;
    public long rtpPrice = 0L;

    @Deprecated
    public boolean enabled = true;
    @Deprecated
    public int requestExpirySeconds = 60;
    @Deprecated
    public int cooldownSeconds = 10;
    @Deprecated
    public long price = 0L;
    @Deprecated
    public boolean allowCrossDimension = true;

    public static TeleportConfig defaults() {
        return new TeleportConfig();
    }

    public void sanitize() {
        tpaEnabled = tpaEnabled && enabled;
        if (tpaRequestExpirySeconds == 60 && requestExpirySeconds != 60) {
            tpaRequestExpirySeconds = requestExpirySeconds;
        }
        if (tpaCooldownSeconds == 10 && cooldownSeconds != 10) {
            tpaCooldownSeconds = cooldownSeconds;
        }
        if (tpaPrice == 0L && price > 0L) {
            tpaPrice = price;
        }
        tpaAllowCrossDimension = tpaAllowCrossDimension && allowCrossDimension;
        tpaRequestExpirySeconds = Math.max(5, tpaRequestExpirySeconds);
        tpaCooldownSeconds = Math.max(0, tpaCooldownSeconds);
        tpaPrice = Math.max(0L, tpaPrice);
        rtpCooldownSeconds = Math.max(0, rtpCooldownSeconds);
        rtpMinRadius = Math.max(0, rtpMinRadius);
        rtpMaxRadius = Math.max(rtpMinRadius + 1, rtpMaxRadius);
        rtpMaxAttempts = Math.max(1, rtpMaxAttempts);
        rtpPrice = Math.max(0L, rtpPrice);
    }
}
