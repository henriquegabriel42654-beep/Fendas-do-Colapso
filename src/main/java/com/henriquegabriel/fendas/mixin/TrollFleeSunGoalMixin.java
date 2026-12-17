package com.henriquegabriel.fendas.mixin;

import com.henriquegabriel.fendas.RiftMobs;
import java.lang.reflect.Field;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Troll da fenda não foge para a sombra de dia: fica lutando. */
@Pseudo
@Mixin(targets = "com.iafenvoy.iceandfire.entity.ai.TrollAIFleeSunGoal")
public abstract class TrollFleeSunGoalMixin {
    @Unique
    private static Field fendas$trollField;

    @Inject(method = "canUse()Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void fendas$naoFogeDoSol(CallbackInfoReturnable<Boolean> cir) {
        try {
            if (fendas$trollField == null) {
                fendas$trollField = this.getClass().getDeclaredField("troll");
                fendas$trollField.setAccessible(true);
            }
            if (fendas$trollField.get(this) instanceof Entity troll && RiftMobs.isRiftMob(troll)) {
                cir.setReturnValue(false);
            }
        } catch (ReflectiveOperationException ignored) {
            // outra versão do Ice and Fire: deixa o comportamento original
        }
    }
}
