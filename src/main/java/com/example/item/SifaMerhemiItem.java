package com.example.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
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
 * Şifa Merhemi:
 * Kurt dişi ve ay taşının kadim şifalı bitkilerle harmanlanmasıyla yapılan merhem.
 * Hızlıca sürülür/tüketilir, 4 kalp (8 can) yeniler ve 30 saniye cooldown uygular.
 */
public class SifaMerhemiItem extends Item {

    // Kolayca ayarlanabilir sabitler
    public static final float IYILESTIRME_MIKTARI = 8.0f; // 4 kalp
    public static final int COOLDOWN_TICKS = 20 * 30; // 30 saniye
    public static final int KULLANIM_SURESI_TICK = 16; // Hızlı kullanım (~0.8 saniye)

    public SifaMerhemiItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return KULLANIM_SURESI_TICK;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.EAT;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        // Can zaten doluysa ziyan olmasın
        if (player.getHealth() >= player.getMaxHealth()) {
            return InteractionResultHolder.fail(itemStack);
        }

        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (!level.isClientSide && livingEntity instanceof Player player) {
            // Canı 4 kalp iyileştir
            player.heal(IYILESTIRME_MIKTARI);

            // 30 saniye bekleme süresi
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);

            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.HONEY_DRINK, SoundSource.PLAYERS, 0.8f, 1.2f);

            // Hayatta kalma modunda eşyayı tüket ve kase ver
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                ItemStack bowl = new ItemStack(Items.BOWL);
                if (stack.isEmpty()) {
                    return bowl;
                }
                if (!player.getInventory().add(bowl)) {
                    player.drop(bowl, false);
                }
                return stack;
            }
        }
        return super.finishUsingItem(stack, level, livingEntity);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        tooltipComponents.add(
                Component.translatable("item.wolfblood.sifa_merhemi.tooltip")
                        .withStyle(ChatFormatting.GREEN)
        );
        tooltipComponents.add(
                Component.translatable("item.wolfblood.sifa_merhemi.lore")
                        .withStyle(ChatFormatting.DARK_GREEN, ChatFormatting.ITALIC)
        );
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
    }
}
