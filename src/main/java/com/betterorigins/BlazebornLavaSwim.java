package com.betterorigins;

import net.minecraft.world.entity.player.Player;

/** Blazeborn Lava Swimmer: lava works like water for swimming, same speed. Used by the lava swim mixins. */
public final class BlazebornLavaSwim {
    /** Acceleration in lava compared to water (top speed scales the same way). */
    public static final float LAVA_FACTOR = 1.0F;

    private BlazebornLavaSwim() {
    }

    public static boolean canSwimInLava(Player player) {
        return BOPowers.has(player, BOPowers.BLAZE_LAVA_SWIM);
    }
}
