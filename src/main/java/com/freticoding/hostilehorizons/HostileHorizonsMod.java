package com.freticoding.hostilehorizons;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.freticoding.hostilehorizons.command.HhCommands;
import com.freticoding.hostilehorizons.config.HhConfigManager;
import com.freticoding.hostilehorizons.entity.EntityLevelEvents;
import com.freticoding.hostilehorizons.entity.MobStatScalingEvents;

import net.fabricmc.api.ModInitializer;

public final class HostileHorizonsMod implements ModInitializer {

    public static final String MOD_ID = "hostile_horizons";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        HhConfigManager.loadOrCreate();
        HhCommands.register();
        EntityLevelEvents.register();
        MobStatScalingEvents.register();
    }
}
