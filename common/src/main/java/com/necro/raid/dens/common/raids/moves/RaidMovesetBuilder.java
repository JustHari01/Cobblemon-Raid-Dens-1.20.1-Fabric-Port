package com.necro.raid.dens.common.raids.moves;

import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.moves.Moves;
import com.cobblemon.mod.common.pokemon.FormData;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Builds the four raid moves using the original raid selector data. */
public class RaidMovesetBuilder {
    private final List<String> slot1;
    private final List<String> slot2;
    private final List<String> slot3;
    private final List<String> slot4;

    public RaidMovesetBuilder(List<String> slot1, List<String> slot2, List<String> slot3, List<String> slot4) {
        this.slot1 = slot1;
        this.slot2 = slot2;
        this.slot3 = slot3;
        this.slot4 = slot4;
    }

    public static RaidMovesetBuilder fromList(List<List<String>> builder) {
        List<String> slot1 = !builder.isEmpty() ? builder.get(0) : List.of("none");
        List<String> slot2 = builder.size() >= 2 ? builder.get(1) : List.of("none");
        List<String> slot3 = builder.size() >= 3 ? builder.get(2) : List.of("none");
        List<String> slot4 = builder.size() >= 4 ? builder.get(3) : List.of("none");
        return new RaidMovesetBuilder(slot1, slot2, slot3, slot4);
    }

    public static RaidMovesetBuilder defaultFor(String id) {
        List<List<String>> slots = switch (id) {
            case "raid_2" -> List.of(
                List.of("level_up_primary", "level_up_secondary", "level_up_any"),
                List.of("level_up_secondary", "level_up_any"),
                List.of("level_up_coverage", "level_up_any"),
                List.of("tm_coverage", "offensive_tm", "level_up_coverage", "level_up_any")
            );
            case "raid_3" -> List.of(
                List.of("move_primary", "move_any"),
                List.of("move_secondary", "move_any"),
                List.of("move_coverage", "move_any"),
                List.of("tm_coverage", "offensive_tm", "move_any")
            );
            default -> List.of(
                List.of("level_up_primary", "level_up_secondary", "level_up_any"),
                List.of("level_up_secondary", "level_up_any"),
                List.of("level_up_coverage", "level_up_any"),
                List.of("level_up_coverage", "level_up_any")
            );
        };
        return fromList(slots);
    }

    public List<MoveTemplate> build(FormData form, int level) {
        Set<MoveTemplate> chosenMoves = new LinkedHashSet<>();
        parseMoveOrMoveSelector(form, level, this.slot1, chosenMoves);
        parseMoveOrMoveSelector(form, level, this.slot2, chosenMoves);
        parseMoveOrMoveSelector(form, level, this.slot3, chosenMoves);
        parseMoveOrMoveSelector(form, level, this.slot4, chosenMoves);
        return new ArrayList<>(chosenMoves);
    }

    private void parseMoveOrMoveSelector(FormData form, int level, List<String> selectors, Set<MoveTemplate> chosenMoves) {
        for (String moveOrSelector : selectors) {
            RaidMoveSelector selector = RaidMoveSelector.SELECTORS.get(moveOrSelector);
            MoveTemplate move = selector == null
                ? Moves.INSTANCE.getByName(moveOrSelector)
                : selector.choose(form, level, chosenMoves);
            if (move != null) {
                chosenMoves.add(move);
                return;
            }
        }
    }

    static final Set<String> NEVER_MOVES = Set.of(
        "blastburn", "eternabeam", "frenzyplant", "gigaimpact", "hydrocannon",
        "hyperbeam", "meteorassault", "prismaticlaser", "roaroftime", "rockwrecker",
        "lastresort", "poltergeist", "skydrop", "dreameater", "snore"
    );

    static final Set<String> BAD_MOVES = Set.of(
        "superpower", "dracometeor", "fleurcannon", "leafstorm", "makeitrain",
        "overheat", "psychoboost", "futuresight", "doomdesire"
    );
}
