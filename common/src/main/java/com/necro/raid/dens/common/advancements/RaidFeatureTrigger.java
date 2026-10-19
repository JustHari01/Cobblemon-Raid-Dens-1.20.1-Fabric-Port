package com.necro.raid.dens.common.advancements;

import com.google.gson.JsonObject;
import com.necro.raid.dens.common.CobblemonRaidDens;
import com.necro.raid.dens.common.compat.ModCompat;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class RaidFeatureTrigger extends SimpleCriterionTrigger<RaidFeatureTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation(CobblemonRaidDens.MOD_ID, "completed_feature");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected TriggerInstance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        String feature = json.has("feature") ? json.get("feature").getAsString() : null;
        return new TriggerInstance(player, Optional.ofNullable(feature));
    }

    public void trigger(ServerPlayer player, String feature) {
        this.trigger(player, instance -> instance.matches(feature));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Optional<String> feature;

        public TriggerInstance(ContextAwarePredicate player, Optional<String> feature) {
            super(ID, player);
            this.feature = feature;
        }

        public boolean matches(String feature) {
            return ModCompat.MEGA_SHOWDOWN.isLoaded() && this.feature.filter(value -> value.equalsIgnoreCase(feature)).isPresent();
        }

        @Override
        public JsonObject serializeToJson(net.minecraft.advancements.critereon.SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            this.feature.ifPresent(value -> json.addProperty("feature", value));
            return json;
        }

        public static Criterion feature(String feature) {
            return new Criterion(new TriggerInstance(ContextAwarePredicate.ANY, Optional.of(feature)));
        }
    }
}
