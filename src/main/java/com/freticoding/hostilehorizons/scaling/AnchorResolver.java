package com.freticoding.hostilehorizons.scaling;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public final class AnchorResolver {

    private AnchorResolver() {
    }

    public static Anchor resolve(ServerLevel level, String configuredAnchor) {
        if (configuredAnchor == null || configuredAnchor.isBlank()) {
            return worldSpawn(level);
        }

        String value = configuredAnchor.trim();
        if ("world_spawn".equalsIgnoreCase(value)) {
            return worldSpawn(level);
        }

        String[] parts = value.split(",");
        if (parts.length != 2) {
            return worldSpawn(level);
        }

        try {
            int x = Integer.parseInt(parts[0].trim());
            int z = Integer.parseInt(parts[1].trim());
            return new Anchor(x, z, false);
        } catch (NumberFormatException ex) {
            return worldSpawn(level);
        }
    }

    private static Anchor worldSpawn(ServerLevel level) {
        BlockPos spawn = level.getRespawnData().pos();
        return new Anchor(spawn.getX(), spawn.getZ(), true);
    }
}
