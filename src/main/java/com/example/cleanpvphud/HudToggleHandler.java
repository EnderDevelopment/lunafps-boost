package com.example.cleanpvphud;

import net.minecraft.client.KeyMapping;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public final class HudToggleHandler {
    private static final Map<String, KeyMapping> KEY_BY_FIELD = new HashMap<>();

    private HudToggleHandler() {
    }

    public static void bind(String configField, KeyMapping key) {
        KEY_BY_FIELD.put(configField, key);
    }

    public static void toggle(String keyName) {
        for (Map.Entry<String, KeyMapping> entry : KEY_BY_FIELD.entrySet()) {
            if (entry.getValue().getName().equals(keyName)) {
                flip(entry.getKey());
                return;
            }
        }
    }

    private static void flip(String field) {
        try {
            Field f = HudConfig.class.getDeclaredField(field);
            f.setAccessible(true);
            f.setBoolean(null, !f.getBoolean(null));
        } catch (ReflectiveOperationException e) {
            // Field names are compile-checked constants above; this cannot happen.
            throw new IllegalStateException("Unknown HUD toggle field: " + field, e);
        }
    }
}
