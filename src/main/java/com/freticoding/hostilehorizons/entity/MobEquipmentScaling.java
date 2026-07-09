package com.freticoding.hostilehorizons.entity;

import java.util.ArrayList;
import java.util.List;

import com.freticoding.hostilehorizons.config.HhConfig;
import com.freticoding.hostilehorizons.scaling.ZoneScalingContext;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class MobEquipmentScaling {

    private MobEquipmentScaling() {
    }

    public static void apply(
            Mob mob,
            ZoneScalingContext context,
            HhConfig config
    ) {
        if (!config.equipmentScaling.enabled) {
            return;
        }

        if (!(mob instanceof Monster)) {
            return;
        }

        if (context.level() < config.equipmentScaling.startingLevel) {
            return;
        }

        double progress = calculateProgress(context, config);

        tryApplyWeapon(mob, context.level(), progress, config);
        tryApplyArmor(mob, context.level(), progress, config);
    }

    private static double calculateProgress(
            ZoneScalingContext context,
            HhConfig config
    ) {
        int start = config.equipmentScaling.startingLevel;
        int max = config.distanceScaling.maximumLevel;

        if (max <= start) {
            return 1.0D;
        }

        return clamp01((context.level() - start) / (double) (max - start));
    }

    private static void tryApplyWeapon(
            Mob mob,
            int level,
            double progress,
            HhConfig config
    ) {
        if (!mob.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
            return;
        }

        double chance = config.equipmentScaling.maximumWeaponChance * progress;

        if (mob.getRandom().nextDouble() > chance) {
            return;
        }

        HhConfig.Tier tier = selectTier(mob, level, config);

        if (tier == null) {
            return;
        }

        Item weapon = selectWeapon(tier.material);

        if (weapon == null) {
            return;
        }

        ItemStack weaponStack = createDamagedStack(weapon, tier, mob);
        mob.setItemSlot(EquipmentSlot.MAINHAND, weaponStack);
        mob.setDropChance(EquipmentSlot.MAINHAND, tier.dropChance);
    }

    private static void tryApplyArmor(
            Mob mob,
            int level,
            double progress,
            HhConfig config
    ) {
        tryApplyArmorPiece(mob, EquipmentSlot.HEAD, level, progress, config);
        tryApplyArmorPiece(mob, EquipmentSlot.CHEST, level, progress, config);
        tryApplyArmorPiece(mob, EquipmentSlot.LEGS, level, progress, config);
        tryApplyArmorPiece(mob, EquipmentSlot.FEET, level, progress, config);
    }

    private static void tryApplyArmorPiece(
            Mob mob,
            EquipmentSlot slot,
            int level,
            double progress,
            HhConfig config
    ) {
        if (!mob.getItemBySlot(slot).isEmpty()) {
            return;
        }

        double chance = config.equipmentScaling.maximumArmorPieceChance * progress;

        if (mob.getRandom().nextDouble() > chance) {
            return;
        }

        HhConfig.Tier tier = selectTier(mob, level, config);

        if (tier == null) {
            return;
        }

        Item armor = selectArmor(slot, tier.material);

        if (armor == null) {
            return;
        }

        ItemStack armorStack = createDamagedStack(armor, tier, mob);
        mob.setItemSlot(slot, armorStack);
        mob.setDropChance(slot, tier.dropChance);
    }

    private static HhConfig.Tier selectTier(
            Mob mob,
            int level,
            HhConfig config
    ) {
        List<HhConfig.Tier> eligibleTiers = new ArrayList<>();
        int totalWeight = 0;

        for (HhConfig.Tier tier : config.equipmentScaling.tiers) {
            if (tier == null || tier.weight <= 0) {
                continue;
            }

            if (level < tier.minLevel) {
                continue;
            }

            if (!isKnownMaterial(tier.material)) {
                continue;
            }

            eligibleTiers.add(tier);
            totalWeight += tier.weight;
        }

        if (eligibleTiers.isEmpty() || totalWeight <= 0) {
            return null;
        }

        int roll = mob.getRandom().nextInt(totalWeight);

        for (HhConfig.Tier tier : eligibleTiers) {
            roll -= tier.weight;

            if (roll < 0) {
                return tier;
            }
        }

        return eligibleTiers.get(eligibleTiers.size() - 1);
    }

    private static ItemStack createDamagedStack(
            Item item,
            HhConfig.Tier tier,
            Mob mob
    ) {
        ItemStack stack = new ItemStack(item);

        if (!stack.isDamageableItem()) {
            return stack;
        }

        int maxDamage = stack.getMaxDamage();

        double durabilityPercent = tier.minDurabilityPercent
                + (mob.getRandom().nextDouble() * (tier.maxDurabilityPercent - tier.minDurabilityPercent));

        int remainingDurability = Math.max(
                1,
                (int) Math.round(maxDamage * durabilityPercent)
        );

        int damage = Math.max(0, maxDamage - remainingDurability);
        stack.setDamageValue(damage);

        return stack;
    }

    private static Item selectWeapon(String material) {
        return switch (material) {
            case "wood", "wooden", "leather" ->
                Items.WOODEN_SWORD;
            case "gold", "golden" ->
                Items.GOLDEN_SWORD;
            case "stone", "chainmail" ->
                Items.STONE_SWORD;
            case "iron" ->
                Items.IRON_SWORD;
            case "diamond" ->
                Items.DIAMOND_SWORD;
            case "netherite" ->
                Items.NETHERITE_SWORD;
            default ->
                null;
        };
    }

    private static Item selectArmor(
            EquipmentSlot slot,
            String material
    ) {
        return switch (material) {
            case "leather" ->
                selectLeatherArmor(slot);
            case "gold", "golden" ->
                selectGoldArmor(slot);
            case "chainmail" ->
                selectChainmailArmor(slot);
            case "iron" ->
                selectIronArmor(slot);
            case "diamond" ->
                selectDiamondArmor(slot);
            case "netherite" ->
                selectNetheriteArmor(slot);
            default ->
                null;
        };
    }

    private static Item selectLeatherArmor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD ->
                Items.LEATHER_HELMET;
            case CHEST ->
                Items.LEATHER_CHESTPLATE;
            case LEGS ->
                Items.LEATHER_LEGGINGS;
            case FEET ->
                Items.LEATHER_BOOTS;
            default ->
                null;
        };
    }

    private static Item selectGoldArmor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD ->
                Items.GOLDEN_HELMET;
            case CHEST ->
                Items.GOLDEN_CHESTPLATE;
            case LEGS ->
                Items.GOLDEN_LEGGINGS;
            case FEET ->
                Items.GOLDEN_BOOTS;
            default ->
                null;
        };
    }

    private static Item selectChainmailArmor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD ->
                Items.CHAINMAIL_HELMET;
            case CHEST ->
                Items.CHAINMAIL_CHESTPLATE;
            case LEGS ->
                Items.CHAINMAIL_LEGGINGS;
            case FEET ->
                Items.CHAINMAIL_BOOTS;
            default ->
                null;
        };
    }

    private static Item selectIronArmor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD ->
                Items.IRON_HELMET;
            case CHEST ->
                Items.IRON_CHESTPLATE;
            case LEGS ->
                Items.IRON_LEGGINGS;
            case FEET ->
                Items.IRON_BOOTS;
            default ->
                null;
        };
    }

    private static Item selectDiamondArmor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD ->
                Items.DIAMOND_HELMET;
            case CHEST ->
                Items.DIAMOND_CHESTPLATE;
            case LEGS ->
                Items.DIAMOND_LEGGINGS;
            case FEET ->
                Items.DIAMOND_BOOTS;
            default ->
                null;
        };
    }

    private static Item selectNetheriteArmor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD ->
                Items.NETHERITE_HELMET;
            case CHEST ->
                Items.NETHERITE_CHESTPLATE;
            case LEGS ->
                Items.NETHERITE_LEGGINGS;
            case FEET ->
                Items.NETHERITE_BOOTS;
            default ->
                null;
        };
    }

    private static boolean isKnownMaterial(String material) {
        return switch (material) {
            case "wood", "wooden", "leather", "gold", "golden", "stone", "chainmail", "iron", "diamond", "netherite" ->
                true;
            default ->
                false;
        };
    }

    private static double clamp01(double value) {
        return Math.max(0.0D, Math.min(1.0D, value));
    }

}
