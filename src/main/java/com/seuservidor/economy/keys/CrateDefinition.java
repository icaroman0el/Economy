package com.seuservidor.economy.keys;

import java.util.List;

public record CrateDefinition(String id, String title, String keyId, String iconItemId, List<CrateReward> rewards) {
}
