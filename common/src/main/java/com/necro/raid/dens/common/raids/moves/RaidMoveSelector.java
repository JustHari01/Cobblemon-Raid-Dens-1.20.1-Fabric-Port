package com.necro.raid.dens.common.raids.moves;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.categories.DamageCategories;
import com.cobblemon.mod.common.api.moves.categories.DamageCategory;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.pokemon.FormData;
import com.necro.raid.dens.common.util.DoubleWeightedRandomMap;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Raid-specific move selection for Cobblemon 1.5.x. Later Cobblemon versions
 * expose this through their MoveSelector/MovesetBuilder API; that API is not
 * present in the Minecraft 1.20.1 line, so the same selectors are implemented
 * here against FormData's native learnset.
 */
@FunctionalInterface
public interface RaidMoveSelector {
    MoveTemplate choose(FormData form, int level, Set<MoveTemplate> chosenMoves);

    Map<String, RaidMoveSelector> SELECTORS = Map.ofEntries(
        Map.entry("level_up_primary", (form, level, chosen) -> getBest(getLevelUpMoves(form, level, chosen, form.getPrimaryType()), form)),
        Map.entry("level_up_secondary", (form, level, chosen) -> form.getSecondaryType() == null ? null : getBest(getLevelUpMoves(form, level, chosen, form.getSecondaryType()), form)),
        Map.entry("level_up_any", (form, level, chosen) -> getBest(getLevelUpMoves(form, level, chosen, null), form)),
        Map.entry("tm_primary", (form, level, chosen) -> getBest(getTMMoves(form, chosen, form.getPrimaryType()), form)),
        Map.entry("tm_secondary", (form, level, chosen) -> form.getSecondaryType() == null ? null : getBest(getTMMoves(form, chosen, form.getSecondaryType()), form)),
        Map.entry("tm_any", (form, level, chosen) -> getBest(getTMMoves(form, chosen, null), form)),
        Map.entry("move_primary", (form, level, chosen) -> getBest(getTMOrLevelUpMoves(form, level, chosen, form.getPrimaryType()), form)),
        Map.entry("move_secondary", (form, level, chosen) -> form.getSecondaryType() == null ? null : getBest(getTMOrLevelUpMoves(form, level, chosen, form.getSecondaryType()), form)),
        Map.entry("move_any", (form, level, chosen) -> getBest(getTMOrLevelUpMoves(form, level, chosen, null), form)),
        Map.entry("level_up_coverage", (form, level, chosen) -> getWeightedRandom(getLevelUpCoverage(form, level, chosen), form)),
        Map.entry("tm_coverage", (form, level, chosen) -> getWeightedRandom(getTMCoverage(form, chosen), form)),
        Map.entry("move_coverage", (form, level, chosen) -> getWeightedRandom(getTMOrLevelUpCoverage(form, level, chosen), form)),
        Map.entry("offensive_tm", (form, level, chosen) -> getWeightedRandom(getTMMoves(form, chosen, null), form))
    );

    private static Set<DamageCategory> getSuitableCategories(FormData form) {
        int attack = form.getBaseStats().getOrDefault(Stats.ATTACK, 0);
        int specialAttack = form.getBaseStats().getOrDefault(Stats.SPECIAL_ATTACK, 0);
        if (Math.abs(attack - specialAttack) <= 10) {
            return Set.of(DamageCategories.INSTANCE.getPHYSICAL(), DamageCategories.INSTANCE.getSPECIAL());
        }
        return Set.of(attack > specialAttack ? DamageCategories.INSTANCE.getPHYSICAL() : DamageCategories.INSTANCE.getSPECIAL());
    }

    private static Set<MoveTemplate> getLevelUpMoves(FormData form, int level, Set<MoveTemplate> chosen, ElementalType type) {
        return filterMoves(form.getMoves().getLevelUpMovesUpTo(level).stream(), form, chosen, type);
    }

    private static Set<MoveTemplate> getTMMoves(FormData form, Set<MoveTemplate> chosen, ElementalType type) {
        return filterMoves(form.getMoves().getTmMoves().stream(), form, chosen, type);
    }

    private static Set<MoveTemplate> getTMOrLevelUpMoves(FormData form, int level, Set<MoveTemplate> chosen, ElementalType type) {
        Set<MoveTemplate> moves = new HashSet<>(form.getMoves().getLevelUpMovesUpTo(level));
        moves.addAll(form.getMoves().getTmMoves());
        return filterMoves(moves.stream(), form, chosen, type);
    }

    private static Set<MoveTemplate> getLevelUpCoverage(FormData form, int level, Set<MoveTemplate> chosen) {
        return filterCoverage(form.getMoves().getLevelUpMovesUpTo(level).stream(), form, chosen);
    }

    private static Set<MoveTemplate> getTMCoverage(FormData form, Set<MoveTemplate> chosen) {
        return filterCoverage(form.getMoves().getTmMoves().stream(), form, chosen);
    }

    private static Set<MoveTemplate> getTMOrLevelUpCoverage(FormData form, int level, Set<MoveTemplate> chosen) {
        Set<MoveTemplate> moves = new HashSet<>(form.getMoves().getLevelUpMovesUpTo(level));
        moves.addAll(form.getMoves().getTmMoves());
        return filterCoverage(moves.stream(), form, chosen);
    }

    private static Set<MoveTemplate> filterMoves(Stream<MoveTemplate> moves, FormData form, Set<MoveTemplate> chosen, ElementalType type) {
        Set<DamageCategory> suitableCategories = getSuitableCategories(form);
        return moves.filter(move -> suitableCategories.contains(move.getDamageCategory()))
            .filter(move -> !chosen.contains(move))
            .filter(move -> type == null || move.getElementalType() == type)
            .collect(Collectors.toSet());
    }

    private static Set<MoveTemplate> filterCoverage(Stream<MoveTemplate> moves, FormData form, Set<MoveTemplate> chosen) {
        Set<DamageCategory> suitableCategories = getSuitableCategories(form);
        return moves.filter(move -> suitableCategories.contains(move.getDamageCategory()))
            .filter(move -> !chosen.contains(move))
            .filter(move -> chosen.stream().noneMatch(selected -> move.getElementalType() == selected.getElementalType()))
            .collect(Collectors.toSet());
    }

    private static MoveTemplate getBest(Set<MoveTemplate> moves, FormData form) {
        return moves.stream().max(Comparator.comparingDouble(move -> getMoveWeight(move, form))).orElse(null);
    }

    private static MoveTemplate getWeightedRandom(Set<MoveTemplate> moves, FormData form) {
        DoubleWeightedRandomMap<MoveTemplate> weightedMoves = new DoubleWeightedRandomMap<>();
        for (MoveTemplate move : moves) {
            double weight = getMoveWeight(move, form);
            if (weight > 0) weightedMoves.add(move, weight);
        }
        return weightedMoves.getRandom(Math.random()).orElse(null);
    }

    private static double getMoveWeight(MoveTemplate move, FormData form) {
        if (RaidMovesetBuilder.NEVER_MOVES.contains(move.getName())) return 0d;
        double weight = move.getPower() * move.getAccuracy();
        if (RaidMovesetBuilder.BAD_MOVES.contains(move.getName())) weight *= 0.5d;
        return weight;
    }
}
