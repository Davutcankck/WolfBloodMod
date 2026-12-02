package com.example.client;

import com.example.ExampleMod;
import com.example.InfectionData;
import com.example.WolfNetworking;
import com.example.WolfRutbe;
import com.example.WolfSkill;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.example.client.SkillTreeTheme.*;
import static com.example.client.SkillTreeFx.*;

/**
 * Yetenek ağacı ekranı (tam ekran, tek ağaç, yukarıdan aşağı).
 * Görsel sabitler {@link SkillTreeTheme}, efekt ve şekil çizimleri {@link SkillTreeFx} üzerinden yönetilir.
 */
public class WolfSkillScreen extends Screen {

    private enum Stil {
        ACIK, ACILABILIR, KILITLI
    }

    private final Screen ustEkran;

    // Ağacın kaydırma konumu (kanvas merkezine göre, piksel)
    private double offsetX = 0;
    private double offsetY = 0;

    private int kanvasX;
    private int kanvasY;
    private int kanvasGenislik;
    private int kanvasYukseklik;

    // Ağaç sınırları (ızgara birimi)
    private int minGx;
    private int maxGx;
    private int minGy;
    private int maxGy;

    // Fare basma/sürükleme takibi
    private boolean basildi = false;
    private boolean surukledi = false;
    private double basX;
    private double basY;

    // Sağ dikey kaydırma çubuğu (scrollbar) takibi
    private boolean scrollbarSurukleniyor = false;

    // Kapat butonu konumu ve hover durumu
    private int kapatX;
    private int kapatY;
    private boolean kapatHover = false;

    // Bu karede fare hangi düğümün üstünde (ipucu çizmek için)
    private WolfSkill ustundekiYetenek;
    private WolfSkill.Sonuc ustundekiSonuc;

    // Yetenek açılma animasyonu takibi
    private final Set<String> bilinenYetenekler = new HashSet<>();
    private WolfSkill animasyonYetenek = null;
    private long animasyonBaslangic = 0;

    // Hata geri bildirimi bildirimi (ekran altı)
    private String hataMesaji = null;
    private long hataBitisZamani = 0;

    public WolfSkillScreen(Screen ustEkran) {
        super(Component.literal("Yetenek Ağacı"));
        this.ustEkran = ustEkran;
    }

    @Override
    protected void init() {
        kanvasX = 0;
        kanvasY = UST_BILGI_YUKSEKLIK;
        kanvasGenislik = this.width;
        kanvasYukseklik = Math.max(40, this.height - UST_BILGI_YUKSEKLIK);
        SkillTreeFx.temizleOnbellek();

        minGx = Integer.MAX_VALUE;
        maxGx = Integer.MIN_VALUE;
        minGy = Integer.MAX_VALUE;
        maxGy = Integer.MIN_VALUE;
        for (WolfSkill yetenek : WolfSkill.values()) {
            minGx = Math.min(minGx, yetenek.getX());
            maxGx = Math.max(maxGx, yetenek.getX());
            minGy = Math.min(minGy, yetenek.getY());
            maxGy = Math.max(maxGy, yetenek.getY());
        }

        // Kapatma (X) butonu pozisyonu
        kapatX = this.width - 26;
        kapatY = 6;

        // Ekran açılışında otomatik olarak merkez Alfa Kurdu'na (y = 2) odaklan
        offsetX = 0;
        offsetY = - (WolfSkill.ALFA_KURDU.getY() * ARALIK_Y);
        offsetSinirla();

        // Başlangıçtaki açık yetenekleri kaydet (sonradan gelenler animasyon tetikler)
        bilinenYetenekler.clear();
        bilinenYetenekler.addAll(WolfLevelClientState.getYetenekler());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(ustEkran);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // =========================================================================
    // ÇİZİM DÖNGÜSÜ (RENDER)
    // =========================================================================

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        long zaman = System.currentTimeMillis();
        double puls = 0.5 + 0.5 * Math.sin(zaman / PULS_PERIYOT_MS);
        double gozPuls = 0.5 + 0.5 * Math.sin(zaman / GOZ_PULS_PERIYOT_MS);

        // Sunucudan yeni açılan yetenek gelip gelmediğini kontrol et
        yeniAcilanYetenekleriKontrolEt();

        // 1. Arka plan tuğla duvarı, vinyet, meşaleler ve yüzen atmosfer parçacıkları
        SkillTreeFx.zeminCiz(g, this.width, this.height, kanvasY, kanvasYukseklik, offsetY, zaman);

        ustundekiYetenek = null;
        ustundekiSonuc = null;

        if (!WolfLevelClientState.enfekteMi()) {
            g.drawCenteredString(this.font, "Damarlarında henüz kurt kanı yok.",
                    this.width / 2, this.height / 2, RENK_METIN_GRI);
            super.render(g, mouseX, mouseY, partialTick);
            return;
        }

        int xp = WolfLevelClientState.getXp();
        Set<String> acik = WolfLevelClientState.getYetenekler();
        boolean muhurVar = WolfLevelClientState.kaosKilidiAcikMi();
        int seviye = InfectionData.seviyeHesapla(xp);
        int puan = WolfSkill.kullanilabilirPuan(xp, acik);

        // 2. Alt rünik taş süsleme plakaları (odaklanan dala göre dinamik ad)
        altRunikBantlariCiz(g, puls);

        // 3. Kırpma alanı: ağaç ve hatlar sadece kanvas içinde çizilir
        g.enableScissor(kanvasX, kanvasY, kanvasX + kanvasGenislik, kanvasY + kanvasYukseklik);
        baglantilariCiz(g, acik, muhurVar, puls, zaman);
        dugumleriCiz(g, mouseX, mouseY, xp, acik, muhurVar, puls, gozPuls, zaman);
        g.disableScissor();

        // 4. Sağ kenardaki dikey kaydırma çubuğu
        scrollbarCiz(g);

        // 5. Sabit üst bilgi banner'ı (şeritli plaka, XP barı, nabız atan puan)
        ustBilgiCiz(g, xp, seviye, puan, puls);

        // 6. Özel kapatma (X) butonu
        kapatButonuCiz(g, mouseX, mouseY);

        // 7. Hata bildirim banner'ı (ekran altı)
        hataBildirimiCiz(g, zaman);

        super.render(g, mouseX, mouseY, partialTick);

        // 8. İpucu kutusu (en üst katman)
        if (ustundekiYetenek != null) {
            ipucuCiz(g, ustundekiYetenek, ustundekiSonuc, acik, muhurVar, seviye, puan, mouseX, mouseY);
        }
    }

    // =========================================================================
    // A2: BAĞLANTI ÇİZGİLERİ, ENERJİ AKIŞI, KAOS ZİNCİRİ & KAN DAMLASI ANİMASYONU
    // =========================================================================

    private void baglantilariCiz(GuiGraphics g, Set<String> acik, boolean muhurVar, double puls, long zaman) {
        for (int gecis = 0; gecis < 2; gecis++) {
            boolean aktifGecis = (gecis == 1);
            for (WolfSkill yetenek : WolfSkill.values()) {
                for (WolfSkill on : yetenek.getOnKosullar()) {
                    boolean aktif = dugumAcikMi(on, acik, muhurVar) && dugumAcikMi(yetenek, acik, muhurVar);
                    if (aktif != aktifGecis) continue;

                    int x1 = dugumMerkezX(on);
                    int y1 = dugumMerkezY(on);
                    int x2 = dugumMerkezX(yetenek);
                    int y2 = dugumMerkezY(yetenek);

                    SkillTreeFx.baglantiHattiCiz(g, x1, y1, x2, y2, yetenek.getDal(), aktif, puls, yetenek.hashCode(), zaman);

                    // A5: Yetenek açılma anı çizgi dolumu animasyonu
                    if (animasyonYetenek == yetenek && (zaman - animasyonBaslangic) < (ACILMA_ANIMASYON_SURE_MS / 2)) {
                        SkillTreeFx.cizgiDolmaAnimasyonuCiz(g, x1, y1, x2, y2, zaman - animasyonBaslangic);
                    }
                }
            }
        }
    }

    // =========================================================================
    // A1, A3, A5, A6: DÜĞÜM ÇİZİMİ, ÇERÇEVELER, PARLAMA, BASTIRMA VE FLAŞ
    // =========================================================================

    private void dugumleriCiz(GuiGraphics g, int mouseX, int mouseY, int xp, Set<String> acik,
                              boolean muhurVar, double puls, double gozPuls, long zaman) {
        boolean fareKanvasta = fareKanvastaMi(mouseX, mouseY);

        for (WolfSkill yetenek : WolfSkill.values()) {
            int cx = dugumMerkezX(yetenek);
            int cy = dugumMerkezY(yetenek);
            int boyut = dugumBoyutu(yetenek);

            // Ekran dışındaki düğümleri kırp
            if (cx + boyut < kanvasX || cx - boyut > kanvasX + kanvasGenislik
                    || cy + boyut < kanvasY || cy - boyut > kanvasY + kanvasYukseklik) {
                continue;
            }

            WolfSkill.Sonuc sonuc = WolfSkill.degerlendir(yetenek, xp, acik, muhurVar);
            Stil stil;
            if (yetenek.isMuhur()) {
                stil = muhurVar ? Stil.ACIK : Stil.KILITLI;
            } else if (sonuc == WolfSkill.Sonuc.ZATEN_ACIK) {
                stil = Stil.ACIK;
            } else if (sonuc == WolfSkill.Sonuc.ACILABILIR) {
                stil = Stil.ACILABILIR;
            } else {
                stil = Stil.KILITLI;
            }

            boolean hover = fareKanvasta && fareDugumde(yetenek, mouseX, mouseY);
            // A6: Tıklamada 1 piksel bastırma efekti
            int basmaOfset = (hover && basildi && !surukledi) ? 1 : 0;
            cx += basmaOfset;
            cy += basmaOfset;
            int x = cx - boyut / 2;
            int y = cy - boyut / 2;

            if (yetenek == WolfSkill.ALFA_KURDU) {
                // A1: Merkez Alfa Kurdu
                SkillTreeFx.merkezAlfaDugumuCiz(g, cx, cy, stil == Stil.ACIK, stil == Stil.ACILABILIR, gozPuls);
            } else if (yetenek == WolfSkill.VAHSI_UYANIS) {
                // Büyütülmüş kök düğüm
                SkillTreeFx.kokDugumCiz(g, cx, cy, stil == Stil.ACIK, stil == Stil.ACILABILIR, puls);
            } else if (isBaklava(yetenek)) {
                // A3: Elmas/Baklava düğüm kutusu (Bevel, iç gölge, perçinler)
                SkillTreeFx.elmasDugumKutusuCiz(g, yetenek, cx, cy, boyut / 2 + 2, stil == Stil.ACIK, stil == Stil.ACILABILIR, puls);
                ikonCiz(g, yetenek, cx, cy, stil, muhurVar, puls);
                if (stil == Stil.KILITLI) {
                    SkillTreeFx.kucukKilitCiz(g, cx + boyut / 2 - 4, cy + boyut / 2 - 5);
                }
            } else {
                // A3: Kare düğüm kutusu (Bevel, iç gölge, perçinler)
                SkillTreeFx.kareDugumKutusuCiz(g, yetenek, x, y, boyut, stil == Stil.ACIK, stil == Stil.ACILABILIR, puls);
                ikonCiz(g, yetenek, cx, cy, stil, muhurVar, puls);
                if (stil == Stil.KILITLI && !yetenek.isMuhur()) {
                    SkillTreeFx.kucukKilitCiz(g, x + boyut - 7, y + boyut - 8);
                }
            }

            // A6: Hover parlaması
            if (hover) {
                if (isBaklava(yetenek)) {
                    elmasCiz(g, cx, cy, boyut / 2 + 3, 0x30FFFFFF);
                    elmasCiz(g, cx, cy, boyut / 2 + 1, 0x1AFFFFFF);
                } else {
                    g.fill(x - 2, y - 2, x + boyut + 2, y + boyut + 2, 0x30FFFFFF);
                    g.fill(x - 1, y - 1, x + boyut + 1, y + boyut + 1, 0x1AFFFFFF);
                }
                ustundekiYetenek = yetenek;
                ustundekiSonuc = sonuc;
            }

            // A5: Yetenek açılma flaş patlaması ve kıvılcımları
            if (animasyonYetenek == yetenek) {
                SkillTreeFx.yetenekAcilmaFlasiCiz(g, cx, cy, boyut, zaman - animasyonBaslangic);
                if (zaman - animasyonBaslangic >= ACILMA_ANIMASYON_SURE_MS) {
                    animasyonYetenek = null;
                }
            }
        }
    }

    private void yeniAcilanYetenekleriKontrolEt() {
        Set<String> simdiki = WolfLevelClientState.getYetenekler();
        for (String id : simdiki) {
            if (!bilinenYetenekler.contains(id)) {
                bilinenYetenekler.add(id);
                WolfSkill acilan = WolfSkill.idIle(id);
                if (acilan != null) {
                    animasyonYetenek = acilan;
                    animasyonBaslangic = System.currentTimeMillis();
                    // Açılma ses efekti
                    if (this.minecraft != null && this.minecraft.player != null) {
                        this.minecraft.player.playSound(SoundEvents.PLAYER_LEVELUP, 0.7f, 1.3f);
                    }
                }
            }
        }
    }

    // =========================================================================
    // A3: İKON ÇİZİMİ (16x16 / 32x32 ÇÖZÜNÜRLÜK ESNEKLİĞİ)
    // =========================================================================

    private void ikonCiz(GuiGraphics g, WolfSkill yetenek, int cx, int cy, Stil stil, boolean muhurVar, double puls) {
        ResourceLocation doku = ikonDokusu(yetenek, muhurVar);

        if (dokuVarMi(doku)) {
            // 16x16 veya 32x32 doku boyutu esnekliği
            int[] d = dokuBoyutlariniAl(doku);
            int tw = d[0] > 0 ? d[0] : 16;
            int th = d[1] > 0 ? d[1] : 16;
            g.blit(doku, cx - IKON_BOYUT / 2, cy - IKON_BOYUT / 2, IKON_BOYUT, IKON_BOYUT, 0, 0, tw, th, tw, th);

            if (stil == Stil.KILITLI && !yetenek.isMuhur()) {
                g.fill(cx - IKON_BOYUT / 2, cy - IKON_BOYUT / 2, cx + IKON_BOYUT / 2, cy + IKON_BOYUT / 2, 0x90000000);
            }
            return;
        }

        int ikonRenk = (stil == Stil.KILITLI) ? 0xFF666675 : yetenek.getDal().getRenk();
        if (stil == Stil.ACILABILIR) {
            ikonRenk = renkKaristir(0xFF777788, yetenek.getDal().getRenk(), (float) puls);
        }

        if (yetenek.isMuhur()) {
            if (muhurVar) {
                muhurGeciciCiz(g, cx, cy, puls);
            } else {
                kilitCiz(g, cx, cy, ikonRenk);
            }
            return;
        }

        // Kodla çizilen tematik ikonlar
        switch (yetenek) {
            case VAHSI_UYANIS -> kurtKafaIkonuCiz(g, cx, cy, ikonRenk);
            case HAYVANI_CEVIKLIK -> kanatIkonuCiz(g, cx, cy, ikonRenk);
            case YIRTICI_ICGUDU -> penceIkonuCiz(g, cx, cy, ikonRenk);
            case GOLGE_ADIM -> kanatIkonuCiz(g, cx, cy, ikonRenk);
            case AVCININ_ZIYAFETI -> penceIkonuCiz(g, cx, cy, ikonRenk);
            case HICLIK_PENCESI -> penceIkonuCiz(g, cx, cy, ikonRenk);
            case KAOS_PATLAMASI -> zincirIkonuCiz(g, cx, cy, ikonRenk);
            case KAOSUN_ENKARNASYONU -> {
                zincirIkonuCiz(g, cx, cy, ikonRenk);
                elmasCiz(g, cx, cy, 3, renkKaristir(RENK_MOR_KAOS, 0xFFFFFFFF, (float) puls));
            }
            case AYIN_HAFIFLIGI -> kanatIkonuCiz(g, cx, cy, ikonRenk);
            case RUZGAR_ADIMI -> kanatIkonuCiz(g, cx, cy, ikonRenk);
            case HAYVANI_REFLEKS -> kanatIkonuCiz(g, cx, cy, ikonRenk);
            case TUY_DUSUSU -> kanatIkonuCiz(g, cx, cy, ikonRenk);
            case GOLGE_SIYRILMA -> kanatIkonuCiz(g, cx, cy, ikonRenk);
            case GOKSEL_KURT -> {
                kanatIkonuCiz(g, cx, cy, ikonRenk);
                elmasCiz(g, cx, cy, 3, renkKaristir(RENK_ALTIN, 0xFFFFFFFF, (float) puls));
            }
            case KESKIN_PENCELER -> penceIkonuCiz(g, cx, cy, ikonRenk);
            case DERIN_YIRTIK -> penceIkonuCiz(g, cx, cy, ikonRenk);
            case SAVAS_KUDURUSU -> penceIkonuCiz(g, cx, cy, ikonRenk);
            case AVCININ_SOLENI -> penceIkonuCiz(g, cx, cy, ikonRenk);
            case KAN_BANYOSU -> penceIkonuCiz(g, cx, cy, ikonRenk);
            case YIRTICI_DEHSET -> {
                penceIkonuCiz(g, cx, cy, ikonRenk);
                elmasCiz(g, cx, cy, 3, renkKaristir(0xFFB22222, 0xFFFFFFFF, (float) puls));
            }
            default -> kurtKafaIkonuCiz(g, cx, cy, ikonRenk);
        }
    }

    private ResourceLocation ikonDokusu(WolfSkill yetenek, boolean muhurVar) {
        String ad = yetenek.getId();
        if (yetenek.isMuhur()) {
            ad = muhurVar ? "kaos_muhru_acik" : "kaos_muhru_kilitli";
        }
        return new ResourceLocation(ExampleMod.MOD_ID, "textures/gui/skill/" + ad + ".png");
    }

    // =========================================================================
    // A8, A9: ÜST BİLGİ PLAKASI, XP BARI, ALT RÜNİK PLAKALAR & X BUTONU
    // =========================================================================

    private void ustBilgiCiz(GuiGraphics g, int xp, int seviye, int puan, double puls) {
        int bannerY = 4;
        int bannerGenislik = Math.min(320, this.width - 70);
        int bannerX = (this.width - bannerGenislik) / 2;

        SkillTreeFx.baslikSeritCiz(g, bannerX, bannerY, bannerGenislik, 28);

        // Başlık
        g.drawCenteredString(this.font, "◆ KURT ADAM YETENEK AĞACI ◆", this.width / 2, bannerY + 4, RENK_METIN_BEYAZ);

        // XP Barı ve Seviye
        int barGenislik = Math.min(180, bannerGenislik - 80);
        int barX = (this.width - barGenislik) / 2;
        int barY = bannerY + 16;
        int barYukseklik = 6;

        float oran;
        String xpMetni;
        if (seviye >= InfectionData.MAX_SEVIYE) {
            oran = 1f;
            xpMetni = "MAKSİMUM SEVİYE";
        } else {
            int alt = InfectionData.seviyeXpEsigi(seviye);
            int ust = InfectionData.seviyeXpEsigi(seviye + 1);
            oran = Math.max(0f, Math.min(1f, (xp - alt) / (float) (ust - alt)));
            xpMetni = xp + " / " + ust;
        }

        g.fill(barX, barY, barX + barGenislik, barY + barYukseklik, RENK_BAR_ARKA);
        g.fill(barX, barY, barX + (int) (barGenislik * oran), barY + barYukseklik, RENK_BAR_DOLGU);
        // XP Barı parlak üst şerit
        g.fill(barX, barY, barX + (int) (barGenislik * oran), barY + 1, 0x55FFFFFF);
        kutuCerceveCiz(g, barX, barY, barGenislik, barYukseklik, 0xFF3A3A46);

        // Sol: Rütbe & Seviye
        WolfRutbe rutbe = WolfRutbe.seviyeyeGore(seviye);
        String rMetin = rutbe.getAd() + " (Sv." + seviye + ")";
        g.drawString(this.font, rMetin, bannerX + 6, bannerY + 15, rutbe.getRenk(), false);

        // Sağ: Yetenek Puanı (Harcanabilir puan varsa nabız atar)
        String pMetin = (puan > 0 ? "✦ Puan: " : "Puan: ") + puan;
        int pW = this.font.width(pMetin);
        int pRenk = (puan > 0) ? renkKaristir(RENK_ALTIN, RENK_ALTIN_PARLAK, (float) puls) : RENK_METIN_GRI;
        if (puan > 0) {
            g.fill(bannerX + bannerGenislik - pW - 8, bannerY + 14, bannerX + bannerGenislik - 4, bannerY + 23, 0x22FFD700);
        }
        g.drawString(this.font, pMetin, bannerX + bannerGenislik - pW - 6, bannerY + 15, pRenk, false);
    }

    private void kapatButonuCiz(GuiGraphics g, int mouseX, int mouseY) {
        kapatHover = mouseX >= kapatX && mouseX < kapatX + KAPAT_BOYUT && mouseY >= kapatY && mouseY < kapatY + KAPAT_BOYUT;
        SkillTreeFx.kapatButonuCiz(g, kapatX, kapatY, KAPAT_BOYUT, kapatHover, this.font);
    }

    private void scrollbarCiz(GuiGraphics g) {
        int sbX = this.width - 12;
        int rayY = kanvasY + 8;
        int rayYukseklik = kanvasYukseklik - 16;
        if (rayYukseklik <= 20) return;

        SkillTreeFx.scrollbarRayCiz(g, sbX, rayY, 4, rayYukseklik);

        // Kaydırıcı gösterge (Thumb) - görünür alana oranlı
        double agacYukseklik = (maxGy - minGy) * ARALIK_Y + DUGUM_BOYUT_MERKEZ + GORUNUR_MARJ * 2.0;
        double oranGorunur = Math.min(1.0, kanvasYukseklik / agacYukseklik);
        int thumbBoyut = (int) Math.max(16, Math.min(rayYukseklik - 4, rayYukseklik * oranGorunur));

        double enAzY = GORUNUR_MARJ - kanvasYukseklik / 2.0 - maxGy * ARALIK_Y - DUGUM_BOYUT_MERKEZ / 2.0;
        double enCokY = kanvasYukseklik - GORUNUR_MARJ - kanvasYukseklik / 2.0 - minGy * ARALIK_Y + DUGUM_BOYUT_MERKEZ / 2.0;
        double oran = (enCokY - enAzY != 0) ? (offsetY - enCokY) / (enAzY - enCokY) : 0;
        oran = Math.max(0.0, Math.min(1.0, oran));

        int thumbY = rayY + (int) ((rayYukseklik - thumbBoyut) * oran);

        SkillTreeFx.scrollbarTutacCiz(g, sbX - 1, thumbY, 6, thumbBoyut, scrollbarSurukleniyor);
    }

    private void altRunikBantlariCiz(GuiGraphics g, double puls) {
        int y = this.height - 18;
        int genislik = Math.min(130, this.width / 4);
        if (genislik < 40) return;

        // Determine focused region based on offset
        String solMetin;
        String sagMetin;
        int metinRenk;

        if (offsetX < -30 && offsetY < -(WolfSkill.ALFA_KURDU.getY() * ARALIK_Y)) {
            // Çeviklik bölgesine odaklanıldı
            solMetin = "• Ç E V İ K L İ K •";
            sagMetin = "• D A L I •";
            metinRenk = renkKaristir(0xFFB8860B, RENK_ALTIN, (float) puls);
        } else if (offsetX > 30 && offsetY < -(WolfSkill.ALFA_KURDU.getY() * ARALIK_Y)) {
            // Yırtıcılık bölgesine odaklanıldı
            solMetin = "• Y I R T I C I L I K •";
            sagMetin = "• D A L I •";
            metinRenk = renkKaristir(0xFF8B0000, 0xFFB22222, (float) puls);
        } else if (offsetY < -(WolfSkill.ALFA_KURDU.getY() * ARALIK_Y + 30)) {
            // Kaos bölgesine odaklanıldı
            solMetin = "• K A O S •";
            sagMetin = "• M Ü H R Ü •";
            metinRenk = renkKaristir(0xFF7A3FC0, RENK_MOR_KAOS, (float) puls);
        } else {
            solMetin = "• T E M E L •";
            sagMetin = "• D A L I •";
            metinRenk = renkKaristir(0xFF888899, RENK_ALTIN, (float) puls);
        }

        int solX = 14;
        g.fill(solX, y, solX + genislik, y + 8, 0xC01A1A24);
        kutuCerceveCiz(g, solX, y, genislik, 8, 0xFF3A3A48);
        g.drawCenteredString(this.font, solMetin, solX + genislik / 2, y, metinRenk);

        int sagX = this.width - genislik - 14;
        g.fill(sagX, y, sagX + genislik, y + 8, 0xC01A1A24);
        kutuCerceveCiz(g, sagX, y, genislik, 8, 0xFF3A3A48);
        g.drawCenteredString(this.font, sagMetin, sagX + genislik / 2, y, metinRenk);
    }

    // =========================================================================
    // A6: HATA BİLDİRİM BANNER'I
    // =========================================================================

    private void hataBildirimiCiz(GuiGraphics g, long zaman) {
        if (hataMesaji == null || zaman >= hataBitisZamani) {
            hataMesaji = null;
            return;
        }

        long kalanMs = hataBitisZamani - zaman;
        float alfa = Math.min(1.0f, kalanMs / 400.0f);
        int arkaAlfa = (int) (alfa * 230);
        int kenarAlfa = (int) (alfa * 255);

        int metinW = this.font.width(hataMesaji) + 24;
        int bannerX = (this.width - metinW) / 2;
        int bannerY = this.height - 38;

        g.fill(bannerX, bannerY, bannerX + metinW, bannerY + 16, (arkaAlfa << 24) | 0x001A0606);
        kutuCerceveCiz(g, bannerX, bannerY, metinW, 16, (kenarAlfa << 24) | 0x00FF3333);
        g.drawCenteredString(this.font, "⚠ " + hataMesaji, this.width / 2, bannerY + 4, (kenarAlfa << 24) | 0x00FF8888);
    }

    private void hataBildir(String mesaj) {
        this.hataMesaji = mesaj;
        this.hataBitisZamani = System.currentTimeMillis() + HATA_MESAJI_SURE_MS;
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.VILLAGER_NO, 0.7f, 1.0f);
        }
    }

    // =========================================================================
    // A7: GELİŞMİŞ VE RENKLİ İPUCU KUTUSU (TOOLTIP)
    // =========================================================================

    private void ipucuCiz(GuiGraphics g, WolfSkill yetenek, WolfSkill.Sonuc sonuc,
                          Set<String> acik, boolean muhurVar, int seviye, int puan,
                          int mouseX, int mouseY) {
        List<Component> satirlar = new ArrayList<>();

        // 1. Yetenek Adı
        satirlar.add(Component.literal(yetenek.getAd()).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));

        // 2. Açıklama (satır sarma: maksimum 180 piksel genişlik)
        String aciklama = yetenek.getAciklama();
        if (this.font.width(aciklama) > 180) {
            StringBuilder sb = new StringBuilder();
            for (String kelime : aciklama.split(" ")) {
                if (this.font.width(sb.toString() + " " + kelime) > 180) {
                    satirlar.add(Component.literal(sb.toString()).withStyle(ChatFormatting.GRAY));
                    sb = new StringBuilder(kelime);
                } else {
                    if (sb.length() > 0) sb.append(" ");
                    sb.append(kelime);
                }
            }
            if (sb.length() > 0) {
                satirlar.add(Component.literal(sb.toString()).withStyle(ChatFormatting.GRAY));
            }
        } else {
            satirlar.add(Component.literal(aciklama).withStyle(ChatFormatting.GRAY));
        }

        // 3. Mühür düğümü özel açıklaması
        if (yetenek.isMuhur()) {
            if (muhurVar) {
                satirlar.add(Component.literal("✔ Kaos Mührü işlendi.").withStyle(ChatFormatting.LIGHT_PURPLE));
            } else {
                satirlar.add(Component.literal("✖ Mühür henüz işlenmedi.").withStyle(ChatFormatting.RED));
                satirlar.add(Component.literal(WolfSkill.ALFA_KURDU.acikMi(acik)
                                ? "Kaos Mührü eşyasını kullanarak formu uyandır."
                                : "Önce Alfa Kurdu'nu açmalısın.")
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
            int safeX = Math.max(8, Math.min(this.width - 8, mouseX));
            int safeY = Math.max(8, Math.min(this.height - 8, mouseY));
            g.renderComponentTooltip(this.font, satirlar, safeX, safeY);
            return;
        }

        // 4. Maliyet Satırı ("Maliyet: X puan" - yeşil/kırmızı)
        if (yetenek.getMaliyet() > 0) {
            boolean puanYeterli = puan >= yetenek.getMaliyet();
            String mMetin = "Maliyet: " + yetenek.getMaliyet() + " puan (senin puanın " + puan + ")";
            satirlar.add(Component.literal(mMetin)
                    .withStyle(puanYeterli ? ChatFormatting.GREEN : ChatFormatting.RED));
        }

        // 5. Seviye Gereksinimi ("Gereken seviye: X (senin seviyen Y)" - yeşil/kırmızı)
        if (yetenek.getMinSeviye() > 1) {
            boolean seviyeYeterli = seviye >= yetenek.getMinSeviye();
            String sMetin = "Gereken seviye: " + yetenek.getMinSeviye() + " (senin seviyen " + seviye + ")";
            satirlar.add(Component.literal(sMetin)
                    .withStyle(seviyeYeterli ? ChatFormatting.GREEN : ChatFormatting.RED));
        }

        // 6. Ön Koşullar
        for (WolfSkill on : yetenek.getOnKosullar()) {
            boolean onAcik = dugumAcikMi(on, acik, muhurVar);
            String isaret = onAcik ? "✔ " : "✖ ";
            satirlar.add(Component.literal(isaret + "Ön Koşul: " + on.getAd())
                    .withStyle(onAcik ? ChatFormatting.DARK_GREEN : ChatFormatting.DARK_RED));
        }

        // 7. Kaos Mührü Kilidi
        if (yetenek.getDal() == WolfSkill.Dal.KAOS) {
            satirlar.add(Component.literal(muhurVar ? "✔ Kaos Mührü Aktif" : "✖ Kaos Mührü Gerekli")
                    .withStyle(muhurVar ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.DARK_PURPLE));
        }

        // 8. Durum İpucu
        switch (sonuc) {
            case ZATEN_ACIK -> satirlar.add(Component.literal("● Açıldı").withStyle(ChatFormatting.GREEN));
            case ACILABILIR -> satirlar.add(Component.literal("● Tıkla: Yeteneği Öğren").withStyle(ChatFormatting.YELLOW));
            case SEVIYE_YETERSIZ -> satirlar.add(Component.literal("● Seviyen Yetersiz").withStyle(ChatFormatting.RED));
            case PUAN_YOK -> satirlar.add(Component.literal("● Yetenek Puanın Yok").withStyle(ChatFormatting.RED));
            case ON_KOSUL_EKSIK -> satirlar.add(Component.literal("● Ön Koşullar Eksik").withStyle(ChatFormatting.RED));
            case KATALIZOR_GEREKLI -> satirlar.add(Component.literal("● Kaos Mührü İşlenmeli").withStyle(ChatFormatting.DARK_PURPLE));
        }

        // Ekran kenarlarından taşmayı önleyen güvenli koordinatlar
        int safeX = Math.max(8, Math.min(this.width - 8, mouseX));
        int safeY = Math.max(8, Math.min(this.height - 8, mouseY));
        g.renderComponentTooltip(this.font, satirlar, safeX, safeY);
    }

    // =========================================================================
    // ETKİLEŞİM VE GİRDİ YÖNETİMİ
    // =========================================================================

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Davranış sözleşmesi kuralı 5: Önce super.mouseClicked gelir
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        if (button == 0) {
            // Kapat (X) butonu
            if (mouseX >= kapatX && mouseX <= kapatX + KAPAT_BOYUT && mouseY >= kapatY && mouseY <= kapatY + KAPAT_BOYUT) {
                this.onClose();
                return true;
            }

            if (WolfLevelClientState.enfekteMi()) {
                // Sağ scrollbar rayına tıklama
                int sbX = this.width - 12;
                int rayY = kanvasY + 8;
                int rayYukseklik = kanvasYukseklik - 16;
                if (mouseX >= sbX - 4 && mouseX <= sbX + 8 && mouseY >= rayY && mouseY <= rayY + rayYukseklik) {
                    scrollbarSurukleniyor = true;
                    kaydiriciOraniniAyarla(mouseY, rayY, rayYukseklik);
                    return true;
                }

                // Kanvas basma takibi
                if (fareKanvastaMi(mouseX, mouseY)) {
                    basildi = true;
                    surukledi = false;
                    basX = mouseX;
                    basY = mouseY;
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && scrollbarSurukleniyor) {
            int rayY = kanvasY + 8;
            int rayYukseklik = kanvasYukseklik - 16;
            kaydiriciOraniniAyarla(mouseY, rayY, rayYukseklik);
            return true;
        }

        if (button == 0 && basildi) {
            if (!surukledi && Math.hypot(mouseX - basX, mouseY - basY) > SURUKLEME_ESIGI) {
                surukledi = true;
            }
            if (surukledi) {
                offsetX += dragX;
                offsetY += dragY;
                offsetSinirla();
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && scrollbarSurukleniyor) {
            scrollbarSurukleniyor = false;
            return true;
        }

        if (button == 0 && basildi) {
            boolean tiklamaydi = !surukledi;
            basildi = false;
            surukledi = false;
            if (tiklamaydi) {
                dugumTikla(mouseX, mouseY);
            }
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (fareKanvastaMi(mouseX, mouseY)) {
            offsetY += delta * 24.0;
            offsetSinirla();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Home tuşu: görünümü merkeze (Alfa Kurdu) döndürür
        if (keyCode == GLFW.GLFW_KEY_HOME) {
            merkezeOdaklan();
            return true;
        }

        // Panel tuşu veya ESC kapatır
        if (ExampleModClient.panelTusuEslesirMi(keyCode, scanCode)) {
            this.minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void merkezeOdaklan() {
        offsetX = 0;
        offsetY = - (WolfSkill.ALFA_KURDU.getY() * ARALIK_Y);
        offsetSinirla();
    }

    private void dugumTikla(double mouseX, double mouseY) {
        int xp = WolfLevelClientState.getXp();
        Set<String> acik = WolfLevelClientState.getYetenekler();
        boolean muhurVar = WolfLevelClientState.kaosKilidiAcikMi();

        for (WolfSkill yetenek : WolfSkill.values()) {
            if (yetenek.isMuhur()) continue;

            if (fareDugumde(yetenek, mouseX, mouseY)) {
                WolfSkill.Sonuc sonuc = WolfSkill.degerlendir(yetenek, xp, acik, muhurVar);
                if (sonuc == WolfSkill.Sonuc.ACILABILIR) {
                    FriendlyByteBuf buf = PacketByteBufs.create();
                    buf.writeUtf(yetenek.getId(), 32);
                    ClientPlayNetworking.send(WolfNetworking.YETENEK_AC, buf);
                    return;
                } else if (sonuc == WolfSkill.Sonuc.PUAN_YOK) {
                    hataBildir("Yetenek puanın yetersiz!");
                } else if (sonuc == WolfSkill.Sonuc.SEVIYE_YETERSIZ) {
                    hataBildir("Seviyen yetersiz! (Gereken: Sv." + yetenek.getMinSeviye() + ")");
                } else if (sonuc == WolfSkill.Sonuc.ON_KOSUL_EKSIK) {
                    hataBildir("Önceki gereksinimleri açmalısın!");
                } else if (sonuc == WolfSkill.Sonuc.KATALIZOR_GEREKLI) {
                    hataBildir("Bu dal için Kaos Mührü işlenmelidir!");
                }
                return;
            }
        }
    }

    private void kaydiriciOraniniAyarla(double mouseY, int rayY, int rayYukseklik) {
        double agacYukseklik = (maxGy - minGy) * ARALIK_Y + DUGUM_BOYUT_MERKEZ + GORUNUR_MARJ * 2.0;
        double oranGorunur = Math.min(1.0, kanvasYukseklik / agacYukseklik);
        int thumbBoyut = (int) Math.max(16, Math.min(rayYukseklik - 4, rayYukseklik * oranGorunur));

        double enAzY = GORUNUR_MARJ - kanvasYukseklik / 2.0 - maxGy * ARALIK_Y - DUGUM_BOYUT_MERKEZ / 2.0;
        double enCokY = kanvasYukseklik - GORUNUR_MARJ - kanvasYukseklik / 2.0 - minGy * ARALIK_Y + DUGUM_BOYUT_MERKEZ / 2.0;
        double oran = (mouseY - rayY - thumbBoyut / 2.0) / (rayYukseklik - thumbBoyut);
        oran = Math.max(0.0, Math.min(1.0, oran));
        offsetY = enCokY + oran * (enAzY - enCokY);
        offsetSinirla();
    }

    // =========================================================================
    // KONUM VE YARDIMCI HESAPLAMALAR
    // =========================================================================

    public static int dugumBoyutu(WolfSkill yetenek) {
        if (yetenek == WolfSkill.ALFA_KURDU) return DUGUM_BOYUT_MERKEZ;
        if (yetenek == WolfSkill.VAHSI_UYANIS) return DUGUM_BOYUT_KOK;
        return DUGUM_BOYUT_NORMAL;
    }

    public static boolean isBaklava(WolfSkill yetenek) {
        return yetenek == WolfSkill.HAYVANI_CEVIKLIK
                || yetenek == WolfSkill.YIRTICI_ICGUDU
                || yetenek == WolfSkill.GOLGE_ADIM
                || yetenek == WolfSkill.HICLIK_PENCESI
                || yetenek == WolfSkill.AYIN_HAFIFLIGI
                || yetenek == WolfSkill.KESKIN_PENCELER;
    }

    private int dugumMerkezX(WolfSkill yetenek) {
        return (int) Math.round(kanvasX + kanvasGenislik / 2.0 + offsetX + yetenek.getX() * ARALIK_X);
    }

    private int dugumMerkezY(WolfSkill yetenek) {
        int ekY = (yetenek == WolfSkill.VAHSI_UYANIS) ? KOK_EK_Y : 0;
        return (int) Math.round(kanvasY + kanvasYukseklik / 2.0 + offsetY + yetenek.getY() * ARALIK_Y + ekY);
    }

    private boolean fareDugumde(WolfSkill yetenek, double mouseX, double mouseY) {
        int boyut = dugumBoyutu(yetenek);
        int cx = dugumMerkezX(yetenek);
        int cy = dugumMerkezY(yetenek);

        if (isBaklava(yetenek)) {
            int r = boyut / 2 + 3;
            return Math.abs(mouseX - cx) + Math.abs(mouseY - cy) <= r;
        }

        int x = cx - boyut / 2;
        int y = cy - boyut / 2;
        return mouseX >= x && mouseX < x + boyut && mouseY >= y && mouseY < y + boyut;
    }

    private boolean fareKanvastaMi(double mouseX, double mouseY) {
        return mouseX >= kanvasX && mouseX < kanvasX + kanvasGenislik - 14
                && mouseY >= kanvasY && mouseY < kanvasY + kanvasYukseklik;
    }

    private void offsetSinirla() {
        double enAzX = GORUNUR_MARJ - kanvasGenislik / 2.0 - maxGx * ARALIK_X - DUGUM_BOYUT_MERKEZ / 2.0;
        double enCokX = kanvasGenislik - GORUNUR_MARJ - kanvasGenislik / 2.0 - minGx * ARALIK_X + DUGUM_BOYUT_MERKEZ / 2.0;
        offsetX = Math.max(enAzX, Math.min(enCokX, offsetX));

        double enAzY = GORUNUR_MARJ - kanvasYukseklik / 2.0 - maxGy * ARALIK_Y - DUGUM_BOYUT_MERKEZ / 2.0;
        double enCokY = kanvasYukseklik - GORUNUR_MARJ - kanvasYukseklik / 2.0 - minGy * ARALIK_Y + DUGUM_BOYUT_MERKEZ / 2.0;
        offsetY = Math.max(enAzY, Math.min(enCokY, offsetY));
    }

    private static boolean dugumAcikMi(WolfSkill yetenek, Set<String> acik, boolean muhurVar) {
        return yetenek.isMuhur() ? muhurVar : yetenek.acikMi(acik);
    }
}