package com.freticoding.hostilehorizons.config;

public final class HhConfig {

    public boolean enabled = true;
    public DistanceScaling distanceScaling = new DistanceScaling();
    public StatScaling healthScaling = new StatScaling(true, 1.0D, 0.0D);
    public StatScaling damageScaling = new StatScaling(true, 0.5D, 3.0D);
    public EquipmentScaling equipmentScaling = new EquipmentScaling();

    public static final class DistanceScaling {

        /**
         * "world_spawn" or "x,z". Invalid values fall back to world_spawn.
         */
        public String anchor = "world_spawn";
        public int blocksPerLevel = 1000;
        public int startingLevel = 1;
        public int maximumLevel = 50;
        public double multiplierPerLevel = 0.15D;
    }

    public static final class StatScaling {

        public boolean enabled;
        public double multiplierFactor;
        public double maximumMultiplier;

        public StatScaling(boolean enabled) {
            this(enabled, 1.0D, 0.0D);
        }

        public StatScaling(boolean enabled, double multiplierFactor, double maximumMultiplier) {
            this.enabled = enabled;
            this.multiplierFactor = multiplierFactor;
            this.maximumMultiplier = maximumMultiplier;
        }
    }

    public static final class EquipmentScaling {

        public boolean enabled = true;

        public int startingLevel = 5;

        public double maximumWeaponChance = 0.35D;
        public double maximumArmorPieceChance = 0.45D;

        public Tier[] tiers = new Tier[]{
            new Tier("leather", 2, 30, 0.10D, 0.45D, 0.05F),
            new Tier("gold", 5, 25, 0.05D, 0.30D, 0.035F),
            new Tier("chainmail", 7, 25, 0.08D, 0.35D, 0.025F),
            new Tier("iron", 10, 35, 0.05D, 0.30D, 0.015F),
            new Tier("diamond", 18, 12, 0.03D, 0.20D, 0.0025F),
            new Tier("netherite", 30, 3, 0.01D, 0.12D, 0.0F)
        };
    }

    public static final class Tier {

        public String material;
        public int minLevel;
        public int weight;
        public double minDurabilityPercent;
        public double maxDurabilityPercent;
        public float dropChance;

        public Tier(
                String material,
                int minLevel,
                int weight,
                double minDurabilityPercent,
                double maxDurabilityPercent,
                float dropChance
        ) {
            this.material = material;
            this.minLevel = minLevel;
            this.weight = weight;
            this.minDurabilityPercent = minDurabilityPercent;
            this.maxDurabilityPercent = maxDurabilityPercent;
            this.dropChance = dropChance;
        }
    }

}
