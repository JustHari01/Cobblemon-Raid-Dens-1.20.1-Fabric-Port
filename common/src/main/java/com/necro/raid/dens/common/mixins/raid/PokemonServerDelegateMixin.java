package com.necro.raid.dens.common.mixins.raid;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.entity.pokemon.PokemonServerDelegate;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.necro.raid.dens.common.util.IRaidAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PokemonServerDelegate.class)
public abstract class PokemonServerDelegateMixin {
    @Shadow(remap = false)
    public PokemonEntity entity;

    @ModifyExpressionValue(
        method = "updatePostDeath",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z"
        )
    )
    private boolean suppressRaidBossLoot(boolean shouldDrop) {
        return shouldDrop && (this.entity == null || !((IRaidAccessor) this.entity).crd_isRaidBoss());
    }
}
