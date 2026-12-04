package com.betterorigins;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Keeps the items of a "recoverable" inventory power (the Shulk's Hoarder) when the player loses the power, for
 * example by changing origin, and gives them back when the player gets the power again.
 * The items are saved on the player (BetterOriginsAttachments.RECOVERED_INVENTORIES), are kept on death and are
 * never sent to clients.
 */
public final class RecoverableInventories {
    private RecoverableInventories() {
    }

    /** Called when the power is removed: moves the items out of the power's inventory and saves them. */
    public static void store(ServerPlayer player, ResourceLocation power, Container container) {
        List<ItemStack> items = new ArrayList<>(container.getContainerSize());
        boolean any = false;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            items.add(stack.copy());
            if (!stack.isEmpty()) any = true;
        }
        if (!any) return;
        Map<ResourceLocation, List<ItemStack>> saved = player.getData(BetterOriginsAttachments.RECOVERED_INVENTORIES);
        if (saved.containsKey(power)) {
            // items from an earlier switch are still waiting: keep those and drop these, so nothing is lost
            for (ItemStack stack : items)
                if (!stack.isEmpty()) player.drop(stack, false);
        } else {
            saved.put(power, items);
            player.setData(BetterOriginsAttachments.RECOVERED_INVENTORIES, saved);
        }
        container.clearContent();
    }

    /** Called when the power is given: puts the saved items back in the same slots. */
    public static void restore(ServerPlayer player, ResourceLocation power, Container container) {
        if (!player.hasData(BetterOriginsAttachments.RECOVERED_INVENTORIES)) return;
        Map<ResourceLocation, List<ItemStack>> saved = player.getData(BetterOriginsAttachments.RECOVERED_INVENTORIES);
        List<ItemStack> items = saved.remove(power);
        if (items == null) return;
        player.setData(BetterOriginsAttachments.RECOVERED_INVENTORIES, saved);
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i).copy();
            if (stack.isEmpty()) continue;
            if (i < container.getContainerSize() && container.getItem(i).isEmpty()) container.setItem(i, stack);
            else player.getInventory().placeItemBackInInventory(stack);
        }
    }
}
