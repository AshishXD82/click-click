package com.clickclick.input;

import com.clickclick.ClickClickClient;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Registers the single player-configurable activation key in Minecraft's native
 * Options -> Controls -> Key Binds menu. No custom key-selection UI is created.
 */
public final class KeybindManager {
    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(ClickClickClient.MOD_ID, "main"));

    private KeyBinding activationKey;

    public void register() {
        if (this.activationKey != null) {
            return;
        }
        this.activationKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.clickclick.activate",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                CATEGORY
        ));
    }

    public KeyBinding getActivationKey() {
        return activationKey;
    }

    public boolean isActivationKeyHeld() {
        return activationKey != null && activationKey.isPressed();
    }

    public void clearPressedState() {
        if (activationKey != null) {
            activationKey.setPressed(false);
        }
    }
}
