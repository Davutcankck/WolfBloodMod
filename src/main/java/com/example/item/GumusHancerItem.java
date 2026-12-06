package com.example.item;

import com.example.InfectionData;
import com.example.WerewolfScale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Gümüş Hançer:
 * Orta hasarlı, düşük dayanıklılığa sahip kılıç benzeri silah.
 * Kurt adam oyunculara vurulduğunda ayarlanabilir ekstra hasar verir.
 */
public class GumusHancerItem extends SwordItem {

    // =========================================================================
    // AYARLANABİLİR DEĞERLER VE SABİTLER
    // =========================================================================
    public static final int DAYANIKLILIK = 130;                  // Düşük dayanıklılık
    public static final int SALDIRI_HASARI_MODIFIER = 3;         // Temel saldırı hasarı bonusu (toplam 4)
    public static final float SALDIRI_HIZI_MODIFIER = -2.0f;     // Seri hançer saldırı hızı
    public static final float KURT_ADAM_HASAR_CARPANI = 1.75f;   // Kurt adam çarpanı
    public static final float KURT_ADAM_EK_SABIT_HASAR = 4.0f;   // 2 kalp doğrudan ek gümüş hasarı

    public GumusHancerItem(Properties properties) {
        super(Tiers.IRON, SALDIRI_HASARI_MODIFIER, SALDIRI_HIZI_MODIFIER, properties.durability(DAYANIKLILIK));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean sonuc = super.hurtEnemy(stack, target, attacker);

        if (!target.level().isClientSide && target instanceof Player targetPlayer) {
            boolean kurtAdam = WerewolfScale.aktifMi(targetPlayer)
                    || (targetPlayer.getServer() != null && InfectionData.get(targetPlayer.getServer()).isInfected(targetPlayer.getUUID()));

            if (kurtAdam) {
                // Ekstra gümüş yakma hasarı
                float ekHasar = KURT_ADAM_EK_SABIT_HASAR;
                if (attacker instanceof Player playerAttacker) {
                    target.hurt(target.damageSources().playerAttack(playerAttacker), ekHasar);
                } else {
                    target.hurt(target.damageSources().magic(), ekHasar);
                }

                // Görsel ve işitsel gümüş yanığı efektleri
                if (target.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.SMOKE,
                            target.getX(), target.getY() + 1.0, target.getZ(),
                            20, 0.3, 0.5, 0.3, 0.05);
                    serverLevel.playSound(null, target.blockPosition(),
                            SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8f, 1.2f);
                }

                targetPlayer.displayClientMessage(
                        Component.translatable("message.wolfblood.gumus_yakti"), true);
            }
        }

        return sonuc;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        tooltipComponents.add(Component.translatable("item.wolfblood.gumus_hancer.tooltip")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
    }
}
