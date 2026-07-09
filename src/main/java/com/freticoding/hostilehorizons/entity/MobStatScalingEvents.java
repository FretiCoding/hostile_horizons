package com.freticoding.hostilehorizons.entity;

import com.freticoding.hostilehorizons.config.HhConfig;
import com.freticoding.hostilehorizons.config.HhConfigManager;
import com.freticoding.hostilehorizons.scaling.ZoneLevelCalculator;
import com.freticoding.hostilehorizons.scaling.ZoneScalingContext;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class MobStatScalingEvents {

    private static final Identifier HEALTH_MODIFIER_ID
            = Identifier.fromNamespaceAndPath("hostile_horizons", "health_scaling");

    private static final Identifier DAMAGE_MODIFIER_ID
            = Identifier.fromNamespaceAndPath("hostile_horizons", "damage_scaling");

    private MobStatScalingEvents() {
    }

    public static void register() {
        ServerEntityEvents.ENTITY_LOAD.register(MobStatScalingEvents::onEntityLoad);
    }

    private static void onEntityLoad(Entity entity, ServerLevel level) {
        HhConfig config = HhConfigManager.get();

        if (!config.enabled || !(entity instanceof Mob mob)) {
            return;
        }

        ZoneScalingContext context = ZoneLevelCalculator.calculate(
                level,
                mob.getX(),
                mob.getZ(),
                config
        );

        if (context.level() <= config.distanceScaling.startingLevel) {
            return;
        }

        if (config.healthScaling.enabled) {
            applyHealthScaling(mob, context, config.healthScaling);
        }

        if (config.damageScaling.enabled) {
            applyDamageScaling(mob, context, config.damageScaling);
        }
        MobEquipmentScaling.apply(mob, context, config);
    }

    private static void applyHealthScaling(
            Mob mob,
            ZoneScalingContext context,
            HhConfig.StatScaling scaling
    ) {
        boolean applied = applyAttributeScaling(
                mob,
                Attributes.MAX_HEALTH,
                HEALTH_MODIFIER_ID,
                context,
                scaling
        );

        if (applied) {
            mob.setHealth(mob.getMaxHealth());
        }
    }

    private static void applyDamageScaling(
            Mob mob,
            ZoneScalingContext context,
            HhConfig.StatScaling scaling
    ) {
        applyAttributeScaling(
                mob,
                Attributes.ATTACK_DAMAGE,
                DAMAGE_MODIFIER_ID,
                context,
                scaling
        );
    }

    private static boolean applyAttributeScaling(
            Mob mob,
            Holder<Attribute> attribute,
            Identifier modifierId,
            ZoneScalingContext context,
            HhConfig.StatScaling scaling
    ) {
        AttributeInstance attributeInstance = mob.getAttribute(attribute);

        if (attributeInstance == null) {
            return false;
        }

        attributeInstance.removeModifier(modifierId);

        double multiplier = calculateStatMultiplier(context.baseMultiplier(), scaling);
        double extraValue = attributeInstance.getBaseValue() * (multiplier - 1.0D);

        if (extraValue <= 0.0D) {
            return false;
        }

        AttributeModifier modifier = new AttributeModifier(
                modifierId,
                extraValue,
                AttributeModifier.Operation.ADD_VALUE
        );

        attributeInstance.addPermanentModifier(modifier);
        return true;
    }

    private static double calculateStatMultiplier(
            double areaMultiplier,
            HhConfig.StatScaling scaling
    ) {
        double multiplier = 1.0D + ((areaMultiplier - 1.0D) * scaling.multiplierFactor);

        if (scaling.maximumMultiplier > 0.0D) {
            multiplier = Math.min(multiplier, scaling.maximumMultiplier);
        }

        return Math.max(1.0D, multiplier);
    }
}
