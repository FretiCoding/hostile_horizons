package com.freticoding.hostilehorizons.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.freticoding.hostilehorizons.HostileHorizonsMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

public final class HhConfigManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(HostileHorizonsMod.MOD_ID + ".json");

    private static HhConfig config = new HhConfig();

    private HhConfigManager() {
    }

    public static HhConfig get() {
        return config;
    }

    public static void loadOrCreate() {
        if (!Files.exists(CONFIG_PATH)) {
            config = new HhConfig();
            save();
            return;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
            HhConfig loaded = GSON.fromJson(reader, HhConfig.class);
            config = loaded == null ? new HhConfig() : loaded;
            validate();
            save();
        } catch (IOException | RuntimeException ex) {
            HostileHorizonsMod.LOGGER.warn("Failed to load hostile_horizons config. Using defaults.", ex);
            config = new HhConfig();
            save();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException ex) {
            HostileHorizonsMod.LOGGER.warn("Failed to save hostile_horizons config.", ex);
        }
    }

    private static void validate() {
        if (config.distanceScaling == null) {
            config.distanceScaling = new HhConfig.DistanceScaling();
        }
        if (config.healthScaling == null) {
            config.healthScaling = new HhConfig.StatScaling(true, 1.0D, 0.0D);
        }
        if (config.damageScaling == null) {
            config.damageScaling = new HhConfig.StatScaling(true, 0.5D, 3.0D);
        }
        if (config.equipmentScaling == null) {
            config.equipmentScaling = new HhConfig.EquipmentScaling();
        }

        config.distanceScaling.blocksPerLevel = Math.max(1, config.distanceScaling.blocksPerLevel);
        config.distanceScaling.startingLevel = Math.max(1, config.distanceScaling.startingLevel);
        config.distanceScaling.maximumLevel = Math.max(config.distanceScaling.startingLevel, config.distanceScaling.maximumLevel);
        config.distanceScaling.multiplierPerLevel = Math.max(0.0D, config.distanceScaling.multiplierPerLevel);
        config.healthScaling.multiplierFactor = Math.max(0.0D, config.healthScaling.multiplierFactor);
        config.healthScaling.maximumMultiplier = Math.max(0.0D, config.healthScaling.maximumMultiplier);
        if (config.damageScaling.multiplierFactor <= 0.0D) {
            config.damageScaling.multiplierFactor = 0.5D;
        }
        if (config.damageScaling.maximumMultiplier <= 0.0D) {
            config.damageScaling.maximumMultiplier = 3.0D;
        }

        config.equipmentScaling.startingLevel = Math.max(
                config.distanceScaling.startingLevel,
                config.equipmentScaling.startingLevel
        );

        config.equipmentScaling.maximumWeaponChance = clamp01(config.equipmentScaling.maximumWeaponChance);
        config.equipmentScaling.maximumArmorPieceChance = clamp01(config.equipmentScaling.maximumArmorPieceChance);
        if (config.equipmentScaling.tiers == null || config.equipmentScaling.tiers.length == 0) {
            config.equipmentScaling.tiers = new HhConfig.EquipmentScaling().tiers;
        }

        List<HhConfig.Tier> validTiers = new ArrayList<>();

        for (HhConfig.Tier tier : config.equipmentScaling.tiers) {
            if (tier == null) {
                continue;
            }

            tier.material = tier.material == null ? "" : tier.material.trim().toLowerCase();
            tier.minLevel = Math.max(1, tier.minLevel);
            tier.weight = Math.max(0, tier.weight);
            tier.minDurabilityPercent = clamp01(tier.minDurabilityPercent);
            tier.maxDurabilityPercent = clamp01(tier.maxDurabilityPercent);

            if (tier.maxDurabilityPercent < tier.minDurabilityPercent) {
                tier.maxDurabilityPercent = tier.minDurabilityPercent;
            }

            tier.dropChance = (float) clamp01(tier.dropChance);
            validTiers.add(tier);
        }

        if (validTiers.isEmpty()) {
            config.equipmentScaling.tiers = new HhConfig.EquipmentScaling().tiers;
        } else {
            config.equipmentScaling.tiers = validTiers.toArray(HhConfig.Tier[]::new);
        }
    }

    private static double clamp01(double value) {
        return Math.max(0.0D, Math.min(1.0D, value));
    }
}
