package com.example.nirvanadealer;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;

public final class CustomerProfessionManager {
    private static final String TAG_ORIGINAL_NITWIT = "nirvanadealer.customer_original_nitwit";
    private static final String TAG_SYNTHETIC_XP_LOCK = "nirvanadealer.customer_synthetic_xp_lock";
    private static final int WORKSTATION_RADIUS = 48;

    private CustomerProfessionManager() {
    }

    public static void evaluate(Villager villager) {
        if (!(villager.level() instanceof ServerLevel serverLevel) || villager.isBaby()) {
            return;
        }
        VillagerProfession profession = villager.getVillagerData().getProfession();
        CompoundTag data = NirvanaData.of(villager);
        if (profession == VillagerProfession.NITWIT) {
            data.putBoolean(TAG_ORIGINAL_NITWIT, true);
            setProfession(villager, serverLevel, ModVillagerProfessions.CUSTOMER);
            return;
        }
        if (profession == VillagerProfession.NONE) {
            if (!hasFreeWorkstation(serverLevel, villager)) {
                data.putBoolean(TAG_ORIGINAL_NITWIT, false);
                setProfession(villager, serverLevel, ModVillagerProfessions.CUSTOMER);
            }
            return;
        }
        if (profession == ModVillagerProfessions.CUSTOMER
                && !data.getBoolean(TAG_ORIGINAL_NITWIT)
                && villager.getVillagerData().getLevel() <= 1
                && hasFreeWorkstation(serverLevel, villager)) {
            if (data.getBoolean(TAG_SYNTHETIC_XP_LOCK) && villager.getVillagerXp() <= 1) {
                villager.setVillagerXp(0);
            }
            data.remove(TAG_SYNTHETIC_XP_LOCK);
            setProfession(villager, serverLevel, VillagerProfession.NONE);
        }
    }

    static boolean hasFreeWorkstation(ServerLevel level, Villager villager) {
        return level.getPoiManager()
                .findAll(VillagerProfession.ALL_ACQUIRABLE_JOBS, pos -> true, villager.blockPosition(),
                        WORKSTATION_RADIUS, PoiManager.Occupancy.HAS_SPACE)
                .findAny().isPresent();
    }

    private static void setProfession(Villager villager, ServerLevel level, VillagerProfession profession) {
        if (villager.getVillagerData().getProfession() == profession) {
            return;
        }
        villager.setVillagerData(villager.getVillagerData().setProfession(profession));
        CompoundTag data = NirvanaData.of(villager);
        if (profession == ModVillagerProfessions.CUSTOMER && villager.getVillagerXp() == 0) {
            villager.setVillagerXp(1);
            data.putBoolean(TAG_SYNTHETIC_XP_LOCK, true);
        }
        villager.refreshBrain(level);
        VillagerTradeHandler.ensureNirvanaTrades(villager);
    }
}
