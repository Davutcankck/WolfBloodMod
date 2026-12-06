package com.example;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * OP (permission level 2) yetkili /wolfblood yönetici ve test komut ağacı:
 *  - /wolfblood infect [oyuncu]
 *  - /wolfblood cure [oyuncu]
 *  - /wolfblood xp add <miktar> [oyuncu]
 *  - /wolfblood level set <seviye> [oyuncu]
 *  - /wolfblood skills reset [oyuncu]
 *  - /wolfblood fullmoon
 *  - /wolfblood status [oyuncu]
 */
public class WolfCommands {

    private static final String[] AY_FAZI_ADLARI = {
            "Dolunay", "Azalan Şişkin Ay", "Son Dördün", "Azalan Hilal",
            "Yeni Ay", "Büyüyen Hilal", "İlk Dördün", "Büyüyen Şişkin Ay"
    };

    private WolfCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("wolfblood")
                    .requires(source -> source.hasPermission(2))

                    // /wolfblood infect [oyuncu]
                    .then(Commands.literal("infect")
                            .executes(ctx -> infect(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                            .then(Commands.argument("oyuncu", EntityArgument.player())
                                    .executes(ctx -> infect(ctx.getSource(), EntityArgument.getPlayer(ctx, "oyuncu")))))

                    // /wolfblood cure [oyuncu]
                    .then(Commands.literal("cure")
                            .executes(ctx -> cure(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                            .then(Commands.argument("oyuncu", EntityArgument.player())
                                    .executes(ctx -> cure(ctx.getSource(), EntityArgument.getPlayer(ctx, "oyuncu")))))

                    // /wolfblood xp add <miktar> [oyuncu]
                    .then(Commands.literal("xp")
                            .then(Commands.literal("add")
                                    .then(Commands.argument("miktar", IntegerArgumentType.integer(1))
                                            .executes(ctx -> xpAdd(ctx.getSource(),
                                                    IntegerArgumentType.getInteger(ctx, "miktar"),
                                                    ctx.getSource().getPlayerOrException()))
                                            .then(Commands.argument("oyuncu", EntityArgument.player())
                                                    .executes(ctx -> xpAdd(ctx.getSource(),
                                                            IntegerArgumentType.getInteger(ctx, "miktar"),
                                                            EntityArgument.getPlayer(ctx, "oyuncu")))))))

                    // /wolfblood level set <seviye> [oyuncu]
                    .then(Commands.literal("level")
                            .then(Commands.literal("set")
                                    .then(Commands.argument("seviye", IntegerArgumentType.integer(1, InfectionData.MAX_SEVIYE))
                                            .executes(ctx -> levelSet(ctx.getSource(),
                                                    IntegerArgumentType.getInteger(ctx, "seviye"),
                                                    ctx.getSource().getPlayerOrException()))
                                            .then(Commands.argument("oyuncu", EntityArgument.player())
                                                    .executes(ctx -> levelSet(ctx.getSource(),
                                                            IntegerArgumentType.getInteger(ctx, "seviye"),
                                                            EntityArgument.getPlayer(ctx, "oyuncu")))))))

                    // /wolfblood skills reset [oyuncu]
                    .then(Commands.literal("skills")
                            .then(Commands.literal("reset")
                                    .executes(ctx -> skillsReset(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                                    .then(Commands.argument("oyuncu", EntityArgument.player())
                                            .executes(ctx -> skillsReset(ctx.getSource(), EntityArgument.getPlayer(ctx, "oyuncu"))))))

                    // /wolfblood fullmoon
                    .then(Commands.literal("fullmoon")
                            .executes(ctx -> fullMoon(ctx.getSource())))

                    // /wolfblood status [oyuncu]
                    .then(Commands.literal("status")
                            .executes(ctx -> status(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                            .then(Commands.argument("oyuncu", EntityArgument.player())
                                    .executes(ctx -> status(ctx.getSource(), EntityArgument.getPlayer(ctx, "oyuncu")))))
            );
        });
    }

    private static int infect(CommandSourceStack source, ServerPlayer target) {
        InfectionData data = InfectionData.get(source.getServer());
        WolfTransform.enfekteEt(target, data);
        source.sendSuccess(() -> Component.literal("§a[WolfBlood] §f" + target.getName().getString()
                + " enfekte edildi ve senkronize edildi."), true);
        return 1;
    }

    private static int cure(CommandSourceStack source, ServerPlayer target) {
        InfectionData data = InfectionData.get(source.getServer());
        WolfTransform.arindir(target, data);
        source.sendSuccess(() -> Component.literal("§a[WolfBlood] §f" + target.getName().getString()
                + " tamamen arındırıldı (enfeksiyon, dönüşüm, XP ve yetenekler sıfırlandı)."), true);
        return 1;
    }

    private static int xpAdd(CommandSourceStack source, int miktar, ServerPlayer target) {
        InfectionData data = InfectionData.get(source.getServer());
        UUID uuid = target.getUUID();
        data.xpEkle(uuid, miktar);
        if (data.isInfected(uuid)) {
            WolfSkillPassives.uygulaBonuslar(target, data);
        }
        WolfProgression.senkronla(target, data);

        int seviye = data.getSeviye(uuid);
        int toplamXp = data.getXp(uuid);
        source.sendSuccess(() -> Component.literal("§a[WolfBlood] §f" + target.getName().getString()
                + " oyuncusuna §e+" + miktar + " XP §feklendi (Toplam: " + toplamXp + " XP, Sv." + seviye + ")."), true);
        return 1;
    }

    private static int levelSet(CommandSourceStack source, int seviye, ServerPlayer target) {
        InfectionData data = InfectionData.get(source.getServer());
        UUID uuid = target.getUUID();
        int hedefXp = InfectionData.seviyeXpEsigi(seviye);
        data.setXp(uuid, hedefXp);
        if (data.isInfected(uuid)) {
            WolfSkillPassives.uygulaBonuslar(target, data);
        }
        WolfProgression.senkronla(target, data);

        source.sendSuccess(() -> Component.literal("§a[WolfBlood] §f" + target.getName().getString()
                + " seviyesi §eSv." + seviye + " §f(" + hedefXp + " XP) olarak ayarlandı."), true);
        return 1;
    }

    private static int skillsReset(CommandSourceStack source, ServerPlayer target) {
        InfectionData data = InfectionData.get(source.getServer());
        UUID uuid = target.getUUID();
        data.resetSkills(uuid);
        if (data.isInfected(uuid)) {
            WolfSkillPassives.uygulaBonuslar(target, data);
        } else {
            WolfSkillPassives.kaldirBonuslar(target);
        }
        if (target.getHealth() > target.getMaxHealth()) {
            target.setHealth(target.getMaxHealth());
        }
        WolfProgression.senkronla(target, data);

        int puan = WolfSkill.kullanilabilirPuan(data.getXp(uuid), data.getSkillIds(uuid));
        source.sendSuccess(() -> Component.literal("§a[WolfBlood] §f" + target.getName().getString()
                + " yetenekleri sıfırlandı. Kullanılabilir puan: §e" + puan), true);
        return 1;
    }

    private static int fullMoon(CommandSourceStack source) {
        ServerLevel overworld = source.getServer().overworld();
        long currentDayTime = overworld.getDayTime();
        long currentDay = currentDayTime / 24000L;
        long currentTimeOfDay = currentDayTime % 24000L;

        // Gün sayacını geri almadan bir sonraki dolunay gecesine (day % 8 == 0, saat 13500) ilerle
        long targetDay;
        if (currentDay % 8L == 0L && currentTimeOfDay < 13500L) {
            targetDay = currentDay;
        } else {
            long mod = Math.floorMod(currentDay, 8L);
            long daysUntilNext = (mod == 0L) ? 8L : (8L - mod);
            targetDay = currentDay + daysUntilNext;
        }

        long newDayTime = targetDay * 24000L + 13500L;
        overworld.setDayTime(newDayTime);

        final long finalDay = targetDay;
        source.sendSuccess(() -> Component.literal("§a[WolfBlood] §fZaman bir sonraki dolunay gecesine ayarlandı (Gün "
                + finalDay + ", Saat 13500, Ay Fazı: Dolunay)."), true);
        return 1;
    }

    private static int status(CommandSourceStack source, ServerPlayer target) {
        InfectionData data = InfectionData.get(source.getServer());
        ServerLevel level = target.serverLevel();
        UUID uuid = target.getUUID();

        int ayFazi = level.getMoonPhase();
        String ayAdi = (ayFazi >= 0 && ayFazi < AY_FAZI_ADLARI.length) ? AY_FAZI_ADLARI[ayFazi] : String.valueOf(ayFazi);
        String vakit = level.isNight() ? "Gece" : "Gündüz";

        boolean enfekte = data.isInfected(uuid);
        boolean donusmus = data.isTransformed(uuid);
        boolean kaosAcik = data.hasChaosSeal(uuid);

        Long kuluckaBitis = data.getIncubationCompleteAt(uuid);
        String kuluckaMetni;
        if (kuluckaBitis != null) {
            long kalanTick = Math.max(0L, kuluckaBitis - level.getGameTime());
            long kalanSaniye = kalanTick / 20L;
            kuluckaMetni = kalanSaniye + " sn (" + kalanTick + " tick)";
        } else {
            kuluckaMetni = "Yok";
        }

        int xp = data.getXp(uuid);
        int seviye = data.getSeviye(uuid);
        WolfRutbe rutbe = WolfRutbe.seviyeyeGore(seviye);
        Set<String> acikIdler = data.getSkillIds(uuid);
        int kullanilabilirPuan = WolfSkill.kullanilabilirPuan(xp, acikIdler);

        String xpMetni = (seviye >= InfectionData.MAX_SEVIYE)
                ? xp + " XP (MAKS)"
                : xp + " / " + InfectionData.seviyeXpEsigi(seviye + 1) + " XP";

        String yetenekListesi = acikIdler.isEmpty()
                ? "Yok"
                : acikIdler.stream()
                        .map(id -> {
                            WolfSkill s = WolfSkill.idIle(id);
                            return s != null ? s.getAd() : id;
                        })
                        .sorted()
                        .collect(Collectors.joining(", "));

        source.sendSuccess(() -> Component.literal(
                "§6§l=== WolfBlood Durumu (" + target.getName().getString() + ") ===\n"
                        + "§7Ay Fazı: §f" + ayAdi + " (" + ayFazi + "/7) - " + vakit + "\n"
                        + "§7Enfekte: " + (enfekte ? "§aEvet" : "§cHayır")
                        + " §8| §7Form: " + (donusmus ? "§cKurt Adam" : "§fİnsan")
                        + " §8| §7Kaos Mührü: " + (kaosAcik ? "§5Açık" : "§7Kilitli") + "\n"
                        + "§7Kalan Kuluçka: §f" + kuluckaMetni + "\n"
                        + "§7Seviye: §eSv." + seviye + " / " + InfectionData.MAX_SEVIYE + " §7(" + rutbe.getAd() + ")"
                        + " §8| §7XP: §f" + xpMetni + "\n"
                        + "§7Kullanılabilir Puan: §e" + kullanilabilirPuan + "\n"
                        + "§7Açık Yetenekler (" + acikIdler.size() + "): §f" + yetenekListesi
        ), false);
        return 1;
    }
}
