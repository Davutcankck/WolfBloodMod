package com.example.item;

import com.example.InfectionData;
import com.example.WolfProgression;
import com.example.WolfSkill;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Kaos Mührü:
 * Kaos dalını açan tek resmi eşya.
 * Koşullar (sunucuda doğrulanır):
 *  - Oyuncu enfekte olmalı
 *  - Yetenek ağacında "Alfa Kurdu" yeteneği açılmış olmalı
 *  - Kaos Mührü daha önce işlenmemiş olmalı
 */
public class KaosMuhruItem extends Item {

    public KaosMuhruItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.RARE));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true; // Büyülü parıltı efekti
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            InfectionData data = InfectionData.get(serverPlayer.server);
            UUID uuid = serverPlayer.getUUID();

            if (!data.isInfected(uuid)) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.wolfblood.kaos_muhru.kurt_degilsin"), true);
                return InteractionResultHolder.fail(stack);
            }

            if (data.hasChaosSeal(uuid)) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.wolfblood.kaos_muhru.zaten_var"), true);
                return InteractionResultHolder.fail(stack);
            }

            if (!WolfSkill.ALFA_KURDU.acikMi(data.getSkillIds(uuid))) {
                serverPlayer.displayClientMessage(
                        Component.translatable("message.wolfblood.kaos_muhru.alfa_gerekli"), true);
                return InteractionResultHolder.fail(stack);
            }

            // Mührü işle ve kaydet
            data.setChaosSeal(uuid, true);
            WolfProgression.senkronla(serverPlayer, data);

            // Ses ve parçacık efektleri
            serverPlayer.serverLevel().playSound(null, serverPlayer.blockPosition(),
                    SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.7f, 0.9f);
            serverPlayer.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL,
                    serverPlayer.getX(), serverPlayer.getY() + 1.0, serverPlayer.getZ(),
                    60, 0.4, 0.8, 0.4, 0.1);

            serverPlayer.sendSystemMessage(
                    Component.translatable("message.wolfblood.kaos_muhru.basarili"));
            serverPlayer.awardStat(Stats.ITEM_USED.get(this));

            if (!serverPlayer.getAbilities().instabuild) {
                stack.shrink(1);
            }
            return InteractionResultHolder.sidedSuccess(stack, false);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        tooltipComponents.add(Component.translatable("item.wolfblood.kaos_muhru.tooltip")
                .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
    }
}
