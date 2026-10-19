package com.necro.raid.dens.common.mixins.raid;

import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.necro.raid.dens.common.util.IRaidBattleRegistry;
import com.necro.raid.dens.common.util.ITransformer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

@Mixin(BattleRegistry.class)
public abstract class BattleRegistryMixin implements IRaidBattleRegistry {
    @Shadow(remap = false) @Final private static ConcurrentHashMap<UUID, PokemonBattle> battleMap;

    @Override
    public PokemonBattle crd_getBattleByPokemon(PokemonEntity pokemon) {
        for (PokemonBattle battle : battleMap.values()) {
            for (ActiveBattlePokemon active : battle.getActivePokemon()) {
                BattlePokemon battlePokemon = active.getBattlePokemon();
                if (battlePokemon != null && battlePokemon.getEntity() == pokemon) return battle;
            }
        }
        return null;
    }

    @WrapOperation(
        method = "startShowdown",
        remap = false,
        at = @At(
            value = "INVOKE",
            target = "Lcom/cobblemon/mod/common/battles/BattleRegistry;packTeam(Ljava/util/List;)Ljava/lang/String;",
            remap = false
        )
    )
    private String packTeamInject(BattleRegistry instance, List<BattlePokemon> pokemonList, Operation<String> original) {
        BattleActor actor = pokemonList.get(0).getActor();
        BattlePokemon transformTarget = ((ITransformer) actor).crd_getTransformBattlePokemon();
        return original.call(instance, transformTarget == null ? pokemonList : List.of(transformTarget));
    }
}
