package com.necro.raid.dens.fabric.components;

/**
 * Custom item data is stored in namespaced stack NBT on Minecraft 1.20.1.
 * The Data Component registry is only available in later Minecraft versions.
 */
public final class FabricComponents {
    private FabricComponents() {}

    public static void registerDataComponents() {
        // ModComponents keys are initialized directly and require no registry.
    }
}
