package com.necro.raid.dens.common.network.packets;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.necro.raid.dens.common.CobblemonRaidDens;
import com.necro.raid.dens.common.network.ClientPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public record RaidAspectPacket(int entityId) implements ClientPacket {
    public static final ResourceLocation ID = new ResourceLocation(CobblemonRaidDens.MOD_ID, "raid_aspect");

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(this.entityId);
    }

    public static RaidAspectPacket read(FriendlyByteBuf buf) {
        return new RaidAspectPacket(buf.readInt());
    }

    @Override
    public void handleClient() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Entity entity = level.getEntity(this.entityId);
        if (!(entity instanceof PokemonEntity pokemonEntity)) return;
        pokemonEntity.getPokemon().getAspects().add("raid");
        pokemonEntity.getPokemon().updateAspects();
        pokemonEntity.refreshDimensions();
    }
}
