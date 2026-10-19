package com.necro.raid.dens.common.loot.function;

import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/** Base class exposing inherited conditions to the Minecraft 1.20.1 serializer. */
public abstract class RaidLootConditionalFunction extends LootItemConditionalFunction {
    private final LootItemCondition[] raidConditions;

    protected RaidLootConditionalFunction(LootItemCondition[] conditions) {
        super(conditions);
        this.raidConditions = conditions.clone();
    }

    public final LootItemCondition[] getRaidConditions() {
        return this.raidConditions.clone();
    }
}
