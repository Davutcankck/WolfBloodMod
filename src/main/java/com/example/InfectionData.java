package com.example;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class InfectionData extends SavedData {

    // Yetenek ağacındaki tüm ücretli yeteneklerin toplam maliyeti = 22 puan (3 Temel + 5 Kaos + 7 Çeviklik + 7 Yırtıcı).
    // Lv2'den itibaren her seviye 1 puan verdiği için ölü seviye kalmaması adına tavan Lv23'tür.
    public static final int MAX_SEVIYE = 23;

    // Enfekte oyuncuların listesi (kalıcı - damarında kurt kanı olan herkes, dönüşmüş olsun olmasın)
    private final Set<UUID> infectedPlayers = new HashSet<>();

    // Kuluçka süresi overworld gameTime ile ölçülür (sunucu tick sayacı restart'ta sıfırlanır).
    public static final long INCUBATION_DURATION_TICKS = 24000;

    // Kuluçkadaki oyuncular: UUID -> tamamlanacağı overworld gameTime (kalıcı)
    private final Map<UUID, Long> incubatingPlayers = new HashMap<>();

    // Eski kayıtlardaki start_tick (sunucu tick sayacı). İlk get() sırasında gameTime'a çevrilir.
    private final Map<UUID, Long> legacyIncubationStartTicks = new HashMap<>();

    // Şu an kurt adam formunda olan oyuncular (kalıcı)
    private final Set<UUID> transformedPlayers = new HashSet<>();

    // Kurt adam tecrübesi (kalıcı). Seviye buradan türetilir, ayrıca saklanmaz.
    private final Map<UUID, Integer> xpMap = new HashMap<>();

    // Açılmış yetenekler: UUID -> yetenek id'leri (kalıcı). Harcanmamış puan türetilir, saklanmaz.
    private final Map<UUID, Set<String>> unlockedSkills = new HashMap<>();

    // Kaos dalının kilidini açmış oyuncular (Kaos Mührü kullanılınca eklenir, kalıcı).
    private final Set<UUID> chaosUnlockedPlayers = new HashSet<>();

    // ================= ENFEKTE OYUNCULAR (damarında kurt kanı var) =================

    public boolean isInfected(UUID uuid) {
        return infectedPlayers.contains(uuid);
    }

    public void addInfected(UUID uuid) {
        boolean changed = infectedPlayers.add(uuid);
        changed |= unlockedSkills.computeIfAbsent(uuid, k -> new HashSet<>()).add(WolfSkill.VAHSI_UYANIS.getId());
        if (changed) {
            setDirty();
        }
    }

    public void removeInfected(UUID uuid) {
        if (infectedPlayers.remove(uuid)) {
            setDirty();
        }
    }

    // ================= KULUÇKADAKİ OYUNCULAR (enfeksiyon süreci devam ediyor) =================

    public boolean isIncubating(UUID uuid) {
        return incubatingPlayers.containsKey(uuid) || legacyIncubationStartTicks.containsKey(uuid);
    }

    public void startIncubation(UUID uuid, long completeAtGameTime) {
        incubatingPlayers.put(uuid, completeAtGameTime);
        legacyIncubationStartTicks.remove(uuid);
        setDirty();
    }

    public Long getIncubationCompleteAt(UUID uuid) {
        return incubatingPlayers.get(uuid);
    }

    public void removeIncubation(UUID uuid) {
        boolean changed = (incubatingPlayers.remove(uuid) != null);
        changed |= (legacyIncubationStartTicks.remove(uuid) != null);
        if (changed) {
            setDirty();
        }
    }

    public Map<UUID, Long> getIncubatingPlayersSnapshot() {
        return new HashMap<>(incubatingPlayers);
    }

    // ================= DÖNÜŞÜM DURUMU (kurt adam formu) =================

    public boolean isTransformed(UUID uuid) {
        return transformedPlayers.contains(uuid);
    }

    public void setTransformed(UUID uuid, boolean transformed) {
        boolean changed = transformed ? transformedPlayers.add(uuid) : transformedPlayers.remove(uuid);
        if (changed) {
            setDirty();
        }
    }

    public Set<UUID> getTransformedPlayersSnapshot() {
        return new HashSet<>(transformedPlayers);
    }

    // ================= TECRÜBE / SEVİYE =================

    public int getXp(UUID uuid) {
        return xpMap.getOrDefault(uuid, 0);
    }

    public void xpEkle(UUID uuid, int miktar) {
        if (miktar == 0) return;
        int yeni = Math.max(0, getXp(uuid) + miktar);
        xpMap.put(uuid, yeni);
        setDirty();
    }

    public void setXp(UUID uuid, int xp) {
        xpMap.put(uuid, Math.max(0, xp));
        setDirty();
    }

    /**
     * Dengeli Survival XP eğrisi: 80 * (lvl - 1) + 15 * (lvl - 1)^2
     * Lv1: 0, Lv2: 95, Lv7 (Alfa): 1.020, Lv10 (Kaos): 1.935, Lv23 (Maks): 9.020 XP.
     */
    public static int seviyeXpEsigi(int seviye) {
        int n = Math.max(0, seviye - 1);
        return 80 * n + 15 * n * n;
    }

    public static int seviyeHesapla(int toplamXp) {
        if (toplamXp <= 0) {
            return 1;
        }
        int n = (int) ((-80.0 + Math.sqrt(6400.0 + 60.0 * toplamXp)) / 30.0);
        int seviye = Math.min(MAX_SEVIYE, Math.max(1, n + 1));
        while (seviye < MAX_SEVIYE && toplamXp >= seviyeXpEsigi(seviye + 1)) {
            seviye++;
        }
        while (seviye > 1 && toplamXp < seviyeXpEsigi(seviye)) {
            seviye--;
        }
        return seviye;
    }

    public int getSeviye(UUID uuid) {
        return seviyeHesapla(getXp(uuid));
    }

    // ================= YETENEKLER =================

    /** Açılmış yetenek id'lerinin kopyası (kök gibi otomatik açık düğümler burada yoktur). */
    public Set<String> getSkillIds(UUID uuid) {
        Set<String> set = unlockedSkills.get(uuid);
        return set == null ? Set.of() : new HashSet<>(set);
    }

    public boolean unlockSkill(UUID uuid, String id) {
        boolean eklendi = unlockedSkills.computeIfAbsent(uuid, k -> new HashSet<>()).add(id);
        if (eklendi) {
            setDirty();
        }
        return eklendi;
    }

    public void resetSkills(UUID uuid) {
        Set<String> removed = unlockedSkills.remove(uuid);
        boolean changed = (removed != null);
        if (isInfected(uuid)) {
            Set<String> kokSet = new HashSet<>();
            kokSet.add(WolfSkill.VAHSI_UYANIS.getId());
            unlockedSkills.put(uuid, kokSet);
            changed = true;
        }
        if (changed) {
            setDirty();
        }
    }

    // ================= KAOS DALI KİLİDİ =================

    public boolean isChaosUnlocked(UUID uuid) {
        return chaosUnlockedPlayers.contains(uuid);
    }

    public void setChaosUnlocked(UUID uuid, boolean unlocked) {
        boolean changed = unlocked ? chaosUnlockedPlayers.add(uuid) : chaosUnlockedPlayers.remove(uuid);
        if (changed) {
            setDirty();
        }
    }

    public boolean hasChaosSeal(UUID uuid) {
        return isChaosUnlocked(uuid);
    }

    public void setChaosSeal(UUID uuid, boolean val) {
        setChaosUnlocked(uuid, val);
    }

    /** Oyuncunun tüm kurt adam verilerini (enfeksiyon, kuluçka, dönüşüm, XP, yetenekler, Kaos Mührü) temizler. */
    public void clearAllPlayerData(UUID uuid) {
        boolean changed = infectedPlayers.remove(uuid);
        changed |= (incubatingPlayers.remove(uuid) != null);
        changed |= (legacyIncubationStartTicks.remove(uuid) != null);
        changed |= transformedPlayers.remove(uuid);
        changed |= (xpMap.remove(uuid) != null);
        changed |= (unlockedSkills.remove(uuid) != null);
        changed |= chaosUnlockedPlayers.remove(uuid);
        if (changed) {
            setDirty();
        }
    }

    // ================= KAYDETME / YÜKLEME =================

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag infectedList = new ListTag();
        for (UUID uuid : infectedPlayers) {
            infectedList.add(StringTag.valueOf(uuid.toString()));
        }
        tag.put("infected_players", infectedList);

        ListTag incubatingList = new ListTag();
        for (Map.Entry<UUID, Long> entry : incubatingPlayers.entrySet()) {
            CompoundTag entryTag = new CompoundTag();
            entryTag.putString("uuid", entry.getKey().toString());
            entryTag.putLong("complete_at_game_time", entry.getValue());
            incubatingList.add(entryTag);
        }
        for (Map.Entry<UUID, Long> entry : legacyIncubationStartTicks.entrySet()) {
            CompoundTag entryTag = new CompoundTag();
            entryTag.putString("uuid", entry.getKey().toString());
            entryTag.putLong("start_tick", entry.getValue());
            incubatingList.add(entryTag);
        }
        tag.put("incubating_players", incubatingList);

        ListTag transformedList = new ListTag();
        for (UUID uuid : transformedPlayers) {
            transformedList.add(StringTag.valueOf(uuid.toString()));
        }
        tag.put("transformed_players", transformedList);

        ListTag xpList = new ListTag();
        for (Map.Entry<UUID, Integer> entry : xpMap.entrySet()) {
            CompoundTag entryTag = new CompoundTag();
            entryTag.putString("uuid", entry.getKey().toString());
            entryTag.putInt("xp", entry.getValue());
            xpList.add(entryTag);
        }
        tag.put("xp_players", xpList);

        ListTag skillList = new ListTag();
        for (Map.Entry<UUID, Set<String>> entry : unlockedSkills.entrySet()) {
            CompoundTag entryTag = new CompoundTag();
            entryTag.putString("uuid", entry.getKey().toString());
            ListTag ids = new ListTag();
            for (String id : entry.getValue()) {
                ids.add(StringTag.valueOf(id));
            }
            entryTag.put("skills", ids);
            skillList.add(entryTag);
        }
        tag.put("skill_players", skillList);

        ListTag chaosList = new ListTag();
        for (UUID uuid : chaosUnlockedPlayers) {
            chaosList.add(StringTag.valueOf(uuid.toString()));
        }
        tag.put("chaos_unlocked_players", chaosList);

        return tag;
    }

    public static InfectionData load(CompoundTag tag) {
        InfectionData data = new InfectionData();

        ListTag infectedList = tag.getList("infected_players", 8);
        for (int i = 0; i < infectedList.size(); i++) {
            data.infectedPlayers.add(UUID.fromString(infectedList.getString(i)));
        }

        ListTag incubatingList = tag.getList("incubating_players", 10);
        for (int i = 0; i < incubatingList.size(); i++) {
            CompoundTag entryTag = incubatingList.getCompound(i);
            UUID uuid = UUID.fromString(entryTag.getString("uuid"));
            if (entryTag.contains("complete_at_game_time")) {
                data.incubatingPlayers.put(uuid, entryTag.getLong("complete_at_game_time"));
            } else {
                data.legacyIncubationStartTicks.put(uuid, entryTag.getLong("start_tick"));
            }
        }

        ListTag transformedList = tag.getList("transformed_players", 8);
        for (int i = 0; i < transformedList.size(); i++) {
            data.transformedPlayers.add(UUID.fromString(transformedList.getString(i)));
        }

        ListTag xpList = tag.getList("xp_players", 10);
        for (int i = 0; i < xpList.size(); i++) {
            CompoundTag entryTag = xpList.getCompound(i);
            data.xpMap.put(UUID.fromString(entryTag.getString("uuid")), entryTag.getInt("xp"));
        }

        ListTag skillList = tag.getList("skill_players", 10);
        for (int i = 0; i < skillList.size(); i++) {
            CompoundTag entryTag = skillList.getCompound(i);
            Set<String> set = new HashSet<>();
            ListTag ids = entryTag.getList("skills", 8);
            for (int j = 0; j < ids.size(); j++) {
                set.add(ids.getString(j));
            }
            data.unlockedSkills.put(UUID.fromString(entryTag.getString("uuid")), set);
        }

        ListTag chaosList = tag.getList("chaos_unlocked_players", 8);
        for (int i = 0; i < chaosList.size(); i++) {
            data.chaosUnlockedPlayers.add(UUID.fromString(chaosList.getString(i)));
        }

        // Eski kayıtlarda enfekte olan oyuncuların Vahşi Uyanış kök düğümünü otomatik açık tut
        for (UUID uuid : data.infectedPlayers) {
            data.unlockedSkills.computeIfAbsent(uuid, k -> new HashSet<>()).add(WolfSkill.VAHSI_UYANIS.getId());
        }

        return data;
    }

    public static InfectionData get(MinecraftServer server) {
        InfectionData data = server.overworld().getDataStorage().computeIfAbsent(
                InfectionData::load,
                InfectionData::new,
                "wolfblood_infection"
        );
        data.migrateLegacyIncubationIfNeeded(server);
        return data;
    }

    private void migrateLegacyIncubationIfNeeded(MinecraftServer server) {
        if (legacyIncubationStartTicks.isEmpty()) {
            return;
        }

        long gameTime = server.overworld().getGameTime();
        int tickCount = server.getTickCount();

        for (Map.Entry<UUID, Long> entry : legacyIncubationStartTicks.entrySet()) {
            long remaining;
            if (tickCount >= entry.getValue()) {
                remaining = Math.max(0L, INCUBATION_DURATION_TICKS - (tickCount - entry.getValue()));
            } else {
                remaining = 0L;
            }
            incubatingPlayers.put(entry.getKey(), gameTime + remaining);
        }
        legacyIncubationStartTicks.clear();
        setDirty();
    }
}
