# Changelog

## 0.2.0 - Fabric 26.2 port

### Changed

- Ported the client nameplate-heart renderer to the Minecraft 26.2 feature-rendering pipeline.
- Updated the supported Minecraft target from `26.1.2` to `26.2`.
- Removed the obsolete 26.1.2 `NameTagFeatureRendererStorageAccessor` mixin from the 26.2 mixin configuration.
- Updated the nameplate heart mixin to use `NameTagFeatureRenderer.buildGroup(...)` and `RenderTypeFeatureRenderer` grouping.
- Removed the old `EntityType.SPIDER` threat-category special case for better cross-version compatibility.

### Unchanged

- Regional level calculation.
- `/rms zoneinfo` command.
- Health scaling.
- Damage scaling.
- Config-driven weighted equipment tiering.
- Focused-target labels and nameplate hearts.

### Notes

- This release line targets Fabric on Minecraft 26.2.
- Use the `0.1.x+26.1.2` release line, or the `release/26.1` branch, for Minecraft 26.1.2.
- Dynamic angry-neutral recolouring is not documented as supported in this release.
- Enchantments remain intentionally out of scope.


## 0.1.0 - Initial Fabric 26.1.2 candidate

### Added

- Distance based mob level calculation from world spawn or fixed anchor.
- `/hh zoneinfo` command.
- Mob labels with level suffix.
- Threat-coloured label suffixes.
- Focused-target vanilla-style heart display under mob nameplates.
- Health scaling.
- Damage scaling.
- Configurable weighted equipment scaling for hostile mobs.
- Config validation and regeneration of missing fields.

### Notes

- Built for Fabric on Minecraft 26.1.2.
- Quilt and later Minecraft versions are not yet advertised as supported.
- Enchantments are intentionally out of scope for this initial candidate.
