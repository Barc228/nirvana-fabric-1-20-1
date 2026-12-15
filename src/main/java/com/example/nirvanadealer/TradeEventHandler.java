package com.example.nirvanadealer;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.trading.MerchantOffer;

/** Аналог NeoForge TradeWithVillagerEvent; вызывается из AbstractVillagerMixin. */
public final class TradeEventHandler {
    private TradeEventHandler() {
    }

    public static void onTrade(ServerPlayer player, Villager villager, MerchantOffer offer) {
        boolean trackedNirvanaTrade = VillagerTradeHandler.isTrackedNirvanaOffer(villager, offer);
        if (trackedNirvanaTrade) {
            VillagerTradeHandler.recordCompletedTrade(villager, offer);
        }
        VillagerTradeHandler.ensureNirvanaTrades(villager);
        if (trackedNirvanaTrade && Config.golemReaction()) {
            GolemReactionHandler.angerNearbyGolems(player);
        }
    }
}
