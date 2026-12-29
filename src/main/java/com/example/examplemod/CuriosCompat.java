package com.example.examplemod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * The optional Curios API is isolated in this class.
 * Do not call it before checking ModList.get().isLoaded("curios").
 */
final class CuriosCompat {

    private CuriosCompat() {}

    static void toggleEquippedVehicle(ServerPlayer player) {
        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            // Only functional equipment is considered, never the cosmetic inventory.
            // Also support generic Curios slots supplied by other mods.
            for (var slot : inventory.getCurios().values()) {
                var stacks = slot.getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    ItemStack stack = stacks.getStackInSlot(i);
                    if (!stack.isEmpty() && stack.getItem() instanceof ExoBoxItem item) {
                        item.toggleVehicle(player);
                        return;
                    }
                }
            }
        });
    }
}
