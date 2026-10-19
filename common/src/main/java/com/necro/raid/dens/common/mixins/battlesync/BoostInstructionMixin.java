package com.necro.raid.dens.common.mixins.battlesync;

import com.cobblemon.mod.common.api.battles.interpreter.BasicContext;
import com.cobblemon.mod.common.api.battles.interpreter.BattleMessage;
import com.cobblemon.mod.common.api.battles.interpreter.BattleContext;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.pokemon.stats.Stat;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.battles.dispatch.DispatchResultKt;
import com.cobblemon.mod.common.battles.interpreter.instructions.BoostInstruction;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.necro.raid.dens.common.raids.RaidInstance;
import com.necro.raid.dens.common.raids.scripts.RaidTriggerType;
import com.necro.raid.dens.common.util.IRaidAccessor;
import com.necro.raid.dens.common.util.IRaidBattle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BoostInstruction.class)
public abstract class BoostInstructionMixin {
    @Shadow(remap = false)
    public abstract BattleMessage getMessage();

    @Shadow(remap = false)
    public abstract boolean isBoost();

    @Inject(method = "postActionEffect", at = @At("HEAD"), remap = false)
    private void postActionEffectInject(PokemonBattle battle, CallbackInfo ci) {
        if (!((IRaidBattle) battle).crd_isRaidBattle()) return;
        RaidInstance raid = ((IRaidBattle) battle).crd_getRaidBattle();
        BattleMessage message = this.getMessage();
        BattlePokemon battlePokemon = message.battlePokemon(0, battle);
        if (battlePokemon == null || battlePokemon.getEntity() == null) {}
        else if (((IRaidAccessor) battlePokemon.getEntity()).crd_isRaidBoss()) {
            this.crd_syncStats(battle, raid, message);
            if (!this.isBoost()) raid.runScripts(RaidTriggerType.UNBOOST, battle);
        }
        else if (this.isBoost()) raid.runScripts(RaidTriggerType.BOOST, battle);
    }

    @Unique
    private void crd_syncStats(PokemonBattle battle, RaidInstance raid, BattleMessage message) {
        String statKey = message.argumentAt(1);
        String stageText = message.argumentAt(2);
        if (statKey == null || stageText == null) return;
        Stat stat = Stats.Companion.getStat(statKey);
        int stages;
        try {
            stages = Integer.parseInt(stageText);
        } catch (NumberFormatException ignored) {
            return;
        }
        battle.dispatch(() -> {
            raid.updateBattleState(battle, battleState -> battleState.bossSide.pokemon.boost(stat, this.isBoost() ? stages : -stages));
            raid.updateBattleContext(battle, b -> {
                BattlePokemon pokemon = b.getSide2().getActivePokemon().get(0).getBattlePokemon();
                if (pokemon == null) return;
                BattleContext context = new BasicContext(statKey, b.getTurn(), this.isBoost() ? BattleContext.Type.BOOST : BattleContext.Type.UNBOOST, null);
                for (int i = 0; i < stages; i++) pokemon.getContextManager().add(context);
            });
            return DispatchResultKt.getGO();
        });
    }
}
