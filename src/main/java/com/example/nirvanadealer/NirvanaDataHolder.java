package com.example.nirvanadealer;

import net.minecraft.nbt.CompoundTag;

/** Реализуется жителем через VillagerMixin: изменяемый тег, который сохраняется вместе с сущностью. */
public interface NirvanaDataHolder {
    CompoundTag nirvanadealer$getData();
}
