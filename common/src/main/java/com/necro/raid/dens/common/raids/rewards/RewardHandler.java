package com.necro.raid.dens.common.raids.rewards;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.item.PokeBallItem;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.util.PlayerExtensionsKt;
import com.necro.raid.dens.common.advancements.RaidDenCriteriaTriggers;
import com.necro.raid.dens.common.components.ModComponents;
import com.necro.raid.dens.common.data.raid.RaidBoss;
import com.necro.raid.dens.common.events.RaidEvents;
import com.necro.raid.dens.common.events.RewardPokemonEvent;
import com.necro.raid.dens.common.items.ModItems;
import com.necro.raid.dens.common.network.RaidDenNetworkMessages;
import com.necro.raid.dens.common.raids.helpers.RaidHelper;
import com.necro.raid.dens.common.registry.RaidRegistry;
import com.necro.raid.dens.common.util.ComponentUtils;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;

public class RewardHandler {
    private final ResourceLocation raidBossId;
    private final CompoundTag serializedPokemonReward;

    private RaidBoss raidBoss;
    private final UUID playerUUID;
    private @Nullable Pokemon pokemonReward;
    private final float catchRate;

    public RewardHandler(RaidBoss raidBoss, UUID playerUUID, @Nullable Pokemon pokemonReward, float catchRate) {
        this.raidBossId = raidBoss.getId();
        this.serializedPokemonReward = null;
        this.raidBoss = raidBoss;
        this.playerUUID = playerUUID;
        this.pokemonReward = pokemonReward;
        this.catchRate = catchRate;
    }

    public RewardHandler(ResourceLocation raidBossId, UUID playerUUID, @Nullable CompoundTag pokemonReward, float catchRate) {
        this.raidBossId = raidBossId;
        this.serializedPokemonReward = pokemonReward;
        this.raidBoss = null;
        this.playerUUID = playerUUID;
        this.pokemonReward = null;
        this.catchRate = catchRate;
    }

    public void sendRewardMessage(ServerPlayer player) {
        this.raidBoss(boss -> {
            if (boss.getDisplaySpecies() == null) boss.createDisplayAspects();
            String speciesName = ((TranslatableContents) boss.getDisplaySpecies().getTranslatedName().getContents()).getKey();
            RaidDenNetworkMessages.REWARD_PACKET.accept(player, this.catchRate, speciesName);
            RaidHelper.REWARD_QUEUE.put(player.getUUID(), this);
        }, player.getServer());
    }

    public CompletableFuture<Boolean> givePokemonToPlayer(ServerPlayer player) {
        return this.raidBoss(boss -> {
            if (this.pokemonReward == null && this.serializedPokemonReward != null) {
                this.pokemonReward = new Pokemon().loadFromNBT(this.serializedPokemonReward);
            }

            boolean success = true;
            if (this.pokemonReward != null) {
                if (!(player.getMainHandItem().getItem() instanceof PokeBallItem pokeBallItem)) {
                    player.displayClientMessage(ComponentUtils.getSystemMessage("message.cobblemonraiddens.reward.reward_not_pokeball"), true);
                    return false;
                }
                success = this.checkCatchingCharm(player);
                if (success) {
                    this.pokemonReward.setCaughtBall(pokeBallItem.getPokeBall());
                    if (!RaidEvents.REWARD_POKEMON.postWithResult(new RewardPokemonEvent(player, this.pokemonReward))) return false;

                    PlayerExtensionsKt.party(player).add(this.pokemonReward);
                    player.getMainHandItem().shrink(1);
                    RaidDenCriteriaTriggers.triggerRaidShiny(player, this.pokemonReward);
                    player.displayClientMessage(ComponentUtils.getSystemMessage("message.cobblemonraiddens.reward.reward_pokemon"), true);
                    player.playNotifySound(SoundEvent.createVariableRangeEvent(new ResourceLocation(Cobblemon.MODID, "poke_ball.capture_succeeded")), SoundSource.PLAYERS, 1F,1F);
                }
                else {
                    player.displayClientMessage(ComponentUtils.getSystemMessage("message.cobblemonraiddens.reward.failed_catch_rate"), true);
                }
            }

            return this.giveItemToPlayer(player, !success).join();
        }, player.getServer());
    }

    private boolean checkCatchingCharm(ServerPlayer player) {
        ItemStack charm = player.getOffhandItem();
        float catchRate = this.catchRate;
        if (charm.is(ModItems.CATCHING_CHARM)) {
            float mod = ModComponents.getOrDefault(charm, ModComponents.CATCH_BOOST, 0F);
            catchRate = Mth.clamp(catchRate * (1F + mod), 0F, 1F);
            charm.shrink(1);
            player.awardStat(Stats.ITEM_USED.get(ModItems.CATCHING_CHARM.value()));
            CriteriaTriggers.CONSUME_ITEM.trigger(player, charm);
        }
        return player.getRandom().nextFloat() < catchRate;
    }

    public CompletableFuture<Boolean> giveItemToPlayer(ServerPlayer player, boolean applyBonus) {
        return this.raidBoss(boss -> {
            ItemStack raidPouch = this.buildRaidPouch(boss, applyBonus);
            if (raidPouch == null) {
                player.displayClientMessage(ComponentUtils.getErrorMessage("error.cobblemonraiddens.raid_boss_not_found"), true);
                return true;
            }

            if (!player.getInventory().add(raidPouch)) {
                ItemEntity itemEntity = player.drop(raidPouch, false);
                if (itemEntity == null) return true;
                itemEntity.setNoPickUpDelay();
                itemEntity.setTarget(player.getUUID());
            }
            return true;
        }, player.getServer());
    }

    private ItemStack buildRaidPouch(RaidBoss boss, boolean applyBonus) {
        if (boss == null) return null;

        ItemStack item = ModItems.RAID_POUCH.value().getDefaultInstance();
        ModComponents.set(item, ModComponents.TIER_COMPONENT, boss.getTier());
        ModComponents.set(item, ModComponents.FEATURE_COMPONENT, boss.getFeature());
        ModComponents.set(item, ModComponents.TYPE_COMPONENT, boss.getType());
        if (boss.getId() != null) ModComponents.set(item, ModComponents.BOSS_COMPONENT, boss.getId());
        ModComponents.set(item, ModComponents.BONUS_LOOT_COMPONENT, applyBonus);
        return item;
    }

    public CompoundTag serialize() {
        CompoundTag tag = new CompoundTag();
        tag.putString("raid_boss", this.raidBossId.toString());
        tag.putUUID("player", this.playerUUID);
        if (this.serializedPokemonReward != null) {
            tag.put("pokemon_reward", this.serializedPokemonReward);
        }
        else if (this.pokemonReward != null) {
            tag.put("pokemon_reward", this.pokemonReward.saveToNBT(new CompoundTag()));
        }
        tag.putFloat("catch_rate", this.catchRate);
        return tag;
    }

    @SuppressWarnings("unused")
    public static RewardHandler deserialize(CompoundTag tag) {
        ResourceLocation raidBossId = ResourceLocation.tryParse(tag.getString("raid_boss"));
        UUID playerUUID = tag.getUUID("player");
        CompoundTag pokemonReward = null;
        if (tag.contains("pokemon_reward")) pokemonReward = tag.getCompound("pokemon_reward");
        float catchRate = tag.getFloat("catch_rate");
        return new RewardHandler(raidBossId, playerUUID, pokemonReward, catchRate);
    }

    public <T> CompletableFuture<T> raidBoss(Function<RaidBoss, T> function, MinecraftServer server) {
        if (this.raidBoss != null) return CompletableFuture.completedFuture(function.apply(this.raidBoss));

        return RaidRegistry.requestRaidBoss(this.raidBossId).thenApplyAsync(boss -> {
            if (boss.isEmpty()) return null;
            this.raidBoss = boss.get();
            return function.apply(boss.get());
        }, server);
    }

    public void raidBoss(Consumer<RaidBoss> consumer, MinecraftServer server) {
        if (this.raidBoss != null) {
            consumer.accept(this.raidBoss);
            return;
        }

        RaidRegistry.requestRaidBoss(this.raidBossId, boss -> {
            this.raidBoss = boss;
            consumer.accept(boss);
        }, server);
    }
}
