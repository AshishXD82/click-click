package com.clickclick;

import com.clickclick.config.ModConfig;
import com.clickclick.input.ActivationController;
import com.clickclick.input.InputManager;
import com.clickclick.input.KeybindManager;
import com.clickclick.safety.SafetyController;
import com.clickclick.testing.LocalTestController;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entry point for CLICK-CLICK (Minecraft Java Edition 1.21.11, Fabric).
 * Lightweight client-side mod with no custom GUI, HUD, or overlay.
 */
public final class ClickClickClient implements ClientModInitializer {
    public static final String MOD_ID = "clickclick";
    public static final Logger LOGGER = LoggerFactory.getLogger("CLICK-CLICK");

    private ModConfig config;
    private KeybindManager keybindManager;
    private InputManager inputManager;
    private ActivationController activationController;
    private SafetyController safetyController;
    private LocalTestController localTestController;

    @Override
    public void onInitializeClient() {
        this.config = new ModConfig();
        this.keybindManager = new KeybindManager();
        this.keybindManager.register();

        this.inputManager = new InputManager(this.keybindManager);
        this.activationController = new ActivationController(this.config);
        this.safetyController = new SafetyController(this.config);
        this.localTestController = new LocalTestController(this.config);

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> clearAllActiveStates());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> clearAllActiveStates());

        LOGGER.info("CLICK-CLICK initialized (Minecraft 1.21.11 Fabric, no custom UI, local testing scope).");
    }

    private void onClientTick(MinecraftClient client) {
        InputManager.InputSnapshot input = inputManager.read(client);
        boolean safetyAllowed = safetyController.evaluate(client, input);

        if (!safetyAllowed) {
            activationController.forceInactive();
            localTestController.reset();
            return;
        }

        ActivationController.Mode mode = activationController.update(input, true);
        if (mode == ActivationController.Mode.INACTIVE) {
            localTestController.reset();
            return;
        }

        boolean localContextPermitted = safetyController.isPermittedLocalContext(client);
        localTestController.tick(client, mode, localContextPermitted);
    }

    public void triggerEmergencyStop() {
        safetyController.triggerEmergencyStop();
        clearAllActiveStates();
    }

    private void clearAllActiveStates() {
        if (activationController != null) {
            activationController.forceInactive();
        }
        if (localTestController != null) {
            localTestController.reset();
        }
        if (safetyController != null) {
            safetyController.onWorldUnloadOrDisconnect();
        }
        if (keybindManager != null) {
            keybindManager.clearPressedState();
        }
    }
}
