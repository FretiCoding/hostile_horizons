package com.freticoding.hostilehorizons.scaling;

import com.freticoding.hostilehorizons.config.HhConfig;
import net.minecraft.server.level.ServerLevel;

public final class ZoneLevelCalculator {

    private ZoneLevelCalculator() {
    }

    public static ZoneScalingContext calculate(ServerLevel level, double x, double z, HhConfig config) {
        Anchor anchor = AnchorResolver.resolve(level, config.distanceScaling.anchor);

        double dx = x - anchor.x();
        double dz = z - anchor.z();
        double distance = Math.sqrt((dx * dx) + (dz * dz));

        int rawLevel = (int) Math.floor(distance / config.distanceScaling.blocksPerLevel) + config.distanceScaling.startingLevel;
        int cappedLevel = Math.max(config.distanceScaling.startingLevel, Math.min(rawLevel, config.distanceScaling.maximumLevel));

        double multiplier = 1.0D + ((cappedLevel - config.distanceScaling.startingLevel) * config.distanceScaling.multiplierPerLevel);

        return new ZoneScalingContext(anchor, distance, cappedLevel, multiplier);
    }
}
