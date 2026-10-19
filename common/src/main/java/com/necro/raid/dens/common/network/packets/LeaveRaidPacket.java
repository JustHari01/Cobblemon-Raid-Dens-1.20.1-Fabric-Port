package com.necro.raid.dens.common.network.packets;

import com.necro.raid.dens.common.CobblemonRaidDens;
import com.necro.raid.dens.common.network.ServerPacket;
import com.necro.raid.dens.common.util.IRaidTeleporter;
import com.necro.raid.dens.common.util.RaidUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

public record LeaveRaidPacket() implements ServerPacket {
    public static final ResourceLocation ID = new ResourceLocation(CobblemonRaidDens.MOD_ID, "leave_raid");

    public void write(FriendlyByteBuf buf) {}

    public static LeaveRaidPacket read(FriendlyByteBuf buf) {
        return new LeaveRaidPacket();
    }

    @Override
    public void handleServer(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        if (RaidUtils.isRaidDimension(level)) ((IRaidTeleporter) player).crd_returnHome();
    }
}
