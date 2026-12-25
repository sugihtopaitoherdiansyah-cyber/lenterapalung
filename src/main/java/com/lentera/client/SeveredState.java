package com.lentera.client;

import java.util.HashMap;
import java.util.Map;

public final class SeveredState {
    private static final Map<Integer, Integer> MASKS = new HashMap<>();

    public static void set(int entityId, int mask) {
        if (mask == 0) MASKS.remove(entityId);
        else MASKS.put(entityId, mask);
    }

    public static int get(int entityId) {
        return MASKS.getOrDefault(entityId, 0);
    }

    public static void clear() {
        MASKS.clear();
    }
}
