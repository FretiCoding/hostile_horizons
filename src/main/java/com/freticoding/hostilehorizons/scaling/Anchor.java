package com.freticoding.hostilehorizons.scaling;

public record Anchor(int x, int z, boolean worldSpawn) {

    public String description() {
        return worldSpawn ? "world_spawn" : "fixed_point";
    }
}
