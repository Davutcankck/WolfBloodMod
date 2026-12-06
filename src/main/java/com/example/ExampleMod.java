package com.example;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Wolf;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExampleMod implements ModInitializer {
	public static final String MOD_ID = "wolfblood";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		WolfItem.register();
		WolfTransform.register();
		WolfProgression.register();
		WolfSkillPassives.register();
		WolfEffects.register();
		WolfCommands.register();

		// Kurt öldüğünde Kurt Dişi düşme mantığı (%25 şans)
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
			if (!entity.level().isClientSide && entity instanceof Wolf wolf) {
				if (wolf.getRandom().nextFloat() < WolfItem.KURT_DISI_DUSME_SANSI) {
					wolf.spawnAtLocation(WolfItem.KURT_DISI);
				}
			}
		});

		LOGGER.info("WOLF BLOOD modu yükleniyor...");
	}

	public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}
}
