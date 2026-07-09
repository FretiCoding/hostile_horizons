package com.freticoding.hostilehorizons.display;

import net.minecraft.network.chat.Component;

public final class DisplayNameFormatter {

    private DisplayNameFormatter() {
    }

    public static Component format(Component baseName, int level, DisplayThreatCategory category) {
        return Component.empty()
                .append(baseName.copy())
                .append(Component.literal(" "))
                .append(Component.literal("Lvl " + level).withStyle(category.formatting()));
    }
}
