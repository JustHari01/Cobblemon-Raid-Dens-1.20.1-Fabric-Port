package com.necro.raid.dens.common.advancements;

import com.google.gson.JsonObject;
import com.necro.raid.dens.common.CobblemonRaidDens;
import com.necro.raid.dens.common.data.raid.RaidTier;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.Optional;

public class RaidTierTrigger extends SimpleCriterionTrigger<RaidTierTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation(CobblemonRaidDens.MOD_ID, "completed_tier");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected TriggerInstance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        Optional<RaidTier> tier = Optional.empty();
        if (json.has("tier")) {
            String name = json.get("tier").getAsString();
            tier = Arrays.stream(RaidTier.values()).filter(value -> value.getSerializedName().equals(name)).findFirst();
        }
        return new TriggerInstance(player, tier);
    }

    public void trigger(ServerPlayer player, RaidTier tier) {
        this.trigger(player, instance -> instance.matches(tier));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Optional<RaidTier> tier;

        public TriggerInstance(ContextAwarePredicate player, Optional<RaidTier> tier) {
            super(ID, player);
            this.tier = tier;
        }

        public boolean matches(RaidTier tier) {
            return this.tier.filter(value -> value == tier).isPresent();
        }

        @Override
        public JsonObject serializeToJson(net.minecraft.advancements.critereon.SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            this.tier.ifPresent(value -> json.addProperty("tier", value.getSerializedName()));
            return json;
        }

        public static Criterion tier(RaidTier tier) {
            return new Criterion(new TriggerInstance(ContextAwarePredicate.ANY, Optional.of(tier)));
        }
    }
}
