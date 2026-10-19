package com.necro.raid.dens.fabric.mixins.msd;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.github.yajatkaul.mega_showdown.event.CobbleEvents;
import com.github.yajatkaul.mega_showdown.gimmick.MegaGimmick;
import com.necro.raid.dens.common.util.IRaidAccessor;
import com.necro.raid.dens.common.util.IRaidBattle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CobbleEvents.class)
public class CobbleEventsMixin {
    @Inject(method = "terrastallizationUsed", at = @At("HEAD"), remap = false, cancellable = true)
    private static void terrastallizationUsedInject(@Coerce Object event, CallbackInfo ci) {
        PokemonBattle battle = getBattle(event);
        if (battle == null) return;
        if (!((IRaidBattle) battle).crd_isRaidBattle()) return;
        PokemonEntity pokemon = getPokemonEntity(event);
        if (pokemon == null) return;
        else if (!((IRaidAccessor) pokemon).crd_isRaidBoss()) return;
        ci.cancel();
    }

    @Inject(method = "dynamaxStarted", at = @At("HEAD"), remap = false, cancellable = true)
    private static void dynamaxStartedInject(PokemonBattle battle, BattlePokemon battlePokemon, Boolean gmax, CallbackInfo ci) {
        if (!((IRaidBattle) battle).crd_isRaidBattle()) return;
        PokemonEntity pokemon = battlePokemon.getEntity();
        if (pokemon == null) return;
        else if (!((IRaidAccessor) pokemon).crd_isRaidBoss()) return;
        ci.cancel();
    }

    @Inject(method = "megaEvolution", at = @At("HEAD"), remap = false, cancellable = true)
    private static void megaEvolutionInject(@Coerce Object event, CallbackInfo ci) {
        PokemonBattle battle = getBattle(event);
        if (battle == null || !((IRaidBattle) battle).crd_isRaidBattle()) return;
        PokemonEntity pokemon = getPokemonEntity(event);
        if (pokemon == null) return;
        else if (!((IRaidAccessor) pokemon).crd_isRaidBoss()) return;
        else if (!MegaGimmick.isMega(pokemon.getPokemon())) return;
        ci.cancel();
    }

    @Inject(method = "formChanged", at = @At("HEAD"), remap = false, cancellable = true)
    private static void formChangedInject(@Coerce Object event, CallbackInfo ci) {
        PokemonBattle battle = getBattle(event);
        if (battle == null || !((IRaidBattle) battle).crd_isRaidBattle()) return;
        PokemonEntity pokemon = getPokemonEntity(event);
        if (pokemon == null) return;
        else if (!((IRaidAccessor) pokemon).crd_isRaidBoss()) return;
        else if (!pokemon.getPokemon().getForm().formOnlyShowdownId().equals(getString(event, "getFormeName"))) return;
        ci.cancel();
    }

    private static PokemonBattle getBattle(Object event) {
        Object battle = invoke(event, "getBattle");
        return battle instanceof PokemonBattle pokemonBattle ? pokemonBattle : null;
    }

    private static PokemonEntity getPokemonEntity(Object event) {
        Object pokemon = invoke(event, "getPokemon");
        if (pokemon instanceof BattlePokemon battlePokemon) return battlePokemon.getEntity();
        if (pokemon instanceof PokemonEntity entity) return entity;
        Object entity = invoke(pokemon, "getEntity");
        return entity instanceof PokemonEntity pokemonEntity ? pokemonEntity : null;
    }

    private static String getString(Object target, String accessor) {
        Object value = invoke(target, accessor);
        return value instanceof String string ? string : "";
    }

    private static Object invoke(Object target, String accessor) {
        if (target == null) return null;
        try {
            return target.getClass().getMethod(accessor).invoke(target);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }
}
