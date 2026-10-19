package com.necro.raid.dens.common.data.adapters;

import com.google.gson.*;
import com.necro.raid.dens.common.util.ComponentUtils;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.lang.reflect.Type;

public class RaidBossTextAdapter implements JsonSerializer<Component>, JsonDeserializer<Component> {
    @Override
    public JsonElement serialize(Component src, Type typeOfSrc, JsonSerializationContext context) {
        return Component.Serializer.toJsonTree(src);
    }

    @Override
    public Component deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
        if (!json.isJsonPrimitive()) return Component.Serializer.fromJson(json);

        MutableComponent component = Component.Serializer.fromJson(json);
        return ComponentUtils.getRaidBossDefault(component);
    }
}
