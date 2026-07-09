package com.freticoding.hostilehorizons.client;

import com.freticoding.hostilehorizons.client.label.TargetLabelController;
import net.fabricmc.api.ClientModInitializer;

public final class HostileHorizonsClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        TargetLabelController.register();
    }
}
