# Changelog — WolfBloodMod

Bu dosya projedeki tüm önemli değişiklikleri sürümlere göre takip eder.

## [1.0.0-alpha.3] - 2026-12-06 (Faz 2 — Ganimet & Denge İnce Ayarı)

### Değiştirilenler
- **Ay Taşı Düşüş Kuralı:** Artık yalnızca dolunay gecesinde, **kurt adam formundaki** bir oyuncu düşman mob öldürdüğünde düşer (`WolfServerConfig.ayTasiDolunayDusmeSansi`, varsayılan `%3`, `0.01–0.05` aralığına sıkıştırılır; Looting bonusu kaldırıldı). Zindan/maden/harabe portal/tapınak sandık ganimetleri korundu.
- **Arınma İksiri Kova İadesi:** `arinma_iksiri.json` tarifindeki vanilla `minecraft:milk_bucket` bileşeninin `craftRemainder(Items.BUCKET)` ile boş kovayı geri verdiği doğrulandı.
- **Tooltip & Dokümantasyon:** Ay Taşı ve Kaos Özü TR/EN tooltip metinleri ile `PROJE_DURUMU.md` güncellendi.

### Kaldırılanlar
- **Kaos Özü Enderman Düşüşü:** `WolfLoot` ve `WolfServerConfig` içindeki Enderman'dan Kaos Özü düşme mekaniği kaldırıldı (End Şehri hazine sandıkları korundu; yeni kaynak için `TODO` bırakıldı).

## [1.0.0-alpha.2] - 2026-12-06 (Faz 2 — Survival Döngüsü)

### Eklenenler
- **Çift JSON Config Altyapısı:** Dedicated sunucu uyumlu `config/wolfblood-server.json` (`WolfServerConfig`) ve istemciye özel `config/wolfblood-client.json` (`WolfClientConfig`, kriz efekt şiddeti aktif bağlı).
- **Yeni Dünya Blokları & Worldgen (`WolfBlocks`, `WolfWorldgen`):**
  - **Gümüş Cevheri** (`gumus_cevheri`) ve **Kayrak Taşı Gümüş Cevheri** (`deepslate_gumus_cevheri`): Overworld mağaraları (-32..56) ve dağ katmanları (32..128), Demir Kazma gereksinimi, Silk Touch ve Fortune destekli `wolfblood:gumus` düşüşü.
  - **Kurt Otu Bitkisi** (`kurt_otu_bitkisi`): Tayga ve Orman biyomlarında doğal yetişen bitki bloğu, kırılınca `wolfblood:kurt_otu` düşürür (cutout render, Fortune & Silk Touch destekli).
- **Arınma İksiri (`arinma_iksiri`):** `/wolfblood cure` komutunun Survival karşılığı; `Gümüş Külçe + Altın Elma + Ay Taşı + Süt Kovası` ile üretilir, enfeksiyonu/dönüşümü/yetenekleri temizler.
- **Survival Üretim & Eritme Tarifleri:**
  - `Kurt Kanı Şişesi` (`Kurt Otu + Kurt Dişi + Cam Şişe`)
  - `Kurt Kanı İksiri` (`Kurt Kanı Şişesi + Kızıltaş + Fermente Örümcek Gözü`)
  - `Arınma İksiri` (`Gümüş Külçe + Altın Elma + Ay Taşı + Süt Kovası`)
  - Ham Gümüş ve Gümüş Cevherleri için Fırın (Smelting) ve Maden Fırını (Blasting) → `Gümüş Külçe` tarifleri.
- **Ganimet Tabloları & Mob Düşüşleri (`WolfLoot`):**
  - Kurt Dişi düşüşüne **Looting** büyüsü ölçeklemesi (`%25` + seviye başı `+%10`).
  - **Ay Taşı:** Dolunay gecesi düşman mob öldürülünce `%12` (+ Looting) düşme şansı + Zindan, Maden, Harabe Portal ve Tapınak sandıkları.
  - **Kaos Özü:** Enderman'dan `%8` (+ Looting) düşme şansı + End Şehri hazine sandıkları.
- **Dokular & Çeviriler:** Yeni 16x16 pixel-art dokular (`gumus_cevheri`, `deepslate_gumus_cevheri`, `kurt_otu_bitkisi`, `arinma_iksiri`) ve tüm eşya/bloklar için TR/EN isim + tooltip metinleri.

## [1.0.0-alpha.1] - 2026-12-06 (Faz 1 Tamamlandı)

### Eklenenler
- **Yeni Eşyalar & Tarifler:** Kaos Mührü (`kaos_muhru`), Gümüş Hançer (`gumus_hancer`), Gümüş Külçe (`gumus_kulce`), Ay Taşı (`ay_tasi`), Kaos Özü (`kaos_ozu`), Kurt Kanı Şişesi (`kurt_kani_sisesi`), Şifa Merhemi (`sifa_merhemi`) ve 3 çalışma masası tarifi (`gumus_hancer`, `kaos_muhru`, `sifa_merhemi`).
- **Tek Vuruş Hasar Mixin'i:** `LivingEntityHurtMixin` (`@ModifyVariable` HEAD & `@Inject` RETURN) ile çift hasar sesi, `invulnerableTime` çakışması ve özyineleme olmadan hasar çarpanları ve düşme hasarı azaltması.
- **Yönetici & Test Komutları (`/wolfblood`):** OP seviye 2 yetkili `infect`, `cure`, `xp add`, `level set`, `skills reset`, `fullmoon` ve `status` komut ağacı (`WolfCommands`).
- **Multiplayer Görünürlüğü:** `PlayerLookup.tracking` ve `EntityTrackingEvents.START_TRACKING` ile dönüşüm/göz/kulak/pençe durumunun etraftaki ve yeni yaklaşan oyunculara senkronizasyonu.
- **Modüler Yetenek Ağacı Arayüzü:** `SkillTreeTheme` ve `SkillTreeFx` görsel yardımcı modülleri.
- **Dokümantasyon:** `PROJE_DURUMU.md` ve `CHANGELOG.md`.

### Değiştirilenler & Düzeltilenler
- **Mod Kimliği Temizliği:** `fabric.mod.json` ve `build.gradle` içinde mod ID `"modid"` → `"wolfblood"` olarak güncellendi; `wolfblood.mixins.json` / `wolfblood.client.mixins.json` isimlendirmesine geçildi.
- **22 Yetenek Denetimi:** Tüm 22 yeteneğin açıklaması ve gerçek oyun içi etkisi birebir eşleştirildi (Hayvani Çeviklik hız bonusu, Yırtıcı İçgüdü saldırı hasarı, Gölge Adım %20 dodge, Avcının Ziyafeti öldürmede can yenileme, Tüy Düşüşü 10 üstü hasarda %70 azaltma, Gölge Sıyrılması 1.5 sn dokunulmazlık, Rüzgar Adımı Hız+Zıplama, Göksel Kurt hız+yavaşlık bağışıklığı, Savaş Kudurusu kademeli saldırı hızı, Kaosun Enkarnasyonu +%25 dönüşmüş hasar, Hiçlik Pençesi & Yırtıcı Dehşet tek vuruş çarpanları).
- **Kuluçka Senkronizasyonu:** Kuluçka tamamlandığında anında `WolfSkillPassives.uygulaBonuslar` ve `WolfProgression.senkronla` çağrılması sağlandı.
- **Kaos Mührü Tekilleştirmesi:** Kaos dalını açan tek resmi eşya olarak Kaos Mührü belirlendi ve `ALFA_KURDU` ön koşulu eklendi.
- **Seviye & XP Dengesi:** `MAX_SEVIYE = 23` (22 puanlık ağaçla birebir hizalı), dengeli Survival XP eğrisi `80*(L-1) + 15*(L-1)^2` ve Lv 1–23 arası uyarlanmış `WolfRutbe` eşikleri.

### Kaldırılanlar
- Kullanılmayan şablon mixin dosyaları (`ExampleMixin.java`, `ExampleClientMixin.java`, `modid*.mixins.json`).
- Eksik modelli `probis` test eşyası ve mükerrer `kaos_iksiri` eşyası/varlıkları.
