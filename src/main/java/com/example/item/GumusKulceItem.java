package com.example.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Gümüş Külçe:
 * Kurt adamlara ve karanlık yaratıklara karşı ölümcül saflıkta işlenmiş gümüş metal.
 * Silah, zırh ve ritüel üretiminde kullanılır.
 */
public class GumusKulceItem extends Item {

    public GumusKulceItem(Properties properties) {
        super(properties.stacksTo(64));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        tooltipComponents.add(
                Component.translatable("item.wolfblood.gumus_kulce.tooltip")
                        .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
        );
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
    }
}
