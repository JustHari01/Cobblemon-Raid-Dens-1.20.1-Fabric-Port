package com.necro.raid.dens.common.network.packets;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.battles.actor.PokemonBattleActor;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.util.PlayerExtensionsKt;
import com.necro.raid.dens.common.CobblemonRaidDens;
import com.necro.raid.dens.common.events.RaidBattleStartEvent;
import com.necro.raid.dens.common.events.RaidEvents;
import com.necro.raid.dens.common.network.ServerPacket;
import com.necro.raid.dens.common.data.raid.RaidBoss;
import com.necro.raid.dens.common.raids.RaidBuilder;
import com.necro.raid.dens.common.raids.RaidState;
import com.necro.raid.dens.common.raids.helpers.RaidHelper;
import com.necro.raid.dens.common.raids.RaidInstance;
import com.necro.raid.dens.common.raids.helpers.RaidJoinHelper;
import com.necro.raid.dens.common.util.ComponentUtils;
import com.necro.raid.dens.common.util.IRaidAccessor;
import com.necro.raid.dens.common.util.ITransformer;
import com.necro.raid.dens.common.util.RaidUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import kotlin.Unit;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

public record RaidChallengePacket(int targetedEntityId, UUID selectedPokemonId, BattleFormat battleFormat) implements ServerPacket {
    public static final ResourceLocation ID = new ResourceLocation(CobblemonRaidDens.MOD_ID, "raid_challenge");

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(this.targetedEntityId);
        buf.writeUUID(this.selectedPokemonId);
        battleFormat.saveToBuffer((FriendlyByteBuf) buf);
    }

    public static RaidChallengePacket read(FriendlyByteBuf buf) {
        return new RaidChallengePacket(buf.readInt(), buf.readUUID(), BattleFormat.Companion.loadFromBuffer((FriendlyByteBuf) buf));
    }

    @Override
    public void handleServer(ServerPlayer player) {
        Entity entity = player.level().getEntity(this.targetedEntityId);
        if (!(entity instanceof PokemonEntity pokemonEntity) || pokemonEntity.getOwner() != null) return;
        else if (!((IRaidAccessor) pokemonEntity).crd_isRaidBoss()) return;

        if (((IRaidAccessor) pokemonEntity).crd_getRaidState() == RaidState.FAILED) {
            player.displayClientMessage(ComponentUtils.getErrorMessage("message.cobblemonraiddens.raid.has_fainted"), true);
            return;
        }

        if (!RaidJoinHelper.isParticipating(player, false) && RaidUtils.isRaidDimension(player.level())) {
            player.displayClientMessage(ComponentUtils.getErrorMessage("message.cobblemonraiddens.raid.not_participating"), true);
            return;
        }

        RaidBoss boss = ((IRaidAccessor) entity).crd_getRaidBoss();
        UUID raidId = ((IRaidAccessor) pokemonEntity).crd_getRaidId();
        RaidInstance raid = RaidHelper.ACTIVE_RAIDS.getOrDefault(raidId, null);
        if (raid == null) return;
        else if (raid.hasFailed(player)) {
            player.displayClientMessage(ComponentUtils.getErrorMessage("message.cobblemonraiddens.raid.has_fainted"), true);
            return;
        }
        else if (boss.getMaxPlayers() != -1 && raid.getBattles().size() >= boss.getMaxPlayers()) {
            player.displayClientMessage(ComponentUtils.getErrorMessage("message.cobblemonraiddens.raid.lobby_is_full"), true);
            return;
        }

        Pokemon pokemon = PlayerExtensionsKt.party(player).get(this.selectedPokemonId);
        if (pokemon == null) return;
        else if (RaidUtils.isPokemonBlacklisted(pokemon)) {
            player.displayClientMessage(ComponentUtils.getErrorMessage(Component.translatable("message.cobblemonraiddens.raid.forbidden_pokemon", pokemon.getSpecies().getTranslatedName())), true);
            return;
        }
        else if (RaidUtils.isAbilityBlacklisted(pokemon.getAbility())) {
            player.displayClientMessage(ComponentUtils.getErrorMessage(Component.translatable("message.cobblemonraiddens.raid.forbidden_ability", Component.translatable(pokemon.getAbility().getDisplayName()))), true);
            return;
        }
        else if (RaidUtils.isHeldItemBlacklisted(pokemon.heldItem())) {
            player.displayClientMessage(ComponentUtils.getErrorMessage(Component.translatable("message.cobblemonraiddens.raid.forbidden_held_item", pokemon.heldItem().getDisplayName())), true);
            return;
        }
        else if (pokemon.isFainted()) {
            player.displayClientMessage(ComponentUtils.getErrorMessage(Component.translatable("message.cobblemonraiddens.raid.fainted_lead", pokemon.getSpecies().getTranslatedName())), true);
            return;
        }

        UUID leadingPokemon = pokemon.getUuid();

        double maxDistance = Cobblemon.config.getDefaultFleeDistance() * 4.0;
        if (pokemonEntity.distanceToSqr(player) <= maxDistance * maxDistance && pokemonEntity.canBattle(player)) {
            RaidBuilder.build(player, pokemonEntity, leadingPokemon, boss)
                .ifSuccessful(battle -> {
                    if (!raid.isPlayerIn(player)) raid.addPlayer(player);
                    raid.addBattle(battle);
                    RaidEvents.RAID_BATTLE_START.emit(new RaidBattleStartEvent(player, boss, battle));

                    if (pokemonEntity.getPokemon().getAbility().getName().equalsIgnoreCase("imposter")) {
                        this.setTransformTarget(pokemonEntity, pokemon);
                    }

                    return Unit.INSTANCE;
                })
                .ifErrored(errors -> {
                    errors.sendTo(player, component -> component.withStyle(ChatFormatting.RED));
                    return Unit.INSTANCE;
                });
        }
    }

    private void setTransformTarget(PokemonEntity pokemonEntity, Pokemon pokemon) {
        if (((ITransformer) pokemonEntity).crd_getTransformTarget() == null) {
            ((ITransformer) pokemonEntity).crd_setTransformTarget(pokemon);
        }
    }

}
