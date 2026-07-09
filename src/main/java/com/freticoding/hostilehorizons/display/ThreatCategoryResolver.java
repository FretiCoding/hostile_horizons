package com.freticoding.hostilehorizons.display;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.warden.Warden;

public final class ThreatCategoryResolver {

    private ThreatCategoryResolver() {
    }

    public static DisplayThreatCategory resolve(LivingEntity entity) {
        if (entity instanceof EnderDragon || entity instanceof WitherBoss || entity instanceof Warden) {
            return DisplayThreatCategory.BOSS;
        }

        if (entity instanceof NeutralMob || entity.getType() == EntityType.SPIDER) {
            return DisplayThreatCategory.NEUTRAL;
        }

        if (entity instanceof Enemy) {
            return DisplayThreatCategory.HOSTILE;
        }

        return DisplayThreatCategory.PASSIVE;
    }
}
