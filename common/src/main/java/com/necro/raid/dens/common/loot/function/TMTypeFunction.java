package com.necro.raid.dens.common.loot.function;

import com.necro.raid.dens.common.components.ModComponents;
import com.necro.raid.dens.common.data.raid.RaidTier;
import com.necro.raid.dens.common.data.raid.RaidType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.NotNull;

public class TMTypeFunction extends RaidLootConditionalFunction {

    public TMTypeFunction(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    public @NotNull LootItemFunctionType getType() {
        return RaidLootFunctions.TM_TYPE_FUNCTION.value();
    }

    @Override
    protected @NotNull ItemStack run(@NotNull ItemStack itemStack, LootContext lootContext) {
        Entity entity = lootContext.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (entity == null) return itemStack;
        if (!(entity instanceof LivingEntity livingEntity)) return itemStack;
        ItemStack heldItem = livingEntity.getMainHandItem();

        RaidTier raidTier;
        if (ModComponents.has(heldItem, ModComponents.TIER_COMPONENT)) {
            raidTier = ModComponents.get(heldItem, ModComponents.TIER_COMPONENT);
        }
        else return itemStack;

        RaidType raidType;
        if (ModComponents.has(heldItem, ModComponents.TYPE_COMPONENT)) {
            raidType = ModComponents.get(heldItem, ModComponents.TYPE_COMPONENT);
        }
        else return itemStack;
        assert raidTier != null && raidType != null;
        if (raidType == RaidType.NONE) return itemStack;

        return this.getTM(raidType, lootContext.getRandom(), itemStack);
    }

    public static Builder<?> apply() {
        return simpleBuilder(TMTypeFunction::new);
    }

    private ItemStack getTM(RaidType raidType, RandomSource randomSource, ItemStack fallback) {
        // Cobblemon 1.5.2 (the supported 1.20.1 dependency) has no Technical
        // Machine item API. Keep the loot entry intact rather than replacing it
        // with an invalid item; newer Cobblemon versions provide typed TMs.
        return fallback;
    }
}
