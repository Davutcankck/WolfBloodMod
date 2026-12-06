package com.example;

import com.example.item.AyTasiItem;
import com.example.item.GumusHancerItem;
import com.example.item.GumusKulceItem;
import com.example.item.KaosMuhruItem;
import com.example.item.KaosOzuItem;
import com.example.item.KurtKaniSisesiItem;
import com.example.item.SifaMerhemiItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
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

public class WolfItem {

    // Kurt Dişi düşme şansı (Kurt öldürüldüğünde %25 şans)
    public static final float KURT_DISI_DUSME_SANSI = 0.25f;

    public static final Item KURT_OTU = new Item(new Item.Properties()
            .food(new FoodProperties.Builder()
                    .nutrition(1)
                    .effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 15, 1), 1.0f)
                    .saturationMod(0.1f)
                    .alwaysEat()
                    .build()
            ));

    public static final Item KURT_DISI = new Item(new Item.Properties());

    public static final Item KURT_KANI = new Item(new Item.Properties().stacksTo(1));

    public static final Item GUMUS = new Item(new Item.Properties());

    // =========================================================================
    // YENİ EKLENEN EŞYALAR (TUR 1)
    // =========================================================================
    public static final Item KAOS_MUHRU = new KaosMuhruItem(new Item.Properties());
    public static final Item GUMUS_HANCER = new GumusHancerItem(new Item.Properties());
    public static final Item KURT_KANI_SISESI = new KurtKaniSisesiItem(new Item.Properties());
    public static final Item AY_TASI = new AyTasiItem(new Item.Properties());

    // =========================================================================
    // YENİ EKLENEN EŞYALAR (TUR 2)
    // =========================================================================
    public static final Item GUMUS_KULCE = new GumusKulceItem(new Item.Properties());
    public static final Item KAOS_OZU = new KaosOzuItem(new Item.Properties());
    public static final Item SIFA_MERHEMI = new SifaMerhemiItem(new Item.Properties());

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

        CreativeModeTab wolfTab = FabricItemGroup.builder()
                .title(Component.translatable("WolfBlood"))
                .icon(() -> new ItemStack(KURT_DISI))
                .displayItems((parameters, output) -> {
                    output.accept(KURT_OTU);
                    output.accept(KURT_DISI);
                    output.accept(KURT_KANI);
                    output.accept(GUMUS);

                    // Tur 1 eşyaları
                    output.accept(KAOS_MUHRU);
                    output.accept(GUMUS_HANCER);
                    output.accept(KURT_KANI_SISESI);
                    output.accept(AY_TASI);

                    // Tur 2 eşyaları
                    output.accept(GUMUS_KULCE);
                    output.accept(KAOS_OZU);
                    output.accept(SIFA_MERHEMI);
                })
                .build();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
                new ResourceLocation(ExampleMod.MOD_ID, "main"), wolfTab);
    }
}
