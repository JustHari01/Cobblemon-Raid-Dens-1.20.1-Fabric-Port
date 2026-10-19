package com.necro.raid.dens.common.compat.cobbledollars;

import fr.harmex.cobbledollars.common.client.ICobbleDollarsData;
import net.minecraft.server.level.ServerPlayer;

public class RaidDensCobbleDollarsCompat {
    public static void addCurrency(ServerPlayer player, int amount) {
        ((ICobbleDollarsData) player).earnCobbleDollars(amount);
    }
}
