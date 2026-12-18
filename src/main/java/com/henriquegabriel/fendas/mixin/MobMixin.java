package com.henriquegabriel.fendas.mixin;

import com.henriquegabriel.fendas.RiftMobs;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Monstros da fenda (zumbis, esqueletos, strays, phantoms...) não pegam fogo no sol. */
@Mixin(Mob.class)
public abstract class MobMixin {
    @Inject(method = "isSunBurnTick", at = @At("HEAD"), cancellable = true)
    private void fendas$semQueimarNoSol(CallbackInfoReturnable<Boolean> cir) {
        if (RiftMobs.isRiftMob((Mob) (Object) this)) cir.setReturnValue(false);
    }
}
