package com.necro.raid.dens.common.mixins.battlesync;

import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.interpreter.instructions.FailInstruction;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.necro.raid.dens.common.registry.RaidSupportRegistry;
import com.necro.raid.dens.common.util.IRaidAccessor;
import com.necro.raid.dens.common.util.IRaidBattle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.cobblemon.mod.common.battles.interpreter.instructions.FailInstruction$invoke$1")
public abstract class FailInstructionMixin {
    @Shadow(remap = false) @Final private FailInstruction this$0;
    @Shadow(remap = false) @Final private PokemonBattle $battle;

    @Inject(method = "invoke()V", at = @At("HEAD"), remap = false, cancellable = true)
    private void skipQueuedPokemonFailure(CallbackInfo ci) {
        if (!((IRaidBattle) this.$battle).crd_isRaidBattle()) return;
        BattlePokemon boss = this.$battle.getSide2().getActivePokemon().get(0).getBattlePokemon();
        if (boss == null || boss.getEntity() == null || !((IRaidAccessor) boss.getEntity()).crd_isRaidBoss()) return;

        BattlePokemon userPokemon = this.this$0.getMessage().battlePokemon(0, this.$battle);
        if (userPokemon != null && RaidSupportRegistry.removeFromQueue(userPokemon.getUuid())) ci.cancel();
    }
}
