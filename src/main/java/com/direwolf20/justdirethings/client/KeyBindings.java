package com.direwolf20.justdirethings.client;

import com.direwolf20.justdirethings.JustDireThings;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class KeyBindings {
    private static final Logger LOGGER = LoggerFactory.getLogger(KeyBindings.class);

    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(JustDireThings.MODID, "category"));

    private static final List<KeyMapping> keyMappings = new ArrayList<>();

    public static KeyMapping toggleTool = createBinding("toggle_tool", InputConstants.KEY_V);
    public static KeyMapping toolUI = createBinding("toolUI", InputConstants.UNKNOWN.getValue());

    private static KeyMapping createBinding(String name, int key) {
        KeyMapping keyBinding = new KeyMapping(getKey(name), InputConstants.Type.KEYBOARD, key, CATEGORY);
        keyMappings.add(keyBinding);
        return keyBinding;
    }

    public static void registerKeyMappings() {
        LOGGER.debug("Registering {} keybindings for {}", keyMappings.size(), JustDireThings.MODID);
        for (KeyMapping mapping : keyMappings) {
            KeyMappingHelper.registerKeyMapping(mapping);
        }
    }

    private static String getKey(String name) {
        return String.join(".", JustDireThings.MODID, "key", name);
    }
}
