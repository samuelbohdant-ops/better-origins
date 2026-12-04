package com.iafenvoy.origins.mixin;

import com.betterorigins.BOPowers;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Players with Fire Immunity (Blazeborn) count as fire immune, like a blaze: they never catch fire, so the fire
 * overlay doesn't cover the screen and no flames show on them. Fire and lava damage were already blocked.
 */
@Mixin(Entity.class)
public abstract class FireproofPlayerMixin {
    @ModifyReturnValue(method = "fireImmune", at = @At("RETURN"))
    private boolean betterOrigins$fireproofPlayer(boolean original) {
        if (original || !((Object) this instanceof Player player)) return original;
        return BOPowers.has(player, BOPowers.FIRE_IMMUNITY);
    }
}
