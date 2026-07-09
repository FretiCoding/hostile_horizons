package com.freticoding.hostilehorizons.display;

import net.minecraft.ChatFormatting;

public enum DisplayThreatCategory {
    PASSIVE(ChatFormatting.GREEN),
    NEUTRAL(ChatFormatting.YELLOW),
    HOSTILE(ChatFormatting.RED),
    BOSS(ChatFormatting.LIGHT_PURPLE);

    private final ChatFormatting formatting;

    DisplayThreatCategory(ChatFormatting formatting) {
        this.formatting = formatting;
    }

    public ChatFormatting formatting() {
        return formatting;
    }
}
