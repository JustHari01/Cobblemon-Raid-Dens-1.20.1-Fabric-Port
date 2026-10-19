package com.necro.raid.dens.common.loot.function;

import com.necro.raid.dens.common.compat.ModCompat;
import com.necro.raid.dens.common.compat.shadowedhearts.RaidDensShadowedHeartsCompat;
import com.necro.raid.dens.common.components.ModComponents;
import com.necro.raid.dens.common.data.raid.RaidTier;
import com.necro.raid.dens.common.loot.context.RaidLootContexts;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;

public class ShadowShardsFunction extends RaidLootConditionalFunction {

    public ShadowShardsFunction(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    public @NotNull LootItemFunctionType getType() {
        return RaidLootFunctions.SHADOW_SHARDS_FUNCTION.value();
    }

    @Override
    protected @NotNull ItemStack run(@NotNull ItemStack itemStack, @NotNull LootContext lootContext) {
        if (!ModCompat.SHADOWED_HEARTS.isLoaded()) return itemStack;

        ItemStack raidPouch = lootContext.getParamOrNull(RaidLootContexts.RAID_POUCH);
        if (raidPouch == null) return itemStack;

        RaidTier raidTier = ModComponents.get(raidPouch, ModComponents.TIER_COMPONENT);
        if (raidTier == null) return itemStack;
        return RaidDensShadowedHeartsCompat.getShadowShard();
    }

    public static Builder<?> apply() {
        return simpleBuilder(ShadowShardsFunction::new);
    }
}
