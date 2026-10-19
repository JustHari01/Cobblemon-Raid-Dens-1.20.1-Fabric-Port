package com.necro.raid.dens.common.advancements;

import com.necro.raid.dens.common.CobblemonRaidDens;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import com.google.gson.JsonObject;

public class JoinRaidDenTrigger extends SimpleCriterionTrigger<JoinRaidDenTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation(CobblemonRaidDens.MOD_ID, "joined_raid");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected TriggerInstance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return new TriggerInstance(player);
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, instance -> true);
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        public TriggerInstance(ContextAwarePredicate player) {
            super(ID, player);
        }

        public static Criterion joinRaidDen() {
            return new Criterion(new TriggerInstance(ContextAwarePredicate.ANY));
        }
    }
}
