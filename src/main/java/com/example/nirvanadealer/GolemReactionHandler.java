package com.example.nirvanadealer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.IronGolem;

public final class GolemReactionHandler {
    private static final double RADIUS = 32.0;

    private GolemReactionHandler() {
    }

    public static void angerNearbyGolems(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();
        int duration = Config.golemAngerDurationTicks();
        for (IronGolem golem : level.getEntitiesOfClass(IronGolem.class,
                player.getBoundingBox().inflate(RADIUS),
                candidate -> candidate.isAlive() && !candidate.isRemoved())) {
            golem.setPersistentAngerTarget(player.getUUID());
            golem.setRemainingPersistentAngerTime(duration);
            golem.setTarget(player);
        }
    }
}
