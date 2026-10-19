package com.necro.raid.dens.common.util;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;

public interface IRaidBattleRegistry {
    PokemonBattle crd_getBattleByPokemon(PokemonEntity pokemon);
}
