package com.example.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Kaos Özü:
 * Hiçliğin ve kozmik karmaşanın yoğunlaşmış saf hali.
 * Daimi bir mor parıltıya sahiptir.
 */
public class KaosOzuItem extends Item {

    public KaosOzuItem(Properties properties) {
        super(properties.stacksTo(64).rarity(Rarity.RARE));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        // Büyülü/mor parıltı (enchantment glint) efekti
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        tooltipComponents.add(
                Component.translatable("item.wolfblood.kaos_ozu.tooltip")
                        .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC)
        );
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
    }
}
