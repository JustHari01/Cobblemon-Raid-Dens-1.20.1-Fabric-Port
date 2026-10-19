package com.necro.raid.dens.fabric.network;

import com.cobblemon.mod.common.battles.BattleFormat;
import com.necro.raid.dens.common.network.ClientPacket;
import com.necro.raid.dens.common.network.RaidDenNetworkMessages;
import com.necro.raid.dens.common.network.ServerPacket;
import com.necro.raid.dens.common.network.packets.*;
import com.necro.raid.dens.common.registry.RaidRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;
import java.util.function.Function;

public final class NetworkMessages {
    private NetworkMessages() {}

    public static void registerPayload() {
        registerServer(RaidChallengePacket.ID, RaidChallengePacket::read);
        registerServer(LeaveRaidPacket.ID, LeaveRaidPacket::read);
        registerServer(RequestResponsePacket.ID, RequestResponsePacket::read);
        registerServer(RewardResponsePacket.ID, RewardResponsePacket::read);
        registerServer(UseCheerPacket.ID, UseCheerPacket::read);
    }

    public static void registerS2CPackets() {
        registerClient(RaidBossSyncSinglePacket.ID, RaidBossSyncSinglePacket::read);
        registerClient(RaidBossSyncRemovePacket.ID, RaidBossSyncRemovePacket::read);
        registerClient(RaidBossSyncPacket.ID, RaidBossSyncPacket::read);
        registerClient(ConfigSyncPacket.ID, ConfigSyncPacket::read);
        registerClient(JoinRaidPacket.ID, JoinRaidPacket::read);
        registerClient(RequestPacket.ID, RequestPacket::read);
        registerClient(RewardPacket.ID, RewardPacket::read);
        registerClient(RaidAspectPacket.ID, RaidAspectPacket::read);
        registerClient(RaidLogPacket.ID, RaidLogPacket::read);
        registerClient(RaidHealthBarPacket.ID, RaidHealthBarPacket::read);
        registerClient(RaidHealthUpdatePacket.ID, RaidHealthUpdatePacket::read);
    }

    private static <T extends ClientPacket> void registerClient(ResourceLocation id, Function<FriendlyByteBuf, T> decoder) {
        ClientPlayNetworking.registerGlobalReceiver(id, (client, handler, buffer, responseSender) -> {
            T packet = decoder.apply(buffer);
            client.execute(packet::handleClient);
        });
    }

    private static <T extends ServerPacket> void registerServer(ResourceLocation id, Function<FriendlyByteBuf, T> decoder) {
        ServerPlayNetworking.registerGlobalReceiver(id, (server, player, handler, buffer, responseSender) -> {
            T packet = decoder.apply(buffer);
            server.execute(() -> packet.handleServer(player));
        });
    }

    public static void init() {
        RaidDenNetworkMessages.SYNC_BOSS = (server, boss) ->
            sendPacketToAll(server, RaidBossSyncSinglePacket.ID, buffer -> new RaidBossSyncSinglePacket(boss).write(buffer));
        RaidDenNetworkMessages.REMOVE_SYNCED_BOSS = (server, boss) ->
            sendPacketToAll(server, RaidBossSyncRemovePacket.ID, buffer -> new RaidBossSyncRemovePacket(boss).write(buffer));
        RaidDenNetworkMessages.SYNC_REGISTRY = player ->
            sendPacketToPlayer(player, RaidBossSyncPacket.ID, buffer -> new RaidBossSyncPacket(RaidRegistry.getCache()).write(buffer));
        RaidDenNetworkMessages.SYNC_CONFIG = player ->
            sendPacketToPlayer(player, ConfigSyncPacket.ID, buffer -> new ConfigSyncPacket().write(buffer));
        RaidDenNetworkMessages.JOIN_RAID = (player, isJoining) ->
            sendPacketToPlayer(player, JoinRaidPacket.ID, buffer -> new JoinRaidPacket(isJoining).write(buffer));
        RaidDenNetworkMessages.REQUEST_PACKET = (player, name) ->
            sendPacketToPlayer(player, RequestPacket.ID, buffer -> new RequestPacket(name).write(buffer));
        RaidDenNetworkMessages.REWARD_PACKET = (player, catchRate, pokemon) ->
            sendPacketToPlayer(player, RewardPacket.ID, buffer -> new RewardPacket(catchRate, pokemon).write(buffer));
        RaidDenNetworkMessages.RAID_ASPECT = (player, entity) ->
            sendPacketToPlayer(player, RaidAspectPacket.ID, buffer -> new RaidAspectPacket(entity.getId()).write(buffer));
        RaidDenNetworkMessages.RAID_LOG = (player, pokemon, move) ->
            sendPacketToPlayer(player, RaidLogPacket.ID, buffer -> new RaidLogPacket(pokemon, move).write(buffer));
        RaidDenNetworkMessages.RAID_HEALTH_BAR = (player, entityIds, shouldRender) ->
            sendPacketToPlayer(player, RaidHealthBarPacket.ID, buffer -> new RaidHealthBarPacket(entityIds, shouldRender).write(buffer));
        RaidDenNetworkMessages.RAID_HEALTH_UPDATE = (player, entityIds, health) ->
            sendPacketToPlayer(player, RaidHealthUpdatePacket.ID, buffer -> new RaidHealthUpdatePacket(entityIds, health).write(buffer));

        RaidDenNetworkMessages.RAID_CHALLENGE = (pokemonEntity, pokemon) ->
            sendPacketToServer(RaidChallengePacket.ID, buffer -> new RaidChallengePacket(pokemonEntity.getId(), pokemon.getUuid(), BattleFormat.Companion.getGEN_9_SINGLES()).write(buffer));
        RaidDenNetworkMessages.LEAVE_RAID = () ->
            sendPacketToServer(LeaveRaidPacket.ID, buffer -> new LeaveRaidPacket().write(buffer));
        RaidDenNetworkMessages.REQUEST_RESPONSE = (accept, player) ->
            sendPacketToServer(RequestResponsePacket.ID, buffer -> new RequestResponsePacket(accept, player).write(buffer));
        RaidDenNetworkMessages.REWARD_RESPONSE = catchPokemon ->
            sendPacketToServer(RewardResponsePacket.ID, buffer -> new RewardResponsePacket(catchPokemon).write(buffer));
        RaidDenNetworkMessages.USE_CHEER = cheerType ->
            sendPacketToServer(UseCheerPacket.ID, buffer -> new UseCheerPacket(cheerType).write(buffer));
    }

    private static void sendPacketToServer(ResourceLocation id, Consumer<FriendlyByteBuf> encoder) {
        FriendlyByteBuf buffer = PacketByteBufs.create();
        encoder.accept(buffer);
        ClientPlayNetworking.send(id, buffer);
    }

    private static void sendPacketToAll(MinecraftServer server, ResourceLocation id, Consumer<FriendlyByteBuf> encoder) {
        server.getPlayerList().getPlayers().forEach(player -> sendPacketToPlayer(player, id, encoder));
    }

    private static void sendPacketToPlayer(ServerPlayer player, ResourceLocation id, Consumer<FriendlyByteBuf> encoder) {
        FriendlyByteBuf buffer = PacketByteBufs.create();
        encoder.accept(buffer);
        ServerPlayNetworking.send(player, id, buffer);
    }
}
