package com.necro.raid.dens.fabric.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.necro.raid.dens.common.CobblemonRaidDens;
import com.necro.raid.dens.common.loot.function.*;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.function.Function;

public class FabricLootFunctions {
    private static <T extends RaidLootConditionalFunction> Holder<LootItemFunctionType> register(String name, Function<LootItemCondition[], T> factory) {
        Serializer<T> serializer = new Serializer<>() {
            @Override
            public T deserialize(JsonObject json, JsonDeserializationContext context) {
                LootItemCondition[] conditions = json.has("conditions")
                    ? context.deserialize(json.get("conditions"), LootItemCondition[].class)
                    : new LootItemCondition[0];
                return factory.apply(conditions == null ? new LootItemCondition[0] : conditions);
            }

            @Override
            public void serialize(JsonObject json, T function, JsonSerializationContext context) {
                json.add("conditions", context.serialize(function.getRaidConditions()));
            }
        };

        LootItemFunctionType type = Registry.register(
            BuiltInRegistries.LOOT_FUNCTION_TYPE,
            new ResourceLocation(CobblemonRaidDens.MOD_ID, name),
            new LootItemFunctionType(serializer)
        );
        return Holder.direct(type);
    }

    public static void registerLootFunctions() {
        RaidLootFunctions.MAX_MUSHROOMS_FUNCTION = register("max_mushrooms_function", MaxMushroomsFunction::new);
        RaidLootFunctions.TERA_SHARDS_FUNCTION = register("tera_shards_function", TeraShardsFunction::new);
        RaidLootFunctions.GEM_TYPE_FUNCTION = register("gem_type_function", GemTypeFunction::new);
        RaidLootFunctions.SHADOW_SHARDS_FUNCTION = register("shadow_shards_function", ShadowShardsFunction::new);
        RaidLootFunctions.SCENTS_FUNCTION = register("scents_function", ScentsFunction::new);
        RaidLootFunctions.TM_TYPE_FUNCTION = register("tm_type_function", TMTypeFunction::new);
    }
}
