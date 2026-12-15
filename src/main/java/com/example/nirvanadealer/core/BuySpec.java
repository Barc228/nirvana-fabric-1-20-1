package com.example.nirvanadealer.core;

public record BuySpec(String path, int inputCount, int emeraldCount, int maxUses, int villagerXp, int minLevel) {
    public String key() {
        return this.path + ":" + this.inputCount + ":" + this.emeraldCount + ":" + this.maxUses + ":" + this.villagerXp + ":" + this.minLevel;
    }
}

