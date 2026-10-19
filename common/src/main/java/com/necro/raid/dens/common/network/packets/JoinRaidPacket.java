package com.necro.raid.dens.common.network.packets;

import com.necro.raid.dens.common.CobblemonRaidDens;
import com.necro.raid.dens.common.client.gui.RaidDenGuiManager;
import com.necro.raid.dens.common.client.gui.screens.RaidOverlay;
import com.necro.raid.dens.common.network.ClientPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record JoinRaidPacket(boolean isJoining) implements ClientPacket {
    public static final ResourceLocation ID = new ResourceLocation(CobblemonRaidDens.MOD_ID, "join_raid");

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(this.isJoining);
    }

    public static JoinRaidPacket read(FriendlyByteBuf buf) {
        return new JoinRaidPacket(buf.readBoolean());
    }

    @Override
    public void handleClient() {
        if (this.isJoining) RaidDenGuiManager.RAID_OVERLAY = new RaidOverlay();
        else RaidDenGuiManager.RAID_OVERLAY = null;
    }
}
