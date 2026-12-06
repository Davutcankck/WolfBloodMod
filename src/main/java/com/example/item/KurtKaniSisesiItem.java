package com.example.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Kurt Kanı Şişesi:
 * İçilebilen iksir eşyası.
 * İçildiğinde oyuncuya kısa süreli Güç ve Hız efekti verir.
 * 60 saniye kullanım bekleme süresi (cooldown) vardır.
 */
public class KurtKaniSisesiItem extends Item {

    // =========================================================================
    // AYARLANABİLİR DEĞERLER VE SABİTLER
    // =========================================================================
    public static final int ICME_SURESI_TICK = 32;               // Vanilla iksir içme süresi
    public static final int COOLDOWN_TICK = 20 * 60;             // 60 saniye cooldown
    public static final int GUC_SURESI_TICK = 20 * 15;           // 15 saniye Güç efekti
    public static final int GUC_SEVIYESI = 1;                    // Güç II (0 = Seviye 1, 1 = Seviye 2)
    public static final int HIZ_SURESI_TICK = 20 * 20;           // 20 saniye Hız efekti
    public static final int HIZ_SEVIYESI = 1;                    // Hız II (0 = Seviye 1, 1 = Seviye 2)

    public KurtKaniSisesiItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return ICME_SURESI_TICK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof Player player) {
            // Güç ve Hız efektlerini ver
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, GUC_SURESI_TICK, GUC_SEVIYESI));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, HIZ_SURESI_TICK, HIZ_SEVIYESI));

            // 60 saniyelik bekleme süresi uygula
            player.getCooldowns().addCooldown(this, COOLDOWN_TICK);

            // Kurt hırlaması ve yutkunma sesi
            level.playSound(null, player.blockPosition(), SoundEvents.WOLF_GROWL, SoundSource.PLAYERS, 0.8f, 1.1f);
            player.awardStat(Stats.ITEM_USED.get(this));

            // Şişeyi tüket ve boş cam şişe ver
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                if (stack.isEmpty()) {
                    return new ItemStack(Items.GLASS_BOTTLE);
                }
                player.getInventory().add(new ItemStack(Items.GLASS_BOTTLE));
            }
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        tooltipComponents.add(Component.translatable("item.wolfblood.kurt_kani_sisesi.tooltip")
                .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
    }
}
