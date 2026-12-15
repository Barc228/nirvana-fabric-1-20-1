package com.example.nirvanadealer.mixin;

import com.example.nirvanadealer.TradeEventHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractVillager.class)
public abstract class AbstractVillagerMixin {
    @Inject(method = "notifyTrade", at = @At("TAIL"))
    private void nirvanadealer$afterTrade(MerchantOffer offer, CallbackInfo ci) {
        if ((Object) this instanceof Villager villager
                && villager.getTradingPlayer() instanceof ServerPlayer player) {
            TradeEventHandler.onTrade(player, villager, offer);
        }
    }
}
