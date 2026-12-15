package com.example.nirvanadealer;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public final class VillagerLifecycleHandler {
    private VillagerLifecycleHandler() {
    }

    public static void register() {
        UseEntityCallback.EVENT.register(VillagerLifecycleHandler::onEntityInteract);
    }

    /** Аналог EntityTickEvent.Post; вызывается из VillagerMixin в конце Villager#tick. */
    public static void onVillagerTick(Villager villager) {
        if (!(villager.level() instanceof ServerLevel level) || villager.isBaby()) {
            return;
        }
        if (Math.floorMod(level.getGameTime() + (long) villager.getId(), 200L) != 0L) {
            return;
        }
        if (villager.isTrading()) {
            return;
        }
        CustomerProfessionManager.evaluate(villager);
        VillagerTradeHandler.ensureNirvanaTrades(villager);
    }

    private static InteractionResult onEntityInteract(Player player, Level level, InteractionHand hand,
                                                      Entity entity, EntityHitResult hitResult) {
        if (level instanceof ServerLevel && entity instanceof Villager villager && !villager.isBaby()) {
            CustomerProfessionManager.evaluate(villager);
            VillagerTradeHandler.ensureNirvanaTrades(villager);
        }
        return InteractionResult.PASS;
    }
}
