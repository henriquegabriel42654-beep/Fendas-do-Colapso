package com.henriquegabriel.fendas.mixin;

import com.henriquegabriel.fendas.RiftMobs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Troll do Ice and Fire: no aiStep ele vira Estátua de Pedra quando é dia e vê o céu.
 * Para os trolls da fenda, o "é dia?" do aiStep responde sempre "não".
 * Os trolls normais do mundo continuam virando pedra.
 */
@Pseudo
@Mixin(targets = "com.iafenvoy.iceandfire.entity.TrollEntity")
public abstract class TrollEntityMixin {
    @Redirect(method = "aiStep()V", require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isDay()Z"))
    private boolean fendas$naoViraPedra(Level level) {
        return !RiftMobs.isRiftMob((Entity) (Object) this) && level.isDay();
    }
}
