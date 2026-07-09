package com.freticoding.hostilehorizons.command;

import com.freticoding.hostilehorizons.config.HhConfig;
import com.freticoding.hostilehorizons.config.HhConfigManager;
import com.freticoding.hostilehorizons.scaling.ZoneLevelCalculator;
import com.freticoding.hostilehorizons.scaling.ZoneScalingContext;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

public final class HhCommands {

    private HhCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
                Commands.literal("hh")
                        .then(Commands.literal("zoneinfo").executes(HhCommands::executeZoneInfo))
        ));
    }

    private static int executeZoneInfo(CommandContext<CommandSourceStack> context) {
        Vec3 pos = context.getSource().getPosition();
        HhConfig config = HhConfigManager.get();
        ZoneScalingContext scaling = ZoneLevelCalculator.calculate(context.getSource().getLevel(), pos.x, pos.z, config);

        String message = "Hostile Horizons\n"
                + "Anchor: " + scaling.anchor().description() + " X " + scaling.anchor().x() + ", Z " + scaling.anchor().z() + "\n"
                + "Distance: " + Math.round(scaling.distanceFromAnchor()) + " blocks\n"
                + "Zone level: " + scaling.level() + "\n"
                + "Base multiplier: " + String.format("%.2fx", scaling.baseMultiplier());

        context.getSource().sendSuccess(() -> Component.literal(message), false);
        return Command.SINGLE_SUCCESS;
    }

}
