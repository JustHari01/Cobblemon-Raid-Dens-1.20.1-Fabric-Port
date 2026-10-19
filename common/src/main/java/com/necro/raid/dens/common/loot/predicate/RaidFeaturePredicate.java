package com.necro.raid.dens.common.loot.predicate;

import com.mojang.serialization.Codec;
import com.necro.raid.dens.common.components.ModComponents;
import net.minecraft.world.item.ItemStack;

public record RaidFeaturePredicate(String feature) {
    public static final Codec<RaidFeaturePredicate> CODEC;

    public boolean matches(ItemStack itemStack) {
        String feature = ModComponents.get(itemStack, ModComponents.FEATURE_COMPONENT);
        if (feature == null) return false;
        return this.feature.equalsIgnoreCase(feature);
    }

    public static RaidFeaturePredicate ofFeature(String feature) {
        return new RaidFeaturePredicate(feature);
    }

    static {
        CODEC = Codec.STRING.xmap(RaidFeaturePredicate::new, RaidFeaturePredicate::feature);
    }
}
