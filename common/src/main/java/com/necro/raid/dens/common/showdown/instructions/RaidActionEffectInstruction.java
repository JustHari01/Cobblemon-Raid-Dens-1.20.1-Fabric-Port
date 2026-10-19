package com.necro.raid.dens.common.showdown.instructions;

import com.bedrockk.molang.runtime.MoLangRuntime;
import com.cobblemon.mod.common.battles.dispatch.ActionEffectInstruction;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;

/** Bridges Cobblemon's Kotlin default method for Java-defined raid instructions. */
public abstract class RaidActionEffectInstruction implements ActionEffectInstruction {
    @Override
    public void invoke(PokemonBattle battle) {
        ActionEffectInstruction.DefaultImpls.invoke(this, battle);
    }

    @Override
    public void addMolangQueries(MoLangRuntime runtime) {
        ActionEffectInstruction.DefaultImpls.addMolangQueries(this, runtime);
    }
}
