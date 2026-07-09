package com.freticoding.hostilehorizons.client.label;

import net.minecraft.world.entity.LivingEntity;

public final class TargetMobState {

    private static LivingEntity currentTarget = null;

    private TargetMobState() {
    }

    public static LivingEntity getCurrentTarget() {
        return currentTarget;
    }

    static void setCurrentTarget(LivingEntity target) {
        currentTarget = target;
    }

    static void clearCurrentTarget(LivingEntity target) {
        if (currentTarget == target) {
            currentTarget = null;
        }
    }
}
