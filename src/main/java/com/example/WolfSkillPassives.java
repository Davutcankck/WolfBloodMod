package com.example;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Kurt Adam Yetenek Ağacındaki 22 yeteneğin tamamını açıklamalarıyla birebir uyumlu şekilde
 * oyuna bağlayan sınıf:
 *  - LivingEntityHurtMixin üzerinden tek vuruşta hasar/çarpan ve düşme hasarı azaltma
 *  - ALLOW_DAMAGE üzerinden sıyrılma (dodge) ve kısa süreli dokunulmazlık
 *  - AFTER_DAMAGE üzerinden kanama, can çalma, ardışık saldırı hızı ve Kaos alan hasarı
 *  - AFTER_DEATH üzerinden Kurt XP kazanımı, Avcının Ziyafeti ve Kan Banyosu
 *  - Kalıcı istatistik (Attribute) bonusları
 */
public class WolfSkillPassives {

    // Vahşi Uyanış (kök yetenek) başlangıç değerleri — tüm taban statların tek doğruluk kaynağı
    public static final double VAHSI_UYANIS_CAN        = 4.0;  // +2 Kalp (insan + kurt formu)
    public static final double VAHSI_UYANIS_FORM_HIZ   = 0.10; // +%10 Hız (sadece kurt formu)
    public static final double VAHSI_UYANIS_FORM_HASAR = 0.15; // +%15 Hasar (sadece kurt formu)

    // Attribute modifier UUID'leri
    private static final UUID FORM_HIZ_ID             = UUID.fromString("a1111111-0000-0000-0000-000000000001");
    private static final UUID FORM_HASAR_ID           = UUID.fromString("a2222222-0000-0000-0000-000000000002");
    private static final UUID YETENEK_CAN_ID          = UUID.fromString("b1111111-0000-0000-0000-000000000001");
    private static final UUID YETENEK_HIZ_ID          = UUID.fromString("b2222222-0000-0000-0000-000000000002");
    private static final UUID YETENEK_HASAR_ID        = UUID.fromString("b3333333-0000-0000-0000-000000000003");
    private static final UUID YETENEK_SALDIRI_HIZI_ID = UUID.fromString("b5555555-0000-0000-0000-000000000005");

    // Gölge Sıyrılması: bekleme süresi (10 sn = 200 tick) ve kısa dokunulmazlık penceresi (1.5 sn = 30 tick)
    private static final Map<UUID, Long> GOLGE_SIYRILMA_BEKLEME = new HashMap<>();
    private static final Map<UUID, Long> GOLGE_SIYRILMA_DOKUNULMAZLIK = new HashMap<>();
    private static final long GOLGE_SIYRILMA_COOLDOWN_TICK = 200L;
    private static final long GOLGE_SIYRILMA_IMMUNITY_TICK = 30L;

    // Savaş Kudurusu: ardışık vuruş yığını (en fazla 4 yığın, 4 sn = 80 tick içinde yenilenir)
    private static final Map<UUID, Integer> KUDURUS_YIGINI = new HashMap<>();
    private static final Map<UUID, Long> KUDURUS_SON_VURUS = new HashMap<>();
    private static final int KUDURUS_MAX_YIGIN = 4;
    private static final long KUDURUS_SURE_TICK = 80L;

    // Kaos Patlaması alan hasarının kendi kendini tekrar tetiklemesini önleyen re-entrancy koruması
    private static final ThreadLocal<Boolean> KAOS_AOE_AKTIF = ThreadLocal.withInitial(() -> Boolean.FALSE);

    public static void register() {
        // ================= CANAVAR ÖLDÜRME: XP, AVCININ ZİYAFETİ & KAN BANYOSU =================
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (damageSource.getEntity() instanceof ServerPlayer killer) {
                onEntityKilledByPlayer(killer, entity);
            }
        });

        // ================= HASAR ÖNCESİ: SIYRILMA (DODGE) & DOKUNULMAZLIK =================
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayer player) {
                return onPlayerAllowDamage(player, source, amount);
            }
            return true;
        });

        // ================= PERİYODİK ETKİLER (Her saniye) =================
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            onServerTick(server);
        });
    }

    /**
     * {@link com.example.mixin.LivingEntityHurtMixin} tarafından {@code LivingEntity#hurt}
     * başarılı olduğunda ({@code return true}) çağrılır.
     */
    public static void hasarSonrasiUygula(LivingEntity entity, DamageSource source, float damageTaken) {
        if (entity.level().isClientSide || damageTaken <= 0.0F) {
            return;
        }

        // Oyuncu gerçek hasar aldıysa Gölge Sıyrılması'nı tetikle
        if (entity instanceof ServerPlayer victimPlayer) {
            tetikleGolgeSiyrilma(victimPlayer);
        }

        // Oyuncu saldırı gerçekleştirdiyse (Kaos AoE alt vuruşu hariç) vuruş etkilerini uygula
        if (!Boolean.TRUE.equals(KAOS_AOE_AKTIF.get())
                && source.getEntity() instanceof ServerPlayer attacker
                && attacker != entity) {
            onPlayerAfterDealDamage(attacker, entity, damageTaken);
        }
    }

    // ================= TEK VURUŞ HASAR DEĞİŞTİRİCİ (LivingEntityHurtMixin -> @ModifyVariable) =================

    /**
     * {@link com.example.mixin.LivingEntityHurtMixin} tarafından {@code LivingEntity#hurt} HEAD noktasında çağrılır.
     * Ekstra hasar çarpanları ve düşme hasarı azaltması tek vuruşta doğrudan {@code amount} üzerinden uygulanır.
     */
    public static float hesaplaHasarMiktari(LivingEntity victim, DamageSource source, float amount) {
        if (Boolean.TRUE.equals(KAOS_AOE_AKTIF.get()) || amount <= 0.0F) {
            return amount;
        }

        float yeniHasar = amount;

        // 1. Savunma tarafı: Tüy Düşüşü (tuy_dususu) — yüksek düşüşlerde hasarı %70 azaltır
        if (victim instanceof ServerPlayer victimPlayer && source.is(DamageTypeTags.IS_FALL)) {
            InfectionData data = InfectionData.get(victimPlayer.server);
            UUID uuid = victimPlayer.getUUID();
            if (data.isInfected(uuid) && data.getSkillIds(uuid).contains("tuy_dususu")) {
                if (yeniHasar > 10.0F) {
                    yeniHasar *= 0.30F;
                    victimPlayer.serverLevel().sendParticles(ParticleTypes.CLOUD,
                            victimPlayer.getX(), victimPlayer.getY() + 0.2, victimPlayer.getZ(),
                            12, 0.35, 0.1, 0.35, 0.03);
                }
            }
        }

        // 2. Saldırı tarafı: Oyuncunun verdiği yakın dövüş / doğrudan saldırı bonusları
        if (source.getEntity() instanceof ServerPlayer attacker && attacker != victim) {
            InfectionData data = InfectionData.get(attacker.server);
            UUID uuid = attacker.getUUID();
            if (data.isInfected(uuid)) {
                Set<String> skills = data.getSkillIds(uuid);

                // Hiçlik Pençesi (hiclik_pencesi): Hedefin zırhını kısmen yok sayan delici bonus
                if (skills.contains("hiclik_pencesi")) {
                    int zirh = victim.getArmorValue();
                    float delmeOrani = 0.15F + Math.min(0.35F, zirh * 0.015F);
                    yeniHasar *= (1.0F + delmeOrani);
                    attacker.serverLevel().sendParticles(ParticleTypes.PORTAL,
                            victim.getX(), victim.getY() + 0.8, victim.getZ(),
                            6, 0.2, 0.3, 0.2, 0.1);
                }

                // Kaosun Enkarnasyonu (kaosun_enkarnasyonu): Dönüşmüş formda yıkıcı güç patlaması (+%25 hasar)
                if (skills.contains("kaosun_enkarnasyonu") && data.isTransformed(uuid)) {
                    yeniHasar *= 1.25F;
                    attacker.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL,
                            victim.getX(), victim.getY() + 0.9, victim.getZ(),
                            8, 0.25, 0.35, 0.25, 0.06);
                }

                // Yırtıcı Dehşet (yirtici_dehset): Canı %25 veya altındaki hedeflere +%50 infaz hasarı
                if (skills.contains("yirtici_dehset")
                        && victim.getMaxHealth() > 0.0F
                        && (victim.getHealth() / victim.getMaxHealth()) <= 0.25F) {
                    yeniHasar *= 1.50F;
                    attacker.serverLevel().playSound(null, victim.blockPosition(),
                            SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0F, 0.8F);
                    attacker.serverLevel().sendParticles(ParticleTypes.ENCHANTED_HIT,
                            victim.getX(), victim.getY() + 0.8, victim.getZ(),
                            15, 0.3, 0.4, 0.3, 0.1);
                }
            }
        }

        return yeniHasar;
    }

    // ================= XP KAZANIMI, SEVİYE ATLAMA & ÖLDÜRME ETKİLERİ =================

    private static void onEntityKilledByPlayer(ServerPlayer killer, LivingEntity victim) {
        InfectionData data = InfectionData.get(killer.server);
        UUID uuid = killer.getUUID();

        if (!data.isInfected(uuid)) {
            return;
        }

        Set<String> skills = data.getSkillIds(uuid);

        // XP Miktarı
        int xp;
        if (victim instanceof EnderDragon || victim instanceof WitherBoss) {
            xp = 500;
        } else if (victim instanceof Enemy || victim instanceof Monster) {
            xp = 25;
        } else if (victim instanceof ServerPlayer) {
            xp = 80;
        } else {
            xp = 6;
        }

        // Alfa Kurdu bonusu: +%25 daha fazla XP
        if (WolfSkill.ALFA_KURDU.acikMi(skills)) {
            xp = (int) (xp * 1.25);
        }

        // Kurt adam formundayken +%20 XP bonusu
        if (data.isTransformed(uuid)) {
            xp = (int) (xp * 1.20);
        }

        int eskiSeviye = data.getSeviye(uuid);
        data.xpEkle(uuid, xp);
        int yeniSeviye = data.getSeviye(uuid);

        if (yeniSeviye > eskiSeviye) {
            WolfRutbe rutbe = WolfRutbe.seviyeyeGore(yeniSeviye);
            killer.sendSystemMessage(Component.literal("§6§l[KURT KANI] §eSeviye atladın! §f" + rutbe.getAd()
                    + " (Sv." + yeniSeviye + ") §erütbesine ulaştın! (§a+1 Yetenek Puanı§e)"));
            killer.serverLevel().playSound(null, killer.blockPosition(),
                    SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0f, 1.0f);
            uygulaBonuslar(killer, data);
        }

        WolfProgression.senkronla(killer, data);

        // Avcının Ziyafeti (avcinin_ziyafeti): Düşman katledildiğinde anında can yeniler
        if (skills.contains("avcinin_ziyafeti")) {
            float yenileme;
            if (victim instanceof EnderDragon || victim instanceof WitherBoss) {
                yenileme = 8.0F;
            } else if (victim instanceof Enemy || victim instanceof Monster || victim instanceof ServerPlayer) {
                yenileme = 4.0F;
            } else {
                yenileme = 2.0F;
            }
            killer.heal(yenileme);
            killer.serverLevel().sendParticles(ParticleTypes.HEART,
                    killer.getX(), killer.getY() + 1.2, killer.getZ(), 5, 0.3, 0.3, 0.3, 0.05);
            killer.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL,
                    killer.getX(), killer.getY() + 0.9, killer.getZ(), 10, 0.3, 0.4, 0.3, 0.08);
        }

        // Kan Banyosu (kan_banyosu): Düşman öldürülünce anında yenilenme ve hız
        if (skills.contains("kan_banyosu")) {
            killer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, false, true, true));
            killer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1, false, true, true));
            killer.serverLevel().sendParticles(ParticleTypes.CRIMSON_SPORE,
                    killer.getX(), killer.getY() + 1.0, killer.getZ(), 20, 0.4, 0.6, 0.4, 0.1);
        }
    }

    // ================= OYUNCU HASAR ALIRKEN (SAVUNMA / SIYRILMA) =================

    private static boolean onPlayerAllowDamage(ServerPlayer player, DamageSource source, float amount) {
        InfectionData data = InfectionData.get(player.server);
        UUID uuid = player.getUUID();
        if (!data.isInfected(uuid)) return true;

        Set<String> skills = data.getSkillIds(uuid);
        long simdi = player.serverLevel().getGameTime();

        // Gölge Sıyrılması (golge_siyrilma) aktif kısa dokunulmazlık penceresi
        Long dokunulmazlikBitis = GOLGE_SIYRILMA_DOKUNULMAZLIK.get(uuid);
        if (dokunulmazlikBitis != null) {
            if (simdi <= dokunulmazlikBitis && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                player.serverLevel().sendParticles(ParticleTypes.SMOKE,
                        player.getX(), player.getY() + 0.9, player.getZ(), 6, 0.25, 0.4, 0.25, 0.02);
                return false;
            } else if (simdi > dokunulmazlikBitis) {
                GOLGE_SIYRILMA_DOKUNULMAZLIK.remove(uuid);
            }
        }

        // Tüy Düşüşü (tuy_dususu): 10 hasar altındaki düşüşleri tamamen engeller (10 üstü HurtMixin'de %70 azaltılır)
        if (skills.contains("tuy_dususu") && source.is(DamageTypeTags.IS_FALL) && amount <= 10.0F) {
            player.serverLevel().sendParticles(ParticleTypes.CLOUD,
                    player.getX(), player.getY() + 0.2, player.getZ(), 8, 0.3, 0.1, 0.3, 0.02);
            return false;
        }

        // Gölge Adım (golge_adim): Saldırılardan %20 ihtimalle gölgelere sığınarak sıyrılma
        if (skills.contains("golge_adim") && source.getEntity() != null) {
            if (player.getRandom().nextFloat() < 0.20F) {
                player.serverLevel().playSound(null, player.blockPosition(),
                        SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6F, 1.5F);
                player.serverLevel().sendParticles(ParticleTypes.SQUID_INK,
                        player.getX(), player.getY() + 0.9, player.getZ(), 12, 0.35, 0.5, 0.35, 0.05);
                player.displayClientMessage(Component.literal("§5*Gölgeye Sıyrıldın!*"), true);
                return false;
            }
        }

        // Hayvani Refleks (hayvani_refleks): Saldırılardan %15 ihtimalle sıyrılma
        if (skills.contains("hayvani_refleks") && source.getEntity() != null) {
            if (player.getRandom().nextFloat() < 0.15F) {
                player.serverLevel().playSound(null, player.blockPosition(),
                        SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.8F);
                player.serverLevel().sendParticles(ParticleTypes.POOF,
                        player.getX(), player.getY() + 0.8, player.getZ(), 10, 0.3, 0.4, 0.3, 0.05);
                player.displayClientMessage(Component.literal("§e*Sıyrıldın!*"), true);
                return false;
            }
        }

        return true;
    }

    private static void tetikleGolgeSiyrilma(ServerPlayer player) {
        InfectionData data = InfectionData.get(player.server);
        UUID uuid = player.getUUID();
        if (!data.isInfected(uuid) || !data.getSkillIds(uuid).contains("golge_siyrilma")) {
            return;
        }

        long simdi = player.serverLevel().getGameTime();
        Long son = GOLGE_SIYRILMA_BEKLEME.get(uuid);
        if (son == null || simdi - son >= GOLGE_SIYRILMA_COOLDOWN_TICK) {
            GOLGE_SIYRILMA_BEKLEME.put(uuid, simdi);
            GOLGE_SIYRILMA_DOKUNULMAZLIK.put(uuid, simdi + GOLGE_SIYRILMA_IMMUNITY_TICK);
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 2, false, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 40, 0, false, false, true));
            player.serverLevel().sendParticles(ParticleTypes.SMOKE,
                    player.getX(), player.getY() + 1.0, player.getZ(), 15, 0.3, 0.5, 0.3, 0.05);
            player.displayClientMessage(Component.literal("§b*Gölge Sıyrılması!*"), true);
        }
    }

    // ================= OYUNCU SALDIRDIKTAN SONRA (AFTER_DAMAGE) =================

    private static void onPlayerAfterDealDamage(ServerPlayer attacker, LivingEntity victim, float damageTaken) {
        InfectionData data = InfectionData.get(attacker.server);
        UUID uuid = attacker.getUUID();
        if (!data.isInfected(uuid)) return;

        Set<String> skills = data.getSkillIds(uuid);

        // Avcının Şöleni (avcinin_soleni): Vurulan hasarın %15'i can olarak döner
        if (skills.contains("avcinin_soleni")) {
            float canCalma = Math.max(0.5F, damageTaken * 0.15F);
            attacker.heal(canCalma);
            attacker.serverLevel().sendParticles(ParticleTypes.HEART,
                    attacker.getX(), attacker.getY() + 1.2, attacker.getZ(), 2, 0.2, 0.2, 0.2, 0.0);
        }

        // Derin Yırtık (derin_yirtik): 4 saniyelik kanama (Wither I)
        if (skills.contains("derin_yirtik")) {
            victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0, false, false, true));
            attacker.serverLevel().sendParticles(ParticleTypes.CRIMSON_SPORE,
                    victim.getX(), victim.getY() + 0.8, victim.getZ(), 8, 0.2, 0.3, 0.2, 0.05);
        }

        // Savaş Kudurusu (savas_kudurusu): Art arda vurdukça saldırı hızı kademeli artar (en fazla 4 yığın)
        if (skills.contains("savas_kudurusu")) {
            long simdi = attacker.serverLevel().getGameTime();
            Long sonVurus = KUDURUS_SON_VURUS.get(uuid);
            int yigin = (sonVurus != null && simdi - sonVurus <= KUDURUS_SURE_TICK)
                    ? Math.min(KUDURUS_MAX_YIGIN, KUDURUS_YIGINI.getOrDefault(uuid, 0) + 1)
                    : 1;
            KUDURUS_YIGINI.put(uuid, yigin);
            KUDURUS_SON_VURUS.put(uuid, simdi);
            uygulaSaldiriHiziYigini(attacker, yigin);
            attacker.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, (int) KUDURUS_SURE_TICK, yigin - 1, false, false, false));
        }

        // Kaos Patlaması (kaos_patlamasi): Re-entrancy korumalı kaotik alan hasarı
        if (skills.contains("kaos_patlamasi")) {
            AABB alan = victim.getBoundingBox().inflate(3.5);
            KAOS_AOE_AKTIF.set(Boolean.TRUE);
            try {
                for (LivingEntity cevredeki : attacker.serverLevel().getEntitiesOfClass(LivingEntity.class, alan)) {
                    if (cevredeki != attacker && cevredeki != victim
                            && (cevredeki instanceof Enemy || cevredeki instanceof Monster)) {
                        cevredeki.hurt(attacker.damageSources().magic(), 3.5F);
                        attacker.serverLevel().sendParticles(ParticleTypes.WITCH,
                                cevredeki.getX(), cevredeki.getY() + 0.6, cevredeki.getZ(),
                                6, 0.25, 0.25, 0.25, 0.05);
                    }
                }
            } finally {
                KAOS_AOE_AKTIF.set(Boolean.FALSE);
            }
        }

        // Kaosun Enkarnasyonu (kaosun_enkarnasyonu): Dönüşmüş formda hedefe körlük/zayıflık ve oyuncuya direnç
        if (skills.contains("kaosun_enkarnasyonu") && data.isTransformed(uuid)) {
            victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false, true));
            victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1, false, false, true));
            attacker.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, false, false, false));
        }
    }

    // ================= HER SANİYE TETİKLENEN PASİFLER =================

    private static void onServerTick(MinecraftServer server) {
        InfectionData data = InfectionData.get(server);

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID uuid = player.getUUID();
            if (!data.isInfected(uuid)) continue;

            Set<String> skills = data.getSkillIds(uuid);
            long simdi = player.serverLevel().getGameTime();

            // Savaş Kudurusu yığın süresi dolduysa saldırı hızı bonusunu temizle
            Long sonVurus = KUDURUS_SON_VURUS.get(uuid);
            if (sonVurus != null && simdi - sonVurus > KUDURUS_SURE_TICK) {
                KUDURUS_SON_VURUS.remove(uuid);
                KUDURUS_YIGINI.remove(uuid);
                uygulaSaldiriHiziYigini(player, 0);
            }

            // Vahşi Uyanış (kök yetenek): Karanlıkta veya geceleri Gece Görüşü
            if (WolfSkill.VAHSI_UYANIS.acikMi(skills)) {
                if (player.serverLevel().isNight() || player.serverLevel().getRawBrightness(player.blockPosition(), 0) < 6) {
                    player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, false, false, false));
                }
            }

            // Rüzgar Adımı (ruzgar_adimi): Koşarken ani hız patlaması ve zıplama desteği
            if (skills.contains("ruzgar_adimi") && player.isSprinting()) {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, false, false, false));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, 0, false, false, false));
            }

            // Göksel Kurt (goksel_kurt): Sınırsız çeviklik — yüksek zıplama ve yavaşlatma bağışıklığı
            if (skills.contains("goksel_kurt")) {
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 40, 1, false, false, false));
                player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }

            // Yırtıcı İçgüdü (yirtici_icgudu): Yakındaki kurtlar oyuncuya düşman olmaz
            if (skills.contains("yirtici_icgudu")) {
                AABB kurtAlani = player.getBoundingBox().inflate(12.0);
                for (Wolf kurt : player.serverLevel().getEntitiesOfClass(Wolf.class, kurtAlani)) {
                    if (kurt.getTarget() == player) {
                        kurt.setTarget(null);
                    }
                }
            }
        }
    }

    // ================= STATÜ VE ATTRIBUTE BONUSLARI =================

    public static void uygulaBonuslar(ServerPlayer player, InfectionData data) {
        UUID uuid = player.getUUID();
        if (!data.isInfected(uuid)) {
            kaldirBonuslar(player);
            return;
        }

        Set<String> skills = data.getSkillIds(uuid);
        boolean vahsiUyanisAcik = skills.contains("vahsi_uyanis") || WolfSkill.VAHSI_UYANIS.acikMi(skills);
        boolean kurtFormunda = data.isTransformed(uuid);

        // 1. Ekstra Can (vahsi_uyanis + alfa_kurdu)
        double ekstraCan = 0.0;
        if (vahsiUyanisAcik)               ekstraCan += VAHSI_UYANIS_CAN;
        if (skills.contains("alfa_kurdu")) ekstraCan += 6.0;

        AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.removeModifier(YETENEK_CAN_ID);
            if (ekstraCan > 0.0) {
                healthAttr.addTransientModifier(new AttributeModifier(
                        YETENEK_CAN_ID, "kurt_yetenek_can", ekstraCan, AttributeModifier.Operation.ADDITION));
            }
        }

        // 2. Saldırı Hasarı (kalıcı yetenekler + kurt formunda Vahşi Uyanış çarpanı)
        double ekstraHasar = 0.0;
        if (skills.contains("yirtici_icgudu"))  ekstraHasar += 1.5;
        if (skills.contains("keskin_penceler")) ekstraHasar += 3.0;
        if (skills.contains("alfa_kurdu"))      ekstraHasar += 2.5;

        AttributeInstance dmgAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmgAttr != null) {
            dmgAttr.removeModifier(YETENEK_HASAR_ID);
            dmgAttr.removeModifier(FORM_HASAR_ID);
            if (ekstraHasar > 0.0) {
                dmgAttr.addTransientModifier(new AttributeModifier(
                        YETENEK_HASAR_ID, "kurt_yetenek_hasar", ekstraHasar, AttributeModifier.Operation.ADDITION));
            }
            if (vahsiUyanisAcik && kurtFormunda) {
                dmgAttr.addTransientModifier(new AttributeModifier(
                        FORM_HASAR_ID, "kurt_form_hasar", VAHSI_UYANIS_FORM_HASAR, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }

        // 3. Hareket Hızı (kalıcı yetenekler + kurt formunda Vahşi Uyanış çarpanı)
        double ekstraHizOrani = 0.0;
        if (skills.contains("hayvani_ceviklik")) ekstraHizOrani += 0.10;
        if (skills.contains("ayin_hafifligi"))   ekstraHizOrani += 0.15;
        if (skills.contains("alfa_kurdu"))       ekstraHizOrani += 0.10;
        if (skills.contains("goksel_kurt"))      ekstraHizOrani += 0.15;

        AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(YETENEK_HIZ_ID);
            speedAttr.removeModifier(FORM_HIZ_ID);
            if (ekstraHizOrani > 0.0) {
                speedAttr.addTransientModifier(new AttributeModifier(
                        YETENEK_HIZ_ID, "kurt_yetenek_hiz", ekstraHizOrani, AttributeModifier.Operation.MULTIPLY_BASE));
            }
            if (vahsiUyanisAcik && kurtFormunda) {
                speedAttr.addTransientModifier(new AttributeModifier(
                        FORM_HIZ_ID, "kurt_form_hiz", VAHSI_UYANIS_FORM_HIZ, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
    }

    public static void kaldirBonuslar(ServerPlayer player) {
        UUID uuid = player.getUUID();
        GOLGE_SIYRILMA_BEKLEME.remove(uuid);
        GOLGE_SIYRILMA_DOKUNULMAZLIK.remove(uuid);
        KUDURUS_YIGINI.remove(uuid);
        KUDURUS_SON_VURUS.remove(uuid);

        AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) healthAttr.removeModifier(YETENEK_CAN_ID);

        AttributeInstance dmgAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmgAttr != null) {
            dmgAttr.removeModifier(YETENEK_HASAR_ID);
            dmgAttr.removeModifier(FORM_HASAR_ID);
        }

        AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(YETENEK_HIZ_ID);
            speedAttr.removeModifier(FORM_HIZ_ID);
        }

        uygulaSaldiriHiziYigini(player, 0);
    }

    private static void uygulaSaldiriHiziYigini(ServerPlayer player, int yigin) {
        AttributeInstance atkSpeedAttr = player.getAttribute(Attributes.ATTACK_SPEED);
        if (atkSpeedAttr == null) return;
        atkSpeedAttr.removeModifier(YETENEK_SALDIRI_HIZI_ID);
        if (yigin > 0) {
            atkSpeedAttr.addTransientModifier(new AttributeModifier(
                    YETENEK_SALDIRI_HIZI_ID,
                    "kurt_savas_kudurusu",
                    yigin * 0.12,
                    AttributeModifier.Operation.MULTIPLY_BASE
            ));
        }
    }
}
