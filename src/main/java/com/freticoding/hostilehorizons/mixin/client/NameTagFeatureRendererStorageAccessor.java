package com.freticoding.hostilehorizons.mixin.client;

import net.minecraft.client.renderer.SubmitNodeStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(targets = "net.minecraft.client.renderer.feature.NameTagFeatureRenderer$Storage")
public interface NameTagFeatureRendererStorageAccessor {

    @Accessor("nameTagSubmitsNormal")
    List<SubmitNodeStorage.NameTagSubmit> hostile_horizons$getNameTagSubmitsNormal();
}
