package com.example;

import com.example.item.ArinmaIksiriItem;
import com.example.item.AyTasiItem;
import com.example.item.GumusHancerItem;
import com.example.item.GumusKulceItem;
import com.example.item.KaosMuhruItem;
import com.example.item.KaosOzuItem;
import com.example.item.KurtKaniSisesiItem;
import com.example.item.SifaMerhemiItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class WolfItem {

    public static final Item KURT_OTU = new TooltipItem(new Item.Properties()
            .food(new FoodProperties.Builder()
                    .nutrition(1)
                    .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 15, 1), 1.0f)
                    .saturationMod(0.1f)
                    .alwaysEat()
                    .build()
            ), "item.wolfblood.kurt_otu.tooltip", ChatFormatting.GREEN);

    public static final Item KURT_DISI = new TooltipItem(new Item.Properties(),
            "item.wolfblood.kurt_disi.tooltip", ChatFormatting.GRAY);

    public static final Item KURT_KANI = new TooltipItem(new Item.Properties().stacksTo(1),
            "item.wolfblood.kurt_kani_iksiri.tooltip", ChatFormatting.DARK_RED);

    public static final Item GUMUS = new TooltipItem(new Item.Properties(),
            "item.wolfblood.gumus.tooltip", ChatFormatting.GRAY);

    // =========================================================================
    // TUR 1 EŞYALARI
    // =========================================================================
    public static final Item KAOS_MUHRU = new KaosMuhruItem(new Item.Properties());
    public static final Item GUMUS_HANCER = new GumusHancerItem(new Item.Properties());
    public static final Item KURT_KANI_SISESI = new KurtKaniSisesiItem(new Item.Properties());
    public static final Item AY_TASI = new AyTasiItem(new Item.Properties());

    // =========================================================================
    // TUR 2 EŞYALARI
    // =========================================================================
    public static final Item GUMUS_KULCE = new GumusKulceItem(new Item.Properties());
    public static final Item KAOS_OZU = new KaosOzuItem(new Item.Properties());
    public static final Item SIFA_MERHEMI = new SifaMerhemiItem(new Item.Properties());

    // =========================================================================
    // FAZ 2 EŞYALARI
    // =========================================================================
    public static final Item ARINMA_IKSIRI = new ArinmaIksiriItem(new Item.Properties());

    public static void register() {
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ExampleMod.MOD_ID, "kurt_otu"), KURT_OTU);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ExampleMod.MOD_ID, "kurt_disi"), KURT_DISI);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ExampleMod.MOD_ID, "kurt_kani_iksiri"), KURT_KANI);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ExampleMod.MOD_ID, "gumus"), GUMUS);

        // Tur 1 eşyalarının kaydı
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ExampleMod.MOD_ID, "kaos_muhru"), KAOS_MUHRU);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ExampleMod.MOD_ID, "gumus_hancer"), GUMUS_HANCER);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ExampleMod.MOD_ID, "kurt_kani_sisesi"), KURT_KANI_SISESI);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ExampleMod.MOD_ID, "ay_tasi"), AY_TASI);

        // Tur 2 eşyalarının kaydı
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ExampleMod.MOD_ID, "gumus_kulce"), GUMUS_KULCE);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ExampleMod.MOD_ID, "kaos_ozu"), KAOS_OZU);
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ExampleMod.MOD_ID, "sifa_merhemi"), SIFA_MERHEMI);

        // Faz 2 eşyalarının kaydı
        Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ExampleMod.MOD_ID, "arinma_iksiri"), ARINMA_IKSIRI);

        CreativeModeTab wolfTab = FabricItemGroup.builder()
                .title(Component.translatable("WolfBlood"))
                .icon(() -> new ItemStack(KURT_DISI))
                .displayItems((parameters, output) -> {
                    output.accept(KURT_OTU);
                    output.accept(KURT_DISI);
                    output.accept(KURT_KANI);
                    output.accept(KURT_KANI_SISESI);
                    output.accept(ARINMA_IKSIRI);
                    output.accept(SIFA_MERHEMI);

                    output.accept(GUMUS);
                    output.accept(GUMUS_KULCE);
                    output.accept(GUMUS_HANCER);
                    output.accept(AY_TASI);
                    output.accept(KAOS_OZU);
                    output.accept(KAOS_MUHRU);

                    // Dünya blokları
                    output.accept(WolfBlocks.GUMUS_CEVHERI_ITEM);
                    output.accept(WolfBlocks.DEEPSLATE_GUMUS_CEVHERI_ITEM);
                    output.accept(WolfBlocks.KURT_OTU_BITKISI_ITEM);
                })
                .build();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
                new ResourceLocation(ExampleMod.MOD_ID, "main"), wolfTab);
    }

    /** Basit materyal ve iksir eşyaları için çevrilebilir tooltip destekli yardımcı Item sınıfı. */
    private static class TooltipItem extends Item {
        private final String tooltipKey;
        private final ChatFormatting color;

        TooltipItem(Properties properties, String tooltipKey, ChatFormatting color) {
            super(properties);
            this.tooltipKey = tooltipKey;
            this.color = color;
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
            tooltipComponents.add(Component.translatable(tooltipKey).withStyle(color, ChatFormatting.ITALIC));
            super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        }
    }
}
