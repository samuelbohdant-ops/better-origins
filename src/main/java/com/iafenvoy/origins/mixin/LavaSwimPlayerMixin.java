package com.iafenvoy.origins.mixin;

import com.betterorigins.BlazebornLavaSwim;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Blazeborn Lava Swimmer: lava counts as a swimmable fluid for players with the power, so sprinting in lava starts
 * the swimming pose, sneaking sinks and the sprint isn't stopped. Same logic as NeoForge's default otherwise.
 */
@Mixin(Player.class)
public abstract class LavaSwimPlayerMixin {
    public boolean canSwimInFluidType(FluidType type) {
        Player self = (Player) (Object) this;
        if (type == NeoForgeMod.WATER_TYPE.value()) return !self.isSensitiveToWater();
        if (type == NeoForgeMod.LAVA_TYPE.value() && BlazebornLavaSwim.canSwimInLava(self)) return true;
        return type.canSwim(self);
    }
}
