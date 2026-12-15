package com.example.nirvanadealer;

import com.google.common.collect.ImmutableSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;

public final class ModVillagerProfessions {
    public static VillagerProfession CUSTOMER;

    private ModVillagerProfessions() {
    }

    public static void register() {
        CUSTOMER = Registry.register(
                BuiltInRegistries.VILLAGER_PROFESSION,
                new ResourceLocation(NirvanaDealerMod.MOD_ID, "customer"),
                new VillagerProfession("customer", poi -> false, poi -> false,
                        ImmutableSet.of(), ImmutableSet.of(), null));
    }
}
