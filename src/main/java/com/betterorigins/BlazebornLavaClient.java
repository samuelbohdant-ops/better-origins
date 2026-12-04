package com.betterorigins;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** Blazeborn Lava Sight: the lava fog starts at the eyes and ends 32 blocks away (vanilla: about 1 block). */
@EventBusSubscriber(modid = BetterOriginsIds.MOD_ID, value = Dist.CLIENT)
public final class BlazebornLavaClient {
    private static final float LAVA_VIEW_DISTANCE = 32.0F;

    private BlazebornLavaClient() {
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getType() != FogType.LAVA) return;
        if (!(event.getCamera().getEntity() instanceof Player player) || player.isSpectator()) return;
        if (!BOPowers.has(player, BOPowers.BLAZE_LAVA_VISION)) return;
        event.setNearPlaneDistance(0.0F);
        event.setFarPlaneDistance(LAVA_VIEW_DISTANCE);
        event.setCanceled(true);
    }
}
