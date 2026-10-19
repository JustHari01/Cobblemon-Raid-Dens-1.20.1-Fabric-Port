package com.necro.raid.dens.common.network.packets;

import com.necro.raid.dens.common.CobblemonRaidDens;
import com.necro.raid.dens.common.client.ClientRaidRegistry;
import com.necro.raid.dens.common.network.ClientPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record RaidBossSyncRemovePacket(ResourceLocation boss) implements ClientPacket {
    public static final ResourceLocation ID = new ResourceLocation(CobblemonRaidDens.MOD_ID, "raid_boss_sync_remove");

    public void write(FriendlyByteBuf buf) {
        buf.writeResourceLocation(this.boss);
    }

    public static RaidBossSyncRemovePacket read(FriendlyByteBuf buf) {
        return new RaidBossSyncRemovePacket(buf.readResourceLocation());
    }

    @Override
    public void handleClient() {
        ClientRaidRegistry.remove(this.boss);
    }
}
