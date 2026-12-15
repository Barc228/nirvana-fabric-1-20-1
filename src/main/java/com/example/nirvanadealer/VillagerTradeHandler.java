package com.example.nirvanadealer;

import com.example.nirvanadealer.core.BuySpec;
import com.example.nirvanadealer.core.TradeCatalog;
import com.example.nirvanadealer.core.TradeRotation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class VillagerTradeHandler {
    private static final String TAG_VERSION = "nirvanadealer.normal_trade_version";
    private static final String TAG_PROFESSION = "nirvanadealer.normal_trade_profession";
    private static final String TAG_DAY = "nirvanadealer.normal_trade_day";
    private static final String TAG_LEVEL = "nirvanadealer.normal_trade_level";
    private static final String TAG_KEYS = "nirvanadealer.normal_trade_keys_v2";
    private static final String TAG_LEGACY_ITEMS = "nirvanadealer.normal_trade_items";
    private static final String TAG_USAGE = "nirvanadealer.normal_trade_usage";
    private static final int CURRENT_VERSION = 7;

    private VillagerTradeHandler() {
    }

    public static void ensureNirvanaTrades(Villager villager) {
        if (!(villager.level() instanceof ServerLevel level) || villager.isBaby()) {
            return;
        }
        CompoundTag data = NirvanaData.of(villager);
        migrateOldOffers(villager, data);

        VillagerProfession profession = villager.getVillagerData().getProfession();
        String professionId = professionId(profession);
        long day = Math.floorDiv(level.getDayTime(), 24000L);
        int villagerLevel = Math.max(1, Math.min(5, villager.getVillagerData().getLevel()));
        String storedProfession = data.getString(TAG_PROFESSION);
        long storedDay = data.getLong(TAG_DAY);
        int storedLevel = data.getInt(TAG_LEVEL);
        List<String> keys = readKeys(data);

        boolean eligible = Config.normalVillagerTrades()
                && profession != VillagerProfession.NONE
                && profession != VillagerProfession.NITWIT;
        if (!eligible) {
            removeTrackedOffers(villager.getOffers(), keys);
            writeKeys(data, List.of());
            storeState(data, professionId, day, villagerLevel);
            return;
        }

        boolean professionChanged = !professionId.equals(storedProfession);
        boolean dayChanged = storedDay != day;
        clearUsageIfDayChanged(data, dayChanged);
        boolean levelDecreased = storedLevel > 0 && villagerLevel < storedLevel;
        if (professionChanged || dayChanged || levelDecreased) {
            removeTrackedOffers(villager.getOffers(), keys);
            keys = new ArrayList<>();
        }

        Set<String> availableItems = installedNirvanaPaths(TradeCatalog.allSpecsFor(professionId));
        List<BuySpec> pool = TradeCatalog.availablePoolFor(professionId, villagerLevel, availableItems);
        int targetCount = Math.min(villagerLevel, pool.size());
        if (keys.isEmpty() && targetCount > 0) {
            keys = TradeRotation.selectInitial(villager.getUUID(), professionId, day, villagerLevel, pool);
        } else if (villagerLevel > storedLevel && keys.size() < targetCount) {
            keys = TradeRotation.expandForLevel(villager.getUUID(), professionId, day, villagerLevel, pool, keys);
        }

        List<String> validKeys = new ArrayList<>();
        for (String key : keys) {
            Optional<BuySpec> spec = pool.stream().filter(candidate -> candidate.key().equals(key)).findFirst();
            if (spec.isEmpty()) {
                continue;
            }
            validKeys.add(key);
            MerchantOffer offer = findMatchingOffer(villager.getOffers(), spec.get());
            if (offer == null) {
                createOffer(spec.get()).ifPresent(created -> villager.getOffers().add(created));
                offer = findMatchingOffer(villager.getOffers(), spec.get());
            }
            if (offer == null) {
                continue;
            }
            applyStoredUsage(data, spec.get(), offer);
        }
        writeKeys(data, validKeys);
        storeState(data, professionId, day, villagerLevel);
    }

    public static void recordCompletedTrade(Villager villager, MerchantOffer offer) {
        CompoundTag data = NirvanaData.of(villager);
        for (String key : readKeys(data)) {
            Optional<BuySpec> parsed = parseKey(key);
            if (parsed.isEmpty() || !matches(offer, parsed.get())) {
                continue;
            }
            CompoundTag usage = data.getCompound(TAG_USAGE);
            int next = Math.min(parsed.get().maxUses(), usage.getInt(parsed.get().path()) + 1);
            usage.putInt(parsed.get().path(), next);
            data.put(TAG_USAGE, usage);
            if (next >= parsed.get().maxUses()) {
                offer.setToOutOfStock();
            }
            return;
        }
    }

    public static boolean isTrackedNirvanaOffer(Villager villager, MerchantOffer offer) {
        for (String key : readKeys(NirvanaData.of(villager))) {
            Optional<BuySpec> spec = parseKey(key);
            if (spec.isPresent() && matches(offer, spec.get())) {
                return true;
            }
        }
        return false;
    }

    private static void storeState(CompoundTag data, String professionId, long day, int level) {
        data.putInt(TAG_VERSION, CURRENT_VERSION);
        data.putString(TAG_PROFESSION, professionId);
        data.putLong(TAG_DAY, day);
        data.putInt(TAG_LEVEL, level);
    }

    private static Set<String> installedNirvanaPaths(List<BuySpec> specs) {
        Set<String> result = new HashSet<>();
        for (BuySpec spec : specs) {
            if (NirvanaItemHelper.exists(spec.path())) {
                result.add(spec.path());
            }
        }
        return result;
    }

    private static Optional<MerchantOffer> createOffer(BuySpec spec) {
        return NirvanaItemHelper.findItem(spec.path()).map(item -> new MerchantOffer(
                new ItemStack(item, spec.inputCount()),
                new ItemStack(Items.EMERALD, spec.emeraldCount()),
                spec.maxUses(), spec.villagerXp(), 0.0f));
    }

    private static MerchantOffer findMatchingOffer(MerchantOffers offers, BuySpec spec) {
        for (MerchantOffer offer : offers) {
            if (matches(offer, spec)) {
                return offer;
            }
        }
        return null;
    }

    private static boolean matches(MerchantOffer offer, BuySpec spec) {
        Optional<Item> expected = NirvanaItemHelper.findItem(spec.path());
        if (expected.isEmpty()) {
            return false;
        }
        ItemStack cost = offer.getBaseCostA();
        ItemStack result = offer.getResult();
        return cost.is(expected.get())
                && cost.getCount() == spec.inputCount()
                && result.is(Items.EMERALD)
                && result.getCount() == spec.emeraldCount()
                && offer.getMaxUses() == spec.maxUses()
                && offer.getXp() == spec.villagerXp()
                && Float.compare(offer.getPriceMultiplier(), 0.0f) == 0;
    }

    private static void applyStoredUsage(CompoundTag data, BuySpec spec, MerchantOffer offer) {
        CompoundTag usage = data.getCompound(TAG_USAGE);
        int desired = Math.min(spec.maxUses(), Math.max(0, usage.getInt(spec.path())));
        while (offer.getUses() < desired && offer.getUses() < offer.getMaxUses()) {
            offer.increaseUses();
        }
        if (desired >= spec.maxUses()) {
            offer.setToOutOfStock();
        }
    }

    private static void removeTrackedOffers(MerchantOffers offers, List<String> keys) {
        if (keys.isEmpty()) {
            return;
        }
        List<BuySpec> specs = keys.stream().map(VillagerTradeHandler::parseKey).flatMap(Optional::stream).toList();
        offers.removeIf(offer -> specs.stream().anyMatch(spec -> matches(offer, spec)));
    }

    private static void migrateOldOffers(Villager villager, CompoundTag data) {
        if (data.getInt(TAG_VERSION) >= CURRENT_VERSION) {
            return;
        }
        Set<String> legacyPaths = new HashSet<>();
        if (data.contains(TAG_LEGACY_ITEMS, 9)) {
            ListTag old = data.getList(TAG_LEGACY_ITEMS, 8);
            for (int i = 0; i < old.size(); i++) {
                legacyPaths.add(old.getString(i));
            }
        }
        villager.getOffers().removeIf(offer -> {
            ItemStack cost = offer.getBaseCostA();
            ItemStack result = offer.getResult();
            if (!result.is(Items.EMERALD) || !NirvanaItemHelper.isNirvana(cost)) {
                return false;
            }
            String path = NirvanaItemHelper.path(cost);
            if (legacyPaths.contains(path)) {
                return true;
            }
            return (path.equals("hemp") && cost.getCount() == 8)
                    || (path.equals("hemp_seeds") && cost.getCount() == 16)
                    || (path.equals("weed") && cost.getCount() == 4)
                    || (path.equals("hemp_cloth") && cost.getCount() == 4
                        && Math.abs(offer.getPriceMultiplier() - 0.05f) < 1.0E-4f);
        });
        writeKeys(data, List.of());
        data.remove(TAG_LEGACY_ITEMS);
        data.putInt(TAG_VERSION, CURRENT_VERSION);
    }

    private static List<String> readKeys(CompoundTag data) {
        List<String> result = new ArrayList<>();
        if (!data.contains(TAG_KEYS, 9)) {
            return result;
        }
        ListTag list = data.getList(TAG_KEYS, 8);
        for (int i = 0; i < list.size(); i++) {
            result.add(list.getString(i));
        }
        return result;
    }

    private static void writeKeys(CompoundTag data, List<String> keys) {
        ListTag list = new ListTag();
        for (String key : keys) {
            list.add(StringTag.valueOf(key));
        }
        data.put(TAG_KEYS, list);
    }

    private static Optional<BuySpec> parseKey(String key) {
        String[] parts = key.split(":");
        if (parts.length != 6) {
            return Optional.empty();
        }
        try {
            return Optional.of(new BuySpec(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[3]), Integer.parseInt(parts[4]), Integer.parseInt(parts[5])));
        } catch (NumberFormatException ignored) {
            return Optional.empty();
        }
    }

    private static String professionId(VillagerProfession profession) {
        ResourceLocation id = BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession);
        return id == null ? "minecraft:none" : id.toString();
    }

    private static void clearUsageIfDayChanged(CompoundTag data, boolean dayChanged) {
        if (dayChanged) {
            data.remove(TAG_USAGE);
        }
    }
}
