package com.example.nirvanadealer.mixin;

import com.example.nirvanadealer.NirvanaDataHolder;
import com.example.nirvanadealer.VillagerLifecycleHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
public abstract class VillagerMixin implements NirvanaDataHolder {
    @Unique
    private static final String NIRVANADEALER_KEY = "NirvanaDealerExpansion";

    @Unique
    private CompoundTag nirvanadealer$data = new CompoundTag();

    @Override
    public CompoundTag nirvanadealer$getData() {
        return this.nirvanadealer$data;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void nirvanadealer$save(CompoundTag tag, CallbackInfo ci) {
        tag.put(NIRVANADEALER_KEY, this.nirvanadealer$data.copy());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void nirvanadealer$load(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains(NIRVANADEALER_KEY, 10)) {
            this.nirvanadealer$data = tag.getCompound(NIRVANADEALER_KEY).copy();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void nirvanadealer$afterTick(CallbackInfo ci) {
        VillagerLifecycleHandler.onVillagerTick((Villager) (Object) this);
    }
}
