package com.necro.raid.dens.common.showdown;

import com.cobblemon.mod.common.battles.ShowdownInterpreter;
import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.battles.dispatch.InstructionSet;
import com.cobblemon.mod.common.battles.dispatch.InterpreterInstruction;
import com.necro.raid.dens.common.mixins.showdown.ShowdownInterpreterAccessor;
import com.necro.raid.dens.common.showdown.instructions.*;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.functions.Function6;

import java.util.Iterator;
import java.util.Map;

public class RaidDensShowdownRegistry {
    public static void registerInstructions() {
        Map<String, Function4<PokemonBattle, InstructionSet, BattleMessage, Iterator<BattleMessage>, InterpreterInstruction>> updates = ShowdownInterpreterAccessor.crd_getUpdateInstructionParser();
        Map<String, Function6<PokemonBattle, BattleActor, InstructionSet, BattleMessage, BattleMessage, Iterator<BattleMessage>, InterpreterInstruction>> splits = ShowdownInterpreterAccessor.crd_getSplitInstructionParser();
        updates.put("cheer", (battle, instruction, message, messageIterator) ->
            new CheerInstruction(message)
        );

        updates.put("cheerboost", (battle, instruction, message, messageIterator) ->
            new CheerBoostInstruction(battle, message)
        );
        updates.put("clearboss", (battle, instruction, message, messageIterator) ->
            new ResetBossInstruction(battle, message)
        );
        updates.put("clearplayer", (battle, instruction, message, messageIterator) ->
            new ResetPlayerInstruction(battle, message)
        );
        updates.put("raidenergy", (battle, instruction, message, messageIterator) ->
            new RaidEnergyInstruction(battle, message)
        );
        updates.put("playerjoin", (battle, instruction, message, messageIterator) ->
            new PlayerJoinInstruction(battle, message)
        );
        updates.put("shieldadd", (battle, instruction, message, messageIterator) ->
            new ShieldAddInstruction(battle, message)
        );
        updates.put("shieldremove", (battle, instruction, message, messageIterator) ->
            new ShieldRemoveInstruction(battle, message)
        );
        updates.put("donothing", (battle, instruction, message, messageIterator) ->
            new DoNothingInstruction()
        );
        updates.put("-raidboost", (battle, instruction, message, messageIterator) ->
            new RaidBoostInstruction(battle, message, true)
        );
        updates.put("-raidunboost", (battle, instruction, message, messageIterator) ->
            new RaidBoostInstruction(battle, message, false)
        );

        splits.put("-raiddamage", (battle, actor, instruction, publicMessage, privateMessage, messageIterator) ->
            new RaidDamageInstruction(instruction, actor, publicMessage, privateMessage)
        );
        splits.put("-raidheal", (battle, actor, instruction, publicMessage, privateMessage, messageIterator) ->
            new RaidHealInstruction(actor, publicMessage, privateMessage)
        );
    }
}
