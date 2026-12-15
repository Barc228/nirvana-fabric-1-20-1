package com.example.nirvanadealer;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Optional;

public final class NirvanaItemHelper {
    public static final String NAMESPACE = "nirvana";

    private NirvanaItemHelper() {
    }

    public static Optional<Item> findItem(String path) {
        ResourceLocation id = new ResourceLocation(NAMESPACE, path);
        return BuiltInRegistries.ITEM.getOptional(id).filter(item -> item != Items.AIR);
    }

    public static boolean exists(String path) {
        return findItem(path).isPresent();
    }

    public static boolean isNirvana(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && NAMESPACE.equals(id.getNamespace());
    }

    public static String path(ItemStack stack) {
        if (!isNirvana(stack)) {
            return "";
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id == null ? "" : id.getPath();
    }
}
