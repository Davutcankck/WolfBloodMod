package com.example.client;

import com.example.ExampleMod;
import com.example.WolfSkill;
import net.minecraft.resources.ResourceLocation;

/**
 * Yetenek ağacı arayüzü görsel tema ve yerleşim sabitleri.
 * Boyutlar, renkler, animasyon süreleri ve doku yolları tek merkezde tutulur.
 */
public final class SkillTreeTheme {

    private SkillTreeTheme() {}

    public enum NodeStil {
        ACIK, ACILABILIR, KILITLI
    }

    // =========================================================================
    // BOYUTLAR VE YERLEŞİM (Piksel & Izgara)
    // =========================================================================
    public static final int DUGUM_BOYUT_NORMAL = 24;            // Normal yetenek düğüm boyutu (kare/elmas)
    public static final int DUGUM_BOYUT_KOK = 30;               // En üstteki kök düğüm boyutu
    public static final int DUGUM_BOYUT_MERKEZ = 38;            // Merkez Alfa düğümü boyutu (~1.58x)
    public static final int IKON_BOYUT = 16;                    // Düğüm içi ikon çizim boyutu (ekranda)
    public static final int ARALIK_X = 56;                      // Izgara yatay birim mesafesi
    public static final int ARALIK_Y = 46;                      // Izgara dikey birim mesafesi
    public static final int KOK_EK_Y = -14;                     // Kök düğümün hafif yukarı ötelenmesi
    public static final int UST_BILGI_YUKSEKLIK = 38;           // Üst bilgi paneli yüksekliği
    public static final int GORUNUR_MARJ = 60;                  // Ağacın ekranda kalma minimum marjı
    public static final int SURUKLEME_ESIGI = 3;                // Tıklama ile sürüklemeyi ayıran piksel eşiği
    public static final int KAPAT_BOYUT = 20;                   // Kapatma butonu boyutu

    // =========================================================================
    // RENK PALETİ (ARGB)
    // =========================================================================
    public static final int RENK_ZEMIN = 0xFF121217;
    public static final int RENK_TUGLA_DERZI = 0xFF0A0A0D;
    public static final int RENK_METIN_BEYAZ = 0xFFFFFFFF;
    public static final int RENK_METIN_GRI = 0xFFA0A0A8;
    public static final int RENK_METIN_KIRMIZI = 0xFFFF4444;
    public static final int RENK_METIN_YESIL = 0xFF55FF55;
    public static final int RENK_METIN_SARI = 0xFFFFFF55;
    public static final int RENK_ALTIN = 0xFFFFD700;
    public static final int RENK_ALTIN_PARLAK = 0xFFFFF080;
    public static final int RENK_KIRMIZI_CANLI = 0xFFFF2222;
    public static final int RENK_KAN_KOYU = 0xFF880000;
    public static final int RENK_MOR_KAOS = 0xFFBA55D3;
    public static final int RENK_MOR_KOYU = 0xFF4A156D;
    public static final int RENK_HAT_KILITLI = 0xFF2A2A34;
    public static final int RENK_BAR_ARKA = 0xFF1C1C24;
    public static final int RENK_BAR_DOLGU = 0xFFCC2222;
    public static final int RENK_TAS_CERCEVE = 0xFF4A4A58;
    public static final int RENK_TAS_KOYU = 0xFF1A1A22;

    // =========================================================================
    // ANİMASYON HIZLARI VE SÜRELERİ (Milisaniye)
    // =========================================================================
    public static final double PULS_PERIYOT_MS = 700.0;         // Standart nabız döngüsü periyodu
    public static final double GOZ_PULS_PERIYOT_MS = 1400.0;    // Alfa gözleri yavaş nabız periyodu
    public static final double ENERJI_AKIS_HIZI_MS = 1200.0;    // Çizgilerdeki parlak nokta akış hızı
    public static final double DAMLA_PERIYOT_MS = 1800.0;       // Kan damlası damlama animasyonu periyodu
    public static final long ACILMA_ANIMASYON_SURE_MS = 900;    // Yetenek açılma flaş/dolma animasyon süresi
    public static final long HATA_MESAJI_SURE_MS = 2500;        // Ekran altı hata uyarı süresi
    public static final int MESALE_KARE_SURE_MS = 130;          // Meşale alev animasyon karesi süresi
    public static final int TOZ_PARTIKUL_SAYISI = 16;           // Yüzen ortam toz partikülü sayısı

    // =========================================================================
    // İSTEĞE BAĞLI DOKU YOLLARI (assets/wolfblood/textures/gui/...)
    // =========================================================================
    public static final ResourceLocation DOKU_TUGLA = new ResourceLocation(ExampleMod.MOD_ID, "textures/gui/tugla.png");
    public static final ResourceLocation DOKU_BASLIK_SERIT = new ResourceLocation(ExampleMod.MOD_ID, "textures/gui/baslik_serit.png");
    public static final ResourceLocation DOKU_KAPAT = new ResourceLocation(ExampleMod.MOD_ID, "textures/gui/kapat.png");
    public static final ResourceLocation DOKU_KAPAT_HOVER = new ResourceLocation(ExampleMod.MOD_ID, "textures/gui/kapat_hover.png");
    public static final ResourceLocation DOKU_KAYDIRMA_RAY = new ResourceLocation(ExampleMod.MOD_ID, "textures/gui/kaydirma_ray.png");
    public static final ResourceLocation DOKU_KAYDIRMA_TUTAC = new ResourceLocation(ExampleMod.MOD_ID, "textures/gui/kaydirma_tutac.png");
    public static final ResourceLocation DOKU_CIZGI_ZINCIR = new ResourceLocation(ExampleMod.MOD_ID, "textures/gui/cizgi_zincir.png");
    public static final ResourceLocation DOKU_MERKEZ_GOZ = new ResourceLocation(ExampleMod.MOD_ID, "textures/gui/merkez_goz.png");

    /**
     * Dala göre hat ana rengini verir.
     * Temel dal için altın rengi kuralı, Kaos için mor kuralı uygulanır.
     */
    public static int dalHatRengi(WolfSkill.Dal dal) {
        if (dal == null) return RENK_ALTIN;
        return switch (dal) {
            case TEMEL -> RENK_ALTIN;
            case KAOS -> RENK_MOR_KAOS;
            case CEVIKLIK -> 0xFFFFD700;
            case YIRTICI -> 0xFFB22222;
        };
    }

    /**
     * İki opak rengi karıştırır (t: 0 -> a, 1 -> b).
     */
    public static int renkKaristir(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = (int) (((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int gr = (int) (((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = (int) ((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (gr << 8) | bl;
    }
}
