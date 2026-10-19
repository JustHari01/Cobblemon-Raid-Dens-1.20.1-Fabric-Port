package com.necro.raid.dens.common.advancements;

import com.google.gson.JsonObject;
import com.necro.raid.dens.common.CobblemonRaidDens;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public class RaidShinyTrigger extends SimpleCriterionTrigger<RaidShinyTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation(CobblemonRaidDens.MOD_ID, "shiny_from_raid");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected TriggerInstance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        Boolean shiny = json.has("shiny") ? json.get("shiny").getAsBoolean() : null;
        return new TriggerInstance(player, Optional.ofNullable(shiny));
    }

    public void trigger(ServerPlayer player, boolean shiny) {
        this.trigger(player, instance -> instance.matches(shiny));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Optional<Boolean> shiny;

        public TriggerInstance(ContextAwarePredicate player, Optional<Boolean> shiny) {
            super(ID, player);
            this.shiny = shiny;
        }

        public boolean matches(boolean shiny) {
            return this.shiny.filter(value -> value == shiny).isPresent();
        }

        @Override
        public JsonObject serializeToJson(net.minecraft.advancements.critereon.SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            this.shiny.ifPresent(value -> json.addProperty("shiny", value));
            return json;
        }

        public static Criterion shiny(boolean shiny) {
            return new Criterion(new TriggerInstance(ContextAwarePredicate.ANY, Optional.of(shiny)));
        }
    }
}
