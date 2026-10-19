package com.necro.raid.dens.common.compat.shadowedhearts;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.jayemceekay.shadowedhearts.ShadowService;
import com.jayemceekay.shadowedhearts.config.ShadowedHeartsConfigs;
import com.jayemceekay.shadowedhearts.core.ModItems;
import com.jayemceekay.shadowedhearts.server.AuraBroadcastQueue;
import com.jayemceekay.shadowedhearts.server.WildShadowSpawnListener;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.*;

public class RaidDensShadowedHeartsCompat {
    public static void setShadowBoss(Pokemon pokemon, PokemonEntity pokemonEntity) {
        ShadowService.setShadow(pokemon, pokemonEntity, true);
        AuraBroadcastQueue.queueBroadcast(pokemonEntity, 2.5F, Integer.MAX_VALUE);
    }

    public static void setShadowReward(Pokemon pokemon) {
        ShadowService.setShadow(pokemon, null, true);
        WildShadowSpawnListener.assignShadowMoves(pokemon);
    }

    public static ItemStack getShadowShard() {
        return ModItems.SHADOW_SHARD.get().getDefaultInstance();
    }

    public static ItemStack getRandomScent() {
        List<Item> scents = new ArrayList<>(List.of(ModItems.JOY_SCENT.get(), ModItems.VIVID_SCENT.get(), ModItems.EXCITE_SCENT.get()));
        if (ShadowedHeartsConfigs.getInstance().getShadowConfig().expandedScentSystemEnabled()) {
            scents.addAll(List.of(
                ModItems.TRANQUIL_SCENT.get(),
                ModItems.MEADOW_SCENT.get(),
                ModItems.SPARK_SCENT.get(),
                ModItems.FOCUS_SCENT.get(),
                ModItems.FAMILIAR_SCENT.get(),
                ModItems.COMFORT_SCENT.get(),
                ModItems.HEARTH_SCENT.get(),
                ModItems.INSIGHT_SCENT.get(),
                ModItems.LUCID_SCENT.get(),
                ModItems.GROUNDING_SCENT.get(),
                ModItems.STEADY_SCENT.get(),
                ModItems.RESOLVE_SCENT.get()
            ));
        }
        Collections.shuffle(scents);
        return scents.get(0).getDefaultInstance();
    }
}
