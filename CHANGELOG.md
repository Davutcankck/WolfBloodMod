# Changelog — WolfBloodMod

Bu dosya projedeki tüm önemli değişiklikleri sürümlere göre takip eder.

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
