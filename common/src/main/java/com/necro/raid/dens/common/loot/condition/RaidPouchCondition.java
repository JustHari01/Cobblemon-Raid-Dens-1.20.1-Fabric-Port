package com.necro.raid.dens.common.loot.condition;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import com.necro.raid.dens.common.data.raid.RaidTier;
import com.necro.raid.dens.common.data.raid.RaidType;
import com.necro.raid.dens.common.loot.context.RaidLootContexts;
import com.necro.raid.dens.common.loot.predicate.RaidFeaturePredicate;
import com.necro.raid.dens.common.loot.predicate.RaidTierPredicate;
import com.necro.raid.dens.common.loot.predicate.RaidTypePredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public record RaidPouchCondition(Optional<RaidTierPredicate> tier, Optional<RaidTypePredicate> type, Optional<RaidFeaturePredicate> feature) implements LootItemCondition {
    public static final MapCodec<RaidPouchCondition> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            RaidTierPredicate.CODEC.optionalFieldOf("tier").forGetter(RaidPouchCondition::tier),
            RaidTypePredicate.CODEC.optionalFieldOf("type").forGetter(RaidPouchCondition::type),
            RaidFeaturePredicate.CODEC.optionalFieldOf("feature").forGetter(RaidPouchCondition::feature)
        ).apply(instance, RaidPouchCondition::new));
    public static final LootItemConditionType TYPE = new LootItemConditionType(new Serializer<RaidPouchCondition>() {
        @Override
        public void serialize(JsonObject json, RaidPouchCondition value, JsonSerializationContext context) {
            CODEC.codec().encodeStart(JsonOps.INSTANCE, value).result()
                .orElseThrow(() -> new JsonSyntaxException("Unable to encode raid pouch condition"))
                .getAsJsonObject().entrySet().forEach(entry -> json.add(entry.getKey(), entry.getValue()));
        }

        @Override
        public RaidPouchCondition deserialize(JsonObject json, JsonDeserializationContext context) {
            return CODEC.codec().parse(JsonOps.INSTANCE, json).result()
                .orElseThrow(() -> new JsonSyntaxException("Invalid raid pouch condition: " + json));
        }
    });

    @Override
    public @NotNull LootItemConditionType getType() {
        return TYPE;
    }

    @Override
    public boolean test(LootContext lootContext) {
        ItemStack itemStack = lootContext.getParam(RaidLootContexts.RAID_POUCH);
        return this.tier().map(p -> p.matches(itemStack)).orElse(true)
            && this.type().map(p -> p.matches(itemStack)).orElse(true)
            && this.feature().map(p -> p.matches(itemStack)).orElse(true);
    }

    public static LootItemCondition.Builder matches(@Nullable RaidTier tier, @Nullable RaidType type, @Nullable String feature) {
        return () -> new RaidPouchCondition(
            tier == null ? Optional.empty() : Optional.of(RaidTierPredicate.ofTier(tier)),
            type == null ? Optional.empty() : Optional.of(RaidTypePredicate.ofType(type)),
            feature == null ? Optional.empty() : Optional.of(RaidFeaturePredicate.ofFeature(feature))
        );
    }

    public static LootItemCondition.Builder matches(@Nullable String feature) {
        return matches(null, null, feature);
    }
}
