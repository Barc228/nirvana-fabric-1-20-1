package com.example.nirvanadealer;

import net.fabricmc.api.ModInitializer;

public final class NirvanaDealerMod implements ModInitializer {
    public static final String MOD_ID = "nirvanadealerexpansion";

    @Override
    public void onInitialize() {
        Config.load();
        ModVillagerProfessions.register();
        VillagerLifecycleHandler.register();
    }
}
