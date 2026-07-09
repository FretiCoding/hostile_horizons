package com.freticoding.hostilehorizons.client.label;

import com.freticoding.hostilehorizons.config.HhConfig;
import com.freticoding.hostilehorizons.config.HhConfigManager;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class TargetLabelController {

    private static LivingEntity visibleTarget = null;
    private static Component visibleTargetBaseLabel = null;

    private TargetLabelController() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(TargetLabelController::onEndClientTick);
    }

    private static void onEndClientTick(Minecraft client) {
        if (client.player == null || client.level == null) {
            clearVisibleTarget();
            return;
        }

        HhConfig config = HhConfigManager.get();

        if (!config.enabled) {
            clearVisibleTarget();
            return;
        }

        Entity crosshairTarget = client.crosshairPickEntity;

        if (!(crosshairTarget instanceof LivingEntity livingTarget)
                || !livingTarget.isAlive()
                || livingTarget.getCustomName() == null) {
            clearVisibleTarget();
            return;
        }

        if (visibleTarget != livingTarget) {
            clearVisibleTarget();

            visibleTarget = livingTarget;
            visibleTargetBaseLabel = livingTarget.getCustomName();

            TargetMobState.setCurrentTarget(livingTarget);

            visibleTarget.setCustomName(visibleTargetBaseLabel);
            visibleTarget.setCustomNameVisible(true);
        }
    }

    private static void clearVisibleTarget() {
        if (visibleTarget != null) {
            if (visibleTargetBaseLabel != null) {
                visibleTarget.setCustomName(visibleTargetBaseLabel);
            }

            visibleTarget.setCustomNameVisible(false);
            TargetMobState.clearCurrentTarget(visibleTarget);
        }

        visibleTarget = null;
        visibleTargetBaseLabel = null;
    }
}
