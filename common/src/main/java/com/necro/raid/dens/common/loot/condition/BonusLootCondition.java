package com.necro.raid.dens.common.loot.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import com.necro.raid.dens.common.loot.context.RaidLootContexts;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public record BonusLootCondition(Optional<Boolean> apply) implements LootItemCondition {
    public static final MapCodec<BonusLootCondition> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            Codec.BOOL.optionalFieldOf("apply").forGetter(BonusLootCondition::apply)
        ).apply(instance, BonusLootCondition::new));
    public static final LootItemConditionType TYPE = new LootItemConditionType(new Serializer<BonusLootCondition>() {
        @Override
        public void serialize(JsonObject json, BonusLootCondition value, JsonSerializationContext context) {
            CODEC.codec().encodeStart(JsonOps.INSTANCE, value).result()
                .orElseThrow(() -> new JsonSyntaxException("Unable to encode bonus loot condition"))
                .getAsJsonObject().entrySet().forEach(entry -> json.add(entry.getKey(), entry.getValue()));
        }

        @Override
        public BonusLootCondition deserialize(JsonObject json, JsonDeserializationContext context) {
            return CODEC.codec().parse(JsonOps.INSTANCE, json).result()
                .orElseThrow(() -> new JsonSyntaxException("Invalid bonus loot condition: " + json));
        }
    });

    @Override
    public @NotNull LootItemConditionType getType() {
        return TYPE;
    }

    @Override
    public boolean test(LootContext lootContext) {
        boolean apply = lootContext.getParam(RaidLootContexts.BONUS_LOOT);
        return this.apply().map(p -> p == apply).orElse(false);
    }

    public static Builder matches(@Nullable Boolean apply) {
        return () -> new BonusLootCondition(apply == null ? Optional.empty() : Optional.of(apply));
    }
}
