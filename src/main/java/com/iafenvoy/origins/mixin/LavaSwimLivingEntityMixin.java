package com.iafenvoy.origins.mixin;

import com.betterorigins.BlazebornLavaSwim;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Blazeborn Lava Swimmer: in lava, players with the power move with the water rules (same drag, sprint-swimming,
 * swim speed and Depth Strider) at the same speed as in water. Everyone else keeps the vanilla lava movement.
 */
@Mixin(LivingEntity.class)
public abstract class LavaSwimLivingEntityMixin extends Entity {
    private LavaSwimLivingEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Shadow
    protected abstract boolean isAffectedByFluids();

    @Shadow
    protected abstract float getWaterSlowDown();

    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void betterOrigins$lavaSwim(Vec3 travelVector, CallbackInfo ci) {
        if (!this.isInLava() || this.isInWater()) return;
        if (!((Object) this instanceof Player player) || !this.isControlledByLocalInstance()) return;
        LivingEntity self = (LivingEntity) (Object) this;
        if (!this.isAffectedByFluids() || self.canStandOnFluid(this.level().getFluidState(this.blockPosition()))) return;
        if (!BlazebornLavaSwim.canSwimInLava(player)) return;

        double gravity = this.getGravity();
        boolean falling = this.getDeltaMovement().y <= 0.0;
        if (falling && self.hasEffect(MobEffects.SLOW_FALLING)) gravity = Math.min(gravity, 0.01);
        double startY = this.getY();
        float drag = this.isSprinting() ? 0.9F : this.getWaterSlowDown();
        float acceleration = 0.02F;
        float efficiency = (float) self.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY);
        if (!this.onGround()) efficiency *= 0.5F;
        if (efficiency > 0.0F) {
            drag += (0.54600006F - drag) * efficiency;
            acceleration += (self.getSpeed() - acceleration) * efficiency;
        }
        if (self.hasEffect(MobEffects.DOLPHINS_GRACE)) drag = 0.96F;
        acceleration *= (float) self.getAttributeValue(NeoForgeMod.SWIM_SPEED);
        acceleration *= BlazebornLavaSwim.LAVA_FACTOR;

        this.moveRelative(acceleration, travelVector);
        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 motion = this.getDeltaMovement();
        if (this.horizontalCollision && self.onClimbable()) motion = new Vec3(motion.x, 0.2, motion.z);
        this.setDeltaMovement(motion.multiply(drag, 0.8F, drag));
        Vec3 adjusted = self.getFluidFallingAdjustedMovement(gravity, falling, this.getDeltaMovement());
        this.setDeltaMovement(adjusted);
        if (this.horizontalCollision && this.isFree(adjusted.x, adjusted.y + 0.6F - this.getY() + startY, adjusted.z))
            this.setDeltaMovement(adjusted.x, 0.3F, adjusted.z);
        self.calculateEntityAnimation(false);
        ci.cancel();
    }
}
