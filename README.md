# Hostile Ho

Hostile Horizons is a Fabric mod for Minecraft 26.2 that makes mobs scale by distance from a configured anchor point. Mobs gain distance based levels, health and damage scaling, visible focused-target labels, vanilla-style heart indicators, and configurable weapon/armour equipment scaling.

## Supported version

- Minecraft: `26.2`
- Loader: Fabric
- Java: 25+

Other Minecraft versions and loaders are not currently supported unless explicitly tested.

## Features

- Radial mob level scaling from world spawn or a fixed `x,z` anchor.
- Configurable maximum level and multiplier-per-level.
- Health scaling.
- Damage scaling.
- Focused mob label: `<Mob Name> Lvl <level>`.
- Threat-coloured level suffixes.
- Nameplate heart sprites for the focused mob.
- Equipment scaling for hostile mobs using weighted configurable tiers.
- Low durability and low drop chance equipment by default.

## Commands

```text
/hh zoneinfo
```

Shows the current anchor, distance, area level and base multiplier at your position.

## Configuration

The config file is generated at:

```text
config/hostile_horizons.json
```

Delete the file and restart the game to regenerate defaults.

### Example config

```json
{
  "enabled": true,
  "distanceScaling": {
    "anchor": "world_spawn",
    "blocksPerLevel": 1000,
    "startingLevel": 1,
    "maximumLevel": 50,
    "multiplierPerLevel": 0.15
  },
  "healthScaling": {
    "enabled": true,
    "multiplierFactor": 1.0,
    "maximumMultiplier": 0.0
  },
  "damageScaling": {
    "enabled": true,
    "multiplierFactor": 0.5,
    "maximumMultiplier": 3.0
  },
  "equipmentScaling": {
    "enabled": true,
    "startingLevel": 5,
    "maximumWeaponChance": 0.35,
    "maximumArmorPieceChance": 0.45,
    "tiers": [
      {
        "material": "leather",
        "minLevel": 2,
        "weight": 30,
        "minDurabilityPercent": 0.1,
        "maxDurabilityPercent": 0.45,
        "dropChance": 0.05
       },
      {
        "material": "gold",
        "minLevel": 5,
        "weight": 25,
        "minDurabilityPercent": 0.05,
        "maxDurabilityPercent": 0.3,
        "dropChance": 0.035
      },
      {
        "material": "chainmail",
        "minLevel": 7,
        "weight": 25,
        "minDurabilityPercent": 0.08,
        "maxDurabilityPercent": 0.35,
        "dropChance": 0.025
      },
      {
        "material": "iron",
        "minLevel": 10,
        "weight": 35,
        "minDurabilityPercent": 0.05,
        "maxDurabilityPercent": 0.3,
        "dropChance": 0.015
      },
      {
        "material": "diamond",
        "minLevel": 18,
        "weight": 12,
        "minDurabilityPercent": 0.03,
        "maxDurabilityPercent": 0.2,
        "dropChance": 0.0025
      },
      {
        "material": "netherite",
        "minLevel": 30,
        "weight": 3,
        "minDurabilityPercent": 0.01,
        "maxDurabilityPercent": 0.12,
        "dropChance": 0.0
      }
    ]
  }
}
```

### Anchor options

Use world spawn:

```json
"anchor": "world_spawn"
```

Use a fixed point:

```json
"anchor": "100,-200"
```

Invalid anchor values fall back to world spawn.

### Stat scaling

`multiplierFactor` controls how strongly a stat follows the distance base multiplier.

`maximumMultiplier` caps the final stat multiplier. A value of `0.0` means uncapped for that stat.

### Equipment tiers

Equipment tiers are selected by level-gated weighted random selection.

- `material`: `leather`, `gold`, `chainmail`, `iron`, `diamond`, or `netherite`.
- `minLevel`: first level where the tier can appear.
- `weight`: relative chance once eligible.
- `minDurabilityPercent` / `maxDurabilityPercent`: durability range for generated equipment.
- `dropChance`: drop chance for generated equipment.

## Version notes

The 26.2 branch uses Minecraft's newer feature-rendering path for nameplate hearts. The 26.1.2 branch used the older name-tag submission/rendering path and should not be mixed with this branch.


## Known limitations

 Fabric 26.2 only on this branch.
- Nameplate hearts use a client mixin against the Minecraft 26.2 name tag feature renderer, so future renderer changes may need another porting pass.
- Equipment scaling intentionally does not add enchantments.
- Passive mobs are labelled but do not receive equipment scaling.
- Threat categories are mostly class/interface based; dynamic angry-neutral recolouring is not currently advertised as a supported feature.

## Development status

This is an early public-ready build candidate. Balance is expected to change after playtesting.
