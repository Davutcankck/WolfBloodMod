package com.example.mixin;

import com.example.WolfSkillPassives;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * LivingEntity#hurt içine HEAD ve RETURN noktalarından girerek:
 *  - HEAD (@ModifyVariable): Ekstra hasar çarpanları ve düşme hasarı azaltmasını TEK vuruşta
 *    doğrudan {@code amount} parametresine uygular (çift hasar sesi, invulnerableTime iptali
 *    veya sonsuz döngü oluşmaz).
 *  - RETURN (@Inject): Vuruş gerçekten isabet ettiyse (hurt() == true) hasar sonrası etkileri
 *    (can çalma, kanama, saldırı hızı yığını, korumalı Kaos alan hasarı, Gölge Sıyrılması) tetikler.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityHurtMixin {

    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float wolfblood$modifyDamageAmount(float amount, DamageSource source) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide || amount <= 0.0F) {
            return amount;
        }
        return WolfSkillPassives.hesaplaHasarMiktari(self, source, amount);
    }

    @Inject(method = "hurt", at = @At("RETURN"))
    private void wolfblood$afterHurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide || !Boolean.TRUE.equals(cir.getReturnValue()) || amount <= 0.0F) {
            return;
        }
        WolfSkillPassives.hasarSonrasiUygula(self, source, amount);
    }
}
