package com.clickclick.testing;

import com.clickclick.config.ModConfig;
import com.clickclick.input.ActivationController;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Supports bounded variable-rate (30-50 CPS) testing strictly in permitted local contexts.
 * The rate varies continuously within [30, 50] CPS rather than using a fixed rate or
 * repeating sequence, and stops immediately when inactive.
 */
public final class LocalTestController {
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;
    private static final int MAX_ACTIONS_PER_TICK = 4;

    private final ModConfig config;
    private ActivationController.Mode lastActiveMode = ActivationController.Mode.INACTIVE;
    private long nextTriggerNanos = 0L;
    private double currentTargetCps = 0.0;

    public LocalTestController(ModConfig config) {
        this.config = config;
    }

    public void tick(MinecraftClient client, ActivationController.Mode mode, boolean localContextPermitted) {
        if (client == null || mode == ActivationController.Mode.INACTIVE || !localContextPermitted) {
            reset();
            return;
        }

        long now = System.nanoTime();
        if (lastActiveMode != mode || nextTriggerNanos == 0L) {
            lastActiveMode = mode;
            nextTriggerNanos = now;
        }

        int dispatched = 0;
        while (now >= nextTriggerNanos && dispatched < MAX_ACTIONS_PER_TICK) {
            dispatchLocalAction(client, mode);
            dispatched++;
            currentTargetCps = sampleVariableCps();
            long intervalNanos = Math.max(1L, Math.round(NANOS_PER_SECOND / currentTargetCps));
            nextTriggerNanos += intervalNanos;
        }

        // Prevent backlog catch-up bursts after a lag spike.
        if (now - nextTriggerNanos > 100_000_000L) {
            nextTriggerNanos = now;
        }
    }

    private void dispatchLocalAction(MinecraftClient client, ActivationController.Mode mode) {
        KeyBinding targetKey = (mode == ActivationController.Mode.LEFT)
                ? client.options.attackKey
                : client.options.useKey;
        if (targetKey != null) {
            KeyBinding.onKeyPressed(KeyBindingHelper.getBoundKeyOf(targetKey));
        }
    }

    private double sampleVariableCps() {
        double min = config.getMinCps();
        double max = config.getMaxCps();
        return ThreadLocalRandom.current().nextDouble(min, max);
    }

    public double getCurrentTargetCps() {
        return currentTargetCps;
    }

    public void reset() {
        this.lastActiveMode = ActivationController.Mode.INACTIVE;
        this.nextTriggerNanos = 0L;
        this.currentTargetCps = 0.0;
    }
}
