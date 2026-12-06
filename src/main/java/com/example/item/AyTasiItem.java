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
 * Ay Taşı:
 * Kadim ay ışığının kristalleşmiş parçası.
 * Gelecekteki ritüel ve üretim tariflerinde materyal olarak kullanılır.
 */
public class AyTasiItem extends Item {

    public AyTasiItem(Properties properties) {
        super(properties.stacksTo(64));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        tooltipComponents.add(
                Component.translatable("item.wolfblood.ay_tasi.tooltip")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC)
        );
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
    }
}
