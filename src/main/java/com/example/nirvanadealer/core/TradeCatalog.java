package com.example.nirvanadealer.core;

import java.util.List;
import java.util.Set;

public final class TradeCatalog {
    private TradeCatalog() {
    }

    public static List<BuySpec> availablePoolFor(String professionId, int level, Set<String> availableItems) {
        return TradeCatalog.allSpecsFor(professionId).stream().filter(spec -> spec.minLevel() <= level).filter(spec -> availableItems.contains(spec.path())).toList();
    }

    public static List<BuySpec> allSpecsFor(String professionId) {
        String path = professionId.contains(":") ? professionId.substring(professionId.indexOf(':') + 1) : professionId;
        return switch (path) {
            case "farmer" -> List.of(TradeCatalog.s("hemp_seeds", 16, 1, 8, 2, 1), TradeCatalog.s("hemp", 12, 1, 7, 5, 2), TradeCatalog.s("weed", 6, 2, 6, 10, 2), TradeCatalog.s("hemp_cloth", 4, 2, 5, 15, 3), TradeCatalog.s("herbal_salve", 2, 3, 4, 20, 4), TradeCatalog.s("joint", 2, 3, 4, 25, 5));
            case "shepherd", "leatherworker" -> List.of(TradeCatalog.s("hemp_cloth", 4, 2, 6, 2, 1), TradeCatalog.s("hemp", 10, 1, 7, 5, 1), TradeCatalog.s("herbal_salve", 2, 3, 5, 10, 2), TradeCatalog.s("joint", 2, 3, 4, 15, 3), TradeCatalog.s("weed_brownie", 2, 3, 4, 20, 4), TradeCatalog.s("stuffed_pipe", 1, 4, 3, 25, 5));
            case "cleric" -> List.of(TradeCatalog.s("herbal_salve", 2, 3, 6, 2, 1), TradeCatalog.s("weed", 5, 2, 6, 5, 1), TradeCatalog.s("joint", 2, 3, 5, 10, 2), TradeCatalog.s("suspicious_pipe", 1, 5, 4, 15, 3), TradeCatalog.s("potion_bong", 1, 7, 2, 25, 5), TradeCatalog.s("weed_brownie", 2, 3, 4, 20, 4));
            case "mason", "toolsmith", "weaponsmith", "armorer" -> List.of(TradeCatalog.s("old_pipe", 1, 2, 6, 2, 1), TradeCatalog.s("hemp_cloth", 4, 2, 6, 5, 1), TradeCatalog.s("bong", 1, 4, 5, 10, 2), TradeCatalog.s("stuffed_pipe", 1, 4, 4, 15, 3), TradeCatalog.s("suspicious_pipe", 1, 6, 3, 20, 4), TradeCatalog.s("potion_bong", 1, 8, 2, 25, 5));
            case "fisherman", "fletcher" -> List.of(TradeCatalog.s("hemp", 10, 1, 7, 2, 1), TradeCatalog.s("hemp_cloth", 4, 2, 6, 5, 1), TradeCatalog.s("weed", 6, 2, 6, 10, 2), TradeCatalog.s("old_pipe", 1, 3, 5, 15, 3), TradeCatalog.s("joint", 2, 3, 4, 20, 4), TradeCatalog.s("stuffed_pipe", 1, 5, 3, 25, 5));
            case "butcher" -> List.of(TradeCatalog.s("weed_brownie", 2, 3, 6, 2, 1), TradeCatalog.s("weed", 6, 2, 6, 5, 1), TradeCatalog.s("hemp", 10, 1, 7, 10, 2), TradeCatalog.s("joint", 2, 3, 5, 15, 3), TradeCatalog.s("herbal_salve", 2, 3, 4, 20, 4), TradeCatalog.s("stuffed_pipe", 1, 5, 3, 25, 5));
            case "librarian", "cartographer" -> List.of(TradeCatalog.s("hemp_cloth", 4, 2, 6, 2, 1), TradeCatalog.s("joint", 2, 3, 6, 5, 1), TradeCatalog.s("weed_brownie", 2, 3, 5, 10, 2), TradeCatalog.s("weed", 5, 2, 5, 15, 3), TradeCatalog.s("old_pipe", 1, 3, 4, 20, 4), TradeCatalog.s("suspicious_pipe", 1, 6, 2, 25, 5));
            default -> List.of(TradeCatalog.s("weed", 5, 2, 6, 2, 1), TradeCatalog.s("joint", 2, 3, 6, 5, 1), TradeCatalog.s("weed_brownie", 2, 3, 5, 10, 2), TradeCatalog.s("herbal_salve", 2, 3, 4, 15, 3), TradeCatalog.s("stuffed_pipe", 1, 5, 3, 20, 4), TradeCatalog.s("suspicious_pipe", 1, 6, 2, 25, 5));
        };
    }

    private static BuySpec s(String path, int input, int emeralds, int maxUses, int xp, int minLevel) {
        return new BuySpec(path, input, emeralds, maxUses, xp, minLevel);
    }
}

