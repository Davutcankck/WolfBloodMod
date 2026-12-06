package com.example.client;

import com.example.ExampleMod;
import com.example.WolfSkill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

import static com.example.client.SkillTreeTheme.*;

/**
 * Yetenek ağacı ekranı için çizim ve görsel efekt (FX) yardımcı sınıfı.
 * Doku kontrolü, parçacıklar, meşaleler, zincir hatları ve şekil çizimlerini barındırır.
 */
public final class SkillTreeFx {

    private SkillTreeFx() {}

    // Doku varlık ve boyut önbelleği
    private static final Map<String, Boolean> DOKU_VAR_MI = new HashMap<>();
    private static final Map<String, int[]> DOKU_BOYUTLARI = new HashMap<>();

    public static void temizleOnbellek() {
        DOKU_VAR_MI.clear();
        DOKU_BOYUTLARI.clear();
    }

    public static boolean dokuVarMi(ResourceLocation doku) {
        return DOKU_VAR_MI.computeIfAbsent(doku.toString(), anahtar ->
                Minecraft.getInstance().getResourceManager().getResource(doku).isPresent());
    }

    public static int[] dokuBoyutlariniAl(ResourceLocation doku) {
        return DOKU_BOYUTLARI.computeIfAbsent(doku.toString(), k -> {
            try {
                var res = Minecraft.getInstance().getResourceManager().getResource(doku);
                if (res.isPresent()) {
                    try (var is = res.get().open()) {
                        BufferedImage img = ImageIO.read(is);
                        if (img != null) {
                            return new int[]{img.getWidth(), img.getHeight()};
                        }
                    }
                }
            } catch (Exception ignored) {}
            return new int[]{16, 16};
        });
    }

    // =========================================================================
    // TEMEL ŞEKİLLER VE ÇERÇEVELER
    // =========================================================================

    public static void kutuCerceveCiz(GuiGraphics g, int x, int y, int genislik, int yukseklik, int renk) {
        g.fill(x, y, x + genislik, y + 1, renk);
        g.fill(x, y + yukseklik - 1, x + genislik, y + yukseklik, renk);
        g.fill(x, y, x + 1, y + yukseklik, renk);
        g.fill(x + genislik - 1, y, x + genislik, y + yukseklik, renk);
    }

    public static void kosePerçinleriCiz(GuiGraphics g, int x, int y, int w, int h, int cerceveRenk) {
        int percin = renkKaristir(cerceveRenk, 0xFFFFFFFF, 0.4f);
        g.fill(x + 1, y + 1, x + 2, y + 2, percin);
        g.fill(x + w - 2, y + 1, x + w - 1, y + 2, percin);
        g.fill(x + 1, y + h - 2, x + 2, y + h - 1, percin);
        g.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, percin);
    }

    public static void elmasCiz(GuiGraphics g, int cx, int cy, int yaricap, int renk) {
        for (int dy = -yaricap; dy <= yaricap; dy++) {
            int w = yaricap - Math.abs(dy);
            g.fill(cx - w, cy + dy, cx + w + 1, cy + dy + 1, renk);
        }
    }

    public static void elmasCerceveCiz(GuiGraphics g, int cx, int cy, int yaricap, int renk) {
        for (int dy = -yaricap; dy <= yaricap; dy++) {
            int w = yaricap - Math.abs(dy);
            g.fill(cx - w, cy + dy, cx - w + 1, cy + dy + 1, renk);
            g.fill(cx + w, cy + dy, cx + w + 1, cy + dy + 1, renk);
        }
    }

    public static void cizgiCiz(GuiGraphics g, int x1, int y1, int x2, int y2, int kalinlik, int renk) {
        int yari = kalinlik / 2;
        if (x1 == x2 || y1 == y2) {
            g.fill(Math.min(x1, x2) - yari, Math.min(y1, y2) - yari,
                    Math.max(x1, x2) - yari + kalinlik, Math.max(y1, y2) - yari + kalinlik, renk);
            return;
        }
        int adim = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        for (int i = 0; i <= adim; i++) {
            int x = x1 + Math.round((float) (x2 - x1) * i / adim);
            int y = y1 + Math.round((float) (y2 - y1) * i / adim);
            g.fill(x - yari, y - yari, x - yari + kalinlik, y - yari + kalinlik, renk);
        }
    }

    public static void kucukKilitCiz(GuiGraphics g, int x, int y) {
        g.fill(x + 1, y, x + 4, y + 2, 0xFFB0B0B8);
        g.fill(x, y + 2, x + 5, y + 6, 0xFFE0B040);
        g.fill(x + 2, y + 3, x + 3, y + 5, 0xFF000000);
    }

    public static void kilitCiz(GuiGraphics g, int cx, int cy, int renk) {
        g.fill(cx - 3, cy - 6, cx + 3, cy - 5, renk);
        g.fill(cx - 3, cy - 5, cx - 2, cy - 1, renk);
        g.fill(cx + 2, cy - 5, cx + 3, cy - 1, renk);
        g.fill(cx - 5, cy - 1, cx + 5, cy + 7, renk);
        g.fill(cx - 1, cy + 1, cx + 1, cy + 4, 0xFF000000);
    }

    public static void muhurGeciciCiz(GuiGraphics g, int cx, int cy, double puls) {
        elmasCiz(g, cx, cy, 7, renkKaristir(0xFF3A1F5A, 0xFF6A35A0, (float) puls));
        elmasCiz(g, cx, cy, 5, renkKaristir(0xFF7A3FC0, RENK_MOR_KAOS, (float) puls));
        elmasCiz(g, cx, cy, 2, 0xFFFFFFFF);
    }

    // =========================================================================
    // ATMOSFERİK EFEKTLER (ZEMİN, VİNYET, MEŞALE, TOZ)
    // =========================================================================

    public static void zeminCiz(GuiGraphics g, int width, int height, int kanvasY, int kanvasYukseklik, double offsetY, long zaman) {
        g.fill(0, 0, width, height, RENK_ZEMIN);

        if (dokuVarMi(DOKU_TUGLA)) {
            int[] d = dokuBoyutlariniAl(DOKU_TUGLA);
            int tw = d[0] > 0 ? d[0] : 32;
            int th = d[1] > 0 ? d[1] : 32;
            for (int x = 0; x < width; x += tw) {
                for (int y = 0; y < height; y += th) {
                    g.blit(DOKU_TUGLA, x, y, Math.min(tw, width - x), Math.min(th, height - y),
                            0, 0, Math.min(tw, width - x), Math.min(th, height - y), tw, th);
                }
            }
        } else {
            // Deterministik 6 tonlu zindan taş tuğlaları
            int tuglaBoy = 14;
            int tuglaEn = 28;
            for (int y = 0; y < height; y += tuglaBoy) {
                int satir = y / tuglaBoy;
                int kayma = (satir % 2 == 0) ? 0 : (tuglaEn / 2);
                for (int x = -kayma; x < width; x += tuglaEn) {
                    int h = ((x * 374761393 + y * 668265263) ^ 0x5bf03635) & 0x7FFFFFFF;
                    int varyasyon = h % 6;
                    int renkTugla = switch (varyasyon) {
                        case 0 -> 0xFF15151E;
                        case 1 -> 0xFF191923;
                        case 2 -> 0xFF13131B;
                        case 3 -> 0xFF1D1D27;
                        case 4 -> 0xFF181822;
                        default -> 0xFF1A1A24;
                    };

                    // Tuğla gövdesi
                    g.fill(x + 1, y + 1, x + tuglaEn, y + tuglaBoy, renkTugla);

                    // Üst taş eğimi (kabartma ışık çizgisi)
                    g.fill(x + 1, y + 1, x + tuglaEn, y + 2, 0x14FFFFFF);
                    // Alt taş gölgesi
                    g.fill(x + 1, y + tuglaBoy - 1, x + tuglaEn, y + tuglaBoy, 0x1C000000);

                    // Dikey derz çizgisi (sol kenar)
                    g.fill(x, y, x + 1, y + tuglaBoy, RENK_TUGLA_DERZI);

                    // Taş üzerindeki minik çatlak / pürüz detayı (deterministik, 5 tuğlada 1)
                    if (h % 5 == 0) {
                        int cx = x + 4 + (h % 16);
                        int cy = y + 4 + ((h >> 4) % 6);
                        g.fill(cx, cy, cx + 2, cy + 1, 0x18000000);
                        g.fill(cx + 1, cy + 1, cx + 3, cy + 2, 0x10FFFFFF);
                    }
                }
                // Yatay harç derz çizgisi
                g.fill(0, y, width, y + 1, RENK_TUGLA_DERZI);
            }
        }

        // Meşaleler (sol ve sağ duvarda hafif paralaks ile)
        int mesaleYParalaks = (int) (offsetY * 0.12);
        mesaleCiz(g, 18, kanvasY + kanvasYukseklik / 2 + mesaleYParalaks, zaman, true);
        mesaleCiz(g, width - 24, kanvasY + kanvasYukseklik / 2 + mesaleYParalaks, zaman, false);

        // Doğal vinyet karartması (kenar ve köşe)
        vinyetCiz(g, width, height);

        // Yüzen ince atmosferik köz/toz parçacıkları
        tozPartikulleriCiz(g, width, height, zaman);
    }

    public static void vinyetCiz(GuiGraphics g, int width, int height) {
        int vBoyut = Math.min(80, width / 4);
        g.fillGradient(0, 0, width, vBoyut, 0x90000000, 0x00000000);
        g.fillGradient(0, height - vBoyut, width, height, 0x00000000, 0x90000000);
        g.fillGradient(0, 0, vBoyut, height, 0x80000000, 0x00000000);
        g.fillGradient(width - vBoyut, 0, width, height, 0x00000000, 0x80000000);

        // 4 Köşe ekstra derin gölgesi
        int kBoyut = Math.min(60, vBoyut);
        g.fillGradient(0, 0, kBoyut, kBoyut, 0x50000000, 0x00000000);
        g.fillGradient(width - kBoyut, 0, width, kBoyut, 0x50000000, 0x00000000);
        g.fillGradient(0, height - kBoyut, kBoyut, height, 0x00000000, 0x50000000);
        g.fillGradient(width - kBoyut, height - kBoyut, width, height, 0x00000000, 0x50000000);
    }

    public static void mesaleCiz(GuiGraphics g, int x, int y, long zaman, boolean solTaraf) {
        int kare = (int) ((zaman / MESALE_KARE_SURE_MS) % 4);
        ResourceLocation mesaleDoku = new ResourceLocation(ExampleMod.MOD_ID, "textures/gui/mesale_" + kare + ".png");

        double alevPuls = 0.90 + 0.10 * Math.sin(zaman / 180.0 + (solTaraf ? 0 : 2.5));
        int cx = x;
        int cy = y - 4;

        // Katmanlı dairesel turuncu parıltı (dikdörtgen gradient yerine dairesel yumuşak geçiş)
        int r1 = (int) (34 * alevPuls);
        int r2 = (int) (22 * alevPuls);
        int r3 = (int) (12 * alevPuls);
        elmasCiz(g, cx, cy, r1, 0x07FF8800);
        elmasCiz(g, cx, cy, r2, 0x0EFF9900);
        elmasCiz(g, cx, cy, r3, 0x18FFAA00);

        if (dokuVarMi(mesaleDoku)) {
            int[] d = dokuBoyutlariniAl(mesaleDoku);
            g.blit(mesaleDoku, x - 8, y - 16, 16, 32, 0, 0, d[0], d[1], d[0], d[1]);
            return;
        }

        // Kodla çizilen meşale
        int braketX = solTaraf ? x - 4 : x + 4;
        g.fill(braketX - 2, y + 4, braketX + 2, y + 10, 0xFF2A2A32);
        g.fill(x - 2, y + 2, x + 2, y + 5, 0xFF353540);

        g.fill(x - 1, y, x + 2, y + 14, 0xFF5C3317);
        g.fill(x - 1, y, x, y + 14, 0xFF7D4620);

        g.fill(x - 2, y - 3, x + 3, y + 1, 0xFF281D14);

        int titremeX = (kare == 1 ? 1 : (kare == 3 ? -1 : 0));
        int titremeY = (kare % 2 == 0 ? 0 : -1);

        g.fill(cx - 3 + titremeX, cy - 6 + titremeY, cx + 4 + titremeX, cy, 0xDDE03010);
        g.fill(cx - 2 + titremeX, cy - 5 + titremeY, cx + 3 + titremeX, cy - 1, 0xFFFF7700);
        g.fill(cx - 1, cy - 4 + titremeY, cx + 2, cy - 2, 0xFFFFF080);
        if (kare == 0 || kare == 2) {
            g.fill(cx + titremeX, cy - 8 + titremeY, cx + 1 + titremeX, cy - 7 + titremeY, 0xFFFFCC33);
        }
    }

    public static void tozPartikulleriCiz(GuiGraphics g, int width, int height, long zaman) {
        for (int i = 0; i < TOZ_PARTIKUL_SAYISI; i++) {
            int tohumX = (i * 97 + 13) % 1000;
            int tohumY = (i * 151 + 37) % 1000;
            int hiz = 25 + (i * 17) % 30;

            int px = (int) ((tohumX * width / 1000.0 + Math.sin(zaman / 1000.0 + i) * 12) % width);
            if (px < 0) px += width;

            int py = (int) ((tohumY * height / 1000.0 - (zaman * hiz / 1000.0)) % height);
            if (py < 0) py += height;

            double pAlfa = 0.3 + 0.3 * Math.sin(zaman / 400.0 + i);
            int alfa = (int) (pAlfa * 255);
            int pRenk = (alfa << 24) | 0x00FFCC77;
            g.fill(px, py, px + 1, py + 1, pRenk);
        }
    }

    // =========================================================================
    // ÇİZGİ VE BAĞLANTI EFEKTLERİ (ZİNCİR, ENERJİ AKIŞI, KAN DAMLASI)
    // =========================================================================

    public static void baglantiHattiCiz(GuiGraphics g, int x1, int y1, int x2, int y2, WolfSkill.Dal dal, boolean aktif, double puls, int tohum, long zaman) {
        if (dal == WolfSkill.Dal.KAOS) {
            kaosZincirHattiCiz(g, x1, y1, x2, y2, aktif, puls);
        } else {
            if (aktif) {
                int dalRenk = dalHatRengi(dal);
                int parilti = renkKaristir(dalRenk, 0xFFFFFFFF, (float) (puls * 0.35));
                // Dış ışıma aurası (kalın ve yumuşak)
                cizgiCiz(g, x1, y1, x2, y2, 6, parilti & 0x45FFFFFF);
                // Ana hat (canlı dal rengi)
                cizgiCiz(g, x1, y1, x2, y2, 3, dalRenk);
                // İnce merkez ışık hattı
                cizgiCiz(g, x1, y1, x2, y2, 1, renkKaristir(dalRenk, 0xFFFFFFFF, 0.4f));

                // Temel dal için süzülen kan damlası animasyonu (kusursuz organik damlama)
                kanDamlasiAnimasyonuCiz(g, x1, y1, x2, y2, tohum, zaman);
            } else {
                // Kilitli sönük ince hat
                cizgiCiz(g, x1, y1, x2, y2, 2, RENK_HAT_KILITLI);
            }
        }

        // Aktif hat üzerinde ebeveynden çocuğa akan parlak enerji parçacığı
        if (aktif) {
            akanEnerjiPartikuluCiz(g, x1, y1, x2, y2, dalHatRengi(dal), tohum, zaman);
        }
    }

    public static void kaosZincirHattiCiz(GuiGraphics g, int x1, int y1, int x2, int y2, boolean aktif, double puls) {
        if (dokuVarMi(DOKU_CIZGI_ZINCIR)) {
            int renk = aktif ? RENK_MOR_KAOS : 0xFF2A2433;
            cizgiCiz(g, x1, y1, x2, y2, aktif ? 4 : 2, renk);
            return;
        }

        double mesafe = Math.hypot(x2 - x1, y2 - y1);
        if (mesafe <= 2) return;

        double dx = (x2 - x1) / mesafe;
        double dy = (y2 - y1) / mesafe;
        double px = -dy;
        double py = dx;

        int adimSayisi = (int) (mesafe / 6.0);
        int halkaRenk = aktif ? renkKaristir(0xFF9932CC, RENK_MOR_KAOS, (float) puls) : 0xFF2D2636;
        int auraRenk = aktif ? 0x40BA55D3 : 0x00000000;

        for (int i = 1; i < adimSayisi; i++) {
            double cx = x1 + dx * (i * 6.0);
            double cy = y1 + dy * (i * 6.0);

            if (aktif) {
                // Mor büyü aurası
                g.fill((int) cx - 3, (int) cy - 3, (int) cx + 4, (int) cy + 4, auraRenk);
            }

            if (i % 2 == 0) {
                // Boyuna zincir halkası
                int rx = (int) Math.round(cx);
                int ry = (int) Math.round(cy);
                g.fill(rx - 2, ry - 1, rx + 3, ry + 2, halkaRenk);
                g.fill(rx - 1, ry, rx + 2, ry + 1, 0xFF121018); // halkanın içi boş
            } else {
                // Enine çapraz zincir baklası
                int rx = (int) Math.round(cx + px * 0.6);
                int ry = (int) Math.round(cy + py * 0.6);
                g.fill(rx - 1, ry - 1, rx + 2, ry + 2, halkaRenk);
            }
        }
    }

    public static void akanEnerjiPartikuluCiz(GuiGraphics g, int x1, int y1, int x2, int y2, int dalRenk, int tohum, long zaman) {
        double ilerleme = ((zaman + Math.abs(tohum) * 337) % (long) ENERJI_AKIS_HIZI_MS) / ENERJI_AKIS_HIZI_MS;
        double dx = x2 - x1;
        double dy = y2 - y1;

        int ex = (int) (x1 + dx * ilerleme);
        int ey = (int) (y1 + dy * ilerleme);

        // Kuyruklu parıltı (Comet tail)
        for (int k = 1; k <= 3; k++) {
            double tailT = ilerleme - (k * 0.04);
            if (tailT >= 0.0) {
                int tx = (int) (x1 + dx * tailT);
                int ty = (int) (y1 + dy * tailT);
                int tailAlfa = 0x55 / k;
                g.fill(tx - 1, ty - 1, tx + 2, ty + 2, (tailAlfa << 24) | (dalRenk & 0x00FFFFFF));
            }
        }

        // Parlak merkez çekirdek ve hale
        g.fill(ex - 2, ey - 2, ex + 3, ey + 3, (0x70 << 24) | (dalRenk & 0x00FFFFFF));
        g.fill(ex - 1, ey - 1, ex + 2, ey + 2, 0xFFFFFFFF);
    }

    public static void kanDamlasiAnimasyonuCiz(GuiGraphics g, int x1, int y1, int x2, int y2, int tohum, long zaman) {
        // Her hatta değil, yalnızca tohum % 3 == 0 olan hatlarda ve periyodik olarak damlasın
        if ((Math.abs(tohum) % 3) != 0) return;

        double periyot = DAMLA_PERIYOT_MS * 1.5;
        double damlaT = ((zaman + Math.abs(tohum) * 521) % (long) periyot) / periyot;

        int midX = (x1 + x2) / 2;
        int midY = Math.max(y1, y2) - 2;

        if (damlaT < 0.45) {
            // Damla hattın altında henüz toplanmadı
            return;
        } else if (damlaT < 0.72) {
            // Yüzey gerilimi ile hattın altında yavaşça sarkan damla
            float gerilim = (float) ((damlaT - 0.45) / 0.27);
            int boy = (int) (gerilim * 4);
            g.fill(midX, midY, midX + 2, midY + boy + 1, RENK_KAN_KOYU);
            g.fill(midX, midY + boy, midX + 2, midY + boy + 2, RENK_KIRMIZI_CANLI);
        } else {
            // Damla hattan kopup yerçekimiyle ivmelenerek süzülür
            float dusus = (float) ((damlaT - 0.72) / 0.28);
            int dY = (int) (dusus * dusus * 15);
            int alfa = (int) ((1.0f - dusus) * 220);
            int renk = (alfa << 24) | (RENK_KIRMIZI_CANLI & 0x00FFFFFF);
            g.fill(midX, midY + 4 + dY, midX + 2, midY + 7 + dY, renk);
        }
    }

    public static void cizgiDolmaAnimasyonuCiz(GuiGraphics g, int x1, int y1, int x2, int y2, long gecenMs) {
        float oran = Math.min(1.0f, gecenMs / (float) (ACILMA_ANIMASYON_SURE_MS / 2));
        int dolanX = (int) (x1 + (x2 - x1) * oran);
        int dolanY = (int) (y1 + (y2 - y1) * oran);
        cizgiCiz(g, x1, y1, dolanX, dolanY, 5, 0xE0FFFFFF);
        g.fill(dolanX - 3, dolanY - 3, dolanX + 4, dolanY + 4, 0xFFFFFFFF);
    }

    public static void yetenekAcilmaFlasiCiz(GuiGraphics g, int cx, int cy, int boyut, long gecenMs) {
        float oran = Math.min(1.0f, gecenMs / (float) ACILMA_ANIMASYON_SURE_MS);
        int alfa = (int) ((1.0f - oran) * 200);

        int flasBoyut = boyut + (int) (oran * 16);
        g.fill(cx - flasBoyut / 2, cy - flasBoyut / 2, cx + flasBoyut / 2, cy + flasBoyut / 2, (alfa << 24) | 0x00FFFFFF);

        for (int i = 0; i < 8; i++) {
            double aci = i * (Math.PI / 4.0);
            double dist = (oran * 22.0);
            int kx = (int) (cx + Math.cos(aci) * dist);
            int ky = (int) (cy + Math.sin(aci) * dist);
            g.fill(kx, ky, kx + 2, ky + 2, (alfa << 24) | 0x00FFF080);
        }
    }

    // =========================================================================
    // KODLA ÇİZİLEN GEÇİCİ İKONLAR (FALLBACK)
    // =========================================================================

    public static void kanatIkonuCiz(GuiGraphics g, int cx, int cy, int renk) {
        g.fill(cx - 5, cy - 1, cx - 1, cy + 3, renk);
        g.fill(cx + 1, cy - 1, cx + 5, cy + 3, renk);
        g.fill(cx - 7, cy - 3, cx - 3, cy, renk);
        g.fill(cx + 3, cy - 3, cx + 7, cy, renk);
        g.fill(cx - 1, cy, cx + 1, cy + 4, renk);
    }

    public static void zincirIkonuCiz(GuiGraphics g, int cx, int cy, int renk) {
        kutuCerceveCiz(g, cx - 4, cy - 5, 8, 5, renk);
        kutuCerceveCiz(g, cx - 4, cy + 1, 8, 5, renk);
        g.fill(cx - 1, cy - 1, cx + 1, cy + 2, renk);
    }

    public static void penceIkonuCiz(GuiGraphics g, int cx, int cy, int renk) {
        g.fill(cx - 5, cy - 5, cx - 3, cy + 2, renk);
        g.fill(cx - 1, cy - 6, cx + 1, cy + 3, renk);
        g.fill(cx + 3, cy - 4, cx + 5, cy + 4, renk);
    }

    public static void kurtKafaIkonuCiz(GuiGraphics g, int cx, int cy, int renk) {
        g.fill(cx - 3, cy - 1, cx + 3, cy + 4, renk);
        g.fill(cx - 4, cy - 5, cx - 2, cy - 1, renk);
        g.fill(cx + 2, cy - 5, cx + 4, cy - 1, renk);
        g.fill(cx - 2, cy + 3, cx + 2, cy + 6, renk);
    }

    // =========================================================================
    // MERKEZ ALFA KURDU DÜĞÜMÜ (~1.5X BÜYÜK TAŞ BLOK, KOR GÖZLER, KIRMIZI HALE)
    // =========================================================================

    public static void merkezAlfaDugumuCiz(GuiGraphics g, int cx, int cy, boolean acik, boolean acilabilir, double gozPuls) {
        int r = DUGUM_BOYUT_MERKEZ / 2;

        ResourceLocation dokuMerkez = new ResourceLocation(ExampleMod.MOD_ID,
                "textures/gui/node_merkez_" + (acik || acilabilir ? "acik" : "kilitli") + ".png");

        if (dokuVarMi(dokuMerkez)) {
            int[] d = dokuBoyutlariniAl(dokuMerkez);
            g.blit(dokuMerkez, cx - r, cy - r, DUGUM_BOYUT_MERKEZ, DUGUM_BOYUT_MERKEZ, 0, 0, d[0], d[1], d[0], d[1]);
            return;
        }

        // 1. Arkadaki katmanlı kırmızı hale (Soft Pulsing Aura)
        int cerceveRenk;
        int gozKirmizi;
        int gozParlak;

        if (acik) {
            // Tam uyanmış Alfa Kurdu: Derin kırmızı katmanlı nabız halesi
            int aura1 = renkKaristir(0x15990000, 0x35DD1111, (float) gozPuls);
            int aura2 = renkKaristir(0x20CC0000, 0x55FF2222, (float) gozPuls);
            int aura3 = renkKaristir(0x35EE1111, 0x75FF3333, (float) gozPuls);

            g.fill(cx - r - 6, cy - r - 6, cx + r + 6, cy + r + 6, aura1);
            g.fill(cx - r - 4, cy - r - 4, cx + r + 4, cy + r + 4, aura2);
            g.fill(cx - r - 2, cy - r - 2, cx + r + 2, cy + r + 2, aura3);

            cerceveRenk = 0xFFFF3333;
            gozKirmizi = renkKaristir(0xFFDD1111, 0xFFFF3333, (float) gozPuls);
            gozParlak = 0xFFFFAAAA;
        } else if (acilabilir) {
            // Açılabilir: Hafif altın-kırmızı geçişli nabız
            int aura = renkKaristir(0x15FFAA00, 0x40FF3333, (float) gozPuls);
            g.fill(cx - r - 3, cy - r - 3, cx + r + 3, cy + r + 3, aura);
            cerceveRenk = renkKaristir(0xFF555566, RENK_ALTIN, (float) gozPuls);
            gozKirmizi = renkKaristir(0xFF550000, 0xFFAA2222, (float) gozPuls);
            gozParlak = 0xFFDD8888;
        } else {
            // Kilitli: Sönük taş ve karanlık gözler
            cerceveRenk = 0xFF353542;
            gozKirmizi = 0xFF220505;
            gozParlak = 0xFF220505;
        }

        // 2. Taş çerçeve bloğu ve Bevel/Kabartma
        g.fill(cx - r, cy - r, cx + r, cy + r, RENK_TAS_KOYU);
        // Üst ve sol taş ışık kenarı
        g.fill(cx - r + 1, cy - r + 1, cx + r - 1, cy - r + 2, 0x25FFFFFF);
        g.fill(cx - r + 1, cy - r + 1, cx - r + 2, cy + r - 1, 0x25FFFFFF);
        // Alt ve sağ taş gölge kenarı
        g.fill(cx - r + 1, cy + r - 2, cx + r - 1, cy + r - 1, 0x40000000);
        g.fill(cx + r - 2, cy - r + 1, cx + r - 1, cy + r - 1, 0x40000000);

        // Ana taş çerçeve hattı & perçinler
        kutuCerceveCiz(g, cx - r, cy - r, DUGUM_BOYUT_MERKEZ, DUGUM_BOYUT_MERKEZ, cerceveRenk);
        kosePerçinleriCiz(g, cx - r, cy - r, DUGUM_BOYUT_MERKEZ, DUGUM_BOYUT_MERKEZ, cerceveRenk);

        // 3. İç karanlık zindan boşluğu
        int icR = r - 3;
        g.fill(cx - icR, cy - icR, cx + icR, cy + icR, 0xFF07070B);

        // 4. İki Kor Kırmızı Kurt Gözü
        if (dokuVarMi(DOKU_MERKEZ_GOZ)) {
            int[] d = dokuBoyutlariniAl(DOKU_MERKEZ_GOZ);
            g.blit(DOKU_MERKEZ_GOZ, cx - 12, cy - 6, 24, 12, 0, 0, d[0], d[1], d[0], d[1]);
        } else {
            // Sol Göz (hafif eğik badem göz)
            int solGx = cx - 7;
            g.fill(solGx - 4, cy - 2, solGx + 3, cy + 2, gozKirmizi);
            g.fill(solGx - 2, cy - 3, solGx + 1, cy + 3, gozKirmizi);
            if (acik || acilabilir) {
                g.fill(solGx - 1, cy - 1, solGx + 1, cy + 1, gozParlak);
            }

            // Sağ Göz (simetrik badem göz)
            int sagGx = cx + 7;
            g.fill(sagGx - 3, cy - 2, sagGx + 4, cy + 2, gozKirmizi);
            g.fill(sagGx - 1, cy - 3, sagGx + 2, cy + 3, gozKirmizi);
            if (acik || acilabilir) {
                g.fill(sagGx - 1, cy - 1, sagGx + 1, cy + 1, gozParlak);
            }
        }

        // Kilitliyse sağ altta mini asma kilit
        if (!acik && !acilabilir) {
            kucukKilitCiz(g, cx + r - 7, cy + r - 8);
        }
    }

    // =========================================================================
    // DÜĞÜM ÇERÇEVELERİ (KARE, ELMAS VE KÖK DÜĞÜM: BEVEL, İÇ GÖLGE, PERÇİNLER)
    // =========================================================================

    public static void kareDugumKutusuCiz(GuiGraphics g, WolfSkill yetenek, int x, int y, int boyut, boolean acik, boolean acilabilir, double puls) {
        String durumStr = acik ? "acik" : (acilabilir ? "acilabilir" : "kilitli");
        ResourceLocation dokuKare = new ResourceLocation(ExampleMod.MOD_ID, "textures/gui/node_kare_" + durumStr + ".png");

        if (dokuVarMi(dokuKare)) {
            int[] d = dokuBoyutlariniAl(dokuKare);
            g.blit(dokuKare, x, y, boyut, boyut, 0, 0, d[0], d[1], d[0], d[1]);
            return;
        }

        int dalRenk = yetenek.getDal().getRenk();
        int zemin;
        int cerceve;

        if (acik) {
            zemin = 0xF0181622;
            cerceve = dalRenk;
            // Açık düğüm neon ışıma aurası
            g.fill(x - 2, y - 2, x + boyut + 2, y + boyut + 2, (dalRenk & 0x25FFFFFF));
            g.fill(x - 1, y - 1, x + boyut + 1, y + boyut + 1, (dalRenk & 0x45FFFFFF));
        } else if (acilabilir) {
            zemin = 0xF0201E28;
            // Nabız atan altın/dal çerçeve
            cerceve = renkKaristir(0xFF777788, dalRenk, (float) puls);
            int auraAlfa = (int) (0x10 + 0x20 * puls);
            g.fill(x - 2, y - 2, x + boyut + 2, y + boyut + 2, (auraAlfa << 24) | (dalRenk & 0x00FFFFFF));
        } else {
            // Kilitli karartılmış silüet
            zemin = 0xF0111116;
            cerceve = 0xFF2D2D38;
        }

        // 1. Zemin dolgusu
        g.fill(x, y, x + boyut, y + boyut, zemin);

        // 2. Bevel ve İç Gölge (Üst & sol ışık yansıması, alt & sağ derinlik gölgesi)
        int isikRenk = acik ? 0x40FFFFFF : (acilabilir ? 0x28FFFFFF : 0x15FFFFFF);
        int golgeRenk = acik ? 0x45000000 : (acilabilir ? 0x55000000 : 0x70000000);
        g.fill(x + 1, y + 1, x + boyut - 1, y + 2, isikRenk);
        g.fill(x + 1, y + 1, x + 2, y + boyut - 1, isikRenk);
        g.fill(x + 1, y + boyut - 2, x + boyut - 1, y + boyut - 1, golgeRenk);
        g.fill(x + boyut - 2, y + 1, x + boyut - 1, y + boyut - 1, golgeRenk);

        // 3. İç oyuk derinlik gölgesi (1 piksel içeri)
        g.fill(x + 2, y + 2, x + boyut - 2, y + 3, 0x1C000000);
        g.fill(x + 2, y + 2, x + 3, y + boyut - 2, 0x1C000000);

        // 4. Ana dış çerçeve
        kutuCerceveCiz(g, x, y, boyut, boyut, cerceve);

        // 5. Köşe perçinleri
        int percinRenk = acik ? renkKaristir(cerceve, 0xFFFFFFFF, 0.45f)
                : (acilabilir ? renkKaristir(cerceve, 0xFFFFE080, 0.5f) : 0xFF4A4A58);
        kosePerçinleriCiz(g, x, y, boyut, boyut, percinRenk);
    }

    public static void elmasDugumKutusuCiz(GuiGraphics g, WolfSkill yetenek, int cx, int cy, int yaricap, boolean acik, boolean acilabilir, double puls) {
        String durumStr = acik ? "acik" : (acilabilir ? "acilabilir" : "kilitli");
        ResourceLocation dokuElmas = new ResourceLocation(ExampleMod.MOD_ID, "textures/gui/node_elmas_" + durumStr + ".png");

        if (dokuVarMi(dokuElmas)) {
            int[] d = dokuBoyutlariniAl(dokuElmas);
            int kutuBoyut = yaricap * 2;
            g.blit(dokuElmas, cx - yaricap, cy - yaricap, kutuBoyut, kutuBoyut, 0, 0, d[0], d[1], d[0], d[1]);
            return;
        }

        int dalRenk = yetenek.getDal().getRenk();
        int zemin;
        int cerceve;

        if (acik) {
            zemin = 0xF0181622;
            cerceve = dalRenk;
            elmasCiz(g, cx, cy, yaricap + 3, dalRenk & 0x20FFFFFF);
            elmasCiz(g, cx, cy, yaricap + 1, dalRenk & 0x45FFFFFF);
        } else if (acilabilir) {
            zemin = 0xF0201E28;
            cerceve = renkKaristir(0xFF777788, dalRenk, (float) puls);
            int auraAlfa = (int) (0x10 + 0x20 * puls);
            elmasCiz(g, cx, cy, yaricap + 2, (auraAlfa << 24) | (dalRenk & 0x00FFFFFF));
        } else {
            zemin = 0xF0111116;
            cerceve = 0xFF2D2D38;
        }

        // 1. Zemin dolgusu
        elmasCiz(g, cx, cy, yaricap, zemin);

        // 2. Elmas Bevel: Üst kenarlar ışıklı, alt kenarlar gölgeli
        int isik = acik ? 0x40FFFFFF : (acilabilir ? 0x28FFFFFF : 0x15FFFFFF);
        int golge = acik ? 0x45000000 : (acilabilir ? 0x55000000 : 0x70000000);
        for (int dy = -yaricap + 1; dy < 0; dy++) {
            int w = yaricap - Math.abs(dy);
            g.fill(cx - w + 1, cy + dy, cx - w + 2, cy + dy + 1, isik);
            g.fill(cx + w - 1, cy + dy, cx + w, cy + dy + 1, isik);
        }
        for (int dy = 1; dy <= yaricap - 1; dy++) {
            int w = yaricap - Math.abs(dy);
            g.fill(cx - w + 1, cy + dy, cx - w + 2, cy + dy + 1, golge);
            g.fill(cx + w - 1, cy + dy, cx + w, cy + dy + 1, golge);
        }

        // 3. Ana dış çerçeve
        elmasCerceveCiz(g, cx, cy, yaricap, cerceve);
        if (acik || acilabilir) {
            elmasCerceveCiz(g, cx, cy, yaricap - 1, cerceve & 0xAAFFFFFF);
        }

        // 4. Elmas köşe perçinleri (4 uç nokta)
        int percinRenk = acik ? renkKaristir(cerceve, 0xFFFFFFFF, 0.45f)
                : (acilabilir ? renkKaristir(cerceve, 0xFFFFE080, 0.5f) : 0xFF4A4A58);
        g.fill(cx, cy - yaricap + 1, cx + 1, cy - yaricap + 2, percinRenk);
        g.fill(cx, cy + yaricap - 1, cx + 1, cy + yaricap, percinRenk);
        g.fill(cx - yaricap + 1, cy, cx - yaricap + 2, cy + 1, percinRenk);
        g.fill(cx + yaricap - 1, cy, cx + yaricap, cy + 1, percinRenk);
    }

    public static void kokDugumCiz(GuiGraphics g, int cx, int cy, boolean acik, boolean acilabilir, double puls) {
        int r = DUGUM_BOYUT_KOK / 2;
        int cerceveRenk = acik ? 0xFFFF2222 : (acilabilir ? renkKaristir(0xFF777788, 0xFFFF3333, (float) puls) : 0xFF353542);

        // Aura
        if (acik || acilabilir) {
            int auraRenk = renkKaristir(0x25DD0000, 0x65FF2222, (float) puls);
            g.fill(cx - r - 4, cy - r - 4, cx + r + 4, cy + r + 4, auraRenk);
            g.fill(cx - r - 2, cy - r - 2, cx + r + 2, cy + r + 2, auraRenk | 0x30000000);
        }

        // Zemin dolgusu
        g.fill(cx - r, cy - r, cx + r, cy + r, acik ? 0xFF180A0E : (acilabilir ? 0xFF1E0E12 : 0xFF111116));

        // Bevel
        int isik = acik ? 0x40FFFFFF : 0x20FFFFFF;
        int golge = acik ? 0x45000000 : 0x70000000;
        g.fill(cx - r + 1, cy - r + 1, cx + r - 1, cy - r + 2, isik);
        g.fill(cx - r + 1, cy - r + 1, cx - r + 2, cy + r - 1, isik);
        g.fill(cx - r + 1, cy + r - 2, cx + r - 1, cy + r - 1, golge);
        g.fill(cx + r - 2, cy - r + 1, cx + r - 1, cy + r - 1, golge);

        // Çift konturlu çerçeve
        kutuCerceveCiz(g, cx - r, cy - r, DUGUM_BOYUT_KOK, DUGUM_BOYUT_KOK, cerceveRenk);
        if (acik || acilabilir) {
            kutuCerceveCiz(g, cx - r + 1, cy - r + 1, DUGUM_BOYUT_KOK - 2, DUGUM_BOYUT_KOK - 2, 0xFF660B0E);
        }
        kosePerçinleriCiz(g, cx - r, cy - r, DUGUM_BOYUT_KOK, DUGUM_BOYUT_KOK, acik ? 0xFFFF8888 : 0xFF555566);

        // İç kurt kafası ikonu
        int ikonRenk = acik ? renkKaristir(0xFFEE2222, 0xFFFF5555, (float) puls)
                : (acilabilir ? renkKaristir(0xFF882222, 0xFFDD4444, (float) puls) : 0xFF555566);
        kurtKafaIkonuCiz(g, cx, cy, ikonRenk);
    }

    // =========================================================================
    // KONTROLLER VE ARAYÜZ SÜSLERİ (BAŞLIK ŞERİDİ, X BUTONU, SCROLLBAR)
    // =========================================================================

    public static void baslikSeritCiz(GuiGraphics g, int x, int y, int genislik, int yukseklik) {
        if (dokuVarMi(DOKU_BASLIK_SERIT)) {
            int[] d = dokuBoyutlariniAl(DOKU_BASLIK_SERIT);
            g.blit(DOKU_BASLIK_SERIT, x, y, genislik, yukseklik, 0, 0, d[0], d[1], d[0], d[1]);
            return;
        }

        int kuyrukGenislik = 14;
        int kuyrukYukseklik = yukseklik - 8;
        int kuyrukY = y + 4;

        // Sol şerit kuyruğu (katlanmış ve V-çentikli)
        g.fill(x - kuyrukGenislik, kuyrukY, x, kuyrukY + kuyrukYukseklik, 0xDD14141C);
        kutuCerceveCiz(g, x - kuyrukGenislik, kuyrukY, kuyrukGenislik, kuyrukYukseklik, 0xFF3A3A46);
        // Sol V-çentik
        for (int dy = 0; dy < 6; dy++) {
            g.fill(x - kuyrukGenislik, kuyrukY + kuyrukYukseklik / 2 - dy, x - kuyrukGenislik + (6 - dy), kuyrukY + kuyrukYukseklik / 2 - dy + 1, RENK_ZEMIN);
            g.fill(x - kuyrukGenislik, kuyrukY + kuyrukYukseklik / 2 + dy, x - kuyrukGenislik + (6 - dy), kuyrukY + kuyrukYukseklik / 2 + dy + 1, RENK_ZEMIN);
        }
        // Sol kıvrım alt gölgesi
        g.fill(x - 3, kuyrukY, x, kuyrukY + kuyrukYukseklik, 0x60000000);

        // Sağ şerit kuyruğu (katlanmış ve V-çentikli)
        g.fill(x + genislik, kuyrukY, x + genislik + kuyrukGenislik, kuyrukY + kuyrukYukseklik, 0xDD14141C);
        kutuCerceveCiz(g, x + genislik, kuyrukY, kuyrukGenislik, kuyrukYukseklik, 0xFF3A3A46);
        // Sağ V-çentik
        for (int dy = 0; dy < 6; dy++) {
            g.fill(x + genislik + kuyrukGenislik - (6 - dy), kuyrukY + kuyrukYukseklik / 2 - dy, x + genislik + kuyrukGenislik, kuyrukY + kuyrukYukseklik / 2 - dy + 1, RENK_ZEMIN);
            g.fill(x + genislik + kuyrukGenislik - (6 - dy), kuyrukY + kuyrukYukseklik / 2 + dy, x + genislik + kuyrukGenislik, kuyrukY + kuyrukYukseklik / 2 + dy + 1, RENK_ZEMIN);
        }
        // Sağ kıvrım alt gölgesi
        g.fill(x + genislik, kuyrukY, x + genislik + 3, kuyrukY + kuyrukYukseklik, 0x60000000);

        // Ana taş plaka gövdesi
        g.fill(x, y, x + genislik, y + yukseklik, 0xF0181822);

        // Bevel: Üst ışık yansıması, alt derin gölge
        g.fill(x + 1, y + 1, x + genislik - 1, y + 2, 0x30FFFFFF);
        g.fill(x + 1, y + yukseklik - 2, x + genislik - 1, y + yukseklik - 1, 0x50000000);

        // Altın/Tunç çerçeve konturu
        kutuCerceveCiz(g, x, y, genislik, yukseklik, RENK_TAS_CERCEVE);
        kutuCerceveCiz(g, x + 1, y + 1, genislik - 2, yukseklik - 2, 0x22FFFFFF);

        // Köşe perçinleri
        kosePerçinleriCiz(g, x, y, genislik, yukseklik, 0xFF7A7A8A);
    }

    public static void kapatButonuCiz(GuiGraphics g, int x, int y, int boyut, boolean hover, Font font) {
        ResourceLocation dokuKapat = hover ? DOKU_KAPAT_HOVER : DOKU_KAPAT;
        if (dokuVarMi(dokuKapat)) {
            int[] d = dokuBoyutlariniAl(dokuKapat);
            g.blit(dokuKapat, x, y, boyut, boyut, 0, 0, d[0], d[1], d[0], d[1]);
            return;
        }

        // Kodla taş kapatma (X) butonu
        int zemin = hover ? 0xF02A0E14 : 0xF01A1A22;
        int cerceve = hover ? 0xFFFF3333 : RENK_TAS_CERCEVE;
        int xRenk = hover ? 0xFFFFAAAA : RENK_METIN_GRI;

        if (hover) {
            // Hover kırmızı parıltı aurası
            g.fill(x - 2, y - 2, x + boyut + 2, y + boyut + 2, 0x35FF2222);
            g.fill(x - 1, y - 1, x + boyut + 1, y + boyut + 1, 0x55FF3333);
        }

        g.fill(x, y, x + boyut, y + boyut, zemin);

        // Bevel
        g.fill(x + 1, y + 1, x + boyut - 1, y + 2, hover ? 0x40FFAAAA : 0x25FFFFFF);
        g.fill(x + 1, y + 1, x + 2, y + boyut - 1, hover ? 0x40FFAAAA : 0x25FFFFFF);
        g.fill(x + 1, y + boyut - 2, x + boyut - 1, y + boyut - 1, 0x50000000);
        g.fill(x + boyut - 2, y + 1, x + boyut - 1, y + boyut - 1, 0x50000000);

        kutuCerceveCiz(g, x, y, boyut, boyut, cerceve);
        kosePerçinleriCiz(g, x, y, boyut, boyut, hover ? 0xFFFF8888 : 0xFF666675);

        // Ornate X
        int cx = x + boyut / 2;
        int cy = y + (boyut - 8) / 2;
        g.drawCenteredString(font, "✕", cx, cy, xRenk);
    }

    public static void scrollbarRayCiz(GuiGraphics g, int x, int y, int w, int h) {
        if (dokuVarMi(DOKU_KAYDIRMA_RAY)) {
            int[] d = dokuBoyutlariniAl(DOKU_KAYDIRMA_RAY);
            g.blit(DOKU_KAYDIRMA_RAY, x, y, w, h, 0, 0, d[0], d[1], d[0], d[1]);
            return;
        }

        // Oyuk derin ray zemin
        g.fill(x, y, x + w, y + h, 0xFF101016);
        kutuCerceveCiz(g, x, y, w, h, 0xFF2A2A35);

        // Üst & alt piramit taş tıkaçlar
        g.fill(x - 1, y - 3, x + w + 1, y, 0xFF3E3E4C);
        g.fill(x - 1, y + h, x + w + 1, y + h + 3, 0xFF3E3E4C);
    }

    public static void scrollbarTutacCiz(GuiGraphics g, int x, int y, int w, int h, boolean aktif) {
        if (dokuVarMi(DOKU_KAYDIRMA_TUTAC)) {
            int[] d = dokuBoyutlariniAl(DOKU_KAYDIRMA_TUTAC);
            g.blit(DOKU_KAYDIRMA_TUTAC, x, y, w, h, 0, 0, d[0], d[1], d[0], d[1]);
            return;
        }

        int zemin = aktif ? 0xFF8A8A9C : 0xFF585866;
        int cerceve = aktif ? 0xFFD0D0E0 : 0xFF888898;

        g.fill(x, y, x + w, y + h, zemin);

        // Bevel
        g.fill(x + 1, y + 1, x + w - 1, y + 2, 0x35FFFFFF);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, 0x40000000);

        kutuCerceveCiz(g, x, y, w, h, cerceve);

        // Orta tutuş çentikleri (grip lines)
        int midY = y + h / 2;
        g.fill(x + 1, midY - 3, x + w - 1, midY - 2, 0xFF2A2A34);
        g.fill(x + 1, midY, x + w - 1, midY + 1, 0xFF2A2A34);
        g.fill(x + 1, midY + 3, x + w - 1, midY + 4, 0xFF2A2A34);
    }
}
