package com.necro.raid.dens.common.network.packets;

import com.necro.raid.dens.common.CobblemonRaidDens;
import com.necro.raid.dens.common.client.gui.RaidDenGuiManager;
import com.necro.raid.dens.common.client.gui.screens.RaidRewardOverlay;
import com.necro.raid.dens.common.network.ClientPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public record RewardPacket(float catchRate, String pokemon) implements ClientPacket {
    public static final ResourceLocation ID = new ResourceLocation(CobblemonRaidDens.MOD_ID, "raid_reward");

    public void write(FriendlyByteBuf buf) {
        buf.writeFloat(catchRate);
        buf.writeUtf(this.pokemon);
    }

    public static RewardPacket read(FriendlyByteBuf buf) {
        return new RewardPacket(buf.readFloat(), buf.readUtf());
    }

    @Override
    public void handleClient() {
        RaidDenGuiManager.OVERLAY_QUEUE.add(new RaidRewardOverlay(this.catchRate, this.pokemon));
    }
}
