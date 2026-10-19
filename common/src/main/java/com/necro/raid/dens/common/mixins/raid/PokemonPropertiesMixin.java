package com.necro.raid.dens.common.mixins.raid;

import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.necro.raid.dens.common.util.IProperties;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(PokemonProperties.class)
public class PokemonPropertiesMixin implements IProperties {
    @Unique
    private List<List<String>> crd_movesetBuilder = null;

    @Unique
    private Integer crd_minPerfectIVs = null;

    @Unique
    private String crd_heldItem = null;

    @Override
    public List<List<String>> crd_getMovesetBuilder() {
        return this.crd_movesetBuilder;
    }

    @Override
    public void crd_setMovesetBuilder(List<List<String>> builder) {
        this.crd_movesetBuilder = builder;
    }

    @Override
    public Integer crd_getMinPerfectIVs() {
        return this.crd_minPerfectIVs;
    }

    @Override
    public void crd_setMinPerfectIVs(Integer value) {
        this.crd_minPerfectIVs = value;
    }

    @Override
    public String crd_getHeldItem() {
        return this.crd_heldItem;
    }

    @Override
    public void crd_setHeldItem(String value) {
        this.crd_heldItem = value;
    }

    @Inject(method = "loadFromJSON", at = @At("RETURN"), remap = false)
    private void loadFromJSONInject(JsonObject json, CallbackInfoReturnable<PokemonProperties> cir) {
        JsonArray builder = json.getAsJsonArray("CustomRaidMovesetBuilder");
        if (builder != null) {
            this.crd_movesetBuilder = builder
                .asList()
                .stream()
                .map(element -> ((JsonArray) element).asList().stream().map(JsonElement::getAsString).toList())
                .toList();
        }
        if (json.has("CustomRaidMinPerfectIVs")) this.crd_minPerfectIVs = json.get("CustomRaidMinPerfectIVs").getAsInt();
        if (json.has("CustomRaidHeldItem")) this.crd_heldItem = json.get("CustomRaidHeldItem").getAsString();
    }

    @Inject(method = "saveToJSON", at = @At("RETURN"), remap = false)
    private void saveToJSONInject(CallbackInfoReturnable<JsonObject> cir) {
        if (this.crd_movesetBuilder != null) {
            JsonArray builder = new JsonArray();
            for (List<String> slot : this.crd_movesetBuilder) {
                JsonArray builderSlot = new JsonArray();
                slot.forEach(builderSlot::add);
                builder.add(builderSlot);
            }
            cir.getReturnValue().add("CustomRaidMovesetBuilder", builder);
        }
        if (this.crd_minPerfectIVs != null) cir.getReturnValue().add("CustomRaidMinPerfectIVs", new JsonPrimitive(this.crd_minPerfectIVs));
        if (this.crd_heldItem != null) cir.getReturnValue().addProperty("CustomRaidHeldItem", this.crd_heldItem);
    }

    @Inject(method = "apply(Lcom/cobblemon/mod/common/pokemon/Pokemon;)V", at = @At("RETURN"), remap = false)
    private void crd_applyHeldItem(Pokemon pokemon, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
        if (this.crd_heldItem == null || this.crd_heldItem.isBlank()) return;
        ResourceLocation id = ResourceLocation.tryParse(this.crd_heldItem);
        if (id == null) id = ResourceLocation.tryParse("cobblemon:" + this.crd_heldItem);
        if (id == null) return;
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item != net.minecraft.world.item.Items.AIR) pokemon.swapHeldItem(new ItemStack(item), false);
    }
}
