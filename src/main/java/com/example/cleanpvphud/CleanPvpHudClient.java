package com.example.cleanpvphud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;

import java.util.ArrayList;
import java.util.List;

public class CleanPvpHudClient implements ClientModInitializer {
    private static final List<KeyMapping> TOGGLES = new ArrayList<>();

    @Override
    public void onInitializeClient() {
        Category category = Category.register(
                net.minecraft.resources.Identifier.fromNamespaceAndPath(CleanPvpHudMod.MOD_ID, "hud"));

        bindToggle("showFps", category);
        bindToggle("showCps", category);
        bindToggle("showCoords", category);
        bindToggle("showDirection", category);
        bindToggle("showPing", category);
        bindToggle("showKeystrokes", category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (KeyMapping key : TOGGLES) {
                while (key.consumeClick()) {
                    HudToggleHandler.toggle(key.getName());
                }
            }
        });

        HudRenderCallback.EVENT.register(CleanHudRenderer::render);
    }

    private static void bindToggle(String field, Category category) {
        KeyMapping key = new KeyMapping("key.cleanpvphud.toggle." + field,
                com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
                com.mojang.blaze3d.platform.InputConstants.UNKNOWN.getValue(), category);
        KeyBindingHelper.registerKeyBinding(key);
        TOGGLES.add(key);
        HudToggleHandler.bind(field, key);
    }
}
