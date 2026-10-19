package com.necro.raid.dens.common.registry;

import com.cobblemon.mod.common.api.battles.model.ai.BattleAI;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.api.moves.categories.DamageCategories;
import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.cobblemon.mod.common.battles.InBattleMove;
import com.cobblemon.mod.common.battles.MoveActionResponse;
import com.cobblemon.mod.common.battles.PassActionResponse;
import com.cobblemon.mod.common.battles.ShowdownActionResponse;
import com.cobblemon.mod.common.battles.ShowdownMoveset;
import com.cobblemon.mod.common.battles.Targetable;
import com.cobblemon.mod.common.battles.ai.RandomBattleAI;
import com.necro.raid.dens.common.compat.rctapi.RCTBattleAIImpl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** A move-scoring fallback for Cobblemon versions without StrongBattleAI. */
public final class RaidStrongBattleAI implements BattleAI {
    private final RandomBattleAI switchAi = new RandomBattleAI();

    @Override
    public ShowdownActionResponse choose(ActiveBattlePokemon pokemon, ShowdownMoveset moveset, boolean forceSwitch) {
        if (forceSwitch || pokemon.isGone()) return this.switchAi.choose(pokemon, moveset, forceSwitch);
        if (moveset == null) return PassActionResponse.INSTANCE;

        List<InBattleMove> usableMoves = new ArrayList<>();
        for (InBattleMove move : moveset.getMoves()) {
            if (!move.canBeUsed() || RCTBattleAIImpl.BLOCKED_MOVES.contains(move.id)) continue;
            List<Targetable> targets = move.mustBeUsed() ? null : move.getTarget().getTargetList().invoke(pokemon);
            if (targets != null && targets.isEmpty()) continue;
            usableMoves.add(move);
        }
        if (usableMoves.isEmpty()) return new MoveActionResponse("struggle", null, null);

        InBattleMove chosen = usableMoves.stream()
            .max(Comparator.comparingDouble(this::score))
            .orElse(usableMoves.get(0));
        List<Targetable> targets = chosen.mustBeUsed() ? null : chosen.getTarget().getTargetList().invoke(pokemon);
        if (targets == null || targets.isEmpty()) return new MoveActionResponse(chosen.id, null, null);

        List<Targetable> opponents = targets.stream().filter(target -> !target.isAllied(pokemon)).toList();
        List<Targetable> validTargets = opponents.isEmpty() ? targets : opponents;
        Targetable target = validTargets.get(ThreadLocalRandom.current().nextInt(validTargets.size()));
        return new MoveActionResponse(chosen.id, ((ActiveBattlePokemon) target).getPNX(), null);
    }

    private double score(InBattleMove move) {
        MoveTemplate template = Moves.INSTANCE.getByNameOrDummy(move.id);
        double accuracy = template.getAccuracy() < 0
            ? 1.0
            : Math.max(0.0, Math.min(1.0, template.getAccuracy() / 100.0));
        double priorityBonus = template.getPriority() * 5.0;
        double score = template.getDamageCategory() == DamageCategories.INSTANCE.getSTATUS()
            ? 35.0 + priorityBonus
            : template.getPower() * accuracy + priorityBonus;
        return score + ThreadLocalRandom.current().nextDouble() * 0.001;
    }
}
