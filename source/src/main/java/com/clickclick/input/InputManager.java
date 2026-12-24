package com.clickclick.input;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/**
 * Reads the current activation key and left/right mouse button states
 * through supported client APIs without intercepting normal input when inactive.
 */
public final class InputManager {
    private final KeybindManager keybindManager;

    public InputManager(KeybindManager keybindManager) {
        this.keybindManager = keybindManager;
    }

    public InputSnapshot read(MinecraftClient client) {
        if (client == null || client.getWindow() == null) {
            return InputSnapshot.EMPTY;
        }

        long windowHandle = client.getWindow().getHandle();
        boolean activationHeld = keybindManager.isActivationKeyHeld();
        boolean leftMouseHeld = GLFW.glfwGetMouseButton(windowHandle, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean rightMouseHeld = GLFW.glfwGetMouseButton(windowHandle, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;

        return new InputSnapshot(activationHeld, leftMouseHeld, rightMouseHeld);
    }

    public record InputSnapshot(boolean activationKeyHeld, boolean leftMouseHeld, boolean rightMouseHeld) {
        public static final InputSnapshot EMPTY = new InputSnapshot(false, false, false);

        public boolean isAnyControlHeld() {
            return activationKeyHeld || leftMouseHeld || rightMouseHeld;
        }
    }
}
