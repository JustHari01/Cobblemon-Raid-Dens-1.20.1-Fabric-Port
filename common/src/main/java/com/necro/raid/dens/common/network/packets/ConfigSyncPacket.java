package com.necro.raid.dens.common.network.packets;

import com.necro.raid.dens.common.CobblemonRaidDens;
import com.necro.raid.dens.common.client.config.RaidConfigSync;
import com.necro.raid.dens.common.network.ClientPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class ConfigSyncPacket implements ClientPacket {
    public static final ResourceLocation ID = new ResourceLocation(CobblemonRaidDens.MOD_ID, "config_sync");

    private int requiredEnergy;

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(CobblemonRaidDens.CONFIG.required_energy);
    }

    public static ConfigSyncPacket read(FriendlyByteBuf buf) {
        ConfigSyncPacket packet = new ConfigSyncPacket();
        packet.requiredEnergy = buf.readInt();
        return packet;
    }

    @Override
    public void handleClient() {
        RaidConfigSync.required_energy = this.requiredEnergy;
    }
}
