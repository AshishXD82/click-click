package com.clickclick.safety;

import com.clickclick.config.ModConfig;
import com.clickclick.input.InputManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

/**
 * Enforces all safety stop conditions:
 * - Window focus loss
 * - Any open GUI screen
 * - World unload, world change, or disconnect
 * - Latched emergency stop until controls are fully released
 * - Permitted local single-player testing boundary
 */
public final class SafetyController {
    private final ModConfig config;
    private boolean emergencyStopped = false;
    private ClientWorld lastWorld = null;

    public SafetyController(ModConfig config) {
        this.config = config;
    }

    public boolean evaluate(MinecraftClient client, InputManager.InputSnapshot input) {
        if (client == null || client.world == null || client.player == null) {
            onWorldUnloadOrDisconnect();
            return false;
        }

        if (lastWorld != null && lastWorld != client.world) {
            onWorldUnloadOrDisconnect();
            lastWorld = client.world;
            return false;
        }
        lastWorld = client.world;

        if (!client.isWindowFocused()) {
            return false;
        }

        if (client.currentScreen != null) {
            return false;
        }

        if (emergencyStopped) {
            if (input == null || !input.isAnyControlHeld()) {
                emergencyStopped = false;
            }
            return false;
        }

        return true;
    }

    /**
     * Variable-rate testing is strictly scoped to permitted local single-player contexts.
     * On remote multiplayer servers, automated gameplay input is never issued.
     */
    public boolean isPermittedLocalContext(MinecraftClient client) {
        if (client == null || client.world == null || client.player == null) {
            return false;
        }
        if (config.isLocalSingleplayerOnly()) {
            return client.isInSingleplayer() && client.getServer() != null;
        }
        return client.isInSingleplayer();
    }

    public void triggerEmergencyStop() {
        this.emergencyStopped = true;
    }

    public void onWorldUnloadOrDisconnect() {
        this.lastWorld = null;
        this.emergencyStopped = false;
    }

    public boolean isEmergencyStopped() {
        return emergencyStopped;
    }
}
