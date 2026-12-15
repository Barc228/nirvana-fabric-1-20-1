package com.example.nirvanadealer.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.UUID;

public final class TradeRotation {
    private TradeRotation() {
    }

    public static List<String> selectInitial(UUID villagerId, String professionId, long day, int level, List<BuySpec> pool) {
        int wanted = Math.min(Math.max(level, 1), pool.size());
        List<BuySpec> shuffled = TradeRotation.shuffled(villagerId, professionId, day, level, pool);
        ArrayList<String> result = new ArrayList<String>(wanted);
        for (int i = 0; i < wanted; ++i) {
            result.add(shuffled.get(i).key());
        }
        return result;
    }

    public static List<String> expandForLevel(UUID villagerId, String professionId, long day, int level, List<BuySpec> pool, List<String> existingKeys) {
        int wanted = Math.min(Math.max(level, 1), pool.size());
        ArrayList<String> result = new ArrayList<String>(existingKeys);
        if (result.size() >= wanted) {
            return result;
        }
        for (BuySpec spec : TradeRotation.shuffled(villagerId, professionId, day, level, pool)) {
            if (result.size() >= wanted) break;
            if (result.contains(spec.key())) continue;
            result.add(spec.key());
        }
        return result;
    }

    public static List<BuySpec> shuffled(UUID villagerId, String professionId, long day, int level, List<BuySpec> pool) {
        ArrayList<BuySpec> result = new ArrayList<BuySpec>(pool);
        long seed = villagerId.getMostSignificantBits() ^ villagerId.getLeastSignificantBits() ^ day * 341873128712L ^ (long)professionId.hashCode() * 132897987541L ^ (long)level;
        Collections.shuffle(result, new Random(seed));
        return result;
    }
}

