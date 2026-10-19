package com.necro.raid.dens.common.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.necro.raid.dens.common.CobblemonRaidDens;
import com.necro.raid.dens.common.data.raid.RaidTier;
import com.necro.raid.dens.common.data.raid.RaidType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Minecraft 1.20.1 item metadata stored under this mod's private NBT compound. */
public final class ModComponents {
    private static final String ROOT = CobblemonRaidDens.MOD_ID;

    public static final Key<RaidTier> TIER_COMPONENT = key("raid_tier", RaidTier.codec());
    public static final Key<String> FEATURE_COMPONENT = key("raid_feature", Codec.STRING);
    public static final Key<RaidType> TYPE_COMPONENT = key("raid_type", RaidType.codec());
    public static final Key<ResourceLocation> BOSS_COMPONENT = key("raid_boss", ResourceLocation.CODEC);
    public static final Key<Boolean> BONUS_LOOT_COMPONENT = key("bonus_loot", Codec.BOOL);

    public static final Key<Boolean> RAID_DEN_KEY = key("raid_den_key", Codec.BOOL);
    public static final Key<Boolean> REMOTE_KEY = key("remote_key", Codec.BOOL);
    public static final Key<String> UNIQUE_KEY = key("unique_key", Codec.STRING);

    public static final Key<Integer> RAID_ENERGY = key("raid_energy", Codec.INT);
    public static final Key<Float> CATCH_BOOST = key("catch_boost", Codec.floatRange(0F, Float.POSITIVE_INFINITY));

    private ModComponents() {}

    private static <T> Key<T> key(String name, Codec<T> codec) {
        return new Key<>(name, codec);
    }

    public static <T> T get(ItemStack stack, Key<T> key) {
        CompoundTag root = stack.getTagElement(ROOT);
        if (root == null || !root.contains(key.name, Tag.TAG_STRING)) return null;
        try {
            JsonElement json = JsonParser.parseString(root.getString(key.name));
            return key.codec.parse(JsonOps.INSTANCE, json).result().orElse(null);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    public static <T> T getOrDefault(ItemStack stack, Key<T> key, T defaultValue) {
        T value = get(stack, key);
        return value == null ? defaultValue : value;
    }

    public static <T> boolean has(ItemStack stack, Key<T> key) {
        return get(stack, key) != null;
    }

    public static <T> void set(ItemStack stack, Key<T> key, T value) {
        if (value == null) return;
        JsonElement json = key.codec.encodeStart(JsonOps.INSTANCE, value)
            .getOrThrow(false, message -> { throw new IllegalArgumentException(message); });
        stack.getOrCreateTagElement(ROOT).putString(key.name, json.toString());
    }

    public static final class Key<T> {
        private final String name;
        private final Codec<T> codec;

        private Key(String name, Codec<T> codec) {
            this.name = name;
            this.codec = codec;
        }

        public Key<T> value() {
            return this;
        }
    }
}
