# WolfBloodMod — Detaylı Proje Dokümantasyonu ve Güncel Durum Raporu

**Son Güncelleme:** 6 Aralık 2026  
**Mod Adı:** Wolf Blood (`wolfblood`)  
**Sürüm:** `1.0.0` (Geliştirme / Alpha-Beta Aşaması)  
**Hedef Platform:** Minecraft `1.20.1` · Fabric Loader `>=0.19.3` · Fabric API `0.92.11+1.20.1` · Java `17+` · Official Mojang Mappings

---

## 1. Şu An Ne Seviyedeyiz? (Genel Olgunluk Özeti)

Modun **çekirdek mimarisi, dönüşüm sistemi, 22 yeteneklik 4 dallı yetenek ağacı, 1. ve 3. şahıs 3D görsel katmanları (göz, kulak, pençe, boy artışı), multiplayer senkronizasyonu ve `/wolfblood` test komutları tamamen çalışır ve hatasız derlenir durumdadır.**

Mod şu an **Faz 2 (Survival Elde Etme, Dünya Üretimi, Çift Config & Üretim Döngüsü) tamamlanmış, Faz 3 (Aktif Yetenekler & Denge) öncesinde** konumlanmaktadır.

| Alt Sistem | Durum | Seviye | Kısa Özet |
| :--- | :---: | :---: | :--- |
| **Enfeksiyon, Kuluçka & Dolunay Dönüşümü** | Çalışıyor | %95 | Kuluçka süresi, kontrol kaybı krizleri, dolunayda zorunlu dönüşüm, kalıcı kayıt (NBT) hazır. |
| **Seviye, Rütbe & 22 Yeteneklik Ağaç** | Çalışıyor | %95 | 4 dal, 22 yetenek, tek vuruş hasar Mixin'i, Lv 1–23 dengeli XP eğrisi ve 8 rütbe tamamen bağlı. |
| **Görsel Katmanlar (Göz, Kulak, Pençe, Boy)** | Çalışıyor | %90 | 3. şahıs + 1. şahıs ortak uzaylı pençe, Slim/Klasik kol uyumu, akıcı büyüme animasyonu hazır (pençe ince ayarı sonra geliştirilebilir). |
| **Arayüz (GUI) & Kriz HUD Efektleri** | Çalışıyor | %85 | Kurt Paneli (`P`), tam ekran kaydırılabilir Yetenek Ağacı ve config destekli nabızlı damar/vinyet kriz efekti hazır. |
| **Ağ (Networking) & Multiplayer Senkron** | Çalışıyor | %95 | Giriş, respawn, kuluçka bitişi, `PlayerLookup.tracking` ve `START_TRACKING` tam senkronize. |
| **Yönetici / Test Komutları (`/wolfblood`)** | Çalışıyor | %100 | `infect`, `cure`, `xp add`, `level set`, `skills reset`, `fullmoon`, `status` eksiksiz. |
| **Çift Config (`server` + `client` JSON)** | Çalışıyor | %100 | `config/wolfblood-server.json` ve `config/wolfblood-client.json` ayrı dosyalar halinde hazır. |
| **Eşyalar, Bloklar, Worldgen & Survival Döngüsü** | Çalışıyor | %95 | 12 eşya, 3 dünya bloğu (Gümüş Cevheri x2 + Kurt Otu Bitkisi), 12 tarif, Looting Kurt Dişi, dolunayda kurt formunda Ay Taşı (%1–%5) + sandıklar, Arınma İksiri (boş kova iadeli) hazır; Kaos Özü Enderman'dan kaldırıldı (yeni kaynak planlanıyor). |
| **Aktif Yetenekler & Kurt Adam Zayıflıkları** | Planlandı | %15 | Gümüş Hançer ek hasarı var; aktif tuş yetenekleri (Uluma/Atılım/Kaos Kükremesi), etçil diyet ve Gümüş Mixin taşıması Faz 3'te eklenecek. |
| **Başarımlar (Advancements) & Kalıcı HUD** | Planlandı | %0 | Ay fazı / cooldown HUD'ı ve başarım ağacı Faz 4'te eklenecek. |
| **Özel Moblar & Özel İksir Standı** | Planlandı | %0 | Vahşi Alfa Kurt (doğal ısırık enfeksiyonu dahil), Kurt Avcısı ve tüm mod iksirlerinin üretileceği **Özel WolfBlood İksir Standı** ileriki fazlarda eklenecek. |

---

## 2. Oynanış Sistemleri

### 2.1. Enfeksiyon, Kuluçka ve Kontrol Kaybı Krizleri
* **Başlangıç:** Oyuncu dolunay gecesi (`moonPhase == 0` ve `isNight()`) **Kurt Kanı İksiri** (`wolfblood:kurt_kani_iksiri`) kullandığında kuluçka başlar. Dolunay dışında içilemez.
* **Kuluçka Süreci (`24000 tick` ≈ 20 dakika / 1 Minecraft günü):**
  * Overworld `gameTime` üzerinden kalıcı takip edilir (sunucu yeniden başlasa bile sıfırlanmaz).
  * Oyuncuya özel `wolfblood:enfeksiyon` efekti, başta kısa süreli Bulantı ve Karanlık verilir.
  * Kuluçka bitmeden gerçek ölüm gerçekleşirse enfeksiyon iptal olur ve temizlenir.
  * **Kontrol Kaybı Krizleri:** Kuluçka sırasında rastgele aralıklarla (en az 60 sn ara) 10 saniyelik saldırganlık krizi (Güç I + Hız II + kurt hırlaması) tetiklenir; istemcide kalp atışı nabzıyla dalgalanan kırmızı vinyet ve damar ekran efekti (`WolfClientEffects`) oynatılır.
* **Enfeksiyon Tamamlanışı:** Süre dolunca oyuncu kalıcı olarak enfekte olur, kalıcı **+8 can (4 kalp)** ve kök yetenek bonuslarını alır, anında istemciye senkronize edilir ve uluma sesi çalar.

### 2.2. Kurt Adam Dönüşümü ve Boyut Ölçekleme
* **Manuel Dönüşüm:** `G` tuşu veya `/kurtadam` komutu ile insan ↔ kurt adam formu arasında geçiş yapılır.
* **Dolunay Kuralı:** Dolunay gecesi enfekte oyuncu otomatik olarak kurt adam formuna geçer ve sabah olana kadar insan formuna geri dönemez.
* **Form Bonusları (Sadece Kurt Adam Formundayken):**
  * `+%35` Hareket Hızı (`MULTIPLY_TOTAL`)
  * `+%40` Saldırı Hasarı (`MULTIPLY_TOTAL`)
  * `+%20` Kurt XP kazanım bonusu
* **Hitbox & Boyut Ölçekleme (`WerewolfScale` & `PlayerWerewolfSizeMixin`):**
  * Yalnızca yükseklik (`1.8` → `1.9` blok, ölçek ≈ `1.0556x`) büyütülür; oyuncu genişliği (`0.6` blok) korunur. Böylece 1 blokluk kapı ve dar aralıklarda takılma/titreme yaşanmaz.
  * Görsel ölçekleme, gözler, kulaklar ve pençeler `WolfClientState` üzerinden `0.0 → 1.0` arası yumuşak interpolasyonla (`~0.35 sn`) senkron büyür/küçülür.

### 2.3. Seviye, Rütbe ve XP Sistemi
* **Tavan Seviye:** `MAX_SEVIYE = 23` (Lv2'den itibaren her seviye `1` yetenek puanı verir → toplam `22` puan, yani ağaçtaki tüm ücretli yeteneklerin tam maliyeti; ölü seviye yoktur).
* **Dengeli Survival XP Eğrisi:**
  $$\text{Gereken Toplam XP}(L) = 80 \cdot (L - 1) + 15 \cdot (L - 1)^2$$
  * Lv 1: `0 XP` · Lv 2: `95 XP` · Lv 7 (Alfa Kurdu): `1.020 XP` · Lv 10 (Kaos Zirvesi): `1.935 XP` · Lv 23 (Maks): `9.020 XP`
* **XP Kaynakları (Öldürme Başına Taban):** Boss (Ender Dragon / Wither) `500`, Oyuncu `80`, Düşman Canavar `25`, Pasif Hayvan `6`. (Alfa Kurdu `+%25`, Kurt Adam Formu `+%20` çarpan ekler.)
* **8 Rütbe (`WolfRutbe`):**
  * `Sv. 1` **Yavru** · `Sv. 3` **Avcı** · `Sv. 6` **Akıncı** · `Sv. 9` **Gölge Avcısı** · `Sv. 12` **Alfa** · `Sv. 15` **Sürü Lideri** · `Sv. 19` **Kurt Efendisi** · `Sv. 23` **Kadim Kurt**

---

## 3. Yetenek Ağacı — 4 Ana Dal ve 22 Yeteneğin Tam Listesi

Tüm 22 yetenek `WolfSkill.java` ve `WolfSkillPassives.java` (+ `LivingEntityHurtMixin`) içinde açıklamalarıyla birebir eşleştirilmiştir.

```text
                  Vahşi Uyanış (Kök, 0p)
                  /                    \
         Hayvani Çeviklik (1p)    Yırtıcı İçgüdü (1p)
                  \                    /
                    Alfa Kurdu (1p, Sv.7)
            /                |                \
   [ÇEVİKLİK DALI]     Kaos Mührü (0p)     [YIRTICILIK DALI]
   (6 yetenek, 7p)      /          \        (6 yetenek, 7p)
                 [KAOS DALI - 5 yetenek, 5p]
```

### Temel Dal (Altın — 3 Puan)
| Yetenek | Maliyet | Min Sv. | Ön Koşul | Oyun İçi Gerçek Etki |
| :--- | :---: | :---: | :--- | :--- |
| **Vahşi Uyanış** | 0 (Kök) | 1 | — | Kalıcı `+4` can (2 kalp) + gece veya karanlıkta Gece Görüşü. |
| **Hayvani Çeviklik** | 1 | 2 | Vahşi Uyanış | Kalıcı `+%10` hareket hızı (`MOVEMENT_SPEED`). |
| **Yırtıcı İçgüdü** | 1 | 2 | Vahşi Uyanış | Kalıcı `+1.5` saldırı hasarı + yakındaki kurtlar oyuncuya saldırmaz. |
| **Alfa Kurdu** | 1 | 7 | Hayvani Çeviklik + Yırtıcı İçgüdü | `+6` can, `+2.5` hasar, `+%10` hız, `+%25` XP bonusu; **Kaos Mührü** kullanımına kapı açar. |
| **Kaos Mührü** | 0 (Mühür) | 1 | Alfa Kurdu | Satın alınmaz; **Kaos Mührü** eşyası işlendiğinde Kaos dalının kilidini açar. |

### Çeviklik Dalı (Altın — 7 Puan)
| Yetenek | Maliyet | Min Sv. | Ön Koşul | Oyun İçi Gerçek Etki |
| :--- | :---: | :---: | :--- | :--- |
| **Ayın Hafifliği** | 1 | 3 | Alfa Kurdu | Kalıcı `+%15` hareket hızı. |
| **Rüzgar Adımı** | 1 | 4 | Ayın Hafifliği | Koşarken (sprint) **Hız I** ve **Zıplama Desteği I**. |
| **Hayvani Refleks** | 1 | 5 | Rüzgar Adımı | Saldırılardan **`%15` ihtimalle** tamamen sıyrılma (dodge). |
| **Tüy Düşüşü** | 1 | 6 | Hayvani Refleks | `10` hasar altı düşüşlerde **0 hasar**; `10` üstü yüksek düşüşlerde **`%70` hasar azaltma**. |
| **Gölge Sıyrılması** | 1 | 7 | Hayvani Refleks | Hasar alınca (10 sn bekleme) **1.5 sn gerçek hasar dokunulmazlığı** + Hız III (3 sn) + Görünmezlik (2 sn). |
| **Göksel Kurt** | 2 | 8 | Gölge Sıyrılması + Tüy Düşüşü | Kalıcı `+%15` hareket hızı + sürekli Zıplama II + Yavaşlatma bağışıklığı. |

### Yırtıcılık Dalı (Kızıl — 7 Puan)
| Yetenek | Maliyet | Min Sv. | Ön Koşul | Oyun İçi Gerçek Etki |
| :--- | :---: | :---: | :--- | :--- |
| **Keskin Pençeler** | 1 | 3 | Alfa Kurdu | Kalıcı `+3.0` yakın dövüş saldırı hasarı. |
| **Derin Yırtık** | 1 | 4 | Keskin Pençeler | Saldırılar hedefe **4 saniyelik kanama** (Wither I) uygular. |
| **Savaş Kudurusu** | 1 | 5 | Derin Yırtık | Ardışık vuruşlarda (4 sn içinde en fazla 4 yığın) kademeli artan saldırı hızı (`+%12` → `+%48`) + artan Acele. |
| **Avcının Şöleni** | 1 | 6 | Savaş Kudurusu | Vurulan gerçek hasarın **`%15`'i can çalma** (Lifesteal). |
| **Kan Banyosu** | 1 | 7 | Savaş Kudurusu | Düşman öldürünce 5 sn **Yenilenme II** ve **Hız II**. |
| **Yırtıcı Dehşet** | 2 | 8 | Kan Banyosu + Avcının Şöleni | Canı `%25` ve altındaki hedeflere tek vuruşta **`+%50` infaz hasarı** (`LivingEntityHurtMixin`). |

### Kaos Dalı (Mor — 5 Puan, Kaos Mührü Gerekli)
| Yetenek | Maliyet | Min Sv. | Ön Koşul | Oyun İçi Gerçek Etki |
| :--- | :---: | :---: | :--- | :--- |
| **Gölge Adım** | 1 | 8 | Kaos Mührü | Saldırılardan **`%20` ihtimalle** gölge sıyrılması (`SQUID_INK` + ışınlanma sesi). |
| **Avcının Ziyafeti** | 1 | 9 | Gölge Adım | Düşman katledince anında can yenileme (düşman/oyuncu `+4`, boss `+8`, pasif `+2`). |
| **Hiçlik Pençesi** | 1 | 8 | Kaos Mührü | Hedefin zırhına göre ölçeklenen tek vuruş delici hasar bonusu (`+%15` ile `+%50` arası). |
| **Kaos Patlaması** | 1 | 9 | Hiçlik Pençesi | Vuruşlarda 3.5 blok çevredeki düşmanlara re-entrancy korumalı `3.5` büyü alan hasarı (AoE). |
| **Kaosun Enkarnasyonu** | 1 | 10 | Avcının Ziyafeti + Kaos Patlaması | Dönüşmüş formda **`+%25` yıkıcı saldırı hasarı**, hedefe Körlük + Zayıflık II ve oyuncuya Direnç I. |

---

## 4. Eşyalar, Efektler ve Tarifler

Creative menüsünde özel **`WolfBlood`** sekmesi altında 12 eşya ve 3 dünya bloğu kayıtlıdır (test artığı `probis` ve mükerrer `kaos_iksiri` kaldırılmıştır):

| Eşya ID (`wolfblood:...`) | Türkçe Adı | İşlev / Özellik | Survival Elde Etme Durumu |
| :--- | :--- | :--- | :--- |
| `kurt_disi` | Kurt Dişi | Üretim materyali | **Hazır:** Kurt öldürülünce `%25` + Looting seviyesi başı `+%10`. |
| `kurt_otu` | Kurt Otu | Yenebilir (15 sn Hız II) + simya materyali | **Hazır:** Tayga ve Orman biyomlarındaki `kurt_otu_bitkisi` bloğundan düşer. |
| `kurt_kani_sisesi` | Kurt Kanı Şişesi | İçilebilir savaş iksiri (15 sn Güç II + 20 sn Hız II, 60 sn bekleme) | **Tarif hazır:** `Kurt Otu + Kurt Dişi + Cam Şişe`. |
| `kurt_kani_iksiri` | Kurt Kanı İksiri | Dolunayda kullanılınca kurt adam kuluçkasını başlatır | **Tarif hazır:** `Kurt Kanı Şişesi + Kızıltaş + Fermente Örümcek Gözü`. |
| `arinma_iksiri` | Arınma İksiri | Enfeksiyonu, kuluçkayı, dönüşümü, XP/yetenekleri ve Kaos Mührünü tamamen temizler (enfekte değilse tüketilmez; uyarı/onay paneli şimdilik yok, ileride değiştirilecek) | **Tarif hazır:** `Gümüş Külçe + Altın Elma + Ay Taşı + Süt Kovası` (vanilla `milk_bucket` crafting remainder ile boş kova `Items.BUCKET` otomatik geri döner). |
| `gumus` | Ham Gümüş | Eritme materyali | **Hazır:** Taş & Deepslate Gümüş Cevheri bloklarından kazılır (Demir Kazma, Fortune/Silk Touch). |
| `gumus_kulce` | Gümüş Külçe | İşlenmiş gümüş külçesi (silah/ritüel materyali) | **Tarif hazır:** Ham Gümüş veya cevheri Fırın/Maden Fırınında eriterek. |
| `gumus_hancer` | Gümüş Hançer | 130 dayanıklılık, hızlı hançer; kurt adamlara `+4` (2 kalp) ek gümüş yakma hasarı | **Tarif hazır:** `2 Gümüş Külçe + 1 Çubuk`. |
| `ay_tasi` | Ay Taşı | Kadim kristal üretim materyali | **Hazır:** Dolunay gecesi **kurt adam formundaki** oyuncu düşman mob öldürdüğünde `%1–%5` (varsayılan `%3`, Looting yok) + Zindan, Maden, Harabe Portal, Tapınak sandıkları. *(İleride özel Ay Taşı biyomu eklenmesi düşünülüyor.)* |
| `kaos_ozu` | Kaos Özü | Parıltılı nadir hiçlik materyali | **Kısmi:** End Şehri hazine sandıkları. *(Enderman düşüşü kaldırıldı; yeni elde etme kaynağı planlanıyor.)* |
| `kaos_muhru` | Kaos Mührü | Tek resmi Kaos katalizörü; enfekte + **Alfa Kurdu** açıkken Kaos dalını uyandırır | **Tarif hazır:** `Kaos Özü + Ay Taşı + Elmas`. |
| `sifa_merhemi` | Şifa Merhemi | Hızlı tüketim, `+8` can (4 kalp) iyileştirir, kase iade eder (30 sn bekleme) | **Tarif hazır:** `Kurt Dişi + Ay Taşı + Kase`. |

* **Özel Mob Efekti:** `wolfblood:enfeksiyon` (`InfectionEffect`) — Kuluçka sırasında HUD'da özel ikonla görünür.

---

## 5. Görsel, Model, Arayüz ve Teknik Mimari

### 5.1. İstemci (Client) Görsel Katmanları ve Arayüz
* **Parlayan Kurt Gözleri (`WerewolfEyesLayer`):** `RenderType.eyes` ile karanlıkta parlayan emissive göz katmanı.
* **Kurt Kulakları (`LycanKulakModel` & `WerewolfEarsLayer`):** Oyuncu kafasının pivotuna bağlı, dönüşümle birlikte büyüyen 3D kulak modeli.
* **Kurt Pençeleri (`LycanPencelerModel`, `WerewolfClawsLayer`, `PlayerRendererWerewolfScaleMixin`):**
  * **Tek Koordinat Kaynağı (Arm Local Space):** Hem 3. şahıs (`RenderLayer`) hem 1. şahıs (`PlayerRenderer#renderHand` `@At("TAIL")` Mixin'i) kolun yerel uzayında (`arm.translateAndRotate`) aynı modeli çizer.
  * 3 parmak (içe kıvrımlı: boğum `-7°`, tırnak `-16°`) + 1 başparmak (kolun iç yan yüzeyinden çıkan, bacağa batmayan ters kavisli tırnak), Slim (3px) / Klasik (4px) dinamik X hizası ve sol kol tam simetrisi.
* **Tuş Atamaları & Ekranlar (`ExampleModClient`):**
  * `G` (`key.wolfblood.transform`): Kurt adam dönüşümü.
  * `P` (`key.wolfblood.panel`): Enfekte oyuncular için **Kurt Paneli** (`KurtPaneliScreen`: rütbe, seviye, XP barı, puan, Kaos durumu) ve buradan açılan kaydırılabilir tam ekran **Yetenek Ağacı** (`WolfSkillScreen`, `SkillTreeTheme`, `SkillTreeFx`).

### 5.2. Ağ Paketleri, Veri Kalıcılığı ve Mixin'ler
* **Ağ Kanalları (`WolfNetworking`):**
  * `wolfblood:kontrol_kaybi` (S→C): Kriz HUD efektini başlatır.
  * `wolfblood:form_senkron` (S→C): Oyuncunun dönüşüm durumunu kendisine, `PlayerLookup.tracking(player)` izleyicilerine ve `EntityTrackingEvents.START_TRACKING` ile yeni yaklaşanlara yayınlar.
  * `wolfblood:level_senkron` (S→C): Enfeksiyon, XP, Kaos Mührü ve açık yetenek listesini istemciye (`WolfLevelClientState`) aktarır.
  * `wolfblood:yetenek_ac` (C→S): Yetenek açma isteği (sunucu `WolfProgression` tarafında tam doğrulama yapılır).
* **Kalıcı Veri (`InfectionData`):** Overworld `SavedData` (`wolfblood_infection.dat`) üzerinde enfekte oyuncular, kuluçka bitiş zamanı, dönüşüm durumu, XP, açık yetenekler ve Kaos Mührü bilgisini saklar; eski kayıt formatından otomatik göç destekler.
* **Aktif Mixin'ler:**
  1. `PlayerWerewolfSizeMixin` (`wolfblood.mixins.json`) — Yalnızca yükseklik ölçekleyen hitbox/göz yüksekliği.
  2. `LivingEntityHurtMixin` (`wolfblood.mixins.json`) — `LivingEntity#hurt` HEAD (`@ModifyVariable`) ve RETURN (`@Inject`) kancaları ile tek vuruş hasar/düşme azaltma ve isabet sonrası etkiler.
  3. `PlayerRendererWerewolfScaleMixin` (`wolfblood.client.mixins.json`) — Karakter görsel ölçekleme, göz/kulak/pençe katmanı ekleme ve 1. şahıs `renderHand` pençe çizimi.

---

## 6. Komutlar

* **Oyuncu Komutu:**
  * `/kurtadam` — Enfekte oyuncuyu insan ↔ kurt adam arasında dönüştürür (dolunayda insan formuna dönüş kilitlidir).
* **Yönetici & Test Komutları (`WolfCommands` — OP Seviye 2 Gerekli):**
  * `/wolfblood infect [oyuncu]` — Anında enfekte eder ve senkronize eder.
  * `/wolfblood cure [oyuncu]` — Enfeksiyon, dönüşüm, kuluçka, XP, yetenek ve tüm bonusları sıfırlar.
  * `/wolfblood xp add <miktar> [oyuncu]` — Kurt XP'si ekler.
  * `/wolfblood level set <seviye> [oyuncu]` — Seviyeyi `1–23` arasında doğrudan ayarlar.
  * `/wolfblood skills reset [oyuncu]` — Açık yetenekleri sıfırlayıp puanları iade eder.
  * `/wolfblood fullmoon` — Gün sayacını geri almadan bir sonraki dolunay gecesine (`day % 8 == 0`, saat `13500`) ilerler.
  * `/wolfblood status [oyuncu]` — Ay fazı, enfeksiyon/form/Kaos durumu, kalan kuluçka, seviye, XP, puan ve açık yetenekleri raporlar.

---

## 7. Şimdiye Kadar Tamamlanan Başlıca İşler (Özet Geçmiş)

1. **Temel Kurt Adam Demo'su (`9101608`):** Enfeksiyon iksiri, kuluçka, kriz HUD efekti, dolunay dönüşümü, göz ve kulak katmanları.
2. **Yetenek Sistemi & Panel (`4856c5b` → `6c4ecd6`):** Kurt Paneli, tam ekran 4 dallı Yetenek Ağacı, tema/efekt sınıfları, eski kayıtlarda giriş senkronizasyonu ve dar alanlarda sıkışma/titreme sorununun çözülmesi.
3. **1. ve 3. Şahıs Pençe Sistemi (`756f495` → `79ab5c0`):** Ortak kol yerel uzayı (`Arm Local Space`), `renderHand` Mixin'i, Slim/Klasik simetri ve içe kıvrımlı parmak + iç yan başparmak hizalaması.
4. **Yeni Eşyalar ve Tarifler:** Kaos Mührü, Gümüş Hançer, Gümüş Külçe, Ay Taşı, Kaos Özü, Kurt Kanı Şişesi, Şifa Merhemi ve 3 çalışma masası tarifi.
5. **Faz 1 — Kritik Düzeltmeler & Temizlik (Çalışma Alanında, Commit Bekliyor):**
   * Mod kimliği `modid` → `wolfblood` temizliği, `ExampleMixin` / `probis` / `kaos_iksiri` kaldırılması.
   * Kuluçka bitişi anında senkronizasyonu ve `PlayerLookup.tracking` / `START_TRACKING` multiplayer görünürlüğü.
   * `ALLOW_DAMAGE` özyineleme hatasının giderilmesi ve `LivingEntityHurtMixin` tek vuruş hasar mimarisine geçiş.
   * **22 yeteneğin tamamının** açıklama ↔ kod tutarlılığının sağlanması (13 yetenekte gerçek mekanik düzeltmesi).
   * Kaos Mührüne `ALFA_KURDU` şartı eklenmesi, `MAX_SEVIYE = 23` + dengeli XP eğrisi + `WolfRutbe` eşik uyarlaması.
   * `/wolfblood` yönetici ve test komut ağacının eklenmesi.

---

## 8. Eksikler ve Sıradaki Fazlar (Yol Haritası)

* **Tamamlandı — Öncelik 0 & Faz 2 (`faz-2-survival` dalı):** Çift JSON config (`wolfblood-server.json` & `wolfblood-client.json`), Gümüş Cevheri (Taş + Deepslate) ve Kurt Otu Bitkisi blok/worldgen/loot table'ları, tüm Survival iksir ve eritme tarifleri, Arınma İksiri (boş kova iadesi doğrulandı; uyarı/onay ekranı ileride eklenecek), Looting destekli Kurt Dişi, dolunay gecesi kurt adam formunda düşman öldürünce Ay Taşı (`%1–%5`, Looting yok) + sandık ganimetleri eklendi. Kaos Özü Enderman'dan kaldırıldı (End Şehri sandıkları duruyor, yeni elde etme kaynağı planlanıyor).
* **Gelecek Tasarım Notları:**
  * **Özel WolfBlood İksir Standı:** Şu an çalışma masasında yapılan tüm mod iksirleri (`Kurt Kanı Şişesi`, `Kurt Kanı İksiri`, `Arınma İksiri`, `Şifa Merhemi` vb.) ileride moda eklenecek özel **WolfBlood İksir/Simya Standı** bloğu üzerinden üretilecek şekilde taşınacaktır.
  * **Olası Ay Taşı Biyomu:** İleride Ay Taşı ile bağlantılı özel bir biyom eklenmesi düşünülmektedir.
  * **Kaos Özü Yeni Kaynağı:** Enderman düşüşü kaldırıldığı için ileride yeni bir elde etme mekaniği belirlenecektir.
* **Faz 3 — Aktif Yetenekler & Denge:**
  * Gümüş Hançer ek hasarının `LivingEntityHurtMixin` içine taşınması, mevcut anahtar düğümlere bağlı aktif yetenekler (`Alfa Kurdu` → Uluma, `Göksel Kurt` → Vahşi Atılım, `Kaosun Enkarnasyonu` → Kaos Kükremesi), kurt adam zayıflıkları (gümüş, etçil diyet / açlık dengesi), dodge üst sınırı (`wolfblood-server.json`) ve yetenek sıfırlama eşyası.
* **Faz 4 — Başarımlar (Advancements) & Minimal HUD:**
  * Adım adım rehberlik eden `WolfBlood` başarım ağacı ve köşede ay fazı / bekleme süresi HUD göstergesi (`wolfblood-client.json` destekli).
* **Faz 5 — Dünya İçeriği & Atmosfer Cilası:**
  * Vahşi Alfa Kurt (dolunay mini-boss + `dogalEnfeksiyonAcik` ısırık enfeksiyonu) ve Gümüş Hançerli Kurt Avcısı mobları, Kaos Mührü açıldığında mor göz parlaklığı, pençe vuruş parçacık izi, pençe modeli ince ayarı ve **Özel WolfBlood İksir Standı**.
* **Faz 6 — Tam Çeviri & Sürüm Yayını:**
  * Java içindeki sabit Türkçe metinlerin `Component.translatable(...)` anahtarlarına taşınması (tam TR/EN destek) ve 2 istemcili sunucu testi sonrası final `.jar` derlemesi.

---

## 9. Kaynak Dosya Haritası

### Sunucu / Ortak (`src/main/java/com/example/`)
* `ExampleMod.java` — Ana mod giriş noktası; tüm kayıtları başlatır ve kurtlardan `%25` Kurt Dişi düşmesini yönetir.
* `InfectionData.java` — Kalıcı `SavedData`, seviye/XP eğrisi (`MAX_SEVIYE = 23`) ve oyuncu veri deposu.
* `WolfTransform.java` — Enfeksiyon, kuluçka, krizler, dolunay dönüşümü, `/kurtadam`, attribute bonusları ve multiplayer form yayını.
* `WolfSkill.java` — 4 dal ve 22 yeteneğin veri odaklı tanımı, koordinatları, puan ve kilit değerlendirmesi.
* `WolfSkillPassives.java` — 22 yeteneğin tamamının hasar, savunma, öldürme, tik ve attribute uygulaması.
* `WolfProgression.java` — Yetenek açma sunucu doğrulaması ve `LEVEL_SENKRON` paket gönderimi.
* `WolfRutbe.java` — Seviye 1–23 arası 8 rütbe tanımı.
* `WolfItem.java` & `item/*.java` — 11 eşya tanımı, özel eşya davranışları ve Creative sekmesi.
* `WolfEffects.java` & `InfectionEffect.java` — `wolfblood:enfeksiyon` durum efekti.
* `WolfNetworking.java` — 4 ağ kanalı kimliği.
* `WerewolfScale.java` — Boyut sabitleri ve istemci/sunucu form kontrolü.
* `WolfCommands.java` — OP seviye 2 `/wolfblood` komut ağacı.
* `mixin/PlayerWerewolfSizeMixin.java` — Yükseklik ölçekleyen hitbox/göz yüksekliği Mixin'i.
* `mixin/LivingEntityHurtMixin.java` — `LivingEntity#hurt` HEAD hasar çarpanı & RETURN isabet sonrası Mixin'i.

### İstemci (`src/client/java/com/example/client/`)
* `ExampleModClient.java` — `G` / `P` tuş atamaları, model katmanları ve istemci başlatıcısı.
* `WolfClientState.java` — Form senkron alıcısı ve `0..1` akıcı dönüşüm interpolasyonu.
* `WolfLevelClientState.java` — İstemci tarafı enfeksiyon, XP, Kaos ve açık yetenek önbelleği.
* `WolfClientEffects.java` — Kuluçka kontrol kaybı nabızlı vinyet + damar HUD efekti.
* `KurtPaneliScreen.java` — Ana istatistik ve rütbe paneli (`P`).
* `WolfSkillScreen.java`, `SkillTreeTheme.java`, `SkillTreeFx.java` — Tam ekran kaydırılabilir Yetenek Ağacı arayüzü, tema ve efekt çizimleri.
* `WolfModelLayers.java`, `WerewolfEyesLayer.java`, `WerewolfEarsLayer.java`, `LycanKulakModel.java` — Göz ve kulak görsel katmanları.
* `WerewolfClawsLayer.java`, `LycanPencelerModel.java` — Tek koordinat kaynaklı 1. & 3. şahıs pençe modeli ve katmanı.
* `mixin/PlayerRendererWerewolfScaleMixin.java` — Görsel boyut ölçekleme, katman ekleme ve 1. şahıs `renderHand` pençe çizimi.
