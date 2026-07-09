package com.freticoding.hostilehorizons.scaling;

public record ZoneScalingContext(
        Anchor anchor,
        double distanceFromAnchor,
        int level,
        double baseMultiplier
        ) {

}
