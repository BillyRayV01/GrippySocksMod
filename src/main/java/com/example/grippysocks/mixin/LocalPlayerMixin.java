package com.example.grippysocks.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    // Runs after vanilla's aiStep (which includes travel()), clearing leftover
    // drift velocity so the next tick starts from zero.
    @Inject(method = "aiStep", at = @At("TAIL"))
    private void grippysocks$stopDrift(CallbackInfo ci) {
        LocalPlayer self = (LocalPlayer) (Object) this;

        if (!self.isCreative()
                || !self.getAbilities().flying
                || self.isPassenger()
                || self.isFallFlying()
                || self.isInWater()
                || self.isInLava()) {
            return;
        }

        Input keys = self.input.keyPresses;
        boolean horizontal = keys.forward() || keys.backward() || keys.left() || keys.right();
        boolean vertical = keys.jump() || keys.shift();

        Vec3 v = self.getDeltaMovement();
        double x = horizontal ? v.x : 0.0;
        double y = vertical ? v.y : 0.0;
        double z = horizontal ? v.z : 0.0;

        if (x != v.x || y != v.y || z != v.z) {
            self.setDeltaMovement(x, y, z);
        }
    }
}
