package com.example.nirvanadealer;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.npc.Villager;

/** Замена NeoForge Entity#getPersistentData(). */
public final class NirvanaData {
    private NirvanaData() {
    }

    public static CompoundTag of(Villager villager) {
        return ((NirvanaDataHolder) villager).nirvanadealer$getData();
    }
}
