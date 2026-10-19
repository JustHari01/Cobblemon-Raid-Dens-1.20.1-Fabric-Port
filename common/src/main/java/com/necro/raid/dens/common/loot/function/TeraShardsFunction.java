package com.necro.raid.dens.common.loot.function;

import com.necro.raid.dens.common.compat.ModCompat;
import com.necro.raid.dens.common.compat.megashowdown.RaidDensMSDCompat;
import com.necro.raid.dens.common.components.ModComponents;
import com.necro.raid.dens.common.data.raid.RaidTier;
import com.necro.raid.dens.common.data.raid.RaidType;
import com.necro.raid.dens.common.loot.context.RaidLootContexts;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;

public class TeraShardsFunction extends RaidLootConditionalFunction {

    public TeraShardsFunction(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    public @NotNull LootItemFunctionType getType() {
        return RaidLootFunctions.TERA_SHARDS_FUNCTION.value();
    }

    @Override
    protected @NotNull ItemStack run(@NotNull ItemStack itemStack, @NotNull LootContext lootContext) {
        if (!ModCompat.MEGA_SHOWDOWN.isLoaded()) return itemStack;

        ItemStack raidPouch = lootContext.getParamOrNull(RaidLootContexts.RAID_POUCH);
        if (raidPouch == null) return itemStack;

        RaidTier raidTier = ModComponents.get(raidPouch, ModComponents.TIER_COMPONENT);
        RaidType raidType = ModComponents.get(raidPouch, ModComponents.TYPE_COMPONENT);
        if (raidTier == null || raidType == null || raidType == RaidType.NONE) return itemStack;
        return RaidDensMSDCompat.getTeraShard(raidType);
    }

    public static LootItemConditionalFunction.Builder<?> apply() {
        return simpleBuilder(TeraShardsFunction::new);
    }
}
