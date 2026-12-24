package com.clickclick.input;

import com.clickclick.config.ModConfig;

/**
 * Combines activation key and mouse button states into LEFT, RIGHT, or INACTIVE modes.
 * Enforces immediate stop on release and safe stop on simultaneous left+right press.
 */
public final class ActivationController {
    public enum Mode {
        INACTIVE,
        LEFT,
        RIGHT
    }

    private final ModConfig config;
    private Mode currentMode = Mode.INACTIVE;

    public ActivationController(ModConfig config) {
        this.config = config;
    }

    public Mode update(InputManager.InputSnapshot input, boolean safetyAllowed) {
        if (!safetyAllowed || input == null || !input.activationKeyHeld()) {
            this.currentMode = Mode.INACTIVE;
            return this.currentMode;
        }

        boolean left = input.leftMouseHeld();
        boolean right = input.rightMouseHeld();

        if (left && right) {
            // Safe policy: stop rather than issue ambiguous simultaneous input.
            this.currentMode = config.shouldStopOnSimultaneousMouseButtons() ? Mode.INACTIVE : this.currentMode;
        } else if (left) {
            this.currentMode = Mode.LEFT;
        } else if (right) {
            this.currentMode = Mode.RIGHT;
        } else {
            this.currentMode = Mode.INACTIVE;
        }

        return this.currentMode;
    }

    public Mode getCurrentMode() {
        return currentMode;
    }

    public void forceInactive() {
        this.currentMode = Mode.INACTIVE;
    }
}
