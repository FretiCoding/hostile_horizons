package com.freticoding.hostilehorizons.entity;

import com.freticoding.hostilehorizons.config.HhConfig;
import com.freticoding.hostilehorizons.config.HhConfigManager;
import com.freticoding.hostilehorizons.display.DisplayNameFormatter;
import com.freticoding.hostilehorizons.display.ThreatCategoryResolver;
import com.freticoding.hostilehorizons.scaling.ZoneLevelCalculator;
import com.freticoding.hostilehorizons.scaling.ZoneScalingContext;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

public final class EntityLevelEvents {

    private EntityLevelEvents() {
    }

    public static void register() {
        ServerEntityEvents.ENTITY_LOAD.register(EntityLevelEvents::onEntityLoad);
    }

    private static void onEntityLoad(Entity entity, ServerLevel level) {
        HhConfig config = HhConfigManager.get();

        if (!config.enabled || !(entity instanceof Mob mob) || mob.getCustomName() != null) {
            return;
        }

        ZoneScalingContext scaling = ZoneLevelCalculator.calculate(level, mob.getX(), mob.getZ(), config);
        Component label = DisplayNameFormatter.format(
                mob.getType().getDescription(),
                scaling.level(),
                ThreatCategoryResolver.resolve(mob)
        );

        mob.setCustomName(label);
        mob.setCustomNameVisible(false);
    }
}
